package com.example.tbankclone

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class RecommendedRegularItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val bgBrush: Brush,
    val iconRes: Int?,
    val fallbackIcon: ImageVector?,
    val defaultAmount: Double,
    val defaultKind: RegularPaymentKind
)

object RegularPaymentValidator {
    const val MIN_DAY = 1
    const val MAX_DAY = 28

    fun validate(amount: Double?, dayOfMonth: Int?): String? {
        if (amount == null || amount <= 0.0) return "Сумма должна быть больше нуля"
        if (dayOfMonth == null || dayOfMonth !in MIN_DAY..MAX_DAY) {
            return "Укажите день месяца от $MIN_DAY до $MAX_DAY"
        }
        return null
    }
}

private const val DEFAULT_REMINDER_DAY = 15

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegularPaymentsScreen(
    rules: List<RegularPaymentRule>,
    onBack: () -> Unit,
    onAddRule: (String, String, Double, Int, RegularPaymentKind, Int?) -> String?,
    onDeleteRule: (String) -> Unit
) {
    val colors = TBankTheme.colors
    var showReminderPicker by remember { mutableStateOf(false) }
    var dismissedRecs by remember { mutableStateOf(setOf<String>()) }
    var configuringItem by remember { mutableStateOf<RecommendedRegularItem?>(null) }

    val recommendations = remember {
        listOf(
            RecommendedRegularItem(
                id = "rec_megafon",
                title = "МегаФон",
                subtitle = AppContactsCatalog.RECENT_TOP_UP_NUMBER,
                bgBrush = Brush.verticalGradient(listOf(Color(0xFF0A5B2A), Color(0xFF063D1B))),
                iconRes = R.drawable.ic_logo_megafon,
                fallbackIcon = null,
                defaultAmount = 600.0,
                defaultKind = RegularPaymentKind.REMINDER
            ),
            RecommendedRegularItem(
                id = "rec_platinum_black",
                title = "Платинум\n→ Black",
                subtitle = "Перевод между счетами",
                bgBrush = Brush.verticalGradient(listOf(Color(0xFF0A2463), Color(0xFF071A48))),
                iconRes = null,
                fallbackIcon = Icons.Rounded.SyncAlt,
                defaultAmount = 5000.0,
                defaultKind = RegularPaymentKind.AUTO_TOP_UP
            ),
            RecommendedRegularItem(
                id = "rec_my_phone",
                title = "Мой\nтелефон",
                subtitle = AppContactsCatalog.MY_PHONE_NUMBER,
                bgBrush = Brush.verticalGradient(listOf(Color(0xFF5D0A16), Color(0xFF3E060E))),
                iconRes = R.drawable.ic_logo_mts,
                fallbackIcon = null,
                defaultAmount = 700.0,
                defaultKind = RegularPaymentKind.AUTOPAY
            )
        )
    }

    val reminderTopics = remember(recommendations) {
        listOf(
            recommendations[0],
            recommendations[1].copy(title = "Платинум → Black"),
            recommendations[2].copy(title = "Мой телефон"),
            RecommendedRegularItem(
                id = "rec_internet",
                title = "Интернет",
                subtitle = "Домашний интернет и ТВ",
                bgBrush = Brush.verticalGradient(listOf(Color(0xFF1A3A72), Color(0xFF102448))),
                iconRes = null,
                fallbackIcon = Icons.Rounded.Wifi,
                defaultAmount = 850.0,
                defaultKind = RegularPaymentKind.REMINDER
            )
        )
    }

    BackHandler(enabled = showReminderPicker) {
        showReminderPicker = false
    }

    if (showReminderPicker) {
        ReminderTopicPickerScreen(
            topics = reminderTopics,
            onClose = { showReminderPicker = false },
            onSelectTopic = { topic ->
                showReminderPicker = false
                configuringItem = topic.copy(defaultKind = RegularPaymentKind.REMINDER)
            }
        )
        return
    }

    val visibleRecs = remember(recommendations, dismissedRecs) {
        recommendations.filterNot { it.id in dismissedRecs }
    }

    val autopayRules = remember(rules) { rules.filter { it.kind == RegularPaymentKind.AUTOPAY } }
    val autoTopUpRules = remember(rules) { rules.filter { it.kind == RegularPaymentKind.AUTO_TOP_UP } }
    val reminderRules = remember(rules) { rules.filter { it.kind == RegularPaymentKind.REMINDER } }
    val subscriptionRules = remember(rules) { rules.filter { it.kind == RegularPaymentKind.SUBSCRIPTION } }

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
                    text = "Регулярные платежи",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { showReminderPicker = true },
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
                    Text(
                        text = "Добавить",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (visibleRecs.isNotEmpty()) {
                item(key = "recommended_card") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Рекомендуем настроить",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                visibleRecs.forEach { rec ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(114.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(rec.bgBrush)
                                            .clickable { configuringItem = rec }
                                            .padding(11.dp)
                                    ) {
                                        if (rec.iconRes != null) {
                                            Image(
                                                painter = painterResource(rec.iconRes),
                                                contentDescription = null,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .align(Alignment.TopStart)
                                            )
                                        } else if (rec.fallbackIcon != null) {
                                            Icon(
                                                imageVector = rec.fallbackIcon,
                                                contentDescription = null,
                                                tint = colors.blue,
                                                modifier = Modifier
                                                    .size(32.dp)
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
                                                .clickable { dismissedRecs = dismissedRecs + rec.id }
                                        )

                                        Text(
                                            text = rec.title,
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

            item(key = "section_autopays") {
                RegularSectionCard(
                    emptyTitle = "Нет автоплатежей",
                    emptySubtitle = "С ними проще — в нужные дни платеж или перевод будет списываться сам",
                    filledTitle = "Автоплатежи",
                    items = autopayRules,
                    onDelete = onDeleteRule
                )
            }

            item(key = "section_autotopups") {
                RegularSectionCard(
                    emptyTitle = "Нет автопополнений",
                    emptySubtitle = "Будем пополнять любой ваш счет с другого счета или из другого банка",
                    filledTitle = "Автопополнения",
                    items = autoTopUpRules,
                    onDelete = onDeleteRule
                )
            }

            item(key = "section_reminders") {
                RegularSectionCard(
                    emptyTitle = "Нет напоминаний",
                    emptySubtitle = "С ними больше контроля — мы напомним о платеже, а вы проверите и подтвердите",
                    filledTitle = "Напоминания",
                    items = reminderRules,
                    onDelete = onDeleteRule
                )
            }

            item(key = "section_subscriptions") {
                RegularSectionCard(
                    emptyTitle = "Подписок пока нет",
                    emptySubtitle = "Или мы их не нашли",
                    filledTitle = "Подписки",
                    items = subscriptionRules,
                    onDelete = onDeleteRule
                )
            }
        }
    }

    configuringItem?.let { item ->
        var amountText by remember(item.id) { mutableStateOf(item.defaultAmount.toInt().toString()) }
        var dayText by remember(item.id) { mutableStateOf(DEFAULT_REMINDER_DAY.toString()) }
        var selectedKind by remember(item.id, item.defaultKind) { mutableStateOf(item.defaultKind) }
        var errorText by remember(item.id) { mutableStateOf<String?>(null) }

        val kindOptions = remember {
            listOf(
                RegularPaymentKind.AUTOPAY to "Автоплатёж",
                RegularPaymentKind.AUTO_TOP_UP to "Автопополнение",
                RegularPaymentKind.REMINDER to "Напоминание",
                RegularPaymentKind.SUBSCRIPTION to "Подписка"
            )
        }

        ModalBottomSheet(
            onDismissRequest = { configuringItem = null },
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
                    text = item.title.replace("\n", " "),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = item.subtitle,
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kindOptions) { (kind, label) ->
                        val active = kind == selectedKind
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) colors.blue else colors.surfaceElevated)
                                .clickable { selectedKind = kind }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (active) Color.White else colors.textPrimary
                            )
                        }
                    }
                }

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

                OutlinedTextField(
                    value = dayText,
                    onValueChange = { raw ->
                        dayText = raw.filter { it.isDigit() }.take(2)
                        errorText = null
                    },
                    label = { Text("День месяца (1–28)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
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
                        val parsedAmount = amountText.replace(",", ".").toDoubleOrNull()
                        val parsedDay = dayText.toIntOrNull()
                        val validationErr = RegularPaymentValidator.validate(parsedAmount, parsedDay)
                        if (validationErr != null) {
                            errorText = validationErr
                        } else if (parsedAmount != null && parsedDay != null) {
                            val err = onAddRule(
                                item.title.replace("\n", " "),
                                item.subtitle,
                                parsedAmount,
                                parsedDay,
                                selectedKind,
                                item.iconRes
                            )
                            if (err == null) {
                                configuringItem = null
                            } else {
                                errorText = err
                            }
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
                    Text("Сохранить", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RegularSectionCard(
    emptyTitle: String,
    emptySubtitle: String,
    filledTitle: String,
    items: List<RegularPaymentRule>,
    onDelete: (String) -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (items.isEmpty()) {
                Text(
                    text = emptyTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = emptySubtitle,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary
                )
            } else {
                Text(
                    text = filledTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                items.forEach { rule ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (rule.iconRes != null) {
                            Image(
                                painter = painterResource(rule.iconRes),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.blue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SyncAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${formatRubles(rule.amount)} • ${rule.dayOfMonth}-го числа",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                        IconButton(onClick = { onDelete(rule.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderTopicPickerScreen(
    topics: List<RecommendedRegularItem>,
    onClose: () -> Unit,
    onSelectTopic: (RecommendedRegularItem) -> Unit
) {
    val colors = TBankTheme.colors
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Выберите, о чем\nнапоминать",
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = "В нужный день будем отправлять уведомление, чтобы вы подтвердили оплату",
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            topics.forEach { topic ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTopic(topic) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (topic.iconRes != null) {
                        Image(
                            painter = painterResource(topic.iconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.blue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = topic.fallbackIcon ?: Icons.Rounded.SyncAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = topic.title,
                            fontSize = 17.sp,
                            color = colors.textPrimary
                        )
                        if (topic.subtitle.startsWith("+7")) {
                            Text(
                                text = topic.subtitle,
                                fontSize = 14.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
