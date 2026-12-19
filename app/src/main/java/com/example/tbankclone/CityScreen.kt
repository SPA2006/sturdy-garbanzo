package com.example.tbankclone

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class CityDetailModal(
    val title: String,
    val badge: String,
    val description: String
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TBankCityScreen(
    selectedCity: String,
    onSelectCity: (String) -> Unit,
    onOpenPartnerOffer: (PartnerOfferKind) -> Unit = {}
) {
    val colors = TBankTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var showCityPicker by remember { mutableStateOf(false) }
    var showPromoCodesSheet by remember { mutableStateOf(false) }
    var showOrdersSheet by remember { mutableStateOf(false) }
    var activeDetail by remember { mutableStateOf<CityDetailModal?>(null) }

    val events = remember(selectedCity) { CityCatalog.eventsForCity(selectedCity) }
    val searchResults = remember(searchQuery, selectedCity) {
        CityCatalog.search(searchQuery, selectedCity)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        if (searchQuery.isBlank()) {
            item {
                CityPrizogradHero(
                    selectedCity = selectedCity,
                    onCityClick = { showCityPicker = true },
                    onPrizogradClick = {
                        activeDetail = CityDetailModal(
                            title = "Призоград",
                            badge = "10 000 000 ₽",
                            description = "Выполняйте задания в Городе и копите билеты — каждые 2 недели разыгрываются денежные призы, смартфоны и кэшбэк."
                        )
                    },
                    onPromoCodesClick = { showPromoCodesSheet = true }
                )
            }
        }

        stickyHeader {
            CityStickySearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onOrdersClick = { showOrdersSheet = true }
            )
        }

        if (searchQuery.isNotBlank()) {
            if (searchResults.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "По запросу «$searchQuery» ничего не найдено",
                            color = colors.textSecondary,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                items(searchResults, key = { it.id }) { res ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 5.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                activeDetail = CityDetailModal(res.title, res.badge, res.subtitle)
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(res.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                Text(res.subtitle, fontSize = 12.sp, color = colors.textSecondary)
                            }
                            CashbackLimePill(text = res.badge, showDotIcon = false)
                        }
                    }
                }
            }
        } else {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CityMainBentoGrid(
                    onFuelClick = {
                        activeDetail = CityDetailModal("Топливо", "до 10%", "Заправляйтесь на более чем 10 000 АЗС не выходя из автомобиля с повышенным кэшбэком.")
                    },
                    onSupermarketsClick = {
                        activeDetail = CityDetailModal("Супермаркеты", "1%", "Быстрая доставка продуктов из Пятёрочки, Перекрёстка, Самоката и ВкусВилла.")
                    },
                    onShoppingClick = {
                        activeDetail = CityDetailModal("Шопинг", "до 31%", "Новогодние скидки на электронику, подарки и товары для дома.")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CityCatalog.shortcuts, key = { it.id }) { shortcut ->
                        CityShortcutTile(
                            item = shortcut,
                            onClick = {
                                activeDetail = CityDetailModal(shortcut.label, "Город", shortcut.description)
                            }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(18.dp))
                CityShoppingSectionCard(
                    deals = CityCatalog.shoppingDeals,
                    onDealClick = { deal ->
                        activeDetail = CityDetailModal(
                            title = deal.title,
                            badge = "${deal.priceText} • +${deal.bonusText}",
                            description = "Продавец: ${deal.merchantName}. Старая цена ${deal.oldPriceText}. Доступна оплата Долями."
                        )
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CityDolyamiAndStoresCard(
                    onDolyamiClick = {
                        activeDetail = CityDetailModal("Оплата Долями", "4 части", "Разделите стоимость покупки на 4 равных платежа раз в 2 недели без переплаты.")
                    },
                    onStoresClick = {
                        activeDetail = CityDetailModal("Магазины", "+67 партнёров", "Одежда, электроника, косметика и товары для дома с кэшбэком и Долями.")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CitySupermarketsSectionCard(
                    stores = CityCatalog.supermarkets,
                    products = CityCatalog.groceryProducts,
                    onStoreClick = { st ->
                        activeDetail = CityDetailModal(st.name, st.cashbackLabel, "Доставка за ${st.deliveryTime}. Кэшбэк начисляется автоматически.")
                    },
                    onProductClick = { prod ->
                        activeDetail = CityDetailModal(prod.title, prod.priceText, "В наличии в «${prod.storeName}» с доставкой до двери.")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CityAfishaSectionCard(
                    events = events,
                    onEventClick = { ev ->
                        activeDetail = CityDetailModal(ev.title, ev.priceFrom, "${ev.categoryAndDate} • ${ev.venue}. Электронные билеты без комиссии.")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CityPrizogradPromoCard(
                    onClick = {
                        activeDetail = CityDetailModal("10 000 000 ₽ на счёт", "3 приза", "Соберите билеты за покупки в Городе, чтобы участвовать в розыгрыше 150 000 ₽ на смартфон и главного приза.")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CityHealthSectionCard(
                    onSelectTopic = { title ->
                        activeDetail = CityDetailModal(title, "Здоровье", "Запись в ближайшую лабораторию со скидкой и кэшбэком до 5%.")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CityTravelSectionCard(
                    destinations = CityCatalog.travelDestinations,
                    onDestinationClick = { dest ->
                        activeDetail = CityDetailModal(dest.title, dest.cashbackLabel, "Стоимость ${dest.priceFrom} за ночь. Мгновенное подтверждение бронирования.")
                    },
                    onTileClick = { label ->
                        activeDetail = CityDetailModal(label, "до 10%", "Поиск лучших цен и повышенный кэшбэк при оплате картой Black.")
                    },
                    onOpenTripster = { onOpenPartnerOffer(PartnerOfferKind.TRIPSTER) },
                    onOpenTravelInsurance = { onOpenPartnerOffer(PartnerOfferKind.TRAVEL_INSURANCE) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                CityGamesSectionCard(
                    games = CityCatalog.games,
                    onGameClick = { gm ->
                        activeDetail = CityDetailModal(gm.title, "Игры", gm.subtitle)
                    }
                )
            }
        }
    }

    if (showCityPicker) {
        CityPickerSheet(
            selectedCity = selectedCity,
            onDismiss = { showCityPicker = false },
            onPick = { city ->
                onSelectCity(city)
                showCityPicker = false
            }
        )
    }

    if (showPromoCodesSheet) {
        CityPromoCodesSheet(onDismiss = { showPromoCodesSheet = false })
    }

    if (showOrdersSheet) {
        CityOrdersSheet(onDismiss = { showOrdersSheet = false })
    }

    activeDetail?.let { modal ->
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = modal.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CashbackLimePill(text = modal.badge, showDotIcon = false)
                }
                Text(
                    text = modal.description,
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
                    Text("Перейти", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CityPrizogradHero(
    selectedCity: String,
    onCityClick: () -> Unit,
    onPrizogradClick: () -> Unit,
    onPromoCodesClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF027742), Color(0xFF087B44), Color(0xFF016C38))
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onCityClick)
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedCity,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        PrizogradHeroArtwork()

        Text(
            text = "Дарим тысячи ценных призов\nкаждые 2 недели",
            color = Color.White,
            fontSize = 21.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onPrizogradClick),
                shape = RoundedCornerShape(22.dp),
                color = Color.White
            ) {
                Text(
                    text = "В Призоград",
                    color = Color(0xFF141416),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(colors.surfaceElevated)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPromoCodesClick)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ваши промокоды",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(colors.background)
            )
        }
    }
}

@Composable
private fun CityStickySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onOrdersClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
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
                    Text(
                        text = "Поиск",
                        color = colors.textSecondary,
                        fontSize = 16.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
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
                        .clickable { onQueryChange("") }
                )
            }
        }

        Row(
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.blue)
                .clickable(onClick = onOrdersClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Receipt,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Заказы",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CityMainBentoGrid(
    onFuelClick: () -> Unit,
    onSupermarketsClick: () -> Unit,
    onShoppingClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(206.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onFuelClick),
            shape = RoundedCornerShape(22.dp),
            color = colors.surfaceElevated
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Text(
                    text = "Топливо",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                FuelNozzleArtwork(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 12.dp, y = 12.dp)
                )
                CashbackLimePill(
                    text = "до 10%",
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(97.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onSupermarketsClick),
                shape = RoundedCornerShape(22.dp),
                color = colors.surfaceElevated
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Супермаркеты",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    GroceryBasketArtwork(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 8.dp, y = 10.dp)
                    )
                    CashbackLimePill(
                        text = "1%",
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(97.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onShoppingClick),
                shape = RoundedCornerShape(22.dp),
                color = colors.surfaceElevated
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Шопинг",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    ShoppingBagArtwork(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 8.dp, y = 10.dp)
                    )
                    CashbackLimePill(
                        text = "до 31%",
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }
        }
    }
}

@Composable
private fun CityShortcutTile(
    item: CityShortcutItem,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            CityShortcutArtwork(kind = item.kind)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.label,
            fontSize = 12.sp,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CityShoppingSectionCard(
    deals: List<CityShoppingDeal>,
    onDealClick: (CityShoppingDeal) -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "ШОПИНГ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Новогодние скидки в\nШопинге",
                    fontSize = 21.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(deals, key = { it.id }) { deal ->
                    Column(
                        modifier = Modifier
                            .width(196.dp)
                            .clickable { onDealClick(deal) },
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(20.dp))
                        ) {
                            ShoppingDealArtwork(artKind = deal.artKind)
                            CashbackLimePill(
                                text = deal.bonusText,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = deal.priceText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = deal.oldPriceText,
                                fontSize = 13.sp,
                                color = colors.textSecondary,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = deal.title,
                            fontSize = 13.sp,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CityDolyamiAndStoresCard(
    onDolyamiClick: () -> Unit,
    onStoresClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(132.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceElevated)
                    .clickable(onClick = onDolyamiClick)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Здесь можно\nДолями",
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                DolyamiStepsArtwork(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(y = 6.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(132.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceElevated)
                    .clickable(onClick = onStoresClick)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Магазины",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                Row(
                    modifier = Modifier.align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.spacedBy((-10).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoreOverlapDot(Color(0xFF141416), "B", Color.White)
                    StoreOverlapDot(Color(0xFF1D62E8), "S", Color.White)
                    StoreOverlapDot(Color(0xFF2B2B2E), "O", Color.White)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+67",
                            color = Color(0xFF141416),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreOverlapDot(bg: Color, text: String, fg: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CitySupermarketsSectionCard(
    stores: List<CitySupermarketStore>,
    products: List<CityGroceryProduct>,
    onStoreClick: (CitySupermarketStore) -> Unit,
    onProductClick: (CityGroceryProduct) -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "СУПЕРМАРКЕТЫ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Доставка из магазинов",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(stores, key = { it.id }) { store ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onStoreClick(store) }
                    ) {
                        Box {
                            StoreLogoCircle(store)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.limeBadge)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = store.cashbackLabel,
                                    color = colors.limeBadgeContent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = store.deliveryTime,
                            fontSize = 12.sp,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFE7EBB8), Color(0xFFC1D492), Color(0xFF6B9E57))
                        )
                    )
                    .clickable { stores.getOrNull(1)?.let(onStoreClick) }
            ) {
                SupermarketPromoPlateArtwork(
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 150.dp)
                ) {
                    Text(
                        text = "Ужин, завтрак и еще немного",
                        color = Color(0xFF1A3A1A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Закажите в Перекрёстке\nс доставкой на дом",
                        color = Color(0xFF284F28),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(products, key = { it.id }) { prod ->
                    Column(
                        modifier = Modifier
                            .width(146.dp)
                            .clickable { onProductClick(prod) },
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .padding(10.dp)
                        ) {
                            GroceryProductArtwork(artKind = prod.artKind)
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF009B3A))
                                    .align(Alignment.TopStart),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("5", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = prod.priceText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = prod.title,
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

@Composable
private fun CityAfishaSectionCard(
    events: List<CityEventPoster>,
    onEventClick: (CityEventPoster) -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "АФИША",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Топ событий",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(events, key = { it.id }) { ev ->
                    Box(
                        modifier = Modifier
                            .size(width = 256.dp, height = 310.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onEventClick(ev) }
                    ) {
                        EventPosterArtwork(artKind = ev.artKind)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                                        startY = 260f
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = ev.categoryAndDate,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp
                            )
                            Text(
                                text = ev.title,
                                color = Color.White,
                                fontSize = 20.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPrizogradPromoCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A7C49), Color(0xFF289656), Color(0xFF0E4D29))
                )
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "10 000 000 ₽ на счет\nи другие призы в Призограде",
                color = Color.White,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            PrizogradBanknotesArtwork()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlagshipSmartphoneArtwork()
                Column {
                    Text(
                        text = "150 000 ₽ на смартфон",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "3 приза",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CityHealthSectionCard(onSelectTopic: (String) -> Unit) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "ЗДОРОВЬЕ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Популярные анализы",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(206.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surfaceElevated)
                        .clickable { onSelectTopic("Исследования крови") }
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Исследования\nкрови",
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    HealthItemArtwork(kind = 0, modifier = Modifier.align(Alignment.BottomEnd))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(97.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surfaceElevated)
                            .clickable { onSelectTopic("Витамины") }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Витамины",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                        HealthItemArtwork(kind = 1, modifier = Modifier.align(Alignment.BottomEnd))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(97.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surfaceElevated)
                            .clickable { onSelectTopic("Инфекции") }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Инфекции",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                        HealthItemArtwork(kind = 2, modifier = Modifier.align(Alignment.BottomEnd))
                    }
                }
            }
        }
    }
}

@Composable
private fun CityTravelSectionCard(
    destinations: List<CityTravelDestination>,
    onDestinationClick: (CityTravelDestination) -> Unit,
    onTileClick: (String) -> Unit,
    onOpenTripster: () -> Unit,
    onOpenTravelInsurance: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "ПУТЕШЕСТВИЯ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Популярные направления",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(destinations, key = { it.id }) { dest ->
                    Box(
                        modifier = Modifier
                            .size(width = 224.dp, height = 264.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onDestinationClick(dest) }
                    ) {
                        TravelSkylineArtwork(artKind = dest.artKind)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                                        startY = 220f
                                    )
                                )
                        )
                        CashbackLimePill(
                            text = dest.cashbackLabel,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = dest.title,
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dest.priceFrom,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TravelQuickArtworkTile(
                    title = "Авиабилеты",
                    modifier = Modifier.weight(1f),
                    onClick = { onTileClick("Авиабилеты") },
                    artwork = { AirplaneTileArtwork(modifier = Modifier.align(Alignment.BottomEnd)) }
                )
                TravelQuickArtworkTile(
                    title = "Отели",
                    modifier = Modifier.weight(1f),
                    onClick = { onTileClick("Отели") },
                    artwork = { HotelBedTileArtwork(modifier = Modifier.align(Alignment.BottomEnd)) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceElevated)
                        .clickable(onClick = onOpenTripster)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Экскурсии Tripster",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Кэшбэк 5%",
                            fontSize = 12.sp,
                            color = colors.blue
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceElevated)
                        .clickable(onClick = onOpenTravelInsurance)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Страховка в дорогу",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Рассчитать цену",
                            fontSize = 12.sp,
                            color = colors.blue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TravelQuickArtworkTile(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    artwork: @Composable BoxScope.() -> Unit
) {
    val colors = TBankTheme.colors
    Box(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.TopStart)
        )
        artwork()
    }
}

@Composable
private fun CityGamesSectionCard(
    games: List<CityGameItem>,
    onGameClick: (CityGameItem) -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Игры",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(games, key = { it.id }) { game ->
                    Column(
                        modifier = Modifier
                            .width(134.dp)
                            .clickable { onGameClick(game) },
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                        ) {
                            GameTileArtwork(artKind = game.artKind)
                        }
                        Text(
                            text = game.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = game.subtitle,
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityPickerSheet(
    selectedCity: String,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    val colors = TBankTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Выберите город",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            CityCatalog.availableCities.forEach { city ->
                val active = city == selectedCity
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) colors.blue.copy(alpha = 0.16f) else colors.surfaceElevated)
                        .clickable { onPick(city) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(city, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                    if (active) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.blue)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityPromoCodesSheet(onDismiss: () -> Unit) {
    val colors = TBankTheme.colors
    val clipboard = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Ваши промокоды", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            copiedCode?.let { code ->
                Text("Промокод $code скопирован", fontSize = 12.sp, color = colors.green, fontWeight = FontWeight.Medium)
            }
            CityCatalog.promoCodes.forEach { promo ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceElevated)
                        .clickable {
                            clipboard.setText(AnnotatedString(promo.code))
                            copiedCode = promo.code
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(promo.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text(promo.description, fontSize = 12.sp, color = colors.textSecondary)
                        Text(promo.expiry, fontSize = 11.sp, color = colors.blue)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.yellow)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(promo.code, color = Color(0xFF1C1C1E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityOrdersSheet(onDismiss: () -> Unit) {
    val colors = TBankTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Заказы в Городе", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            CityCatalog.recentOrders.forEach { order ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceElevated)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(order.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text("${order.status} • ${order.date}", fontSize = 12.sp, color = colors.textSecondary)
                    }
                    Text(order.totalText, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }
            }
        }
    }
}
