package com.example.ui.localization

enum class AppLanguage(val code: String, val displayName: String) {
    BANGLA("bn", "বাংলা"),
    ENGLISH("en", "English")
}

object Strings {
    private val bnMap = mapOf(
        "app_name" to "প্রবাসী স্মার্ট ডায়েরী",
        "dashboard" to "ড্যাশবোর্ড",
        "expenses" to "খরচ",
        "documents" to "ডকুমেন্ট",
        "reports" to "রিপোর্ট",
        "remittance" to "রেমিট্যান্স",
        "salary" to "বেতন",
        "work" to "কাজের হিসাব",
        "savings" to "সঞ্চয়",
        "notes" to "নোটপ্যাড",
        "todo" to "টাস্ক",
        "debt_loan" to "ধার-দেনা ও ঋণ",
        "debts" to "ধার-দেনা হিসাব",
        "profile" to "প্রোফাইল",
        "settings" to "সেটিংস",
        "developer" to "ডেভেলপার",
        "app_lock" to "অ্যাপ লক",
        "room" to "রুম",
        "room_mess" to "রুম বাজার হিসাব",
        "member_list" to "সদস্যের তালিকা",
        "settlement" to "হিসাব নিকাশ",
        "manage_members" to "সদস্য পরিচালনা",
        "total_all" to "সব মিলিয়ে",
        "bazaar" to "বাজার",
        "rent" to "ভাড়া",
        "per_person_total" to "মাথাপিছু মোট",
        "per_person_bazaar" to "মাথাপিছু বাজার",
        "transactions_count" to "লেনদেন",
        "change_rent" to "ভাড়া পরিবর্তন করুন",
        "balance_report" to "ব্যালেন্স রিপোর্ট",
        "who_owes_whom" to "কে কাকে কতো দেবে",
        "will_receive" to "পাবে",
        "will_give" to "দেবে",
        "add_bazaar" to "বাজার যোগ করুন",
        "add_member" to "সদস্য যোগ করুন",
        "member_name" to "সদস্যের নাম",
        "spent_bazaar" to "খরচ করেছে",

        // Quick actions
        "quick_actions" to "দ্রুত অ্যাকশন",
        "add_expense" to "খরচ যোগ",
        "add_salary" to "বেতন যোগ",
        "add_remittance" to "রেমিট্যান্স যোগ",
        "add_document" to "ডকুমেন্ট যোগ",
        "add_work" to "কাজের হিসাব",
        "add_note" to "নোট যোগ",
        "add_savings_goal" to "সঞ্চয় লক্ষ্য",
        "add_task" to "টাস্ক যোগ",

        // Dashboard Metrics
        "total_income" to "মোট আয় / বেতন",
        "monthly_expense" to "মাসিক খরচ",
        "money_sent_bd" to "দেশে পাঠানো টাকা",
        "current_balance" to "বর্তমান ব্যালেন্স",
        "total_savings" to "মোট সঞ্চয়",
        "monthly_budget" to "মাসিক বাজেট",
        "budget_progress" to "বাজেট ব্যবহার",
        "savings_progress" to "সঞ্চয় লক্ষ্য অগ্রগতি",
        "recent_transactions" to "সাম্প্রতিক লেনদেন",

        // Actions / Common
        "add" to "যোগ করুন",
        "edit" to "এডিট করুন",
        "delete" to "মুছে ফেলুন",
        "cancel" to "বাতিল",
        "save" to "সংরক্ষণ করুন",
        "search" to "খুঁজুন...",
        "all" to "সব",
        "filter" to "ফিল্টার",
        "date" to "তারিখ",
        "note" to "নোট",
        "amount" to "পরিমাণ",
        "title" to "শিরোনাম",
        "category" to "ক্যাটাগরি",
        "status" to "স্ট্যাটাস",

        // Confirmations
        "delete_confirm_title" to "নিশ্চিতকরণ",
        "delete_confirm_msg" to "আপনি কি এই তথ্যটি মুছে ফেলতে চান?",

        // Empty states
        "empty_expenses" to "এখনও কোনো খরচ যোগ করা হয়নি",
        "empty_documents" to "এখনও কোনো ডকুমেন্ট যোগ করা হয়নি",
        "empty_remittances" to "এখনও কোনো টাকা পাঠানোর হিসাব নেই",
        "empty_salary" to "এখনও কোনো বেতনের তথ্য নেই",
        "empty_work" to "এখনও কোনো কাজের হিসাব নেই",
        "empty_savings" to "এখনও কোনো সঞ্চয় লক্ষ্য তৈরি করা হয়নি",
        "empty_notes" to "এখনও কোনো নোট লেখা হয়নি",
        "empty_todo" to "এখনও কোনো টাস্ক যোগ করা হয়নি",

        // Document Expiry Statuses
        "doc_safe" to "নিরাপদ",
        "doc_expiring_soon" to "মেয়াদ প্রায় শেষ",
        "doc_expired" to "মেয়াদ উত্তীর্ণ",
        "days_remaining" to "দিন বাকি",

        // Developer Info
        "developer_name" to "TARIQUL SHEIKH",
        "developer_title" to "Developer & Creator",
        "version" to "সংস্করণ: ১.০.০",
        "copyright" to "© ২০২৬ TARIQUL SHEIKH",
        "visit_facebook" to "ফেসবুকে যোগাযোগ করুন",

        // Backup & Restore
        "backup_restore" to "ব্যাকআপ ও রিস্টোর",
        "backup_and_restore" to "ডাটা ব্যাকআপ ও রিস্টোর",
        "export_backup" to "ব্যাকআপ ফাইল তৈরি করুন",
        "restore_backup" to "ব্যাকআপ ফাইল থেকে রিস্টোর",
        "export_desc" to "আপনার সকল আর্থিক হিসাব ও ডকুমেন্টের মেটাডাটা লোকাল JSON ফাইল হিসেবে সংরক্ষণ করুন",
        "restore_desc" to "পূর্বে সংরক্ষিত ব্যাকআপ ফাইল থেকে সকল তথ্য ডাটাবেজে ফিরিয়ে আনুন",
        "save_to_device" to "ডিভাইসে সেভ করুন (.json)",
        "share_backup" to "ব্যাকআপ শেয়ার করুন",
        "copy_backup_json" to "JSON কোড কপি করুন",
        "paste_backup_json" to "JSON কোড পেস্ট করুন",
        "backup_preview_title" to "ব্যাকআপ ফাইল প্রিভিউ",
        "confirm_restore" to "রিস্টোর নিশ্চিত করুন",
        "backup_summary" to "ব্যাকআপ সারাংশ",
        "local_storage_guarantee" to "১০০% লোকাল ও অফলাইন নিরাপদ ফাইল"
    )

    private val enMap = mapOf(
        "app_name" to "Probashi Smart Diary",
        "dashboard" to "Dashboard",
        "expenses" to "Expenses",
        "documents" to "Documents",
        "reports" to "Reports",
        "remittance" to "Remittance",
        "salary" to "Salary",
        "work" to "Work Log",
        "savings" to "Savings",
        "notes" to "Notes",
        "todo" to "To-Do",
        "debt_loan" to "Debt & Loans",
        "debts" to "Debt & Loans",
        "profile" to "Profile",
        "settings" to "Settings",
        "developer" to "Developer",
        "app_lock" to "App Lock",
        "room" to "Room",
        "room_mess" to "Room Mess & Bazaar",
        "member_list" to "Member List",
        "settlement" to "Settlement",
        "manage_members" to "Manage Members",
        "total_all" to "All Together",
        "bazaar" to "Bazaar",
        "rent" to "Rent",
        "per_person_total" to "Per Person Total",
        "per_person_bazaar" to "Per Person Bazaar",
        "transactions_count" to "Transactions",
        "change_rent" to "Change Rent",
        "balance_report" to "Balance Report",
        "who_owes_whom" to "Who Owes Whom",
        "will_receive" to "Receive",
        "will_give" to "Pay",
        "add_bazaar" to "Add Bazaar",
        "add_member" to "Add Member",
        "member_name" to "Member Name",
        "spent_bazaar" to "Spent",

        // Quick actions
        "quick_actions" to "Quick Actions",
        "add_expense" to "Add Expense",
        "add_salary" to "Add Salary",
        "add_remittance" to "Add Remittance",
        "add_document" to "Add Document",
        "add_work" to "Add Work Log",
        "add_note" to "Add Note",
        "add_savings_goal" to "Add Savings Goal",
        "add_task" to "Add Task",

        // Dashboard Metrics
        "total_income" to "Total Income",
        "monthly_expense" to "Monthly Expense",
        "money_sent_bd" to "Money Sent to BD",
        "current_balance" to "Current Balance",
        "total_savings" to "Total Savings",
        "monthly_budget" to "Monthly Budget",
        "budget_progress" to "Budget Progress",
        "savings_progress" to "Savings Goal Progress",
        "recent_transactions" to "Recent Transactions",

        // Actions / Common
        "add" to "Add",
        "edit" to "Edit",
        "delete" to "Delete",
        "cancel" to "Cancel",
        "save" to "Save",
        "search" to "Search...",
        "all" to "All",
        "filter" to "Filter",
        "date" to "Date",
        "note" to "Note",
        "amount" to "Amount",
        "title" to "Title",
        "category" to "Category",
        "status" to "Status",

        // Confirmations
        "delete_confirm_title" to "Confirmation",
        "delete_confirm_msg" to "Are you sure you want to delete this record?",

        // Empty states
        "empty_expenses" to "No expenses added yet",
        "empty_documents" to "No documents added yet",
        "empty_remittances" to "No remittance history yet",
        "empty_salary" to "No salary records yet",
        "empty_work" to "No work logs added yet",
        "empty_savings" to "No savings goals created yet",
        "empty_notes" to "No notes written yet",
        "empty_todo" to "No tasks added yet",

        // Document Expiry Statuses
        "doc_safe" to "SAFE",
        "doc_expiring_soon" to "EXPIRING SOON",
        "doc_expired" to "EXPIRED",
        "days_remaining" to "Days Left",

        // Developer Info
        "developer_name" to "TARIQUL SHEIKH",
        "developer_title" to "Developer & Creator",
        "version" to "Version: 1.0.0",
        "copyright" to "© 2026 TARIQUL SHEIKH",
        "visit_facebook" to "Connect on Facebook",

        // Backup & Restore
        "backup_restore" to "Backup & Restore",
        "backup_and_restore" to "Data Backup & Restore",
        "export_backup" to "Export Backup File",
        "restore_backup" to "Restore from Backup",
        "export_desc" to "Export all your financial records and document metadata to a local JSON file",
        "restore_desc" to "Restore and repopulate all records from a previous local backup file",
        "save_to_device" to "Save to Device (.json)",
        "share_backup" to "Share Backup File",
        "copy_backup_json" to "Copy JSON Code",
        "paste_backup_json" to "Paste JSON Code",
        "backup_preview_title" to "Backup Preview",
        "confirm_restore" to "Confirm Restore",
        "backup_summary" to "Backup Summary",
        "local_storage_guarantee" to "100% Local & Secure File"
    )

    fun get(key: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.BANGLA -> bnMap[key] ?: key
            AppLanguage.ENGLISH -> enMap[key] ?: key
        }
    }
}
