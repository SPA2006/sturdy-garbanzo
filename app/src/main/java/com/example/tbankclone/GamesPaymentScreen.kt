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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class GameHelpFaq(
    val question: String,
    val answer: String
)

private const val DEFAULT_GAME_TOP_UP_AMOUNT = 1000.0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesPaymentScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var query by remember { mutableStateOf("") }
    var showAllGames by remember { mutableStateOf(false) }
    var selectedGame by remember { mutableStateOf<PaymentCatalogEntry?>(null) }
    var activeFaq by remember { mutableStateOf<GameHelpFaq?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val primaryGames = remember {
        listOf(
            PaymentCatalogEntry("gm_steam", "Steam", iconRes = R.drawable.ic_pay_game_steam, category = "Игры", defaultAmount = DEFAULT_GAME_TOP_UP_AMOUNT),
            PaymentCatalogEntry("gm_ps", "PlayStation", iconRes = R.drawable.ic_pay_game_playstation, category = "Игры", defaultAmount = 2500.0),
            PaymentCatalogEntry("gm_pubg", "PUBG Mobile", iconRes = R.drawable.ic_pay_game_pubg, category = "Игры", defaultAmount = 500.0),
            PaymentCatalogEntry("gm_mirtankov", "Мир танков", iconRes = R.drawable.ic_pay_game_mir_tankov, category = "Игры", defaultAmount = 1000.0),
            PaymentCatalogEntry("gm_tanksblitz", "Tanks Blitz", iconRes = R.drawable.ic_pay_game_tanks_blitz, category = "Игры", defaultAmount = 500.0),
            PaymentCatalogEntry("gm_apple", "Apple", iconRes = R.drawable.ic_pay_game_apple, category = "Игры", defaultAmount = 1000.0)
        )
    }

    val extraGames = remember {
        listOf(
            PaymentCatalogEntry("gm_google_play", "Google Play", iconRes = R.drawable.ic_srv_google, category = "Игры", defaultAmount = 1000.0),
            PaymentCatalogEntry("gm_tg_stars", "Telegram Stars", iconRes = R.drawable.ic_srv_telegram, category = "Игры", defaultAmount = 500.0),
            PaymentCatalogEntry("gm_spotify_sub", "Spotify", iconRes = R.drawable.ic_srv_spotify, category = "Игры", defaultAmount = 500.0),
            PaymentCatalogEntry("gm_netflix_sub", "Netflix", iconRes = R.drawable.ic_srv_netflix, category = "Игры", defaultAmount = 1200.0)
        )
    }

    val helpItems = remember {
        listOf(
            GameHelpFaq(
                question = "Как пополнить баланс в Steam через Т-Банк?",
                answer = "Выберите Steam в разделе «Игры», укажите логин аккаунта (не отображаемый никнейм) и сумму пополнения. Средства зачисляются автоматически в течение нескольких минут."
            ),
            GameHelpFaq(
                question = "Есть ли комиссия за пополнение Steam через Т-Банк?",
                answer = "Банк не взимает отдельную комиссию за перевод, но итоговая сумма в валюте кошелька зависит от курса конвертации платёжного партнёра на момент операции."
            ),
            GameHelpFaq(
                question = "Как оплатить зарубежный сервис или игру через Т-Банк?",
                answer = "Выберите нужный сервис в списке «Игры» или «Онлайн-сервисы», введите идентификатор аккаунта или почту для получения цифрового кода и подтвердите оплату с карты Black."
            )
        )
    }

    val displayedGames = remember(query, showAllGames, primaryGames, extraGames) {
        val trimmed = query.trim()
        val pool = if (showAllGames || trimmed.isNotEmpty()) primaryGames + extraGames else primaryGames
        if (trimmed.isEmpty()) pool else pool.filter { it.name.contains(trimmed, ignoreCase = true) }
    }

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
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = colors.blue
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Игры",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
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
                    if (query.isEmpty()) {
                        Text("Поиск", color = colors.textSecondary, fontSize = 16.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 16.sp),
                        cursorBrush = SolidColor(colors.blue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { query = "" }
                    )
                }
            }

            statusBanner?.let { banner ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.green.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = banner,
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
                                .clickable { statusBanner = null }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
            ) {
                items(displayedGames, key = { it.id }) { game ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedGame = game }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        game.iconRes?.let { resId ->
                            Image(
                                painter = painterResource(resId),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Text(
                            text = game.name,
                            fontSize = 17.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (query.isBlank()) {
                    item(key = "show_all_btn") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .clickable { showAllGames = !showAllGames },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (showAllGames) "Скрыть" else "Посмотреть все",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.blue
                            )
                        }
                    }

                    item(key = "help_card") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Помощь",
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "Всё об оплате игр и зарубежных\nсервисов",
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(colors.blue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "?",
                                                color = colors.blue,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }

                                helpItems.forEach { faq ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { activeFaq = faq }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = faq.question,
                                            fontSize = 15.sp,
                                            lineHeight = 20.sp,
                                            color = colors.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(colors.surfaceElevated)
                                        .clickable { activeFaq = helpItems.first() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Узнать больше",
                                        fontSize = 15.sp,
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
    }

    selectedGame?.let { game ->
        var selectedCardId by remember(game.id) { mutableStateOf(cards.firstOrNull()?.id ?: "") }
        var accountLogin by remember(game.id) { mutableStateOf("") }
        var amountText by remember(game.id) { mutableStateOf(game.defaultAmount.toInt().toString()) }
        var errorText by remember(game.id) { mutableStateOf<String?>(null) }
        val presets = remember { listOf(500.0, 1000.0, 2500.0, 5000.0) }

        ModalBottomSheet(
            onDismissRequest = { selectedGame = null },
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
                    game.iconRes?.let { resId ->
                        Image(
                            painter = painterResource(resId),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                    }
                    Column {
                        Text(
                            text = game.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Игры и цифровые сервисы",
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                CardPickerRow(
                    cards = cards,
                    selectedCardId = selectedCardId,
                    onSelectCard = {
                        selectedCardId = it
                        errorText = null
                    }
                )

                OutlinedTextField(
                    value = accountLogin,
                    onValueChange = { accountLogin = it },
                    label = { Text("Логин или ID аккаунта") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorText = null
                    },
                    label = { Text("Сумма, ₽") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets) { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surfaceElevated)
                                .clickable {
                                    amountText = preset.toInt().toString()
                                    errorText = null
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = formatRubles(preset),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.blue
                            )
                        }
                    }
                }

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
                        val parsed = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val err = onPay(selectedCardId, game.name, "Игры", parsed)
                        if (err == null) {
                            statusBanner = "Пополнено ${formatRubles(parsed)} → ${game.name}"
                            selectedGame = null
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
                    Text(
                        text = "Оплатить",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    activeFaq?.let { faq ->
        ModalBottomSheet(
            onDismissRequest = { activeFaq = null },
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
                    text = faq.question,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = faq.answer,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { activeFaq = null },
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
