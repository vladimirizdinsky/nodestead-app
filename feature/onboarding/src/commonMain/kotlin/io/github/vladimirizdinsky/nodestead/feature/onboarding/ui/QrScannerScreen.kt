package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadOutlinedButton
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.ic_close
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scanner_close
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scanner_hint
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scanner_paste
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scanner_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val FRAME_SIZE = 260.dp
private val FRAME_CORNER_LENGTH = 40.dp
private val FRAME_STROKE = 4.dp
private val FRAME_INSET = 2.dp
private val CAMERA_RADIUS = 16.dp

/**
 * The full-screen QR scanner: always dark (the dark Nodestead theme in both app themes), a close button with the
 * title, the camera inside a corner frame, a hint and "Paste the link instead". Closing it in either way sends
 * [OnboardingIntent.CancelScan]; a scan sends [OnboardingIntent.QrCodeScanned].
 */
@Composable
internal fun QrScannerScreen(onIntent: (OnboardingIntent) -> Unit, modifier: Modifier = Modifier) {
    QrScannerLayout(onIntent, modifier) {
        QrScanner(
            onScanned = { onIntent(OnboardingIntent.QrCodeScanned(it)) },
            onPermissionDenied = { onIntent(OnboardingIntent.CameraPermissionDenied) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun QrScannerLayout(
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
    camera: @Composable () -> Unit,
) {
    NodesteadTheme(darkTheme = true) {
        Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { onIntent(OnboardingIntent.CancelScan) }) {
                        Icon(
                            painterResource(Res.drawable.ic_close),
                            contentDescription = stringResource(Res.string.onboarding_scanner_close),
                        )
                    }
                    Text(
                        stringResource(Res.string.onboarding_scanner_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    val frameColor = MaterialTheme.colorScheme.onSurface
                    Box(Modifier.size(FRAME_SIZE), contentAlignment = Alignment.Center) {
                        Box(Modifier.fillMaxSize().padding(FRAME_STROKE * 2).clip(RoundedCornerShape(CAMERA_RADIUS))) {
                            camera()
                        }
                        CornerFrame(frameColor, Modifier.fillMaxSize())
                    }
                    Text(
                        stringResource(Res.string.onboarding_scanner_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    NodesteadOutlinedButton(
                        text = stringResource(Res.string.onboarding_scanner_paste),
                        onClick = { onIntent(OnboardingIntent.CancelScan) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** Four rounded corner brackets around the camera. */
@Composable
private fun CornerFrame(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = FRAME_STROKE.toPx()
        val inset = FRAME_INSET.toPx() + stroke / 2
        val length = FRAME_CORNER_LENGTH.toPx()
        val left = inset
        val top = inset
        val right = size.width - inset
        val bottom = size.height - inset
        val corners = listOf(
            listOf(Offset(left, top + length), Offset(left, top), Offset(left + length, top)),
            listOf(Offset(right - length, top), Offset(right, top), Offset(right, top + length)),
            listOf(Offset(right, bottom - length), Offset(right, bottom), Offset(right - length, bottom)),
            listOf(Offset(left + length, bottom), Offset(left, bottom), Offset(left, bottom - length)),
        )
        corners.forEach { (start, corner, end) ->
            val path = Path().apply {
                moveTo(start.x, start.y)
                lineTo(corner.x, corner.y)
                lineTo(end.x, end.y)
            }
            drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Preview
@Composable
private fun QrScannerScreenPreview() {
    QrScannerLayout(onIntent = {}) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {}
    }
}
