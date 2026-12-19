package com.example.tbankclone

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class PartnerTariffOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val details: String,
    val priceRubles: Double,
    val periodLabel: String,
    val drawableRes: Int
)

private val START_RED = Color(0xFFF62D13)
private val PAKET_BLUE = Color(0xFF0077FF)
private val PRO_LIME = Color(0xFF9DF01B)
private val PROMO_DARK_BG = Color(0xFF0E0E10)
private val PROMO_DARK_CARD = Color(0xFF1C1C1E)
private val PROMO_SECONDARY_TEXT = Color(0xFF9EA2AB)
private val PROMO_SUCCESS_GREEN = Color(0xFF4ADE80)

@Composable
fun PartnerOfferHostScreen(
    kind: PartnerOfferKind,
    cards: List<BankCard>,
    onBack: () -> Unit,
    onActivateSubscription: (String, String, Double, Int?) -> String?,
    onPayOffer: (String, String, String, Double) -> String?
) {
    when (kind) {
        PartnerOfferKind.YANDEX_360 -> Yandex360OfferScreen(
            onClose = onBack,
            onSubscribe = onActivateSubscription
        )
        PartnerOfferKind.KASPERSKY -> KasperskyOfferScreen(
            onClose = onBack,
            onSubscribe = onActivateSubscription
        )
        PartnerOfferKind.START -> StartSubscriptionScreen(
            onClose = onBack,
            onSubscribe = onActivateSubscription
        )
        PartnerOfferKind.PAKET_X5 -> PaketX5SubscriptionScreen(
            onClose = onBack,
            onSubscribe = onActivateSubscription
        )
        PartnerOfferKind.TRIPSTER -> TripsterPartnerScreen(
            cards = cards,
            onBack = onBack,
            onBookExcursion = onPayOffer
        )
        PartnerOfferKind.TRAVEL_INSURANCE -> TravelInsuranceScreen(
            cards = cards,
            onClose = onBack,
            onBuyPolicy = onPayOffer
        )
    }
}

@Composable
private fun Yandex360OfferScreen(
    onClose: () -> Unit,
    onSubscribe: (String, String, Double, Int?) -> String?
) {
    val tariffs = remember {
        listOf(
            PartnerTariffOption(
                id = "y360_month",
                title = "Яндекс 360 на месяц",
                subtitle = "Сервисы для личных дел,\nработы и учебы",
                details = "200 ГБ на Яндекс Диске, Почта без рекламы, Телемост без ограничений и автоматическая загрузка фото с телефона.",
                priceRubles = 249.0,
                periodLabel = "249 ₽ в месяц",
                drawableRes = R.drawable.img_sub_yandex360_month
            ),
            PartnerTariffOption(
                id = "y360_year",
                title = "Яндекс 360 на год",
                subtitle = "Сервисы для личных дел,\nработы и учебы",
                details = "1 ТБ на Яндекс Диске, приоритетная поддержка, Почта на собственном домене и экономия до 35% при оплате за год.",
                priceRubles = 1990.0,
                periodLabel = "1 990 ₽ в год",
                drawableRes = R.drawable.img_sub_yandex360_year
            )
        )
    }
    PartnerTariffPickerScreen(
        heading = "Выберите\nподходящий тариф",
        tariffs = tariffs,
        onClose = onClose,
        onSubscribe = onSubscribe
    )
}

@Composable
private fun KasperskyOfferScreen(
    onClose: () -> Unit,
    onSubscribe: (String, String, Double, Int?) -> String?
) {
    val tariffs = remember {
        listOf(
            PartnerTariffOption(
                id = "kasp_premium",
                title = "Kaspersky Premium",
                subtitle = "Максимальная защита\nперсональных данных\nи онлайн-платежей",
                details = "Антивирус, защита онлайн-платежей, проверка утечек данных, менеджер паролей и приоритетная поддержка 24/7.",
                priceRubles = 349.0,
                periodLabel = "349 ₽ в месяц",
                drawableRes = R.drawable.img_sub_kaspersky_premium
            ),
            PartnerTariffOption(
                id = "kasp_plus",
                title = "Kaspersky Plus",
                subtitle = "Безопасность в сети\nи защита устройств",
                details = "Защита от вирусов и фишинга, безопасный браузер для покупок и мониторинг домашней Wi-Fi сети.",
                priceRubles = 269.0,
                periodLabel = "269 ₽ в месяц",
                drawableRes = R.drawable.img_sub_kaspersky_plus
            ),
            PartnerTariffOption(
                id = "kasp_standard",
                title = "Kaspersky Standard",
                subtitle = "Защита устройств\nи скорость работы",
                details = "Базовая антивирусная защита в реальном времени и инструменты ускорения работы смартфона и ПК.",
                priceRubles = 189.0,
                periodLabel = "189 ₽ в месяц",
                drawableRes = R.drawable.img_sub_kaspersky_standard
            ),
            PartnerTariffOption(
                id = "kasp_kids",
                title = "Kaspersky Safe Kids",
                subtitle = "Цифровой помощник\nдля родителей",
                details = "Контроль экранного времени, фильтрация нежелательного контента и уведомления о геолокации ребёнка.",
                priceRubles = 129.0,
                periodLabel = "129 ₽ в месяц",
                drawableRes = R.drawable.img_sub_kaspersky_kids
            )
        )
    }
    PartnerTariffPickerScreen(
        heading = "Выберите свой уровень\nзащиты",
        tariffs = tariffs,
        onClose = onClose,
        onSubscribe = onSubscribe
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PartnerTariffPickerScreen(
    heading: String,
    tariffs: List<PartnerTariffOption>,
    onClose: () -> Unit,
    onSubscribe: (String, String, Double, Int?) -> String?
) {
    val colors = TBankTheme.colors
    var selectedTariff by remember { mutableStateOf<PartnerTariffOption?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = colors.blue
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "tariff_heading") {
                Text(
                    text = heading,
                    fontSize = 28.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            statusBanner?.let { banner ->
                item(key = "tariff_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.green.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = banner,
                            color = colors.green,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            items(tariffs, key = { it.id }) { tariff ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { selectedTariff = tariff },
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(tariff.drawableRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(width = 148.dp, height = 158.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(start = 18.dp, top = 18.dp, bottom = 18.dp, end = 146.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = tariff.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = tariff.subtitle,
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(colors.surfaceElevated)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "К деталям",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.blue
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTariff?.let { tariff ->
        ModalBottomSheet(
            onDismissRequest = { selectedTariff = null },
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(tariff.drawableRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp)
                    )
                    Column {
                        Text(
                            text = tariff.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = tariff.periodLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.blue
                        )
                    }
                }

                Text(
                    text = tariff.details,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )

                Button(
                    onClick = {
                        val err = onSubscribe(tariff.title, tariff.periodLabel, tariff.priceRubles, null)
                        statusBanner = err ?: "Подписка «${tariff.title}» добавлена в Регулярные платежи"
                        selectedTariff = null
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
                        text = "Подключить за ${formatRubles(tariff.priceRubles)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StartSubscriptionScreen(
    onClose: () -> Unit,
    onSubscribe: (String, String, Double, Int?) -> String?
) {
    var statusText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PROMO_DARK_BG)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 132.dp)
        ) {
            item(key = "start_hero") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(R.drawable.img_sub_start_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, PROMO_DARK_BG)
                                )
                            )
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }

            item(key = "start_copy") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Оригинальные\nпроекты и премьеры",
                        fontSize = 27.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Без доплат и рекламы",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            statusText?.let { banner ->
                item(key = "start_status") {
                    PartnerPromoStatusBanner(text = banner)
                }
            }

            item(key = "start_cards") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PartnerCashbackProCard(
                        cashbackTitle = "Кэшбэк 40%",
                        accentColor = START_RED
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = PROMO_DARK_CARD
                    ) {
                        PartnerBenefitListRow(
                            icon = Icons.Rounded.PlayArrow,
                            accentColor = START_RED,
                            title = "100+ эксклюзивных фильмов\nи сериалов START",
                            subtitle = "С ранним доступом к премьерам",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        PartnerBottomCtaBar(
            buttonLabel = "К подключению",
            footnote = "месяц бесплатно, потом 499 ₽ в месяц",
            buttonColor = START_RED,
            onClick = {
                val err = onSubscribe("START", "Месяц бесплатно, потом 499 ₽/мес", 499.0, null)
                statusText = err ?: "Подписка START подключена (первый месяц бесплатно)"
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun PaketX5SubscriptionScreen(
    onClose: () -> Unit,
    onSubscribe: (String, String, Double, Int?) -> String?
) {
    var statusText by remember { mutableStateOf<String?>(null) }

    val benefits = remember {
        listOf(
            Triple(Icons.Rounded.ShoppingBasket, "5% кэшбэка на карту Х5 Клуба", "За покупки в магазинах и онлайн"),
            Triple(Icons.Rounded.Verified, "10 любимых категорий\nкаждый месяц", "С кэшбэком до 20%"),
            Triple(Icons.Rounded.ShoppingCart, "6 бесплатных доставок\nв месяц", "По 3 из Пятёрочки и Перекрёстка"),
            Triple(Icons.Rounded.LocalCafe, "20% кэшбэк на выпечку и\nготовую еду", "В Пятёрочке и Перекрёстке")
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PROMO_DARK_BG)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 132.dp)
        ) {
            item(key = "paket_hero") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(R.drawable.img_sub_paket_x5_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(106.dp)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color(0xFF5A9BFF)
                        )
                    }
                }
            }

            item(key = "paket_heading") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Скидки по-новому",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Экономьте до 5 000 ₽ в месяц на покупках\nв Пятёрочке и Перекрёстке",
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            statusText?.let { banner ->
                item(key = "paket_status") {
                    PartnerPromoStatusBanner(text = banner)
                }
            }

            item(key = "paket_cards") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PartnerCashbackProCard(
                        cashbackTitle = "Кэшбэк 30%",
                        accentColor = PAKET_BLUE
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = PROMO_DARK_CARD
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            benefits.forEach { (icon, title, subtitle) ->
                                PartnerBenefitListRow(
                                    icon = icon,
                                    accentColor = PAKET_BLUE,
                                    title = title,
                                    subtitle = subtitle
                                )
                            }
                        }
                    }
                }
            }
        }

        PartnerBottomCtaBar(
            buttonLabel = "Подключить бесплатно",
            footnote = "месяц бесплатно, потом 199 ₽ в месяц",
            buttonColor = PAKET_BLUE,
            onClick = {
                val err = onSubscribe("Пакет X5", "Месяц бесплатно, потом 199 ₽/мес", 199.0, null)
                statusText = err ?: "Сервис «Пакет X5» подключён бесплатно на 1 месяц"
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun PartnerCashbackProCard(
    cashbackTitle: String,
    accentColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = PROMO_DARK_CARD
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cashbackTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = "Каждый месяц",
                    fontSize = 13.sp,
                    color = PROMO_SECONDARY_TEXT
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PRO_LIME)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PRO",
                    color = Color(0xFF141416),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun PartnerBenefitListRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = PROMO_SECONDARY_TEXT
            )
        }
    }
}

@Composable
private fun PartnerPromoStatusBanner(text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF00B92D).copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            color = PROMO_SUCCESS_GREEN,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun PartnerBottomCtaBar(
    buttonLabel: String,
    footnote: String,
    buttonColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PROMO_DARK_BG)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp)
        ) {
            Text(buttonLabel, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(
            text = footnote,
            fontSize = 13.sp,
            color = PROMO_SECONDARY_TEXT
        )
    }
}
