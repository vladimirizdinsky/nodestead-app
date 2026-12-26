package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.unit.sp
import io.github.vladimirizdinsky.nodestead.core.ui.components.ButtonSize
import io.github.vladimirizdinsky.nodestead.core.ui.components.LightStatusBarIcons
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

private val HEADER_HEIGHT = 64.dp
private val HEADER_PADDING = 4.dp
private val TITLE_SIZE = 22.sp
private val CONTENT_SIDE_PADDING = 24.dp
private val CONTENT_BOTTOM_PADDING = 40.dp
private val CONTENT_SPACING = 28.dp
private val FRAME_SIZE = 260.dp
private val FRAME_CORNER_LENGTH = 48.dp
private val FRAME_CORNER_RADIUS = 16.dp
private val FRAME_STROKE = 5.dp
private val FRAME_INSET = 4.dp
private val CAMERA_PADDING = 10.dp
private val CAMERA_RADIUS = 10.dp
private val HINT_MAX_WIDTH = 280.dp
private val BUTTON_SIDE_PADDING = 16.dp
private val BUTTON_BOTTOM_PADDING = 24.dp
private const val QUARTER_TURN = 90f
private const val HALF_TURN = 180f

/**
 * The full-screen QR scanner: always dark (the dark Nodestead theme in both app themes, with light status bar icons),
 * a close button with the title, the camera inside a corner frame with a hint centered in the free space and "Paste
 * the link instead" at the bottom. The background fills the whole window, the content stays inside the system bars
 * and scrolls when it does not fit. Closing it in either way sends [OnboardingIntent.CancelScan]; a scan sends
 * [OnboardingIntent.QrCodeScanned].
 */
@Composable
internal fun QrScannerScreen(onIntent: (OnboardingIntent) -> Unit, modifier: Modifier = Modifier) {
    LightStatusBarIcons()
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
            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        // at least the visible height, so the frame can be centered and the button sit at the bottom
                        .heightIn(min = maxHeight),
                ) {
                    ScannerHeader(onIntent)
                    // the spacers share the free space and shrink to nothing when the content does not fit, so the
                    // column grows and scrolls instead of squeezing the frame
                    Spacer(Modifier.weight(1f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = CONTENT_SIDE_PADDING,
                                end = CONTENT_SIDE_PADDING,
                                bottom = CONTENT_BOTTOM_PADDING,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(CONTENT_SPACING),
                    ) {
                        Box(Modifier.size(FRAME_SIZE), contentAlignment = Alignment.Center) {
                            val cameraShape = RoundedCornerShape(CAMERA_RADIUS)
                            Box(Modifier.fillMaxSize().padding(CAMERA_PADDING).clip(cameraShape)) {
                                camera()
                            }
                            CornerFrame(MaterialTheme.colorScheme.onSurface, Modifier.fillMaxSize())
                        }
                        Text(
                            stringResource(Res.string.onboarding_scanner_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = HINT_MAX_WIDTH),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    NodesteadOutlinedButton(
                        text = stringResource(Res.string.onboarding_scanner_paste),
                        onClick = { onIntent(OnboardingIntent.CancelScan) },
                        size = ButtonSize.Small,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        borderColor = NodesteadTheme.colors.inputBorder,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(
                                start = BUTTON_SIDE_PADDING,
                                end = BUTTON_SIDE_PADDING,
                                bottom = BUTTON_BOTTOM_PADDING,
                            ),
                    )
                }
            }
        }
    }
}

/** The close button and the title. */
@Composable
private fun ScannerHeader(onIntent: (OnboardingIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(HEADER_HEIGHT).padding(horizontal = HEADER_PADDING),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HEADER_PADDING),
    ) {
        IconButton(onClick = { onIntent(OnboardingIntent.CancelScan) }) {
            Icon(
                painterResource(Res.drawable.ic_close),
                contentDescription = stringResource(Res.string.onboarding_scanner_close),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            stringResource(Res.string.onboarding_scanner_title),
            style = MaterialTheme.typography.titleLarge,
            fontSize = TITLE_SIZE,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** Four corner brackets with rounded corners around the camera. */
@Composable
private fun CornerFrame(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = FRAME_STROKE.toPx()
        val inset = FRAME_INSET.toPx()
        // from the corner of the stroke's center line to the end of a bracket
        val length = FRAME_CORNER_LENGTH.toPx() - inset
        val radius = FRAME_CORNER_RADIUS.toPx()
        val left = inset
        val top = inset
        val right = size.width - inset
        val bottom = size.height - inset
        // corner point and the directions from it along the two edges
        val corners = listOf(
            Triple(Offset(left, top), 1f, 1f),
            Triple(Offset(right, top), -1f, 1f),
            Triple(Offset(right, bottom), -1f, -1f),
            Triple(Offset(left, bottom), 1f, -1f),
        )
        corners.forEach { (corner, dx, dy) ->
            val path = Path().apply {
                moveTo(corner.x, corner.y + dy * length)
                lineTo(corner.x, corner.y + dy * radius)
                arcTo(
                    rect = Rect(Offset(corner.x + dx * radius, corner.y + dy * radius), radius),
                    startAngleDegrees = if (dx > 0) HALF_TURN else 0f,
                    sweepAngleDegrees = if (dx * dy > 0) QUARTER_TURN else -QUARTER_TURN,
                    forceMoveTo = false,
                )
                lineTo(corner.x + dx * length, corner.y)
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
