package com.example.tbankclone

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val TRANSFER_TOAST_DURATION_MS = 2600L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneTransferPickerScreen(
    cards: List<BankCard>,
    onClose: () -> Unit,
    onTransfer: (String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var query by remember { mutableStateOf("") }
    var unsupportedNotice by remember { mutableStateOf<String?>(null) }
    var selectedPhoneForTransfer by remember { mutableStateOf<String?>(null) }
    var completedMessage by remember { mutableStateOf<String?>(null) }
    var showScanPhoneSheet by remember { mutableStateOf(false) }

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

    LaunchedEffect(unsupportedNotice) {
        if (unsupportedNotice != null) {
            delay(TRANSFER_TOAST_DURATION_MS)
            unsupportedNotice = null
        }
    }

    fun pickRecipient(phone: String) {
        if (!AppContactsCatalog.canTopUpBalance(phone)) {
            unsupportedNotice = "На этот номер перевести не получится"
            return
        }
        unsupportedNotice = null
        selectedPhoneForTransfer = AppContactsCatalog.formatRussianMobile(phone)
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
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = colors.blue
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Кому перевести",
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
                                    unsupportedNotice = null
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

                completedMessage?.let { banner ->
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
                                    .clickable { completedMessage = null }
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    if (query.isBlank()) {
                        item(key = "scan_phone_banner") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.blue.copy(alpha = 0.18f))
                                    .clickable { showScanPhoneSheet = true }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCodeScanner,
                                    contentDescription = null,
                                    tint = colors.blue,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Сканировать номер телефона",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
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

                        item(key = "transfer_self_row") {
                            ContactListRow(
                                contact = AppContactsCatalog.mySelfContact,
                                showTBankBadge = true,
                                onClick = { pickRecipient(AppContactsCatalog.MY_PHONE_NUMBER) }
                            )
                        }
                    }

                    if (directCustomNumber != null && filteredContacts.isEmpty()) {
                        item(key = "direct_transfer_number") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { pickRecipient(directCustomNumber) }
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
                                        text = "Перевести по СБП",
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
                            showTBankBadge = true,
                            onClick = { pickRecipient(contact.phone) }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = unsupportedNotice != null,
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
                modifier = Modifier.clickable { unsupportedNotice = null }
            ) {
                Text(
                    text = unsupportedNotice ?: "",
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
    }

    if (showScanPhoneSheet) {
        ModalBottomSheet(
            onDismissRequest = { showScanPhoneSheet = false },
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
                    text = "Сканировать номер телефона",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Наведите камеру на номер телефона на визитке, чеке или экране другого устройства — приложение распознает цифры автоматически.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = {
                        showScanPhoneSheet = false
                        pickRecipient(AppContactsCatalog.allContacts.first().phone)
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
                    Text("Подставить демо-номер", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    selectedPhoneForTransfer?.let { targetPhone ->
        TransferBottomSheet(
            cards = cards,
            initialPhone = targetPhone,
            onDismiss = { selectedPhoneForTransfer = null },
            onTransfer = { cardId, phone, amount ->
                val error = onTransfer(cardId, phone, amount)
                if (error == null) {
                    completedMessage = "Перевод на ${formatRubles(amount)} по СБП выполнен"
                    selectedPhoneForTransfer = null
                }
                error
            }
        )
    }
}
