package com.example.tbankclone

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val UNSUPPORTED_TOAST_DURATION_MS = 2800L
private const val DEFAULT_TOP_UP_AMOUNT = 500.0

private data class TopUpTarget(
    val title: String,
    val phone: String,
    val initials: String,
    val useGenericAvatar: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileTopUpScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPayMobile: (String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var query by remember { mutableStateOf("") }
    var unsupportedMessage by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var selectedTarget by remember { mutableStateOf<TopUpTarget?>(null) }

    val filteredContacts = remember(query) {
        AppContactsCatalog.filterContacts(query)
    }

    val directCustomNumber = remember(query) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty() && AppContactsCatalog.canTopUpBalance(trimmed)) {
            AppContactsCatalog.formatRussianMobile(trimmed)
        } else {
            null
        }
    }

    LaunchedEffect(unsupportedMessage) {
        if (unsupportedMessage != null) {
            delay(UNSUPPORTED_TOAST_DURATION_MS)
            unsupportedMessage = null
        }
    }

    fun selectContactForTopUp(name: String, phone: String, initials: String, generic: Boolean) {
        if (!AppContactsCatalog.canTopUpBalance(phone)) {
            unsupportedMessage = "Баланс этого номера пополнить не получится"
            return
        }
        unsupportedMessage = null
        selectedTarget = TopUpTarget(
            title = name,
            phone = AppContactsCatalog.formatRussianMobile(phone),
            initials = initials,
            useGenericAvatar = generic
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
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
                        text = "Пополнить баланс",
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
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.searchBackground)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_flag_ru),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = "+7",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.searchBackground)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Номер или имя",
                                    color = colors.textSecondary,
                                    fontSize = 16.sp
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = {
                                    query = it
                                    unsupportedMessage = null
                                },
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
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    if (query.isBlank()) {
                        item(key = "my_number_card") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        selectContactForTopUp(
                                            name = "Мой номер",
                                            phone = AppContactsCatalog.MY_PHONE_NUMBER,
                                            initials = "",
                                            generic = true
                                        )
                                    },
                                shape = RoundedCornerShape(22.dp),
                                color = colors.surface
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(colors.blue.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = colors.blue,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Мой номер",
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = AppContactsCatalog.MY_PHONE_NUMBER,
                                            fontSize = 14.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "recent_header") {
                            Text(
                                text = "Недавно пополняли",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
                            )
                        }

                        item(key = "recent_number") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectContactForTopUp(
                                            name = AppContactsCatalog.RECENT_TOP_UP_NUMBER,
                                            phone = AppContactsCatalog.RECENT_TOP_UP_NUMBER,
                                            initials = "",
                                            generic = true
                                        )
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(colors.searchBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = colors.textPrimary.copy(alpha = 0.85f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = AppContactsCatalog.RECENT_TOP_UP_NUMBER,
                                    fontSize = 17.sp,
                                    color = colors.textPrimary
                                )
                            }
                        }

                        item(key = "contacts_header") {
                            Text(
                                text = "Контакты",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp)
                            )
                        }
                    }

                    if (directCustomNumber != null && filteredContacts.isEmpty()) {
                        item(key = "custom_number_row") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectContactForTopUp(
                                            name = directCustomNumber,
                                            phone = directCustomNumber,
                                            initials = "",
                                            generic = true
                                        )
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(colors.blue.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = colors.blue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = directCustomNumber,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Пополнить мобильный номер",
                                        fontSize = 13.sp,
                                        color = colors.blue
                                    )
                                }
                            }
                        }
                    }

                    items(filteredContacts, key = { it.id }) { contact ->
                        ContactListRow(
                            contact = contact,
                            onClick = {
                                selectContactForTopUp(
                                    name = contact.name,
                                    phone = contact.phone,
                                    initials = contact.initials,
                                    generic = contact.useGenericAvatar
                                )
                            }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = unsupportedMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp, start = 24.dp, end = 24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF3E3F42),
                shadowElevation = 8.dp,
                modifier = Modifier.clickable { unsupportedMessage = null }
            ) {
                Text(
                    text = unsupportedMessage ?: "",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
    }

    selectedTarget?.let { target ->
        var selectedCardId by remember(target.phone) { mutableStateOf(cards.firstOrNull()?.id ?: "") }
        var amountText by remember(target.phone) { mutableStateOf(DEFAULT_TOP_UP_AMOUNT.toInt().toString()) }
        var errorText by remember(target.phone) { mutableStateOf<String?>(null) }
        val presets = remember { listOf(100.0, 300.0, 500.0, 1000.0) }

        ModalBottomSheet(
            onDismissRequest = { selectedTarget = null },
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
                    ContactAvatarCircle(
                        initials = target.initials,
                        useGenericAvatar = target.useGenericAvatar
                    )
                    Column {
                        Text(
                            text = target.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = target.phone,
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
                        val err = onPayMobile(selectedCardId, "Мобильная связь • ${target.title}", parsed)
                        if (err == null) {
                            statusBanner = "Пополнено ${formatRubles(parsed)} → ${target.phone}"
                            selectedTarget = null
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
                        text = "Пополнить",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
internal fun ContactListRow(
    contact: AppContact,
    showTBankBadge: Boolean = false,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ContactAvatarCircle(
            initials = contact.initials,
            useGenericAvatar = contact.useGenericAvatar,
            showTBankDot = showTBankBadge && contact.isTBankClient
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = contact.name,
                fontSize = 16.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = contact.phone,
                fontSize = 14.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
internal fun ContactAvatarCircle(
    initials: String,
    useGenericAvatar: Boolean,
    showTBankDot: Boolean = false
) {
    val colors = TBankTheme.colors
    Box(modifier = Modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(colors.searchBackground),
            contentAlignment = Alignment.Center
        ) {
            if (useGenericAvatar || initials.isBlank()) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (showTBankDot) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(colors.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(colors.yellow)
            )
        }
    }
}
