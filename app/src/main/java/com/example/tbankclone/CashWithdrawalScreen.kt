package com.example.tbankclone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object CashWithdrawalValidator {
    const val MIN_AMOUNT = 1_000.0
    const val MAX_AMOUNT = 600_000.0
    const val STEP_AMOUNT = 1_000L
    val PRESET_AMOUNTS: List<Long> = listOf(2_000L, 5_000L, 10_000L, 15_000L)

    fun validate(amount: Double?, card: BankCard?): String? {
        if (card == null) return "Выберите карту списания"
        if (card.isFrozen) return "Карта заморожена"
        if (amount == null || amount <= 0.0) return "Введите сумму от 1 000 ₽ до 600 000 ₽"
        if (amount < MIN_AMOUNT || amount > MAX_AMOUNT) {
            return "Сумма должна быть от 1 000 ₽ до 600 000 ₽"
        }
        val rounded = amount.toLong()
        if (amount != rounded.toDouble() || rounded % STEP_AMOUNT != 0L) {
            return "Сумма должна быть кратна 1000 ₽"
        }
        if (card.balance < amount) return "Недостаточно средств на выбранной карте"
        return null
    }
}

private const val QR_GRID_SIZE = 15

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TBankCashWithdrawalScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onConfirmWithdrawal: (String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var selectedCardIdx by remember { mutableIntStateOf(0) }
    var amountText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var qrAmount by remember { mutableStateOf<Double?>(null) }
    var successNote by remember { mutableStateOf<String?>(null) }

    val selectedCard = cards.getOrNull(selectedCardIdx) ?: cards.firstOrNull()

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
                        tint = colors.blue
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Наличные",
                    fontSize = 21.sp,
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selectedCard != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF45464A), Color(0xFF28292C), Color(0xFF3A3B3F))
                            )
                        )
                        .clickable {
                            if (cards.size > 1) {
                                selectedCardIdx = (selectedCardIdx + 1) % cards.size
                                validationError = null
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "с ${selectedCard.title}",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 15.sp
                        )
                        Text(
                            text = formatRubles(selectedCard.balance),
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.blue)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Снятие наличных",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = colors.blue,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (amountText.isEmpty()) {
                        Text(
                            text = "Сумма от 1 000 ₽ до 600 000 ₽",
                            color = colors.textSecondary,
                            fontSize = 18.sp
                        )
                    }
                    BasicTextField(
                        value = amountText,
                        onValueChange = { raw ->
                            amountText = raw.filter { it.isDigit() }
                            validationError = null
                            successNote = null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(
                            color = colors.textPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(colors.blue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                HorizontalDivider(color = colors.divider)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CashWithdrawalValidator.PRESET_AMOUNTS.forEach { preset ->
                    Text(
                        text = formatRubles(preset.toDouble()),
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                amountText = preset.toString()
                                validationError = null
                                successNote = null
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = validationError ?: "Сумма должна быть кратна 1000 ₽",
                color = if (validationError != null) colors.red else colors.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            successNote?.let { note ->
                Text(
                    text = note,
                    color = colors.green,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            Button(
                onClick = {
                    val parsed = amountText.toDoubleOrNull()
                    val error = CashWithdrawalValidator.validate(parsed, selectedCard)
                    if (error != null) {
                        validationError = error
                    } else if (parsed != null) {
                        validationError = null
                        qrAmount = parsed
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.yellow,
                    contentColor = Color(0xFF1C1C1E)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    text = "Получить QR-код",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "За снятие наличных с карты возможна\nкомиссия по вашему тарифу",
                color = colors.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    qrAmount?.let { amount ->
        val card = selectedCard ?: return@let
        ModalBottomSheet(
            onDismissRequest = { qrAmount = null },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "QR-код для банкомата",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "${formatRubles(amount)} • с ${card.title} •• ${card.lastFourDigits}",
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    DeterministicQrMatrix(seed = amount.toInt() + card.lastFourDigits.hashCode())
                }
                Text(
                    text = "Поднесите QR-код к сканеру банкомата Т-Банка",
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        val err = onConfirmWithdrawal(card.id, amount)
                        if (err == null) {
                            successNote = "Снято ${formatRubles(amount)} по QR-коду"
                            amountText = ""
                            qrAmount = null
                        } else {
                            validationError = err
                            qrAmount = null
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
                    Text("Подтвердить снятие", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DeterministicQrMatrix(seed: Int) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cell = size.width / QR_GRID_SIZE.toFloat()
        for (row in 0 until QR_GRID_SIZE) {
            for (col in 0 until QR_GRID_SIZE) {
                val isFinder = (row < 4 && col < 4) ||
                    (row < 4 && col >= QR_GRID_SIZE - 4) ||
                    (row >= QR_GRID_SIZE - 4 && col < 4)
                val filled = if (isFinder) {
                    val lr = if (row >= QR_GRID_SIZE - 4) row - (QR_GRID_SIZE - 4) else row
                    val lc = if (col >= QR_GRID_SIZE - 4) col - (QR_GRID_SIZE - 4) else col
                    lr == 0 || lr == 3 || lc == 0 || lc == 3 || (lr in 1..2 && lc in 1..2)
                } else {
                    ((row * 31 + col * 17 + seed) and 3) == 0 || ((row + col * 3 + seed) % 5 == 0)
                }
                if (filled) {
                    drawRect(
                        color = Color(0xFF141416),
                        topLeft = Offset(col * cell, row * cell),
                        size = Size(cell, cell)
                    )
                }
            }
        }
    }
}
