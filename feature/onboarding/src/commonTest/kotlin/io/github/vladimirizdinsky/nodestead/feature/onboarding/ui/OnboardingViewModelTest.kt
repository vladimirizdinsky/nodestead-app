package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val link = "https://home.example.org/invite/abc"
    private val calls = mutableListOf<Pair<String, String>>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(result: suspend () -> JoinResult) = OnboardingViewModel(
        JoinServerUseCase { link, name ->
            calls += link to name
            result()
        },
        CheckInvitationLinkUseCaseImpl(),
    )

    private fun OnboardingViewModel.fillIn(name: String = "Alex") {
        onIntent(OnboardingIntent.LinkChanged(link))
        onIntent(OnboardingIntent.NameChanged(name))
    }

    @Test
    fun joinNeedsLinkAndName() {
        val viewModel = viewModel { JoinResult.Joined }
        assertFalse(viewModel.state.value.canJoin)

        viewModel.onIntent(OnboardingIntent.LinkChanged(link))
        viewModel.onIntent(OnboardingIntent.NameChanged("  "))
        viewModel.onIntent(OnboardingIntent.Join)

        assertFalse(viewModel.state.value.canJoin)
        assertTrue(calls.isEmpty())
    }

    @Test
    fun successfulJoinEmitsJoined() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(listOf(link to "Alex"), calls)
        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
        assertEquals(OnboardingEffect.Joined, viewModel.effects.first())
    }

    @Test
    fun joinInProgressBlocksAnotherJoin() {
        val answer = CompletableDeferred<JoinResult>()
        val viewModel = viewModel { answer.await() }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.onIntent(OnboardingIntent.Join)

        assertTrue(viewModel.state.value.isJoining)
        assertFalse(viewModel.state.value.canJoin)
        assertEquals(1, calls.size)
        answer.complete(JoinResult.InvitationExpired)
        assertFalse(viewModel.state.value.isJoining)
    }

    @Test
    fun failedJoinShowsErrorUntilInputChanges() {
        val viewModel = viewModel { JoinResult.InvalidLink(InvitationLinkError.Malformed) }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(JoinResult.InvalidLink(InvitationLinkError.Malformed), viewModel.state.value.error)
        assertFalse(viewModel.state.value.isJoining)

        viewModel.onIntent(OnboardingIntent.LinkChanged("$link "))

        assertNull(viewModel.state.value.error)
    }

    @Test
    fun serverErrorsAreShown() {
        listOf(JoinResult.InvitationNotFound, JoinResult.InvitationExpired, JoinResult.ServerUnreachable).forEach {
            val viewModel = viewModel { it }
            viewModel.fillIn()

            viewModel.onIntent(OnboardingIntent.Join)

            assertEquals(it, viewModel.state.value.error)
        }
    }

    @Test
    fun scannedInvitationLinkFillsInTheLink() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.ScanQrCode)
        assertTrue(viewModel.state.value.isScanning)

        viewModel.onIntent(OnboardingIntent.QrCodeScanned("$link\n"))

        assertEquals(OnboardingUiState(link = link), viewModel.state.value)
    }

    @Test
    fun scannedOtherTextShowsAnErrorAndKeepsTheLink() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.LinkChanged("typed"))
        viewModel.onIntent(OnboardingIntent.ScanQrCode)

        viewModel.onIntent(OnboardingIntent.QrCodeScanned("http://example.org/invite/abc"))

        val state = viewModel.state.value
        assertEquals("typed", state.link)
        assertFalse(state.isScanning)
        assertEquals(JoinResult.InvalidLink(InvitationLinkError.InsecureHttp), state.error)
    }

    @Test
    fun scansAfterTheScannerClosedAreIgnored() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.ScanQrCode)
        viewModel.onIntent(OnboardingIntent.QrCodeScanned(link))

        viewModel.onIntent(OnboardingIntent.QrCodeScanned("not a link"))

        assertEquals(OnboardingUiState(link = link), viewModel.state.value)
    }

    @Test
    fun cancelClosesTheScanner() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.ScanQrCode)

        viewModel.onIntent(OnboardingIntent.CancelScan)

        assertEquals(OnboardingUiState(), viewModel.state.value)
    }

    @Test
    fun deniedCameraKeepsPastingAndIsExplainedUntilTheNextScan() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.ScanQrCode)

        viewModel.onIntent(OnboardingIntent.CameraPermissionDenied)

        assertEquals(OnboardingUiState(isCameraDenied = true), viewModel.state.value)
        viewModel.onIntent(OnboardingIntent.LinkChanged(link))
        assertEquals(link, viewModel.state.value.link)
        viewModel.onIntent(OnboardingIntent.ScanQrCode)
        assertFalse(viewModel.state.value.isCameraDenied)
    }

    @Test
    fun scannerDoesNotOpenWhileJoining() {
        val viewModel = viewModel { CompletableDeferred<JoinResult>().await() }
        viewModel.fillIn()
        viewModel.onIntent(OnboardingIntent.Join)

        viewModel.onIntent(OnboardingIntent.ScanQrCode)

        assertFalse(viewModel.state.value.isScanning)
    }

    @Test
    fun joinClosesTheScanner() {
        val viewModel = viewModel { CompletableDeferred<JoinResult>().await() }
        viewModel.fillIn()
        viewModel.onIntent(OnboardingIntent.ScanQrCode)

        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.onIntent(OnboardingIntent.QrCodeScanned("https://other.example.org/invite/xyz"))

        assertFalse(viewModel.state.value.isScanning)
        assertEquals(link, viewModel.state.value.link)
    }
}
