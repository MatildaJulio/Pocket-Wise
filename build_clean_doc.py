import docx
from docx.shared import Pt, RGBColor
from docx.oxml import parse_xml
from docx.oxml.ns import nsdecls

# Load the original template to preserve styles, margins, headers, fonts, and borders
doc = docx.Document(r'C:\Users\Administrator\Downloads\THOKOZANI LWANDA - Test Case Template.docx')

def set_table_borders(table, color="A0A0A0"):
    tblPr = table._element.xpath('w:tblPr')
    if tblPr:
        borders = parse_xml(f'<w:tblBorders {nsdecls("w")}><w:top w:val="single" w:sz="4" w:space="0" w:color="{color}"/><w:left w:val="single" w:sz="4" w:space="0" w:color="{color}"/><w:bottom w:val="single" w:sz="4" w:space="0" w:color="{color}"/><w:right w:val="single" w:sz="4" w:space="0" w:color="{color}"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="{color}"/><w:insideV w:val="single" w:sz="4" w:space="0" w:color="{color}"/></w:tblBorders>')
        tblPr[0].append(borders)

# 1. Fill in Table 1 (Project Information Table)
tbl_info = doc.tables[1]
tbl_info.cell(0, 1).text = "Thokozani Lwanda"
tbl_info.cell(1, 1).text = "BSC-COM-28-22"
tbl_info.cell(2, 1).text = "Malawi Service Connect"
tbl_info.cell(3, 1).text = "Android 14 (API level 34)"
tbl_info.cell(4, 1).text = "25/OCT/2026"
tbl_info.cell(5, 1).text = "v1.0"

for row in tbl_info.rows:
    for cell in row.cells:
        for p in cell.paragraphs:
            for r in p.runs:
                r.font.name = "Calibri"
                r.font.size = Pt(11)
                r.font.color.rgb = RGBColor(0, 0, 0)

def remove_element(element):
    parent = element.getparent()
    if parent is not None:
        parent.remove(element)

# Remove example tables (Table 2 to Table 9)
tables_to_remove = [doc.tables[i]._element for i in range(2, len(doc.tables))]
for t_elem in tables_to_remove:
    remove_element(t_elem)

# Remove paragraphs from "EXAMPLE TEST CASES" onward
found_examples = False
for p in list(doc.paragraphs):
    if "EXAMPLE TEST CASES" in p.text:
        found_examples = True
    if found_examples:
        remove_element(p._element)

# Add 3. Feature-to-Test-Case Traceability Matrix Section
p_h3 = doc.add_paragraph()
r_h3 = p_h3.add_run("3. Feature-to-Test-Case Traceability Matrix")
r_h3.font.name = "Calibri"
r_h3.font.size = Pt(14)
r_h3.font.bold = True
r_h3.font.color.rgb = RGBColor(0, 0, 0)
p_h3.paragraph_format.space_before = Pt(14)
p_h3.paragraph_format.space_after = Pt(4)

p_tm = doc.add_paragraph("The matrix below maps all application features to their corresponding positive, negative, and boundary test cases.")
p_tm.runs[0].font.name = "Calibri"
p_tm.runs[0].font.size = Pt(11)
p_tm.runs[0].font.color.rgb = RGBColor(0, 0, 0)

matrix_data = [
    ("Authentication", "Splash Screen & Navigation", "AUTH_SPLASH_001, AUTH_SPLASH_002", "Positive, Negative"),
    ("Authentication", "Login & Credentials Validation", "AUTH_LOGIN_001, AUTH_LOGIN_002, AUTH_LOGIN_003, AUTH_LOGIN_004, AUTH_LOGIN_005, AUTH_LOGIN_006, AUTH_LOGIN_007", "Positive, Negative, Boundary"),
    ("Authentication", "Account Registration & Sign-Up", "AUTH_REGISTER_001, AUTH_REGISTER_002, AUTH_REGISTER_003", "Positive, Negative"),
    ("Customer Portal", "Customer Dashboard & Categories", "CUST_HOME_001, CUST_HOME_002, CUST_HOME_003", "Positive"),
    ("Customer Portal", "Artisan Search & District Filter", "CUST_SEARCH_001, CUST_SEARCH_002, CUST_SEARCH_003", "Positive, Negative"),
    ("Customer Portal", "Service Booking & Management", "CUST_BOOKING_001, CUST_BOOKING_002, CUST_BOOKING_003, CUST_BOOKING_004, CUST_BOOKING_005", "Positive, Negative"),
    ("Customer Portal", "Profile, Language & Theme Settings", "CUST_PROFILE_001, CUST_PROFILE_002, CUST_PROFILE_003, CUST_PROFILE_004", "Positive"),
    ("Provider Portal", "Dashboard & Booking Requests Queue", "PROV_DASHBOARD_001, PROV_DASHBOARD_002", "Positive"),
    ("Provider Portal", "Bookings Status Management", "PROV_BOOKINGS_001, PROV_BOOKINGS_002", "Positive, Negative"),
    ("Provider Portal", "Weekly Hours & Custom Slot Blocking", "PROV_AVAILABILITY_001, PROV_AVAILABILITY_002, PROV_AVAILABILITY_003", "Positive, Boundary"),
    ("Provider Portal", "Services Catalog Management (CRUD)", "PROV_SERVICES_001, PROV_SERVICES_002, PROV_SERVICES_003", "Positive"),
    ("Provider Portal", "Subscription Renewal", "PROV_SUBSCRIPTION_001", "Positive"),
    ("Admin Portal", "Provider Vetting & Certifications Audit", "ADM_VETTING_001, ADM_VETTING_002, ADM_VETTING_003", "Positive"),
    ("Admin Portal", "User Management, Search & Bans", "ADM_USERS_001, ADM_USERS_002, ADM_USERS_003, ADM_USERS_004", "Positive"),
    ("Admin Portal", "System Admin Creation & Settings", "ADM_SETTINGS_001, ADM_SETTINGS_002", "Positive, Negative")
]

tbl_m = doc.add_table(rows=1, cols=4)
set_table_borders(tbl_m)

m_headers = ["Module", "Feature Area", "Test Case IDs Covered", "Test Types Covered"]
for j, h_text in enumerate(m_headers):
    cell = tbl_m.cell(0, j)
    cell.text = h_text
    for p in cell.paragraphs:
        for r in p.runs:
            r.font.name = "Calibri"
            r.font.size = Pt(10)
            r.font.bold = True
            r.font.color.rgb = RGBColor(0, 0, 0)

for i, row_data in enumerate(matrix_data):
    row_cells = tbl_m.add_row().cells
    for j, val in enumerate(row_data):
        row_cells[j].text = val
        for p in row_cells[j].paragraphs:
            for r in p.runs:
                r.font.name = "Calibri"
                r.font.size = Pt(10)
                r.font.color.rgb = RGBColor(0, 0, 0)
                if j == 0:
                    r.font.bold = True

doc.add_paragraph().paragraph_format.space_after = Pt(12)

# Section 4: TEST CASES
p_h4 = doc.add_paragraph()
r_h4 = p_h4.add_run("4. TEST CASES")
r_h4.font.name = "Calibri"
r_h4.font.size = Pt(14)
r_h4.font.bold = True
r_h4.font.color.rgb = RGBColor(0, 0, 0)
p_h4.paragraph_format.space_before = Pt(14)
p_h4.paragraph_format.space_after = Pt(4)

p_tc_intro = doc.add_paragraph("Write your test cases in this section. Each test case is presented in the required table format below.")
p_tc_intro.runs[0].font.name = "Calibri"
p_tc_intro.runs[0].font.size = Pt(11)
p_tc_intro.runs[0].font.color.rgb = RGBColor(0, 0, 0)

test_cases_list = [
    # AUTH
    {
        "title": "Test Case 1: Splash Screen Auto-Navigation",
        "id": "AUTH_SPLASH_001",
        "desc": "Verify that the splash screen displays the app branding logo and title on launch and automatically transitions to the login screen after 2 seconds.",
        "type": "Positive", "priority": "High",
        "prereq": "Application is installed; launched on an Android device.",
        "data": "None",
        "steps": "1. Launch the application from the home screen.\n2. Observe the splash screen display.\n3. Wait 2 seconds without user input.",
        "expected": "Splash screen renders the Malawi Service Connect logo and slogan, then transitions automatically to the Login Screen.",
        "post": "User is positioned on the Login Screen."
    },
    {
        "title": "Test Case 2: Splash Screen Interruption Resiliency",
        "id": "AUTH_SPLASH_002",
        "desc": "Verify that tapping the screen during the splash screen timeout does not interrupt auto-navigation or cause application instability.",
        "type": "Negative", "priority": "Low",
        "prereq": "Application is installed; launched on an Android device.",
        "data": "None",
        "steps": "1. Launch the application.\n2. Tap rapidly on the splash screen within the 2-second timeout window.",
        "expected": "App ignores screen taps during splash timeout and smoothly transitions to the Login Screen after 2 seconds.",
        "post": "User is positioned on the Login Screen."
    },
    {
        "title": "Test Case 3: Successful Customer Login",
        "id": "AUTH_LOGIN_001",
        "desc": "Verify that entering registered customer credentials logs the user in and navigates to the Customer Dashboard.",
        "type": "Positive", "priority": "High",
        "prereq": "App is installed and open on the Login Screen; customer account exists.",
        "data": "Username / Email: customer; Password: customer",
        "steps": "1. Enter 'customer' in the Username / Email field.\n2. Enter 'customer' in the Password field.\n3. Tap the 'Login' button.",
        "expected": "Login succeeds and navigates to the Customer Dashboard displaying 'Welcome back, Mary Phiri!'.",
        "post": "A customer session is initialized and user is on the Customer Dashboard."
    },
    {
        "title": "Test Case 4: Successful Service Provider Login",
        "id": "AUTH_LOGIN_002",
        "desc": "Verify that entering registered service provider credentials logs the user in and navigates to the Provider Portal.",
        "type": "Positive", "priority": "High",
        "prereq": "App is installed and open on the Login Screen; provider account exists.",
        "data": "Username / Email: service; Password: service",
        "steps": "1. Enter 'service' in the Username / Email field.\n2. Enter 'service' in the Password field.\n3. Tap the 'Login' button.",
        "expected": "Login succeeds and navigates to the Service Provider Portal displaying John Banda's dashboard.",
        "post": "A provider session is initialized and user is on the Provider Dashboard."
    },
    {
        "title": "Test Case 5: Successful System Admin Login",
        "id": "AUTH_LOGIN_003",
        "desc": "Verify that entering registered admin credentials logs the user in and navigates to the National Admin Portal.",
        "type": "Positive", "priority": "High",
        "prereq": "App is installed and open on the Login Screen; admin credentials pre-installed.",
        "data": "Username / Email: admin; Password: admin",
        "steps": "1. Enter 'admin' in the Username / Email field.\n2. Enter 'admin' in the Password field.\n3. Tap the 'Login' button.",
        "expected": "Login succeeds and navigates to the Admin Portal displaying 'Welcome, Admin'.",
        "post": "An admin session is initialized and user is on the Admin Portal."
    },
    {
        "title": "Test Case 6: Login with Incorrect Password",
        "id": "AUTH_LOGIN_004",
        "desc": "Verify that login fails and displays an error message when a valid username is entered with an incorrect password.",
        "type": "Negative", "priority": "High",
        "prereq": "App is open on the Login Screen.",
        "data": "Username / Email: customer; Password: WrongPassword123",
        "steps": "1. Enter 'customer' in the Username / Email field.\n2. Enter 'WrongPassword123' in the Password field.\n3. Tap the 'Login' button.",
        "expected": "Error message 'Invalid credentials. Please check your username and password.' is displayed; user remains on Login Screen.",
        "post": "No user session is created."
    },
    {
        "title": "Test Case 7: Login with Empty Input Fields",
        "id": "AUTH_LOGIN_005",
        "desc": "Verify that login is blocked and an error message is displayed when both username and password fields are left blank.",
        "type": "Negative", "priority": "High",
        "prereq": "App is open on the Login Screen.",
        "data": "Username / Email: (empty); Password: (empty)",
        "steps": "1. Leave Username / Email field empty.\n2. Leave Password field empty.\n3. Tap the 'Login' button.",
        "expected": "Error message 'Username and password cannot be empty!' is displayed in bold text; user remains on Login Screen.",
        "post": "No request is sent and no session is created."
    },
    {
        "title": "Test Case 8: Login with Unregistered Username",
        "id": "AUTH_LOGIN_006",
        "desc": "Verify that login fails when a username that is not registered in the system is entered.",
        "type": "Negative", "priority": "Medium",
        "prereq": "App is open on the Login Screen.",
        "data": "Username / Email: non_existent_user; Password: Password123",
        "steps": "1. Enter 'non_existent_user' in Username / Email field.\n2. Enter 'Password123' in Password field.\n3. Tap the 'Login' button.",
        "expected": "Error message 'Invalid credentials. Please check your username and password.' is displayed; user remains on Login Screen.",
        "post": "No session is created."
    },
    {
        "title": "Test Case 9: Login Credentials Whitespace Trimming",
        "id": "AUTH_LOGIN_007",
        "desc": "Verify that login succeeds when valid credentials are entered with leading or trailing whitespace.",
        "type": "Boundary", "priority": "Low",
        "prereq": "App is open on the Login Screen.",
        "data": "Username / Email: '  customer  '; Password: '  customer  '",
        "steps": "1. Enter '  customer  ' in Username / Email field.\n2. Enter '  customer  ' in Password field.\n3. Tap the 'Login' button.",
        "expected": "Whitespace is trimmed automatically and login succeeds, navigating to Customer Dashboard.",
        "post": "Customer session is created."
    },
    {
        "title": "Test Case 10: Successful Customer Account Sign-Up",
        "id": "AUTH_REGISTER_001",
        "desc": "Verify that a new customer can create an account by filling required personal details and selecting a district.",
        "type": "Positive", "priority": "High",
        "prereq": "App is open on the Sign Up Screen with 'Customer' tab selected.",
        "data": "Full Name: Kondwani Phiri; Email: k.phiri@msc.mw; Phone: 0991234567; District: Blantyre; Password: Pass123",
        "steps": "1. Tap 'Customer' tab.\n2. Enter Full Name, Email, Mobile Number, and Password.\n3. Select 'Blantyre' from District dropdown.\n4. Tap 'Sign Up'.",
        "expected": "Customer account is registered and user navigates directly to Customer Dashboard.",
        "post": "New customer profile is stored in local session state."
    },
    {
        "title": "Test Case 11: Successful Provider Account Sign-Up with Cert Upload",
        "id": "AUTH_REGISTER_002",
        "desc": "Verify that a service provider can register an account by filling trade details, certificate attachment, and initial service details.",
        "type": "Positive", "priority": "High",
        "prereq": "App is open on the Sign Up Screen with 'Service Provider' tab selected.",
        "data": "Full Name: Chifundo Kamwendo; Email: c.k@msc.mw; Phone: 0888123456; District: Mzuzu; Trade: Carpentry; Cert: TEVETA_Cert.pdf; Service: Furniture Repair; Price: MWK 10,000; Est: ~2 hrs; Password: Pass123",
        "steps": "1. Tap 'Service Provider' tab.\n2. Fill Full Name, Email, Mobile, District, Primary Trade, Cert Upload, First Service, Price, and Estimated Time.\n3. Enter Password.\n4. Tap 'Sign Up'.",
        "expected": "Provider account is registered and navigates to the Provider Portal.",
        "post": "New provider account and initial service offering are created."
    },
    {
        "title": "Test Case 12: Account Registration with Missing Required Fields",
        "id": "AUTH_REGISTER_003",
        "desc": "Verify that registration is blocked when mandatory input fields are left incomplete.",
        "type": "Negative", "priority": "Medium",
        "prereq": "App is open on the Sign Up Screen.",
        "data": "Full Name: (empty); Email: test@msc.mw; Password: (empty)",
        "steps": "1. Leave Full Name field empty.\n2. Enter Email address.\n3. Leave Password field empty.\n4. Tap 'Sign Up'.",
        "expected": "Registration is prevented; user remains on Sign Up screen.",
        "post": "No account is registered."
    },

    # CUSTOMER PORTAL
    {
        "title": "Test Case 13: View Customer Dashboard & Welcome Banner",
        "id": "CUST_HOME_001",
        "desc": "Verify that the Customer Dashboard displays a personalized welcome message with customer name, district, and service category grid.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer Mary Phiri is logged in.",
        "data": "None",
        "steps": "1. Navigate to Customer Dashboard.\n2. Observe top card and service categories grid.",
        "expected": "Dashboard displays 'Welcome back, Mary Phiri!', District 'Blantyre', and 8 category cards with '100+' count badges.",
        "post": "Dashboard UI is fully rendered."
    },
    {
        "title": "Test Case 14: Floating Search Action Button (FAB) Quick Navigation",
        "id": "CUST_HOME_002",
        "desc": "Verify that tapping the floating search magnifying glass FAB on the Customer Dashboard navigates to the Search tab.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Customer is on the Customer Dashboard.",
        "data": "None",
        "steps": "1. Scroll down the Customer Dashboard page.\n2. Tap the floating search magnifying glass button (FAB) at the bottom right corner.",
        "expected": "Screen transitions directly to the Search tab.",
        "post": "User is positioned on the Search tab."
    },
    {
        "title": "Test Case 15: Category Card Filter Navigation",
        "id": "CUST_HOME_003",
        "desc": "Verify that tapping any service category card on the dashboard navigates to the Search tab.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer is on the Customer Dashboard.",
        "data": "Category Card: Plumbing",
        "steps": "1. Locate 'Plumbing' card in Service Categories grid.\n2. Tap 'Plumbing' category card.",
        "expected": "App transitions directly to the Search tab displaying available plumbers.",
        "post": "Search tab is active."
    },
    {
        "title": "Test Case 16: Search Artisans by Service Keyword",
        "id": "CUST_SEARCH_001",
        "desc": "Verify that searching by trade or service keyword filters and displays matching artisan cards.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer is on the Search tab.",
        "data": "Search Query: 'Plumber'",
        "steps": "1. Enter 'Plumber' in the 'Search service or trade' input field.",
        "expected": "Search results filter in real-time displaying matching artisan cards (e.g. John Banda, Grace Mbewe).",
        "post": "Filtered artisan list is shown."
    },
    {
        "title": "Test Case 17: Filter Artisans by District Dropdown",
        "id": "CUST_SEARCH_002",
        "desc": "Verify that selecting a district from the district dropdown updates search results to show local artisans.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer is on the Search tab.",
        "data": "Selected District: Lilongwe",
        "steps": "1. Tap 'Search District' dropdown selector.\n2. Select 'Lilongwe' from district list.",
        "expected": "District dropdown updates to 'Lilongwe' and results refresh to display artisans in Lilongwe.",
        "post": "Artisan results reflect selected district."
    },
    {
        "title": "Test Case 18: Search with Non-Existent Service Keyword",
        "id": "CUST_SEARCH_003",
        "desc": "Verify that searching with an unsupported service keyword displays no matching artisan cards gracefully.",
        "type": "Negative", "priority": "Medium",
        "prereq": "Customer is on the Search tab.",
        "data": "Search Query: 'Aviation Pilot'",
        "steps": "1. Enter 'Aviation Pilot' in search input field.",
        "expected": "No artisan cards are rendered; list area clears gracefully without crash.",
        "post": "Empty search result state displayed."
    },
    {
        "title": "Test Case 19: Service-Level Provider Booking",
        "id": "CUST_BOOKING_001",
        "desc": "Verify that viewing a provider profile and tapping 'Book This Service' on a specific service confirms a booking request.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer is viewing John Banda's Provider Profile.",
        "data": "Service: Pipe Leak Repairs (MWK 5,000); Time: 09:00 - 11:00; Location: Near Market, Blantyre",
        "steps": "1. Tap 'Book This Service' next to Pipe Leak Repairs.\n2. Select time slot '09:00 - 11:00'.\n3. Enter landmark location.\n4. Tap 'Confirm Booking Request'.",
        "expected": "Booking is confirmed and listed under 'My Bookings' tab as Active/Pending.",
        "post": "Booking record added to customer's active bookings."
    },
    {
        "title": "Test Case 20: Mark Active Booking Complete",
        "id": "CUST_BOOKING_002",
        "desc": "Verify that tapping 'Mark Complete' on an active booking updates its status to Completed.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer has an Active booking under 'My Bookings'.",
        "data": "Booking ID: BK-101",
        "steps": "1. Navigate to 'My Bookings' tab.\n2. Locate active booking #BK-101.\n3. Tap 'Mark Complete' button.",
        "expected": "Booking status badge updates immediately to 'Completed' and renders 'Review Service' button.",
        "post": "Booking status set to Completed."
    },
    {
        "title": "Test Case 21: Cancel Pending Booking",
        "id": "CUST_BOOKING_003",
        "desc": "Verify that tapping 'Cancel' on a pending booking updates its status to Cancelled.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer has a Pending booking under 'My Bookings'.",
        "data": "Booking ID: BK-102",
        "steps": "1. Navigate to 'My Bookings' tab.\n2. Locate pending booking #BK-102.\n3. Tap 'Cancel' button.",
        "expected": "Booking status badge updates immediately to 'Cancelled'.",
        "post": "Booking status set to Cancelled."
    },
    {
        "title": "Test Case 22: Submit Review and Star Rating",
        "id": "CUST_BOOKING_004",
        "desc": "Verify that tapping 'Review Service' on a completed booking opens a popup dialog to submit star rating and feedback.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Customer has a Completed booking under 'My Bookings'.",
        "data": "Rating: 5 Stars; Review: 'Punctual and very clean work!'",
        "steps": "1. Locate completed booking.\n2. Tap 'Review Service' button.\n3. Select 5 stars in popup dialog.\n4. Enter review comment.\n5. Tap 'Submit Review'.",
        "expected": "Review popup closes, comment is stored, and rating displays on the booking card.",
        "post": "Review recorded for booking."
    },
    {
        "title": "Test Case 23: Prevent Duplicate Service Review Submission",
        "id": "CUST_BOOKING_005",
        "desc": "Verify that once a review is submitted for a completed booking, the 'Review Service' button is replaced by the submitted rating.",
        "type": "Negative", "priority": "Low",
        "prereq": "Customer has submitted a review for booking #BK-103.",
        "data": "None",
        "steps": "1. View booking #BK-103 under 'My Bookings' tab.",
        "expected": "'Review Service' button is no longer visible; submitted rating '★ 5/5' is displayed.",
        "post": "Duplicate review submission is prevented."
    },
    {
        "title": "Test Case 24: Modify Customer Profile Details",
        "id": "CUST_PROFILE_001",
        "desc": "Verify that modifying profile details and tapping 'Save Changes' updates profile and displays a popup success window.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Customer is on Client Profile tab.",
        "data": "Full Name: Mary Phiri Banda; Email: mary.banda@msc.mw; District: Lilongwe",
        "steps": "1. Update Full Name to 'Mary Phiri Banda'.\n2. Update Email address.\n3. Select 'Lilongwe' from District dropdown.\n4. Tap 'Save Changes'.",
        "expected": "Profile updates and popup window displaying 'Updated Successfully!' appears.",
        "post": "Customer profile state is updated."
    },
    {
        "title": "Test Case 25: Malawian Language Dropdown Selection",
        "id": "CUST_PROFILE_002",
        "desc": "Verify that selecting a Malawian language from the dropdown dynamically updates interface text labels.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Customer is on Client Profile tab.",
        "data": "Language Selection: Chichewa",
        "steps": "1. Tap Language dropdown button.\n2. Select 'Chichewa'.\n3. Navigate back to Home tab.",
        "expected": "Interface labels dynamically update to Chichewa (e.g., 'Pakhomo', 'Fufuza', 'Takulandilani').",
        "post": "Active language set to Chichewa."
    },
    {
        "title": "Test Case 26: Toggle Dark/Light Mode Theme",
        "id": "CUST_PROFILE_003",
        "desc": "Verify that toggling the Dark Mode switch transforms application colors to dark navy palette and toggling off restores light theme.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Customer is on Client Profile tab in default Light Mode.",
        "data": "None",
        "steps": "1. Toggle 'Dark Mode Theme' switch ON.\n2. Observe screen background transition to dark navy (#001D39).\n3. Toggle 'Dark Mode Theme' switch OFF.",
        "expected": "App background transitions smoothly to dark navy theme when ON, and returns to bright light theme (#BDD8E9 / White) when OFF.",
        "post": "Application theme matches selected switch state."
    },
    {
        "title": "Test Case 27: Customer Session Logout",
        "id": "CUST_PROFILE_004",
        "desc": "Verify that tapping 'Logout' ends customer session and redirects to the Login Screen.",
        "type": "Positive", "priority": "High",
        "prereq": "Customer is logged in and on Client Profile tab.",
        "data": "None",
        "steps": "1. Scroll down Profile tab.\n2. Tap red 'Logout' button.",
        "expected": "User session is cleared and app redirects to Login Screen.",
        "post": "User is on Login Screen."
    },

    # PROVIDER PORTAL
    {
        "title": "Test Case 28: Accept Incoming Booking Request",
        "id": "PROV_DASHBOARD_001",
        "desc": "Verify that tapping 'Accept' on a pending booking request updates job status to Accepted.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider John Banda is logged in with pending job #MSC-8842.",
        "data": "Job ID: MSC-8842",
        "steps": "1. View Provider Dashboard.\n2. Locate pending request #MSC-8842 from Mary Phiri.\n3. Tap 'Accept' button.",
        "expected": "Job status updates immediately to 'Accepted'.",
        "post": "Job #MSC-8842 status set to Accepted."
    },
    {
        "title": "Test Case 29: Decline Incoming Booking Request",
        "id": "PROV_DASHBOARD_002",
        "desc": "Verify that tapping 'Decline' on a pending booking request updates job status to Declined.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider John Banda is logged in with pending job.",
        "data": "Job ID: MSC-8842",
        "steps": "1. View Provider Dashboard.\n2. Locate pending request #MSC-8842.\n3. Tap 'Decline' button.",
        "expected": "Job status updates immediately to 'Declined'.",
        "post": "Job #MSC-8842 status set to Declined."
    },
    {
        "title": "Test Case 30: Mark Provider Job Completed",
        "id": "PROV_BOOKINGS_001",
        "desc": "Verify that tapping 'Mark Complete' on an active job under Provider Bookings updates status to Completed.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider is on Bookings tab with an active job.",
        "data": "Job ID: MSC-8849",
        "steps": "1. Navigate to 'Bookings' tab in Provider Portal.\n2. Locate job #MSC-8849.\n3. Tap 'Mark Complete' button.",
        "expected": "Job status updates to 'Completed'.",
        "post": "Job #MSC-8849 status set to Completed."
    },
    {
        "title": "Test Case 31: Mark Provider Job Incomplete",
        "id": "PROV_BOOKINGS_002",
        "desc": "Verify that tapping 'Incomplete' on an active job flags job status as Incomplete.",
        "type": "Negative", "priority": "Medium",
        "prereq": "Provider is on Bookings tab with an active job.",
        "data": "Job ID: MSC-8849",
        "steps": "1. Navigate to 'Bookings' tab in Provider Portal.\n2. Locate job #MSC-8849.\n3. Tap 'Incomplete' button.",
        "expected": "Job status updates to 'Incomplete'.",
        "post": "Job #MSC-8849 status set to Incomplete."
    },
    {
        "title": "Test Case 32: Configure Weekly Working Hours",
        "id": "PROV_AVAILABILITY_001",
        "desc": "Verify that toggling day switches under Weekly Working Hours updates active/unavailable badges and time ranges.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider is on Availability tab.",
        "data": "Sunday Toggle: ON",
        "steps": "1. Navigate to 'Availability' tab.\n2. Observe Mon-Sat set to Active/Half Day.\n3. Toggle Sunday switch ON.",
        "expected": "Sunday badge updates from 'Unavailable' to 'Active' and renders time pickers (08:00 - 17:00).",
        "post": "Sunday working hours enabled."
    },
    {
        "title": "Test Case 33: Block Time Slot for Private Work",
        "id": "PROV_AVAILABILITY_002",
        "desc": "Verify that entering blocking details and tapping '+ Block Time Slot' saves blocked slot and displays confirmation message.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider is on Availability tab.",
        "data": "Date: 10 October 2026; Time: 11:00 AM - 13:00 PM; Reason: Private emergency repair off-platform",
        "steps": "1. Scroll down Availability tab to 'Block Time' section.\n2. Fill Date, Time Range, and Blocking Reason.\n3. Tap '+ Block Time Slot / Save Availability'.",
        "expected": "Confirmation message 'Availability settings updated successfully!' is displayed in bold text.",
        "post": "Blocked time slot saved."
    },
    {
        "title": "Test Case 34: Block Time Slot with Invalid Date Format",
        "id": "PROV_AVAILABILITY_003",
        "desc": "Verify that submitting blocked slot with corrupted date text does not corrupt availability schedule.",
        "type": "Boundary", "priority": "Low",
        "prereq": "Provider is on Availability tab.",
        "data": "Date: INVALID_DATE_99999",
        "steps": "1. Enter 'INVALID_DATE_99999' in Date field.\n2. Tap '+ Block Time Slot / Save Availability'.",
        "expected": "System handles non-standard date input gracefully without application crash.",
        "post": "Schedule integrity maintained."
    },
    {
        "title": "Test Case 35: Add Service to Provider Catalog",
        "id": "PROV_SERVICES_001",
        "desc": "Verify that tapping '+ Add Service' opens popup dialog to add service title, price, description, and time estimate.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider is on Services tab.",
        "data": "Title: Geyser Inspection; Price: MWK 12,000; Desc: Geyser element check; Est: ~1 hr",
        "steps": "1. Navigate to 'Services' tab.\n2. Tap '+ Add Service' button.\n3. Enter Title, Price, and Description in popup dialog.\n4. Tap 'Add'.",
        "expected": "Popup closes and 'Geyser Inspection' card is added to catalog with time estimate '~1-2 hrs'.",
        "post": "New service added to provider catalog."
    },
    {
        "title": "Test Case 36: Edit Service Title and Price",
        "id": "PROV_SERVICES_002",
        "desc": "Verify that tapping 'Edit' on a catalog service updates its title, price, and description.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Provider is on Services tab with 'Pipe Leak Repairs' listed.",
        "data": "Updated Price: MWK 6,500",
        "steps": "1. Tap 'Edit' on Pipe Leak Repairs card.\n2. Update Price to 'MWK 6,500' in popup dialog.\n3. Tap 'Save'.",
        "expected": "Dialog closes and Pipe Leak Repairs card displays updated price 'MWK 6,500'.",
        "post": "Service price updated."
    },
    {
        "title": "Test Case 37: Remove Service from Catalog",
        "id": "PROV_SERVICES_003",
        "desc": "Verify that tapping 'Remove' deletes the selected service card from the catalog.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Provider is on Services tab with catalog services.",
        "data": "Target: Water Tank & Booster Setup",
        "steps": "1. Locate 'Water Tank & Booster Setup' card.\n2. Tap 'Remove' button.",
        "expected": "Service card is deleted immediately from the catalog list.",
        "post": "Service removed from provider catalog."
    },
    {
        "title": "Test Case 38: Renew Provider Monthly Subscription",
        "id": "PROV_SUBSCRIPTION_001",
        "desc": "Verify that tapping 'Renew / Manage Subscription' extends subscription renewal date and displays success message.",
        "type": "Positive", "priority": "High",
        "prereq": "Provider is on Subscription tab with active MWK 3,000 plan.",
        "data": "None",
        "steps": "1. Navigate to 'Sub' tab in Provider Portal.\n2. Tap 'Renew / Manage Subscription' button.",
        "expected": "Success message 'Subscription renewed successfully until 1 December 2026!' appears.",
        "post": "Provider subscription renewal extended."
    },

    # ADMIN PORTAL
    {
        "title": "Test Case 39: Inspect Provider TEVETA & ID Certifications",
        "id": "ADM_VETTING_001",
        "desc": "Verify that tapping 'Inspect Certifications' opens popup dialog displaying TEVETA certificate ID and National ID details.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Vetting tab with pending provider Blessings Phiri.",
        "data": "None",
        "steps": "1. View Vetting tab in Admin Portal.\n2. Locate Blessings Phiri.\n3. Tap 'Inspect Certifications' button.",
        "expected": "Popup dialog opens displaying 'TEVETA Cert #MW-EL-9921 [TEVETA Certified]' and 'National ID #MW-991823 [Verified]'.",
        "post": "Certification inspection dialog displayed."
    },
    {
        "title": "Test Case 40: Approve Provider Registration Audit",
        "id": "ADM_VETTING_002",
        "desc": "Verify that tapping 'Approve' on a pending provider audit updates status to Approved.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Vetting tab with pending provider.",
        "data": "Target: Blessings Phiri",
        "steps": "1. Locate Blessings Phiri card on Vetting tab.\n2. Tap 'Approve' button.",
        "expected": "Status badge updates immediately to 'Approved'.",
        "post": "Provider status set to Approved."
    },
    {
        "title": "Test Case 41: Reject Provider Registration Audit",
        "id": "ADM_VETTING_003",
        "desc": "Verify that tapping 'Reject' on a pending provider audit updates status to Rejected.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Vetting tab with pending provider.",
        "data": "Target: Chifundo Kamwendo",
        "steps": "1. Locate Chifundo Kamwendo card on Vetting tab.\n2. Tap 'Reject' button.",
        "expected": "Status badge updates immediately to 'Rejected'.",
        "post": "Provider status set to Rejected."
    },
    {
        "title": "Test Case 42: Search User Accounts by Name or Email",
        "id": "ADM_USERS_001",
        "desc": "Verify that searching by name or email filters user account list in real-time.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Users & Reports tab.",
        "data": "Search Query: 'John'",
        "steps": "1. Navigate to 'Users' tab.\n2. Enter 'John' in 'Search users by name or email' input field.",
        "expected": "User list filters in real-time displaying John Banda (Provider).",
        "post": "Filtered user list displayed."
    },
    {
        "title": "Test Case 43: Ban and Unban User Account",
        "id": "ADM_USERS_002",
        "desc": "Verify that tapping 'Ban User' toggles account status to BANNED and tapping again restores active state.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Users tab.",
        "data": "Target User: John Banda",
        "steps": "1. Locate John Banda card.\n2. Tap 'Ban User' button.\n3. Observe status badge update to 'BANNED'.\n4. Tap 'Unban' button.",
        "expected": "Account status updates to 'BANNED' when banned, and reverts to 'Service Provider' when unbanned.",
        "post": "User ban state toggled as expected."
    },
    {
        "title": "Test Case 44: Delete User Account Permanently",
        "id": "ADM_USERS_003",
        "desc": "Verify that tapping 'Delete Account' removes user account permanently from system user list.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Users tab with user list.",
        "data": "Target User: Patrick Kamwendo",
        "steps": "1. Locate Patrick Kamwendo card.\n2. Tap 'Delete Account' button.",
        "expected": "User card is removed permanently from system account list.",
        "post": "User account deleted."
    },
    {
        "title": "Test Case 45: Inspect Client Complaints and Reports",
        "id": "ADM_USERS_004",
        "desc": "Verify that tapping 'View Reports' on a flagged user opens popup dialog displaying complaint details.",
        "type": "Positive", "priority": "Medium",
        "prereq": "Admin is on Users tab with flagged user (reports > 0).",
        "data": "Flagged User: Blessings Phiri (2 reports)",
        "steps": "1. Locate Blessings Phiri card.\n2. Tap 'View Reports' button.",
        "expected": "Popup dialog opens displaying client complaint details ('Incomplete service delivery report').",
        "post": "Complaint details popup displayed."
    },
    {
        "title": "Test Case 46: Add New System Admin Credentials",
        "id": "ADM_SETTINGS_001",
        "desc": "Verify that tapping '+ Add New System Admin' opens popup dialog to specify new admin username/password and confirms creation.",
        "type": "Positive", "priority": "High",
        "prereq": "Admin is on Admin Settings tab.",
        "data": "New Admin Username: super_admin; New Admin Password: AdminPass123",
        "steps": "1. Navigate to 'Settings' tab in Admin Portal.\n2. Tap '+ Add New System Admin' button.\n3. Enter Username 'super_admin' and Password 'AdminPass123'.\n4. Tap 'Save Admin'.",
        "expected": "Popup closes and success message 'New Admin added successfully!' is displayed.",
        "post": "New admin account registered."
    },
    {
        "title": "Test Case 47: Add System Admin with Empty Fields",
        "id": "ADM_SETTINGS_002",
        "desc": "Verify that submitting new admin dialog with blank inputs does not corrupt admin user list.",
        "type": "Negative", "priority": "Medium",
        "prereq": "Admin is on Admin Settings tab with 'Add System Admin' dialog open.",
        "data": "Username: (empty); Password: (empty)",
        "steps": "1. Tap '+ Add New System Admin'.\n2. Leave Username and Password fields empty.\n3. Tap 'Cancel'.",
        "expected": "Dialog cancels cleanly without creating incomplete admin user account.",
        "post": "Admin list unchanged."
    }
]

for idx, tc in enumerate(test_cases_list):
    p_h = doc.add_paragraph()
    r_h = p_h.add_run(tc["title"])
    r_h.font.name = "Calibri"
    r_h.font.size = Pt(12)
    r_h.font.bold = True
    r_h.font.color.rgb = RGBColor(0, 0, 0)
    p_h.paragraph_format.space_before = Pt(12)
    p_h.paragraph_format.space_after = Pt(4)

    # Standard Word table with standard borders and NO custom color shading
    tbl = doc.add_table(rows=10, cols=2)
    set_table_borders(tbl)

    tc_fields = [
        ("Test Case ID", tc["id"]),
        ("Description", tc["desc"]),
        ("Test Type", tc["type"]),
        ("Priority", tc["priority"]),
        ("Prerequisites", tc["prereq"]),
        ("Test Data", tc["data"]),
        ("Test Steps", tc["steps"]),
        ("Expected Result", tc["expected"]),
        ("Post-conditions", tc["post"]),
        ("Status", "") # BLANK STATUS for lecturer execution!
    ]

    for row_idx, (f_name, f_val) in enumerate(tc_fields):
        row_cells = tbl.rows[row_idx].cells
        row_cells[0].text = f_name
        row_cells[1].text = f_val
        for col_idx, cell in enumerate(row_cells):
            for p in cell.paragraphs:
                for r in p.runs:
                    r.font.name = "Calibri"
                    r.font.size = Pt(10)
                    r.font.color.rgb = RGBColor(0, 0, 0)
                    if col_idx == 0:
                        r.font.bold = True
                    if f_name == "Test Case ID":
                        r.font.bold = True

    doc.add_paragraph().paragraph_format.space_after = Pt(8)

save_path = r"C:\Users\Administrator\AndroidStudioProjects\MalawiServiceConnect1\Mobile_App_Test_Cases.docx"
doc.save(save_path)
print("Mobile_App_Test_Cases.docx generated successfully at:", save_path)
