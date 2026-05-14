package com.ksheerasagara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ksheerasagara.app.data.CattleType
import com.ksheerasagara.app.data.CowEntity
import com.ksheerasagara.app.data.ExpenseCategory
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.HealthRecordEntity
import com.ksheerasagara.app.data.HealthStatus
import com.ksheerasagara.app.data.IncomeEntity
import com.ksheerasagara.app.data.MarketInsightEntity
import com.ksheerasagara.app.data.MarketTrend
import com.ksheerasagara.app.data.PaymentEntity
import com.ksheerasagara.app.data.PaymentStatus
import com.ksheerasagara.app.data.PaymentType
import com.ksheerasagara.app.auth.model.AuthStatus
import com.ksheerasagara.app.auth.ui.ForgotPasswordScreen
import com.ksheerasagara.app.auth.ui.LoginScreen
import com.ksheerasagara.app.auth.ui.SignupScreen
import com.ksheerasagara.app.auth.ui.SplashScreen
import com.ksheerasagara.app.auth.viewmodel.AuthViewModel
import com.ksheerasagara.app.ai.ui.AIAssistantScreen
import com.ksheerasagara.app.ai.viewmodel.AIAssistantViewModel
import com.ksheerasagara.app.navigation.AppRoutes
import com.ksheerasagara.app.ui.AppViewModel
import com.ksheerasagara.app.ui.KsheeraUiState
import com.ksheerasagara.app.ui.theme.KsheeraTheme
import com.ksheerasagara.app.logic.money
import com.ksheerasagara.app.logic.todayStartMillis
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Green = Color(0xFF1F7A4D)
private val DarkGreen = Color(0xFF0B4B2B)
private val SoftGreen = Color(0xFFEAF6EE)
private val Red = Color(0xFFB33A3A)
private val SoftRed = Color(0xFFFFECEC)
private val Gray = Color(0xFF667268)

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = application as KsheeraSagaraApp
                @Suppress("UNCHECKED_CAST")
                return AppViewModel(app.container.authRepository, app.container.repository, app.container.backupManager, app.container.reportExporter, app.container.reminderScheduler) as T
            }
        }
    }
    private val authViewModel: AuthViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = application as KsheeraSagaraApp
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(app.container.authRepository) as T
            }
        }
    }
    private val aiViewModel: AIAssistantViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = application as KsheeraSagaraApp
                @Suppress("UNCHECKED_CAST")
                return AIAssistantViewModel(app.container.aiRepository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.state.collectAsState()
            val authState by authViewModel.uiState.collectAsState()
            KsheeraTheme(darkTheme = state.settings.darkTheme) { KsheeraApp(state, viewModel, authState, authViewModel, aiViewModel) }
        }
    }
}

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Default.Home),
    Ledger("ledger", "Ledger", Icons.Default.Save),
    Herd("herd", "Herd", Icons.Default.Pets),
    Insights("insights", "Insights", Icons.Default.BarChart),
    Market("market", "Market", Icons.Default.Storefront)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KsheeraApp(state: KsheeraUiState, vm: AppViewModel, authState: com.ksheerasagara.app.auth.model.AuthUiState, authViewModel: AuthViewModel, aiViewModel: AIAssistantViewModel) {
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    val current by nav.currentBackStackEntryAsState()
    var incomeDialog by remember { mutableStateOf(false) }
    var expenseDialog by remember { mutableStateOf(false) }
    var cowDialog by remember { mutableStateOf(false) }
    var paymentDialog by remember { mutableStateOf(false) }
    var healthDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.lastMessage) { state.lastMessage?.let { snack.showSnackbar(it) } }
    if (authState.authStatus is AuthStatus.Loading) {
        SplashScreen()
        return
    }
    if (state.authUser == null) {
        AuthRoot(authState, authViewModel)
        return
    }
    LaunchedEffect(Unit) { vm.seedDemoIfEmpty() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ksheera-Sagara", fontWeight = FontWeight.Black, color = DarkGreen) },
                actions = {
                    IconButton({ nav.navigate("profile") }) { Icon(Icons.Default.AccountCircle, "Profile") }
                    IconButton({ nav.navigate("payments") }) { Icon(Icons.Default.Payments, "Payments") }
                    IconButton({ nav.navigate("health") }) { Icon(Icons.Default.Notifications, "Health reminders") }
                    IconButton({ nav.navigate("settings") }) { Icon(Icons.Default.Settings, "Settings") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            if (!state.needsSetup && current?.destination?.route in Tab.entries.map { it.route }) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = current?.destination?.route == tab.route,
                            onClick = { nav.navigate(tab.route) { launchSingleTop = true; popUpTo(Tab.Home.route) } },
                            icon = { Icon(tab.icon, null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (state.needsSetup) {
                SetupScreen(state, vm)
            } else {
                NavHost(nav, Tab.Home.route) {
                    composable(Tab.Home.route) { HomeScreen(state, vm, nav, { incomeDialog = true }, { expenseDialog = true }) }
                    composable(Tab.Ledger.route) { LedgerScreen(state, vm, { incomeDialog = true }, { expenseDialog = true }) }
                    composable(Tab.Herd.route) { HerdScreen(state, vm, nav, { cowDialog = true }) }
                    composable(Tab.Insights.route) { InsightsScreen(state, vm) }
                    composable(Tab.Market.route) { MarketScreen(state, vm, nav) }
                    composable("profile") { ProfileScreen(state, vm, nav, onLogout = { authViewModel.logout() }) }
                    composable("payments") { PaymentsScreen(state, vm, { paymentDialog = true }) }
                    composable("health") { HealthScreen(state, vm, { healthDialog = true }) }
                    composable("settings") { SettingsScreen(state, vm, nav, onLogout = { authViewModel.logout() }) }
                    composable("cattle/{id}", listOf(navArgument("id") { type = NavType.LongType })) { CattleDetailsScreen(state, vm, nav, it.arguments?.getLong("id") ?: 0L) }
                    composable("feed/{id}", listOf(navArgument("id") { type = NavType.LongType })) { FeedDetailsScreen(state, vm, nav, it.arguments?.getLong("id") ?: 0L) }
                    composable("insight/{id}", listOf(navArgument("id") { type = NavType.LongType })) { InsightDetailsScreen(state, vm, nav, it.arguments?.getLong("id") ?: 0L) }
                    composable("marketGuide") { MarketGuideScreen(nav) }
                    composable("trendAnalytics") { TrendAnalyticsScreen(state, vm, nav) }
                    composable("watchlist") { WatchlistScreen(state, vm, nav) }
                    composable(AppRoutes.AI_ASSISTANT) { AIAssistantScreen(nav, aiViewModel) }
                }
            }
        }
    }

    if (incomeDialog) IncomeDialog(state, { incomeDialog = false }) { vm.addIncome(it); incomeDialog = false }
    if (expenseDialog) ExpenseDialog(state, { expenseDialog = false }) { vm.addExpense(it); expenseDialog = false }
    if (cowDialog) CowDialog({ cowDialog = false }) { vm.addCow(it); cowDialog = false }
    if (paymentDialog) PaymentDialog({ paymentDialog = false }) { vm.addPayment(it); paymentDialog = false }
    if (healthDialog) HealthRecordDialog(state, { healthDialog = false }) { vm.addHealthRecord(it); healthDialog = false }
}

@Composable
private fun AuthRoot(authState: com.ksheerasagara.app.auth.model.AuthUiState, vm: AuthViewModel) {
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(authState.snackbarMessage) {
        authState.snackbarMessage?.let {
            snack.showSnackbar(it)
            vm.clearMessage()
        }
    }
    Scaffold(snackbarHost = { SnackbarHost(snack) }) { padding ->
        NavHost(navController = nav, startDestination = "login", modifier = Modifier.padding(padding)) {
            composable("login") {
                LoginScreen(
                    isLoading = authState.isLoading,
                    onLogin = vm::login,
                    onGoogle = vm::signInWithGoogle,
                    onForgot = { nav.navigate("forgot") },
                    onSignup = { nav.navigate("signup") }
                )
            }
            composable("signup") {
                SignupScreen(
                    isLoading = authState.isLoading,
                    onSignup = vm::signup,
                    onGoogle = vm::signInWithGoogle,
                    onLogin = { nav.popBackStack() }
                )
            }
            composable("forgot") {
                ForgotPasswordScreen(
                    isLoading = authState.isLoading,
                    onSend = vm::sendPasswordReset,
                    onBackToLogin = { nav.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun SetupScreen(state: KsheeraUiState, vm: AppViewModel) {
    var farm by remember { mutableStateOf(state.settings.farmName.ifBlank { "Shri Krishna Dairy" }) }
    var location by remember { mutableStateOf(state.settings.location.ifBlank { "Village" }) }
    var rate by remember { mutableStateOf(state.settings.defaultPricePerLiter.toString()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Set up your farm", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        OutlinedTextField(farm, { farm = it }, label = { Text("Farm name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
        DecimalField(rate, { rate = it }, "Milk rate per liter")
        Button({ vm.completeSetup(farm, location, rate.toDoubleOrNull() ?: 52.0); vm.seedDemoIfEmpty(true) }, Modifier.fillMaxWidth()) { Text("Start") }
    }
}

@Composable
private fun HomeScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, onIncome: () -> Unit, onExpense: () -> Unit) {
    var deleteSlip by remember { mutableStateOf<IncomeEntity?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { FinancialCard(state) { nav.navigate(Tab.Insights.route) } }
        item { ProfitCard(state) }
        item { Button(onIncome, Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(8.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Quick Log Milk Slip", fontWeight = FontWeight.Bold) } }
        item { OutlinedButton({ nav.navigate(AppRoutes.AI_ASSISTANT) }, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(8.dp)) { Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("Open AI Dairy Assistant", fontWeight = FontWeight.Bold) } }
        item { HerdStats(state, nav) }
        item { PendingPayment(state, vm) { nav.navigate("payments") } }
        item { SearchField(state.milkSlipSearch, vm::setMilkSlipSearch, "Search milk slips") }
        item { SectionHeader("Recent Milk Slips", "View all") { nav.navigate(Tab.Ledger.route) } }
        val slips = state.incomes.filter { state.milkSlipSearch.isBlank() || state.cowName(it.cowId).contains(state.milkSlipSearch, true) || date(it.date).contains(state.milkSlipSearch, true) }.take(4)
        if (slips.isEmpty()) item { EmptyState("No slips yet", "Use Quick Log to save today's milk.") }
        items(slips) { MilkSlipRow(it, state.cowName(it.cowId), { nav.navigate(Tab.Ledger.route) }, { deleteSlip = it }) }
        item { ExpenseFilterRow(state, vm) }
        items(filteredExpenses(state).take(4)) { ExpenseRow(it, state.cowName(it.cowId)) { vm.deleteExpense(it) } }
        item { OutlinedButton({ nav.navigate(Tab.Market.route) }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Storefront, null); Spacer(Modifier.width(8.dp)); Text("Open Market Live") } }
    }
    deleteSlip?.let { ConfirmDialog("Delete milk slip?", "This removes the saved entry.", { deleteSlip = null }) { vm.deleteIncome(it); deleteSlip = null } }
}

@Composable
private fun LedgerScreen(state: KsheeraUiState, vm: AppViewModel, onIncome: () -> Unit, onExpense: () -> Unit) {
    var deleteSlip by remember { mutableStateOf<IncomeEntity?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Daily Income Log", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black) }
        item { InlineMilkEntry(state, vm) }
        item { LastEntry(state) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onIncome, Modifier.weight(1f)) { Text("Add Slip") }
            OutlinedButton(onExpense, Modifier.weight(1f)) { Text("Add Expense") }
        } }
        item { SearchField(state.milkSlipSearch, vm::setMilkSlipSearch, "Search by cow/date") }
        items(state.incomes.filter { state.milkSlipSearch.isBlank() || state.cowName(it.cowId).contains(state.milkSlipSearch, true) || date(it.date).contains(state.milkSlipSearch, true) }) { MilkSlipRow(it, state.cowName(it.cowId), {}, { deleteSlip = it }) }
        item { ExpenseFilterRow(state, vm) }
        items(filteredExpenses(state)) { ExpenseRow(it, state.cowName(it.cowId)) { vm.deleteExpense(it) } }
    }
    deleteSlip?.let { ConfirmDialog("Delete milk slip?", "Reports will update immediately.", { deleteSlip = null }) { vm.deleteIncome(it); deleteSlip = null } }
}

@Composable
private fun InlineMilkEntry(state: KsheeraUiState, vm: AppViewModel) {
    var liters by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("4.5") }
    var snf by remember { mutableStateOf("") }
    var session by remember { mutableStateOf("Morning") }
    val cow = state.activeCows.firstOrNull()
    val amount = (liters.toDoubleOrNull() ?: 0.0) * state.settings.defaultPricePerLiter
    AppCard(SoftGreen) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            InfoPill("Session", session)
            InfoPill("Rate", "${money(state.settings.defaultPricePerLiter)}/L")
        }
        Text(money(amount), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = DarkGreen)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Morning", "Evening").forEach { AssistChip({ session = it }, label = { Text(it) }) } }
        DecimalField(liters, { liters = it }, "Liters collected")
        DecimalField(fat, { fat = it }, "Fat %")
        DecimalField(snf, { snf = it }, "SNF % optional")
        Button(enabled = cow != null && (liters.toDoubleOrNull() ?: 0.0) > 0, onClick = {
            val l = liters.toDoubleOrNull() ?: 0.0
            vm.addIncome(IncomeEntity(cowId = cow?.id ?: 0L, date = todayStartMillis(), morningQuantity = if (session == "Morning") l else 0.0, eveningQuantity = if (session == "Evening") l else 0.0, fatPercentage = fat.toDoubleOrNull() ?: 0.0, pricePerLiter = state.settings.defaultPricePerLiter, snfPercentage = snf.toDoubleOrNull(), session = session))
            liters = ""
        }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Save, null); Text("Save Slip") }
    } }
}

@Composable
private fun HerdScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, onAdd: () -> Unit) {
    var remove by remember { mutableStateOf<CowEntity?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Cow-wise Analysis", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Button(onAdd) { Icon(Icons.Default.Add, null); Text("Add") }
        } }
        item { BestCow(state) }
        item { AverageProfit(state) }
        item { SearchField(state.cattleSearch, vm::setCattleSearch, "Search cattle") }
        val cows = state.cows.filter { state.cattleSearch.isBlank() || it.name.contains(state.cattleSearch, true) || it.tag().contains(state.cattleSearch, true) }
        if (cows.isEmpty()) item { EmptyState("No cattle found", "Add cattle to start tracking.") }
        items(cows) { cow -> CowRow(cow, state, { nav.navigate("cattle/${cow.id}") }, { remove = cow }) }
    }
    remove?.let { ConfirmDialog("Delete cattle?", "This removes ${it.name}.", { remove = null }) { vm.deleteCow(it); remove = null } }
}

@Composable
private fun CattleDetailsScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, cowId: Long) {
    val cow = state.cowById(cowId) ?: return Missing(nav, "Cattle not found")
    var edit by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackTitle(nav, cow.name) }
        item { AppCard { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { Avatar(cow.healthStatus); Column { Text(cow.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black); Text("${cow.tag()} - ${cow.breed}", color = Gray) } }
                Row { IconButton({ edit = true }) { Icon(Icons.Default.Edit, "Edit") }; IconButton({ delete = true }) { Icon(Icons.Default.Delete, "Delete") } }
            }
            InfoList(listOf("Health condition" to cow.healthStatus.label, "Pregnancy status" to cow.pregnancyStatus, "Last milk date" to (cow.lastMilkDate?.let { date(it) } ?: "Not recorded"), "Feed tracking" to money(cow.dailyFeedCost), "Notes" to cow.notes.ifBlank { "No notes" }))
        } } }
        item { MetricRow(listOf("Daily" to money(state.cowDailyProfit(cow.id)), "Weekly" to money(state.cowProfit(cow.id) / 4.0), "Monthly" to money(state.cowProfit(cow.id)))) }
        item { ChartCard("Daily yield graph", state.cowIncomes(cow.id).map { it.morningQuantity + it.eveningQuantity }.ifEmpty { listOf(5.8, 6.4, 6.1, 7.0) }) }
        item {
            InfoList(
                listOf(
                    "Milk history" to state.cowIncomes(cow.id).joinToString("\n") { "${date(it.date)} - ${(it.morningQuantity + it.eveningQuantity).one()}L" },
                    "Expenses" to state.cowExpenses(cow.id).joinToString("\n") { "${it.category.label} - ${money(it.amount)}" },
                    "Health records" to state.cowHealth(cow.id).joinToString("\n") { "${date(it.date)} - ${it.condition}" },
                    "Vaccinations" to state.cowVaccinations(cow.id).joinToString("\n") { "${it.vaccineName} due ${date(it.nextDueDate)}" }
                )
            )
        }
    }
    if (edit) EditCowDialog(cow, { edit = false }) { vm.updateCow(it); edit = false }
    if (delete) ConfirmDialog("Delete cattle?", "This removes ${cow.name}.", { delete = false }) { vm.deleteCow(cow); delete = false; nav.popBackStack() }
}

@Composable
private fun InsightsScreen(state: KsheeraUiState, vm: AppViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Insights Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black) }
        item { Chips(listOf("Daily", "Weekly", "Monthly", "Yearly"), state.reportRange, vm::setReportRange) }
        item { MetricRow(listOf("Milk" to "${state.reportIncomes.sumOf { it.morningQuantity + it.eveningQuantity }.one()}L", "Income" to money(state.reportIncome), "Expense" to money(state.reportExpense), "Profit" to money(state.reportIncome - state.reportExpense))) }
        item { ChartCard("Daily milk production", state.reportIncomes.map { it.morningQuantity + it.eveningQuantity }.ifEmpty { listOf(34.0, 36.2, 33.5, 38.0) }) }
        item { ChartCard("Weekly income", listOf(8200.0, 9100.0, 8700.0, 9600.0)) }
        item { ChartCard("Fat percentage trends", state.reportIncomes.map { it.fatPercentage }.ifEmpty { listOf(4.1, 4.4, 4.3, 4.6) }) }
        item { InfoList(state.reportExpenses.groupBy { it.category.label }.map { it.key to money(it.value.sumOf { e -> e.amount }) }.ifEmpty { listOf("Expense distribution" to "No expenses yet") }) }
        item { InfoList(state.activeCows.sortedByDescending { state.cowProfit(it.id) }.take(3).map { it.name to money(state.cowProfit(it.id).coerceAtLeast(0.0)) }.ifEmpty { listOf("Top performing cattle" to "Add cattle to compare") }) }
        item { Button({ vm.exportPdf() }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Download, null); Text("Export PDF Report") } }
    }
}

@Composable
private fun MarketScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Market Live", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) { Stat(money(state.settings.defaultPricePerLiter) + "/L", "Milk", Modifier.weight(1f)); Stat("Stable", "Feed", Modifier.weight(1f)); Stat("High", "Demand", Modifier.weight(1f)) } }
        item { SectionHeader("Feed & Fodder Prices", "Watchlist") { nav.navigate("watchlist") } }
        items(state.feedPrices) { FeedRow(it, { nav.navigate("feed/${it.id}") }, { vm.addToWatchlist(it.name, it.category, it.currentPrice) }) }
        item { SectionHeader("Market Insights", "View Guide") { nav.navigate("marketGuide") } }
        items(state.marketInsights.filter { !it.dismissed }) { insight -> InsightCard(insight, { nav.navigate("insight/${insight.id}") }, { vm.dismissInsight(insight) }, { vm.saveInsight(insight) }) }
        item { SectionHeader("Price Trend Chart", "Open") { nav.navigate("trendAnalytics") } }
        item { MarketChart(state, vm) }
        item { SectionHeader("Watched Items", "Manage") { nav.navigate("watchlist") } }
        items(state.watchlist.take(3)) { WatchRow(it.itemName, it.itemType) { vm.removeFromWatchlist(it) } }
        item { SectionHeader("Market Alerts", "") {} }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) { listOf("Price drop", "Shortage", "Demand", "Weather").forEach { AlertMini(it, Modifier.weight(1f)) { vm.scheduleDailyReminder() } } } }
    }
}

@Composable
private fun FeedDetailsScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, id: Long) {
    val feed = state.feedPrices.firstOrNull { it.id == id } ?: return Missing(nav, "Feed not found")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackTitle(nav, feed.name) }
        item { AppCard { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(feed.category, color = Gray); Text(money(feed.currentPrice), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black); Text("${feed.demandLevel} demand - ${feed.trend.label}", color = if (feed.trend == MarketTrend.UP) Red else Green) } } }
        item { ChartCard("Historical prices", state.trendHistory.filter { it.itemName == feed.name || it.itemType == feed.category }.map { it.price }.ifEmpty { listOf(feed.currentPrice * .94, feed.currentPrice, feed.currentPrice * 1.02) }) }
        item { InfoList(listOf("Best buying period" to feed.bestBuyingPeriod, "Nearby suppliers" to feed.suppliers, "Market advice" to feed.advice)) }
        item { Button({ vm.addToWatchlist(feed.name, feed.category, feed.currentPrice) }, Modifier.fillMaxWidth()) { Text("Save to Watchlist") } }
    }
}

@Composable
private fun InsightDetailsScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, id: Long) {
    val insight = state.marketInsights.firstOrNull { it.id == id } ?: return Missing(nav, "Insight not found")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackTitle(nav, insight.title) }
        item { InfoList(listOf("Full description" to insight.fullDescription, "Suggested actions" to insight.suggestedAction, "Related trends" to "Milk, feed, and fodder movement this week.", "Expert recommendation" to "Act in small batches and preserve cash flow.")) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) { Button({ vm.saveInsight(insight) }, Modifier.weight(1f)) { Text("Save") }; OutlinedButton({ vm.dismissInsight(insight); nav.popBackStack() }, Modifier.weight(1f)) { Text("Dismiss") } } }
    }
}

@Composable
private fun PaymentsScreen(state: KsheeraUiState, vm: AppViewModel, onAdd: () -> Unit) {
    var remove by remember { mutableStateOf<PaymentEntity?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Payments", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black); Button(onAdd) { Icon(Icons.Default.Add, null); Text("Add") } } }
        item { MetricRow(listOf("Pending" to money(state.pendingAmount), "Paid" to money(state.payments.filter { it.status == PaymentStatus.PAID }.sumOf { p -> p.amount }))) }
        item { Chips(listOf("All", "Pending", "Paid", "Supplier", "Customer"), state.paymentFilter, vm::setPaymentFilter) }
        items(state.payments.filter { state.paymentFilter == "All" || it.status.label == state.paymentFilter || it.type.label == state.paymentFilter }) { PaymentRow(it, { vm.markPaymentPaid(it) }, { remove = it }) }
    }
    remove?.let { ConfirmDialog("Delete payment?", "Remove ${it.partyName}?", { remove = null }) { vm.deletePayment(it); remove = null } }
}

@Composable
private fun HealthScreen(state: KsheeraUiState, vm: AppViewModel, onAdd: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Health & Reminders", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black); Button(onAdd) { Text("Record") } } }
        item { MetricRow(listOf("Sick" to state.activeCows.count { it.healthStatus == HealthStatus.SICK }.toString(), "Pregnant" to state.activeCows.count { it.healthStatus == HealthStatus.PREGNANT }.toString(), "Due" to state.vaccinations.count { !it.completed }.toString())) }
        item { SectionHeader("Vaccination reminders", "Notify") { vm.scheduleDailyReminder() } }
        items(state.vaccinations) { RowCard("${state.cowName(it.cowId)} - ${it.vaccineName}", "Due ${date(it.nextDueDate)}") { vm.completeVaccination(it) } }
        item { SectionHeader("Health records", "") {} }
        items(state.healthRecords) { RowCard("${state.cowName(it.cowId)} - ${it.condition}", "${date(it.date)} ${it.medicine}") { vm.deleteHealthRecord(it) } }
    }
}

@Composable
private fun SettingsScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        RowCard("Profile", state.authUser?.email ?: "View signed-in user") { nav.navigate("profile") }
        RowCard("Dark theme", "Premium green theme") { vm.setDarkTheme(!state.settings.darkTheme) }
        SelectField("Language", state.settings.languageCode, listOf("en" to "English", "kn" to "Kannada", "hi" to "Hindi", "te" to "Telugu", "ta" to "Tamil"), vm::setLanguage)
        RowCard("Daily reminder", "Local notification support") { vm.scheduleDailyReminder() }
        RowCard("Backup data", "Export offline database backup") { vm.exportBackup() }
        RowCard("Restore data", "Restore latest backup") { vm.restoreLatestBackup() }
        Button({ vm.exportPdf() }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Download, null); Text("Export PDF summary") }
        OutlinedButton(onLogout, Modifier.fillMaxWidth()) { Text("Logout") }
    }
}

@Composable
private fun ProfileScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController, onLogout: () -> Unit) {
    val user = state.authUser
    var name by remember(user?.id) { mutableStateOf(user?.displayName.orEmpty()) }
    var mobile by remember(user?.id) { mutableStateOf(user?.mobileNumber.orEmpty()) }
    var location by remember(user?.id) { mutableStateOf(user?.location.orEmpty()) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackTitle(nav, "Profile") }
        if (user == null) {
            item { EmptyState("No user signed in", "Login again to view profile details.") }
            return@LazyColumn
        }
        item {
            AppCard(SoftGreen) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = CircleShape, color = DarkGreen, modifier = Modifier.size(58.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(user.displayName.take(1).ifBlank { user.email.take(1) }.uppercase(), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(user.displayName.ifBlank { "Dairy user" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = DarkGreen)
                        Text(user.email, color = Gray)
                    }
                }
            }
        }
        item {
            InfoList(
                listOf(
                    "Account ID" to user.id,
                    "Provider" to providerLabel(user.provider),
                    "Email" to user.email,
                    "Photo URL" to (user.photoUrl ?: "")
                )
            )
        }
        item {
            AppCard {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit profile", fontWeight = FontWeight.Black)
                    OutlinedTextField(name, { name = it }, label = { Text("Display name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(mobile, { mobile = it }, label = { Text("Mobile number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button({ vm.updateProfile(name, mobile, location) }, Modifier.fillMaxWidth()) { Text("Save profile") }
                }
            }
        }
        item { OutlinedButton(onLogout, Modifier.fillMaxWidth()) { Text("Logout") } }
    }
}

@Composable
private fun MarketGuideScreen(nav: NavHostController) { GuideScreen(nav, "Market Guide", listOf("Market tips" to "Compare cooperative and private rates before pickup.", "Buying advice" to "Buy fodder in weekly lots unless prices are falling.", "Seasonal trends" to "Festival demand can lift high-fat milk rates.", "Milk pricing" to "Fat and SNF premiums can beat base-rate gains.", "Feed optimization" to "Balance green fodder, dry hay, and protein meal.")) }

@Composable
private fun TrendAnalyticsScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackTitle(nav, "Trend Analytics") }
        item { Chips(listOf("Weekly", "Monthly", "6-month"), state.chartRange, vm::setChartRange) }
        item { Chips(listOf("Milk", "Feed", "Fodder", "Medicine"), state.chartType, vm::setChartType) }
        item { ChartCard(state.chartType, state.trendHistory.filter { it.itemName == state.chartType || it.itemType == state.chartType }.map { it.price }.ifEmpty { listOf(52.0, 53.0, 52.6, 54.2) }) }
    }
}

@Composable
private fun WatchlistScreen(state: KsheeraUiState, vm: AppViewModel, nav: NavHostController) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackTitle(nav, "Watchlist") }
        if (state.watchlist.isEmpty()) item { EmptyState("No watched items", "Save items from Market Live.") }
        items(state.watchlist) { WatchRow(it.itemName, it.itemType) { vm.removeFromWatchlist(it) } }
    }
}

@Composable
private fun GuideScreen(nav: NavHostController, title: String, items: List<Pair<String, String>>) { LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { item { BackTitle(nav, title) }; item { InfoList(items) } } }

@Composable
private fun FinancialCard(state: KsheeraUiState, onDetails: () -> Unit) { AppCard(SoftGreen) { Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text("Financial Health", fontWeight = FontWeight.Bold); Text(if (state.todayProfit >= 0) "Profit increased this week." else "Costs need review.", color = Gray) }; TextButton(onDetails) { Text("View Details") } } } }
@Composable
private fun ProfitCard(state: KsheeraUiState) { val target = 55000.0; val profit = state.reportIncome - state.reportExpense; AppCard { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text("Monthly Profit/Loss", fontWeight = FontWeight.Bold); Text(money(profit), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = if (profit >= 0) Green else Red); Progress((profit.coerceAtLeast(0.0) / target).toFloat()); Text("Target ${money(target)}", color = Gray) } } }
@Composable
private fun HerdStats(state: KsheeraUiState, nav: NavHostController) { val sick = state.activeCows.count { it.healthStatus == HealthStatus.SICK }; val dry = state.activeCows.count { it.healthStatus == HealthStatus.DRY }; LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(listOf("Total" to state.activeCows.size, "Milking" to (state.activeCows.size - sick - dry).coerceAtLeast(0), "Sick" to sick, "Dry" to dry)) { Stat(it.second.toString(), it.first, Modifier.width(112.dp).clickable { nav.navigate(Tab.Herd.route) }) } } }
@Composable
private fun PendingPayment(state: KsheeraUiState, vm: AppViewModel, open: () -> Unit) { val p = state.pendingPayments.firstOrNull(); AppCard(if (p == null) MaterialTheme.colorScheme.surface else SoftRed, modifier = Modifier.clickable { open() }) { Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text("Pending Payment", fontWeight = FontWeight.Bold); Text(p?.let { "${money(it.amount)} - due ${daysDue(it.dueDate)} days" } ?: "All settled", color = Gray) }; if (p != null) Button({ vm.markPaymentPaid(p) }, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("Settle") } } } }

@Composable
private fun BestCow(state: KsheeraUiState) { val cow = state.activeCows.maxByOrNull { state.cowProfit(it.id) }; AppCard(SoftGreen) { Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) { Column { Text("Most Profitable Cow", fontWeight = FontWeight.Bold); Text(cow?.name ?: "No cattle yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black); Text(cow?.tag() ?: "Add cattle to compare", color = Gray) }; Text(money(cow?.let { state.cowProfit(it.id).coerceAtLeast(0.0) } ?: 0.0), color = DarkGreen, fontWeight = FontWeight.Black) } } }
@Composable
private fun AverageProfit(state: KsheeraUiState) { val avg = if (state.activeCows.isEmpty()) 0.0 else state.activeCows.sumOf { state.cowProfit(it.id).coerceAtLeast(0.0) } / state.activeCows.size; MetricRow(listOf("Daily" to money(avg / 30), "Weekly" to money(avg / 4), "Monthly" to money(avg))) }
@Composable
private fun CowRow(cow: CowEntity, state: KsheeraUiState, open: () -> Unit, delete: () -> Unit) { var menu by remember { mutableStateOf(false) }; AppCard(modifier = Modifier.clickable { open() }) { Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) { Avatar(cow.healthStatus); Column(Modifier.weight(1f)) { Text(cow.name, fontWeight = FontWeight.Black); Text("Tag ${cow.tag()} - ${cow.healthStatus.label}", color = Gray); Text("Yield ${state.cowIncomes(cow.id).take(7).sumOf { it.morningQuantity + it.eveningQuantity }.one()}L - Feed ${money(cow.dailyFeedCost)}", color = Gray) }; Text(if (state.cowProfit(cow.id) >= 0) "Up" else "Down", color = if (state.cowProfit(cow.id) >= 0) Green else Red); Box { IconButton({ menu = true }) { Icon(Icons.Default.MoreVert, "Actions") }; DropdownMenu(menu, { menu = false }) { DropdownMenuItem({ Text("Open details") }, { menu = false; open() }); DropdownMenuItem({ Text("Delete") }, { menu = false; delete() }) } } } } }

@Composable
private fun FeedRow(feed: com.ksheerasagara.app.data.FeedPriceEntity, open: () -> Unit, watch: () -> Unit) { AppCard(modifier = Modifier.clickable { open() }) { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(feed.name, fontWeight = FontWeight.Black); Text(feed.category, color = Gray); Text("${feed.demandLevel} Demand - ${feed.trend.label}", color = if (feed.trend == MarketTrend.UP) Red else Green) }; Text(money(feed.currentPrice), fontWeight = FontWeight.Black); IconButton(watch) { Icon(Icons.Default.Notifications, "Watch") } } } }
@Composable
private fun InsightCard(insight: MarketInsightEntity, open: () -> Unit, dismiss: () -> Unit, save: () -> Unit) { AppCard(modifier = Modifier.clickable { open() }) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(insight.title, fontWeight = FontWeight.Black); IconButton(dismiss, Modifier.size(36.dp)) { Icon(Icons.Default.Close, "Dismiss") } }; Text(insight.summary, color = Gray); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedButton(save) { Text("Save") }; OutlinedButton(open) { Text("Details") } } } } }
@Composable
private fun MarketChart(state: KsheeraUiState, vm: AppViewModel) { AppCard { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Chips(listOf("Weekly", "Monthly", "6-month"), state.chartRange, vm::setChartRange); Chips(listOf("Milk", "Feed", "Fodder", "Medicine"), state.chartType, vm::setChartType); Chart(state.trendHistory.filter { it.itemName == state.chartType || it.itemType == state.chartType }.map { it.price }.ifEmpty { listOf(52.0, 53.4, 52.8, 54.1) }) } } }

@Composable
private fun PaymentRow(p: PaymentEntity, paid: () -> Unit, delete: () -> Unit) { AppCard { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(p.partyName, fontWeight = FontWeight.Bold); Text("${p.type.label} - ${p.status.label} - due ${date(p.dueDate)}", color = Gray) }; Text(money(p.amount), fontWeight = FontWeight.Bold); if (p.status == PaymentStatus.PENDING) IconButton(paid) { Icon(Icons.Default.CheckCircle, "Paid") }; IconButton(delete) { Icon(Icons.Default.Delete, "Delete") } } } }
@Composable
private fun RowCard(title: String, subtitle: String, action: () -> Unit) { AppCard(modifier = Modifier.clickable { action() }) { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, color = Gray) }; Icon(Icons.Default.CheckCircle, null, tint = Green) } } }
@Composable
private fun WatchRow(name: String, type: String, remove: () -> Unit) { AppCard { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text(name, fontWeight = FontWeight.Bold); Text(type, color = Gray) }; IconButton(remove) { Icon(Icons.Default.Delete, "Remove") } } } }
@Composable
private fun AlertMini(text: String, modifier: Modifier, action: () -> Unit) { AppCard(SoftRed, modifier = modifier.clickable { action() }) { Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Warning, null, tint = Red); Text(text, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium) } } }

@Composable
private fun LastEntry(state: KsheeraUiState) { val last = state.incomes.drop(1).firstOrNull(); AppCard { Column(Modifier.padding(12.dp)) { Text("Last Entry", fontWeight = FontWeight.Bold); Text(last?.let { "Yesterday: ${(it.morningQuantity + it.eveningQuantity).one()}L -> ${money(it.totalAmount)}" } ?: "No previous slip yet", color = Gray) } } }
@Composable
private fun MilkSlipRow(row: IncomeEntity, cow: String, open: () -> Unit, delete: () -> Unit) { AppCard(modifier = Modifier.clickable { open() }) { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(cow.ifBlank { "Milk collection" }, fontWeight = FontWeight.Bold); Text("${date(row.date)} - ${(row.morningQuantity + row.eveningQuantity).one()}L - Fat ${row.fatPercentage.one()}%", color = Gray) }; Text(money(row.totalAmount), fontWeight = FontWeight.Bold); IconButton(delete) { Icon(Icons.Default.Delete, "Delete") } } } }
@Composable
private fun ExpenseRow(row: ExpenseEntity, cow: String, delete: () -> Unit) { AppCard { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(row.category.label, fontWeight = FontWeight.Bold); Text("${row.description.ifBlank { "Farm expense" }} - ${cow.ifBlank { "General" }}", color = Gray) }; Text(money(row.amount), color = Red, fontWeight = FontWeight.Bold); IconButton(delete) { Icon(Icons.Default.Delete, "Delete") } } } }

@Composable
private fun MetricRow(items: List<Pair<String, String>>) { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) { items.forEach { Stat(it.second, it.first, Modifier.weight(1f)) } } }
@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier) { AppCard(modifier = modifier) { Column(Modifier.padding(12.dp)) { Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = DarkGreen); Text(label, color = Gray) } } }
@Composable
private fun SectionHeader(title: String, action: String, onAction: () -> Unit) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black); if (action.isNotBlank()) TextButton(onAction) { Text(action) } } }
@Composable
private fun SearchField(value: String, change: (String) -> Unit, label: String) { OutlinedTextField(value, change, label = { Text(label) }, leadingIcon = { Icon(Icons.Default.Search, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
@Composable
private fun ExpenseFilterRow(state: KsheeraUiState, vm: AppViewModel) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { SectionHeader("Farm Expenses", "Add") {}; LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(listOf("All") + ExpenseCategory.entries.map { it.label }) { f -> AssistChip({ vm.setExpenseFilter(f) }, label = { Text(f) }, leadingIcon = { if (state.expenseFilter == f) Icon(Icons.Default.FilterList, null, Modifier.size(16.dp)) }) } } } }
private fun filteredExpenses(state: KsheeraUiState) = state.expenses.filter { state.expenseFilter == "All" || it.category.label == state.expenseFilter }
@Composable
private fun Chips(values: List<String>, selected: String, select: (String) -> Unit) { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(values) { v -> AssistChip({ select(v) }, label = { Text(v) }, leadingIcon = { if (v == selected) Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp)) }) } } }
@Composable
private fun InfoPill(label: String, value: String) { Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) { Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) { Text(label, style = MaterialTheme.typography.labelMedium, color = Gray); Text(value, fontWeight = FontWeight.Bold) } } }
@Composable
private fun InfoList(items: List<Pair<String, String>>) { AppCard { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items.forEach { Text(it.first, fontWeight = FontWeight.Bold); Text(it.second.ifBlank { "No records yet" }, color = Gray) } } } }
@Composable
private fun EmptyState(title: String, body: String) { AppCard { Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(title, fontWeight = FontWeight.Bold); Text(body, color = Gray, textAlign = TextAlign.Center) } } }
@Composable
private fun AppCard(color: Color = MaterialTheme.colorScheme.surface, modifier: Modifier = Modifier, content: @Composable () -> Unit) { Card(modifier = modifier, shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = color), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .18f))) { content() } }
@Composable
private fun Progress(progress: Float) { Box(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) { Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(8.dp).background(Green, CircleShape)) } }
@Composable
private fun Avatar(status: HealthStatus) { Surface(shape = CircleShape, color = if (status == HealthStatus.SICK) SoftRed else SoftGreen, modifier = Modifier.size(46.dp)) { Icon(if (status == HealthStatus.SICK) Icons.Default.HealthAndSafety else Icons.Default.Pets, null, tint = if (status == HealthStatus.SICK) Red else Green, modifier = Modifier.padding(10.dp)) } }
@Composable
private fun BackTitle(nav: NavHostController, title: String) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }; Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black) } }
@Composable
private fun Missing(nav: NavHostController, text: String) { Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text(text); TextButton({ nav.popBackStack() }) { Text("Go back") } } }
@Composable
private fun ChartCard(title: String, values: List<Double>) { AppCard { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, fontWeight = FontWeight.Bold); Chart(values) } } }
@Composable
private fun Chart(values: List<Double>) { val max = values.maxOrNull() ?: 1.0; Canvas(Modifier.fillMaxWidth().height(150.dp).clickable { }) { val step = size.width / (values.size - 1).coerceAtLeast(1); val points = values.mapIndexed { i, v -> Offset(step * i, size.height - ((v / max.coerceAtLeast(1.0)).toFloat() * (size.height - 18f)) - 8f) }; for (i in 0 until points.lastIndex) drawLine(Green, points[i], points[i + 1], 6f, cap = StrokeCap.Round); points.forEach { drawCircle(DarkGreen, 7f, it) } } }

@Composable
private fun ConfirmDialog(title: String, body: String, dismiss: () -> Unit, confirm: () -> Unit) { AlertDialog(onDismissRequest = dismiss, title = { Text(title) }, text = { Text(body) }, confirmButton = { Button(confirm, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Delete") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }

@Composable
private fun IncomeDialog(state: KsheeraUiState, dismiss: () -> Unit, save: (IncomeEntity) -> Unit) { var cow by remember { mutableStateOf(state.activeCows.firstOrNull()?.id ?: 0L) }; var session by remember { mutableStateOf("Morning") }; var liters by remember { mutableStateOf("") }; var fat by remember { mutableStateOf("4.5") }; var price by remember { mutableStateOf(state.settings.defaultPricePerLiter.toString()) }; AlertDialog(dismiss, title = { Text("Save milk slip") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { SelectField("Cattle", cow, state.activeCows.map { it.id to "${it.name} (${it.tag()})" }) { cow = it }; SelectField("Session", session, listOf("Morning" to "Morning", "Evening" to "Evening")) { session = it }; DecimalField(liters, { liters = it }, "Liters"); DecimalField(fat, { fat = it }, "Fat %"); DecimalField(price, { price = it }, "Rate") } }, confirmButton = { Button(enabled = cow > 0 && (liters.toDoubleOrNull() ?: 0.0) > 0, onClick = { val l = liters.toDoubleOrNull() ?: 0.0; save(IncomeEntity(cowId = cow, date = todayStartMillis(), morningQuantity = if (session == "Morning") l else 0.0, eveningQuantity = if (session == "Evening") l else 0.0, fatPercentage = fat.toDoubleOrNull() ?: 0.0, pricePerLiter = price.toDoubleOrNull() ?: 0.0, session = session)) }) { Text("Save") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }
@Composable
private fun ExpenseDialog(state: KsheeraUiState, dismiss: () -> Unit, save: (ExpenseEntity) -> Unit) { var cat by remember { mutableStateOf(ExpenseCategory.FEED) }; var cow by remember { mutableStateOf<Long?>(null) }; var amount by remember { mutableStateOf("") }; var desc by remember { mutableStateOf("") }; AlertDialog(dismiss, title = { Text("Add expense") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { SelectField("Category", cat, ExpenseCategory.entries.map { it to it.label }) { cat = it }; SelectField("Applies to", cow ?: 0L, listOf(0L to "General farm") + state.activeCows.map { it.id to it.name }) { cow = it.takeIf { id -> id > 0 } }; DecimalField(amount, { amount = it }, "Amount"); OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth()) } }, confirmButton = { Button(enabled = (amount.toDoubleOrNull() ?: 0.0) > 0, onClick = { save(ExpenseEntity(cowId = cow, date = todayStartMillis(), category = cat, description = desc, amount = amount.toDoubleOrNull() ?: 0.0)) }) { Text("Save") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }
@Composable
private fun CowDialog(dismiss: () -> Unit, save: (CowEntity) -> Unit) { var name by remember { mutableStateOf("") }; var tag by remember { mutableStateOf("") }; var breed by remember { mutableStateOf("Jersey") }; var feed by remember { mutableStateOf("320") }; AlertDialog(dismiss, title = { Text("Add cattle") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth()); OutlinedTextField(tag, { tag = it }, label = { Text("Tag ID") }, modifier = Modifier.fillMaxWidth()); OutlinedTextField(breed, { breed = it }, label = { Text("Breed") }, modifier = Modifier.fillMaxWidth()); DecimalField(feed, { feed = it }, "Daily feed cost") } }, confirmButton = { Button(enabled = name.isNotBlank(), onClick = { save(CowEntity(name = name.trim(), tagId = tag.trim(), type = CattleType.COW, breed = breed, ageYears = 0, purchasePrice = 0.0, purchaseDate = todayStartMillis(), dailyFeedCost = feed.toDoubleOrNull() ?: 0.0)) }) { Text("Save") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }
@Composable
private fun EditCowDialog(cow: CowEntity, dismiss: () -> Unit, save: (CowEntity) -> Unit) { var notes by remember { mutableStateOf(cow.notes) }; var health by remember { mutableStateOf(cow.healthStatus) }; var preg by remember { mutableStateOf(cow.pregnancyStatus) }; AlertDialog(dismiss, title = { Text("Edit ${cow.name}") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { SelectField("Health", health, HealthStatus.entries.map { it to it.label }) { health = it }; OutlinedTextField(preg, { preg = it }, label = { Text("Pregnancy status") }, modifier = Modifier.fillMaxWidth()); OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth()) } }, confirmButton = { Button({ save(cow.copy(healthStatus = health, pregnancyStatus = preg, notes = notes)) }) { Text("Save") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }
@Composable
private fun PaymentDialog(dismiss: () -> Unit, save: (PaymentEntity) -> Unit) { var name by remember { mutableStateOf("") }; var type by remember { mutableStateOf(PaymentType.SUPPLIER) }; var amount by remember { mutableStateOf("") }; AlertDialog(dismiss, title = { Text("Add payment") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(name, { name = it }, label = { Text("Party") }, modifier = Modifier.fillMaxWidth()); SelectField("Type", type, PaymentType.entries.map { it to it.label }) { type = it }; DecimalField(amount, { amount = it }, "Amount") } }, confirmButton = { Button(enabled = name.isNotBlank(), onClick = { save(PaymentEntity(partyName = name, type = type, amount = amount.toDoubleOrNull() ?: 0.0, dueDate = todayStartMillis())) }) { Text("Save") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }
@Composable
private fun HealthRecordDialog(state: KsheeraUiState, dismiss: () -> Unit, save: (HealthRecordEntity) -> Unit) { var cow by remember { mutableStateOf(state.activeCows.firstOrNull()?.id ?: 0L) }; var condition by remember { mutableStateOf("") }; var med by remember { mutableStateOf("") }; AlertDialog(dismiss, title = { Text("Add health record") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { SelectField("Cattle", cow, state.activeCows.map { it.id to it.name }) { cow = it }; OutlinedTextField(condition, { condition = it }, label = { Text("Condition") }, modifier = Modifier.fillMaxWidth()); OutlinedTextField(med, { med = it }, label = { Text("Medicine") }, modifier = Modifier.fillMaxWidth()) } }, confirmButton = { Button(enabled = cow > 0 && condition.isNotBlank(), onClick = { save(HealthRecordEntity(cowId = cow, date = todayStartMillis(), condition = condition, medicine = med)) }) { Text("Save") } }, dismissButton = { TextButton(dismiss) { Text("Cancel") } }) }

@Composable
private fun DecimalField(value: String, change: (String) -> Unit, label: String) { OutlinedTextField(value, change, label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SelectField(label: String, value: T, options: List<Pair<T, String>>, select: (T) -> Unit) { var expanded by remember { mutableStateOf(false) }; ExposedDropdownMenuBox(expanded, { expanded = it }) { OutlinedTextField(options.firstOrNull { it.first == value }?.second.orEmpty(), {}, readOnly = true, label = { Text(label) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()); ExposedDropdownMenu(expanded, { expanded = false }) { options.forEach { item -> DropdownMenuItem(text = { Text(item.second) }, onClick = { select(item.first); expanded = false }) } } } }

private fun CowEntity.tag(): String = tagId.ifBlank { "C-${100 + id}" }
private fun Double.one(): String = "%.1f".format(this)
private fun date(value: Long): String = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(value))
private fun daysDue(value: Long): Long = ((todayStartMillis() - value) / 86_400_000L).coerceAtLeast(0)
private fun providerLabel(value: String): String = when (value) {
    "password" -> "Email and password"
    "google.com", "google" -> "Google"
    "local" -> "Local development"
    else -> value.ifBlank { "Unknown" }
}
