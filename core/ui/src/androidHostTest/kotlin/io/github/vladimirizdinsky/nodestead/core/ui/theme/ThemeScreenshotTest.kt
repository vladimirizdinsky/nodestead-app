package io.github.vladimirizdinsky.nodestead.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.screenshot.ScreenshotTest
import org.junit.Test

/**
 * The look of `core:ui`: the [NodesteadTheme] (Material roles and [NodesteadTheme.colors]) on the components the
 * screens use. Sample texts are test data only.
 */
class ThemeScreenshotTest : ScreenshotTest() {
    @Test
    fun components() = captureScreenshots("theme_components") {
        NodesteadTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Components()
            }
        }
    }
}

@Composable
private fun Components() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TopBarSample()
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Nadpis sekcie",
                style = MaterialTheme.typography.titleMedium,
                color = NodesteadTheme.colors.primaryText,
            )
            Text(
                "Text na pozadí obrazovky, ktorý sa zalomí do viacerých riadkov, aby bolo vidno jeho šírku.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Pokračovať") }
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = NodesteadTheme.colors.disabledButton,
                    disabledContentColor = NodesteadTheme.colors.onDisabledButton,
                ),
            ) { Text("Nedostupné") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {}) { Text("Zrušiť") }
                TextButton(onClick = {}) { Text("Viac") }
            }
            OutlinedTextField(
                value = "Obývačka – ohrievač",
                onValueChange = {},
                label = { Text("Názov") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = NodesteadTheme.colors.inputBorder),
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(NodesteadTheme.colors.avatarBackground, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text("J", color = MaterialTheme.colorScheme.onPrimaryContainer) }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ján Vzorový", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Správca",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = true, onClick = {}, label = { Text("Vybraté") })
                FilterChip(selected = false, onClick = {}, label = { Text("Nevybraté") })
                Checkbox(checked = true, onCheckedChange = {})
            }
            Text("Chyba: server neodpovedá", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun TopBarSample() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(NodesteadTheme.colors.topBar)
            .padding(16.dp),
    ) {
        Text("Nodestead", style = MaterialTheme.typography.titleLarge, color = NodesteadTheme.colors.onTopBar)
    }
}
