package com.example.tbankclone

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class PaymentFavoriteCard(
    val id: String,
    val title: String,
    val phone: String,
    val bgBrush: Brush,
    val kind: Int
)

private data class PayCategoryRowItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val opensCredits: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TBankPaymentsScreen(
    cards: List<BankCard>,
    onTransfer: (String, String, Double) -> String?,
    onOpenCredits: () -> Unit = {},
    onOpenCashWithdrawal: () -> Unit = {},
    onOpenOnlineServices: () -> Unit = {},
    onOpenCharity: () -> Unit = {},
    onOpenTransport: () -> Unit = {},
    onOpenMobileTopUp: () -> Unit = {},
    onOpenGames: () -> Unit = {},
    onOpenUtilities: () -> Unit = {},
    onOpenGosuslugi: () -> Unit = {},
    onOpenInternetTv: () -> Unit = {},
    onOpenRegularPayments: () -> Unit = {},
    onOpenPhoneTransferPicker: () -> Unit = {}
) {
    val colors = TBankTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var showTransferSheet by remember { mutableStateOf(false) }
    var prefilledPhone by remember { mutableStateOf("+7") }
    var lastStatusMessage by remember { mutableStateOf<String?>(null) }
    var expandPayCategories by remember { mutableStateOf(false) }
    var infoSheetTitle by remember { mutableStateOf<String?>(null) }
    var dismissedFavorites by remember { mutableStateOf(setOf<String>()) }

    val favoriteCards = remember(colors.surfaceElevated) {
        listOf(
            PaymentFavoriteCard(
                id = "fav_mts",
                title = "Поддержи-\nвать баланс",
                phone = AppContactsCatalog.MY_PHONE_NUMBER,
                bgBrush = Brush.verticalGradient(listOf(Color(0xFF5D0A16), Color(0xFF3E060E))),
                kind = 0
            ),
            PaymentFavoriteCard(
                id = "fav_self",
                title = "Себе",
                phone = AppContactsCatalog.MY_PHONE_NUMBER,
                bgBrush = Brush.verticalGradient(listOf(Color(0xFF0A2463), Color(0xFF071A48))),
                kind = 1
            ),
            PaymentFavoriteCard(
                id = "fav_vtb",
                title = "ВТБ\n→ Black",
                phone = AppContactsCatalog.MY_PHONE_NUMBER,
                bgBrush = Brush.verticalGradient(listOf(colors.surfaceElevated, colors.surfaceElevated)),
                kind = 2
            )
        )
    }

    val visibleFavorites = remember(favoriteCards, dismissedFavorites) {
        favoriteCards.filterNot { it.id in dismissedFavorites }
    }

    val contacts = AppContactsCatalog.quickTransferContacts

    val transferTiles = remember {
        listOf(
            Triple("Между\nсчетами", Icons.Rounded.SyncAlt, false),
            Triple("По номеру\nкарты", Icons.Rounded.CreditCard, false),
            Triple("В другую\nстрану", Icons.Rounded.Public, false),
            Triple("По рекви-\nзитам", Icons.Rounded.CurrencyRuble, false),
            Triple("Из другого\nбанка", Icons.Rounded.AccountBalance, true),
            Triple("По номеру\nдоговора", Icons.Rounded.Description, false)
        )
    }

    val primaryPayCategories = remember {
        listOf(
            PayCategoryRowItem("pay_credit", "Погашение кредитов", Icons.Rounded.CreditCard, opensCredits = true),
            PayCategoryRowItem("pay_net", "Интернет, ТВ и телефония", Icons.Rounded.Wifi),
            PayCategoryRowItem("pay_gov", "Госуслуги", Icons.Rounded.AccountBalance),
            PayCategoryRowItem("pay_jkh", "ЖКХ", Icons.Rounded.HomeWork),
            PayCategoryRowItem("pay_games", "Игры", Icons.Rounded.SportsEsports),
            PayCategoryRowItem("pay_mobile", "Мобильная связь", Icons.Rounded.Smartphone),
            PayCategoryRowItem("pay_transport", "Транспорт", Icons.Rounded.DirectionsBus),
            PayCategoryRowItem("pay_charity", "Благотворительность", Icons.Rounded.Favorite),
            PayCategoryRowItem("pay_online", "Онлайн-сервисы", Icons.Rounded.CloudDone)
        )
    }

    val extraPayCategories = remember {
        listOf(
            PayCategoryRowItem("pay_edu", "Образование", Icons.Rounded.School),
            PayCategoryRowItem("pay_travel", "Путешествия", Icons.Rounded.Flight),
            PayCategoryRowItem("pay_mlm", "Сетевой маркетинг", Icons.Rounded.ChangeHistory),
            PayCategoryRowItem("pay_wallets", "Электронные кошельки", Icons.Rounded.AccountBalanceWallet),
            PayCategoryRowItem("pay_social", "Социальные сети", Icons.Rounded.ChatBubble),
            PayCategoryRowItem("pay_ins", "Страхование", Icons.Rounded.BeachAccess),
            PayCategoryRowItem("pay_sec", "Охрана", Icons.Rounded.Security),
            PayCategoryRowItem("pay_ecom", "Интернет-магазины", Icons.Rounded.ShoppingCart),
            PayCategoryRowItem("pay_other", "Другое", Icons.Rounded.MoreHoriz)
        )
    }

    val allPayCategories = remember(primaryPayCategories, extraPayCategories) {
        primaryPayCategories + extraPayCategories
    }

    val displayedPayCategories = remember(searchQuery, expandPayCategories, primaryPayCategories, allPayCategories) {
        val trimmed = searchQuery.trim()
        when {
            trimmed.isNotEmpty() -> allPayCategories.filter { it.title.contains(trimmed, ignoreCase = true) }
            expandPayCategories -> allPayCategories
            else -> primaryPayCategories
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.searchBackground)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Поиск",
                                color = colors.textSecondary,
                                fontSize = 16.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = colors.textPrimary, fontSize = 16.sp),
                            cursorBrush = SolidColor(colors.blue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Платежи",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.blue)
                            .clickable { infoSheetTitle = "Сканер QR-кодов СБП" }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Сканировать",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        lastStatusMessage?.let { message ->
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.green.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = message,
                            color = colors.green,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = colors.green,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { lastStatusMessage = null }
                        )
                    }
                }
            }
        }

        if (searchQuery.isBlank() && visibleFavorites.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Избранное",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Все",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.blue,
                                modifier = Modifier.clickable { dismissedFavorites = emptySet() }
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(visibleFavorites, key = { it.id }) { fav ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 112.dp, height = 112.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(fav.bgBrush)
                                        .clickable {
                                            if (fav.kind == 0) {
                                                onOpenMobileTopUp()
                                            } else {
                                                prefilledPhone = fav.phone
                                                showTransferSheet = true
                                            }
                                        }
                                        .padding(11.dp)
                                ) {
                                    when (fav.kind) {
                                        0 -> Image(
                                            painter = painterResource(R.drawable.ic_logo_mts),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .align(Alignment.TopStart)
                                        )
                                        1 -> Image(
                                            painter = painterResource(R.drawable.ic_logo_vtb_circle),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .align(Alignment.TopStart)
                                        )
                                        else -> Image(
                                            painter = painterResource(R.drawable.ic_logo_vtb_black_cards),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(width = 40.dp, height = 36.dp)
                                                .align(Alignment.TopStart)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                            .clickable { dismissedFavorites = dismissedFavorites + fav.id }
                                    )

                                    Text(
                                        text = fav.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (searchQuery.isBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PaymentQuickActionPill(
                        label = "На оплату",
                        icon = Icons.Rounded.Receipt,
                        modifier = Modifier.weight(1f),
                        onClick = { infoSheetTitle = "Счета на оплату" }
                    )
                    PaymentQuickActionPill(
                        label = "Регулярные",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenRegularPayments
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Перевод по телефону",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            SbpLogoIcon()
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.searchBackground)
                                .clickable(onClick = onOpenPhoneTransferPicker)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "Введите номер или имя",
                                color = colors.textSecondary,
                                fontSize = 15.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            contacts.forEach { contact ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(74.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            prefilledPhone = contact.phone
                                            showTransferSheet = true
                                        }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Box(modifier = Modifier.size(54.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(colors.searchBackground),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = contact.initials,
                                                color = colors.textPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .align(Alignment.BottomEnd)
                                                .clip(CircleShape)
                                                .background(colors.surface)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(colors.yellow)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = contact.shortLabel,
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp,
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Переводы",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Все",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.blue,
                                modifier = Modifier.clickable {
                                    prefilledPhone = "+7"
                                    showTransferSheet = true
                                }
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(transferTiles) { (title, icon, isMultiBank) ->
                                Column(
                                    modifier = Modifier
                                        .size(width = 112.dp, height = 108.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(colors.surfaceElevated)
                                        .clickable {
                                            prefilledPhone = "+7"
                                            showTransferSheet = true
                                        }
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (isMultiBank) {
                                        Image(
                                            painter = painterResource(R.drawable.ic_logo_other_banks),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(width = 68.dp, height = 30.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = colors.blue,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Text(
                                        text = title,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = colors.surface
            ) {
                Column(modifier = Modifier.padding(vertical = 16.dp)) {
                    Text(
                        text = "Оплатить",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    displayedPayCategories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    when {
                                        category.opensCredits -> onOpenCredits()
                                        category.id == "pay_online" -> onOpenOnlineServices()
                                        category.id == "pay_charity" -> onOpenCharity()
                                        category.id == "pay_transport" -> onOpenTransport()
                                        category.id == "pay_mobile" -> onOpenMobileTopUp()
                                        category.id == "pay_games" -> onOpenGames()
                                        category.id == "pay_jkh" -> onOpenUtilities()
                                        category.id == "pay_gov" -> onOpenGosuslugi()
                                        category.id == "pay_net" -> onOpenInternetTv()
                                        else -> infoSheetTitle = category.title
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = colors.blue,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Text(
                                text = category.title,
                                fontSize = 16.sp,
                                color = colors.textPrimary
                            )
                        }
                    }

                    if (searchQuery.isBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandPayCategories = !expandPayCategories }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (expandPayCategories) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = colors.blue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = if (expandPayCategories) "Свернуть" else "Ещё",
                                fontSize = 16.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        if (searchQuery.isBlank()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Действия",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PaymentBottomActionTile(
                                title = "Запросить\nденьги",
                                icon = Icons.Rounded.ArrowCircleDown,
                                modifier = Modifier.weight(1f),
                                onClick = { infoSheetTitle = "Запросить деньги по ссылке или СБП" }
                            )
                            PaymentBottomActionTile(
                                title = "Снять\nналичные",
                                icon = Icons.Rounded.Payments,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenCashWithdrawal
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransferSheet) {
        TransferBottomSheet(
            cards = cards,
            initialPhone = prefilledPhone,
            onDismiss = { showTransferSheet = false },
            onTransfer = { cardId, phone, amount ->
                val error = onTransfer(cardId, phone, amount)
                if (error == null) {
                    lastStatusMessage = "Перевод на ${formatRubles(amount)} по СБП выполнен"
                    showTransferSheet = false
                }
                error
            }
        )
    }

    infoSheetTitle?.let { title ->
        ModalBottomSheet(
            onDismissRequest = { infoSheetTitle = null },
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
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Оплата без комиссии со счёта карты Black с моментальным подтверждением и чеком в истории операций.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { infoSheetTitle = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.yellow,
                        contentColor = Color(0xFF1C1C1E)
                    )
                ) {
                    Text("Продолжить", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PaymentQuickActionPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.blue,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PaymentBottomActionTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Column(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.blue,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = title,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun SbpLogoIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_logo_sbp),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 20.dp, height = 24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferBottomSheet(
    cards: List<BankCard>,
    initialPhone: String,
    onDismiss: () -> Unit,
    onTransfer: (String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var amountText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Перевод по СБП",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cards) { card ->
                    val isSelected = card.id == selectedCardId
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedCardId = card.id },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) colors.yellow.copy(alpha = 0.28f) else colors.surfaceElevated
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = "${card.title} •• ${card.lastFourDigits}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = formatRubles(card.balance),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }

            val matchingContacts = remember(phone) {
                val clean = phone.trim()
                val queryForSearch = if (clean == "+7") "" else clean
                AppContactsCatalog.filterContacts(queryForSearch, AppContactsCatalog.transferableContacts)
            }

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    errorMessage = null
                },
                label = { Text("Номер телефона или имя") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            if (matchingContacts.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchingContacts, key = { it.id }) { contact ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    phone = contact.phone
                                    errorMessage = null
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceElevated
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = contact.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = contact.phone,
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Сумма, ₽") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            errorMessage?.let { err ->
                Text(
                    text = err,
                    color = colors.red,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = {
                    val amount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    errorMessage = onTransfer(selectedCardId, phone, amount)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.yellow,
                    contentColor = Color(0xFF1C1C1E)
                )
            ) {
                Text(
                    text = "Перевести",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
