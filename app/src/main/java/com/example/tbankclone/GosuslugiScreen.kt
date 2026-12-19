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
import androidx.compose.material.icons.rounded.QrCodeScanner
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

private data class GovHelpFaq(
    val question: String,
    val answer: String
)

private const val DEFAULT_GOV_AMOUNT = 500.0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GosuslugiScreen(
    regionSubtitle: String,
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var query by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<PaymentCatalogEntry?>(null) }
    var activeFaq by remember { mutableStateOf<GovHelpFaq?>(null) }
    var showQrSheet by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val govItems = remember {
        listOf(
            PaymentCatalogEntry("gov_uin", "Оплатить по УИН", iconRes = R.drawable.ic_gov_eagle, category = "Госуслуги", defaultAmount = 1000.0),
            PaymentCatalogEntry("gov_patent", "Патент на работу иностранца", iconRes = R.drawable.ic_gov_eagle, category = "Госуслуги", defaultAmount = 7500.0),
            PaymentCatalogEntry("gov_gibdd", "Штрафы ГИБДД", iconRes = R.drawable.ic_gov_gibdd, category = "Госуслуги", defaultAmount = DEFAULT_GOV_AMOUNT),
            PaymentCatalogEntry("gov_fns", "Федеральная налоговая служба", iconRes = R.drawable.ic_gov_fns, category = "Госуслуги", defaultAmount = 2500.0),
            PaymentCatalogEntry("gov_fssp", "Федеральная служба судебных приставов", iconRes = R.drawable.ic_gov_fssp, category = "Госуслуги", defaultAmount = 1500.0),
            PaymentCatalogEntry("gov_fts", "Федеральная таможенная служба", iconRes = R.drawable.ic_gov_eagle, category = "Госуслуги", defaultAmount = 3000.0)
        )
    }

    val helpItems = remember {
        listOf(
            GovHelpFaq(
                question = "Какие счета можно оплатить по УИН и как это сделать?",
                answer = "По уникальному идентификатору начисления (20 или 25 цифр) можно оплатить штрафы ГИБДД, налоги ФНС, госпошлины и начисления ФССП. Выберите «Оплатить по УИН» и введите номер из квитанции."
            ),
            GovHelpFaq(
                question = "Как получать счета по налогам?",
                answer = "Добавьте ИНН в профиле приложения — новые начисления ФНС будут появляться автоматически в разделе «Платежи» → «На оплату»."
            ),
            GovHelpFaq(
                question = "Как получать счета по штрафам ГИБДД?",
                answer = "Сохраните номер СТС и водительского удостоверения, чтобы получать уведомления о штрафах сразу после их появления в базе ГИС ГМП и оплачивать со скидкой."
            )
        )
    }

    val filtered = remember(query, govItems) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) govItems else govItems.filter { it.name.contains(trimmed, ignoreCase = true) }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Госуслуги",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = regionSubtitle,
                        fontSize = 13.sp,
                        color = colors.blue
                    )
                }
                IconButton(onClick = { showQrSheet = true }) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = colors.blue
                    )
                }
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
                items(filtered, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedItem = item }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item.iconRes?.let { resId ->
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
                            text = item.name,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (query.isBlank()) {
                    item(key = "gov_help_card") {
                        Spacer(modifier = Modifier.height(10.dp))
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
                                            text = "Всё о платежах государству",
                                            fontSize = 14.sp,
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

    selectedItem?.let { item ->
        var selectedCardId by remember(item.id) { mutableStateOf(cards.firstOrNull()?.id ?: "") }
        var docNumber by remember(item.id) { mutableStateOf("") }
        var amountText by remember(item.id) { mutableStateOf(item.defaultAmount.toInt().toString()) }
        var errorText by remember(item.id) { mutableStateOf<String?>(null) }
        val presets = remember { listOf(250.0, 500.0, 1500.0, 3000.0) }

        ModalBottomSheet(
            onDismissRequest = { selectedItem = null },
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
                    item.iconRes?.let { resId ->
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
                            text = item.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Без комиссии • Госуслуги",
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
                    value = docNumber,
                    onValueChange = { docNumber = it },
                    label = { Text("УИН, ИНН или номер постановления") },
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
                        val err = onPay(selectedCardId, item.name, "Госуслуги", parsed)
                        if (err == null) {
                            statusBanner = "Оплачено ${formatRubles(parsed)} → ${item.name}"
                            selectedItem = null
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
                    Text("Оплатить", fontSize = 15.sp, fontWeight = FontWeight.Bold)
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

    if (showQrSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQrSheet = false },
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
                    text = "Сканировать квитанцию Госуслуг",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Наведите камеру на QR-код квитанции налога, штрафа ГИБДД или госпошлины для автоматического заполнения УИН и суммы.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { showQrSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.yellow,
                        contentColor = Color(0xFF1C1C1E)
                    )
                ) {
                    Text("Закрыть", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
