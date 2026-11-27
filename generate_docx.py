import docx
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
import os

def create_document():
    doc = docx.Document()

    # Page setup
    for section in doc.sections:
        section.top_margin = Inches(1)
        section.bottom_margin = Inches(1)
        section.left_margin = Inches(1)
        section.right_margin = Inches(1)

    # Title
    title = doc.add_heading('Mobile Application Test Cases & Design Documentation', level=0)
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER

    # Subtitle / Project Info
    doc.add_heading('Project Information', level=1)

    table_info = doc.add_table(rows=6, cols=2)
    table_info.alignment = WD_TABLE_ALIGNMENT.CENTER
    info_data = [
        ("Student Name", "Thokozani Lwanda"),
        ("Student ID", "BSC-COM-28-22"),
        ("Application Name", "PocketWise"),
        ("Target Platform", "Android (Jetpack Compose / Kotlin)"),
        ("Date", "25/OCT/2026"),
        ("Template Version", "1.0")
    ]
    for i, (k, v) in enumerate(info_data):
        row = table_info.rows[i]
        row.cells[0].text = k
        row.cells[1].text = v
        for p in row.cells[0].paragraphs:
            for run in p.runs:
                run.bold = True

    doc.add_paragraph()

    # Section: Executive Summary & Scope
    doc.add_heading('1. Executive Summary & Scope', level=1)
    doc.add_paragraph(
        "This document contains comprehensive test case design for PocketWise, a modern personal finance tracking "
        "application built for Android using Kotlin and Jetpack Compose. This submission is strictly a test-design artifact "
        "and does not execute tests. It covers all core features including onboarding, PIN security, transaction management "
        "(income and expenses), history filtering, financial summaries, settings, and budget warning notifications."
    )

    # Section: Features Covered
    doc.add_heading('2. Features Covered', level=1)
    features = [
        ("F1: Splash Screen & Auto-Routing", "Automatic routing based on setup and lock states."),
        ("F2: Onboarding & Initial Setup", "User profile creation, monthly budget configuration, and currency selection."),
        ("F3: PIN Security Lock & Unlock", "4-digit PIN authentication protecting application access."),
        ("F4: Home Dashboard & Overview", "Financial overview displaying balance, income, expenses, and recent transactions."),
        ("F5: Add Expense Transaction", "Recording expenses with amount, category, note, and date."),
        ("F6: Add Income Transaction", "Recording income with amount, category, note, and date."),
        ("F7: Edit & Delete Transaction", "Modifying or removing existing financial records."),
        ("F8: Transaction History & Filtering", "Comprehensive transaction list with month and category filters."),
        ("F9: Financial Summary & Analytics", "Visual breakdowns and category spending analysis."),
        ("F10: Settings & Preferences", "Managing user profile, budget limits, currency, and security."),
        ("F11: Premium Upgrade", "Showcasing and processing premium subscription upgrades."),
        ("F12: Budget Warning Banner", "Alerting users when spending approaches or exceeds budget limits.")
    ]
    for name, desc in features:
        p = doc.add_paragraph(style='List Bullet')
        run = p.add_run(f"{name}: ")
        run.bold = True
        p.add_run(desc)

    doc.add_paragraph()

    # Section: Detailed Test Cases (Presented in Proper Tables)
    doc.add_heading('3. Detailed Test Cases', level=1)
    doc.add_paragraph("Each test case is structured below in a standardized tabular format containing all required test design attributes:")

    test_cases = [
        {
            "id": "AUTH_SPLASH_001",
            "desc": "Verify that the splash screen correctly navigates to onboarding for first-time users.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "App is freshly installed with no prior user setup.",
            "test_data": "None",
            "steps": [
                "Launch the PocketWise application from device launcher.",
                "Observe the Splash Screen animation.",
                "Wait for the timeout duration to complete."
            ],
            "expected_result": "App automatically navigates to the Onboarding screen.",
            "post_conditions": "User is presented with the onboarding setup form."
        },
        {
            "id": "AUTH_SPLASH_002",
            "desc": "Verify that the splash screen handles database initialization failure gracefully without crashing.",
            "type": "Negative",
            "priority": "Medium",
            "prerequisites": "Corrupted local storage state or database access error.",
            "test_data": "None",
            "steps": [
                "Launch the application.",
                "Simulate repository initialization failure during splash check."
            ],
            "expected_result": "App catches the exception and displays an appropriate fallback state or error message.",
            "post_conditions": "Application does not crash abruptly."
        },
        {
            "id": "AUTH_ONBOARD_001",
            "desc": "Verify that completing the onboarding form with valid name, budget, and currency saves preferences and opens the home screen.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "User is on the Onboarding screen.",
            "test_data": "Name: John Doe, Budget: 50000.0, Currency: USD",
            "steps": [
                "Enter 'John Doe' into the name input field.",
                "Enter '50000' into the monthly budget input field.",
                "Select 'USD' from currency options.",
                "Tap the 'Get Started' button."
            ],
            "expected_result": "Preferences are persisted successfully, setup flag is set to true, and app navigates to Home screen.",
            "post_conditions": "User preferences are stored in SharedPreferences and Home screen is displayed."
        },
        {
            "id": "AUTH_ONBOARD_002",
            "desc": "Verify that submitting onboarding with empty username shows validation error.",
            "type": "Negative",
            "priority": "Medium",
            "prerequisites": "User is on the Onboarding screen.",
            "test_data": "Name: [Empty], Budget: 50000.0, Currency: USD",
            "steps": [
                "Leave name field blank.",
                "Enter valid budget and currency.",
                "Tap 'Get Started'."
            ],
            "expected_result": "Validation error is shown prompting user to enter a valid name; navigation does not occur.",
            "post_conditions": "User remains on Onboarding screen."
        },
        {
            "id": "AUTH_ONBOARD_003",
            "desc": "Verify that entering boundary values for monthly budget is handled correctly.",
            "type": "Boundary",
            "priority": "Medium",
            "prerequisites": "User is on the Onboarding screen.",
            "test_data": "Name: Alice, Budget: 0.0, Currency: MWK",
            "steps": [
                "Enter valid name.",
                "Enter budget value of 0.0.",
                "Tap 'Get Started'."
            ],
            "expected_result": "System accepts valid numerical budget boundary (0.0) or prompts appropriately if minimum is required.",
            "post_conditions": "Setup completes or handles zero budget boundary."
        },
        {
            "id": "AUTH_PIN_001",
            "desc": "Verify that entering the correct PIN unlocks the application and navigates to the home screen.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "PIN lock is enabled and app is in locked state.",
            "test_data": "Correct PIN: 1234",
            "steps": [
                "Launch app while PIN lock is active.",
                "Enter '1234' on the PinLockScreen keypad."
            ],
            "expected_result": "PIN matches stored code, unlocked state becomes true, and app navigates to Home screen.",
            "post_conditions": "App is unlocked and main dashboard is displayed."
        },
        {
            "id": "AUTH_PIN_002",
            "desc": "Verify that entering an incorrect PIN displays an error message and keeps the app locked.",
            "type": "Negative",
            "priority": "High",
            "prerequisites": "PIN lock is enabled and app is in locked state.",
            "test_data": "Incorrect PIN: 9999",
            "steps": [
                "Launch app while PIN lock is active.",
                "Enter incorrect PIN '9999'."
            ],
            "expected_result": "PIN check fails, error message is displayed, and app remains on PinLockScreen.",
            "post_conditions": "App remains locked."
        },
        {
            "id": "AUTH_PIN_003",
            "desc": "Verify that entering exactly 4 digits for the PIN code is accepted during setup.",
            "type": "Boundary",
            "priority": "Medium",
            "prerequisites": "User is configuring PIN in Settings.",
            "test_data": "PIN: 5678",
            "steps": [
                "Navigate to Settings -> PIN Lock.",
                "Enter a 4-digit PIN '5678'.",
                "Save PIN."
            ],
            "expected_result": "System successfully registers the 4-digit PIN code.",
            "post_conditions": "PIN lock is activated."
        },
        {
            "id": "DASH_HOME_001",
            "desc": "Verify that the home dashboard accurately displays total balance, income, expenses, and recent transactions.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "User is authenticated and has existing income and expense transactions.",
            "test_data": "Income: $1000, Expense: $250",
            "steps": [
                "Navigate to Home screen.",
                "Observe balance card, income/expense summaries, and recent transactions list."
            ],
            "expected_result": "Dashboard displays correct computed balance ($750), income ($1000), expenses ($250), and recent transactions.",
            "post_conditions": "Home dashboard is rendered accurately."
        },
        {
            "id": "DASH_HOME_002",
            "desc": "Verify that the home dashboard displays zero/empty state correctly when no transactions exist.",
            "type": "Negative",
            "priority": "Low",
            "prerequisites": "New account with zero transactions.",
            "test_data": "None",
            "steps": [
                "Complete onboarding with zero initial transactions.",
                "View Home screen."
            ],
            "expected_result": "Dashboard displays 0.00 for balances and an empty state message for recent transactions.",
            "post_conditions": "Empty state is displayed properly."
        },
        {
            "id": "TRANS_ADD_EXP_001",
            "desc": "Verify that adding a valid expense transaction successfully persists it in the database and updates budget totals.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "User is on Home screen.",
            "test_data": "Amount: 75.0, Category: Food, Note: Groceries, Date: 25 Oct 2026",
            "steps": [
                "Tap 'Add Expense' button.",
                "Enter amount '75.0'.",
                "Select category 'Food'.",
                "Enter note 'Groceries'.",
                "Tap 'Save'."
            ],
            "expected_result": "Transaction is inserted into Room database, navigation pops back, and home screen updates totals.",
            "post_conditions": "Expense record is saved and visible in transaction history."
        },
        {
            "id": "TRANS_ADD_EXP_002",
            "desc": "Verify that entering a negative or non-numeric amount for an expense shows a validation error.",
            "type": "Negative",
            "priority": "High",
            "prerequisites": "User is on AddExpenseScreen.",
            "test_data": "Amount: -50.0 or 'abc'",
            "steps": [
                "Enter invalid amount '-50.0' or text 'abc'.",
                "Tap 'Save'."
            ],
            "expected_result": "Validation prevents saving and displays an error message.",
            "post_conditions": "Transaction is not saved."
        },
        {
            "id": "TRANS_ADD_EXP_003",
            "desc": "Verify that entering an expense amount of 0.01 (minimum boundary) is saved correctly.",
            "type": "Boundary",
            "priority": "Medium",
            "prerequisites": "User is on AddExpenseScreen.",
            "test_data": "Amount: 0.01, Category: Other",
            "steps": [
                "Enter amount '0.01'.",
                "Select category 'Other'.",
                "Tap 'Save'."
            ],
            "expected_result": "System successfully saves the minimum boundary amount.",
            "post_conditions": "Expense of 0.01 is recorded."
        },
        {
            "id": "TRANS_ADD_INC_001",
            "desc": "Verify that adding a valid income transaction successfully persists it in the database and updates totals.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "User is on Home screen.",
            "test_data": "Amount: 1500.0, Category: Salary, Note: October Pay",
            "steps": [
                "Tap 'Add Income' button.",
                "Enter amount '1500.0'.",
                "Select category 'Salary'.",
                "Enter note 'October Pay'.",
                "Tap 'Save'."
            ],
            "expected_result": "Income transaction is persisted, totals update, and screen pops back to Home.",
            "post_conditions": "Income record added."
        },
        {
            "id": "TRANS_ADD_INC_002",
            "desc": "Verify that submitting an income transaction with empty category shows validation error.",
            "type": "Negative",
            "priority": "Medium",
            "prerequisites": "User is on AddIncomeScreen.",
            "test_data": "Amount: 500.0, Category: [Empty]",
            "steps": [
                "Enter valid amount.",
                "Leave category unselected/empty.",
                "Tap 'Save'."
            ],
            "expected_result": "Validation error prompts user to select a category.",
            "post_conditions": "Income not saved."
        },
        {
            "id": "TRANS_EDIT_001",
            "desc": "Verify that editing an existing transaction updates its details correctly in the database and UI.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "At least one transaction exists in the system.",
            "test_data": "Updated Amount: 90.0, Updated Note: Supermarket",
            "steps": [
                "Tap on an existing transaction from Home or Transactions screen.",
                "Modify amount to '90.0' and note to 'Supermarket'.",
                "Tap 'Save'."
            ],
            "expected_result": "Transaction record is updated in Room database with new values.",
            "post_conditions": "Updated transaction reflects correctly across lists and summaries."
        },
        {
            "id": "TRANS_EDIT_002",
            "desc": "Verify that attempting to edit a non-existent transaction ID handles gracefully.",
            "type": "Negative",
            "priority": "Low",
            "prerequisites": "Invalid ID passed to EditTransactionScreen.",
            "test_data": "Transaction ID: 99999",
            "steps": [
                "Open edit screen with invalid ID.",
                "Attempt to modify and save."
            ],
            "expected_result": "System handles non-existent ID gracefully without crashing.",
            "post_conditions": "No invalid records created."
        },
        {
            "id": "TRANS_EDIT_003",
            "desc": "Verify that deleting a transaction removes it from the list and database.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "User is on EditTransactionScreen for an existing transaction.",
            "test_data": "None",
            "steps": [
                "Tap the Delete button.",
                "Confirm deletion."
            ],
            "expected_result": "Transaction is deleted from database and list updates immediately.",
            "post_conditions": "Record is removed."
        },
        {
            "id": "TRANS_HIST_001",
            "desc": "Verify that the transaction history screen displays all recorded transactions sorted by date.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "Multiple transactions recorded.",
            "test_data": "None",
            "steps": [
                "Navigate to Transactions screen via bottom navigation bar."
            ],
            "expected_result": "All transactions are displayed in chronological or reverse-chronological order.",
            "post_conditions": "History view rendered."
        },
        {
            "id": "TRANS_HIST_002",
            "desc": "Verify that filtering transactions by month and category shows the correct subset of results.",
            "type": "Positive",
            "priority": "Medium",
            "prerequisites": "Transactions exist across multiple months and categories.",
            "test_data": "Filter Month: October 2026, Category: Food",
            "steps": [
                "Open Transactions screen.",
                "Select filter for 'October 2026'.",
                "Select category filter 'Food'."
            ],
            "expected_result": "List updates to display only Food transactions occurring in October 2026.",
            "post_conditions": "Filtered view displayed."
        },
        {
            "id": "SUMM_VIEW_001",
            "desc": "Verify that the summary screen accurately computes total income and total expenses.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "Recorded income and expense transactions exist.",
            "test_data": "None",
            "steps": [
                "Navigate to Summary screen via bottom navigation bar."
            ],
            "expected_result": "Summary screen displays accurate totals for income, expenses, and net savings.",
            "post_conditions": "Summary metrics displayed."
        },
        {
            "id": "SUMM_VIEW_002",
            "desc": "Verify that summary calculation handles empty dataset without division-by-zero crashes.",
            "type": "Negative",
            "priority": "Medium",
            "prerequisites": "Zero transactions in database.",
            "test_data": "None",
            "steps": [
                "Navigate to Summary screen with empty database."
            ],
            "expected_result": "Summary screen displays zero values gracefully without throwing exceptions.",
            "post_conditions": "No crashes."
        },
        {
            "id": "SETT_PREF_001",
            "desc": "Verify that modifying currency or monthly budget in settings updates preferences successfully.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "User is on Settings screen.",
            "test_data": "New Budget: 75000.0, New Currency: EUR",
            "steps": [
                "Navigate to Settings screen.",
                "Update monthly budget and currency.",
                "Save changes."
            ],
            "expected_result": "Preferences update immediately and reflect across the app.",
            "post_conditions": "New preferences stored."
        },
        {
            "id": "SETT_PREF_002",
            "desc": "Verify that entering invalid budget format in settings displays validation error.",
            "type": "Negative",
            "priority": "Medium",
            "prerequisites": "User is on Settings screen.",
            "test_data": "Invalid Budget: 'xyz'",
            "steps": [
                "Enter non-numeric budget string.",
                "Attempt to save."
            ],
            "expected_result": "Validation error prevents saving invalid budget format.",
            "post_conditions": "Budget remains unchanged."
        },
        {
            "id": "SETT_DATA_001",
            "desc": "Verify that exporting transactions as CSV works successfully for premium users.",
            "type": "Positive",
            "priority": "Medium",
            "prerequisites": "User is on Settings screen with Premium status active.",
            "test_data": "None",
            "steps": [
                "Navigate to Settings screen.",
                "Tap 'Export Data'."
            ],
            "expected_result": "Message dialog confirms successful CSV export.",
            "post_conditions": "Export dialog displayed."
        },
        {
            "id": "SETT_DATA_002",
            "desc": "Verify that creating a local offline backup works from settings.",
            "type": "Positive",
            "priority": "Low",
            "prerequisites": "User is on Settings screen.",
            "test_data": "None",
            "steps": [
                "Navigate to Settings screen.",
                "Tap 'Backup Data'."
            ],
            "expected_result": "Message dialog confirms offline backup created successfully.",
            "post_conditions": "Backup confirmation shown."
        },
        {
            "id": "SETT_CUST_001",
            "desc": "Verify that free users tapping custom categories are redirected to the premium upgrade screen.",
            "type": "Positive",
            "priority": "Medium",
            "prerequisites": "User is on Settings screen as a free user.",
            "test_data": "None",
            "steps": [
                "Navigate to Settings screen.",
                "Tap 'Custom Categories'."
            ],
            "expected_result": "App navigates to Premium screen to prompt upgrade.",
            "post_conditions": "Premium screen opened."
        },
        {
            "id": "PREM_UPG_001",
            "desc": "Verify that tapping upgrade on the premium screen triggers the upgrade completion flow.",
            "type": "Positive",
            "priority": "Medium",
            "prerequisites": "User is on Premium screen.",
            "test_data": "None",
            "steps": [
                "Navigate to Premium screen.",
                "Tap 'Upgrade Now'."
            ],
            "expected_result": "Upgrade status is updated to true and screen pops back or confirms activation.",
            "post_conditions": "User account marked as premium."
        },
        {
            "id": "PREM_AD_001",
            "desc": "Verify that banner ads display for free users and are hidden for premium users.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "App is running with free user status.",
            "test_data": "None",
            "steps": [
                "View Home screen as free user.",
                "Upgrade to premium and view Home screen."
            ],
            "expected_result": "Banner ad card is visible for free users and hidden for premium users.",
            "post_conditions": "Ad visibility adapts to premium state."
        },
        {
            "id": "DASH_BUDGET_001",
            "desc": "Verify that the budget warning banner displays when expenses exceed the monthly budget threshold.",
            "type": "Positive",
            "priority": "High",
            "prerequisites": "Total expenses exceed monthly budget.",
            "test_data": "Budget: 1000, Total Expenses: 1100",
            "steps": [
                "Add expenses surpassing monthly budget limit.",
                "Navigate to Home screen."
            ],
            "expected_result": "Budget warning banner is rendered alerting the user of budget overrun.",
            "post_conditions": "Warning visible on dashboard."
        }
    ]

    for tc in test_cases:
        # Heading for each test case
        doc.add_heading(f"Test Case: {tc['id']}", level=2)

        table = doc.add_table(rows=10, cols=2)
        table.alignment = WD_TABLE_ALIGNMENT.CENTER

        rows_data = [
            ("Test ID", tc['id']),
            ("Description", tc['desc']),
            ("Test Type", tc['type']),
            ("Priority", tc['priority']),
            ("Prerequisites", tc['prerequisites']),
            ("Test Data", tc['test_data']),
            ("Test Steps", "\n".join([f"{idx+1}. {step}" for idx, step in enumerate(tc['steps'])])),
            ("Expected Result", tc['expected_result']),
            ("Post-conditions", tc['post_conditions']),
            ("Status", "")
        ]

        for idx, (label, val) in enumerate(rows_data):
            row = table.rows[idx]
            row.cells[0].text = label
            row.cells[1].text = val
            for p in row.cells[0].paragraphs:
                for run in p.runs:
                    run.bold = True

        for row in table.rows:
            for cell in row.cells:
                for paragraph in cell.paragraphs:
                    paragraph.paragraph_format.space_before = Pt(2)
                    paragraph.paragraph_format.space_after = Pt(2)

        doc.add_paragraph()

    # Section: Feature-to-Test-Case Traceability Matrix
    doc.add_heading('4. Feature-to-Test-Case Traceability Matrix', level=1)
    doc.add_paragraph("The following matrix maps each system feature to its corresponding test cases:")

    trace_table = doc.add_table(rows=13, cols=3)
    trace_table.alignment = WD_TABLE_ALIGNMENT.CENTER

    headers = ["Feature Code", "Feature Name", "Mapped Test Case IDs"]
    hdr_cells = trace_table.rows[0].cells
    for i, h in enumerate(headers):
        hdr_cells[i].text = h
        for p in hdr_cells[i].paragraphs:
            for run in p.runs:
                run.bold = True

    trace_data = [
        ("F1", "Splash Screen & Auto-Routing", "AUTH_SPLASH_001, AUTH_SPLASH_002"),
        ("F2", "Onboarding & Initial Setup", "AUTH_ONBOARD_001, AUTH_ONBOARD_002, AUTH_ONBOARD_003"),
        ("F3", "PIN Security Lock & Unlock", "AUTH_PIN_001, AUTH_PIN_002, AUTH_PIN_003"),
        ("F4", "Home Dashboard & Overview", "DASH_HOME_001, DASH_HOME_002"),
        ("F5", "Add Expense Transaction", "TRANS_ADD_EXP_001, TRANS_ADD_EXP_002, TRANS_ADD_EXP_003"),
        ("F6", "Add Income Transaction", "TRANS_ADD_INC_001, TRANS_ADD_INC_002"),
        ("F7", "Edit & Delete Transaction", "TRANS_EDIT_001, TRANS_EDIT_002, TRANS_EDIT_003"),
        ("F8", "Transaction History & Filtering", "TRANS_HIST_001, TRANS_HIST_002"),
        ("F9", "Financial Summary & Analytics", "SUMM_VIEW_001, SUMM_VIEW_002"),
        ("F10", "Settings, Preferences & Data", "SETT_PREF_001, SETT_PREF_002, SETT_DATA_001, SETT_DATA_002, SETT_CUST_001"),
        ("F11", "Premium Upgrade & Ad Removal", "PREM_UPG_001, PREM_AD_001"),
        ("F12", "Budget Warning Banner", "DASH_BUDGET_001")
    ]

    for idx, (code, name, tcs) in enumerate(trace_data):
        row = trace_table.rows[idx + 1]
        row.cells[0].text = code
        row.cells[1].text = name
        row.cells[2].text = tcs

    # Save to file, handling permission error if file is open in Word
    output_filename = "Mobile_App_Test_Cases.docx"
    try:
        doc.save(output_filename)
        print(f"Document successfully created: {output_filename}")
    except PermissionError:
        output_filename = "Mobile_App_Test_Cases_Updated.docx"
        doc.save(output_filename)
        print(f"Original file was locked. Document successfully saved as: {output_filename}")

if __name__ == "__main__":
    create_document()
