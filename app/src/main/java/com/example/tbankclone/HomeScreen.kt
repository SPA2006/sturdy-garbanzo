package com.example.tbankclone

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val QUICK_TOPUP_SMALL = 1_000.0
private const val QUICK_TOPUP_MID = 5_000.0
private const val QUICK_TOPUP_LARGE = 15_000.0
private const val CARD_LIMIT_BADGE_AMOUNT = 600.0

@Composable
fun TBankHomeScreen(
    userName: String,
    isDarkTheme: Boolean,
    totalSpent: Double,
    totalCashback: Int,
    spendingSegments: List<SpendingSegment>,
    cards: List<BankCard>,
    transactions: List<Transaction>,
    loans: List<ActiveLoan>,
    onToggleTheme: () -> Unit,
    onCardClick: (String) -> Unit,
    onTopUpCard: (String, Double) -> Unit,
    onOperationsClick: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenCity: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenNewProduct: () -> Unit
) {
    val colors = TBankTheme.colors
    var showSearchSheet by remember { mutableStateOf(false) }
    var showAccountsSheet by remember { mutableStateOf(false) }
    var showTopUpSheet by remember { mutableStateOf(false) }
    var showQrSheet by remember { mutableStateOf(false) }
    var showTPaySheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    val primaryCard = cards.firstOrNull()
    val savingsCard = cards.getOrNull(1)
    val extraCards = remember(cards) { cards.drop(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HomeTopHeaderRow(
                userInitial = userName.take(1).uppercase(),
                onProfileClick = { showProfileSheet = true },
                onSearchClick = { showSearchSheet = true },
                onGiftClick = onOpenCity
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (primaryCard != null) {
                    HomePrimaryCardTile(
                        card = primaryCard,
                        modifier = Modifier.weight(1f),
                        onClick = { onCardClick(primaryCard.id) }
                    )
                }
                HomeMainAccountsTile(
                    accountsCount = cards.size,
                    modifier = Modifier.weight(1f),
                    onClick = { showAccountsSheet = true }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HomeCircularActionButton(
                    label = "Пополнить",
                    icon = Icons.Rounded.Add,
                    onClick = { showTopUpSheet = true }
                )
                HomeCircularActionButton(
                    label = "Сканировать",
                    icon = Icons.Rounded.CropFree,
                    onClick = { showQrSheet = true }
                )
                HomeCircularActionButton(
                    label = "Перевести",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onOpenPayments
                )
                HomeCircularActionButton(
                    label = "T-Pay",
                    icon = Icons.Rounded.Contactless,
                    onClick = { showTPaySheet = true }
                )
            }
        }

        item {
            HomeOperationsBannerCard(
                totalSpent = totalSpent,
                segments = spendingSegments,
                onClick = onOperationsClick
            )
        }

        item {
            HomeCashbackBannerCard(
                totalCashback = totalCashback,
                onClick = onOperationsClick
            )
        }

        savingsCard?.let { savings ->
            item {
                HomeSavingsCard(
                    card = savings,
                    onClick = { onCardClick(savings.id) }
                )
            }
        }

        items(extraCards, key = { it.id }) { card ->
            TBankAccountCard(card = card, onClick = { onCardClick(card.id) })
        }

        item {
            HomeCreditsWidgetCard(
                loans = loans,
                onClick = onOpenCredits
            )
        }

        item {
            Button(
                onClick = onOpenNewProduct,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.yellow,
                    contentColor = Color(0xFF1C1C1E)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    text = "Открыть новый счёт или продукт",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showSearchSheet) {
        HomeGlobalSearchSheet(
            cards = cards,
            transactions = transactions,
            onDismiss = { showSearchSheet = false },
            onOpenCard = { cardId ->
                showSearchSheet = false
                onCardClick(cardId)
            },
            onOpenOperations = {
                showSearchSheet = false
                onOperationsClick()
            },
            onOpenCredits = {
                showSearchSheet = false
                onOpenCredits()
            }
        )
    }

    if (showAccountsSheet) {
        HomeAccountsSheet(
            cards = cards,
            onDismiss = { showAccountsSheet = false },
            onSelectCard = { cardId ->
                showAccountsSheet = false
                onCardClick(cardId)
            },
            onOpenNewProduct = {
                showAccountsSheet = false
                onOpenNewProduct()
            }
        )
    }

    if (showTopUpSheet && primaryCard != null) {
        HomeQuickTopUpSheet(
            card = primaryCard,
            onDismiss = { showTopUpSheet = false },
            onConfirmAmount = { amount ->
                onTopUpCard(primaryCard.id, amount)
                showTopUpSheet = false
            }
        )
    }

    if (showQrSheet) {
        HomeSimpleActionSheet(
            title = "Сканер QR-кодов",
            description = "Наведите камеру на QR-код СБП на чеке или терминале для мгновенной оплаты без комиссии.",
            buttonLabel = "Перейти к переводам",
            icon = Icons.Rounded.QrCodeScanner,
            onDismiss = { showQrSheet = false },
            onPrimaryClick = {
                showQrSheet = false
                onOpenPayments()
            }
        )
    }

    if (showTPaySheet && primaryCard != null) {
        HomeSimpleActionSheet(
            title = "T-Pay готов к оплате",
            description = "Поднесите смартфон к терминалу. Оплата пройдёт с карты ${primaryCard.title} •• ${primaryCard.lastFourDigits} (${formatRubles(primaryCard.balance)}).",
            buttonLabel = "Открыть карту",
            icon = Icons.Rounded.Contactless,
            onDismiss = { showTPaySheet = false },
            onPrimaryClick = {
                showTPaySheet = false
                onCardClick(primaryCard.id)
            }
        )
    }

    if (showProfileSheet) {
        HomeProfileQuickSheet(
            userName = userName,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onDismiss = { showProfileSheet = false }
        )
    }
}

@Composable
private fun HomeTopHeaderRow(
    userInitial: String,
    onProfileClick: () -> Unit,
    onSearchClick: () -> Unit,
    onGiftClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(onClick = onProfileClick)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(colors.searchBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userInitial,
                    color = colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(colors.limeBadge),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.limeBadgeContent)
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.searchBackground)
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Поиск",
                color = colors.textSecondary,
                fontSize = 16.sp
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.purpleContainer)
                .clickable(onClick = onGiftClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = colors.purpleAccent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HomePrimaryCardTile(
    card: BankCard,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = modifier
            .height(148.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                TBankBlackMiniCard()
                Box(
                    modifier = Modifier
                        .border(1.dp, colors.divider, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = formatRubles(CARD_LIMIT_BADGE_AMOUNT),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = formatRubles(card.balance),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (card.isFrozen) "${card.title} • Заморожена" else card.title,
                    fontSize = 14.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeMainAccountsTile(
    accountsCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = modifier
            .height(148.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    TBankAccountsBarsIcon(tint = colors.textSecondary)
                }
                Text(
                    text = "$accountsCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
            }
            Text(
                text = "Основные\nсчета",
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun HomeCircularActionButton(
    label: String,
    icon: ImageVector,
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
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.textPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeOperationsBannerCard(
    totalSpent: Double,
    segments: List<SpendingSegment>,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    val barHeights = remember(segments) {
        val raw = segments.take(3).map { it.fraction }
        if (raw.size == 3) {
            val sorted = raw.sorted()
            listOf(
                (28 + sorted[0] * 30).dp,
                (40 + sorted[1] * 26).dp,
                (52 + sorted[2] * 20).dp
            )
        } else {
            listOf(30.dp, 46.dp, 60.dp)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Операции",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Траты в декабре ${formatRubles(totalSpent)}",
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                CategoryMiniBarColumn(
                    height = barHeights[0],
                    bgColor = Color(0xFF332645),
                    iconColor = Color(0xFFB388FF),
                    icon = Icons.Rounded.LaptopMac
                )
                CategoryMiniBarColumn(
                    height = barHeights[1],
                    bgColor = Color(0xFF1F2B47),
                    iconColor = Color(0xFF60A5FA),
                    icon = Icons.Rounded.Smartphone
                )
                CategoryMiniBarColumn(
                    height = barHeights[2],
                    bgColor = Color(0xFF1A3A38),
                    iconColor = Color(0xFF2DD4BF),
                    icon = Icons.Rounded.Percent
                )
            }
        }
    }
}

@Composable
private fun CategoryMiniBarColumn(
    height: Dp,
    bgColor: Color,
    iconColor: Color,
    icon: ImageVector
) {
    Box(
        modifier = Modifier
            .width(27.dp)
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(iconColor.copy(alpha = 0.28f), bgColor)
                )
            )
            .border(0.75.dp, iconColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
            .padding(bottom = 6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun HomeCashbackBannerCard(
    totalCashback: Int,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Кэшбэк\nи бонусы",
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "+$totalCashback ₽ в декабре",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomePartnerEmblemTile(kind = 0)
                HomePartnerEmblemTile(kind = 1)
                HomePartnerEmblemTile(kind = 2)
            }
        }
    }
}

@Composable
private fun HomeSavingsCard(
    card: BankCard,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.blue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Savings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = formatRubles(card.balance),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Накопления",
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeGlobalSearchSheet(
    cards: List<BankCard>,
    transactions: List<Transaction>,
    onDismiss: () -> Unit,
    onOpenCard: (String) -> Unit,
    onOpenOperations: () -> Unit,
    onOpenCredits: () -> Unit
) {
    val colors = TBankTheme.colors
    var query by remember { mutableStateOf("") }
    val matchedCards = remember(cards, query) {
        if (query.isBlank()) cards
        else cards.filter { it.title.contains(query.trim(), ignoreCase = true) }
    }
    val matchedTx = remember(transactions, query) {
        if (query.isBlank()) transactions.take(4)
        else transactions.filter {
            it.title.contains(query.trim(), ignoreCase = true) ||
                it.category.contains(query.trim(), ignoreCase = true)
        }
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
                text = "Поиск по приложению",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(colors.searchBackground)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Счета, операции, кредиты", color = colors.textSecondary, fontSize = 15.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(colors.blue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matchedCards, key = { it.id }) { card ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .clickable { onOpenCard(card.id) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${card.title} •• ${card.lastFourDigits}", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                        Text(formatRubles(card.balance), color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                if ("кредит".contains(query.trim(), ignoreCase = true) || "рейтинг".contains(query.trim(), ignoreCase = true)) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surfaceElevated)
                                .clickable(onClick = onOpenCredits)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Кредиты и рейтинг", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            Text("Открыть →", color = colors.blue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                items(matchedTx, key = { it.id }) { tx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .clickable(onClick = onOpenOperations)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(tx.title, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(tx.category, color = colors.textSecondary, fontSize = 12.sp)
                        }
                        Text(formatRubles(tx.amount), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeAccountsSheet(
    cards: List<BankCard>,
    onDismiss: () -> Unit,
    onSelectCard: (String) -> Unit,
    onOpenNewProduct: () -> Unit
) {
    val colors = TBankTheme.colors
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
                text = "Основные счета",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            cards.forEach { card ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceElevated)
                        .clickable { onSelectCard(card.id) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(card.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text("•• ${card.lastFourDigits}", fontSize = 12.sp, color = colors.textSecondary)
                    }
                    Text(formatRubles(card.balance), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }
            }
            Button(
                onClick = onOpenNewProduct,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.yellow, contentColor = Color(0xFF1C1C1E))
            ) {
                Text("Открыть новый счёт", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeQuickTopUpSheet(
    card: BankCard,
    onDismiss: () -> Unit,
    onConfirmAmount: (Double) -> Unit
) {
    val colors = TBankTheme.colors
    val presets = listOf(QUICK_TOPUP_SMALL, QUICK_TOPUP_MID, QUICK_TOPUP_LARGE)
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
                text = "Пополнить ${card.title}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = "Мгновенное пополнение по СБП без комиссии",
                fontSize = 13.sp,
                color = colors.textSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                presets.forEach { amount ->
                    Button(
                        onClick = { onConfirmAmount(amount) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.yellow,
                            contentColor = Color(0xFF1C1C1E)
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text("+${amount.toInt()} ₽", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeSimpleActionSheet(
    title: String,
    description: String,
    buttonLabel: String,
    icon: ImageVector,
    onDismiss: () -> Unit,
    onPrimaryClick: () -> Unit
) {
    val colors = TBankTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.blue.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.blue, modifier = Modifier.size(28.dp))
            }
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(description, fontSize = 14.sp, lineHeight = 20.sp, color = colors.textSecondary)
            Button(
                onClick = onPrimaryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.yellow, contentColor = Color(0xFF1C1C1E))
            ) {
                Text(buttonLabel, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeProfileQuickSheet(
    userName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = TBankTheme.colors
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
            Text(userName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Тёмная тема", fontSize = 15.sp, color = colors.textPrimary)
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleTheme() },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = colors.blue)
                )
            }
        }
    }
}
