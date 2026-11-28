package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DwivediViewModel
import com.example.ui.StudentTab
import com.example.ui.components.DwivediBottomNavBar
import com.example.ui.components.DwivediTopHeader
import com.example.ui.components.EmbeddedYoutubePlayerDialog
import com.example.ui.components.TelegramQrPaymentDialog
import com.example.ui.screens.AdminViewScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MockTestsScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalVoid
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DwivediSscTheme
import com.example.ui.theme.FireOrange
import com.example.util.LinkUtils

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DwivediSscTheme {
                DwivediSscApp()
            }
        }
    }
}

@Composable
fun DwivediSscApp(
    viewModel: DwivediViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CharcoalVoid,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CharcoalCard,
                    contentColor = CreamWhite,
                    actionColor = BrightGold
                )
            }
        },
        topBar = {
            DwivediTopHeader(
                hasActiveAccess = uiState.hasActiveAccess,
                isAdminView = uiState.isAdminView,
                onStatusClick = { viewModel.setShowTelegramQrDialog(true) },
                onToggleViewMode = { viewModel.toggleAdminMode() }
            )
        },
        bottomBar = {
            if (!uiState.isAdminView) {
                DwivediBottomNavBar(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = FireOrange)
            }
        } else if (uiState.isAdminView) {
            AdminViewScreen(
                selectedModule = uiState.adminSubTab,
                banners = uiState.banners,
                bannerSettings = uiState.bannerSettings,
                lectures = uiState.lectures,
                mockTests = uiState.mockTests,
                students = uiState.students,
                activeStudentId = uiState.activeStudent?.id,
                onSelectModule = { viewModel.selectAdminModule(it) },
                onUpdateBannerSettings = { auto, interval ->
                    viewModel.updateBannerSettings(auto, interval)
                },
                onAddBanner = { title, badge, subtitle, ctaText, ctaLink, imageUrl, theme, makeFirst ->
                    viewModel.addBanner(title, badge, subtitle, ctaText, ctaLink, imageUrl, theme, makeFirst)
                },
                onUpdateBanner = { viewModel.updateBanner(it) },
                onSetBannerFirst = { viewModel.setBannerAsFirst(it) },
                onMoveBannerUp = { viewModel.moveBannerUp(it) },
                onMoveBannerDown = { viewModel.moveBannerDown(it) },
                onDeleteBanner = { viewModel.deleteBanner(it) },
                onAddLecture = { t, sub, teach, yt, pdfT, pdfU, shT, shU ->
                    viewModel.addLecture(t, sub, teach, yt, pdfT, pdfU, shT, shU)
                },
                onDeleteLecture = { viewModel.deleteLecture(it) },
                onAddMockTest = { cat, folder, title, link, qs, mins ->
                    viewModel.addMockTest(cat, folder, title, link, qs, mins)
                },
                onDeleteMockTest = { viewModel.deleteMockTest(it) },
                onAddStudent = { name, email, code, batch, access ->
                    viewModel.addStudent(name, email, code, batch, access)
                },
                onToggleStudentAccess = { id, access ->
                    viewModel.toggleStudentAccess(id, access)
                },
                onSelectPreviewStudent = { viewModel.selectPreviewStudent(it) },
                onDeleteStudent = { viewModel.deleteStudent(it) },
                onExitAdmin = { viewModel.exitAdminView() },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Crossfade(
                targetState = uiState.selectedTab,
                modifier = Modifier.padding(innerPadding),
                label = "studentTabCrossfade"
            ) { tab ->
                when (tab) {
                    StudentTab.HOME -> {
                        HomeScreen(
                            banners = uiState.banners,
                            bannerSettings = uiState.bannerSettings,
                            lectures = uiState.lectures,
                            selectedFilter = uiState.homeFilter,
                            hasActiveAccess = uiState.hasActiveAccess,
                            activeStudent = uiState.activeStudent,
                            onSelectFilter = { viewModel.selectHomeFilter(it) },
                            onBannerCtaClick = { banner ->
                                viewModel.handleBannerCta(banner.ctaLink) { url ->
                                    LinkUtils.openExternalUrl(context, url) { err ->
                                        viewModel.showMessage(err)
                                    }
                                }
                            },
                            onWatchLecture = { viewModel.openLecturePlayer(it) },
                            onShowQrDialog = { viewModel.setShowTelegramQrDialog(true) },
                            onSwitchToAdmin = { viewModel.toggleAdminMode() },
                            onLinkError = { viewModel.showMessage(it) }
                        )
                    }
                    StudentTab.COURSES -> {
                        CoursesScreen(
                            courses = uiState.courses,
                            hasActiveAccess = uiState.hasActiveAccess,
                            activeStudent = uiState.activeStudent,
                            onOpenHomeLectures = { viewModel.selectTab(StudentTab.HOME) },
                            onShowQrDialog = { viewModel.setShowTelegramQrDialog(true) },
                            onSwitchToAdmin = { viewModel.toggleAdminMode() },
                            onBackToHome = { viewModel.selectTab(StudentTab.HOME) }
                        )
                    }
                    StudentTab.SCHEDULE -> {
                        ScheduleScreen(
                            scheduleItems = uiState.scheduleItems,
                            hasActiveAccess = uiState.hasActiveAccess,
                            activeStudent = uiState.activeStudent,
                            onShowQrDialog = { viewModel.setShowTelegramQrDialog(true) },
                            onSwitchToAdmin = { viewModel.toggleAdminMode() },
                            onBackToHome = { viewModel.selectTab(StudentTab.HOME) }
                        )
                    }
                    StudentTab.MOCK_TESTS -> {
                        MockTestsScreen(
                            mockTests = uiState.mockTests,
                            selectedFolder = uiState.selectedMockFolder,
                            hasActiveAccess = uiState.hasActiveAccess,
                            activeStudent = uiState.activeStudent,
                            onOpenFolder = { cat, folder -> viewModel.openMockFolder(cat, folder) },
                            onCloseFolder = { viewModel.closeMockFolder() },
                            onShowQrDialog = { viewModel.setShowTelegramQrDialog(true) },
                            onSwitchToAdmin = { viewModel.toggleAdminMode() },
                            onLinkError = { viewModel.showMessage(it) },
                            onBackToHome = { viewModel.selectTab(StudentTab.HOME) }
                        )
                    }
                }
            }
        }
    }

    val activeLecture = uiState.activeLectureForPlayer
    if (activeLecture != null) {
        EmbeddedYoutubePlayerDialog(
            lecture = activeLecture,
            onDismiss = { viewModel.closeLecturePlayer() },
            onError = { viewModel.showMessage(it) }
        )
    }

    if (uiState.showTelegramQrDialog) {
        TelegramQrPaymentDialog(
            activeStudent = uiState.activeStudent,
            onDismiss = { viewModel.setShowTelegramQrDialog(false) },
            onCopiedMessage = { viewModel.showMessage(it) }
        )
    }
}
