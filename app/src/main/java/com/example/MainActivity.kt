package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.example.ui.activity.ActivityScreen
import com.example.ui.activity.ActivitySegment
import com.example.ui.activity.ActivityTagItem
import com.example.ui.activity.TagDetailScreen
import com.example.ui.activity.TraceReview
import com.example.ui.activity.WriteTraceBottomSheetContent
import com.example.ui.components.AppBottomNav
import com.example.ui.components.BottomNavIcon
import com.example.ui.components.BottomNavItem
import com.example.ui.components.HeartIcon
import com.example.ui.components.NavActivityRouteIcon
import com.example.ui.components.NavHomeOutlineIcon
import com.example.ui.components.NavMessageBubbleIcon
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.detail.DetailScreen
import com.example.ui.favorite.FavoriteScreen
import com.example.ui.home.HomeScreen
import com.example.ui.map.MapScreen
import com.example.ui.messages.ChatMessage
import com.example.ui.messages.ChatRoomScreen
import com.example.ui.messages.ChatThread
import com.example.ui.messages.MessageSampleData
import com.example.ui.messages.MessageScreen
import com.example.ui.messages.MessageSegment
import com.example.ui.payment.BookingSuccessScreen
import com.example.ui.payment.PaymentMethodScreen
import com.example.ui.payment.PaymentProcessingScreen
import com.example.ui.payment.PaymentScreen
import com.example.ui.profile.EditProfileScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.UserProfileData
import com.example.ui.profile.UserProfileRepository
import com.example.ui.profile.UserProfileScreen
import com.example.ui.review.ReviewScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DiajakTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(
        AndroidColor.TRANSPARENT,
        AndroidColor.TRANSPARENT,
      ),
      navigationBarStyle = SystemBarStyle.light(
        AndroidColor.TRANSPARENT,
        AndroidColor.TRANSPARENT,
      ),
    )
    setContent {
      AppTheme(darkTheme = false) {
        DiajakRoot()
      }
    }
  }
}

private enum class CheckoutStep {
  NONE,
  REVIEW,
  PAYMENT_METHOD,
  PAYMENT,
  PROCESSING,
  SUCCESS,
}

@Immutable
private sealed interface RootOverlay {
  data class Detail(val eventId: String) : RootOverlay

  data class Chat(val threadId: String) : RootOverlay

  data class UserProfile(
    val profileId: String,
    val fallbackName: String = "",
    val fallbackInitial: String = "",
    val avatarColor: Color = Color(0xFFE61E4D),
    val isCreator: Boolean = false,
    val fallbackCity: String = "Jakarta",
    val eventId: String? = null,
  ) : RootOverlay

  data object EditProfile : RootOverlay
}

@Immutable
private sealed interface ActiveRoute {
  data class Checkout(val eventId: String, val step: CheckoutStep) : ActiveRoute

  data class Overlay(val stackDepth: Int, val overlay: RootOverlay) : ActiveRoute

  data class ActivityTag(val tag: ActivityTagItem) : ActiveRoute

  data object Map : ActiveRoute

  data object Tabs : ActiveRoute
}

@Composable
fun DiajakRoot() {
  var selectedTabId by rememberSaveable { mutableStateOf("beranda") }
  var showMapScreen by rememberSaveable { mutableStateOf(false) }
  var mapInitialQuery by rememberSaveable { mutableStateOf("") }
  var overlayStack by remember { mutableStateOf<List<RootOverlay>>(emptyList()) }
  var reviewEventId by rememberSaveable { mutableStateOf<String?>(null) }
  var checkoutStep by rememberSaveable { mutableStateOf(CheckoutStep.NONE) }
  var bookingParticipantName by rememberSaveable { mutableStateOf("Anggy") }
  var bookingParticipantPhone by rememberSaveable { mutableStateOf("0812 3456 7890") }
  var bookingQuantity by rememberSaveable { mutableStateOf(1) }
  var selectedPaymentMethodId by rememberSaveable { mutableStateOf("qris") }
  var favoriteIds by rememberSaveable { mutableStateOf(setOf("futsal_kemang")) }
  var activitySegment by rememberSaveable { mutableStateOf(ActivitySegment.DIAJAK) }
  var joinedEventIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
  var selectedActivityTag by remember { mutableStateOf<ActivityTagItem?>(null) }
  var traceReviews by remember { mutableStateOf<Map<String, TraceReview>>(emptyMap()) }
  var writeTraceTarget by remember { mutableStateOf<ActivityTagItem?>(null) }
  var latestWriteTraceTarget by remember { mutableStateOf<ActivityTagItem?>(null) }
  if (writeTraceTarget != null) {
    latestWriteTraceTarget = writeTraceTarget
  }
  var messageSegment by rememberSaveable { mutableStateOf(MessageSegment.GRUP) }
  var groupThreads by remember { mutableStateOf(MessageSampleData.initialGroupThreads) }
  var creatorThreads by remember { mutableStateOf(MessageSampleData.initialCreatorThreads) }
  var directThreads by remember { mutableStateOf<List<ChatThread>>(emptyList()) }
  var showCreatorModeDialog by rememberSaveable { mutableStateOf(false) }
  var profileName by rememberSaveable { mutableStateOf("Anggy Saputra") }
  var profileCity by rememberSaveable { mutableStateOf("Yogyakarta, Indonesia") }
  var profileAbout by rememberSaveable { mutableStateOf("") }
  var profilePhotoUri by rememberSaveable { mutableStateOf<String?>(null) }

  val ensureGroupThread: (String) -> ChatThread = { rawEventId ->
    val resolvedId = DetailSampleRepository.resolveEventId(rawEventId)
    val existing = groupThreads.firstOrNull { it.eventId == resolvedId }
    if (existing != null) {
      existing
    } else {
      val created = MessageSampleData.createGroupForEvent(resolvedId)
      groupThreads = listOf(created) + groupThreads
      created
    }
  }

  val ensureDirectThread: (UserProfileData) -> ChatThread = { profile ->
    if (profile.isCreator) {
      val existing = creatorThreads.firstOrNull { thread ->
        thread.id == profile.id ||
          thread.id == "dm_${profile.id}" ||
          thread.title.equals(profile.name, ignoreCase = true)
      }
      if (existing != null) {
        existing
      } else {
        val sampleEvent = profile.ajakanEvents.firstOrNull() ?: profile.jejakEvents.firstOrNull()
        val created = ChatThread(
          id = "dm_${profile.id}",
          eventId = sampleEvent?.id.orEmpty(),
          title = profile.name,
          subtitleType = "Kreator",
          segment = MessageSegment.KREATOR,
          gradientColors = listOf(Color(0xFFE61E4D), Color(0xFFFF5A7F)),
          photoRes = sampleEvent?.photoRes,
          emoji = "",
          messages = listOf(
            ChatMessage(
              id = "init_${profile.id}",
              senderId = profile.id,
              senderName = profile.name,
              senderInitial = profile.initial,
              avatarColor = profile.avatarColor,
              isCreator = true,
              text = "Halo! Ada yang ingin ditanyakan soal ajakan atau komunitas kami?",
            ),
          ),
        )
        creatorThreads = listOf(created) + creatorThreads
        created
      }
    } else {
      val existing = directThreads.firstOrNull { it.id == "dm_${profile.id}" }
      if (existing != null) {
        existing
      } else {
        val sampleEvent = profile.jejakEvents.firstOrNull()
        val created = ChatThread(
          id = "dm_${profile.id}",
          eventId = sampleEvent?.id.orEmpty(),
          title = profile.name,
          subtitleType = profile.city,
          segment = MessageSegment.KREATOR,
          gradientColors = listOf(profile.avatarColor, profile.avatarColor),
          photoRes = null,
          emoji = "",
          messages = listOf(
            ChatMessage(
              id = "init_${profile.id}",
              senderId = profile.id,
              senderName = profile.name,
              senderInitial = profile.initial,
              avatarColor = profile.avatarColor,
              isCreator = false,
              text = "Halo! Salam kenal dari ${profile.city}, senang bisa terhubung di Diajak.",
            ),
          ),
        )
        directThreads = listOf(created) + directThreads
        created
      }
    }
  }

  val extraDiajakItems = remember(joinedEventIds) {
    joinedEventIds.map { id ->
      val detail = DetailSampleRepository.getDetailForEvent(
        rawEventId = id,
        favoriteIds = emptySet(),
      )
      val event = detail.event
      ActivityTagItem(
        id = "tag_${event.id}",
        eventId = event.id,
        title = event.title,
        dateTimeLabel = "${detail.dateTitle} · ${detail.timeSubtitle}",
        location = event.location,
        gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
        photoRes = DetailSampleRepository.drawableForArtwork(event.artwork),
        bookingCode = "DJK-97DA67",
        segment = ActivitySegment.DIAJAK,
      )
    }
  }

  val toggleFavorite: (String) -> Unit = { eventId ->
    favoriteIds = if (eventId in favoriteIds) {
      favoriteIds - eventId
    } else {
      favoriteIds + eventId
    }
  }

  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  val homeLabel = stringResource(R.string.nav_home)
  val favoritesLabel = stringResource(R.string.nav_favorites)
  val activityLabel = stringResource(R.string.nav_activity)
  val messagesLabel = stringResource(R.string.nav_messages)
  val profileLabel = stringResource(R.string.nav_profile)

  val profileInitial = remember(profileName) {
    profileName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
  }

  val userBottomNavItems = remember(
    homeLabel,
    favoritesLabel,
    activityLabel,
    messagesLabel,
    profileLabel,
    profileInitial,
  ) {
    listOf(
      BottomNavItem(
        id = "beranda",
        label = homeLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavHomeOutlineIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "favorit",
        label = favoritesLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          HeartIcon(tint = tint, filled = false, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "aktivitas",
        label = activityLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavActivityRouteIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "pesan",
        label = messagesLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavMessageBubbleIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "profil",
        label = profileLabel,
        icon = BottomNavIcon.Avatar(initial = profileInitial),
      ),
    )
  }

  val onSelectBottomNavTab: (String) -> Unit = { tabId ->
    focusManager.clearFocus()
    keyboardController?.hide()
    if (tabId == "beranda" || tabId == "favorit" || tabId == "aktivitas" || tabId == "pesan" || tabId == "profil") {
      overlayStack = emptyList()
      showMapScreen = false
      selectedActivityTag = null
      selectedTabId = tabId
    }
  }

  val activeReviewId = reviewEventId
  val activeActivityTag = selectedActivityTag
  val topOverlay = overlayStack.lastOrNull()
  val activeRoute: ActiveRoute = when {
    activeReviewId != null && checkoutStep != CheckoutStep.NONE -> {
      ActiveRoute.Checkout(eventId = activeReviewId, step = checkoutStep)
    }
    topOverlay != null -> ActiveRoute.Overlay(stackDepth = overlayStack.size, overlay = topOverlay)
    activeActivityTag != null -> ActiveRoute.ActivityTag(activeActivityTag)
    showMapScreen -> ActiveRoute.Map
    else -> ActiveRoute.Tabs
  }

  Box(modifier = Modifier.fillMaxSize()) {
  Crossfade(
    targetState = activeRoute,
    label = "root_screen_transition",
  ) { route ->
    when (route) {
      is ActiveRoute.Checkout -> when (route.step) {
        CheckoutStep.SUCCESS -> {
          BookingSuccessScreen(
            eventId = route.eventId,
            participantName = bookingParticipantName,
            quantity = bookingQuantity,
            onOpenGroupClick = {
              val thread = ensureGroupThread(route.eventId)
              val resolvedId = DetailSampleRepository.resolveEventId(route.eventId)
              joinedEventIds = listOf(resolvedId) + joinedEventIds.filterNot { it == resolvedId }
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
              showMapScreen = false
              selectedActivityTag = null
              selectedTabId = "pesan"
              messageSegment = MessageSegment.GRUP
              overlayStack = listOf(RootOverlay.Chat(thread.id))
            },
            onReadyClick = {
              val resolvedId = DetailSampleRepository.resolveEventId(route.eventId)
              joinedEventIds = listOf(resolvedId) + joinedEventIds.filterNot { it == resolvedId }
              activitySegment = ActivitySegment.DIAJAK
              selectedActivityTag = null
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
              overlayStack = emptyList()
              showMapScreen = false
              selectedTabId = "aktivitas"
            },
          )
        }
        CheckoutStep.PROCESSING -> {
          PaymentProcessingScreen(
            onProcessingComplete = {
              val resolvedId = DetailSampleRepository.resolveEventId(route.eventId)
              joinedEventIds = listOf(resolvedId) + joinedEventIds.filterNot { it == resolvedId }
              ensureGroupThread(resolvedId)
              checkoutStep = CheckoutStep.SUCCESS
            },
          )
        }
        CheckoutStep.PAYMENT -> {
          PaymentScreen(
            eventId = route.eventId,
            participantName = bookingParticipantName,
            participantPhone = bookingParticipantPhone,
            quantity = bookingQuantity,
            selectedMethodId = selectedPaymentMethodId,
            onBackClick = { checkoutStep = CheckoutStep.PAYMENT_METHOD },
            onCloseClick = {
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
            },
            onEditOrderClick = { checkoutStep = CheckoutStep.REVIEW },
            onEditPaymentMethodClick = { checkoutStep = CheckoutStep.PAYMENT_METHOD },
            onConfirmPayment = {
              checkoutStep = CheckoutStep.PROCESSING
            },
          )
        }
        CheckoutStep.PAYMENT_METHOD -> {
          PaymentMethodScreen(
            initialSelectedMethodId = selectedPaymentMethodId,
            onMethodSelected = { option ->
              selectedPaymentMethodId = option.id
            },
            onNextClick = { option ->
              selectedPaymentMethodId = option.id
              checkoutStep = CheckoutStep.PAYMENT
            },
            onBackClick = { checkoutStep = CheckoutStep.REVIEW },
            onCloseClick = {
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
            },
          )
        }
        CheckoutStep.REVIEW, CheckoutStep.NONE -> {
          ReviewScreen(
            eventId = route.eventId,
            initialParticipantName = bookingParticipantName,
            initialParticipantPhone = bookingParticipantPhone,
            initialQuantity = bookingQuantity,
            onCloseClick = {
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
            },
            onNextClick = { name, phone, qty ->
              bookingParticipantName = name
              bookingParticipantPhone = phone
              bookingQuantity = qty
              checkoutStep = CheckoutStep.PAYMENT_METHOD
            },
          )
        }
      }

      is ActiveRoute.Overlay -> when (val overlay = route.overlay) {
        is RootOverlay.Chat -> {
          val thread = (groupThreads + creatorThreads + directThreads)
            .firstOrNull { it.id == overlay.threadId }
          if (thread != null) {
            ChatRoomScreen(
              thread = thread,
              onBackClick = {
                if (overlayStack.isNotEmpty()) {
                  overlayStack = overlayStack.dropLast(1)
                }
              },
              onHeaderAvatarClick = { clickedThread ->
                val rawProfileId = when {
                  clickedThread.id.startsWith("dm_") -> clickedThread.id.removePrefix("dm_")
                  clickedThread.id.startsWith("creator_") -> clickedThread.id
                  else -> clickedThread.id
                }
                val isCreatorChat = clickedThread.subtitleType == "Kreator"
                val cityLabel = if (clickedThread.subtitleType != "Grup" && clickedThread.subtitleType != "Kreator") {
                  clickedThread.subtitleType
                } else {
                  "Jakarta"
                }
                overlayStack = overlayStack + RootOverlay.UserProfile(
                  profileId = rawProfileId,
                  fallbackName = clickedThread.title,
                  fallbackInitial = clickedThread.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                  avatarColor = clickedThread.gradientColors.firstOrNull() ?: Color(0xFFE61E4D),
                  isCreator = isCreatorChat,
                  fallbackCity = cityLabel,
                  eventId = clickedThread.eventId.ifBlank { null },
                )
              },
              onSenderAvatarClick = { msg ->
                overlayStack = overlayStack + RootOverlay.UserProfile(
                  profileId = msg.senderId,
                  fallbackName = msg.senderName,
                  fallbackInitial = msg.senderInitial,
                  avatarColor = msg.avatarColor,
                  isCreator = msg.isCreator,
                  eventId = thread.eventId.ifBlank { null },
                )
              },
              onSendMessage = { messageText ->
                val newMessage = ChatMessage(
                  id = "self_${System.currentTimeMillis()}_${thread.messages.size}",
                  senderId = "self",
                  senderName = profileName,
                  senderInitial = profileInitial,
                  avatarColor = Color(0xFFE61E4D),
                  isCreator = false,
                  text = messageText,
                  isSelf = true,
                )
                when {
                  directThreads.any { it.id == thread.id } -> {
                    directThreads = directThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                  thread.segment == MessageSegment.KREATOR -> {
                    creatorThreads = creatorThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                  else -> {
                    groupThreads = groupThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                }
              },
            )
          }
        }

        is RootOverlay.Detail -> {
          DetailScreen(
            eventId = overlay.eventId,
            favoriteIds = favoriteIds,
            onToggleFavorite = toggleFavorite,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onOpenEventDetail = { nextId ->
              overlayStack = overlayStack + RootOverlay.Detail(nextId)
            },
            onOpenMapLocation = { locationQuery ->
              mapInitialQuery = locationQuery
              overlayStack = emptyList()
              showMapScreen = true
            },
            onJoinClick = {
              bookingQuantity = 1
              reviewEventId = overlay.eventId
              checkoutStep = CheckoutStep.REVIEW
            },
            onCreatorProfileClick = { creatorName, creatorInitial, eventId ->
              overlayStack = overlayStack + RootOverlay.UserProfile(
                profileId = "creator_$eventId",
                fallbackName = creatorName,
                fallbackInitial = creatorInitial,
                avatarColor = Color(0xFFE61E4D),
                isCreator = true,
                eventId = eventId,
              )
            },
            onReviewerProfileClick = { review ->
              overlayStack = overlayStack + RootOverlay.UserProfile(
                profileId = review.id,
                fallbackName = review.authorName,
                fallbackInitial = review.authorInitial,
                avatarColor = review.avatarColor,
                isCreator = false,
                fallbackCity = review.city,
                eventId = overlay.eventId,
              )
            },
          )
        }

        is RootOverlay.UserProfile -> {
          val resolvedProfile = remember(overlay, profileName, profileCity) {
            UserProfileRepository.findByIdOrFallback(
              id = overlay.profileId,
              name = overlay.fallbackName,
              initial = overlay.fallbackInitial,
              avatarColor = overlay.avatarColor,
              isCreator = overlay.isCreator,
              city = overlay.fallbackCity,
              eventId = overlay.eventId,
              ownName = profileName,
              ownCity = profileCity,
            )
          }
          UserProfileScreen(
            profile = resolvedProfile,
            favoriteIds = favoriteIds,
            ownPhotoUri = profilePhotoUri,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onEditProfileClick = {
              overlayStack = overlayStack + RootOverlay.EditProfile
            },
            onMessageClick = { targetProfile ->
              val thread = ensureDirectThread(targetProfile)
              overlayStack = overlayStack + RootOverlay.Chat(thread.id)
            },
            onToggleFavorite = toggleFavorite,
            onEventClick = { eventItem ->
              val nextId = DetailSampleRepository.resolveEventId(eventItem.id)
              overlayStack = overlayStack + RootOverlay.Detail(nextId)
            },
            bottomBar = {
              AppBottomNav(
                items = userBottomNavItems,
                selectedId = selectedTabId,
                onSelect = onSelectBottomNavTab,
              )
            },
          )
        }

        RootOverlay.EditProfile -> {
          EditProfileScreen(
            initialName = profileName,
            initialCity = profileCity,
            initialAbout = profileAbout,
            initialPhotoUri = profilePhotoUri,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onSaveClick = { newName, newCity, newAbout, newPhotoUri ->
              profileName = newName
              profileCity = newCity
              profileAbout = newAbout
              profilePhotoUri = newPhotoUri
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            bottomBar = {
              AppBottomNav(
                items = userBottomNavItems,
                selectedId = selectedTabId,
                onSelect = onSelectBottomNavTab,
              )
            },
          )
        }
      }

      is ActiveRoute.ActivityTag -> {
        TagDetailScreen(
          tagItem = route.tag,
          participantName = bookingParticipantName,
          quantity = bookingQuantity,
          onBackClick = { selectedActivityTag = null },
          onOpenGroupClick = {
            val thread = ensureGroupThread(route.tag.eventId)
            overlayStack = overlayStack + RootOverlay.Chat(thread.id)
          },
          onViewJejakClick = {
            selectedActivityTag = null
            overlayStack = emptyList()
            showMapScreen = false
            activitySegment = ActivitySegment.JEJAK
            selectedTabId = "aktivitas"
          },
        )
      }

      ActiveRoute.Map -> {
        MapScreen(
          initialQuery = mapInitialQuery,
          favoriteIds = favoriteIds,
          onToggleFavorite = toggleFavorite,
          onBackClick = { showMapScreen = false },
          onEventClick = { event ->
            overlayStack = overlayStack + RootOverlay.Detail(event.id)
          },
        )
      }

      ActiveRoute.Tabs -> {
        BackHandler(enabled = selectedTabId != "beranda") {
          selectedTabId = "beranda"
        }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = DiajakTheme.colors.background,
          contentWindowInsets = WindowInsets(0),
          bottomBar = {
            AppBottomNav(
              items = userBottomNavItems,
              selectedId = selectedTabId,
              onSelect = onSelectBottomNavTab,
            )
          },
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            when (selectedTabId) {
              "favorit" -> FavoriteScreen(
                onEventClick = { favEvent ->
                  overlayStack = overlayStack + RootOverlay.Detail(favEvent.id)
                },
              )
              "aktivitas" -> ActivityScreen(
                selectedSegment = activitySegment,
                onSegmentSelected = { activitySegment = it },
                extraDiajakItems = extraDiajakItems,
                traceReviews = traceReviews,
                onWriteTraceClick = { item ->
                  writeTraceTarget = item
                },
                onTagClick = { tagItem ->
                  if (tagItem.segment == ActivitySegment.DIAJAK) {
                    selectedActivityTag = tagItem
                  } else {
                    overlayStack = overlayStack + RootOverlay.Detail(tagItem.eventId)
                  }
                },
              )
              "pesan" -> MessageScreen(
                groupThreads = groupThreads,
                creatorThreads = creatorThreads,
                notifications = MessageSampleData.initialNotifications,
                selectedSegment = messageSegment,
                onSegmentSelected = { messageSegment = it },
                onThreadClick = { thread ->
                  overlayStack = overlayStack + RootOverlay.Chat(thread.id)
                },
                onNotificationClick = { notif ->
                  overlayStack = overlayStack + RootOverlay.Detail(notif.eventId)
                },
              )
              "profil" -> ProfileScreen(
                userName = profileName,
                userLocation = profileCity,
                userAbout = profileAbout,
                userPhotoUri = profilePhotoUri,
                joinedEventsCount = 4 + extraDiajakItems.size,
                tracesCount = traceReviews.size,
                onEditProfileClick = {
                  overlayStack = overlayStack + RootOverlay.EditProfile
                },
                onViewOwnProfileClick = {
                  overlayStack = overlayStack + RootOverlay.UserProfile(
                    profileId = "self",
                    fallbackName = profileName,
                    fallbackInitial = profileInitial,
                    avatarColor = Color(0xFFE61E4D),
                    isCreator = false,
                    fallbackCity = profileCity,
                  )
                },
                onNotificationClick = {
                  messageSegment = MessageSegment.NOTIFIKASI
                  selectedTabId = "pesan"
                },
                onSwitchToCreatorMode = {
                  showCreatorModeDialog = true
                },
              )
              else -> HomeScreen(
                userName = profileName,
                favoriteIds = favoriteIds,
                onToggleFavorite = toggleFavorite,
                onSearchSubmit = { submitted ->
                  mapInitialQuery = submitted
                  showMapScreen = true
                },
                onNotificationClick = {
                  messageSegment = MessageSegment.NOTIFIKASI
                  selectedTabId = "pesan"
                },
                onEventClick = { event ->
                  overlayStack = overlayStack + RootOverlay.Detail(event.id)
                },
              )
            }
          }
        }
      }
    }
  }

  // Full-screen Write Trace Bottom Sheet Overlay (dims header & AppBottomNav)
  AnimatedVisibility(
    visible = writeTraceTarget != null,
    enter = fadeIn(),
    exit = fadeOut(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(DiajakTheme.colors.scrim)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { writeTraceTarget = null },
        ),
    )
  }

  AnimatedVisibility(
    visible = writeTraceTarget != null,
    enter = slideInVertically(initialOffsetY = { it }),
    exit = slideOutVertically(targetOffsetY = { it }),
    modifier = Modifier.align(Alignment.BottomCenter),
  ) {
    val sheetTarget = latestWriteTraceTarget
    if (sheetTarget != null) {
      WriteTraceBottomSheetContent(
        eventTitle = sheetTarget.title,
        initialReview = traceReviews[sheetTarget.eventId],
        onDismiss = { writeTraceTarget = null },
        onSaveTrace = { rating, comment ->
          traceReviews = traceReviews + (sheetTarget.eventId to TraceReview(rating = rating, comment = comment))
          writeTraceTarget = null
        },
      )
    }
  }

  if (showCreatorModeDialog) {
    AlertDialog(
      onDismissRequest = { showCreatorModeDialog = false },
      containerColor = DiajakTheme.colors.background,
      title = {
        Text(
          text = stringResource(R.string.profile_dialog_creator_title),
          style = DiajakTheme.typography.sectionTitle,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.profile_dialog_creator_body),
          style = DiajakTheme.typography.body,
        )
      },
      dismissButton = {
        TextButton(onClick = { showCreatorModeDialog = false }) {
          Text(
            text = stringResource(R.string.profile_dialog_close),
            style = DiajakTheme.typography.changeButtonLabel.copy(color = DiajakTheme.colors.textSecondary),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            showCreatorModeDialog = false
            activitySegment = ActivitySegment.AJAKAN
            selectedTabId = "aktivitas"
          },
        ) {
          Text(
            text = stringResource(R.string.profile_dialog_creator_action),
            style = DiajakTheme.typography.changeButtonLabel.copy(color = DiajakTheme.colors.accent),
          )
        }
      },
    )
  }
  }
}
