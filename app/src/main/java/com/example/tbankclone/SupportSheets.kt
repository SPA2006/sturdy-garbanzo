package com.example.tbankclone

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal const val ATTACH_TAB_TRANSACTIONS = 0
internal const val ATTACH_TAB_CARDS = 1
internal const val ATTACH_TAB_DOCUMENTS = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SupportAttachmentSheet(
    initialTab: Int,
    transactions: List<Transaction>,
    cards: List<BankCard>,
    onDismiss: () -> Unit,
    onPickGalleryPhoto: () -> Unit,
    onTakeCameraPhoto: () -> Unit,
    onPickFile: () -> Unit,
    onAttachTransaction: (Transaction) -> Unit,
    onAttachCard: (BankCard) -> Unit,
    onOrderDocument: (String) -> Unit
) {
    val colors = TBankTheme.colors
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val documentTemplates = remember {
        listOf(
            Pair("Справка о доступном остатке", "На русском и английском • для визы и посольства"),
            Pair("Выписка по счёту за 30 дней", "Движение средств с печатью банка"),
            Pair("Справка об отсутствии задолженности", "Актуальные данные по кредитам")
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SupportMediaPickRow(
                    label = "Выбрать фото из галереи",
                    icon = Icons.Rounded.Image,
                    onClick = {
                        onPickGalleryPhoto()
                        onDismiss()
                    }
                )
                SupportMediaPickRow(
                    label = "Сделать фото",
                    icon = Icons.Rounded.PhotoCamera,
                    onClick = {
                        onTakeCameraPhoto()
                        onDismiss()
                    }
                )
                SupportMediaPickRow(
                    label = "Выбрать файл",
                    icon = Icons.Rounded.InsertDriveFile,
                    onClick = {
                        onPickFile()
                        onDismiss()
                    }
                )
            }

            HorizontalDivider(color = colors.divider)

            Text(
                text = "Прикрепить данные банка",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.searchBackground)
                    .padding(4.dp)
            ) {
                val tabs = listOf("Операции", "Карты", "Справки")
                tabs.forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) colors.surface else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) colors.textPrimary else colors.textSecondary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    ATTACH_TAB_TRANSACTIONS -> {
                        items(transactions, key = { it.id }) { tx ->
                            val sign = if (tx.isIncome) "+" else "−"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surfaceElevated)
                                    .clickable {
                                        onAttachTransaction(tx)
                                        onDismiss()
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${tx.category} • ${tx.dateGroup}",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                Text(
                                    text = "$sign${formatRubles(tx.amount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.isIncome) colors.green else colors.textPrimary
                                )
                            }
                        }
                    }
                    ATTACH_TAB_CARDS -> {
                        items(cards, key = { it.id }) { card ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surfaceElevated)
                                    .clickable {
                                        onAttachCard(card)
                                        onDismiss()
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(card.iconBgColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CreditCard,
                                            contentDescription = null,
                                            tint = if (card.iconBgColor == Color(0xFFFFDD2D)) Color(0xFF1C1C1E) else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "${card.title} •• ${card.lastFourDigits}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = if (card.isFrozen) "Заморожена" else "Активна",
                                            fontSize = 12.sp,
                                            color = if (card.isFrozen) colors.red else colors.green
                                        )
                                    }
                                }
                                Text(
                                    text = formatRubles(card.balance),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                    ATTACH_TAB_DOCUMENTS -> {
                        items(documentTemplates) { (title, subtitle) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surfaceElevated)
                                    .clickable {
                                        onOrderDocument(title)
                                        onDismiss()
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colors.blue.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = colors.blue,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = subtitle,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SupportTicketsSheet(
    tickets: List<SupportTicket>,
    onDismiss: () -> Unit,
    onCreateTicket: (String, String) -> String?
) {
    val colors = TBankTheme.colors
    var showCreateForm by remember { mutableStateOf(false) }
    var topic by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Мои обращения",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = if (showCreateForm) "К списку" else "+ Новое",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.blue,
                    modifier = Modifier.clickable {
                        showCreateForm = !showCreateForm
                        errorText = null
                    }
                )
            }

            if (showCreateForm) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = {
                        topic = it
                        errorText = null
                    },
                    label = { Text("Тема обращения") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = {
                        details = it
                        errorText = null
                    },
                    label = { Text("Описание ситуации") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 3
                )
                errorText?.let { err ->
                    Text(
                        text = err,
                        color = colors.red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Button(
                    onClick = {
                        val err = onCreateTicket(topic, details)
                        if (err == null) {
                            topic = ""
                            details = ""
                            showCreateForm = false
                        } else {
                            errorText = err
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.yellow,
                        contentColor = Color(0xFF1C1C1E)
                    )
                ) {
                    Text(
                        text = "Создать обращение",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tickets, key = { it.id }) { ticket ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceElevated)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ticket.number} • ${ticket.dateLabel}",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ticket.status.color.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = ticket.status.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ticket.status.color
                                    )
                                }
                            }
                            Text(
                                text = ticket.topic,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = ticket.details,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SupportCallSheet(
    primaryCard: BankCard?,
    onDismiss: () -> Unit,
    onFreezePrimaryCard: () -> Unit,
    onRequestCallBack: () -> Unit
) {
    val colors = TBankTheme.colors
    val clipboard = LocalClipboardManager.current
    var copiedLabel by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Связь с банком",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            CallOptionRow(
                title = SupportAssistantEngine.SUPPORT_PHONE_FREE,
                subtitle = "Бесплатно по России • круглосуточно",
                onCopy = {
                    clipboard.setText(AnnotatedString(SupportAssistantEngine.SUPPORT_PHONE_FREE))
                    copiedLabel = "Номер ${SupportAssistantEngine.SUPPORT_PHONE_FREE} скопирован"
                }
            )
            CallOptionRow(
                title = SupportAssistantEngine.SUPPORT_PHONE_INTL,
                subtitle = "Для звонков из-за границы",
                onCopy = {
                    clipboard.setText(AnnotatedString(SupportAssistantEngine.SUPPORT_PHONE_INTL))
                    copiedLabel = "Номер ${SupportAssistantEngine.SUPPORT_PHONE_INTL} скопирован"
                }
            )

            copiedLabel?.let { note ->
                Text(
                    text = note,
                    fontSize = 12.sp,
                    color = colors.green,
                    fontWeight = FontWeight.Medium
                )
            }

            if (primaryCard != null && !primaryCard.isFrozen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.red.copy(alpha = 0.12f))
                        .clickable {
                            onFreezePrimaryCard()
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = null,
                        tint = colors.red,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Срочно заморозить ${primaryCard.title} •• ${primaryCard.lastFourDigits}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.red
                        )
                        Text(
                            text = "Если карта потеряна или подозреваете мошенников",
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onRequestCallBack()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.yellow,
                    contentColor = Color(0xFF1C1C1E)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneInTalk,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Позвать специалиста в чат",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CallOptionRow(
    title: String,
    subtitle: String,
    onCopy: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onCopy)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = colors.blue,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SupportFaqSheet(
    onDismiss: () -> Unit,
    onAskInChat: (String) -> Unit
) {
    val colors = TBankTheme.colors
    val allItems = remember { SupportAssistantEngine.faqItems() }
    val categories = remember(allItems) { listOf("Все") + allItems.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("Все") }
    var expandedId by remember { mutableStateOf<String?>(allItems.firstOrNull()?.id) }

    val visibleItems = remember(allItems, selectedCategory) {
        if (selectedCategory == "Все") allItems
        else allItems.filter { it.category == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Частые вопросы",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    val active = category == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) colors.blue else colors.surfaceElevated)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Color.White else colors.textPrimary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visibleItems, key = { it.id }) { item ->
                    val isExpanded = expandedId == item.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceElevated)
                            .clickable { expandedId = if (isExpanded) null else item.id }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.question,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.textSecondary
                            )
                        }
                        if (isExpanded) {
                            Text(
                                text = item.answer,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "Спросить в чате →",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.blue,
                                modifier = Modifier.clickable {
                                    onAskInChat(item.promptText)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportMediaPickRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.blue,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            fontSize = 16.sp,
            color = colors.textPrimary
        )
    }
}
