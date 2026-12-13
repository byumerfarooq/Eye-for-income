package com.example.data.local

import com.example.data.EntryType
import com.example.data.PaymentMethod
import com.example.data.TxStatus
import com.example.data.XpendTxType
import java.util.Calendar

object SampleSeedBuilder {

    private fun dateMillis(year: Int, month1Based: Int, day: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun tx(
        userId: String,
        id: String,
        year: Int,
        month: Int,
        day: Int,
        time: String,
        status: TxStatus,
        xpendType: XpendTxType,
        catId: String,
        catName: String,
        subcategory: String,
        title: String,
        amount: Double,
        accountId: String,
        toAccountId: String?,
        paymentMethod: PaymentMethod,
        paymentLabel: String,
        recurring: Boolean = false,
        loan: Boolean = false,
        principal: Double = 0.0,
        fee: Double = 0.0
    ): LocalTransactionEntity {
        val ym = String.format(java.util.Locale.US, "%04d-%02d", year, month)
        val millis = dateMillis(year, month, day)
        val legacyType = if (xpendType == XpendTxType.INCOME) EntryType.INCOME.name else EntryType.EXPENSE.name
        return LocalTransactionEntity(
            id = id,
            userId = userId,
            amount = amount,
            type = legacyType,
            xpendType = xpendType.name,
            status = status.name,
            categoryId = catId,
            categoryName = catName,
            subcategory = subcategory,
            title = title,
            dateMillis = millis,
            timeLabel = time,
            yearMonth = ym,
            year = year.toLong(),
            accountId = accountId,
            toAccountId = toAccountId,
            paymentMethod = paymentMethod.name,
            paymentMethodLabel = paymentLabel,
            note = title,
            principalAmount = principal,
            feeAmount = fee,
            recurring = recurring,
            loan = loan,
            createdAtMillis = millis,
            updatedAtMillis = millis
        )
    }

    fun buildSampleTransactions(userId: String): List<LocalTransactionEntity> = listOf(
        // DECEMBER 2026
        tx(userId, "TX-2612-01", 2026, 12, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "Systems Ltd December Salary", 185000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2612-02", 2026, 12, 2, "14:15", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Fuel", "Office Fuel — PSO Station", 1000.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),
        tx(userId, "TX-2612-03", 2026, 12, 3, "11:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "Apartment Monthly Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2612-04", 2026, 12, 4, "18:45", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_freelance", "Freelancing", "UI/UX Retainer", "Global Client Milestone (USD->PKR)", 65000.0, "acc-sadapay", null, PaymentMethod.WALLET, "SadaPay IBFT"),
        tx(userId, "TX-2612-05", 2026, 12, 5, "20:10", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "Al-Fatah Monthly Grocery Run", 8500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2612-06", 2026, 12, 6, "10:20", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Transport", "Ride Service — Careem Airport Drop", 450.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet"),
        tx(userId, "TX-2612-07", 2026, 12, 6, "16:00", TxStatus.COMPLETED, XpendTxType.TRANSFER, "cat_transfer", "Own Transfer", "Account Top-Up", "Meezan Bank -> SadaPay Wallet", 25000.0, "acc-meezan", "acc-sadapay", PaymentMethod.BANK, "Raast Transfer"),
        tx(userId, "TX-2612-08", 2026, 12, 7, "13:30", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_utilities", "Bills & Utilities", "Electricity", "LESCO Electricity Bill", 4000.0, "acc-meezan", null, PaymentMethod.BANK, "Online Banking", recurring = true),
        tx(userId, "TX-2612-09", 2026, 12, 8, "19:40", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Dining Out", "Family Dinner at Bundoo Khan", 3500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2612-10", 2026, 12, 9, "15:10", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Maintenance", "Bike Maintenance & Oil Change", 1500.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),
        tx(userId, "TX-2612-11", 2026, 12, 9, "17:00", TxStatus.COMPLETED, XpendTxType.SAVINGS, "cat_savings", "Emergency Fund", "Monthly Earmark", "Transfer to Emergency Reserve Pot", 20000.0, "acc-meezan", "acc-savings", PaymentMethod.BANK, "Internal Earmark", recurring = true),
        tx(userId, "TX-2612-12", 2026, 12, 10, "12:15", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_shopping", "Shopping", "Apparel", "Winter Jacket & Footwear", 5000.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2612-13", 2026, 12, 10, "16:45", TxStatus.COMPLETED, XpendTxType.INVESTMENT, "cat_invest", "Gold & Funds", "Mutual Fund", "Al-Meezan Sovereign Fund Units", 15000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer"),
        tx(userId, "TX-2612-14", 2026, 12, 11, "08:50", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Fuel", "Petrol Refill — Total Parco", 800.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),
        tx(userId, "TX-2612-15", 2026, 12, 11, "11:30", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_health", "Health", "Pharmacy", "Clinix Pharmacy & Checkup", 2000.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),
        tx(userId, "TX-2612-16", 2026, 12, 12, "10:05", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_transport", "Transport", "Commute", "Monthly Metro & InDrive Pass", 8500.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet", recurring = true),
        tx(userId, "TX-2612-17", 2026, 12, 12, "12:20", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Intercity", "Daewoo Express Lahore–Islamabad Ticket", 2750.0, "acc-sadapay", null, PaymentMethod.CARD, "Online Card"),
        tx(userId, "TX-2612-18", 2026, 12, 12, "13:00", TxStatus.COMPLETED, XpendTxType.LOAN_REPAYMENT, "cat_loan", "Personal Loan", "Principal + Profit", "Car Financing Installment (10k Principal + 1.5k Profit)", 11500.0, "acc-meezan", null, PaymentMethod.BANK, "Auto-Debit", recurring = true, loan = true, principal = 10000.0, fee = 1500.0),
        tx(userId, "TX-2612-19", 2026, 12, 12, "13:40", TxStatus.CANCELLED, XpendTxType.EXPENSE, "cat_shopping", "Shopping", "Electronics", "Duplicate Online Order (Cancelled)", 9500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),

        // NOVEMBER 2026
        tx(userId, "TX-2611-01", 2026, 11, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "Systems Ltd November Salary", 185000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2611-02", 2026, 11, 3, "11:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "Apartment Monthly Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2611-03", 2026, 11, 8, "19:15", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "Metro Cash & Carry Groceries", 14200.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2611-04", 2026, 11, 12, "14:20", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Fuel", "November Fuel & Highway Toll", 5200.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),
        tx(userId, "TX-2611-05", 2026, 11, 18, "16:10", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_utilities", "Bills & Utilities", "Internet & Gas", "StormFiber + SNGPL Bills", 6800.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet", recurring = true),
        tx(userId, "TX-2611-06", 2026, 11, 22, "12:00", TxStatus.COMPLETED, XpendTxType.SAVINGS, "cat_savings", "Emergency Fund", "Monthly Earmark", "November Emergency Savings", 25000.0, "acc-meezan", "acc-savings", PaymentMethod.BANK, "Internal Earmark", recurring = true),

        // OCTOBER 2026
        tx(userId, "TX-2610-01", 2026, 10, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "Systems Ltd October Salary", 185000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2610-02", 2026, 10, 4, "15:00", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_freelance", "Freelancing", "Design Audit", "Fintech Consultation Fee", 42000.0, "acc-sadapay", null, PaymentMethod.WALLET, "SadaPay IBFT"),
        tx(userId, "TX-2610-03", 2026, 10, 5, "11:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "Apartment Monthly Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2610-04", 2026, 10, 14, "18:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_shopping", "Shopping", "Home & Tech", "Ergonomic Chair & Desk Lamp", 18500.0, "acc-meezan", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2610-05", 2026, 10, 20, "10:30", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "October Household Pantry", 11800.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet"),
        tx(userId, "TX-2610-06", 2026, 10, 24, "13:15", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Intercity", "Northern Areas Weekend Trip", 14500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),

        // SEPTEMBER 2026
        tx(userId, "TX-2609-01", 2026, 9, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "Systems Ltd September Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2609-02", 2026, 9, 4, "11:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "Apartment Monthly Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2609-03", 2026, 9, 15, "17:45", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "September Groceries & Dining", 13000.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet"),
        tx(userId, "TX-2609-04", 2026, 9, 19, "12:10", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_transport", "Transport", "Fuel", "Monthly Fuel & Service", 7400.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),

        // JAN - AUG 2026
        tx(userId, "TX-2608-01", 2026, 8, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "August Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2608-02", 2026, 8, 10, "14:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "August Rent & Bills", 41000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2608-03", 2026, 8, 19, "18:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "August Food & Dining", 15500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),

        tx(userId, "TX-2607-01", 2026, 7, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "July Salary + Mid-Year Bonus", 225000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2607-02", 2026, 7, 12, "15:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "July Rent & Summer AC Bill", 48500.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2607-03", 2026, 7, 21, "11:30", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Intercity", "Murree & Nathiagali Family Tour", 22000.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2607-04", 2026, 7, 25, "10:00", TxStatus.COMPLETED, XpendTxType.SAVINGS, "cat_savings", "Emergency Fund", "Bonus Allocation", "Bonus Emergency Top-Up", 40000.0, "acc-meezan", "acc-savings", PaymentMethod.BANK, "Internal Earmark"),

        tx(userId, "TX-2606-01", 2026, 6, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "June Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2606-02", 2026, 6, 14, "16:20", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_shopping", "Shopping", "Eid & Gifts", "Eid-ul-Adha Family Gifts & Clothing", 28000.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2606-03", 2026, 6, 18, "12:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "June Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),

        tx(userId, "TX-2605-01", 2026, 5, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "May Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2605-02", 2026, 5, 10, "14:15", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "May Rent & Bills", 40500.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2605-03", 2026, 5, 20, "19:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "May Groceries", 13800.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet"),

        tx(userId, "TX-2604-01", 2026, 4, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "April Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2604-02", 2026, 4, 11, "13:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "April Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2604-03", 2026, 4, 17, "17:30", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_transport", "Transport", "Fuel", "April Fuel & Maintenance", 9200.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),

        tx(userId, "TX-2603-01", 2026, 3, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "March Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2603-02", 2026, 3, 14, "18:20", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Ramadan Iftar & Ration", "Ramadan Ration & Family Iftar", 24500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),
        tx(userId, "TX-2603-03", 2026, 3, 20, "11:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "March Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),

        tx(userId, "TX-2602-01", 2026, 2, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "February Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2602-02", 2026, 2, 9, "12:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "February Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2602-03", 2026, 2, 18, "16:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_health", "Health", "Dental & Wellness", "Annual Dental Checkup", 6500.0, "acc-sadapay", null, PaymentMethod.CARD, "Debit Card"),

        tx(userId, "TX-2601-01", 2026, 1, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "January 2026 Salary", 180000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2601-02", 2026, 1, 5, "11:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "January Rent", 35000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2601-03", 2026, 1, 16, "14:30", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Fuel", "January Commute & Fuel", 6200.0, "acc-cash", null, PaymentMethod.CASH, "Cash"),

        // YEAR 2025
        tx(userId, "TX-2512-01", 2025, 12, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "December 2025 Salary", 160000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2512-02", 2025, 12, 10, "15:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "December 2025 Rent", 32000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2512-03", 2025, 12, 18, "19:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_food", "Food & Dining", "Groceries", "December 2025 Groceries", 12500.0, "acc-sadapay", null, PaymentMethod.WALLET, "Wallet"),
        tx(userId, "TX-2512-04", 2025, 12, 22, "11:20", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_travel", "Travel", "Intercity", "Karachi Winter Conference Travel", 19500.0, "acc-meezan", null, PaymentMethod.CARD, "Online Card"),
        tx(userId, "TX-2506-01", 2025, 6, 1, "09:30", TxStatus.COMPLETED, XpendTxType.INCOME, "cat_salary", "Salary", "Monthly Payroll", "June 2025 Salary", 155000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true),
        tx(userId, "TX-2506-02", 2025, 6, 15, "14:00", TxStatus.COMPLETED, XpendTxType.EXPENSE, "cat_housing", "Housing", "Rent", "June 2025 Rent & Utilities", 36000.0, "acc-meezan", null, PaymentMethod.BANK, "Bank Transfer", recurring = true)
    )
}
