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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ShowcaseDetailInfo(
    val title: String,
    val description: String,
    val actionLabel: String
)

private const val HERO_BANNER_ASPECT = 1.48f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TBankMoreScreen(
    userName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenOperations: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenPartnerOffer: (PartnerOfferKind) -> Unit = {},
    onLockApp: () -> Unit
) {
    val colors = TBankTheme.colors
    var showSettingsSheet by remember { mutableStateOf(false) }
    var activeDetail by remember { mutableStateOf<ShowcaseDetailInfo?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ShowcaseGiftHeroSection(
                isDarkTheme = isDarkTheme,
                onSearchClick = { showSettingsSheet = true },
                onPickGiftClick = {
                    activeDetail = ShowcaseDetailInfo(
                        title = "Подарки близким",
                        description = "Отправьте подарочную карту, открытку с переводом или акции крупнейших компаний прямо по номеру телефона.",
                        actionLabel = "Открыть каталог подарков"
                    )
                }
            )
        }

        item {
            ShowcaseQuickActionsCard(
                onSecurityClick = onLockApp,
                onAtmsClick = {
                    activeDetail = ShowcaseDetailInfo(
                        title = "Банкоматы рядом",
                        description = "Снятие наличных без комиссии в банкоматах Т-Банка и партнёров по всей России. Бесконтактный доступ по QR и NFC.",
                        actionLabel = "Показать на карте"
                    )
                },
                onCertificatesClick = {
                    activeDetail = ShowcaseDetailInfo(
                        title = "Справки и выписки",
                        description = "Справка о доступном остатке, выписка о движении средств, справка для визы и госслужащих с электронной подписью банка.",
                        actionLabel = "Заказать справку"
                    )
                },
                onAllClick = { showSettingsSheet = true }
            )
        }

        item {
            ShowcaseFullWidthProductCard(
                title = "Накопить",
                subtitle = "Вклады, накопительные\nсчета и другие способы\nсберечь",
                drawableRes = R.drawable.img_showcase_save,
                imageWidth = 176.dp,
                imageHeight = 166.dp,
                cardHeight = 186.dp,
                onClick = onOpenOperations
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShowcaseBentoTile(
                        title = "Инвестиции",
                        drawableRes = R.drawable.img_showcase_invest,
                        cardHeight = 148.dp,
                        imageWidth = 112.dp,
                        imageHeight = 104.dp,
                        onClick = {
                            activeDetail = ShowcaseDetailInfo(
                                title = "Инвестиции",
                                description = "Акции, облигации, фонды и инвесткопилка с автоматическим округлением трат.",
                                actionLabel = "Открыть брокерский счёт"
                            )
                        }
                    )
                    ShowcaseBentoTile(
                        title = "Карты\nи устройства",
                        drawableRes = R.drawable.img_showcase_cards,
                        cardHeight = 224.dp,
                        imageWidth = 148.dp,
                        imageHeight = 136.dp,
                        onClick = {
                            activeDetail = ShowcaseDetailInfo(
                                title = "Карты и устройства",
                                description = "Дебетовые и кредитные карты, платёжные стикеры T-Pay и дополнительные карты для близких.",
                                actionLabel = "Выбрать карту"
                            )
                        }
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShowcaseBentoTile(
                        title = "Взять деньги",
                        drawableRes = R.drawable.img_showcase_borrow,
                        cardHeight = 224.dp,
                        imageWidth = 152.dp,
                        imageHeight = 142.dp,
                        onClick = onOpenCredits
                    )
                    ShowcaseBentoTile(
                        title = "Страхование",
                        drawableRes = R.drawable.img_showcase_insurance,
                        cardHeight = 148.dp,
                        imageWidth = 112.dp,
                        imageHeight = 102.dp,
                        onClick = { onOpenPartnerOffer(PartnerOfferKind.TRAVEL_INSURANCE) }
                    )
                }
            }
        }

        item {
            ShowcaseFullWidthProductCard(
                title = "Банк для близких",
                subtitle = "Совместный счёт, детская\nкарта и допкарта",
                drawableRes = R.drawable.img_showcase_family,
                imageWidth = 166.dp,
                imageHeight = 112.dp,
                cardHeight = 152.dp,
                onClick = {
                    activeDetail = ShowcaseDetailInfo(
                        title = "Банк для близких",
                        description = "Объединяйте семейный бюджет, выпускайте бесплатные дополнительные карты и карту Джуниор для детей.",
                        actionLabel = "Настроить доступ"
                    )
                }
            )
        }

        item {
            ShowcasePartnerSubscriptionsSection(onOpenOffer = onOpenPartnerOffer)
        }
    }

    if (showSettingsSheet) {
        ShowcaseSettingsSheet(
            userName = userName,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onOpenCredits = {
                showSettingsSheet = false
                onOpenCredits()
            },
            onOpenOperations = {
                showSettingsSheet = false
                onOpenOperations()
            },
            onLockApp = {
                showSettingsSheet = false
                onLockApp()
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    activeDetail?.let { info ->
        ModalBottomSheet(
            onDismissRequest = { activeDetail = null },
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
                    text = info.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = info.description,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { activeDetail = null },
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
                        text = info.actionLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ShowcaseGiftHeroSection(
    isDarkTheme: Boolean,
    onSearchClick: () -> Unit,
    onPickGiftClick: () -> Unit
) {
    val colors = TBankTheme.colors
    val heroGradient = if (isDarkTheme) {
        listOf(Color(0xFF272729), Color(0xFF1A1A1C), colors.background)
    } else {
        listOf(Color(0xFFE9ECF1), Color(0xFFF2F4F7), colors.background)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(colors = heroGradient))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Витрина",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Image(
            painter = painterResource(R.drawable.img_showcase_gift_hero),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(HERO_BANNER_ASPECT)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Когда хочется\nпорадовать близких",
            color = colors.textPrimary,
            fontSize = 26.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Отправьте подарок — яркую карту, открытку\nили акции компаний",
            color = colors.textSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onPickGiftClick,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.yellow,
                contentColor = Color(0xFF1C1C1E)
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            elevation = ButtonDefaults.buttonElevation(0.dp)
        ) {
            Text(
                text = "Выбрать подарок",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ShowcaseQuickActionsCard(
    onSecurityClick: () -> Unit,
    onAtmsClick: () -> Unit,
    onCertificatesClick: () -> Unit,
    onAllClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShowcaseQuickTile(
                label = "Безопасность",
                icon = Icons.Rounded.Shield,
                modifier = Modifier.weight(1f),
                onClick = onSecurityClick
            )
            ShowcaseQuickTile(
                label = "Банкоматы",
                icon = Icons.Rounded.LocalAtm,
                modifier = Modifier.weight(1f),
                onClick = onAtmsClick
            )
            ShowcaseQuickTile(
                label = "Справки",
                icon = Icons.Rounded.Description,
                modifier = Modifier.weight(1f),
                onClick = onCertificatesClick
            )
            ShowcaseQuickTile(
                label = "Все",
                icon = Icons.Rounded.MoreHoriz,
                modifier = Modifier.weight(1f),
                onClick = onAllClick
            )
        }
    }
}

@Composable
private fun ShowcaseQuickTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.blue,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ShowcaseFullWidthProductCard(
    title: String,
    subtitle: String,
    drawableRes: Int,
    imageWidth: Dp,
    imageHeight: Dp,
    cardHeight: Dp,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(cardHeight)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = imageWidth, height = imageHeight)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 18.dp, end = 144.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ShowcaseBentoTile(
    title: String,
    drawableRes: Int,
    cardHeight: Dp,
    imageWidth: Dp,
    imageHeight: Dp,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = imageWidth, height = imageHeight)
            )
            Text(
                text = title,
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowcaseSettingsSheet(
    userName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenOperations: () -> Unit,
    onLockApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = TBankTheme.colors
    var pushEnabled by remember { mutableStateOf(true) }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.blue.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1).uppercase(),
                        color = colors.blue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(
                        text = userName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Тариф Black • Pro",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Push-уведомления", fontSize = 15.sp, color = colors.textPrimary)
                Switch(
                    checked = pushEnabled,
                    onCheckedChange = { pushEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = colors.blue)
                )
            }

            ShowcaseSettingsRow("Кредиты и кредитный рейтинг", Icons.Rounded.AccountBalance, onOpenCredits)
            ShowcaseSettingsRow("Все операции и кэшбэк", Icons.Rounded.PieChart, onOpenOperations)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.red.copy(alpha = 0.12f))
                    .clickable(onClick = onLockApp)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.red, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Заблокировать приложение",
                    color = colors.red,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ShowcaseSettingsRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = colors.blue, modifier = Modifier.size(20.dp))
            Text(title, fontSize = 15.sp, color = colors.textPrimary)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ShowcasePartnerSubscriptionsSection(
    onOpenOffer: (PartnerOfferKind) -> Unit
) {
    val colors = TBankTheme.colors
    val offers = remember {
        listOf(
            Triple(PartnerOfferKind.START, "START", "Кэшбэк 40% • Кино"),
            Triple(PartnerOfferKind.PAKET_X5, "Пакет X5", "Кэшбэк 30% • Продукты"),
            Triple(PartnerOfferKind.YANDEX_360, "Яндекс 360", "Диск, Почта и сервисы"),
            Triple(PartnerOfferKind.KASPERSKY, "Kaspersky", "Защита устройств"),
            Triple(PartnerOfferKind.TRIPSTER, "Tripster", "Кэшбэк 5% • Экскурсии")
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Подписки и партнёры",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(offers, key = { it.first.name }) { (kind, title, subtitle) ->
                    val badgeRes = when (kind) {
                        PartnerOfferKind.YANDEX_360 -> R.drawable.img_sub_yandex360_month
                        PartnerOfferKind.KASPERSKY -> R.drawable.img_sub_kaspersky_premium
                        PartnerOfferKind.START -> R.drawable.img_sub_start_hero
                        PartnerOfferKind.PAKET_X5 -> R.drawable.img_sub_paket_x5_hero
                        PartnerOfferKind.TRIPSTER -> R.drawable.img_tripster_hero
                        PartnerOfferKind.TRAVEL_INSURANCE -> R.drawable.img_travel_insurance_hero
                    }
                    Column(
                        modifier = Modifier
                            .width(156.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceElevated)
                            .clickable { onOpenOffer(kind) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(badgeRes),
                            contentDescription = null,
                            contentScale = if (kind == PartnerOfferKind.YANDEX_360 || kind == PartnerOfferKind.KASPERSKY) {
                                ContentScale.Fit
                            } else {
                                ContentScale.Crop
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
