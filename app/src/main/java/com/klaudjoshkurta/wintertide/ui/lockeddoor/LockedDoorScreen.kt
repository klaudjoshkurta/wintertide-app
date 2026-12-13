package com.klaudjoshkurta.wintertide.ui.lockeddoor

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.TimeRemaining
import com.klaudjoshkurta.wintertide.ui.theme.ArchivoBlackFamily
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalButton
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay

/** Dialog content shown when a door is tapped before its date. Hosted in a dialog scene. */
@Composable
fun LockedDoorRoute(
    day: Int,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LockedDoorViewModel = hiltViewModel<LockedDoorViewModel, LockedDoorViewModel.Factory>(
        key = "locked_door_$day",
        creationCallback = { factory -> factory.create(day) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LockedDoorScreen(
        uiState = uiState,
        onDismiss = onDismiss,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
fun LockedDoorScreen(
    uiState: LockedDoorUiState,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brutal = LocalNeoBrutalColors.current
    val shape = RoundedCornerShape(14.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier
            .widthIn(min = 280.dp, max = 560.dp)
            .border(3.dp, brutal.ink, shape),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .neoBrutal(
                        backgroundColor = TinselYellow,
                        cornerRadius = 10.dp,
                        borderWidth = 2.5.dp,
                        shadowOffset = 3.dp,
                        borderColor = PitchInk,
                        shadowColor = PitchInk,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = PitchInk,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.door_locked_title).uppercaseForDisplay(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(
                    R.string.door_locked_message,
                    uiState.day,
                    uiState.timeRemaining?.let { formatTimeRemaining(it) }.orEmpty(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("locked_dialog_settings_button"),
                ) {
                    Text(
                        text = stringResource(R.string.door_open_settings).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                NeoBrutalButton(
                    onClick = onDismiss,
                    backgroundColor = HollyRed,
                    shadowOffset = 3.dp,
                    modifier = Modifier.testTag("locked_dialog_ok_button"),
                ) {
                    Text(
                        text = stringResource(R.string.door_locked_cta).uppercaseForDisplay(),
                        fontFamily = ArchivoBlackFamily,
                        fontSize = 12.sp,
                        color = PureSnow,
                    )
                }
            }
        }
    }
}

@Composable
private fun formatTimeRemaining(remaining: TimeRemaining): String = when {
    remaining.days > 0 -> stringResource(R.string.time_days_hours_short, remaining.days, remaining.hours)
    remaining.hours > 0 -> stringResource(R.string.time_hours_minutes_short, remaining.hours, remaining.minutes)
    else -> stringResource(R.string.time_minutes_short, remaining.minutes.coerceAtLeast(1))
}
