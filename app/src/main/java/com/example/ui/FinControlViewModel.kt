package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountType
import com.example.data.AiAssistantRepository
import com.example.data.AiParsedTransactionDraft
import com.example.data.AnnualCategoryTotal
import com.example.data.AnnualOverviewStats
import com.example.data.AuditEngine
import com.example.data.AuditPeriodSummary
import com.example.data.BudgetAllocationRow
import com.example.data.CategoryMonthlySummary
import com.example.data.ChatMessageItem
import com.example.data.CurrencyOption
import com.example.data.DailySpendPoint
import com.example.data.DailyTransactionGroup
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceDataSource
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.FinancialStage
import com.example.data.IncomeStreamEntry
import com.example.data.KamaitiGroup
import com.example.data.MonthBarPoint
import com.example.data.MonthlyBudget
import com.example.data.MonthlyOverviewStats
import com.example.data.PaymentMethod
import com.example.data.RecurringBill
import com.example.data.SavingsGoal
import com.example.data.TxStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WealthAssetItem
import com.example.data.XpendErrorMapper
import com.example.data.XpendTxType
import com.example.data.YearMonthKey
import com.example.data.YearlyMonthBucket
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

data class AuditFilterState(
    val subcategory: String = "ALL",
    val paymentMethod: String = "ALL",
    val accountId: String = "ALL",
    val search: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class FinControlViewModel(
    private val repository: FinanceDataSource,
    private val currentUserId: String,
    private val aiRepository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonthKey.current())
    val selectedMonth: StateFlow<YearMonthKey> = _selectedMonth.asStateFlow()

    private val _selectedAnnualYear = MutableStateFlow(YearMonthKey.current().year)
    val selectedAnnualYear: StateFlow<Int> = _selectedAnnualYear.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _entryTypeFilter = MutableStateFlow<EntryType?>(null)
    val entryTypeFilter: StateFlow<EntryType?> = _entryTypeFilter.asStateFlow()

    private val _xpendActivityFilter = MutableStateFlow<XpendTxType?>(null)
    val xpendActivityFilter: StateFlow<XpendTxType?> = _xpendActivityFilter.asStateFlow()

    private val _isolatedCategoryName = MutableStateFlow<String?>(null)
    val isolatedCategoryName: StateFlow<String?> = _isolatedCategoryName.asStateFlow()

    // Audit Drill-Down state
    private val _auditCategoryName = MutableStateFlow("Travel")
    val auditCategoryName: StateFlow<String> = _auditCategoryName.asStateFlow()

    private val _auditIsAnnualScope = MutableStateFlow(false)
    val auditIsAnnualScope: StateFlow<Boolean> = _auditIsAnnualScope.asStateFlow()

    private val _auditReturnToYearly = MutableStateFlow(false)
    val auditReturnToYearly: StateFlow<Boolean> = _auditReturnToYearly.asStateFlow()

    private val _auditFilters = MutableStateFlow(AuditFilterState())
    val auditFilters: StateFlow<AuditFilterState> = _auditFilters.asStateFlow()

    // AI Chat & Draft state
    private val _aiMessages = MutableStateFlow(
        listOf(
            ChatMessageItem(
                id = "ai_welcome",
                isUser = false,
                text = "Assalam-o-Alaikum! Tell me what you spent, earned, or moved (e.g. \"Spent Rs. 500 on petrol from Cash\" or \"Received 45000 freelance payment in SadaPay\"). I will prepare an entry for you to confirm."
            )
        )
    )
    val aiMessages: StateFlow<List<ChatMessageItem>> = _aiMessages.asStateFlow()

    private val _pendingAiDraft = MutableStateFlow<AiParsedTransactionDraft?>(null)
    val pendingAiDraft: StateFlow<AiParsedTransactionDraft?> = _pendingAiDraft.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    private val profileFlow: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("Failed to load user profile")

    val categoriesState: StateFlow<UiState<List<FinanceCategory>>> =
        repository.observeCategories(currentUserId)
            .toUiStateFlow("Failed to load categories")

    private val budgetsState: StateFlow<UiState<List<MonthlyBudget>>> =
        _selectedMonth
            .flatMapLatest { ym -> repository.observeBudgetsForMonth(currentUserId, ym.formatted()) }
            .toUiStateFlow("Failed to load monthly budgets")

    val allTransactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        repository.observeAllTransactions(currentUserId)
            .toUiStateFlow("Failed to load transactions")

    private val monthYearTransactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        _selectedMonth
            .map { it.year }
            .distinctUntilChanged()
            .flatMapLatest { yr -> repository.observeTransactionsForYear(currentUserId, yr) }
            .toUiStateFlow("Failed to load transactions")

    private val annualTransactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        _selectedAnnualYear
            .flatMapLatest { yr -> repository.observeTransactionsForYear(currentUserId, yr) }
            .toUiStateFlow("Failed to load annual transactions")

    val financialAccounts: StateFlow<List<FinancialAccount>> =
        repository.observeFinancialAccounts(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoal>> =
        repository.observeSavingsGoals(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val kamaitiGroup: StateFlow<KamaitiGroup?> =
        repository.observeKamaiti(currentUserId)
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val recurringBills: StateFlow<List<RecurringBill>> =
        repository.observeRecurringBills(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val userProfile: StateFlow<UserProfile?> = profileFlow
        .map { state -> (state as? UiState.Success)?.data }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val languageCode: StateFlow<String> = profileFlow
        .map { state -> (state as? UiState.Success)?.data?.languageCode ?: "en" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), "en")

    val currencyOption: StateFlow<CurrencyOption> = profileFlow
        .map { state ->
            val code = (state as? UiState.Success)?.data?.currencyCode
            CurrencyOption.fromCode(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CurrencyOption.PKR)

    val monthlyTargetBudget: StateFlow<Double> = profileFlow
        .map { state ->
            (state as? UiState.Success)?.data?.monthlyTargetBudget ?: 99000.0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 99000.0)

    val categoriesMap: StateFlow<Map<String, FinanceCategory>> = categoriesState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            list.associateBy { it.id }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val allCategories: StateFlow<List<FinanceCategory>> = categoriesState
        .map { state ->
            (state as? UiState.Success)?.data.orEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeCategories: StateFlow<List<FinanceCategory>> = categoriesState
        .map { state ->
            (state as? UiState.Success)?.data.orEmpty().filter { !it.archived }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val allTransactions: StateFlow<List<FinanceTransaction>> = allTransactionsState
        .map { state -> (state as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val accountsById: StateFlow<Map<String, FinancialAccount>> = financialAccounts
        .map { list -> list.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val totalLiquidBalance: StateFlow<Double> =
        combine(financialAccounts, allTransactions) { accs, txs ->
            AuditEngine.computeTotalLiquidBalance(accs, txs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0.0)

    val totalSavingsBalance: StateFlow<Double> =
        combine(financialAccounts, allTransactions) { accs, txs ->
            AuditEngine.computeTotalSavingsBalance(accs, txs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0.0)

    val wealthAssets: StateFlow<List<WealthAssetItem>> = userProfile
        .map { it?.parsedWealthAssets().orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val netWorth: StateFlow<Double> =
        combine(financialAccounts, allTransactions, userProfile, kamaitiGroup) { accs, txs, prof, kam ->
            AuditEngine.computeNetWorth(
                accounts = accs,
                allTransactions = txs,
                goldValue = prof?.goldValue ?: 0.0,
                kamaiti = kam,
                loanRemaining = prof?.loanRemaining ?: 0.0,
                extraAssetsValue = prof?.parsedWealthAssets()?.sumOf { it.valuePkr } ?: 0.0
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0.0)

    val currentMonthTransactions: StateFlow<UiState<List<FinanceTransaction>>> =
        combine(_selectedMonth, monthYearTransactionsState) { ym, txState ->
            when (txState) {
                is UiState.Loading -> UiState.Loading
                is UiState.Error -> txState
                is UiState.Success -> {
                    val ymKey = ym.formatted()
                    UiState.Success(txState.data.filter { it.yearMonth == ymKey })
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val currentMonthAuditSummary: StateFlow<AuditPeriodSummary> =
        currentMonthTransactions.map { st ->
            val txs = (st as? UiState.Success)?.data.orEmpty()
            AuditEngine.summarizeTransactions(txs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AuditPeriodSummary())

    val currentMonthDailySeries: StateFlow<List<DailySpendPoint>> =
        currentMonthTransactions.map { st ->
            val txs = (st as? UiState.Success)?.data.orEmpty()
            AuditEngine.getDailySpendingSeries(txs, 31)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val financialStage: StateFlow<FinancialStage> =
        combine(currentMonthAuditSummary, userProfile) { sum, prof ->
            val dynamicStreamsTotal = prof?.parsedIncomeStreams()?.sumOf { it.monthlyAmount } ?: 0.0
            val legacyEst = (prof?.monthlySalaryEstimate ?: 0.0) + (prof?.monthlyFreelanceEstimate ?: 0.0)
            val estimatedIncome = maxOf(dynamicStreamsTotal, legacyEst)
            AuditEngine.diagnoseStage(maxOf(sum.income, estimatedIncome))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), FinancialStage.SECURITY)

    val monthlyOverview: StateFlow<UiState<MonthlyOverviewStats>> =
        combine(
            currentMonthTransactions,
            categoriesState,
            budgetsState,
            monthlyTargetBudget
        ) { txState, catState, budState, targetBudget ->
            when {
                txState is UiState.Error -> UiState.Error(txState.message)
                catState is UiState.Error -> UiState.Error(catState.message)
                budState is UiState.Error -> UiState.Error(budState.message)
                txState is UiState.Loading || catState is UiState.Loading || budState is UiState.Loading -> UiState.Loading
                else -> {
                    val transactions = (txState as UiState.Success).data
                    val categories = (catState as UiState.Success).data
                    val budgets = (budState as UiState.Success).data.associateBy { it.categoryId }
                    val periodSummary = AuditEngine.summarizeTransactions(transactions)
                    val budgetMapDouble = budgets.mapValues { it.value.allocatedAmount }
                    val summaries = AuditEngine.getCategoryBreakdown(transactions, categories, budgetMapDouble)

                    val catById = categories.associateBy { it.id }
                    val completedExpenses = transactions.filter {
                        it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.EXPENSE
                    }
                    val recurringTotal = completedExpenses.filter { tx ->
                        tx.recurring || (catById[tx.categoryId]?.recurring == true)
                    }.sumOf { it.amount }
                    val loanTotal = transactions.filter { tx ->
                        itIsLoan(tx, catById)
                    }.sumOf { it.amount }

                    UiState.Success(
                        MonthlyOverviewStats(
                            totalExpense = periodSummary.expenses,
                            totalIncome = periodSummary.income,
                            totalAllocatedBudget = budgets.values.sumOf { it.allocatedAmount },
                            overallTargetBudget = targetBudget,
                            categorySummaries = summaries,
                            unbudgetedExpenseTotal = 0.0,
                            recurringExpenseTotal = recurringTotal,
                            loanExpenseTotal = loanTotal
                        )
                    )
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private fun itIsLoan(tx: FinanceTransaction, catById: Map<String, FinanceCategory>): Boolean =
        tx.resolvedStatus() == TxStatus.COMPLETED &&
            (tx.resolvedXpendType() == XpendTxType.LOAN_REPAYMENT || tx.loan || (catById[tx.categoryId]?.loan == true))

    val yearlyMonthlySeries: StateFlow<List<YearlyMonthBucket>> =
        combine(_selectedAnnualYear, annualTransactionsState) { year, txState ->
            val txs = (txState as? UiState.Success)?.data.orEmpty()
            AuditEngine.getYearlyMonthlySeries(year, txs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val annualOverview: StateFlow<UiState<AnnualOverviewStats>> =
        combine(
            _selectedAnnualYear,
            annualTransactionsState,
            categoriesState,
            monthlyTargetBudget
        ) { year, txState, catState, targetBudget ->
            when {
                txState is UiState.Error -> UiState.Error(txState.message)
                catState is UiState.Error -> UiState.Error(catState.message)
                txState is UiState.Loading || catState is UiState.Loading -> UiState.Loading
                else -> {
                    val transactions = (txState as UiState.Success).data
                    val categories = (catState as? UiState.Success)?.data.orEmpty()
                    val catMap = categories.associateBy { it.id }
                    val sum = AuditEngine.summarizeTransactions(transactions)
                    val series = AuditEngine.getYearlyMonthlySeries(year, transactions)
                    val points = series.map { bucket ->
                        MonthBarPoint(
                            month = bucket.monthIndex + 1,
                            shortLabel = bucket.shortLabel,
                            expense = bucket.summary.expenses,
                            income = bucket.summary.income,
                            budgetTarget = targetBudget
                        )
                    }
                    val activeMonths = points.filter { it.expense > 0.0 || it.income > 0.0 }
                    val avgMonthly = if (activeMonths.isNotEmpty()) sum.expenses / activeMonths.size else 0.0
                    val peak = points.maxByOrNull { it.expense }
                    val peakLabel = if (peak != null && peak.expense > 0.0) peak.shortLabel else "—"
                    val peakAmt = peak?.expense ?: 0.0
                    val underTarget = if (targetBudget > 0.0) activeMonths.count { it.expense <= targetBudget } else 0

                    val completedExpenses = transactions.filter {
                        it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.EXPENSE
                    }
                    val topCats = completedExpenses
                        .groupBy { it.categoryId }
                        .mapNotNull { (catId, list) ->
                            val cat = catMap[catId] ?: categories.firstOrNull {
                                it.name.equals(list.firstOrNull()?.categoryName, ignoreCase = true)
                            } ?: FinanceCategory(
                                id = catId,
                                name = list.firstOrNull()?.categoryName?.ifBlank { "General" } ?: "General",
                                colorHex = 0xFF8B5CF6L
                            )
                            val amt = list.sumOf { it.amount }
                            AnnualCategoryTotal(
                                category = cat,
                                totalAmount = amt,
                                shareFraction = if (sum.expenses > 0.0) (amt / sum.expenses).toFloat() else 0f
                            )
                        }
                        .sortedByDescending { it.totalAmount }

                    UiState.Success(
                        AnnualOverviewStats(
                            year = year,
                            totalAnnualExpense = sum.expenses,
                            totalAnnualIncome = sum.income,
                            averageMonthlyExpense = avgMonthly,
                            peakMonthLabel = peakLabel,
                            peakMonthAmount = peakAmt,
                            monthsUnderTarget = underTarget,
                            activeMonthsCount = activeMonths.size,
                            monthlyPoints = points,
                            topCategories = topCats
                        )
                    )
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val ledgerDailyGroups: StateFlow<UiState<List<DailyTransactionGroup>>> =
        combine(
            allTransactionsState,
            categoriesMap,
            _searchQuery,
            _selectedCategoryFilter,
            _xpendActivityFilter
        ) { txState, catMap, query, catFilter, xTypeFilter ->
            when (txState) {
                is UiState.Loading -> UiState.Loading
                is UiState.Error -> txState
                is UiState.Success -> {
                    val trimmed = query.trim().lowercase()
                    val filtered = txState.data.filter { tx ->
                        val matchesCat = catFilter == null || tx.categoryId == catFilter
                        val matchesType = xTypeFilter == null || tx.resolvedXpendType() == xTypeFilter
                        val catName = (catMap[tx.categoryId]?.name ?: tx.categoryName).lowercase()
                        val matchesQuery = trimmed.isEmpty() ||
                            tx.title.lowercase().contains(trimmed) ||
                            tx.note.lowercase().contains(trimmed) ||
                            catName.contains(trimmed) ||
                            tx.subcategory.lowercase().contains(trimmed) ||
                            tx.paymentMethodLabel.lowercase().contains(trimmed)
                        matchesCat && matchesType && matchesQuery
                    }

                    val grouped = filtered
                        .groupBy { DateUtils.dayKey(it.dateMillis) }
                        .entries
                        .map { (key, entries) ->
                            val sortedEntries = entries.sortedByDescending { it.dateMillis }
                            val firstMillis = sortedEntries.firstOrNull()?.dateMillis ?: 0L
                            DailyTransactionGroup(
                                dayKey = key,
                                headerLabel = DateUtils.formatDayHeader(firstMillis),
                                dateMillis = firstMillis,
                                expenseSubtotal = sortedEntries
                                    .filter { it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.EXPENSE }
                                    .sumOf { it.amount },
                                incomeSubtotal = sortedEntries
                                    .filter { it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.INCOME }
                                    .sumOf { it.amount },
                                entries = sortedEntries
                            )
                        }
                        .sortedByDescending { it.dateMillis }

                    UiState.Success(grouped)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val budgetAllocationRows: StateFlow<UiState<List<BudgetAllocationRow>>> =
        combine(
            categoriesState,
            budgetsState,
            currentMonthTransactions
        ) { catState, budState, txState ->
            when {
                catState is UiState.Error -> UiState.Error(catState.message)
                budState is UiState.Error -> UiState.Error(budState.message)
                txState is UiState.Error -> UiState.Error(txState.message)
                catState is UiState.Loading || budState is UiState.Loading || txState is UiState.Loading -> UiState.Loading
                else -> {
                    val categories = (catState as UiState.Success).data
                        .filter { !it.archived && it.entryType() == EntryType.EXPENSE }
                    val budgetMap = (budState as UiState.Success).data.associateBy { it.categoryId }
                    val spentByCat = (txState as UiState.Success).data
                        .filter { it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.EXPENSE }
                        .groupBy { it.categoryId }
                        .mapValues { (_, list) -> list.sumOf { it.amount } }

                    val rows = categories.map { cat ->
                        BudgetAllocationRow(
                            category = cat,
                            allocatedAmount = budgetMap[cat.id]?.allocatedAmount ?: 0.0,
                            spentThisMonth = spentByCat[cat.id] ?: 0.0
                        )
                    }
                    UiState.Success(rows)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(currentUserId).onFailure { err ->
                _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "initialize your account"))
            }
        }
    }

    fun selectPreviousMonth() {
        _selectedMonth.value = _selectedMonth.value.previousMonth()
        _selectedAnnualYear.value = _selectedMonth.value.year
    }

    fun selectNextMonth() {
        _selectedMonth.value = _selectedMonth.value.nextMonth()
        _selectedAnnualYear.value = _selectedMonth.value.year
    }

    fun selectMonth(year: Int, month1to12: Int) {
        val ym = YearMonthKey(year.coerceIn(2020, 2030), month1to12.coerceIn(1, 12))
        _selectedMonth.value = ym
        _selectedAnnualYear.value = ym.year
    }

    fun selectPreviousYear() {
        _selectedAnnualYear.value = (_selectedAnnualYear.value - 1).coerceAtLeast(2020)
    }

    fun selectNextYear() {
        _selectedAnnualYear.value = (_selectedAnnualYear.value + 1).coerceAtMost(2030)
    }

    fun selectYear(year: Int) {
        _selectedAnnualYear.value = year.coerceIn(2020, 2030)
    }

    fun toggleIsolateCategory(categoryName: String) {
        _isolatedCategoryName.value = if (_isolatedCategoryName.value == categoryName) null else categoryName
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setXpendActivityFilter(type: XpendTxType?) {
        _xpendActivityFilter.value = if (_xpendActivityFilter.value == type) null else type
    }

    fun openCategoryAudit(
        categoryName: String,
        isAnnualScope: Boolean,
        returnToYearly: Boolean
    ) {
        _auditCategoryName.value = categoryName
        _auditIsAnnualScope.value = isAnnualScope
        _auditReturnToYearly.value = returnToYearly
        _auditFilters.value = AuditFilterState()
    }

    fun updateAuditFilters(transform: (AuditFilterState) -> AuditFilterState) {
        _auditFilters.value = transform(_auditFilters.value)
    }

    fun clearAuditFilters() {
        _auditFilters.value = AuditFilterState()
    }

    fun completeOnboarding(
        fullName: String,
        country: String,
        currencyCode: String,
        timezone: String,
        occupation: String,
        entryModes: List<String>,
        aiConsent: Boolean,
        selectedIncomes: List<String>,
        salaryEmployer: String,
        salaryAmount: Double,
        freelancePlatform: String,
        freelanceAmount: Double,
        accounts: List<FinancialAccount>,
        primaryGoal: SavingsGoal,
        includeKamaiti: Boolean,
        goldValue: Double,
        loanRemaining: Double,
        loadSampleTransactions: Boolean,
        incomeStreams: List<IncomeStreamEntry> = emptyList(),
        wealthAssets: List<WealthAssetItem> = emptyList(),
        monthlyTargetBudget: Double = 0.0,
        onError: () -> Unit = {},
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                userId = currentUserId,
                fullName = fullName,
                country = country,
                currencyCode = currencyCode,
                timezone = timezone,
                occupation = occupation,
                entryModes = entryModes,
                aiConsent = aiConsent,
                selectedIncomes = selectedIncomes,
                salaryEmployer = salaryEmployer,
                salaryAmount = salaryAmount,
                freelancePlatform = freelancePlatform,
                freelanceAmount = freelanceAmount,
                accounts = accounts,
                primaryGoal = primaryGoal,
                includeKamaiti = includeKamaiti,
                goldValue = goldValue,
                loanRemaining = loanRemaining,
                loadSampleTransactions = loadSampleTransactions,
                incomeStreams = incomeStreams,
                wealthAssets = wealthAssets,
                monthlyTargetBudget = monthlyTargetBudget
            ).onSuccess {
                if (loadSampleTransactions) {
                    _selectedMonth.value = YearMonthKey(2026, 12)
                    _selectedAnnualYear.value = 2026
                } else {
                    val current = YearMonthKey.current()
                    _selectedMonth.value = current
                    _selectedAnnualYear.value = current.year
                }
                _messages.tryEmit("Your setup is ready!")
                onComplete()
            }.onFailure { err ->
                onError()
                _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "finish onboarding"))
            }
        }
    }

    fun loadSampleDataset(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.loadSampleDataset(currentUserId)
                .onSuccess { count ->
                    _selectedMonth.value = YearMonthKey(2026, 12)
                    _selectedAnnualYear.value = 2026
                    _messages.tryEmit("Loaded $count multi-year sample records (Dec 2026 active)")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "load sample dataset"))
                }
        }
    }

    fun sendAiPrompt(promptText: String) {
        val clean = promptText.trim()
        if (clean.isEmpty() || _isAiThinking.value) return

        val priorHistory = _aiMessages.value
        _aiMessages.value = priorHistory + ChatMessageItem(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            isUser = true,
            text = clean
        )

        val aiEnabled = userProfile.value?.aiConsent ?: true
        if (!aiEnabled) {
            parsePromptOfflineNow(clean, showOfflineReasonPrefix = true)
            return
        }

        executeCloudAiPrompt(clean, priorHistory)
    }

    fun retryAiPrompt(promptText: String) {
        val clean = promptText.trim()
        if (clean.isEmpty() || _isAiThinking.value) return
        executeCloudAiPrompt(clean, _aiMessages.value)
    }

    fun parsePromptOfflineNow(promptText: String, showOfflineReasonPrefix: Boolean = false) {
        val clean = promptText.trim()
        if (clean.isEmpty()) return
        val draft = AuditEngine.parseNaturalLanguageOfflineFallback(
            input = clean,
            accounts = financialAccounts.value,
            categories = activeCategories.value,
            currencyCode = currencyOption.value.code
        )
        _pendingAiDraft.value = draft
        val msgText = if (showOfflineReasonPrefix) {
            "Prepared an offline draft because smart text parsing is turned off in Settings. Review & confirm below."
        } else {
            "Prepared an offline draft for \"$clean\". Review & confirm the amount and category below."
        }
        _aiMessages.value = _aiMessages.value + ChatMessageItem(
            id = "a_${UUID.randomUUID().toString().take(8)}",
            isUser = false,
            text = msgText
        )
    }

    private fun executeCloudAiPrompt(
        cleanPrompt: String,
        historySnapshot: List<ChatMessageItem>
    ) {
        viewModelScope.launch {
            _isAiThinking.value = true
            val curr = currencyOption.value
            val sum = currentMonthAuditSummary.value
            val summaryText = "Income=${AuditEngine.formatMoney(sum.income, curr)}, " +
                "Expenses=${AuditEngine.formatMoney(sum.expenses, curr)}, " +
                "LiquidBalance=${AuditEngine.formatMoney(totalLiquidBalance.value, curr)}"
            val result = aiRepository.parsePromptWithGemini(
                userPrompt = cleanPrompt,
                accounts = financialAccounts.value,
                categories = activeCategories.value,
                currencyCode = curr.code,
                contextSummary = summaryText,
                recentMessages = historySnapshot,
                currentDraft = _pendingAiDraft.value
            )
            _isAiThinking.value = false
            result.onSuccess { response ->
                _aiMessages.value = _aiMessages.value + ChatMessageItem(
                    id = "a_${UUID.randomUUID().toString().take(8)}",
                    isUser = false,
                    text = response.replyText
                )
                if (response.draft != null) {
                    _pendingAiDraft.value = response.draft
                }
            }.onFailure { err ->
                val errorInfo = XpendErrorMapper.mapAiError(err)
                _aiMessages.value = _aiMessages.value + ChatMessageItem(
                    id = "e_${UUID.randomUUID().toString().take(8)}",
                    isUser = false,
                    text = errorInfo.userMessage,
                    isError = true,
                    errorTitle = errorInfo.title,
                    recoveryHint = errorInfo.recoveryHint,
                    promptForRetry = cleanPrompt,
                    canParseOffline = errorInfo.isRetryable || errorInfo.isAppCheckIssue
                )
            }
        }
    }

    fun updatePendingAiDraft(transform: (AiParsedTransactionDraft) -> AiParsedTransactionDraft) {
        _pendingAiDraft.value = _pendingAiDraft.value?.let(transform)
    }

    fun discardPendingAiDraft() {
        _pendingAiDraft.value = null
    }

    fun confirmPendingAiDraft(onPosted: () -> Unit = {}) {
        val draft = _pendingAiDraft.value ?: return
        val entryType = if (draft.type == XpendTxType.INCOME) EntryType.INCOME else EntryType.EXPENSE
        val matchingByNameAndType = activeCategories.value.firstOrNull {
            it.name.equals(draft.category, ignoreCase = true) && it.entryType() == entryType
        } ?: activeCategories.value.firstOrNull {
            it.name.equals(draft.category, ignoreCase = true)
        }
        val resolvedCategoryId = matchingByNameAndType?.id ?: when (draft.type) {
            XpendTxType.TRANSFER -> "cat_transfer"
            XpendTxType.SAVINGS -> "cat_savings"
            XpendTxType.INVESTMENT -> "cat_invest"
            XpendTxType.LOAN_REPAYMENT -> "cat_loan"
            XpendTxType.INCOME -> activeCategories.value.firstOrNull { it.entryType() == EntryType.INCOME }?.id ?: "cat_salary"
            XpendTxType.EXPENSE -> activeCategories.value.firstOrNull { it.entryType() == EntryType.EXPENSE }?.id ?: "cat_other"
        }
        val pm = when {
            draft.paymentMethodLabel.contains("Cash", true) -> PaymentMethod.CASH
            draft.paymentMethodLabel.contains("Card", true) -> PaymentMethod.CARD
            draft.paymentMethodLabel.contains("Bank", true) -> PaymentMethod.BANK
            else -> PaymentMethod.WALLET
        }
        val nowMillis = System.currentTimeMillis()
        val targetMillis = if (_selectedMonth.value == YearMonthKey.current()) {
            nowMillis
        } else {
            DateUtils.shiftDayIntoMonth(nowMillis, _selectedMonth.value)
        }

        saveTransaction(
            existingId = null,
            amount = draft.amount,
            type = entryType,
            xpendType = draft.type,
            status = TxStatus.COMPLETED,
            categoryId = resolvedCategoryId,
            categoryName = draft.category,
            subcategory = draft.subcategory,
            title = draft.title,
            dateMillis = targetMillis,
            accountId = draft.accountId,
            toAccountId = draft.toAccountId,
            paymentMethod = pm,
            paymentMethodLabel = draft.paymentMethodLabel,
            note = draft.title,
            principalAmount = if (draft.type == XpendTxType.LOAN_REPAYMENT) draft.amount else 0.0,
            feeAmount = 0.0,
            recurring = false,
            loan = draft.type == XpendTxType.LOAN_REPAYMENT
        ) {
            _pendingAiDraft.value = null
            _aiMessages.value = _aiMessages.value + ChatMessageItem(
                id = "ok_${UUID.randomUUID().toString().take(8)}",
                isUser = false,
                text = "Saved to your activity!"
            )
            onPosted()
        }
    }

    fun saveTransaction(
        existingId: String?,
        amount: Double,
        type: EntryType,
        xpendType: XpendTxType = if (type == EntryType.INCOME) XpendTxType.INCOME else XpendTxType.EXPENSE,
        status: TxStatus = TxStatus.COMPLETED,
        categoryId: String,
        categoryName: String = "",
        subcategory: String = "General",
        title: String = "",
        dateMillis: Long,
        accountId: String = financialAccounts.value.firstOrNull()?.id ?: "acc-meezan",
        toAccountId: String? = null,
        paymentMethod: PaymentMethod,
        paymentMethodLabel: String = paymentMethod.label,
        note: String,
        principalAmount: Double = 0.0,
        feeAmount: Double = 0.0,
        recurring: Boolean,
        loan: Boolean,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val resolvedCatName = categoryName.ifBlank {
                categoriesMap.value[categoryId]?.name ?: when (xpendType) {
                    XpendTxType.TRANSFER -> "Own Transfer"
                    XpendTxType.SAVINGS -> "Emergency Fund"
                    XpendTxType.INVESTMENT -> "Gold & Funds"
                    XpendTxType.LOAN_REPAYMENT -> "Personal Loan"
                    else -> "General"
                }
            }
            repository.saveTransaction(
                userId = currentUserId,
                existingId = existingId,
                amount = amount,
                type = type,
                xpendType = xpendType,
                status = status,
                categoryId = categoryId,
                categoryName = resolvedCatName,
                subcategory = subcategory,
                title = title.ifBlank { note.ifBlank { "$resolvedCatName Entry" } },
                dateMillis = dateMillis,
                accountId = accountId,
                toAccountId = toAccountId,
                paymentMethod = paymentMethod,
                paymentMethodLabel = paymentMethodLabel,
                note = note,
                principalAmount = principalAmount,
                feeAmount = feeAmount,
                recurring = recurring,
                loan = loan
            ).onSuccess {
                _selectedMonth.value = YearMonthKey.fromMillis(dateMillis)
                _selectedAnnualYear.value = DateUtils.yearFromMillis(dateMillis)
                _messages.tryEmit(if (existingId == null) "Transaction saved" else "Entry updated")
                onComplete()
            }.onFailure { err ->
                _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "save entry"))
            }
        }
    }

    fun deleteTransaction(transactionId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTransaction(currentUserId, transactionId)
                .onSuccess {
                    _messages.tryEmit("Entry deleted")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "delete entry"))
                }
        }
    }

    fun updateCategoryBudget(categoryId: String, amount: Double) {
        val ym = _selectedMonth.value.formatted()
        viewModelScope.launch {
            repository.setCategoryBudget(currentUserId, ym, categoryId, amount)
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "update budget"))
                }
        }
    }

    fun copyPreviousMonthBudgets() {
        val target = _selectedMonth.value
        val previous = target.previousMonth()
        viewModelScope.launch {
            repository.copyPreviousMonthBudgets(
                userId = currentUserId,
                fromYearMonth = previous.formatted(),
                toYearMonth = target.formatted()
            ).onSuccess { count ->
                if (count == 0) {
                    _messages.tryEmit("No budgets found in ${previous.displayLabel()}")
                } else {
                    _messages.tryEmit("Copied $count budgets from ${previous.displayLabel()}")
                }
            }.onFailure { err ->
                _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "copy budgets"))
            }
        }
    }

    fun applyRecurringAndLoanDeductions() {
        val target = _selectedMonth.value
        val previous = target.previousMonth()
        viewModelScope.launch {
            repository.applyRecurringAndLoanEntries(
                userId = currentUserId,
                fromYearMonth = previous.formatted(),
                toYearMonth = target.formatted()
            ).onSuccess { count ->
                if (count == 0) {
                    _messages.tryEmit("No new recurring or loan deductions pending for ${target.displayLabel()}")
                } else {
                    _messages.tryEmit("Deducted $count recurring/loan entries for ${target.displayLabel()}")
                }
            }.onFailure { err ->
                _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "apply recurring deductions"))
            }
        }
    }

    fun saveCategory(
        existingId: String?,
        name: String,
        type: EntryType,
        iconKey: String,
        colorHex: Long,
        recurring: Boolean,
        loan: Boolean,
        onComplete: () -> Unit
    ) {
        val nextSort = ((categoriesState.value as? UiState.Success)?.data?.maxOfOrNull { it.sortOrder } ?: 14L) + 1L
        viewModelScope.launch {
            repository.saveCategory(
                userId = currentUserId,
                existingId = existingId,
                name = name,
                type = type,
                iconKey = iconKey,
                colorHex = colorHex,
                sortOrder = nextSort,
                recurring = recurring,
                loan = loan
            ).onSuccess {
                _messages.tryEmit(if (existingId == null) "Category added" else "Category updated")
                onComplete()
            }.onFailure { err ->
                _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "save category"))
            }
        }
    }

    fun archiveCategory(categoryId: String, archived: Boolean) {
        viewModelScope.launch {
            repository.setCategoryArchived(currentUserId, categoryId, archived)
                .onSuccess {
                    _messages.tryEmit(if (archived) "Category archived" else "Category restored")
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "update category"))
                }
        }
    }

    fun deleteCategory(categoryId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCategory(currentUserId, categoryId)
                .onSuccess {
                    _messages.tryEmit("Category deleted")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "delete category"))
                }
        }
    }

    fun updateSettings(currencyCode: String, monthlyTargetBudget: Double, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateCurrencyAndTarget(currentUserId, currencyCode, monthlyTargetBudget)
                .onSuccess {
                    _messages.tryEmit("Settings updated")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not save settings")
                }
        }
    }

    fun updateProfileAndSettings(
        displayName: String,
        profileRole: String,
        languageCode: String,
        currencyCode: String,
        monthlyTargetBudget: Double,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateProfileAndSettings(
                userId = currentUserId,
                displayName = displayName,
                profileRole = profileRole,
                languageCode = languageCode,
                currencyCode = currencyCode,
                monthlyTargetBudget = monthlyTargetBudget
            ).onSuccess {
                _messages.tryEmit("Profile & preferences saved")
                onComplete()
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Could not save profile")
            }
        }
    }

    fun updateWealthAndDebt(
        goldValue: Double,
        loanRemaining: Double,
        assets: List<WealthAssetItem>? = null,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateWealthAndDebt(currentUserId, goldValue, loanRemaining, assets)
                .onSuccess {
                    _messages.tryEmit("Assets & liabilities updated")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "update assets"))
                }
        }
    }

    fun saveFinancialAccount(account: FinancialAccount, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveFinancialAccount(currentUserId, account)
                .onSuccess {
                    _messages.tryEmit("Account saved")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "save account"))
                }
        }
    }

    fun deleteFinancialAccount(accountId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteFinancialAccount(currentUserId, accountId)
                .onSuccess {
                    _messages.tryEmit("Account removed")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "remove account"))
                }
        }
    }

    fun saveSavingsGoal(goal: SavingsGoal, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveSavingsGoal(currentUserId, goal)
                .onSuccess {
                    _messages.tryEmit("Savings goal saved")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "save goal"))
                }
        }
    }

    fun deleteSavingsGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(currentUserId, goalId)
                .onSuccess { _messages.tryEmit("Goal removed") }
                .onFailure { err -> _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "delete goal")) }
        }
    }

    fun saveKamaiti(kamaiti: KamaitiGroup, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveKamaiti(currentUserId, kamaiti)
                .onSuccess {
                    _messages.tryEmit("Kamaiti pool updated")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "save Kamaiti"))
                }
        }
    }

    fun resetCurrentMonth(resetBudgets: Boolean, onComplete: () -> Unit = {}) {
        val ym = _selectedMonth.value
        viewModelScope.launch {
            repository.resetMonthEntries(currentUserId, ym.formatted(), resetBudgets)
                .onSuccess { deletedCount ->
                    _messages.tryEmit("Cleared $deletedCount entries for ${ym.displayLabel()}")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "reset month"))
                }
        }
    }

    fun clearAllEntries(clearBudgets: Boolean = false, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearAllEntries(currentUserId, clearBudgets)
                .onSuccess { deletedCount ->
                    _messages.tryEmit("Cleared all $deletedCount entries")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(XpendErrorMapper.formatUserMessage(err, "clear entries"))
                }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorFallback, rootError)
                emit(UiState.Error(XpendErrorMapper.formatUserMessage(rootError, errorFallback.lowercase())))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private companion object {
        const val TAG = "XpendVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
