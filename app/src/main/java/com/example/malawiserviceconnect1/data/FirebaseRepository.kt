package com.example.malawiserviceconnect1.data

import android.os.Handler
import android.os.Looper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query

object FirebaseRepository {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy {
        val firestore = FirebaseFirestore.getInstance()
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
            firestore.firestoreSettings = settings
        } catch (e: Exception) {}
        firestore
    }

    var currentUserProfile: UserProfile? = null

    // --- Authentication & User Management ---

    fun loginUser(
        emailInput: String,
        passwordInput: String,
        onResult: (Boolean, AppRole?, String?) -> Unit
    ) {
        val trimmedEmail = emailInput.trim()
        val trimmedPassword = passwordInput.trim()

        if (trimmedEmail.isEmpty() || trimmedPassword.isEmpty()) {
            onResult(false, null, "Username/email and password cannot be empty.")
            return
        }

        val formattedEmail = (if (trimmedEmail.contains("@")) trimmedEmail else "$trimmedEmail@msc.mw").lowercase()

        var isCompleted = false
        fun completeOnce(success: Boolean, role: AppRole?, error: String?) {
            if (!isCompleted) {
                isCompleted = true
                onResult(success, role, error)
            }
        }

        val handler = Handler(Looper.getMainLooper())
        val timeoutRunnable = Runnable {
            if (!isCompleted) {
                auth.signOut()
                completeOnce(false, null, "Network is slow or unreachable, please try again.")
            }
        }

        // 15 second timeout as required
        handler.postDelayed(timeoutRunnable, 15000L)

        auth.signInWithEmailAndPassword(formattedEmail, trimmedPassword)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid
                if (uid != null) {
                    db.collection("users").document(uid).get()
                        .addOnSuccessListener { doc ->
                            handler.removeCallbacks(timeoutRunnable)
                            if (doc == null || !doc.exists()) {
                                auth.signOut()
                                completeOnce(false, null, "User account profile record not found in database.")
                                return@addOnSuccessListener
                            }

                            val isBanned = doc.getBoolean("isBanned") ?: false
                            if (isBanned) {
                                auth.signOut()
                                completeOnce(false, null, "Your account has been banned. Please contact support.")
                                return@addOnSuccessListener
                            }

                            val roleString = doc.getString("role") ?: "CLIENT"
                            val role = try {
                                AppRole.valueOf(roleString.uppercase())
                            } catch (e: Exception) {
                                AppRole.CLIENT
                            }

                            currentUserProfile = UserProfile(
                                id = uid,
                                name = doc.getString("name") ?: formattedEmail.substringBefore("@"),
                                email = formattedEmail,
                                phone = doc.getString("phone") ?: "",
                                district = doc.getString("district") ?: "Blantyre",
                                role = role,
                                isBanned = isBanned,
                                reportsCount = doc.getLong("reportsCount")?.toInt() ?: 0,
                                isFirstVisit = doc.getBoolean("isFirstVisit") ?: true,
                                trade = doc.getString("trade") ?: "",
                                verificationStatus = doc.getString("verificationStatus") ?: "Pending",
                                ratingSum = doc.getDouble("ratingSum") ?: 0.0,
                                ratingCount = doc.getLong("ratingCount")?.toInt() ?: 0
                            )

                            completeOnce(true, role, null)
                        }
                        .addOnFailureListener { e ->
                            handler.removeCallbacks(timeoutRunnable)
                            auth.signOut()
                            completeOnce(false, null, "Failed to retrieve user profile: ${e.localizedMessage}")
                        }
                } else {
                    handler.removeCallbacks(timeoutRunnable)
                    completeOnce(false, null, "User authentication record not found.")
                }
            }
            .addOnFailureListener { e ->
                handler.removeCallbacks(timeoutRunnable)
                val errMsg = when {
                    e.message?.contains("password", ignoreCase = true) == true -> "Incorrect password."
                    e.message?.contains("no user record", ignoreCase = true) == true -> "Email or username not registered."
                    else -> "Authentication failed: ${e.localizedMessage ?: "Invalid credentials."}"
                }
                completeOnce(false, null, errMsg)
            }
    }

    fun registerUser(
        name: String,
        email: String,
        password: String,
        role: AppRole,
        district: String,
        extraMap: Map<String, Any> = emptyMap(),
        onResult: (Boolean, String?) -> Unit
    ) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        val formattedEmail = (if (trimmedEmail.contains("@")) trimmedEmail else "$trimmedEmail@msc.mw").lowercase()

        if (trimmedEmail.isEmpty() || trimmedPassword.isEmpty()) {
            onResult(false, "Email and password are required.")
            return
        }

        if (trimmedPassword.length < 6) {
            onResult(false, "Password must be at least 6 characters long for Firebase security.")
            return
        }

        var isCompleted = false
        fun completeOnce(success: Boolean, error: String?) {
            if (!isCompleted) {
                isCompleted = true
                onResult(success, error)
            }
        }

        val handler = Handler(Looper.getMainLooper())
        val timeoutRunnable = Runnable {
            if (!isCompleted) {
                completeOnce(false, "Network is slow, please try again.")
            }
        }

        handler.postDelayed(timeoutRunnable, 15000L)

        auth.createUserWithEmailAndPassword(formattedEmail, trimmedPassword)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: System.currentTimeMillis().toString()
                val userData = hashMapOf<String, Any>(
                    "id" to uid,
                    "name" to name.trim(),
                    "email" to formattedEmail,
                    "role" to role.name,
                    "district" to district,
                    "isBanned" to false,
                    "reportsCount" to 0,
                    "isFirstVisit" to true,
                    "trade" to (extraMap["trade"] ?: ""),
                    "verificationStatus" to if (role == AppRole.SERVICE_PROVIDER) "Pending" else "Verified",
                    "ratingSum" to 0.0,
                    "ratingCount" to 0
                )
                userData.putAll(extraMap)

                val batch = db.batch()
                val userRef = db.collection("users").document(uid)
                batch.set(userRef, userData)

                if (role == AppRole.SERVICE_PROVIDER) {
                    val vettingId = "PV-$uid"
                    val vettingRef = db.collection("pending_vetting").document(vettingId)
                    val vettingData = hashMapOf<String, Any>(
                        "id" to vettingId,
                        "name" to name.trim(),
                        "trade" to (extraMap["trade"] ?: "General Trade"),
                        "district" to district,
                        "tevetaCertId" to (extraMap["certFile"] ?: "Pending Certificate"),
                        "nationalId" to "Verified ID",
                        "status" to "Pending"
                    )
                    batch.set(vettingRef, vettingData)

                    val serviceId = "S_$uid"
                    val serviceRef = db.collection("services").document(serviceId)
                    val serviceData = hashMapOf<String, Any>(
                        "id" to serviceId,
                        "providerUid" to uid,
                        "providerName" to name.trim(),
                        "trade" to (extraMap["trade"] ?: "General Trade"),
                        "name" to (extraMap["serviceDesc"]?.toString()?.ifEmpty { "General Trade" } ?: "General Trade"),
                        "desc" to "Professional service delivered by ${name.trim()}",
                        "price" to (extraMap["servicePrice"]?.toString()?.ifEmpty { "MWK 5,000" } ?: "MWK 5,000"),
                        "estTime" to (extraMap["serviceEstTime"]?.toString()?.ifEmpty { "~1-2 hrs" } ?: "~1-2 hrs")
                    )
                    batch.set(serviceRef, serviceData)
                }

                batch.commit()
                    .addOnSuccessListener {
                        handler.removeCallbacks(timeoutRunnable)
                        auth.signOut()
                        currentUserProfile = null
                        completeOnce(true, null)
                    }
                    .addOnFailureListener { e ->
                        handler.removeCallbacks(timeoutRunnable)
                        completeOnce(false, "Failed to save profile: ${e.localizedMessage}")
                    }
            }
            .addOnFailureListener { e ->
                handler.removeCallbacks(timeoutRunnable)
                val errMsg = when {
                    e.message?.contains("already in use", ignoreCase = true) == true -> "Email is already registered."
                    else -> e.localizedMessage ?: "Registration failed."
                }
                completeOnce(false, errMsg)
            }
    }

    // --- Bookings Collection ---

    fun listenToBookings(
        userUid: String = currentUserProfile?.id.orEmpty(),
        role: AppRole = currentUserProfile?.role ?: AppRole.CLIENT,
        onUpdate: (List<BookingItem>) -> Unit
    ): ListenerRegistration {
        return db.collection("bookings").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                onUpdate(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot.documents.mapNotNull { doc ->
                val item = doc.toObject(BookingItem::class.java)
                item?.copy(id = doc.id)
            }.filter { item ->
                when (role) {
                    AppRole.CLIENT -> item.customerUid == userUid || userUid.isEmpty()
                    AppRole.SERVICE_PROVIDER -> item.providerUid == userUid || userUid.isEmpty() || item.providerName.equals(currentUserProfile?.name, ignoreCase = true)
                    AppRole.ADMIN -> true
                }
            }
            onUpdate(list)
        }
    }

    fun addBooking(booking: BookingItem, onResult: (Boolean) -> Unit) {
        val docRef = db.collection("bookings").document()
        val data = booking.copy(
            id = docRef.id,
            customerUid = if (booking.customerUid.isNotEmpty()) booking.customerUid else currentUserProfile?.id.orEmpty(),
            customerName = if (booking.customerName.isNotEmpty()) booking.customerName else currentUserProfile?.name.orEmpty().ifEmpty { "Customer" }
        )
        docRef.set(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun updateBookingStatus(bookingId: String, status: String, onResult: (Boolean) -> Unit) {
        db.collection("bookings").document(bookingId)
            .update("status", status)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // --- Provider Catalog Services ---

    fun listenToCatalog(
        providerUid: String = "",
        onUpdate: (List<ProviderCatalogService>) -> Unit
    ): ListenerRegistration {
        var query = db.collection("services") as Query
        if (providerUid.isNotEmpty()) {
            query = query.whereEqualTo("providerUid", providerUid)
        }
        return query.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                onUpdate(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(ProviderCatalogService::class.java)?.copy(id = doc.id)
            }
            onUpdate(list)
        }
    }

    fun addServiceToCatalog(service: ProviderCatalogService, onResult: (Boolean) -> Unit) {
        val docRef = db.collection("services").document()
        val data = service.copy(
            id = docRef.id,
            providerUid = if (service.providerUid.isNotEmpty()) service.providerUid else currentUserProfile?.id.orEmpty(),
            providerName = if (service.providerName.isNotEmpty()) service.providerName else currentUserProfile?.name.orEmpty()
        )
        docRef.set(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun deleteServiceFromCatalog(serviceId: String, onResult: (Boolean) -> Unit) {
        db.collection("services").document(serviceId).delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // --- Admin Vetting & User Management ---

    fun listenToPendingVettings(onUpdate: (List<PendingVettingProvider>) -> Unit): ListenerRegistration {
        return db.collection("pending_vetting").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                onUpdate(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PendingVettingProvider::class.java)?.copy(id = doc.id)
            }
            onUpdate(list)
        }
    }

    fun updateVettingStatus(id: String, providerUid: String, status: String, onResult: (Boolean) -> Unit) {
        val batch = db.batch()
        val vettingRef = db.collection("pending_vetting").document(id)
        batch.update(vettingRef, "status", status)

        if (providerUid.isNotEmpty()) {
            val userRef = db.collection("users").document(providerUid)
            val verificationVal = if (status == "Approved") "Verified" else if (status == "Rejected") "Denied" else "Pending"
            batch.update(userRef, "verificationStatus", verificationVal)
        }

        batch.commit()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun listenToUserAccounts(onUpdate: (List<AdminUserAccount>) -> Unit): ListenerRegistration {
        return db.collection("users").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                onUpdate(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(AdminUserAccount::class.java)?.copy(id = doc.id)
            }
            onUpdate(list)
        }
    }

    fun updateUserBanStatus(userId: String, isBanned: Boolean, onResult: (Boolean) -> Unit) {
        db.collection("users").document(userId)
            .update("isBanned", isBanned)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun deleteUserAccount(userId: String, onResult: (Boolean) -> Unit) {
        db.collection("users").document(userId).delete()
            .addOnSuccessListener {
                try { db.collection("pending_vetting").document(userId).delete() } catch (e: Exception) {}
                try { db.collection("pending_vetting").document("PV-$userId").delete() } catch (e: Exception) {}
                try { db.collection("services").document("S_$userId").delete() } catch (e: Exception) {}

                db.collection("services").whereEqualTo("providerUid", userId).get()
                    .addOnSuccessListener { snapshot ->
                        val batch = db.batch()
                        for (doc in snapshot.documents) {
                            batch.delete(doc.reference)
                        }
                        batch.commit()
                    }

                db.collection("conversations").whereEqualTo("customerUid", userId).get()
                    .addOnSuccessListener { snapshot ->
                        val batch = db.batch()
                        for (doc in snapshot.documents) {
                            batch.delete(doc.reference)
                        }
                        batch.commit()
                    }
                db.collection("conversations").whereEqualTo("providerUid", userId).get()
                    .addOnSuccessListener { snapshot ->
                        val batch = db.batch()
                        for (doc in snapshot.documents) {
                            batch.delete(doc.reference)
                        }
                        batch.commit()
                    }

                try {
                    auth.currentUser?.delete()
                } catch (e: Exception) {}

                onResult(true)
            }
            .addOnFailureListener { onResult(false) }
    }

    // --- Reviews & Reports ---

    fun addReview(review: ReviewItem, onResult: (Boolean) -> Unit) {
        val reviewRef = db.collection("reviews").document()
        val data = review.copy(id = reviewRef.id)
        
        db.runTransaction { transaction ->
            val userRef = db.collection("users").document(review.toUid)
            val snapshot = transaction.get(userRef)
            val currentSum = snapshot.getDouble("ratingSum") ?: 0.0
            val currentCount = snapshot.getLong("ratingCount")?.toInt() ?: 0
            
            transaction.set(reviewRef, data)
            transaction.update(userRef, mapOf(
                "ratingSum" to (currentSum + review.rating),
                "ratingCount" to (currentCount + 1)
            ))
        }.addOnSuccessListener { onResult(true) }
         .addOnFailureListener { onResult(false) }
    }

    fun addReport(report: ReportItem, onResult: (Boolean) -> Unit) {
        val reportRef = db.collection("reports").document()
        val data = report.copy(id = reportRef.id)

        db.runTransaction { transaction ->
            val userRef = db.collection("users").document(report.reportedUid)
            val snapshot = transaction.get(userRef)
            val currentReports = snapshot.getLong("reportsCount")?.toInt() ?: 0

            transaction.set(reportRef, data)
            transaction.update(userRef, "reportsCount", currentReports + 1)
        }.addOnSuccessListener { onResult(true) }
         .addOnFailureListener { onResult(false) }
    }

    fun listenToReports(onUpdate: (List<ReportItem>) -> Unit): ListenerRegistration {
        return db.collection("reports").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                onUpdate(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(ReportItem::class.java)?.copy(id = doc.id)
            }
            onUpdate(list)
        }
    }

    // --- Welcome Message Persistence ---

    fun markFirstVisitCompleted(userId: String) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).update("isFirstVisit", false)
            currentUserProfile = currentUserProfile?.copy(isFirstVisit = false)
        }
    }

    // --- Chat Messaging ---

    fun startOrGetConversation(
        customerUid: String,
        providerUid: String,
        customerName: String,
        providerName: String,
        bookingId: String = "",
        onResult: (String) -> Unit
    ) {
        db.collection("conversations")
            .whereEqualTo("customerUid", customerUid)
            .whereEqualTo("providerUid", providerUid)
            .get()
            .addOnSuccessListener { snapshot ->
                val existing = snapshot.documents.firstOrNull()
                if (existing != null) {
                    onResult(existing.id)
                } else {
                    val docRef = db.collection("conversations").document()
                    val conv = Conversation(
                        id = docRef.id,
                        customerUid = customerUid,
                        customerName = customerName,
                        providerUid = providerUid,
                        providerName = providerName,
                        bookingId = bookingId,
                        lastMessage = "Conversation started",
                        lastMessageTimestamp = System.currentTimeMillis()
                    )
                    docRef.set(conv).addOnSuccessListener { onResult(docRef.id) }
                }
            }
            .addOnFailureListener {
                val docRef = db.collection("conversations").document()
                val conv = Conversation(
                    id = docRef.id,
                    customerUid = customerUid,
                    customerName = customerName,
                    providerUid = providerUid,
                    providerName = providerName,
                    bookingId = bookingId,
                    lastMessage = "Conversation started",
                    lastMessageTimestamp = System.currentTimeMillis()
                )
                docRef.set(conv).addOnSuccessListener { onResult(docRef.id) }
            }
    }

    fun sendMessage(
        conversationId: String,
        senderUid: String,
        senderName: String,
        text: String,
        onResult: (Boolean) -> Unit
    ) {
        if (text.trim().isEmpty() || conversationId.isEmpty()) {
            onResult(false)
            return
        }
        val msgRef = db.collection("conversations").document(conversationId)
            .collection("messages").document()

        val msg = ChatMessage(
            id = msgRef.id,
            conversationId = conversationId,
            senderUid = senderUid,
            senderName = senderName,
            text = text.trim(),
            timestamp = System.currentTimeMillis()
        )

        msgRef.set(msg)
            .addOnSuccessListener {
                db.collection("conversations").document(conversationId).update(
                    mapOf(
                        "lastMessage" to text.trim(),
                        "lastMessageTimestamp" to System.currentTimeMillis()
                    )
                )
                onResult(true)
            }
            .addOnFailureListener { onResult(false) }
    }

    fun listenToMessages(
        conversationId: String,
        onUpdate: (List<ChatMessage>) -> Unit
    ): ListenerRegistration {
        return db.collection("conversations").document(conversationId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ChatMessage::class.java)?.copy(id = doc.id)
                }
                onUpdate(list)
            }
    }

    fun listenToUserConversations(
        userUid: String = currentUserProfile?.id.orEmpty(),
        role: AppRole = currentUserProfile?.role ?: AppRole.CLIENT,
        onUpdate: (List<Conversation>) -> Unit
    ): ListenerRegistration {
        val fieldName = if (role == AppRole.SERVICE_PROVIDER) "providerUid" else "customerUid"
        return db.collection("conversations")
            .whereEqualTo(fieldName, userUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Conversation::class.java)?.copy(id = doc.id)
                }
                onUpdate(list)
            }
    }
}
