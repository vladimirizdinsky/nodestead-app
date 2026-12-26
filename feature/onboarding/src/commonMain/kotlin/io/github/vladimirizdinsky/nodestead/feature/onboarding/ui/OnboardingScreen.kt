package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vladimirizdinsky.nodestead.core.ui.components.ButtonSize
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadCard
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadOutlinedButton
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadTextField
import io.github.vladimirizdinsky.nodestead.core.ui.components.PrimaryButton
import io.github.vladimirizdinsky.nodestead.core.ui.components.TonalButton
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.MAX_NAME_LENGTH
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.ic_home
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.ic_qr_code_scanner
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_camera_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_cancel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_divider
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_join
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_joining
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_link_helper
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_link_label
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_link_placeholder
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_allow
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_open_settings
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_permanently_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_title
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_name_helper
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_name_label
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_name_placeholder
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scan_hint
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scan_qr
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_subtitle
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SIDE_PADDING = 16.dp
private val VERTICAL_PADDING = 24.dp
private val SECTION_SPACING = 20.dp
private val FIELD_SPACING = 16.dp
private val HEADER_TOP_PADDING = 16.dp
private val HEADER_SPACING = 12.dp
private val LOGO_SIZE = 72.dp
private val LOGO_RADIUS = 24.dp
private val LOGO_ICON_SIZE = 40.dp
private val TITLE_SIZE = 28.sp
private val SCAN_CARD_TOP_PADDING = 20.dp
private val SCAN_CARD_PADDING = 16.dp
private val SCAN_CARD_SPACING = 14.dp
private val SCAN_BUTTON_MIN_HEIGHT = 56.dp
private val TEXT_SIDE_PADDING = 4.dp
private val DIVIDER_SPACING = 12.dp
private val NOTICE_RADIUS = 16.dp
private val NOTICE_PADDING = 16.dp
private val NOTICE_SPACING = 12.dp
private val NOTICE_TEXT_SPACING = 4.dp
private val NOTICE_TITLE_SIZE = 16.sp
private val NOTICE_TEXT_SIZE = 14.sp

/**
 * Onboarding: a QR code scan or a pasted link → name → "Connect". Renders only [state] and sends [OnboardingIntent]s;
 * while scanning, the full-screen [QrScannerScreen] replaces the form. [modifier] fills the whole window: the form
 * applies the system bar insets itself and scrolls above the on-screen keyboard, so every element stays reachable.
 * [nameFocusRequester] lets the route focus the name field after a scan.
 */
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
    nameFocusRequester: FocusRequester = remember { FocusRequester() },
) {
    if (state.isScanning) {
        QrScannerScreen(onIntent, modifier)
        return
    }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // the insets the app's Scaffold gives the other screens; consumed, so imePadding adds only the rest
                .windowInsetsPadding(ScaffoldDefaults.contentWindowInsets)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SIDE_PADDING, vertical = VERTICAL_PADDING),
            verticalArrangement = Arrangement.spacedBy(SECTION_SPACING),
        ) {
            Header()
            ScanCard(state, onIntent)
            OrDivider()
            Column(verticalArrangement = Arrangement.spacedBy(FIELD_SPACING)) {
                Fields(state, onIntent, nameFocusRequester)
            }
        }
    }
}

/** Link and name fields, the local network notice, "Connect" and, when a session is being replaced, "Cancel". */
@Composable
private fun ColumnScope.Fields(
    state: OnboardingUiState,
    onIntent: (OnboardingIntent) -> Unit,
    nameFocusRequester: FocusRequester,
) {
    val error = state.error
    val errorMessage = error?.let(::joinErrorText)?.let { text ->
        if (error == JoinResult.InvalidName) stringResource(text, MAX_NAME_LENGTH) else stringResource(text)
    }
    val errorField = error?.let(::joinErrorField)
    val keyboard = LocalSoftwareKeyboardController.current
    val onNameDone = {
        keyboard?.hide()
        nameDoneIntent(state)?.let(onIntent)
    }
    val waiting = state.isJoining || state.localNetworkAccess == LocalNetworkAccessStatus.Requesting
    NodesteadTextField(
        value = state.link,
        onValueChange = { onIntent(OnboardingIntent.LinkChanged(it)) },
        label = stringResource(Res.string.onboarding_link_label),
        placeholder = stringResource(Res.string.onboarding_link_placeholder),
        helperText = stringResource(Res.string.onboarding_link_helper),
        errorText = errorMessage?.takeIf { errorField == JoinErrorField.Link },
        enabled = !state.isJoining,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
    NodesteadTextField(
        value = state.name,
        onValueChange = { onIntent(OnboardingIntent.NameChanged(it)) },
        label = stringResource(Res.string.onboarding_name_label),
        placeholder = stringResource(Res.string.onboarding_name_placeholder),
        helperText = stringResource(Res.string.onboarding_name_helper),
        errorText = errorMessage?.takeIf { errorField == JoinErrorField.Name },
        enabled = !state.isJoining,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onNameDone() }),
        modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester),
    )
    LocalNetworkAccessCard(state.localNetworkAccess, onIntent)
    TonalButton(
        text = stringResource(if (waiting) Res.string.onboarding_joining else Res.string.onboarding_join),
        onClick = { onIntent(OnboardingIntent.Join) },
        enabled = state.canJoin || waiting,
        loading = waiting,
        modifier = Modifier.fillMaxWidth(),
    )
    if (state.canCancel) {
        TextButton(
            onClick = { onIntent(OnboardingIntent.Cancel) },
            enabled = !state.isJoining,
            colors = ButtonDefaults.textButtonColors(contentColor = NodesteadTheme.colors.primaryText),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(stringResource(Res.string.onboarding_cancel))
        }
    }
}

/** What "Done" in the name field sends besides hiding the keyboard: "Join" when the form can be sent. */
internal fun nameDoneIntent(state: OnboardingUiState): OnboardingIntent? =
    OnboardingIntent.Join.takeIf { state.canJoin }

/** House icon, app name and subtitle. */
@Composable
private fun Header() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = HEADER_TOP_PADDING),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HEADER_SPACING),
    ) {
        Box(
            modifier = Modifier
                .size(LOGO_SIZE)
                .clip(RoundedCornerShape(LOGO_RADIUS))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(Res.drawable.ic_home),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(LOGO_ICON_SIZE),
            )
        }
        Text(
            stringResource(Res.string.onboarding_title),
            style = MaterialTheme.typography.headlineMedium,
            fontSize = TITLE_SIZE,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(Res.string.onboarding_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** "Scan QR code" with the hint where the admin finds the code; explains a denied camera permission. */
@Composable
private fun ScanCard(state: OnboardingUiState, onIntent: (OnboardingIntent) -> Unit) {
    NodesteadCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(
                start = SCAN_CARD_PADDING,
                top = SCAN_CARD_TOP_PADDING,
                end = SCAN_CARD_PADDING,
                bottom = SCAN_CARD_PADDING,
            ),
            verticalArrangement = Arrangement.spacedBy(SCAN_CARD_SPACING),
        ) {
            PrimaryButton(
                text = stringResource(Res.string.onboarding_scan_qr),
                onClick = { onIntent(OnboardingIntent.ScanQrCode) },
                enabled = !state.isJoining,
                leadingIcon = painterResource(Res.drawable.ic_qr_code_scanner),
                // a minimum only, so a second line with a large font is not cut off
                modifier = Modifier.fillMaxWidth().heightIn(min = SCAN_BUTTON_MIN_HEIGHT),
            )
            Text(
                stringResource(Res.string.onboarding_scan_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(horizontal = TEXT_SIDE_PADDING),
            )
            if (state.isCameraDenied) {
                Text(
                    stringResource(Res.string.onboarding_camera_denied),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = TEXT_SIDE_PADDING),
                )
            }
        }
    }
}

/** A divider with "or paste the link" in the middle. */
@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier.padding(horizontal = TEXT_SIDE_PADDING),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DIVIDER_SPACING),
    ) {
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
        Text(
            stringResource(Res.string.onboarding_divider),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
    }
}

/**
 * Explains a denied local network access: "Allow access" asks again (a new join), after a permanent denial the button
 * opens the app's system settings.
 */
@Composable
private fun LocalNetworkAccessCard(status: LocalNetworkAccessStatus, onIntent: (OnboardingIntent) -> Unit) {
    val permanently = when (status) {
        LocalNetworkAccessStatus.Denied -> false
        LocalNetworkAccessStatus.PermanentlyDenied -> true
        LocalNetworkAccessStatus.None, LocalNetworkAccessStatus.Requesting -> return
    }
    val textColor = MaterialTheme.colorScheme.onErrorContainer
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NOTICE_RADIUS))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(NOTICE_PADDING),
        verticalArrangement = Arrangement.spacedBy(NOTICE_SPACING),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(NOTICE_TEXT_SPACING)) {
            LocalNetworkAccessTexts(permanently, textColor)
        }
        NodesteadOutlinedButton(
            text = stringResource(
                if (permanently) {
                    Res.string.onboarding_local_network_open_settings
                } else {
                    Res.string.onboarding_local_network_allow
                },
            ),
            onClick = {
                onIntent(if (permanently) OnboardingIntent.OpenLocalNetworkSettings else OnboardingIntent.Join)
            },
            size = ButtonSize.Small,
            contentColor = textColor,
            borderColor = textColor,
        )
    }
}

/** Title and text of the local network notice. */
@Composable
private fun LocalNetworkAccessTexts(permanently: Boolean, textColor: Color) {
    Text(
        stringResource(Res.string.onboarding_local_network_title),
        style = MaterialTheme.typography.titleMedium,
        fontSize = NOTICE_TITLE_SIZE,
        fontWeight = FontWeight.Medium,
        color = textColor,
        modifier = Modifier.semantics { heading() },
    )
    Text(
        stringResource(
            if (permanently) {
                Res.string.onboarding_local_network_permanently_denied
            } else {
                Res.string.onboarding_local_network_denied
            },
        ),
        style = MaterialTheme.typography.bodyMedium,
        fontSize = NOTICE_TEXT_SIZE,
        color = textColor,
    )
}
