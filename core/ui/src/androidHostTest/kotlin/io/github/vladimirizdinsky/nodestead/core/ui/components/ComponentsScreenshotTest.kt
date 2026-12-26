package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.screenshot.SCREENSHOT_LARGE_FONT_SCALE
import io.github.vladimirizdinsky.nodestead.core.screenshot.ScreenshotTest
import io.github.vladimirizdinsky.nodestead.core.ui.resources.Res
import io.github.vladimirizdinsky.nodestead.core.ui.resources.ic_arrow_back
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import org.jetbrains.compose.resources.painterResource
import org.junit.Test

/**
 * Screenshots of the shared components of `core:ui`, grouped (buttons, text fields, layout, dialog). Sample texts are
 * Slovak test data with fictional names.
 */
class ComponentsScreenshotTest : ScreenshotTest() {
    @Test
    fun buttons() = captureScreenshots("components_buttons", heightDp = BUTTONS_HEIGHT_DP) { Buttons() }

    @Test
    fun buttonsWithLargeFont() = captureScreenshots(
        "components_buttons",
        heightDp = BUTTONS_HEIGHT_DP,
        fontScale = SCREENSHOT_LARGE_FONT_SCALE,
    ) { Buttons() }

    @Test
    fun textFields() = captureScreenshots("components_text_fields", heightDp = TEXT_FIELDS_HEIGHT_DP) { TextFields() }

    @Test
    fun textFieldsWithLargeFont() = captureScreenshots(
        "components_text_fields",
        heightDp = TEXT_FIELDS_LARGE_FONT_HEIGHT_DP,
        fontScale = SCREENSHOT_LARGE_FONT_SCALE,
    ) { TextFields() }

    @Test
    fun layout() = captureScreenshots("components_layout") { Layout() }

    @Test
    fun dialog() = captureScreenshots("components_dialog", withDialogs = true) {
        DialogBackground {
            ConfirmationDialog(
                title = "Odstrániť používateľa?",
                text = "Alica už nebude môcť ovládať zariadenia.",
                confirmText = "Odstrániť",
                dismissText = "Zrušiť",
                onConfirm = {},
                onDismiss = {},
                destructive = true,
            )
        }
    }

    /**
     * The buttons do not fit next to each other, so they are stacked (the confirming one on top). Robolectric lets the
     * dialog window grow to the full screen width (a device measures it at about 320 dp first), so the button texts
     * are long enough to stack even at that width, and the dialog is wider here than in the app.
     */
    @Test
    fun dialogWithStackedButtons() = captureScreenshots("components_dialog_stacked", withDialogs = true) {
        DialogBackground {
            ConfirmationDialog(
                title = "Prepnúť server?",
                text = "Odkaz patrí inému serveru, než ku ktorému je aplikácia pripojená.",
                confirmText = "Pripojiť sa k novému serveru",
                dismissText = "Ponechať aktuálny server",
                onConfirm = {},
                onDismiss = {},
            )
        }
    }
}

private const val BUTTONS_HEIGHT_DP = 1000
private const val TEXT_FIELDS_HEIGHT_DP = 520
private const val TEXT_FIELDS_LARGE_FONT_HEIGHT_DP = 720
private val AVATAR_LARGE_SIZE = 52.dp

@Composable
private fun Buttons() = Themed {
    val icon = painterResource(Res.drawable.ic_arrow_back)
    val modifier = Modifier.fillMaxWidth()
    Column(Modifier.padding(Dimens.SpacingLarge), verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        PrimaryButton("Pripojiť sa", {}, modifier)
        PrimaryButton("Pripojiť sa", {}, modifier, leadingIcon = icon)
        PrimaryButton("Pripája sa", {}, modifier, loading = true)
        PrimaryButton("Pripojiť sa", {}, modifier, enabled = false)
        TonalButton("Pridať používateľa", {}, modifier)
        TonalButton("Späť", {}, modifier, leadingIcon = icon)
        TonalButton("Ukladá sa", {}, modifier, loading = true)
        TonalButton("Pridať používateľa", {}, modifier, enabled = false)
        NodesteadOutlinedButton("Zrušiť", {}, modifier)
        NodesteadOutlinedButton("Späť", {}, modifier, leadingIcon = icon)
        NodesteadOutlinedButton("Odhlasuje sa", {}, modifier, loading = true)
        NodesteadOutlinedButton("Zrušiť", {}, modifier, enabled = false)
        NodesteadOutlinedButton("Odhlásiť sa", {}, modifier, destructive = true)
        NodesteadOutlinedButton("Odhlásiť sa", {}, modifier, destructive = true, leadingIcon = icon)
        NodesteadOutlinedButton("Vložiť odkaz", {}, size = ButtonSize.Small)
        NodesteadOutlinedButton("Vložiť odkaz", {}, modifier, size = ButtonSize.Small, leadingIcon = icon)
    }
}

@Composable
private fun TextFields() = Themed {
    val modifier = Modifier.fillMaxWidth()
    Column(Modifier.padding(Dimens.SpacingLarge), verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)) {
        NodesteadTextField("", {}, "Meno", modifier, placeholder = "Vaše meno")
        NodesteadTextField("Alica", {}, "Meno", modifier)
        NodesteadTextField(
            "Kúrenie v obývačke",
            {},
            "Názov zariadenia",
            modifier,
            helperText = "Zobrazí sa všetkým používateľom",
        )
        NodesteadTextField("", {}, "Meno", modifier, placeholder = "Vaše meno", errorText = "Zadajte meno")
        NodesteadTextField("https://server.example", {}, "Adresa servera", modifier, enabled = false)
    }
}

@Composable
private fun Layout() = Themed {
    Column(Modifier.fillMaxSize()) {
        // both variants of the top bar, with and without back, separated by a small gap
        NodesteadTopBar(title = "Kúrenie v obývačke", onBack = {})
        Spacer(Modifier.height(Dimens.SpacingSmall))
        NodesteadTopBar(title = "Domácnosť")
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.SpacingLarge),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium),
        ) {
            SectionTitle("Používatelia")
            NodesteadCard(Modifier.fillMaxWidth()) {
                UserRow("Alica", "Správca")
                UserRow("boris", "Používateľ")
            }
            SectionTitle("Avatar")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar("Alica")
                Spacer(Modifier.width(Dimens.SpacingMedium))
                Avatar("Cyril", size = AVATAR_LARGE_SIZE)
            }
        }
        BottomActionArea {
            PrimaryButton("Pridať používateľa", {}, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun UserRow(name: String, role: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(Dimens.SpacingLarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(name)
        Column(Modifier.padding(start = Dimens.SpacingMedium)) {
            Text(name, style = MaterialTheme.typography.bodyLarge)
            Text(role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A screen behind an open [dialog]. */
@Composable
private fun DialogBackground(dialog: @Composable () -> Unit) = Themed {
    Column(Modifier.fillMaxSize()) {
        NodesteadTopBar(title = "Používatelia", onBack = {})
        Column(
            modifier = Modifier.padding(Dimens.SpacingLarge),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium),
        ) {
            SectionTitle("Používatelia")
            NodesteadCard(Modifier.fillMaxWidth()) { UserRow("Alica", "Používateľ") }
        }
    }
    dialog()
}

/** The theme and the background the app shell gives every screen (`Scaffold`). */
@Composable
private fun Themed(content: @Composable () -> Unit) {
    NodesteadTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}
