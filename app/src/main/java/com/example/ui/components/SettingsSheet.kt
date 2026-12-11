package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlayerProgress
import com.example.ui.theme.LocalPuzzleTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
  progress: PlayerProgress,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
  onDismiss: () -> Unit,
) {
  val theme = LocalPuzzleTheme.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = theme.surface,
    contentColor = theme.textPrimary,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.action_settings),
          style = MaterialTheme.typography.headlineMedium,
          color = theme.textPrimary,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("settings_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = theme.textSecondary,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceVariant.copy(alpha = 0.65f),
      ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = theme.accent,
              )
              Column {
                Text(
                  text = stringResource(R.string.action_sound),
                  style = MaterialTheme.typography.titleMedium,
                  color = theme.textPrimary,
                )
                Text(
                  text = "Керамические щелчки и аккорды",
                  style = MaterialTheme.typography.bodyMedium,
                  color = theme.textSecondary,
                )
              }
            }
            Switch(
              checked = progress.soundEnabled,
              onCheckedChange = { onToggleSound() },
              modifier = Modifier.testTag("settings_sound_switch"),
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Vibration,
                contentDescription = null,
                tint = theme.accent,
              )
              Column {
                Text(
                  text = stringResource(R.string.action_haptics),
                  style = MaterialTheme.typography.titleMedium,
                  color = theme.textPrimary,
                )
                Text(
                  text = "Тактильный отклик при каждом ходе",
                  style = MaterialTheme.typography.bodyMedium,
                  color = theme.textSecondary,
                )
              }
            }
            Switch(
              checked = progress.hapticsEnabled,
              onCheckedChange = { onToggleHaptics() },
              modifier = Modifier.testTag("settings_haptics_switch"),
            )
          }
        }
      }

      // Honest Manifesto Card with custom generated tabletop art
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = theme.surfaceVariant.copy(alpha = 0.55f),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(id = R.drawable.img_honest_manifesto_banner_1797017486583),
            contentDescription = stringResource(R.string.cd_manifesto_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(128.dp)
              .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
          )
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.manifesto_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = theme.textPrimary,
              )
            }
            Text(
              text = stringResource(R.string.manifesto_body),
              style = MaterialTheme.typography.bodyMedium,
              color = theme.textSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}
