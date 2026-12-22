package io.github.vladimirizdinsky.nodestead.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import io.github.vladimirizdinsky.nodestead.core.ui.theme.Dimens
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme

/**
 * A text field with its [label] (12 sp medium) above the 52 dp input (8 dp radius) and, below it, [errorText] in the
 * error color or, without an error, [helperText].
 */
@Composable
fun NodesteadTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val isError = errorText != null
    val shape = RoundedCornerShape(Dimens.TextFieldRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val textColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    val supportColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    val cursorColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        errorContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = NodesteadTheme.colors.inputBorder,
        disabledBorderColor = MaterialTheme.colorScheme.outline,
        errorBorderColor = MaterialTheme.colorScheme.error,
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall)) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (isError) error(errorText.orEmpty()) },
            enabled = enabled,
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
            cursorBrush = SolidColor(cursorColor),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
        ) { innerTextField ->
            // The label is drawn inside the decoration so it is merged into the field's semantics: a screen reader
            // reads it together with the typed text, and tapping it focuses the field.
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = supportColor,
                )
                Box(Modifier.fillMaxWidth().heightIn(min = Dimens.TextFieldHeight), propagateMinConstraints = true) {
                    OutlinedTextFieldDefaults.DecorationBox(
                        value = value,
                        innerTextField = innerTextField,
                        enabled = enabled,
                        singleLine = singleLine,
                        visualTransformation = visualTransformation,
                        interactionSource = interactionSource,
                        isError = isError,
                        placeholder = placeholder?.let { { Text(it) } },
                        colors = colors,
                        contentPadding = PaddingValues(
                            horizontal = Dimens.SpacingLarge,
                            vertical = Dimens.SpacingMedium,
                        ),
                        container = {
                            OutlinedTextFieldDefaults.Container(
                                enabled = enabled,
                                isError = isError,
                                interactionSource = interactionSource,
                                colors = colors,
                                shape = shape,
                            )
                        },
                    )
                }
            }
        }
        (errorText ?: helperText)?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = supportColor,
            )
        }
    }
}

@Preview
@Composable
private fun NodesteadTextFieldPreview() {
    ThemePreview {
        NodesteadTextField("Alice", {}, "Name", Modifier.fillMaxWidth(), helperText = "Shown to other users")
        NodesteadTextField("", {}, "Name", Modifier.fillMaxWidth(), placeholder = "Your name")
        NodesteadTextField("", {}, "Name", Modifier.fillMaxWidth(), errorText = "Enter a name")
    }
}
