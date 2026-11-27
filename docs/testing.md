# Malawi Service Connect - Testing Strategy & Documentation

This document provides a comprehensive overview of the testing strategy, automated test suite execution commands, component coverage breakdown, and complete manual test cases for the **Malawi Service Connect** system.

---

## 1. Automated Test Suite Execution Commands

To execute the automated test suites on your machine or CI environment, use the following Gradle commands:

- **Run all Local Unit Tests**:
  ```bash
  ./gradlew testDebugUnitTest
  ```

- **Run all Instrumented UI Tests (Device / Emulator)**:
  ```bash
  ./gradlew connectedAndroidTest
  ```

- **Build Debug & Test APKs**:
  ```bash
  ./gradlew app:assembleDebug app:assembleDebugAndroidTest
  ```

---

## 2. Automated Test Cases & Component Coverage

### Unit Tests Coverage (`app/src/test/`)

| Test File | Test Case Name | Target Component / Function | Verification Goal |
| :--- | :--- | :--- | :--- |
| `AuthLogicTest.kt` | `login_withAdminCredentials_returnsAdminRole()` | Authentication Logic | Verifies `admin/admin` credentials return `ADMIN` role. |
| `AuthLogicTest.kt` | `login_withServiceCredentials_returnsServiceProviderRole()` | Authentication Logic | Verifies `service/service` credentials return `SERVICE_PROVIDER` role. |
| `AuthLogicTest.kt` | `login_withCustomerCredentials_returnsClientRole()` | Authentication Logic | Verifies `customer/customer` credentials return `CLIENT` role. |
| `AuthLogicTest.kt` | `login_withEmptyFields_failsValidation()` | Login Validation | Ensures empty inputs trigger a validation failure. |
| `AuthLogicTest.kt` | `districts_containsMalawiCoreDistricts()` | District Dropdown Data | Validates presence of core Malawian districts (*Blantyre, Lilongwe, Mzuzu, Zomba*). |
| `AuthLogicTest.kt` | `languages_containsMalawiLanguages()` | Language Selector Data | Validates presence of Malawian languages (*English, Chichewa, Tumbuka, Yao, Lomwe*). |
| `ClientFunctionsTest.kt` | `clientBooking_initialState_isActiveOrPending()` | Client Bookings | Verifies new bookings initialize as Active/Pending. |
| `ClientFunctionsTest.kt` | `clientBooking_cancel_updatesStatusToCancelled()` | Booking Cancellation | Tests cancelling a pending booking. |
| `ClientFunctionsTest.kt` | `clientBooking_markCompleteAndReview_updatesStateAndRating()` | Completion & Review Flow | Verifies compulsory completion and star/text review submission. |
| `ClientFunctionsTest.kt` | `clientProfile_updateFields_storesNewValues()` | Profile State | Verifies profile detail modifications. |
| `ProviderFunctionsTest.kt` | `providerJob_acceptAndDecline_updatesStatus()` | Provider Dispatch Queue | Tests Accept and Decline actions on incoming booking bids. |
| `ProviderFunctionsTest.kt` | `providerCatalog_addEditRemoveService_updatesListState()` | Services Catalog CRUD | Tests adding, editing, and removing provider services. |
| `ProviderFunctionsTest.kt` | `providerSubscription_renew_updatesRenewalStatus()` | Subscription Renewal | Verifies renewal date updates on subscription payment. |
| `AdminFunctionsTest.kt` | `adminVetting_approveOrReject_updatesProviderStatus()` | Vetting Queue | Verifies Approve and Reject actions on provider certification audits. |
| `AdminFunctionsTest.kt` | `adminUserManagement_banAndUnbanUser_togglesBanState()` | User Administration | Verifies Ban and Unban user toggles. |
| `AdminFunctionsTest.kt` | `adminUserManagement_deleteUser_removesFromList()` | Account Deletion | Verifies removal of flagged accounts. |

### Instrumented UI Tests Coverage (`app/src/androidTest/`)

| Test File | Test Case Name | Target Component / Function | Verification Goal |
| :--- | :--- | :--- | :--- |
| `AppUiTest.kt` | `loginScreen_displaysAppNameAndLoginButton()` | Login Screen UI | Asserts presence of app title, Login button, and Sign Up link. |
| `AppUiTest.kt` | `loginScreen_emptyClick_showsErrorMessage()` | Login Validation UI | Asserts that clicking Login with empty fields renders error banner *"Username and password cannot be empty!"*. |

---

## 3. Manual Test Cases Specification

### Module 1: Authentication & Onboarding

#### TC-AUTH-001: Empty Login Validation
- **Preconditions**: App is on the Login Screen.
- **Steps**:
  1. Leave Username/Email and Password fields blank.
  2. Tap the **Login** button.
- **Expected Result**: An error message *"Username and password cannot be empty!"* appears in bold red text. Navigation does not proceed.

#### TC-AUTH-002: Customer Login
- **Preconditions**: App is on the Login Screen.
- **Steps**:
  1. Enter `customer` in the Username/Email field.
  2. Enter `customer` in the Password field.
  3. Tap **Login**.
- **Expected Result**: Successfully logs in and opens the **Customer Dashboard** featuring *"Welcome back, Mary!"*.

#### TC-AUTH-003: Service Provider Login
- **Preconditions**: App is on the Login Screen.
- **Steps**:
  1. Enter `service` in Username/Email.
  2. Enter `service` in Password.
  3. Tap **Login**.
- **Expected Result**: Successfully opens the **Service Provider Portal** featuring John Banda's dashboard.

#### TC-AUTH-004: Admin Login
- **Preconditions**: App is on the Login Screen.
- **Steps**:
  1. Enter `admin` in Username/Email.
  2. Enter `admin` in Password.
  3. Tap **Login**.
- **Expected Result**: Opens the **National Admin Portal** featuring *"Welcome, Admin"*.

#### TC-AUTH-005: Service Provider Registration
- **Preconditions**: On Sign Up screen with **Service Provider** tab selected.
- **Steps**:
  1. Fill Full Name, Email, Mobile Number, District, Primary Trade (*e.g. Plumbing*).
  2. Enter TEVETA / Police Clearance attachment text.
  3. Fill initial service title, price in MWK, and estimated time (*e.g. ~1-2 hrs*).
  4. Tap **Sign Up**.
- **Expected Result**: Registration succeeds and navigates directly to the Provider Portal.

---

### Module 2: Customer / Client Portal

#### TC-CUST-001: District Dropdown Selector
- **Preconditions**: On Customer Dashboard or Search screen.
- **Steps**:
  1. Tap the **Select District** field.
  2. Choose a district (*e.g., Lilongwe, Mzuzu, Zomba*).
- **Expected Result**: Dropdown opens showing all Malawian districts. Selection updates the active district filter cleanly.

#### TC-CUST-002: Malawian Language Switcher
- **Preconditions**: On Client Profile & Settings tab.
- **Steps**:
  1. Tap the Language dropdown button (*currently English*).
  2. Select **Chichewa** or **Tumbuka**.
- **Expected Result**: Interface labels dynamically update (*e.g. "Pakhomo", "Fufuza", "Takulandilani"*).

#### TC-CUST-003: Floating Search Action Button (FAB)
- **Preconditions**: On Customer Dashboard.
- **Steps**:
  1. Scroll down the dashboard.
  2. Tap the floating magnifying glass FAB at the bottom right corner.
- **Expected Result**: Instantly scrolls back to the top search section or opens the Search tab.

#### TC-CUST-004: Service-Level Booking
- **Preconditions**: On a Provider's Profile screen (*e.g. John Banda*).
- **Steps**:
  1. Review listed services (*Pipe Leak Repairs MWK 5,000, Tap Installation MWK 8,000*).
  2. Tap **Book This Service** next to a specific service.
  3. Select time slot and confirm booking location.
- **Expected Result**: Booking is created specifically for that service and listed under **My Bookings**.

#### TC-CUST-005: Mark Booking Complete & Submit Review
- **Preconditions**: Active booking under **My Bookings**.
- **Steps**:
  1. Tap **Mark Complete**. Status updates to *"Completed"*.
  2. Tap **Review Service**. Popup dialog opens.
  3. Select 5 stars and type feedback (*e.g. "Excellent work!"*).
  4. Tap **Submit Review**.
- **Expected Result**: Review popup closes, and the booking reflects the star rating and comment.

#### TC-CUST-006: Cancel Booking
- **Preconditions**: Active or pending booking under **My Bookings**.
- **Steps**:
  1. Tap **Cancel**.
- **Expected Result**: Booking status updates immediately to *"Cancelled"*.

#### TC-CUST-007: Profile Update Success Popup
- **Preconditions**: On Client Profile tab.
- **Steps**:
  1. Modify name, email, or district.
  2. Tap **Save Changes**.
- **Expected Result**: A clean popup window appears displaying *"Updated Successfully!"*.

---

### Module 3: Service Provider Portal

#### TC-PROV-001: Accept / Decline Job Requests
- **Preconditions**: On Provider Dashboard or Bookings tab with pending requests.
- **Steps**:
  1. Tap **Accept** on request #MSC-8842.
  2. Tap **Decline** on another pending bid.
- **Expected Result**: The status of request #MSC-8842 updates to *"Accepted"*, while the declined request updates to *"Declined"*.

#### TC-PROV-002: Flexible Availability & Slot Blocking
- **Preconditions**: On Availability tab.
- **Steps**:
  1. Toggle weekly day switches (*Mon-Sat active, Sun unavailable*).
  2. Under *"Block Time for Private / External Work"*, fill Date (*10 October 2026*), Time Range (*11:00 AM - 13:00 PM*), and Reason.
  3. Tap **+ Block Time Slot / Save Availability**.
- **Expected Result**: Availability settings are saved and confirmation message is displayed.

#### TC-PROV-003: Add, Edit & Remove Service Catalog
- **Preconditions**: On Services tab.
- **Steps**:
  1. Tap **+ Add Service**. Enter title, price, description, and time estimate (*~1-2 hrs*).
  2. Tap **Edit** on an existing service to update its rate.
  3. Tap **Remove** to delete a service.
- **Expected Result**: Service catalog dynamically reflects additions, edits, and deletions.

#### TC-PROV-004: Renew Subscription
- **Preconditions**: On Subscription tab.
- **Steps**:
  1. Review subscription details (*MWK 3,000 / month*).
  2. Tap **Renew / Manage Subscription**.
- **Expected Result**: Confirmation message appears confirming successful renewal until the next month.

---

### Module 4: National Admin Portal

#### TC-ADM-001: Provider Vetting & Certificate Inspection
- **Preconditions**: On Admin Vetting tab.
- **Steps**:
  1. Tap **Inspect Certifications** for a pending provider (*e.g. Blessings Phiri*).
  2. Review TEVETA certificate details and Malawi National ID verification.
  3. Tap **Approve** or **Reject**.
- **Expected Result**: Inspection popup presents verified document IDs. Tapping Approve updates the provider's status to *"Approved"*.

#### TC-ADM-002: User Search, Ban & Delete
- **Preconditions**: On Admin Users tab.
- **Steps**:
  1. Enter a user's name or email in the search bar.
  2. Tap **Ban User** to restrict access.
  3. Tap **Delete Account** to remove the account.
- **Expected Result**: The user list filters dynamically. Ban state toggles to *"BANNED"*, and Delete removes the user account from the list.

#### TC-ADM-003: Add System Admin
- **Preconditions**: On Admin Settings tab.
- **Steps**:
  1. Tap **+ Add New System Admin**.
  2. Enter Admin Username and Admin Password.
  3. Tap **Save Admin**.
- **Expected Result**: Dialog closes and displays *"New Admin added successfully!"*.
