package com.example.tbankclone

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val TYPING_DOT_COUNT = 3
private const val TYPING_ANIM_DURATION_MS = 600
private const val TYPING_PHASE_SHIFT_MS = 160
private const val MIN_DOT_ALPHA = 0.25f
private const val MAX_RATING_STARS = 5

@Composable
fun TBankSupportChatScreen(
    messages: List<ChatMessage>,
    tickets: List<SupportTicket>,
    transactions: List<Transaction>,
    cards: List<BankCard>,
    isTyping: Boolean,
    isOperatorConnected: Boolean,
    onSendMessage: (String, ChatAttachment?) -> Unit,
    onActionClick: (ChatAction) -> Unit,
    onRateMessage: (String, Boolean) -> Unit,
    onRateStars: (String, Int) -> Unit,
    onCreateTicket: (String, String) -> String?,
    onConnectOperator: () -> Unit,
    onFreezeCard: (String) -> Unit
) {
    val colors = TBankTheme.colors
    var inputText by remember { mutableStateOf("") }
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var attachmentSheetTab by remember { mutableStateOf<Int?>(null) }
    var showTicketsSheet by remember { mutableStateOf(false) }
    var showCallSheet by remember { mutableStateOf(false) }
    var showFaqSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val visibleMessages = remember(messages, searchQuery, isSearchOpen) {
        if (isSearchOpen) SupportAssistantEngine.filterMessages(messages, searchQuery) else messages
    }
    val openTicketsCount = remember(tickets) {
        tickets.count { it.status == SupportTicketStatus.IN_PROGRESS }
    }

    val quickReplies = remember {
        listOf(
            "Лимиты СБП",
            "Кредитный рейтинг",
            "Справка о счёте",
            "Заморозить карту",
            "Позвать оператора"
        )
    }

    LaunchedEffect(visibleMessages.size, isTyping) {
        if (!isSearchOpen && visibleMessages.isNotEmpty()) {
            val targetIndex = if (isTyping) visibleMessages.size else visibleMessages.lastIndex
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
    ) {
        SupportTopBar(
            isTyping = isTyping,
            isOperatorConnected = isOperatorConnected,
            openTicketsCount = openTicketsCount,
            onToggleSearch = {
                isSearchOpen = !isSearchOpen
                if (!isSearchOpen) searchQuery = ""
            },
            onOpenTickets = { showTicketsSheet = true },
            onOpenCall = { showCallSheet = true }
        )

        if (isSearchOpen) {
            SupportSearchBar(
                query = searchQuery,
                matchesCount = visibleMessages.size,
                onQueryChange = { searchQuery = it },
                onClose = {
                    isSearchOpen = false
                    searchQuery = ""
                }
            )
        }

        HorizontalDivider(color = colors.divider)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (visibleMessages.isEmpty() && isSearchOpen) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "По запросу «$searchQuery» ничего не найдено",
                            fontSize = 14.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            } else {
                itemsIndexed(visibleMessages, key = { _, msg -> msg.id }) { index, msg ->
                    val showDateHeader = index == 0 || visibleMessages[index - 1].dateLabel != msg.dateLabel
                    if (showDateHeader) {
                        ChatDateDivider(label = msg.dateLabel)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    if (msg.isRatingPrompt) {
                        SupportStarRatingBubble(
                            message = msg,
                            onSelectStars = { stars -> onRateStars(msg.id, stars) }
                        )
                    } else {
                        ChatBubbleItem(
                            message = msg,
                            onActionClick = onActionClick,
                            onRate = { helpful -> onRateMessage(msg.id, helpful) }
                        )
                    }
                }
            }

            if (isTyping && !isSearchOpen) {
                item(key = "typing_indicator") {
                    TypingIndicatorBubble(isOperatorConnected = isOperatorConnected)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SupportQuickChip(
                    label = "Частые вопросы",
                    icon = Icons.Rounded.HelpOutline,
                    onClick = { showFaqSheet = true }
                )
            }
            item {
                SupportQuickChip(
                    label = "Оспорить операцию",
                    icon = Icons.Rounded.ReceiptLong,
                    onClick = { attachmentSheetTab = ATTACH_TAB_TRANSACTIONS }
                )
            }
            items(quickReplies) { chip ->
                SupportQuickChip(
                    label = chip,
                    icon = null,
                    onClick = { onSendMessage(chip, null) }
                )
            }
        }

        SupportInputBar(
            inputText = inputText,
            onInputChange = { inputText = it },
            onOpenAttach = { attachmentSheetTab = ATTACH_TAB_TRANSACTIONS },
            onVoiceClick = {
                onSendMessage("Голосовое сообщение • Позвать оператора", null)
            },
            onSend = {
                val trimmed = inputText.trim()
                if (trimmed.isNotEmpty()) {
                    onSendMessage(trimmed, null)
                    inputText = ""
                }
            }
        )
    }

    attachmentSheetTab?.let { initialTab ->
        SupportAttachmentSheet(
            initialTab = initialTab,
            transactions = transactions,
            cards = cards,
            onDismiss = { attachmentSheetTab = null },
            onPickGalleryPhoto = {
                onSendMessage(
                    "Отправил скриншот из галереи",
                    ChatAttachment(
                        kind = ChatAttachmentKind.PHOTO,
                        title = "IMG_20261219.jpg",
                        subtitle = "Фото из галереи • 1,4 МБ"
                    )
                )
            },
            onTakeCameraPhoto = {
                onSendMessage(
                    "Отправил фото чека",
                    ChatAttachment(
                        kind = ChatAttachmentKind.PHOTO,
                        title = "Фото документа.jpg",
                        subtitle = "Снимок с камеры • 1,8 МБ"
                    )
                )
            },
            onPickFile = {
                onSendMessage(
                    "Прикрепил документ",
                    ChatAttachment(
                        kind = ChatAttachmentKind.DOCUMENT,
                        title = "Выписка_для_проверки",
                        subtitle = "Файл PDF • 210 КБ"
                    )
                )
            },
            onAttachTransaction = { tx ->
                val sign = if (tx.isIncome) "+" else "−"
                onSendMessage(
                    "Вопрос по операции «${tx.title}»",
                    ChatAttachment(
                        kind = ChatAttachmentKind.TRANSACTION,
                        title = tx.title,
                        subtitle = "${tx.category} • ${tx.dateGroup}",
                        amountText = "$sign${formatRubles(tx.amount)}",
                        referenceId = tx.id
                    )
                )
            },
            onAttachCard = { card ->
                onSendMessage(
                    "Вопрос по карте ${card.title} •• ${card.lastFourDigits}",
                    ChatAttachment(
                        kind = ChatAttachmentKind.CARD,
                        title = "${card.title} •• ${card.lastFourDigits}",
                        subtitle = if (card.isFrozen) "Заморожена" else "Активна",
                        amountText = formatRubles(card.balance),
                        referenceId = card.id
                    )
                )
            },
            onOrderDocument = { docTitle ->
                onSendMessage(
                    "Запрос документа: $docTitle",
                    ChatAttachment(
                        kind = ChatAttachmentKind.DOCUMENT,
                        title = docTitle,
                        subtitle = "Запрос на формирование PDF"
                    )
                )
            }
        )
    }

    if (showTicketsSheet) {
        SupportTicketsSheet(
            tickets = tickets,
            onDismiss = { showTicketsSheet = false },
            onCreateTicket = onCreateTicket
        )
    }

    if (showCallSheet) {
        val primaryCard = cards.firstOrNull()
        SupportCallSheet(
            primaryCard = primaryCard,
            onDismiss = { showCallSheet = false },
            onFreezePrimaryCard = {
                if (primaryCard != null) {
                    onFreezeCard(primaryCard.id)
                }
            },
            onRequestCallBack = onConnectOperator
        )
    }

    if (showFaqSheet) {
        SupportFaqSheet(
            onDismiss = { showFaqSheet = false },
            onAskInChat = { prompt -> onSendMessage(prompt, null) }
        )
    }
}

@Composable
private fun SupportTopBar(
    isTyping: Boolean,
    isOperatorConnected: Boolean,
    openTicketsCount: Int,
    onToggleSearch: () -> Unit,
    onOpenTickets: () -> Unit,
    onOpenCall: () -> Unit
) {
    val colors = TBankTheme.colors
    val subtitle = when {
        isTyping -> "Печатает..."
        isOperatorConnected -> "Специалист в чате"
        else -> "Всегда на связи"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (isOperatorConnected) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.blue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "А",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(R.drawable.ic_tbank_support_avatar),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isOperatorConnected) SupportAssistantEngine.OPERATOR_DISPLAY_NAME else "Поддержка",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = if (isTyping) colors.blue else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SupportHeaderIconButton(
                    icon = Icons.Rounded.Search,
                    tint = colors.textSecondary,
                    badgeCount = 0,
                    onClick = onToggleSearch
                )
                SupportHeaderIconButton(
                    icon = Icons.Rounded.Assignment,
                    tint = colors.textSecondary,
                    badgeCount = openTicketsCount,
                    onClick = onOpenTickets
                )
                SupportHeaderIconButton(
                    icon = Icons.Rounded.Call,
                    tint = colors.blue,
                    badgeCount = 0,
                    onClick = onOpenCall
                )
            }
        }
    }
}

@Composable
private fun SupportHeaderIconButton(
    icon: ImageVector,
    tint: Color,
    badgeCount: Int,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Box(modifier = Modifier.size(38.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(colors.blue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.toString(),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SupportSearchBar(
    query: String,
    matchesCount: Int,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(colors.searchBackground)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Поиск по переписке",
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = colors.textPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(colors.blue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Text(
                    text = "$matchesCount",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
        }
        Text(
            text = "Отмена",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colors.blue,
            modifier = Modifier.clickable(onClick = onClose)
        )
    }
}

@Composable
private fun ChatDateDivider(label: String) {
    val colors = TBankTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceElevated)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun SupportStarRatingBubble(
    message: ChatMessage,
    onSelectStars: (Int) -> Unit
) {
    val colors = TBankTheme.colors
    val selected = message.starRating ?: 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_tbank_support_avatar),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = SupportAssistantEngine.ASSISTANT_DISPLAY_NAME,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.blue,
                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
            )
            Column(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = message.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..MAX_RATING_STARS) {
                        val active = star <= selected
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (active) colors.yellow else colors.textSecondary.copy(alpha = 0.55f),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onSelectStars(star) }
                                .padding(2.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selected > 0) "Спасибо за оценку: $selected из $MAX_RATING_STARS" else "",
                        fontSize = 12.sp,
                        color = colors.green
                    )
                    Text(
                        text = message.time,
                        fontSize = 11.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(
    message: ChatMessage,
    onActionClick: (ChatAction) -> Unit,
    onRate: (Boolean) -> Unit
) {
    val colors = TBankTheme.colors
    val outgoing = message.sender == ChatSender.USER
    val bubbleShape = if (outgoing) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }

    if (outgoing) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 296.dp)
                    .clip(bubbleShape)
                    .background(colors.blue)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                message.attachment?.let { attachment ->
                    ChatAttachmentPreview(attachment = attachment, isOnBlueBubble = true)
                }
                Text(
                    text = message.text,
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = message.time,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp
                    )
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (message.sender == ChatSender.OPERATOR) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.blue),
                contentAlignment = Alignment.Center
            ) {
                Text("А", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Image(
                painter = painterResource(R.drawable.ic_tbank_support_avatar),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .widthIn(max = 308.dp)
                    .clip(bubbleShape)
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (message.sender == ChatSender.OPERATOR) {
                        SupportAssistantEngine.OPERATOR_DISPLAY_NAME
                    } else {
                        SupportAssistantEngine.ASSISTANT_DISPLAY_NAME
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.blue
                )

                message.title?.let { heading ->
                    Text(
                        text = heading,
                        color = colors.textPrimary,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                message.attachment?.let { attachment ->
                    ChatAttachmentPreview(attachment = attachment, isOnBlueBubble = false)
                }

                Text(
                    text = message.text,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )

                if (message.actions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        message.actions.forEach { action ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.surface)
                                    .clickable { onActionClick(action) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = action.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.blue
                                )
                            }
                        }
                    }
                }

                Text(
                    text = message.time,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            if (message.canRate) {
                Spacer(modifier = Modifier.height(4.dp))
                if (message.isHelpful == null) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Полезно?",
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onRate(true) }
                        )
                        Icon(
                            imageVector = Icons.Rounded.ThumbDown,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onRate(false) }
                        )
                    }
                } else {
                    Text(
                        text = if (message.isHelpful) "Спасибо за оценку" else "Учтём — можно позвать оператора",
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatAttachmentPreview(
    attachment: ChatAttachment,
    isOnBlueBubble: Boolean
) {
    val colors = TBankTheme.colors
    val containerColor = if (isOnBlueBubble) Color.White.copy(alpha = 0.16f) else colors.surface
    val titleColor = if (isOnBlueBubble) Color.White else colors.textPrimary
    val subtitleColor = if (isOnBlueBubble) Color.White.copy(alpha = 0.78f) else colors.textSecondary
    val icon = when (attachment.kind) {
        ChatAttachmentKind.TRANSACTION -> Icons.Rounded.ReceiptLong
        ChatAttachmentKind.CARD -> Icons.Rounded.CreditCard
        ChatAttachmentKind.DOCUMENT -> Icons.Rounded.Description
        ChatAttachmentKind.PHOTO -> Icons.Rounded.Image
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isOnBlueBubble) Color.White else colors.blue,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = attachment.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = attachment.subtitle,
                fontSize = 11.sp,
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        attachment.amountText?.let { amount ->
            Text(
                text = amount,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
        }
    }
}

@Composable
private fun TypingIndicatorBubble(isOperatorConnected: Boolean) {
    val colors = TBankTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_tbank_support_avatar),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
        )
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = if (isOperatorConnected) {
                    SupportAssistantEngine.OPERATOR_DISPLAY_NAME
                } else {
                    SupportAssistantEngine.ASSISTANT_DISPLAY_NAME
                },
                fontSize = 11.sp,
                color = colors.blue,
                modifier = Modifier.padding(start = 6.dp, bottom = 3.dp)
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 18.dp))
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(TYPING_DOT_COUNT) { idx ->
                    val dotAlpha by infiniteTransition.animateFloat(
                        initialValue = MIN_DOT_ALPHA,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = TYPING_ANIM_DURATION_MS,
                                delayMillis = idx * TYPING_PHASE_SHIFT_MS
                            ),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(colors.textSecondary)
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportQuickChip(
    label: String,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.blue,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            fontSize = 13.sp,
            color = colors.blue,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SupportInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onOpenAttach: () -> Unit,
    onVoiceClick: () -> Unit,
    onSend: () -> Unit
) {
    val colors = TBankTheme.colors
    val canSend = inputText.isNotBlank()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenAttach),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AttachFile,
                    contentDescription = null,
                    tint = colors.blue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.searchBackground)
                    .padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                if (inputText.isEmpty()) {
                    Text(
                        text = "Сообщение",
                        color = colors.textSecondary,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    textStyle = TextStyle(
                        color = colors.textPrimary,
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(colors.blue),
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (canSend) colors.blue else Color.Transparent)
                    .clickable(onClick = if (canSend) onSend else onVoiceClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (canSend) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = if (canSend) Color.White else colors.blue,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
