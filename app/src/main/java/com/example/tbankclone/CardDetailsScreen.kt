package com.example.tbankclone

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(
    card: BankCard,
    transactions: List<Transaction>,
    onBack: () -> Unit,
    onToggleFreeze: () -> Unit,
    onTopUp: () -> Unit,
    onOpenTransfer: () -> Unit
) {
    val colors = TBankTheme.colors
    var showRequisitesSheet by remember { mutableStateOf(false) }
    var onlinePaymentsEnabled by remember { mutableStateOf(true) }
    var contactlessEnabled by remember { mutableStateOf(true) }
    val groupedTransactions = remember(transactions) {
        transactions.groupBy { it.dateGroup }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = card.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = formatRubles(card.balance),
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                BigVisualBankCard(card = card, onClick = { showRequisitesSheet = true })
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CardCircleAction(
                        label = "Пополнить",
                        icon = Icons.Rounded.Add,
                        containerColor = colors.blue,
                        iconTint = Color.White,
                        onClick = onTopUp
                    )
                    CardCircleAction(
                        label = "Перевести",
                        icon = Icons.Rounded.SwapHoriz,
                        containerColor = colors.surface,
                        iconTint = colors.textPrimary,
                        onClick = onOpenTransfer
                    )
                    CardCircleAction(
                        label = if (card.isFrozen) "Разморозить" else "Заморозить",
                        icon = Icons.Rounded.AcUnit,
                        containerColor = if (card.isFrozen) colors.blue else colors.surface,
                        iconTint = if (card.isFrozen) Color.White else colors.textPrimary,
                        onClick = onToggleFreeze
                    )
                    CardCircleAction(
                        label = "Реквизиты",
                        icon = Icons.Rounded.CreditCard,
                        containerColor = colors.surface,
                        iconTint = colors.textPrimary,
                        onClick = { showRequisitesSheet = true }
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        CardSettingToggleRow(
                            title = "Покупки в интернете",
                            icon = Icons.Rounded.Language,
                            checked = onlinePaymentsEnabled,
                            onCheckedChange = { onlinePaymentsEnabled = it }
                        )
                        HorizontalDivider(
                            color = colors.divider,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        CardSettingToggleRow(
                            title = "Бесконтактная оплата",
                            icon = Icons.Rounded.Contactless,
                            checked = contactlessEnabled,
                            onCheckedChange = { contactlessEnabled = it }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "История операций",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            groupedTransactions.forEach { (dateLabel, itemsForDate) ->
                item {
                    Text(
                        text = dateLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                }
                items(itemsForDate) { tx ->
                    TBankTransactionRow(transaction = tx)
                }
            }
        }
    }

    if (showRequisitesSheet) {
        RequisitesBottomSheet(
            card = card,
            onDismiss = { showRequisitesSheet = false }
        )
    }
}

@Composable
fun BigVisualBankCard(card: BankCard, onClick: () -> Unit) {
    val contentColor = if (card.isDark || card.isFrozen) Color.White else Color(0xFF1C1C1E)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.62f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        TBankBigCardBackdrop(
            isDark = card.isDark,
            isFrozen = card.isFrozen
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .alpha(if (card.isFrozen) 0.78f else 1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFFFDD2D)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "T",
                            color = Color(0xFF1C1C1E),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                    Text(
                        text = card.title,
                        color = contentColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (card.isFrozen) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Заморожена",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TBankEmvChipArtwork(isDarkCard = card.isDark || card.isFrozen)
                Icon(
                    imageVector = Icons.Rounded.Contactless,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.65f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = formatRubles(card.balance),
                    color = contentColor,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "•••• ${card.lastFourDigits}",
                        color = contentColor.copy(alpha = 0.85f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "МИР",
                        color = contentColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CardCircleAction(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = colors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun CardSettingToggleRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.blue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                color = colors.textPrimary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.blue
            )
        )
    }
}

@Composable
fun TBankTransactionRow(transaction: Transaction) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (transaction.isIncome) colors.green.copy(alpha = 0.15f)
                            else colors.surfaceElevated
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (transaction.isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = if (transaction.isIncome) colors.green else colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = transaction.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = transaction.category,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                val sign = if (transaction.isIncome) "+" else "−"
                Text(
                    text = "$sign${formatRubles(transaction.amount)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (transaction.isIncome) colors.green else colors.textPrimary
                )
                if (transaction.cashback > 0) {
                    Text(
                        text = "+${transaction.cashback.toInt()} ₽",
                        fontSize = 12.sp,
                        color = colors.green,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequisitesBottomSheet(card: BankCard, onDismiss: () -> Unit) {
    val colors = TBankTheme.colors
    val clipboard = LocalClipboardManager.current
    var showCvv by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Реквизиты карты",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            RequisiteField(
                label = "Номер карты",
                value = card.fullNumber,
                onCopy = { clipboard.setText(AnnotatedString(card.fullNumber.replace(" ", ""))) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    RequisiteField(
                        label = "Срок действия",
                        value = card.expiry,
                        onCopy = { clipboard.setText(AnnotatedString(card.expiry)) }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    RequisiteField(
                        label = "CVV / CVC",
                        value = if (showCvv) card.cvv else "•••",
                        onCopy = { showCvv = !showCvv },
                        isToggleIcon = true
                    )
                }
            }
        }
    }
}

@Composable
fun RequisiteField(
    label: String,
    value: String,
    onCopy: () -> Unit,
    isToggleIcon: Boolean = false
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
            Text(text = label, fontSize = 12.sp, color = colors.textSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
        Icon(
            imageVector = if (isToggleIcon) Icons.Rounded.Visibility else Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = colors.blue,
            modifier = Modifier.size(18.dp)
        )
    }
}
