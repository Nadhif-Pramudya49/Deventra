package com.deventra.core.navigation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.deventra.core.notification.DeventraNotifications
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.AdminAccessDeniedScreen
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.DeventraBackendBanner
import com.deventra.core.components.DeventraSyncStatusOverlay
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.OrganizerAccessDeniedScreen
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import com.deventra.data.remote.BackendMode
import com.deventra.data.remote.DemoDataReset
import com.deventra.data.remote.DemoResetState
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.feature.admin.analytics.LaporanAnalitikScreen
import com.deventra.feature.admin.analytics.LaporanAnalitikViewModel
import com.deventra.feature.admin.categories.KategoriAcaraScreen
import com.deventra.feature.admin.categories.KategoriAcaraViewModel
import com.deventra.feature.admin.dashboard.RingkasanAdminScreen
import com.deventra.feature.admin.dashboard.RingkasanAdminViewModel
import com.deventra.feature.admin.events.DataAcaraAdminViewModel
import com.deventra.feature.admin.events.DataAcaraScreen
import com.deventra.feature.admin.organizations.DirektoriInstansiAdminScreen
import com.deventra.feature.admin.profile.ProfilAdminScreen
import com.deventra.feature.organization.OrganizationViewModel
import com.deventra.feature.organization.PengajuanAkunOfficialScreen
import com.deventra.feature.organization.ProfilInstansiScreen
import com.deventra.feature.admin.review.DetailReviewAcaraScreen
import com.deventra.feature.admin.review.DetailVerifikasiPanitiaScreen
import com.deventra.feature.admin.review.TinjauanAdminScreen
import com.deventra.feature.admin.review.TinjauanAdminViewModel
import com.deventra.feature.admin.users.ManajemenPenggunaScreen
import com.deventra.feature.admin.users.ManajemenPenggunaViewModel
import com.deventra.feature.auth.AuthViewModel
import com.deventra.feature.auth.LoginScreen
import com.deventra.feature.auth.LupaPasswordScreen
import com.deventra.feature.auth.PanduanLoginScreen
import com.deventra.feature.auth.RegisterScreen
import com.deventra.feature.auth.SplashScreen
import com.deventra.feature.organizer.certificates.KelolaSertifikatScreen
import com.deventra.feature.organizer.certificates.KelolaSertifikatViewModel
import com.deventra.feature.organizer.checkin.CheckInViewModel
import com.deventra.feature.organizer.checkin.HasilCheckInScreen
import com.deventra.feature.organizer.checkin.PemindaiQrScreen
import com.deventra.feature.organizer.dashboard.RingkasanPanitiaScreen
import com.deventra.feature.organizer.dashboard.RingkasanPanitiaViewModel
import com.deventra.feature.organizer.events.AcaraSayaScreen
import com.deventra.feature.organizer.events.AcaraSayaViewModel
import com.deventra.feature.organizer.events.BuatAcaraScreen
import com.deventra.feature.organizer.events.BuatAcaraViewModel
import com.deventra.feature.organizer.events.DetailPengelolaanAcaraScreen
import com.deventra.feature.organizer.events.DetailPengelolaanAcaraViewModel
import com.deventra.feature.organizer.participants.DaftarPesertaScreen
import com.deventra.feature.organizer.participants.DaftarPesertaViewModel
import com.deventra.feature.organizer.profile.ProfilPanitiaScreen
import com.deventra.feature.organizer.report.LaporanKehadiranScreen
import com.deventra.feature.organizer.report.LaporanKehadiranViewModel
import com.deventra.feature.participant.certificates.SertifikatSayaScreen
import com.deventra.feature.participant.certificates.SertifikatViewModel
import com.deventra.feature.participant.detail.DetailAcaraScreen
import com.deventra.feature.participant.detail.DetailAcaraViewModel
import com.deventra.feature.participant.detail.KonfirmasiPendaftaranScreen
import com.deventra.feature.participant.explore.JelajahiAcaraScreen
import com.deventra.feature.participant.explore.JelajahiViewModel
import com.deventra.feature.participant.history.RiwayatAktivitasScreen
import com.deventra.feature.participant.history.RiwayatViewModel
import com.deventra.feature.participant.home.BerandaScreen
import com.deventra.feature.participant.home.BerandaViewModel
import com.deventra.feature.participant.profile.EditProfilScreen
import com.deventra.feature.participant.profile.PengajuanVerifikasiPanitiaScreen
import com.deventra.feature.participant.profile.ProfilScreen
import com.deventra.feature.participant.profile.ProfilViewModel
import com.deventra.feature.participant.scan.PemindaiRegistrasiScreen
import com.deventra.feature.participant.tickets.DetailTiketDigitalScreen
import com.deventra.feature.participant.tickets.TiketSayaScreen
import com.deventra.feature.participant.tickets.TiketViewModel
import com.deventra.feature.participant.tickets.OfflineTicketsShortcut
import com.deventra.feature.participant.tickets.TiketOfflineScreen
import com.deventra.feature.participant.tickets.TiketOfflineViewModel
import com.deventra.feature.shared.BantuanDukunganScreen
import com.deventra.feature.shared.NotifikasiViewModel
import com.deventra.feature.shared.PengaturanNotifikasiScreen
import com.deventra.feature.shared.PengaturanPrivasiScreen
import com.deventra.feature.shared.PusatNotifikasiScreen
import com.deventra.feature.shared.SettingsViewModel

@Composable
fun DeventraNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    berandaViewModel: BerandaViewModel = viewModel(),
    jelajahiViewModel: JelajahiViewModel = viewModel(),
    detailAcaraViewModel: DetailAcaraViewModel = viewModel(),
    tiketViewModel: TiketViewModel = viewModel(),
    riwayatViewModel: RiwayatViewModel = viewModel(),
    sertifikatViewModel: SertifikatViewModel = viewModel(),
    profilViewModel: ProfilViewModel = viewModel(),
    notifikasiViewModel: NotifikasiViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    ringkasanPanitiaViewModel: RingkasanPanitiaViewModel = viewModel(),
    acaraSayaViewModel: AcaraSayaViewModel = viewModel(),
    buatAcaraViewModel: BuatAcaraViewModel = viewModel(),
    detailPengelolaanViewModel: DetailPengelolaanAcaraViewModel = viewModel(),
    daftarPesertaViewModel: DaftarPesertaViewModel = viewModel(),
    checkInViewModel: CheckInViewModel = viewModel(),
    laporanKehadiranViewModel: LaporanKehadiranViewModel = viewModel(),
    kelolaSertifikatViewModel: KelolaSertifikatViewModel = viewModel(),
    ringkasanAdminViewModel: RingkasanAdminViewModel = viewModel(),
    tinjauanAdminViewModel: TinjauanAdminViewModel = viewModel(),
    dataAcaraAdminViewModel: DataAcaraAdminViewModel = viewModel(),
    manajemenPenggunaViewModel: ManajemenPenggunaViewModel = viewModel(),
    kategoriAcaraViewModel: KategoriAcaraViewModel = viewModel(),
    laporanAnalitikViewModel: LaporanAnalitikViewModel = viewModel(),
    organizationViewModel: OrganizationViewModel = viewModel()
) {
    val berandaState by berandaViewModel.uiState.collectAsState()
    val profilState by profilViewModel.profilState.collectAsState()
    val sessionUser by LocalSessionRepository.currentUser.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val hostContext = LocalContext.current
    var showOrganizerScanPicker by remember { mutableStateOf(false) }
    var organizerScanCandidates by remember { mutableStateOf<List<EventItem>>(emptyList()) }

    // Setelah Android memulihkan aplikasi yang sempat dimatikan, sesi dan data di memori sudah hilang:
    // kembali ke Splash agar data dimuat ulang (lihat shouldRedirectToSplash).
    LaunchedEffect(currentRoute, sessionUser) {
        if (shouldRedirectToSplash(currentRoute, sessionUser)) {
            navController.navigate(DeventraRoute.Splash.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Notifikasi pengingat acara diketuk: setelah akun masuk dan layar utama tampil, buka Detail Tiket.
    val pendingTicketId by DeventraNotifications.pendingTicketId.collectAsState()
    LaunchedEffect(pendingTicketId, sessionUser, currentRoute) {
        val ticketId = pendingTicketId ?: return@LaunchedEffect
        if (sessionUser == null || currentRoute == null || !shouldOpenPendingTicket(currentRoute)) return@LaunchedEffect
        DeventraNotifications.consumePendingTicket()
        navController.navigate(DeventraRoute.DetailTiket.createRoute(ticketId)) { launchSingleTop = true }
    }

    fun navigateToLanding(role: UserRole) {
        val currentUser = LocalSessionRepository.currentUser.value
        val target = if (role == UserRole.ADMIN && RoleAccessManager.canAccessAdmin(currentUser)) {
            DeventraRoute.RingkasanAdmin.route
        } else {
            DeventraRoute.Beranda.route
        }
        navController.navigate(target) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateToLoginClearingStack() {
        profilViewModel.logout()
        navController.navigate(DeventraRoute.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateBottomTab(tab: ParticipantNavTab) {
        val targetRoute = when (tab) {
            ParticipantNavTab.BERANDA -> DeventraRoute.Beranda.route
            ParticipantNavTab.JELAJAHI -> DeventraRoute.Jelajahi.route
            ParticipantNavTab.TIKET -> DeventraRoute.Tiket.route
            ParticipantNavTab.PROFIL -> DeventraRoute.Profil.route
        }
        if (navController.currentDestination?.route == targetRoute) return
        navController.navigate(targetRoute) {
            popUpTo(DeventraRoute.Beranda.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateOrganizerTab(tab: OrganizerNavTab) {
        if (tab == OrganizerNavTab.RINGKASAN) {
            if (navController.currentDestination?.route == DeventraRoute.RingkasanPanitia.route) return
            val popped = navController.popBackStack(
                route = DeventraRoute.RingkasanPanitia.route,
                inclusive = false
            )
            if (!popped) {
                navController.navigate(DeventraRoute.RingkasanPanitia.route) {
                    launchSingleTop = true
                }
            }
            return
        }
        val targetRoute = when (tab) {
            OrganizerNavTab.RINGKASAN -> DeventraRoute.RingkasanPanitia.route
            OrganizerNavTab.ACARA_SAYA -> DeventraRoute.AcaraSaya.route
            OrganizerNavTab.PESERTA -> DeventraRoute.DaftarPeserta.createRoute()
            OrganizerNavTab.PROFIL -> DeventraRoute.ProfilPanitia.route
        }
        if (navController.currentDestination?.route == targetRoute) return
        // Selalu mulai dari akar tab: tumpukan detail/placeholder sebelumnya tidak ikut dipulihkan.
        navController.popBackStack(DeventraRoute.RingkasanPanitia.route, inclusive = false)
        navController.navigate(targetRoute) {
            popUpTo(DeventraRoute.RingkasanPanitia.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun switchToParticipantMode() {
        navController.navigate(DeventraRoute.Beranda.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateAdminTab(tab: AdminNavTab) {
        val targetRoute = when (tab) {
            AdminNavTab.RINGKASAN -> DeventraRoute.RingkasanAdmin.route
            AdminNavTab.TINJAUAN -> DeventraRoute.VerifikasiPanitia.route
            AdminNavTab.PENGGUNA -> DeventraRoute.ManajemenPengguna.route
            AdminNavTab.PROFIL -> DeventraRoute.ProfilAdmin.route
        }
        if (navController.currentDestination?.route == targetRoute) return
        navController.navigate(targetRoute) {
            popUpTo(DeventraRoute.RingkasanAdmin.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openParticipantQuickScan() {
        ScanRevealTransition.begin(originRoute = navController.currentDestination?.route)
        navController.navigate(DeventraRoute.PemindaiRegistrasi.route) {
            launchSingleTop = true
        }
    }

    fun openOrganizerQuickScan() {
        val organizerId = LocalSessionRepository.currentUser.value?.id.orEmpty()
        val candidates = LocalOrganizerEventRepository.getEventsForOrganizer(organizerId)
            .filter { it.publishStatus == EventPublishStatus.DIPUBLIKASIKAN }
        when {
            candidates.size == 1 -> {
                ScanRevealTransition.begin(originRoute = navController.currentDestination?.route)
                navController.navigate(DeventraRoute.PemindaiQr.createRoute(candidates.first().id))
            }
            candidates.size > 1 -> {
                organizerScanCandidates = candidates
                showOrganizerScanPicker = true
            }
            else -> {
                Toast.makeText(
                    hostContext,
                    "Belum ada acara dipublikasikan untuk dipindai.",
                    Toast.LENGTH_SHORT
                ).show()
                navigateOrganizerTab(OrganizerNavTab.ACARA_SAYA)
            }
        }
    }

    // Kaca bilah navigasi tetap: seluruh isi NavHost terlihat buram di belakangnya.
    val tabBarGlass = rememberDeventraGlassState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeventraColors.Background)
    ) {
        NavHost(
            navController = navController,
            startDestination = DeventraRoute.Splash.route,
            modifier = Modifier
                .fillMaxSize()
                .deventraGlassSource(tabBarGlass),
            // Fade through antar-tab, shared axis X untuk halaman bertingkat, circle reveal untuk tombol Scan.
            enterTransition = DeventraNavTransitions.enter,
            exitTransition = DeventraNavTransitions.exit,
            popEnterTransition = DeventraNavTransitions.popEnter,
            popExitTransition = DeventraNavTransitions.popExit
        ) {
            // 1. Splash Screen
            composable(DeventraRoute.Splash.route) {
                DeventraPage {
                    SplashScreen(
                        prepare = {
                            val mode = DeventraBackend.ensureInitialized()
                            if (mode == BackendMode.ONLINE && LocalSessionRepository.currentUser.value == null) {
                                DeventraBackend.onlineSession?.restoreIfRemembered()
                            }
                        },
                        onFinished = {
                            val activeUser = LocalSessionRepository.currentUser.value
                            if (activeUser != null) {
                                navigateToLanding(RoleAccessManager.defaultLandingRole(activeUser))
                            } else {
                                navController.navigate(DeventraRoute.Login.route) {
                                    popUpTo(DeventraRoute.Splash.route) { inclusive = true }
                                }
                            }
                        }
                    )
            
                }
            }

            // 2. Login
            composable(DeventraRoute.Login.route) {
                DeventraPage {
                    val loginState by authViewModel.loginState.collectAsState()
                    LoginScreen(
                        uiState = loginState,
                        onEmailChange = authViewModel::onLoginEmailChange,
                        onPasswordChange = authViewModel::onLoginPasswordChange,
                        onRememberMeChange = authViewModel::onRememberMeChange,
                        onLoginClick = {
                            authViewModel.submitLogin { _, landingRole ->
                                navigateToLanding(landingRole)
                            }
                        },
                        onForgotPasswordClick = {
                            authViewModel.resetForgotPasswordFeedback()
                            navController.navigate(DeventraRoute.LupaPassword.route)
                        },
                        onRegisterClick = {
                            navController.navigate(DeventraRoute.Register.route)
                        },
                        onEmailFocusLost = authViewModel::onLoginEmailFocusLost,
                        onDemoAccountClick = { account ->
                            authViewModel.loginWithDemoAccount(account) { _, landingRole ->
                                navigateToLanding(landingRole)
                            }
                        },
                        onGuideClick = {
                            navController.navigate(DeventraRoute.PanduanLogin.route)
                        },
                        backendNotice = {
                            Column {
                                DeventraBackendBanner(
                                    compactLightStyle = true,
                                    onWentOnline = {
                                        // Data lokal tidak dikirim ke server; data server dimuat saat login.
                                        LocalSessionRepository.logout()
                                    }
                                )
                                // M20/M21: tiket dari database Room tetap bisa dibuka saat offline.
                                OfflineTicketsShortcut(
                                    onClick = { navController.navigate(DeventraRoute.TiketOffline.route) }
                                )
                            }
                        }
                    )
            
                }
            }

            // Tiket Tersimpan (offline) — dibaca dari database lokal Room
            composable(DeventraRoute.TiketOffline.route) {
                DeventraPage {
                    val tiketOfflineViewModel: TiketOfflineViewModel = viewModel()
                    val offlineState by tiketOfflineViewModel.uiState.collectAsState()
                    TiketOfflineScreen(
                        uiState = offlineState,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // 3. Register
            composable(DeventraRoute.Register.route) {
                DeventraPage {
                    val registerState by authViewModel.registerState.collectAsState()
                    RegisterScreen(
                        uiState = registerState,
                        onNameChange = authViewModel::onRegisterNameChange,
                        onNimChange = authViewModel::onRegisterNimChange,
                        onFacultyChange = authViewModel::onRegisterFacultyChange,
                        onStudyProgramChange = authViewModel::onRegisterStudyProgramChange,
                        onPhoneChange = authViewModel::onRegisterPhoneChange,
                        onEmailChange = authViewModel::onRegisterEmailChange,
                        onPasswordChange = authViewModel::onRegisterPasswordChange,
                        onConfirmPasswordChange = authViewModel::onRegisterConfirmPasswordChange,
                        onRegisterClick = {
                            authViewModel.submitRegister { _, landingRole ->
                                navigateToLanding(landingRole)
                            }
                        },
                        onBackToLoginClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 4. Lupa Password
            composable(DeventraRoute.LupaPassword.route) {
                DeventraPage {
                    val forgotState by authViewModel.forgotPasswordState.collectAsState()
                    LupaPasswordScreen(
                        uiState = forgotState,
                        onEmailChange = authViewModel::onForgotEmailChange,
                        onSubmitClick = authViewModel::submitForgotPassword,
                        onBackToLoginClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 5. Panduan Login (halaman terpisah agar Login tetap bersih)
            composable(DeventraRoute.PanduanLogin.route) {
                DeventraPage {
                    PanduanLoginScreen(
                        onBackClick = { navController.popBackStack() },
                        onGoToRegisterClick = {
                            navController.navigate(DeventraRoute.Register.route) {
                                launchSingleTop = true
                            }
                        },
                        onGoToForgotPasswordClick = {
                            authViewModel.resetForgotPasswordFeedback()
                            navController.navigate(DeventraRoute.LupaPassword.route) {
                                launchSingleTop = true
                            }
                        }
                    )
            
                }
            }

            // Beranda Peserta (Tahap 1 — tetap utuh)
            composable(DeventraRoute.Beranda.route) {
                DeventraPage {
                    HostedTabPage {
                        BerandaScreen(
                            uiState = berandaState,
                            onSearchClick = {
                                jelajahiViewModel.resetFilters()
                                jelajahiViewModel.requestSearchFocus()
                                navigateBottomTab(ParticipantNavTab.JELAJAHI)
                            },
                            onCategorySelected = berandaViewModel::onCategorySelected,
                            onNotificationClick = {
                                navController.navigate(DeventraRoute.Notifikasi.route)
                            },
                            onEventClick = { event ->
                                navController.navigate(DeventraRoute.DetailAcara.createRoute(event.id))
                            },
                            onRegisterFeaturedClick = { event ->
                                navController.navigate(DeventraRoute.DetailAcara.createRoute(event.id))
                            },
                            onSeeAllClick = { section ->
                                // "Lihat Semua" Acara Mendatang membawa kategori yang sedang dipilih ke Jelajahi.
                                jelajahiViewModel.resetFilters()
                                if (section == "Acara Mendatang") {
                                    jelajahiViewModel.onCategorySelected(berandaState.selectedCategory)
                                }
                                navigateBottomTab(ParticipantNavTab.JELAJAHI)
                            },
                            onProfileClick = {
                                navigateBottomTab(ParticipantNavTab.PROFIL)
                            },
                            onBottomTabSelected = ::navigateBottomTab,
                            onScanClick = ::openParticipantQuickScan,
                            onOrganizerModeClick = {
                                if (RoleAccessManager.canSwitchToOrganizerMode(sessionUser)) {
                                    navController.navigate(DeventraRoute.RingkasanPanitia.route) {
                                        launchSingleTop = true
                                    }
                                } else {
                                    organizationViewModel.prefillForOrganization(null)
                                    navController.navigate(DeventraRoute.PengajuanAkunOfficial.createRoute())
                                }
                            }
                        )
            
                    }
            
                }
            }

            // Tahap 3.1 — Jelajahi Acara
            composable(DeventraRoute.Jelajahi.route) {
                DeventraPage {
                    HostedTabPage {
                        val jelajahiState by jelajahiViewModel.uiState.collectAsState()
                        JelajahiAcaraScreen(
                            uiState = jelajahiState,
                            onSearchQueryChange = jelajahiViewModel::onSearchQueryChange,
                            onCategorySelected = jelajahiViewModel::onCategorySelected,
                            onDateFilterSelected = jelajahiViewModel::onDateFilterSelected,
                            onLocationSelected = jelajahiViewModel::onLocationSelected,
                            onResetFilters = jelajahiViewModel::resetFilters,
                            onNotificationClick = {
                                navController.navigate(DeventraRoute.Notifikasi.route)
                            },
                            onEventClick = { event ->
                                navController.navigate(DeventraRoute.DetailAcara.createRoute(event.id))
                            },
                            onBottomTabSelected = ::navigateBottomTab,
                            onScanClick = ::openParticipantQuickScan,
                            onBenefitSelected = jelajahiViewModel::onBenefitSelected,
                            onSearchFocusConsumed = jelajahiViewModel::consumeSearchFocus,
                            onLayoutChange = jelajahiViewModel::onLayoutChange
                        )
            
                    }
            
                }
            }

            // Pemindai QR Registrasi Acara Cepat (Peserta)
            composable(DeventraRoute.PemindaiRegistrasi.route) {
                DeventraPage {
                    ScannerReveal(navController = navController) {
                    PemindaiRegistrasiScreen(
                        onEventResolved = { eventId ->
                            navController.navigate(DeventraRoute.DetailAcara.createRoute(eventId)) {
                                popUpTo(DeventraRoute.PemindaiRegistrasi.route) { inclusive = true }
                            }
                        },
                        onOpenMyTicketsClick = {
                            val currentUserId = LocalSessionRepository.currentUser.value?.id
                            val activeTickets = if (currentUserId.isNullOrBlank()) {
                                emptyList()
                            } else {
                                ParticipantEventRepository.tickets.value.filter {
                                    it.participantId == currentUserId && it.status == TicketStatus.AKTIF
                                }
                            }
                            navController.popBackStack()
                            if (activeTickets.size == 1) {
                                navController.navigate(
                                    DeventraRoute.DetailTiket.createRoute(activeTickets.first().id)
                                )
                            } else {
                                navigateBottomTab(ParticipantNavTab.TIKET)
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                    }
            
                }
            }

            // Tahap 3.2 — Detail Acara (detail_acara_2)
            composable(
                route = DeventraRoute.DetailAcara.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    val eventId = backStackEntry.arguments?.getString("eventId").orEmpty()
                    LaunchedEffect(eventId) {
                        detailAcaraViewModel.loadEvent(eventId)
                    }
                    val detailState by detailAcaraViewModel.uiState.collectAsState()
                    DetailAcaraScreen(
                        uiState = detailState,
                        onBackClick = { navController.popBackStack() },
                        onRegisterClick = { targetEventId ->
                            detailAcaraViewModel.clearRegistrationFeedback()
                            navController.navigate(DeventraRoute.KonfirmasiPendaftaran.createRoute(targetEventId))
                        },
                        onOpenTicketClick = { ticketId ->
                            navController.navigate(DeventraRoute.DetailTiket.createRoute(ticketId))
                        },
                        onOrganizerClick = { orgId ->
                            navController.navigate(DeventraRoute.ProfilInstansi.createRoute(orgId))
                        }
                    )
            
                }
            }

            // Tahap 3.3 & 3.4 — Konfirmasi & Proses Pendaftaran Acara
            composable(
                route = DeventraRoute.KonfirmasiPendaftaran.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    val eventId = backStackEntry.arguments?.getString("eventId").orEmpty()
                    LaunchedEffect(eventId) {
                        if (detailAcaraViewModel.uiState.value.event.id != eventId) {
                            detailAcaraViewModel.loadEvent(eventId)
                        }
                    }
                    val detailState by detailAcaraViewModel.uiState.collectAsState()
                    // M22/M23: minta izin notifikasi (Android 13+) tepat setelah tiket terbit, saat
                    // pengguna paham gunanya: pengingat 1 jam sebelum acara. Bila ditolak, aplikasi tetap
                    // berjalan; pengingat hanya tidak tampil di status bar.
                    val notificationPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { }
                    val confirmedTicketId = detailState.confirmedTicket?.id
                    LaunchedEffect(confirmedTicketId) {
                        if (confirmedTicketId != null &&
                            LocalSessionRepository.notificationPrefs.value.scheduleReminders &&
                            DeventraNotifications.needsPermission(hostContext)
                        ) {
                            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    KonfirmasiPendaftaranScreen(
                        uiState = detailState,
                        onConfirmRegistration = detailAcaraViewModel::submitRegistration,
                        onOpenDigitalTicket = { ticketId ->
                            navController.navigate(DeventraRoute.DetailTiket.createRoute(ticketId)) {
                                popUpTo(DeventraRoute.DetailAcara.route) { inclusive = false }
                            }
                        },
                        onGoToTicketsTab = {
                            detailAcaraViewModel.clearRegistrationFeedback()
                            navigateBottomTab(ParticipantNavTab.TIKET)
                        },
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // Tahap 3.5 — Tiket Saya
            composable(DeventraRoute.Tiket.route) {
                DeventraPage {
                    HostedTabPage {
                        val tiketState by tiketViewModel.uiState.collectAsState()
                        TiketSayaScreen(
                            uiState = tiketState,
                            onTabSelected = tiketViewModel::selectTab,
                            onTicketClick = { ticket ->
                                navController.navigate(DeventraRoute.DetailTiket.createRoute(ticket.id))
                            },
                            onExploreEventsClick = {
                                navigateBottomTab(ParticipantNavTab.JELAJAHI)
                            },
                            onNotificationClick = {
                                navController.navigate(DeventraRoute.Notifikasi.route)
                            },
                            onBottomTabSelected = ::navigateBottomTab,
                            onScanClick = ::openParticipantQuickScan
                        )
            
                    }
            
                }
            }

            // Tahap 3.6 — Detail Tiket Digital dengan QR Code
            composable(
                route = DeventraRoute.DetailTiket.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    val ticketId = backStackEntry.arguments?.getString("ticketId").orEmpty()
                    val tiketState by tiketViewModel.uiState.collectAsState()
                    val matchedTicket = (tiketState.upcomingTickets + tiketState.completedTickets)
                        .firstOrNull { it.id == ticketId }
                        ?: tiketViewModel.findTicket(ticketId)

                    DetailTiketDigitalScreen(
                        ticket = matchedTicket,
                        feedbackMessage = tiketState.feedbackMessage,
                        onClearFeedback = tiketViewModel::clearFeedback,
                        onCancelTicket = tiketViewModel::cancelTicket,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 5. Profil Peserta (Tahap 2 + Gerbang ke Mode Panitia Tahap 4)
            composable(DeventraRoute.Profil.route) {
                DeventraPage {
                    HostedTabPage {
                        ProfilScreen(
                            uiState = profilState,
                            onNotificationClick = { navController.navigate(DeventraRoute.Notifikasi.route) },
                            onEditProfileClick = {
                                profilViewModel.prepareEditProfile()
                                navController.navigate(DeventraRoute.EditProfil.route)
                            },
                            onHistoryClick = {
                                navController.navigate(DeventraRoute.RiwayatAktivitas.route)
                            },
                            onCertificatesClick = {
                                navController.navigate(DeventraRoute.SertifikatSaya.createRoute())
                            },
                            onOrganizerModeClick = {
                                if (RoleAccessManager.canSwitchToOrganizerMode(profilState.user)) {
                                    navController.navigate(DeventraRoute.RingkasanPanitia.route) {
                                        launchSingleTop = true
                                    }
                                } else {
                                    organizationViewModel.prefillForOrganization(null)
                                    navController.navigate(DeventraRoute.PengajuanAkunOfficial.createRoute())
                                }
                            },
                            onNotificationSettingsClick = {
                                navController.navigate(DeventraRoute.PengaturanNotifikasi.route)
                            },
                            onPrivacySettingsClick = {
                                navController.navigate(DeventraRoute.PengaturanPrivasi.route)
                            },
                            onHelpSupportClick = {
                                navController.navigate(DeventraRoute.BantuanDukungan.route)
                            },
                            onConfirmLogout = ::navigateToLoginClearingStack,
                            onBottomTabSelected = ::navigateBottomTab,
                            onScanClick = ::openParticipantQuickScan
                        )
            
                    }
            
                }
            }

            // Tahap 3.7 — Riwayat Aktivitas
            composable(DeventraRoute.RiwayatAktivitas.route) {
                DeventraPage {
                    val riwayatState by riwayatViewModel.uiState.collectAsState()
                    RiwayatAktivitasScreen(
                        uiState = riwayatState,
                        onFilterSelected = riwayatViewModel::selectFilter,
                        onOpenUpcomingTicketsClick = {
                            navigateBottomTab(ParticipantNavTab.TIKET)
                        },
                        onEventDetailClick = { eventId ->
                            navController.navigate(DeventraRoute.DetailAcara.createRoute(eventId))
                        },
                        onOpenCertificateClick = { certId ->
                            navController.navigate(DeventraRoute.SertifikatSaya.createRoute(certId))
                        },
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // Tahap 3.8 & 3.9 — Sertifikat Saya + Pratinjau & Unduh PDF
            composable(
                route = DeventraRoute.SertifikatSaya.route,
                arguments = listOf(
                    navArgument("certId") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                DeventraPage {
                    val certId = backStackEntry.arguments?.getString("certId").orEmpty()
                    LaunchedEffect(certId) {
                        if (certId.isNotBlank()) {
                            sertifikatViewModel.openPreview(certId)
                        }
                    }
                    val sertifikatState by sertifikatViewModel.uiState.collectAsState()
                    SertifikatSayaScreen(
                        uiState = sertifikatState,
                        onPreviewClick = sertifikatViewModel::openPreview,
                        onClosePreview = sertifikatViewModel::closePreview,
                        onDownloadPdfClick = sertifikatViewModel::downloadCertificatePdf,
                        onStartPdfExport = sertifikatViewModel::startPdfExport,
                        onPdfSaved = sertifikatViewModel::onPdfSaved,
                        onPdfError = sertifikatViewModel::onPdfError,
                        onOpenSavedPdfViewer = sertifikatViewModel::openSavedPdfViewer,
                        onCloseSavedPdfViewer = sertifikatViewModel::closeSavedPdfViewer,
                        onClearDownloadFeedback = sertifikatViewModel::clearDownloadFeedback,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // ==================== TAHAP 4 — PANEL PANITIA (RBAC GUARDED) ====================

            // 4.1 Dashboard Panitia (Ringkasan)
            composable(DeventraRoute.RingkasanPanitia.route) {
                DeventraPage {
                    HostedTabPage {
                        OrganizerRbacGuard(
                            onRequestVerificationClick = {
                                profilViewModel.prepareVerificationForm()
                                navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                            },
                            onBackToParticipantClick = { navController.popBackStack() }
                        ) {
                            val state by ringkasanPanitiaViewModel.uiState.collectAsState()
                            RingkasanPanitiaScreen(
                                uiState = state,
                                onCreateEventClick = {
                                    navController.navigate(DeventraRoute.BuatAcara.createRoute())
                                },
                                onSeeAllEventsClick = {
                                    navigateOrganizerTab(OrganizerNavTab.ACARA_SAYA)
                                },
                                onManageEventClick = { eventId ->
                                    navController.navigate(DeventraRoute.DetailPengelolaanAcara.createRoute(eventId))
                                },
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onBottomTabSelected = ::navigateOrganizerTab,
                                onScanClick = ::openOrganizerQuickScan
                            )
                        }
            
                    }
            
                }
            }

            // 4.2 Acara Saya
            composable(DeventraRoute.AcaraSaya.route) {
                DeventraPage {
                    HostedTabPage {
                        OrganizerRbacGuard(
                            onRequestVerificationClick = {
                                profilViewModel.prepareVerificationForm()
                                navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                            },
                            onBackToParticipantClick = ::switchToParticipantMode
                        ) {
                            val state by acaraSayaViewModel.uiState.collectAsState()
                            AcaraSayaScreen(
                                uiState = state,
                                onSearchQueryChange = acaraSayaViewModel::onSearchQueryChange,
                                onFilterSelected = acaraSayaViewModel::onFilterSelected,
                                onResetFilters = acaraSayaViewModel::resetFilters,
                                onCreateEventClick = {
                                    navController.navigate(DeventraRoute.BuatAcara.createRoute())
                                },
                                onManageEventClick = { eventId ->
                                    navController.navigate(DeventraRoute.DetailPengelolaanAcara.createRoute(eventId))
                                },
                                onEditDraftClick = { eventId ->
                                    navController.navigate(DeventraRoute.BuatAcara.createRoute(eventId))
                                },
                                onOpenReportClick = { eventId ->
                                    navController.navigate(DeventraRoute.LaporanKehadiran.createRoute(eventId))
                                },
                                onBackClick = { navController.popBackStack() },
                                onBottomTabSelected = ::navigateOrganizerTab,
                                onScanClick = ::openOrganizerQuickScan
                            )
                        }
            
                    }
            
                }
            }

            // 4.3 Buat / Edit Acara
            composable(
                route = DeventraRoute.BuatAcara.route,
                arguments = listOf(
                    navArgument("eventId") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                DeventraPage {
                    OrganizerRbacGuard(
                        onRequestVerificationClick = {
                            profilViewModel.prepareVerificationForm()
                            navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                        },
                        onBackToParticipantClick = ::switchToParticipantMode
                    ) { currentUser ->
                        val eventId = backStackEntry.arguments?.getString("eventId").orEmpty()
                        val isAuthorized = eventId.isBlank() ||
                            LocalOrganizerEventRepository.canManageEvent(eventId, currentUser)
                        if (!isAuthorized) {
                            StagePlaceholderScreen(
                                title = "Akses Acara Dibatasi",
                                description = "Anda hanya dapat menyunting acara yang berada di bawah tanggung jawab organisasi Anda.",
                                onBackClick = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(eventId) {
                                if (eventId.isNotBlank()) {
                                    buatAcaraViewModel.loadForEdit(eventId)
                                } else {
                                    buatAcaraViewModel.loadForCreate()
                                }
                            }
                            val state by buatAcaraViewModel.uiState.collectAsState()
                            BuatAcaraScreen(
                                uiState = state,
                                posterPresets = buatAcaraViewModel.posterPresets,
                                selectableCategories = state.selectableCategories,
                                onTitleChange = buatAcaraViewModel::onTitleChange,
                                onCategoryChange = buatAcaraViewModel::onCategoryChange,
                                onDescriptionChange = buatAcaraViewModel::onDescriptionChange,
                                onDateChange = buatAcaraViewModel::onDateChange,
                                onEventDatePicked = buatAcaraViewModel::onEventDatePicked,
                                onStartTimeChange = buatAcaraViewModel::onStartTimeChange,
                                onStartTimePicked = buatAcaraViewModel::onStartTimePicked,
                                onEndTimeChange = buatAcaraViewModel::onEndTimeChange,
                                onEndTimePicked = buatAcaraViewModel::onEndTimePicked,
                                onLocationChange = buatAcaraViewModel::onLocationChange,
                                onQuotaChange = buatAcaraViewModel::onQuotaChange,
                                onDeadlineChange = buatAcaraViewModel::onDeadlineChange,
                                onDeadlineDatePicked = buatAcaraViewModel::onDeadlineDatePicked,
                                onNotesChange = buatAcaraViewModel::onNotesChange,
                                onToggleBenefit = buatAcaraViewModel::onToggleBenefit,
                                onPosterSelected = buatAcaraViewModel::onPosterSelected,
                                onSaveDraftClick = {
                                    buatAcaraViewModel.submit(publishDirectly = false) {
                                        navController.popBackStack()
                                    }
                                },
                                onPublishClick = {
                                    buatAcaraViewModel.submit(publishDirectly = true) { savedId ->
                                        if (state.isEditMode) {
                                            navController.popBackStack()
                                        } else {
                                            navController.navigate(DeventraRoute.DetailPengelolaanAcara.createRoute(savedId)) {
                                                popUpTo(DeventraRoute.AcaraSaya.route) { inclusive = false }
                                            }
                                        }
                                    }
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                    }
            
                }
            }

            // 4.4 Detail Pengelolaan Acara (plus guard kepemilikan acara)
            composable(
                route = DeventraRoute.DetailPengelolaanAcara.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    OrganizerEventRbacGuard(
                        eventId = backStackEntry.arguments?.getString("eventId").orEmpty(),
                        onRequestVerificationClick = {
                            profilViewModel.prepareVerificationForm()
                            navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                        },
                        onBackToParticipantClick = ::switchToParticipantMode,
                        onUnauthorizedEventBack = { navController.popBackStack() }
                    ) { _, eventId ->
                        LaunchedEffect(eventId) {
                            detailPengelolaanViewModel.loadEvent(eventId)
                        }
                        val state by detailPengelolaanViewModel.uiState.collectAsState()
                        val context = LocalContext.current
                        DetailPengelolaanAcaraScreen(
                            uiState = state,
                            onOpenQrScannerClick = { id ->
                                navController.navigate(DeventraRoute.PemindaiQr.createRoute(id))
                            },
                            onEditEventClick = { id ->
                                navController.navigate(DeventraRoute.BuatAcara.createRoute(id))
                            },
                            onOpenParticipantsClick = { id ->
                                navController.navigate(DeventraRoute.DaftarPeserta.createRoute(id))
                            },
                            onOpenAttendanceReportClick = { id ->
                                navController.navigate(DeventraRoute.LaporanKehadiran.createRoute(id))
                            },
                            onOpenCertificatesClick = { id ->
                                navController.navigate(DeventraRoute.KelolaSertifikat.createRoute(id))
                            },
                            onConfirmMarkCompleted = {
                                detailPengelolaanViewModel.markEventCompleted { result ->
                                    result.onSuccess { outcome ->
                                        if (outcome.organizerTermEnded) {
                                            Toast.makeText(
                                                context,
                                                "Acara selesai. Masa kepanitiaan berakhir, akun kembali menjadi Peserta.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            switchToParticipantMode()
                                        } else {
                                            Toast.makeText(context, "Acara ditandai selesai.", Toast.LENGTH_SHORT).show()
                                        }
                                    }.onFailure { failure ->
                                        Toast.makeText(context, failure.message, Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onBackClick = { navController.popBackStack() },
                            onBottomTabSelected = ::navigateOrganizerTab,
                            onScanClick = { navController.navigate(DeventraRoute.PemindaiQr.createRoute(eventId)) }
                        )
                    }
            
                }
            }

            // 4.5 Daftar Peserta
            composable(
                route = DeventraRoute.DaftarPeserta.route,
                arguments = listOf(
                    navArgument("eventId") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                DeventraPage {
                    HostedTabPage {
                        OrganizerRbacGuard(
                            onRequestVerificationClick = {
                                profilViewModel.prepareVerificationForm()
                                navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                            },
                            onBackToParticipantClick = ::switchToParticipantMode
                        ) {
                            val eventId = backStackEntry.arguments?.getString("eventId").orEmpty()
                            LaunchedEffect(eventId) {
                                if (eventId.isNotBlank()) {
                                    daftarPesertaViewModel.selectEvent(eventId)
                                }
                            }
                            val state by daftarPesertaViewModel.uiState.collectAsState()
                            DaftarPesertaScreen(
                                uiState = state,
                                showEventSwitcher = eventId.isBlank(),
                                onEventSelected = daftarPesertaViewModel::selectEvent,
                                onSearchQueryChange = daftarPesertaViewModel::onSearchQueryChange,
                                onFilterSelected = daftarPesertaViewModel::onFilterSelected,
                                onExportClick = daftarPesertaViewModel::exportAttendeesCsv,
                                onExportExcelClick = daftarPesertaViewModel::exportAttendeesExcel,
                                onExportPdfClick = daftarPesertaViewModel::exportAttendeesPdf,
                                onClearFeedback = daftarPesertaViewModel::clearFeedback,
                                onBackClick = { navController.popBackStack() },
                                onBottomTabSelected = ::navigateOrganizerTab,
                                onScanClick = ::openOrganizerQuickScan
                            )
                        }
            
                    }
            
                }
            }

            // 4.6 Pemindai QR Presensi (CameraX + ZXing + Verifikasi Manual)
            composable(
                route = DeventraRoute.PemindaiQr.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    ScannerReveal(navController = navController) {
                    OrganizerEventRbacGuard(
                        eventId = backStackEntry.arguments?.getString("eventId").orEmpty(),
                        onRequestVerificationClick = {
                            profilViewModel.prepareVerificationForm()
                            navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                        },
                        onBackToParticipantClick = ::switchToParticipantMode,
                        onUnauthorizedEventBack = { navController.popBackStack() }
                    ) { _, eventId ->
                        LaunchedEffect(eventId) {
                            checkInViewModel.loadEvent(eventId)
                        }
                        val state by checkInViewModel.uiState.collectAsState()
                        PemindaiQrScreen(
                            uiState = state,
                            onToggleTorch = checkInViewModel::toggleTorch,
                            onQrCodeDetected = { rawPayload ->
                                checkInViewModel.processScannedPayload(rawPayload) {
                                    navController.navigate(DeventraRoute.HasilCheckIn.createRoute(eventId))
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    }
            
                }
            }

            // 4.7 Hasil Presensi / Check-in
            composable(
                route = DeventraRoute.HasilCheckIn.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    OrganizerEventRbacGuard(
                        eventId = backStackEntry.arguments?.getString("eventId").orEmpty(),
                        onRequestVerificationClick = {
                            profilViewModel.prepareVerificationForm()
                            navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                        },
                        onBackToParticipantClick = ::switchToParticipantMode,
                        onUnauthorizedEventBack = { navController.popBackStack() }
                    ) { _, _ ->
                        val state by checkInViewModel.uiState.collectAsState()
                        val panitiaState by ringkasanPanitiaViewModel.uiState.collectAsState()
                        HasilCheckInScreen(
                            result = state.lastResult,
                            hasUnreadNotifications = panitiaState.unreadNotificationCount > 0,
                            onScanNextClick = { navController.popBackStack() },
                            onBackToManageEventClick = {
                                navController.popBackStack(
                                    route = DeventraRoute.DetailPengelolaanAcara.route,
                                    inclusive = false
                                )
                            },
                            onNotificationClick = {
                                navController.navigate(DeventraRoute.Notifikasi.route)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 4.8 Laporan Kehadiran
            composable(
                route = DeventraRoute.LaporanKehadiran.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    OrganizerEventRbacGuard(
                        eventId = backStackEntry.arguments?.getString("eventId").orEmpty(),
                        onRequestVerificationClick = {
                            profilViewModel.prepareVerificationForm()
                            navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                        },
                        onBackToParticipantClick = ::switchToParticipantMode,
                        onUnauthorizedEventBack = { navController.popBackStack() }
                    ) { _, eventId ->
                        LaunchedEffect(eventId) {
                            laporanKehadiranViewModel.loadEvent(eventId)
                        }
                        val state by laporanKehadiranViewModel.uiState.collectAsState()
                        LaporanKehadiranScreen(
                            uiState = state,
                            onFilterSelected = laporanKehadiranViewModel::onFilterSelected,
                            onExportReportClick = { ctx -> laporanKehadiranViewModel.exportReport(ctx) },
                            onClearExportMessage = laporanKehadiranViewModel::clearExportMessage,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 4.9 Kelola Sertifikat Panitia (terhubung ke CertificatePdfManager)
            composable(
                route = DeventraRoute.KelolaSertifikat.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    OrganizerEventRbacGuard(
                        eventId = backStackEntry.arguments?.getString("eventId").orEmpty(),
                        onRequestVerificationClick = {
                            profilViewModel.prepareVerificationForm()
                            navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                        },
                        onBackToParticipantClick = ::switchToParticipantMode,
                        onUnauthorizedEventBack = { navController.popBackStack() }
                    ) { _, eventId ->
                        LaunchedEffect(eventId) {
                            kelolaSertifikatViewModel.loadEvent(eventId)
                        }
                        val state by kelolaSertifikatViewModel.uiState.collectAsState()
                        val panitiaState by ringkasanPanitiaViewModel.uiState.collectAsState()
                        KelolaSertifikatScreen(
                            uiState = state,
                            hasUnreadNotifications = panitiaState.unreadNotificationCount > 0,
                            onToggleRequireCheckIn = kelolaSertifikatViewModel::setRequireCheckIn,
                            onOpenTemplatePreview = kelolaSertifikatViewModel::openTemplatePreview,
                            onCloseTemplatePreview = kelolaSertifikatViewModel::closeTemplatePreview,
                            onIssueForTicket = kelolaSertifikatViewModel::issueForTicket,
                            onIssueAllEligible = kelolaSertifikatViewModel::issueAllEligible,
                            onStartPdfExport = kelolaSertifikatViewModel::startPdfExport,
                            onPdfSaved = kelolaSertifikatViewModel::onPdfSaved,
                            onPdfError = kelolaSertifikatViewModel::onPdfError,
                            onOpenSavedPdfViewer = kelolaSertifikatViewModel::openSavedPdfViewer,
                            onCloseSavedPdfViewer = kelolaSertifikatViewModel::closeSavedPdfViewer,
                            onClearFeedback = kelolaSertifikatViewModel::clearFeedback,
                            onNotificationClick = {
                                navController.navigate(DeventraRoute.Notifikasi.route)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 4.10 Profil Mode Panitia (alih balik ke Mode Peserta + menu akun)
            composable(DeventraRoute.ProfilPanitia.route) {
                DeventraPage {
                    HostedTabPage {
                        OrganizerRbacGuard(
                            onRequestVerificationClick = {
                                profilViewModel.prepareVerificationForm()
                                navController.navigate(DeventraRoute.PengajuanVerifikasiPanitia.route)
                            },
                            onBackToParticipantClick = ::switchToParticipantMode
                        ) { organizer ->
                            val panitiaState by ringkasanPanitiaViewModel.uiState.collectAsState()
                            val orgDirState by organizationViewModel.directoryState.collectAsState()
                            val managedOrgs = remember(orgDirState.organizations, orgDirState.tenuresByOrg, organizer.id) {
                                orgDirState.organizations.filter { org ->
                                    orgDirState.tenuresByOrg[org.id].orEmpty().any {
                                        it.userId == organizer.id &&
                                            it.status == com.deventra.data.model.OrganizationAdminStatus.AKTIF
                                    }
                                }
                            }
                            ProfilPanitiaScreen(
                                organizer = organizer,
                                hasUnreadNotifications = panitiaState.unreadNotificationCount > 0,
                                onSwitchToParticipantClick = ::switchToParticipantMode,
                                onEditProfileClick = {
                                    profilViewModel.prepareEditProfile()
                                    navController.navigate(DeventraRoute.EditProfil.route)
                                },
                                onNotificationSettingsClick = {
                                    navController.navigate(DeventraRoute.PengaturanNotifikasi.route)
                                },
                                onHelpSupportClick = {
                                    navController.navigate(DeventraRoute.BantuanDukungan.route)
                                },
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onConfirmLogout = ::navigateToLoginClearingStack,
                                onBottomTabSelected = ::navigateOrganizerTab,
                                onScanClick = ::openOrganizerQuickScan,
                                organizations = managedOrgs,
                                tenuresByOrg = orgDirState.tenuresByOrg,
                                onManageMandateClick = { orgId ->
                                    organizationViewModel.prefillForOrganization(orgId)
                                    navController.navigate(DeventraRoute.PengajuanAkunOfficial.createRoute(orgId.orEmpty()))
                                },
                                onOpenOrganizationProfileClick = { orgId ->
                                    navController.navigate(DeventraRoute.ProfilInstansi.createRoute(orgId))
                                }
                            )
                        }
            
                    }
            
                }
            }

            // 6. Edit Profil
            composable(DeventraRoute.EditProfil.route) {
                DeventraPage {
                    val editState by profilViewModel.editState.collectAsState()
                    EditProfilScreen(
                        uiState = editState,
                        onNameChange = profilViewModel::onEditNameChange,
                        onFacultyChange = profilViewModel::onEditFacultyChange,
                        onStudyProgramChange = profilViewModel::onEditStudyProgramChange,
                        onPhoneChange = profilViewModel::onEditPhoneChange,
                        onBioChange = profilViewModel::onEditBioChange,
                        onSaveClick = profilViewModel::saveProfile,
                        onBackClick = { navController.popBackStack() },
                        onAvatarSelected = profilViewModel::onEditAvatarSelected,
                        onResetAvatar = profilViewModel::onResetAvatar,
                        onAvatarError = profilViewModel::onEditAvatarError
                    )
            
                }
            }

            // 7. Pusat Notifikasi
            composable(DeventraRoute.Notifikasi.route) {
                DeventraPage {
                    val notifState by notifikasiViewModel.uiState.collectAsState()
                    PusatNotifikasiScreen(
                        uiState = notifState,
                        onFilterSelected = notifikasiViewModel::selectFilter,
                        onNotificationItemClick = { item -> notifikasiViewModel.markRead(item.id) },
                        onMarkAllReadClick = notifikasiViewModel::markAllRead,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 8. Pengaturan Notifikasi
            composable(DeventraRoute.PengaturanNotifikasi.route) {
                DeventraPage {
                    val notifSettings by settingsViewModel.notifSettingsState.collectAsState()
                    PengaturanNotifikasiScreen(
                        uiState = notifSettings,
                        onPrefsChanged = settingsViewModel::updateNotifPrefs,
                        onSaveClick = settingsViewModel::saveNotifPrefs,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 9. Pengaturan Privasi
            composable(DeventraRoute.PengaturanPrivasi.route) {
                DeventraPage {
                    val privacyState by settingsViewModel.privacyState.collectAsState()
                    PengaturanPrivasiScreen(
                        uiState = privacyState,
                        onPrivacyPrefsChanged = settingsViewModel::updatePrivacyPrefs,
                        onOldPasswordChange = settingsViewModel::onOldPasswordChange,
                        onNewPasswordChange = settingsViewModel::onNewPasswordChange,
                        onConfirmPasswordChange = settingsViewModel::onConfirmPasswordChange,
                        onSubmitChangePassword = settingsViewModel::submitChangePassword,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 10. Bantuan & Dukungan
            composable(DeventraRoute.BantuanDukungan.route) {
                DeventraPage {
                    val helpState by settingsViewModel.helpState.collectAsState()
                    BantuanDukunganScreen(
                        uiState = helpState,
                        onToggleFaq = settingsViewModel::toggleFaq,
                        onSubjectChange = settingsViewModel::onHelpSubjectChange,
                        onMessageChange = settingsViewModel::onHelpMessageChange,
                        onSubmitClick = settingsViewModel::submitHelpRequest,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // 11. Pengajuan Verifikasi Panitia
            composable(DeventraRoute.PengajuanVerifikasiPanitia.route) {
                DeventraPage {
                    val verificationState by profilViewModel.verificationState.collectAsState()
                    PengajuanVerifikasiPanitiaScreen(
                        uiState = verificationState,
                        onOrganizationChange = profilViewModel::onVerificationOrgChange,
                        onPositionChange = profilViewModel::onVerificationPositionChange,
                        onFacultyUnitChange = profilViewModel::onVerificationFacultyChange,
                        onDocumentSelected = profilViewModel::onVerificationDocumentSelected,
                        onNotesChange = profilViewModel::onVerificationNotesChange,
                        onSubmitClick = profilViewModel::submitVerification,
                        onBackClick = { navController.popBackStack() }
                    )
            
                }
            }

            // ==================== TAHAP 5 — PANEL ADMINISTRATOR (RBAC GUARDED) ====================

            // 5.1 Ringkasan Admin
            composable(DeventraRoute.RingkasanAdmin.route) {
                DeventraPage {
                    HostedTabPage {
                        AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                            val state by ringkasanAdminViewModel.uiState.collectAsState()
                            RingkasanAdminScreen(
                                uiState = state,
                                onOpenVerifikasiPanitiaClick = {
                                    tinjauanAdminViewModel.onSelectReviewTab(0)
                                    navigateAdminTab(AdminNavTab.TINJAUAN)
                                },
                                onOpenModerasiAcaraClick = {
                                    tinjauanAdminViewModel.onSelectReviewTab(1)
                                    navigateAdminTab(AdminNavTab.TINJAUAN)
                                },
                                onOpenDataAcaraClick = {
                                    navController.navigate(DeventraRoute.DataAcaraAdmin.route)
                                },
                                onOpenKategoriAcaraClick = {
                                    navController.navigate(DeventraRoute.KategoriAcara.route)
                                },
                                onOpenLaporanAnalitikClick = {
                                    navController.navigate(DeventraRoute.LaporanAnalitik.route)
                                },
                                onOpenManajemenPenggunaClick = {
                                    navController.navigate(DeventraRoute.ManajemenPengguna.route)
                                },
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onBottomTabSelected = ::navigateAdminTab,
                                onOpenDirektoriInstansiClick = {
                                    navController.navigate(DeventraRoute.DirektoriInstansiAdmin.route)
                                }
                            )
                        }
            
                    }
            
                }
            }

            // Direktori Instansi Official & Verifikasi Surat Kuasa (Admin)
            composable(DeventraRoute.DirektoriInstansiAdmin.route) {
                DeventraPage {
                    AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                        val dirState by organizationViewModel.directoryState.collectAsState()
                        DirektoriInstansiAdminScreen(
                            uiState = dirState,
                            onSearchQueryChange = organizationViewModel::onSearchQueryChange,
                            onRequestFilterSelected = organizationViewModel::onRequestFilterSelected,
                            onApproveRequestClick = organizationViewModel::approveRequest,
                            onRejectRequestClick = organizationViewModel::rejectRequest,
                            onEndTenureClick = organizationViewModel::endTenure,
                            onOpenOrganizationProfileClick = { orgId ->
                                navController.navigate(DeventraRoute.ProfilInstansi.createRoute(orgId))
                            },
                            onClearFeedback = organizationViewModel::clearFeedback,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }

            // Permohonan Akun Official & Surat Kuasa (Peserta & Panitia)
            composable(
                route = DeventraRoute.PengajuanAkunOfficial.route,
                arguments = listOf(navArgument("orgId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                DeventraPage {
                    val orgId = backStackEntry.arguments?.getString("orgId").orEmpty()
                    LaunchedEffect(orgId) {
                        if (orgId.isNotBlank()) {
                            organizationViewModel.prefillForOrganization(orgId)
                        }
                    }
                    val dirState by organizationViewModel.directoryState.collectAsState()
                    val formState by organizationViewModel.formState.collectAsState()
                    val activeUserId = sessionUser?.id.orEmpty()
                    PengajuanAkunOfficialScreen(
                        formState = formState,
                        organizations = dirState.organizations,
                        tenuresByOrg = dirState.tenuresByOrg,
                        myRequests = dirState.requests.filter { it.applicantUserId == activeUserId },
                        onRequestTypeSelected = organizationViewModel::onRequestTypeSelected,
                        onTargetOrganizationSelected = organizationViewModel::onTargetOrganizationSelected,
                        onOrganizationNameChange = organizationViewModel::onOrganizationNameChange,
                        onUnitTypeSelected = organizationViewModel::onUnitTypeSelected,
                        onPrimaryLocationChange = organizationViewModel::onPrimaryLocationChange,
                        onFacultyParentChange = organizationViewModel::onFacultyParentChange,
                        onDescriptionChange = organizationViewModel::onDescriptionChange,
                        onRoleTitleChange = organizationViewModel::onRoleTitleChange,
                        onReplacedTenureSelected = organizationViewModel::onReplacedTenureSelected,
                        onMandateLetterNumberChange = organizationViewModel::onMandateLetterNumberChange,
                        onMandateDocumentSelected = organizationViewModel::onMandateDocumentSelected,
                        onNotesChange = organizationViewModel::onNotesChange,
                        onSubmitClick = { organizationViewModel.submitRequest(sessionUser) },
                        onClearMessages = organizationViewModel::clearFormMessages,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // Profil Publik Instansi Resmi (Fakultas / Prodi / Unit)
            composable(
                route = DeventraRoute.ProfilInstansi.route,
                arguments = listOf(navArgument("orgId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    val orgId = backStackEntry.arguments?.getString("orgId").orEmpty()
                    val dirState by organizationViewModel.directoryState.collectAsState()
                    val allLiveEvents by com.deventra.data.remote.EventsMerge
                        .liveEvents(LocalOrganizerEventRepository)
                        .collectAsState(initial = emptyList())
                    val org = dirState.organizations.firstOrNull { it.id == orgId }
                    val orgEvents = remember(allLiveEvents, org) {
                        if (org == null) {
                            emptyList()
                        } else {
                            allLiveEvents.filter { ev ->
                                ev.organizationId == org.id &&
                                    ev.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
                            }
                        }
                    }
                    ProfilInstansiScreen(
                        organization = org,
                        tenures = dirState.tenuresByOrg[orgId].orEmpty(),
                        events = orgEvents,
                        onEventClick = { ev ->
                            navController.navigate(DeventraRoute.DetailAcara.createRoute(ev.id))
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // 5.2 Tinjauan & Moderasi Admin (terpadu: Verifikasi Panitia & Moderasi Acara)
            composable(DeventraRoute.VerifikasiPanitia.route) {
                DeventraPage {
                    HostedTabPage {
                        AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                            val selectedTab by tinjauanAdminViewModel.selectedReviewTab.collectAsState()
                            val verifikasiState by tinjauanAdminViewModel.verifikasiState.collectAsState()
                            val moderasiState by tinjauanAdminViewModel.moderasiState.collectAsState()
                            val adminState by ringkasanAdminViewModel.uiState.collectAsState()
                            TinjauanAdminScreen(
                                selectedTab = selectedTab,
                                onSelectTab = tinjauanAdminViewModel::onSelectReviewTab,
                                verifikasiState = verifikasiState,
                                moderasiState = moderasiState,
                                onVerificationSearchChange = tinjauanAdminViewModel::onVerificationSearchChange,
                                onVerificationFilterSelected = tinjauanAdminViewModel::onVerificationFilterSelected,
                                onApplicationClick = { applicationId ->
                                    navController.navigate(DeventraRoute.DetailVerifikasiPanitia.createRoute(applicationId))
                                },
                                onClearVerificationFeedback = tinjauanAdminViewModel::clearVerificationFeedback,
                                onModerationSearchChange = tinjauanAdminViewModel::onModerationSearchChange,
                                onModerationFilterSelected = tinjauanAdminViewModel::onModerationFilterSelected,
                                onEventClick = { eventId ->
                                    navController.navigate(DeventraRoute.DetailReviewAcara.createRoute(eventId))
                                },
                                onQuickApproveEventClick = { eventId ->
                                    tinjauanAdminViewModel.approveEvent(eventId, fromListQuickAction = true)
                                },
                                onClearModerationFeedback = tinjauanAdminViewModel::clearModerationFeedback,
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onBackClick = { navController.popBackStack() },
                                onBottomTabSelected = ::navigateAdminTab,
                                hasUnreadNotifications = adminState.hasUnreadNotifications
                            )
                        }
                    }
                }
            }

            // 5.3 Detail Verifikasi Panitia
            composable(
                route = DeventraRoute.DetailVerifikasiPanitia.route,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                        val applicationId = backStackEntry.arguments?.getString("applicationId").orEmpty()
                        LaunchedEffect(applicationId) {
                            tinjauanAdminViewModel.loadApplication(applicationId)
                        }
                        val state by tinjauanAdminViewModel.detailVerifikasiState.collectAsState()
                        DetailVerifikasiPanitiaScreen(
                            uiState = state,
                            onRejectionReasonChange = tinjauanAdminViewModel::onRejectionReasonChange,
                            onApproveClick = { id -> tinjauanAdminViewModel.approveApplication(id) },
                            onRejectClick = { id -> tinjauanAdminViewModel.rejectApplication(id) },
                            onClearFeedback = tinjauanAdminViewModel::clearDetailFeedback,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 5.4 Alias Moderasi Acara (membuka layar terpadu Tinjauan pada tab Moderasi)
            composable(DeventraRoute.ModerasiAcara.route) {
                DeventraPage {
                    HostedTabPage {
                        AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                            LaunchedEffect(Unit) {
                                tinjauanAdminViewModel.onSelectReviewTab(1)
                            }
                            val selectedTab by tinjauanAdminViewModel.selectedReviewTab.collectAsState()
                            val verifikasiState by tinjauanAdminViewModel.verifikasiState.collectAsState()
                            val moderasiState by tinjauanAdminViewModel.moderasiState.collectAsState()
                            val adminState by ringkasanAdminViewModel.uiState.collectAsState()
                            TinjauanAdminScreen(
                                selectedTab = selectedTab,
                                onSelectTab = tinjauanAdminViewModel::onSelectReviewTab,
                                verifikasiState = verifikasiState,
                                moderasiState = moderasiState,
                                onVerificationSearchChange = tinjauanAdminViewModel::onVerificationSearchChange,
                                onVerificationFilterSelected = tinjauanAdminViewModel::onVerificationFilterSelected,
                                onApplicationClick = { applicationId ->
                                    navController.navigate(DeventraRoute.DetailVerifikasiPanitia.createRoute(applicationId))
                                },
                                onClearVerificationFeedback = tinjauanAdminViewModel::clearVerificationFeedback,
                                onModerationSearchChange = tinjauanAdminViewModel::onModerationSearchChange,
                                onModerationFilterSelected = tinjauanAdminViewModel::onModerationFilterSelected,
                                onEventClick = { eventId ->
                                    navController.navigate(DeventraRoute.DetailReviewAcara.createRoute(eventId))
                                },
                                onQuickApproveEventClick = { eventId ->
                                    tinjauanAdminViewModel.approveEvent(eventId, fromListQuickAction = true)
                                },
                                onClearModerationFeedback = tinjauanAdminViewModel::clearModerationFeedback,
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onBackClick = { navController.popBackStack() },
                                onBottomTabSelected = ::navigateAdminTab,
                                hasUnreadNotifications = adminState.hasUnreadNotifications
                            )
                        }
                    }
                }
            }

            // 5.5 Detail Review Acara
            composable(
                route = DeventraRoute.DetailReviewAcara.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                DeventraPage {
                    AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                        val eventId = backStackEntry.arguments?.getString("eventId").orEmpty()
                        LaunchedEffect(eventId) {
                            tinjauanAdminViewModel.loadEventForReview(eventId)
                        }
                        val state by tinjauanAdminViewModel.detailReviewState.collectAsState()
                        DetailReviewAcaraScreen(
                            uiState = state,
                            onNotesChange = tinjauanAdminViewModel::onModerationNotesChange,
                            onApproveClick = { id -> tinjauanAdminViewModel.approveEvent(id) },
                            onRejectClick = { id -> tinjauanAdminViewModel.rejectEvent(id) },
                            onClearFeedback = tinjauanAdminViewModel::clearDetailFeedback,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 5.6 Manajemen Data Acara (Adaptasi Mobile)
            composable(DeventraRoute.DataAcaraAdmin.route) {
                DeventraPage {
                    AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                        val state by dataAcaraAdminViewModel.uiState.collectAsState()
                        DataAcaraScreen(
                            uiState = state,
                            onSearchQueryChange = dataAcaraAdminViewModel::onSearchQueryChange,
                            onCategorySelected = dataAcaraAdminViewModel::onCategorySelected,
                            onStatusSelected = dataAcaraAdminViewModel::onStatusSelected,
                            onResetFilters = dataAcaraAdminViewModel::resetFilters,
                            onEventDetailClick = { eventId ->
                                navController.navigate(DeventraRoute.DetailReviewAcara.createRoute(eventId))
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 5.7 Manajemen Pengguna
            composable(DeventraRoute.ManajemenPengguna.route) {
                DeventraPage {
                    HostedTabPage {
                        AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                            val state by manajemenPenggunaViewModel.uiState.collectAsState()
                            val adminState by ringkasanAdminViewModel.uiState.collectAsState()
                            ManajemenPenggunaScreen(
                                uiState = state,
                                hasUnreadNotifications = adminState.hasUnreadNotifications,
                                onSearchQueryChange = manajemenPenggunaViewModel::onSearchQueryChange,
                                onRoleFilterSelected = manajemenPenggunaViewModel::onRoleFilterSelected,
                                onStatusFilterSelected = manajemenPenggunaViewModel::onStatusFilterSelected,
                                onOpenUserDetail = manajemenPenggunaViewModel::openUserDetail,
                                onCloseUserDetail = manajemenPenggunaViewModel::closeUserDetail,
                                onToggleUserStatus = manajemenPenggunaViewModel::toggleUserStatus,
                                onToggleOrganizerAccess = manajemenPenggunaViewModel::toggleOrganizerAccess,
                                onClearFeedback = manajemenPenggunaViewModel::clearFeedback,
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onBackClick = { navController.popBackStack() },
                                onBottomTabSelected = ::navigateAdminTab
                            )
                        }
            
                    }
            
                }
            }

            // 5.8 Manajemen Kategori Acara
            composable(DeventraRoute.KategoriAcara.route) {
                DeventraPage {
                    AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                        val state by kategoriAcaraViewModel.uiState.collectAsState()
                        KategoriAcaraScreen(
                            uiState = state,
                            onAddClick = kategoriAcaraViewModel::openAddDialog,
                            onEditClick = kategoriAcaraViewModel::openEditDialog,
                            onToggleActive = kategoriAcaraViewModel::toggleCategoryActive,
                            onNameInputChange = kategoriAcaraViewModel::onNameInputChange,
                            onDescriptionInputChange = kategoriAcaraViewModel::onDescriptionInputChange,
                            onDismissDialog = kategoriAcaraViewModel::closeDialog,
                            onSaveDialog = kategoriAcaraViewModel::saveCategoryDialog,
                            onClearFeedback = kategoriAcaraViewModel::clearFeedback,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 5.9 Laporan, Analitik & Log Audit
            composable(DeventraRoute.LaporanAnalitik.route) {
                DeventraPage {
                    AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) {
                        val state by laporanAnalitikViewModel.uiState.collectAsState()
                        LaporanAnalitikScreen(
                            uiState = state,
                            onAuditFilterSelected = laporanAnalitikViewModel::selectAuditFilter,
                            onExportReportClick = laporanAnalitikViewModel::exportAuditCsv,
                            onClearExportMessage = laporanAnalitikViewModel::clearExportMessage,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
            
                }
            }

            // 5.10 Profil Administrator
            composable(DeventraRoute.ProfilAdmin.route) {
                DeventraPage {
                    HostedTabPage {
                        AdminRbacGuard(onUnauthorizedBack = ::switchToParticipantMode) { adminUser ->
                            val adminState by ringkasanAdminViewModel.uiState.collectAsState()
                            val resetState by DemoDataReset.state.collectAsState()
                            ProfilAdminScreen(
                                admin = adminUser,
                                hasUnreadNotifications = adminState.hasUnreadNotifications,
                                onOpenDataAcaraClick = {
                                    navController.navigate(DeventraRoute.DataAcaraAdmin.route)
                                },
                                onOpenKategoriAcaraClick = {
                                    navController.navigate(DeventraRoute.KategoriAcara.route)
                                },
                                onOpenLaporanAnalitikClick = {
                                    navController.navigate(DeventraRoute.LaporanAnalitik.route)
                                },
                                onOpenDirektoriInstansiClick = {
                                    navController.navigate(DeventraRoute.DirektoriInstansiAdmin.route)
                                },
                                onNotificationClick = {
                                    navController.navigate(DeventraRoute.Notifikasi.route)
                                },
                                onConfirmLogout = ::navigateToLoginClearingStack,
                                onBottomTabSelected = ::navigateAdminTab,
                                isResettingDemoData = resetState == DemoResetState.RUNNING,
                                resetResultMessage = when (resetState) {
                                    DemoResetState.DONE -> "Data demo telah direset"
                                    DemoResetState.FAILED -> "Reset Data Demo gagal. Periksa koneksi lalu coba lagi."
                                    else -> null
                                },
                                onConfirmResetDemoData = DemoDataReset::start,
                                onResetDoneMessageShown = DemoDataReset::acknowledge
                            )
                        }
            
                    }
            
                }
            }
        }

        DeventraPersistentTabBar(
            currentRoute = currentRoute,
            glassState = tabBarGlass,
            onParticipantTabSelected = ::navigateBottomTab,
            onOrganizerTabSelected = ::navigateOrganizerTab,
            onAdminTabSelected = ::navigateAdminTab,
            onParticipantScanClick = ::openParticipantQuickScan,
            onOrganizerScanClick = ::openOrganizerQuickScan
        )

        if (currentRoute != null && currentRoute != DeventraRoute.Splash.route) {
            DeventraSyncStatusOverlay()
        }

        if (showOrganizerScanPicker && organizerScanCandidates.isNotEmpty()) {
            OrganizerQuickScanPickerSheet(
                events = organizerScanCandidates,
                onDismiss = { showOrganizerScanPicker = false },
                onEventPicked = { event ->
                    showOrganizerScanPicker = false
                    ScanRevealTransition.begin(originRoute = navController.currentDestination?.route)
                    navController.navigate(DeventraRoute.PemindaiQr.createRoute(event.id))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrganizerQuickScanPickerSheet(
    events: List<EventItem>,
    onDismiss: () -> Unit,
    onEventPicked: (EventItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeventraColors.SurfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DeventraColors.NavyDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = DeventraColors.GoldMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pilih Acara untuk Presensi QR",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.NavyDeep
                    )
                    Text(
                        text = "Pilih acara aktif yang ingin Anda pindai tiket pesertanya.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            events.forEach { event ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.Background)
                        .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Pindai QR untuk ${event.title}",
                            onClick = { onEventPicked(event) }
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = event.title,
                            style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.NavyDeep,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${event.dateTime} • ${event.registeredCount}/${event.totalQuota} peserta",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminRbacGuard(
    onUnauthorizedBack: () -> Unit,
    content: @Composable (UserAccount) -> Unit
) {
    val currentUser = LocalSessionRepository.currentUser.collectAsState().value
    if (currentUser != null && RoleAccessManager.canAccessAdmin(currentUser)) {
        content(currentUser)
    } else {
        AdminAccessDeniedScreen(onBackClick = onUnauthorizedBack)
    }
}

@Composable
private fun OrganizerRbacGuard(
    onRequestVerificationClick: () -> Unit,
    onBackToParticipantClick: () -> Unit,
    content: @Composable (UserAccount) -> Unit
) {
    val currentUser = LocalSessionRepository.currentUser.collectAsState().value
    if (currentUser != null && RoleAccessManager.canSwitchToOrganizerMode(currentUser)) {
        content(currentUser)
    } else {
        OrganizerAccessDeniedScreen(
            onRequestVerificationClick = onRequestVerificationClick,
            onBackToParticipantClick = onBackToParticipantClick
        )
    }
}

@Composable
private fun OrganizerEventRbacGuard(
    eventId: String,
    onRequestVerificationClick: () -> Unit,
    onBackToParticipantClick: () -> Unit,
    onUnauthorizedEventBack: () -> Unit,
    content: @Composable (UserAccount, String) -> Unit
) {
    OrganizerRbacGuard(
        onRequestVerificationClick = onRequestVerificationClick,
        onBackToParticipantClick = onBackToParticipantClick
    ) { currentUser ->
        if (!LocalOrganizerEventRepository.canManageEvent(eventId, currentUser)) {
            StagePlaceholderScreen(
                title = "Akses Acara Dibatasi",
                description = "Anda hanya dapat mengelola acara yang berada di bawah tanggung jawab organisasi Anda.",
                onBackClick = onUnauthorizedEventBack
            )
        } else {
            content(currentUser, eventId)
        }
    }
}

@Composable
private fun StagePlaceholderScreen(
    title: String,
    description: String,
    onBackClick: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    Scaffold(
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = title,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    )
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                Text(
                    text = description,
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
                DeventraPrimaryButton(
                    text = "Kembali",
                    onClick = onBackClick
                )
            }
        }
    }
}
