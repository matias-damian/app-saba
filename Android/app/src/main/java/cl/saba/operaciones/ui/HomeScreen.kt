package cl.saba.operaciones.ui

import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import cl.saba.operaciones.data.IncidentNotifications
import androidx.compose.runtime.remember
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.saba.operaciones.data.IncidentDraftStore
import cl.saba.operaciones.data.IncidentRepository
import cl.saba.operaciones.presentation.HomeState
import cl.saba.operaciones.presentation.IncidentViewModel
import cl.saba.operaciones.presentation.SessionState

internal object SabaUiColors {
    val turquoise = Color(0xFF009D93)
    val darkBlue = Color(0xFF007F76)
    val ink = Color(0xFF242827)
    val muted = Color(0xFF5E6864)
    val line = Color(0xFFDEDEDE)
    val paleBlue = Color(0xFFF0F5F4)
    val background = Color(0xFFFFFFFF)
    val paleGreen = Color(0xFFE8F7EF)
    val green = Color(0xFF15805B)
    val paleAmber = Color(0xFFFFF4DE)
    val amber = Color(0xFFA76D0F)
    val paleRed = Color(0xFFFFE9E8)
    val red = Color(0xFFBC4F52)
}

private enum class HomePage {
    ORIGINAL, DASHBOARD, STATUS, INCIDENTS, NEW_INCIDENT, INCIDENT_SUCCESS,
    INCIDENT_DETAIL, GUIDES, GUIDE_DETAIL, SUPPORT, ACCOUNT
}

@Composable
fun HomeScreen(
    state: HomeState,
    session: SessionState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    onRefreshResources: () -> Unit
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val selectedParking = state.parkings.firstOrNull { it.id == state.selectedId }
    val context = LocalContext.current
    val incidentViewModel: IncidentViewModel = viewModel {
        IncidentViewModel(
            IncidentRepository(context.applicationContext),
            IncidentDraftStore(context.applicationContext)
        )
    }
    val incidentState by incidentViewModel.uiState.collectAsStateWithLifecycle()

    var screen by rememberSaveable { mutableStateOf(HomePage.ORIGINAL.name) }
    var selectedIncident by rememberSaveable { mutableStateOf("") }
    var savedReference by rememberSaveable { mutableStateOf("") }
    var selectedGuide by rememberSaveable { mutableStateOf(0L) }
    var dialogMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val requestedPage = HomePage.entries.firstOrNull { it.name == screen } ?: HomePage.ORIGINAL
    val page = if (selectedParking == null && requestedPage != HomePage.ORIGINAL)
        HomePage.ORIGINAL else requestedPage
    val visibleIncidents = incidentState.incidents.filter { it.parkingId == selectedParking?.id }
    val incident = visibleIncidents.firstOrNull { it.reference == selectedIncident }

    LaunchedEffect(selectedParking?.id) {
        incidentViewModel.load(selectedParking?.id)
    }

    val lifecycle = LocalLifecycleOwner.current
    val notifications = remember { IncidentNotifications(context.applicationContext) }
    LaunchedEffect(lifecycle, selectedParking?.id){
        lifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED){
            while (true){
                incidentViewModel.reload()
                onRefreshResources()
                delay(5000)
            }
        }
    }
    LaunchedEffect(incidentState.incidents){ notifications.showNewFollowups(incidentState.incidents) }

    fun go(destination: HomePage){ focus.clearFocus(); screen = destination.name }
    BackHandler(page != HomePage.ORIGINAL){
        go(when (page){
            HomePage.DASHBOARD -> HomePage.ORIGINAL
            HomePage.INCIDENT_DETAIL, HomePage.NEW_INCIDENT, HomePage.INCIDENT_SUCCESS -> HomePage.INCIDENTS
            HomePage.GUIDE_DETAIL -> HomePage.GUIDES
            else -> HomePage.DASHBOARD
        })
    }

    BackHandler(keyboardVisible){
        focus.clearFocus()
        keyboard?.hide()
    }

    AnimatedContent(
        targetState = page == HomePage.ORIGINAL,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(animationSpec = tween(350), initialOffsetX = { -it }) + fadeIn(tween(350)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { it }) + fadeOut(tween(300)))
            } else {
                (slideInHorizontally(animationSpec = tween(350), initialOffsetX = { it }) + fadeIn(tween(350)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { -it }) + fadeOut(tween(300)))
            }
        },
        label = "PickerToDashboardTransition"
    ) { originalPage ->
        if (originalPage) {
            OriginalParkingSelection(
                state = state,
                session = session,
                onSelect = onSelect,
                onRetry = onRetry,
                onSignOut = onSignOut,
                onEnterHome = {
                    if (selectedParking != null && !state.isSaving) go(HomePage.DASHBOARD)
                }
            )
        } else {
            Scaffold(
                modifier = Modifier.imePadding(),
                containerColor = SabaUiColors.background,
                topBar = {
                    SabaPrototypeHeader(
                        subtitle = when (page) {
                            HomePage.STATUS -> "Estado · ${selectedParking?.name.orEmpty()}"
                            HomePage.INCIDENTS, HomePage.INCIDENT_DETAIL, HomePage.NEW_INCIDENT -> "Incidentes"
                            HomePage.SUPPORT -> "Soporte · ${selectedParking?.name.orEmpty()}"
                            HomePage.ACCOUNT -> "Cuenta"
                            else -> "Operación de parking"
                        },
                        showBack = page !in listOf(HomePage.DASHBOARD, HomePage.INCIDENTS,
                            HomePage.GUIDES, HomePage.SUPPORT, HomePage.ACCOUNT),
                        onBack = {
                            go(when (page) {
                                HomePage.NEW_INCIDENT -> HomePage.INCIDENTS
                                HomePage.INCIDENT_DETAIL, HomePage.INCIDENT_SUCCESS -> HomePage.INCIDENTS
                                HomePage.GUIDE_DETAIL -> HomePage.GUIDES
                                else -> HomePage.DASHBOARD
                            })
                        }
                    )
                },
                bottomBar = { SabaBottomNavigation(page, ::go) }
            ) { insets ->
                Column(Modifier.fillMaxSize().padding(insets)){
                    incidentState.error?.let { message ->
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically){
                            Text(message, Modifier.weight(1f), color = SabaUiColors.red, fontSize = 12.sp)
                            TextButton(onClick = incidentViewModel::reload){ Text("Reintentar") }
                        }
                    }

                    AnimatedContent(
                        targetState = page,
                        transitionSpec = {
                            fadeIn(tween(180)).togetherWith(fadeOut(tween(120)))
                        },
                        label = "MainNavigationTransition"
                    ) { activePage ->
                        when (activePage) {
                            HomePage.ORIGINAL -> Unit
                            HomePage.DASHBOARD -> ParkingDashboardContent(
                                name = selectedParking?.name.orEmpty(),
                                commune = selectedParking?.commune.orEmpty(),
                                spaces = selectedParking?.spaces ?: 0,
                                incidents = visibleIncidents,
                                onChangeParking = { go(HomePage.ORIGINAL) },
                                onStatus = { go(HomePage.STATUS) },
                                onIncident = { go(HomePage.NEW_INCIDENT) },
                                onIncidentList = { go(HomePage.INCIDENTS) },
                                onDetail = { reference -> selectedIncident = reference; go(HomePage.INCIDENT_DETAIL) }
                            )
                            HomePage.STATUS -> ParkingStatusContent(
                                name = selectedParking?.name.orEmpty(),
                                incidents = visibleIncidents,
                                onRefresh = incidentViewModel::reload
                            )
                            HomePage.INCIDENTS -> IncidentsListScreen(
                                incidents = visibleIncidents,
                                onDetail = { ref -> selectedIncident = ref; go(HomePage.INCIDENT_DETAIL) }
                            )
                            HomePage.NEW_INCIDENT -> selectedParking?.let { parking ->
                                NewIncidentScreen(
                                    parking = parking,
                                    saving = incidentState.isSaving,
                                    draft = incidentState.draft,
                                    equipment = state.equipment,
                                    onDraftChange = { updated -> incidentViewModel.updateDraft(parking.id, updated) },
                                    onDiscardDraft = { incidentViewModel.discardDraft(parking.id) }
                                ) { equipment, failure, priority, note, attachments ->
                                    incidentViewModel.create(parking, equipment, failure, priority, note, attachments, session.name.orEmpty(), session.email.orEmpty()) { ref ->
                                        savedReference = ref
                                        selectedIncident = ref
                                        go(HomePage.INCIDENT_SUCCESS)
                                    }
                                }
                            }
                            HomePage.INCIDENT_SUCCESS -> IncidentSuccessScreen(
                                reference = savedReference,
                                onDetail = { go(HomePage.INCIDENT_DETAIL) },
                                onHome = { go(HomePage.DASHBOARD) }
                            )
                            HomePage.INCIDENT_DETAIL -> if (incident == null) {
                                Text("No se encontró el incidente.", Modifier.padding(20.dp))
                            } else {
                                IncidentDetailScreen(incident, onHome = { go(HomePage.DASHBOARD) })
                            }
                            HomePage.GUIDES -> GuidesScreen(state.guides, onSupport = { go(HomePage.SUPPORT) }){ id -> selectedGuide = id; go(HomePage.GUIDE_DETAIL) }
                            HomePage.GUIDE_DETAIL -> GuideDetailScreen(state.guides.firstOrNull { it.id == selectedGuide })
                            HomePage.SUPPORT -> SupportScreen(state.contacts)
                            HomePage.ACCOUNT -> AccountScreen(session, onSignOut)
                        }
                    }
                }
            }
        }
    }

    val displayedError = dialogMessage
    displayedError?.let { message ->
        AlertDialog(
            onDismissRequest = {
                dialogMessage = null
                incidentViewModel.clearError()
            },
            title = { Text("Saba") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    dialogMessage = null
                    incidentViewModel.clearError()
                }) { Text("Entendido") }
            }
        )
    }
}

@Composable
internal fun SabaPrototypeHeader(
    subtitle: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {}
) {
    Column(Modifier.fillMaxWidth().background(Color.White)
        .windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(onClick = onBack){ Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = SabaUiColors.ink) }
            }
            Column(Modifier.weight(1f)) {
                SabaLogo(Modifier.width(112.dp).height(38.dp))
                Text(subtitle, color = SabaUiColors.muted, fontSize = 10.sp, maxLines = 1)
            }
        }
        HorizontalDivider(thickness = 2.dp, color = SabaUiColors.turquoise)
    }
}

@Composable
private fun SabaBottomNavigation(page: HomePage, onNavigate: (HomePage) -> Unit) {
    val entries = listOf(
        Triple(HomePage.DASHBOARD, "Inicio", Icons.Default.Home),
        Triple(HomePage.INCIDENTS, "Incidentes", Icons.AutoMirrored.Filled.List),
        Triple(HomePage.GUIDES, "Guías", Icons.Default.Info),
        Triple(HomePage.SUPPORT, "Soporte", Icons.Default.Phone),
        Triple(HomePage.ACCOUNT, "Cuenta", Icons.Default.Person)
    )
    val selected = when (page) {
        HomePage.STATUS -> HomePage.DASHBOARD
        HomePage.NEW_INCIDENT, HomePage.INCIDENT_SUCCESS, HomePage.INCIDENT_DETAIL -> HomePage.INCIDENTS
        HomePage.GUIDE_DETAIL -> HomePage.GUIDES
        else -> page
    }
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
        entries.forEach { (destination, title, symbol) ->
            val isSelected = selected == destination
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(symbol, contentDescription = null)
                },
                label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = SabaUiColors.turquoise,
                    unselectedTextColor = SabaUiColors.muted,
                    indicatorColor = SabaUiColors.paleBlue
                )
            )
        }
    }
}
