package com.example.tbankclone

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class TravelRegion(
    val label: String,
    val dailyBaseRubles: Double
) {
    RUSSIA("Россия", 115.0),
    SCHENGEN("Шенген", 230.0),
    WORLDWIDE("Весь мир", 340.0)
}

object TravelInsuranceCalculator {
    const val MIN_TRIP_DAYS = 1
    const val MAX_TRIP_DAYS = 90
    const val ACTIVE_SPORT_MULTIPLIER = 1.45
    const val BAGGAGE_DAILY_ADDON_RUBLES = 45.0

    fun calculatePolicyPrice(
        region: TravelRegion,
        days: Int,
        includeActiveSport: Boolean,
        includeBaggageProtection: Boolean
    ): Double {
        val clampedDays = days.coerceIn(MIN_TRIP_DAYS, MAX_TRIP_DAYS)
        var dailyRate = region.dailyBaseRubles
        if (includeActiveSport) {
            dailyRate *= ACTIVE_SPORT_MULTIPLIER
        }
        if (includeBaggageProtection) {
            dailyRate += BAGGAGE_DAILY_ADDON_RUBLES
        }
        return LoanCalculator.roundMoney(dailyRate * clampedDays)
    }
}

private data class TripsterExcursion(
    val id: String,
    val city: String,
    val title: String,
    val duration: String,
    val priceRubles: Double,
    val rating: String
)

private val TRIPSTER_GREEN = Color(0xFF83E578)
private val TRIPSTER_CHECK_GREEN = Color(0xFF2E8B24)
private val TRAVEL_DARK_SURFACE = Color(0xFF141416)
private val TRAVEL_HERO_WHITE = Color(0xFFF5F5F5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TripsterPartnerScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onBookExcursion: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var query by remember { mutableStateOf("") }
    var submittedQuery by remember { mutableStateOf("") }
    var photoIndex by remember { mutableIntStateOf(0) }
    var selectedExcursion by remember { mutableStateOf<TripsterExcursion?>(null) }
    var bookingStatus by remember { mutableStateOf<String?>(null) }

    val photoLocations = remember {
        listOf("Мурманская область", "Царское Село", "Карелия")
    }

    val excursions = remember {
        listOf(
            TripsterExcursion("trp_1", "Мурманская область", "Охота за северным сиянием и Териберка", "6 часов", 6500.0, "4.95"),
            TripsterExcursion("trp_2", "Санкт-Петербург", "Царское Село и Янтарная комната без очередей", "5 часов", 3900.0, "4.92"),
            TripsterExcursion("trp_3", "Москва", "Тайные дворы и особняки Замоскворечья", "2,5 часа", 2200.0, "4.89"),
            TripsterExcursion("trp_4", "Казань", "Огни вечерней Казани и Кремль с историком", "3 часа", 2800.0, "4.94")
        )
    }

    val displayedExcursions = remember(submittedQuery, excursions) {
        val trimmed = submittedQuery.trim()
        if (trimmed.isEmpty()) excursions
        else excursions.filter {
            it.city.contains(trimmed, ignoreCase = true) ||
                it.title.contains(trimmed, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TRAVEL_DARK_SURFACE)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = colors.blue
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Tripster — Необычные экскурсии",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "tripster_tbank_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TBankNavShieldIcon(
                        tint = colors.yellow,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.yellow)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Кэшбэк 5%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1C1E)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "с картами Т-Банка",
                            fontSize = 12.sp,
                            color = Color(0xFF4B5563)
                        )
                    }
                }
            }

            item(key = "tripster_aurora_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(412.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_tripster_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x99124354))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color(0xFF1F2937),
                                modifier = Modifier.size(20.dp)
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "царское село",
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 15.sp
                                    )
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = Color(0xFF111827), fontSize = 15.sp),
                                    cursorBrush = SolidColor(TRIPSTER_CHECK_GREEN),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Button(
                                onClick = { submittedQuery = query },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TRIPSTER_GREEN,
                                    contentColor = Color(0xFF111827)
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Text("Искать", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "На фото",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = photoLocations[photoIndex],
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier.clickable {
                                        query = photoLocations[photoIndex]
                                        submittedQuery = photoLocations[photoIndex]
                                    }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable {
                                            photoIndex = (photoIndex - 1 + photoLocations.size) % photoLocations.size
                                        }
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable {
                                            photoIndex = (photoIndex + 1) % photoLocations.size
                                        }
                                )
                            }
                        }
                    }
                }
            }

            bookingStatus?.let { msg ->
                item(key = "tripster_booking_status") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE7F7EA)
                    ) {
                        Text(
                            text = msg,
                            color = TRIPSTER_CHECK_GREEN,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item(key = "tripster_benefits") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    TripsterBenefitRow("Форматы впечатлений для любого настроения", Icons.Rounded.DoneAll)
                    TripsterBenefitRow("Увлечённые гиды с живыми историями", Icons.Rounded.FavoriteBorder)
                    TripsterBenefitRow("Интересное в путешествиях и рядом с домом", Icons.Rounded.Public)
                }
            }

            item(key = "tripster_list_title") {
                Text(
                    text = if (submittedQuery.isBlank()) "Популярные экскурсии" else "Результаты поиска",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }

            items(displayedExcursions, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { selectedExcursion = item },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF3F4F6)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.city} • ${item.duration}",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                            Text(
                                text = "★ ${item.rating}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TRIPSTER_CHECK_GREEN
                            )
                        }
                        Text(
                            text = item.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = "${formatRubles(item.priceRubles)} • Кэшбэк 5%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TRIPSTER_CHECK_GREEN
                        )
                    }
                }
            }
        }
    }

    selectedExcursion?.let { exc ->
        var selectedCardId by remember(exc.id) { mutableStateOf(cards.firstOrNull()?.id ?: "") }
        var errorText by remember(exc.id) { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { selectedExcursion = null },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = exc.title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "${exc.city} • ${exc.duration} • Кэшбэк 5% с картой Т-Банка",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
                CardPickerRow(
                    cards = cards,
                    selectedCardId = selectedCardId,
                    onSelectCard = {
                        selectedCardId = it
                        errorText = null
                    }
                )
                errorText?.let { err ->
                    Text(err, color = colors.red, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = {
                        val err = onBookExcursion(selectedCardId, "Tripster • ${exc.city}", "Путешествия", exc.priceRubles)
                        if (err == null) {
                            bookingStatus = "Забронировано: ${exc.title} (${formatRubles(exc.priceRubles)})"
                            selectedExcursion = null
                        } else {
                            errorText = err
                        }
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
                    Text("Оплатить ${formatRubles(exc.priceRubles)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TripsterBenefitRow(text: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            lineHeight = 21.sp,
            color = Color(0xFF111827),
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TRIPSTER_CHECK_GREEN,
            modifier = Modifier.size(24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TravelInsuranceScreen(
    cards: List<BankCard>,
    onClose: () -> Unit,
    onBuyPolicy: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var showCalculatorSheet by remember { mutableStateOf(false) }
    var showTermsSheet by remember { mutableStateOf(false) }
    var purchasedSummary by remember { mutableStateOf<String?>(null) }

    val features = remember {
        listOf(
            R.drawable.ic_ti_sport to "Покрывает спорт и активный\nотдых в России и за рубежом",
            R.drawable.ic_ti_medkit to "В экстренных случаях\nвсе заботы по лечению берем\nна себя",
            R.drawable.ic_ti_umbrella to "Оплатим лекарства и лечение,\nвключая стоматологию",
            R.drawable.ic_ti_baggage to "Допзащита при потере багажа\nили документов"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TRAVEL_DARK_SURFACE)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            item(key = "ti_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TRAVEL_HERO_WHITE)
                        .statusBarsPadding()
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_travel_insurance_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color(0xFF4A7FE0)
                        )
                    }
                }
            }

            item(key = "ti_body") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Страхование\nпутешественников",
                        fontSize = 29.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    purchasedSummary?.let { summary ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF00B92D).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = summary,
                                color = Color(0xFF4ADE80),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    features.forEach { (iconRes, description) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = description,
                                fontSize = 16.sp,
                                lineHeight = 21.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(
                        text = "Нажимая «Рассчитать цену», вы принимаете условия",
                        fontSize = 13.sp,
                        color = Color(0xFF9EA2AB),
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clickable { showTermsSheet = true }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(TRAVEL_DARK_SURFACE)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = { showCalculatorSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.yellow,
                    contentColor = Color(0xFF1C1C1E)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Рассчитать цену", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showCalculatorSheet) {
        var region by remember { mutableStateOf(TravelRegion.SCHENGEN) }
        var daysFloat by remember { mutableFloatStateOf(7f) }
        var activeSport by remember { mutableStateOf(false) }
        var baggage by remember { mutableStateOf(true) }
        var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
        var errorText by remember { mutableStateOf<String?>(null) }

        val tripDays = daysFloat.roundToInt()
        val policyPrice = TravelInsuranceCalculator.calculatePolicyPrice(
            region = region,
            days = tripDays,
            includeActiveSport = activeSport,
            includeBaggageProtection = baggage
        )

        ModalBottomSheet(
            onDismissRequest = { showCalculatorSheet = false },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Расчёт полиса",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TravelRegion.entries.forEach { option ->
                        val active = option == region
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) colors.blue else colors.surfaceElevated)
                                .clickable { region = option }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else colors.textPrimary
                            )
                        }
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Длительность поездки", fontSize = 14.sp, color = colors.textSecondary)
                        Text("$tripDays дн.", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    }
                    Slider(
                        value = daysFloat,
                        onValueChange = { daysFloat = it },
                        valueRange = 3f..30f,
                        colors = SliderDefaults.colors(thumbColor = colors.yellow, activeTrackColor = colors.yellow)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Активный спорт", fontSize = 15.sp, color = colors.textPrimary)
                    Switch(checked = activeSport, onCheckedChange = { activeSport = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Защита багажа и документов", fontSize = 15.sp, color = colors.textPrimary)
                    Switch(checked = baggage, onCheckedChange = { baggage = it })
                }

                CardPickerRow(
                    cards = cards,
                    selectedCardId = selectedCardId,
                    onSelectCard = {
                        selectedCardId = it
                        errorText = null
                    }
                )

                errorText?.let { err ->
                    Text(err, color = colors.red, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }

                Button(
                    onClick = {
                        val err = onBuyPolicy(
                            selectedCardId,
                            "Страхование (${region.label}, $tripDays дн.)",
                            "Страхование",
                            policyPrice
                        )
                        if (err == null) {
                            purchasedSummary = "Полис оформлен: ${region.label}, $tripDays дн. — ${formatRubles(policyPrice)}"
                            showCalculatorSheet = false
                        } else {
                            errorText = err
                        }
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
                    Text("Оформить за ${formatRubles(policyPrice)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showTermsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTermsSheet = false },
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
                    text = "Условия страхования путешественников",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Страховое покрытие до 50 000 € включает экстренную медицинскую помощь, амбулаторное и стационарное лечение, медикаменты, экстренную стоматологию и медицинскую транспортировку.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { showTermsSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.yellow,
                        contentColor = Color(0xFF1C1C1E)
                    )
                ) {
                    Text("Понятно", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
