package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.CheckInvitationLinkUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.IsLocalServerUseCaseImpl
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinServerUseCase
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.ObserveOpenedInvitationsUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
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
    private val localLink = "http://192.168.1.20:8080/invite/abc"
    private val calls = mutableListOf<Pair<String, String>>()

    /** Invitations opened from outside (deep links), as [ObserveOpenedInvitationsUseCase] would deliver them. */
    private val opened = Channel<String>(Channel.UNLIMITED)

    /** The current session, as [ObserveSessionUseCase] would report it; a join replaces it like the session store. */
    private val sessions = MutableStateFlow<Session?>(null)
    private val session = Session(
        serverUrl = "http://server.test",
        token = "old-token",
        user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
    )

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
        IsLocalServerUseCaseImpl(),
        ObserveOpenedInvitationsUseCase { opened.receiveAsFlow() },
        ObserveSessionUseCase { sessions },
    )

    private fun OnboardingViewModel.fillIn(name: String = "Alex", link: String = this@OnboardingViewModelTest.link) {
        onIntent(OnboardingIntent.LinkChanged(link))
        onIntent(OnboardingIntent.NameChanged(name))
    }

    private fun TestScope.effectsOf(viewModel: OnboardingViewModel): List<OnboardingEffect> {
        val effects = mutableListOf<OnboardingEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        return effects
    }

    private fun OnboardingViewModel.accessResult(access: LocalNetworkAccess) =
        onIntent(OnboardingIntent.LocalNetworkAccessResult(access))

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
    fun firstJoinClearsTheFormWithoutEffect() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = mutableListOf<OnboardingEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(listOf(link to "Alex"), calls)
        assertEquals(OnboardingUiState(), viewModel.state.value)
        // the saved session switches the app; a buffered Joined would end a later replacement
        assertTrue(effects.isEmpty())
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
    fun scannedLinkIsNotSentAndFocusesTheName() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = effectsOf(viewModel)
        viewModel.onIntent(OnboardingIntent.NameChanged("Alex"))
        viewModel.onIntent(OnboardingIntent.ScanQrCode)

        viewModel.onIntent(OnboardingIntent.QrCodeScanned(link))

        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
        assertTrue(calls.isEmpty())
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.FocusName), effects)
    }

    @Test
    fun scannedOtherTextAndLateScansDoNotFocusTheName() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = effectsOf(viewModel)
        viewModel.onIntent(OnboardingIntent.ScanQrCode)
        viewModel.onIntent(OnboardingIntent.QrCodeScanned("not a link"))
        // the scanner is closed now: a code reported again is ignored
        viewModel.onIntent(OnboardingIntent.QrCodeScanned(link))

        assertTrue(effects.isEmpty())
        assertEquals("", viewModel.state.value.link)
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

    @Test
    fun openedInvitationFillsInTheLink() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.onIntent(OnboardingIntent.NameChanged("Alex"))

        opened.trySend(link)

        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
    }

    @Test
    fun invitationOpenedBeforeTheScreenIsFilledIn() {
        opened.trySend(link)

        val viewModel = viewModel { JoinResult.Joined }

        assertEquals(link, viewModel.state.value.link)
    }

    @Test
    fun openedInvitationReplacesTheLinkAndClearsTheError() {
        val viewModel = viewModel { JoinResult.InvitationExpired }
        viewModel.fillIn()
        viewModel.onIntent(OnboardingIntent.Join)

        opened.trySend("https://other.example.org/invite/xyz")

        assertEquals(
            OnboardingUiState(link = "https://other.example.org/invite/xyz", name = "Alex"),
            viewModel.state.value,
        )
    }

    @Test
    fun cancelIsOfferedRightAwayWithSession() {
        sessions.value = session

        assertTrue(viewModel { JoinResult.Joined }.state.value.canCancel)
    }

    @Test
    fun cancelIsOfferedOnlyWithSession() {
        val viewModel = viewModel { JoinResult.Joined }
        assertFalse(viewModel.state.value.canCancel)

        sessions.value = session

        assertTrue(viewModel.state.value.canCancel)
    }

    @Test
    fun cancelWithoutSessionDoesNothing() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = mutableListOf<OnboardingEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Cancel)

        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun cancelKeepsTheOldSessionAndClearsTheForm() = runTest {
        sessions.value = session
        val viewModel = viewModel { JoinResult.Joined }
        opened.trySend(link)
        viewModel.onIntent(OnboardingIntent.NameChanged("Alex"))

        viewModel.onIntent(OnboardingIntent.Cancel)

        assertTrue(calls.isEmpty())
        assertEquals(session, sessions.value)
        assertEquals(OnboardingUiState(canCancel = true), viewModel.state.value)
        assertEquals(OnboardingEffect.Cancelled, viewModel.effects.first())
    }

    @Test
    fun joinWithSessionReplacesIt() = runTest {
        sessions.value = session
        val joined = session.copy(serverUrl = "https://home.example.org", token = "new-token")
        val viewModel = viewModel {
            sessions.value = joined
            JoinResult.Joined
        }
        opened.trySend(link)
        viewModel.onIntent(OnboardingIntent.NameChanged("Alex"))

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(listOf(link to "Alex"), calls)
        assertEquals(joined, sessions.value)
        assertEquals(OnboardingUiState(canCancel = true), viewModel.state.value)
        assertEquals(OnboardingEffect.Joined, viewModel.effects.first())
    }

    @Test
    fun cancelIsIgnoredWhileJoining() {
        sessions.value = session
        val answer = CompletableDeferred<JoinResult>()
        val viewModel = viewModel { answer.await() }
        viewModel.fillIn()
        viewModel.onIntent(OnboardingIntent.Join)

        viewModel.onIntent(OnboardingIntent.Cancel)

        assertTrue(viewModel.state.value.isJoining)
        assertEquals(link, viewModel.state.value.link)
    }

    @Test
    fun localServerRequestsLocalNetworkAccessBeforeJoining() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = effectsOf(viewModel)
        viewModel.fillIn(link = localLink)

        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.CheckLocalNetworkAccess), effects)
        assertTrue(calls.isEmpty())
        assertEquals(LocalNetworkAccessStatus.Requesting, viewModel.state.value.localNetworkAccess)
        assertFalse(viewModel.state.value.canJoin)
    }

    @Test
    fun grantedLocalNetworkAccessJoins() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)

        viewModel.accessResult(LocalNetworkAccess.Granted)
        viewModel.accessResult(LocalNetworkAccess.Granted)

        assertEquals(listOf(localLink to "Alex"), calls)
        assertEquals(OnboardingUiState(), viewModel.state.value)
    }

    @Test
    fun deniedLocalNetworkAccessIsExplainedAndKeepsTheForm() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = effectsOf(viewModel)
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)

        viewModel.accessResult(LocalNetworkAccess.Denied)

        assertTrue(calls.isEmpty())
        assertEquals(
            OnboardingUiState(link = localLink, name = "Alex", localNetworkAccess = LocalNetworkAccessStatus.Denied),
            viewModel.state.value,
        )
        // "Allow access" asks again; opening the settings is only for a permanent denial
        viewModel.onIntent(OnboardingIntent.OpenLocalNetworkSettings)
        viewModel.onIntent(OnboardingIntent.Join)
        assertEquals(List(2) { OnboardingEffect.CheckLocalNetworkAccess }, effects)
        assertEquals(LocalNetworkAccessStatus.Requesting, viewModel.state.value.localNetworkAccess)
    }

    @Test
    fun permanentlyDeniedLocalNetworkAccessOpensTheSettings() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = effectsOf(viewModel)
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)

        viewModel.accessResult(LocalNetworkAccess.PermanentlyDenied)
        viewModel.onIntent(OnboardingIntent.OpenLocalNetworkSettings)

        assertTrue(calls.isEmpty())
        assertEquals(
            OnboardingUiState(
                link = localLink,
                name = "Alex",
                localNetworkAccess = LocalNetworkAccessStatus.PermanentlyDenied,
            ),
            viewModel.state.value,
        )
        assertEquals(
            listOf(OnboardingEffect.CheckLocalNetworkAccess, OnboardingEffect.OpenLocalNetworkSettings),
            effects,
        )
    }

    @Test
    fun accessGrantedInTheSettingsContinuesTheJoin() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.accessResult(LocalNetworkAccess.PermanentlyDenied)

        // the route reports it on ON_RESUME after returning from the settings
        viewModel.accessResult(LocalNetworkAccess.Granted)

        assertEquals(listOf(localLink to "Alex"), calls)
    }

    @Test
    fun editingTheFormDropsTheWaitingJoin() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.accessResult(LocalNetworkAccess.Denied)

        viewModel.onIntent(OnboardingIntent.NameChanged("Sam"))
        viewModel.accessResult(LocalNetworkAccess.Granted)

        assertTrue(calls.isEmpty())
        assertEquals(LocalNetworkAccessStatus.None, viewModel.state.value.localNetworkAccess)
    }

    @Test
    fun accessResultWithoutJoinIsIgnored() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn(link = localLink)

        viewModel.accessResult(LocalNetworkAccess.Granted)
        viewModel.accessResult(LocalNetworkAccess.Denied)

        assertTrue(calls.isEmpty())
        assertEquals(OnboardingUiState(link = localLink, name = "Alex"), viewModel.state.value)
    }

    @Test
    fun publicHttpsServerJoinsWithoutLocalNetworkAccess() = runTest {
        val viewModel = viewModel { JoinResult.Joined }
        val effects = effectsOf(viewModel)
        viewModel.fillIn()

        viewModel.onIntent(OnboardingIntent.Join)

        assertEquals(listOf(link to "Alex"), calls)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun scannedLinkDropsTheWaitingJoin() {
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)
        viewModel.accessResult(LocalNetworkAccess.Denied)

        viewModel.onIntent(OnboardingIntent.ScanQrCode)
        viewModel.onIntent(OnboardingIntent.QrCodeScanned(link))
        viewModel.accessResult(LocalNetworkAccess.Granted)

        assertTrue(calls.isEmpty())
        assertEquals(OnboardingUiState(link = link, name = "Alex"), viewModel.state.value)
    }

    @Test
    fun accessGrantedAfterCancelDoesNotJoin() {
        sessions.value = session
        val viewModel = viewModel { JoinResult.Joined }
        viewModel.fillIn(link = localLink)
        viewModel.onIntent(OnboardingIntent.Join)

        viewModel.onIntent(OnboardingIntent.Cancel)
        viewModel.accessResult(LocalNetworkAccess.Granted)

        assertTrue(calls.isEmpty())
        assertEquals(OnboardingUiState(canCancel = true), viewModel.state.value)
    }
}
