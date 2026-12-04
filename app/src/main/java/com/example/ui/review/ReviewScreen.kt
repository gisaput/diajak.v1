package com.example.ui.review

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme
import com.example.ui.theme.FigtreeFontFamily
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ReviewScreen(
  eventId: String,
  onCloseClick: () -> Unit,
  modifier: Modifier = Modifier,
  initialParticipantName: String = "Anggy",
  initialParticipantPhone: String = "0812 3456 7890",
  initialQuantity: Int = 1,
  onNextClick: (participantName: String, participantPhone: String, quantity: Int) -> Unit = { _, _, _ -> },
) {
  val detail = remember(eventId) {
    DetailSampleRepository.getDetailForEvent(
      rawEventId = eventId,
      favoriteIds = emptySet(),
    )
  }
  val event = detail.event
  val photoRes = remember(event.artwork) {
    DetailSampleRepository.drawableForArtwork(event.artwork)
  }

  var participantName by rememberSaveable(eventId) { mutableStateOf(initialParticipantName) }
  var participantPhone by rememberSaveable(eventId) { mutableStateOf(initialParticipantPhone) }
  var quantity by rememberSaveable(eventId) { mutableIntStateOf(initialQuantity) }

  var showEditDialog by remember { mutableStateOf(false) }
  var showNextConfirmation by remember { mutableStateOf(false) }

  val maxQuantity = 6
  val totalAmount = event.priceAmount * quantity
  val totalPriceLabel = remember(totalAmount) {
    if (totalAmount == 0) {
      "Gratis"
    } else {
      val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
      "Rp ${formatter.format(totalAmount)}"
    }
  }

  BackHandler(onBack = onCloseClick)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      ReviewStickyTopBar(onCloseClick = onCloseClick)
    },
    bottomBar = {
      ReviewBottomActionBar(
        onNextClick = {
          onNextClick(participantName, participantPhone, quantity)
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(DiajakTheme.colors.background)
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .testTag("review_scroll_content"),
      ) {
        // Single flat white summary card with 1dp border & 24dp corner radius
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(DiajakTheme.radius.largeCardShape)
            .background(DiajakTheme.colors.background)
            .border(
              width = 1.dp,
              color = DiajakTheme.colors.border,
              shape = DiajakTheme.radius.largeCardShape,
            )
            .padding(DiajakTheme.spacing.md)
            .testTag("review_summary_card"),
        ) {
          // Section 1: Event Summary
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = DiajakTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Image(
              painter = painterResource(id = photoRes),
              contentDescription = event.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(116.dp)
                .clip(DiajakTheme.radius.homeCardMediaShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = event.title,
                style = DiajakTheme.typography.eventTitleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                LocationPinOutlineIcon(
                  tint = DiajakTheme.colors.textSecondary,
                  size = 14.dp,
                )
                Spacer(modifier = Modifier.width(DiajakTheme.spacing.xxs))
                Text(
                  text = event.location,
                  style = DiajakTheme.typography.body.copy(fontSize = 14.sp, lineHeight = 18.sp),
                  color = DiajakTheme.colors.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)

          // Section 2: Date
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = DiajakTheme.spacing.md),
          ) {
            Text(
              text = stringResource(R.string.review_date_label),
              fontFamily = FigtreeFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              lineHeight = 20.sp,
              color = DiajakTheme.colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
            Text(
              text = "${detail.dateTitle} · ${detail.timeSubtitle}",
              style = DiajakTheme.typography.body,
              color = DiajakTheme.colors.textSecondary,
            )
          }

          HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)

          // Section 3: Name & Phone + Change button
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = DiajakTheme.spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(end = DiajakTheme.spacing.sm),
            ) {
              Text(
                text = stringResource(R.string.review_name_label),
                fontFamily = FigtreeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = DiajakTheme.colors.textPrimary,
              )
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
              Text(
                text = "$participantName · $participantPhone",
                style = DiajakTheme.typography.body,
                color = DiajakTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Box(
              modifier = Modifier
                .height(40.dp)
                .clip(DiajakTheme.radius.buttonAndFieldShape)
                .background(DiajakTheme.colors.surfaceSoft)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  role = Role.Button,
                  onClick = { showEditDialog = true },
                )
                .padding(horizontal = 18.dp)
                .testTag("review_edit_participant_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.review_change_button),
                style = DiajakTheme.typography.changeButtonLabel,
                color = DiajakTheme.colors.textPrimary,
                maxLines = 1,
              )
            }
          }

          HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)

          // Section 4: Quantity + Interactive Stepper
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = DiajakTheme.spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(end = DiajakTheme.spacing.sm),
            ) {
              Text(
                text = stringResource(R.string.review_quantity_label),
                fontFamily = FigtreeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = DiajakTheme.colors.textPrimary,
              )
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
              Text(
                text = detail.remainingSlotsSubtitle,
                style = DiajakTheme.typography.body,
                color = DiajakTheme.colors.textSecondary,
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              val canDecrease = quantity > 1
              val decreaseCd = stringResource(R.string.cd_decrease_quantity)
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(DiajakTheme.colors.background)
                  .border(1.dp, DiajakTheme.colors.border, CircleShape)
                  .semantics { contentDescription = decreaseCd }
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = canDecrease,
                    role = Role.Button,
                    onClick = { if (canDecrease) quantity-- },
                  )
                  .testTag("review_decrease_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "−",
                  fontFamily = FigtreeFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 18.sp,
                  color = if (canDecrease) DiajakTheme.colors.textPrimary else Color(0xFFB8B8B8),
                )
              }

              Text(
                text = quantity.toString(),
                fontFamily = FigtreeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DiajakTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .widthIn(min = 36.dp)
                  .testTag("review_quantity_text"),
              )

              val canIncrease = quantity < maxQuantity
              val increaseCd = stringResource(R.string.cd_increase_quantity)
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(DiajakTheme.colors.background)
                  .border(1.dp, DiajakTheme.colors.border, CircleShape)
                  .semantics { contentDescription = increaseCd }
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = canIncrease,
                    role = Role.Button,
                    onClick = { if (canIncrease) quantity++ },
                  )
                  .testTag("review_increase_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "+",
                  fontFamily = FigtreeFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 18.sp,
                  color = if (canIncrease) DiajakTheme.colors.textPrimary else Color(0xFFB8B8B8),
                )
              }
            }
          }

          HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)

          // Section 5: Total Price (no bottom divider)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = DiajakTheme.spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.review_total_price_label),
              fontFamily = FigtreeFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              lineHeight = 20.sp,
              color = DiajakTheme.colors.textPrimary,
            )
            Text(
              text = totalPriceLabel,
              style = DiajakTheme.typography.price,
              modifier = Modifier.testTag("review_total_price_text"),
            )
          }
        }

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.screenBottom))
      }
    }
  }

  if (showEditDialog) {
    EditParticipantDialog(
      initialName = participantName,
      initialPhone = participantPhone,
      onDismiss = { showEditDialog = false },
      onSave = { newName, newPhone ->
        if (newName.isNotBlank()) participantName = newName.trim()
        if (newPhone.isNotBlank()) participantPhone = newPhone.trim()
        showEditDialog = false
      },
    )
  }

  if (showNextConfirmation) {
    AlertDialog(
      onDismissRequest = { showNextConfirmation = false },
      containerColor = DiajakTheme.colors.background,
      title = {
        Text(
          text = "Pesanan siap dilanjutkan",
          style = DiajakTheme.typography.sectionTitle,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = event.title,
            fontFamily = FigtreeFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DiajakTheme.colors.textPrimary,
          )
          Text(
            text = "Peserta: $participantName ($participantPhone)",
            style = DiajakTheme.typography.body,
            color = DiajakTheme.colors.textSecondary,
          )
          Text(
            text = "Jumlah: $quantity slot · Total: $totalPriceLabel",
            style = DiajakTheme.typography.body,
            color = DiajakTheme.colors.textPrimary,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showNextConfirmation = false }) {
          Text("Oke", color = DiajakTheme.colors.accent)
        }
      },
    )
  }
}

@Composable
private fun ReviewStickyTopBar(
  onCloseClick: () -> Unit,
) {
  AppPageHeader(
    title = stringResource(R.string.review_title),
    modifier = Modifier.statusBarsPadding(),
    trailingContent = {
      CircleIconButton(
        contentDescription = stringResource(R.string.cd_close_review),
        onClick = onCloseClick,
        backgroundColor = DiajakTheme.colors.surfaceSoft,
        modifier = Modifier.testTag("review_close_button"),
      ) {
        CloseXIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = DiajakTheme.sizes.searchAndChipIconSize,
        )
      }
    },
  )
}

@Composable
private fun ReviewBottomActionBar(
  onNextClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(thickness = 1.dp, color = DiajakTheme.colors.border)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.bottomActionBarHeight)
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .height(DiajakTheme.sizes.primaryButtonHeight)
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(DiajakTheme.colors.darkPrimary)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onNextClick,
          )
          .testTag("review_next_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.review_next_button),
          style = DiajakTheme.typography.primaryButtonLabel,
          color = DiajakTheme.colors.onDarkPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun EditParticipantDialog(
  initialName: String,
  initialPhone: String,
  onDismiss: () -> Unit,
  onSave: (String, String) -> Unit,
) {
  var nameInput by remember { mutableStateOf(initialName) }
  var phoneInput by remember { mutableStateOf(initialPhone) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DiajakTheme.colors.background,
    title = {
      Text(
        text = stringResource(R.string.review_edit_title),
        style = DiajakTheme.typography.sectionTitle,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm)) {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it },
          label = { Text(stringResource(R.string.review_edit_name_label)) },
          singleLine = true,
          shape = DiajakTheme.radius.buttonAndFieldShape,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DiajakTheme.colors.darkPrimary,
            unfocusedBorderColor = DiajakTheme.colors.border,
            focusedLabelColor = DiajakTheme.colors.darkPrimary,
            cursorColor = DiajakTheme.colors.accent,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("review_name_input"),
        )
        OutlinedTextField(
          value = phoneInput,
          onValueChange = { phoneInput = it },
          label = { Text(stringResource(R.string.review_edit_phone_label)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = DiajakTheme.radius.buttonAndFieldShape,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DiajakTheme.colors.darkPrimary,
            unfocusedBorderColor = DiajakTheme.colors.border,
            focusedLabelColor = DiajakTheme.colors.darkPrimary,
            cursorColor = DiajakTheme.colors.accent,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("review_phone_input"),
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text = stringResource(R.string.review_edit_cancel),
          color = DiajakTheme.colors.textSecondary,
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onSave(nameInput, phoneInput) }) {
        Text(
          text = stringResource(R.string.review_edit_save),
          color = DiajakTheme.colors.accent,
          fontWeight = FontWeight.Bold,
        )
      }
    },
  )
}
