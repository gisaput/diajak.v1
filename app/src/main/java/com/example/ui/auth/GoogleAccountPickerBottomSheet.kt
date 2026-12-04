package com.example.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CircleIconButton
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.components.PlusIcon
import com.example.ui.components.softRowClickable
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme
import com.example.ui.theme.FigtreeFontFamily

@Composable
fun GoogleAccountPickerBottomSheet(
  onDismiss: () -> Unit,
  onAccountSelected: (accountName: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val defaultAccountName = stringResource(R.string.account_picker_default_name)

  Column(
    modifier = modifier
      .widthIn(max = DiajakTheme.sizes.maxContentWidth)
      .fillMaxWidth()
      .clip(DiajakTheme.radius.bottomSheetShape)
      .background(DiajakTheme.colors.background)
      .pointerInput(Unit) { detectTapGestures { /* consume touches on sheet surface */ } }
      .navigationBarsPadding()
      .padding(bottom = DiajakTheme.spacing.xl)
      .testTag("google_account_picker_sheet"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = DiajakTheme.spacing.lg),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GoogleLogoIcon(size = 24.dp)

      Text(
        text = stringResource(R.string.account_picker_title),
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        color = DiajakTheme.colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )

      CircleIconButton(
        contentDescription = stringResource(R.string.cd_close_account_picker),
        onClick = onDismiss,
        backgroundColor = DiajakTheme.colors.surfaceSoft,
        modifier = Modifier.testTag("account_picker_close_button"),
      ) {
        CloseXIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = 20.dp,
        )
      }
    }

    Text(
      text = stringResource(R.string.account_picker_subtitle),
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 13.sp,
      lineHeight = 16.sp,
      color = DiajakTheme.colors.textSecondary,
      modifier = Modifier
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = 8.dp, bottom = 12.dp),
    )

    HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .softRowClickable(
          role = Role.Button,
          onClick = { onAccountSelected(defaultAccountName) },
        )
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal, vertical = 16.dp)
        .testTag("account_picker_primary_row"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.avatarMedium)
          .clip(CircleShape)
          .background(DiajakTheme.colors.accent),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = defaultAccountName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
          fontFamily = FigtreeFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          color = DiajakTheme.colors.onAccent,
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = defaultAccountName,
          fontFamily = FigtreeFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          lineHeight = 20.sp,
          color = DiajakTheme.colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.account_picker_default_email),
          fontFamily = FigtreeFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 13.sp,
          lineHeight = 16.sp,
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .softRowClickable(
          role = Role.Button,
          onClick = { onAccountSelected(defaultAccountName) },
        )
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal, vertical = 16.dp)
        .testTag("account_picker_other_row"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.avatarMedium)
          .clip(CircleShape)
          .background(DiajakTheme.colors.surfaceSoft),
        contentAlignment = Alignment.Center,
      ) {
        PlusIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = 20.dp,
        )
      }

      Text(
        text = stringResource(R.string.account_picker_other),
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = DiajakTheme.colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
