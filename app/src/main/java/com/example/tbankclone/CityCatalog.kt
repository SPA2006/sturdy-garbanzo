package com.example.tbankclone

import androidx.compose.ui.graphics.Color

enum class CityShortcutKind {
    TRAVEL,
    AFISHA,
    HOTELS,
    PRIZOGRAD,
    CINEMA,
    PHARMACY
}

enum class ShoppingArtKind {
    CHRISTMAS_TREE,
    MINI_LED_TV,
    HEADPHONES
}

enum class StoreLogoKind {
    FIVE_STORE,
    CLOVER_STORE,
    RING_STORE,
    BASKET_STORE
}

enum class GroceryArtKind {
    SAUSAGE,
    EGGS,
    CHEESE
}

enum class EventArtKind {
    DISCO_BALL,
    THEATER_STAGE,
    STANDUP_MIC
}

enum class TravelArtKind {
    MOSCOW,
    SPB,
    KAZAN
}

enum class GameArtKind {
    CONSOLE,
    FIVE_LETTERS,
    QUIZ_STAR
}

data class CityShortcutItem(
    val id: String,
    val label: String,
    val kind: CityShortcutKind,
    val accentColor: Color,
    val description: String
)

data class CityShoppingDeal(
    val id: String,
    val title: String,
    val priceText: String,
    val oldPriceText: String,
    val bonusText: String,
    val artKind: ShoppingArtKind,
    val merchantName: String
)

data class CitySupermarketStore(
    val id: String,
    val name: String,
    val deliveryTime: String,
    val cashbackLabel: String,
    val logoKind: StoreLogoKind,
    val bgColor: Color
)

data class CityGroceryProduct(
    val id: String,
    val title: String,
    val priceText: String,
    val storeName: String,
    val artKind: GroceryArtKind
)

data class CityEventPoster(
    val id: String,
    val categoryAndDate: String,
    val title: String,
    val venue: String,
    val priceFrom: String,
    val artKind: EventArtKind
)

data class CityTravelDestination(
    val id: String,
    val title: String,
    val priceFrom: String,
    val cashbackLabel: String,
    val artKind: TravelArtKind
)

data class CityGameItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val artKind: GameArtKind
)

data class CityPromoCodeItem(
    val code: String,
    val title: String,
    val description: String,
    val expiry: String
)

data class CityOrderItem(
    val id: String,
    val title: String,
    val status: String,
    val date: String,
    val totalText: String
)

data class CitySearchResult(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
)

object CityCatalog {
    val availableCities: List<String> = listOf(
        "Мытищи",
        "Москва",
        "Санкт-Петербург",
        "Казань",
        "Екатеринбург"
    )

    val shortcuts: List<CityShortcutItem> = listOf(
        CityShortcutItem(
            id = "sc_travel",
            label = "Путешествия",
            kind = CityShortcutKind.TRAVEL,
            accentColor = Color(0xFFFF7A00),
            description = "Авиабилеты, ж/д билеты и туры с кэшбэком до 10%"
        ),
        CityShortcutItem(
            id = "sc_afisha",
            label = "Афиша",
            kind = CityShortcutKind.AFISHA,
            accentColor = Color(0xFFE95C8A),
            description = "Концерты, театры, выставки и стендап с кэшбэком до 20%"
        ),
        CityShortcutItem(
            id = "sc_hotels",
            label = "Отели",
            kind = CityShortcutKind.HOTELS,
            accentColor = Color(0xFFFF8A00),
            description = "Бронирование отелей и апартаментов по России и миру"
        ),
        CityShortcutItem(
            id = "sc_prizograd",
            label = "Призоград",
            kind = CityShortcutKind.PRIZOGRAD,
            accentColor = Color(0xFFA77BFF),
            description = "Розыгрыш 10 000 000 ₽ на счёт и ценных призов каждые 2 недели"
        ),
        CityShortcutItem(
            id = "sc_cinema",
            label = "Кино",
            kind = CityShortcutKind.CINEMA,
            accentColor = Color(0xFF428BF9),
            description = "Электронные билеты без комиссии в кинотеатры города"
        ),
        CityShortcutItem(
            id = "sc_pharmacy",
            label = "Аптеки",
            kind = CityShortcutKind.PHARMACY,
            accentColor = Color(0xFF22C58B),
            description = "Поиск лекарств рядом и самовывоз с кэшбэком до 5%"
        )
    )

    val shoppingDeals: List<CityShoppingDeal> = listOf(
        CityShoppingDeal(
            id = "deal_tree",
            title = "Ёлка искусственная новогодняя 180 см",
            priceText = "7 990 ₽",
            oldPriceText = "52 650 ₽",
            bonusText = "79",
            artKind = ShoppingArtKind.CHRISTMAS_TREE,
            merchantName = "Шопинг"
        ),
        CityShoppingDeal(
            id = "deal_tv",
            title = "Телевизор TCL 55″ QD-Mini LED",
            priceText = "47 485 ₽",
            oldPriceText = "54 990 ₽",
            bonusText = "4 748",
            artKind = ShoppingArtKind.MINI_LED_TV,
            merchantName = "М.Видео"
        ),
        CityShoppingDeal(
            id = "deal_audio",
            title = "Беспроводные наушники Studio ANC",
            priceText = "14 990 ₽",
            oldPriceText = "19 990 ₽",
            bonusText = "1 499",
            artKind = ShoppingArtKind.HEADPHONES,
            merchantName = "Шопинг"
        )
    )

    val supermarkets: List<CitySupermarketStore> = listOf(
        CitySupermarketStore(
            id = "st_five",
            name = "Пятёрочка",
            deliveryTime = "20 – 35 мин",
            cashbackLabel = "1%",
            logoKind = StoreLogoKind.FIVE_STORE,
            bgColor = Color(0xFF009B3A)
        ),
        CitySupermarketStore(
            id = "st_clover",
            name = "Перекрёсток",
            deliveryTime = "45 – 60 мин",
            cashbackLabel = "1%",
            logoKind = StoreLogoKind.CLOVER_STORE,
            bgColor = Color(0xFF0B6E39)
        ),
        CitySupermarketStore(
            id = "st_ring",
            name = "Самокат",
            deliveryTime = "25 мин",
            cashbackLabel = "1%",
            logoKind = StoreLogoKind.RING_STORE,
            bgColor = Color(0xFFFF3366)
        ),
        CitySupermarketStore(
            id = "st_basket",
            name = "ВкусВилл",
            deliveryTime = "35 мин",
            cashbackLabel = "3%",
            logoKind = StoreLogoKind.BASKET_STORE,
            bgColor = Color(0xFF1A9E52)
        )
    )

    val groceryProducts: List<CityGroceryProduct> = listOf(
        CityGroceryProduct(
            id = "gr_sausage",
            title = "Колбаса Клинский Докторская",
            priceText = "159,99 ₽",
            storeName = "Пятёрочка",
            artKind = GroceryArtKind.SAUSAGE
        ),
        CityGroceryProduct(
            id = "gr_eggs",
            title = "Яйцо куриное Село Зелёное C1",
            priceText = "129,99 ₽",
            storeName = "Пятёрочка",
            artKind = GroceryArtKind.EGGS
        ),
        CityGroceryProduct(
            id = "gr_cheese",
            title = "Сыр Российский 200 г",
            priceText = "159 ₽",
            storeName = "Пятёрочка",
            artKind = GroceryArtKind.CHEESE
        )
    )

    val travelDestinations: List<CityTravelDestination> = listOf(
        CityTravelDestination(
            id = "tr_msk",
            title = "Отели в Москве",
            priceFrom = "от 2 190 ₽",
            cashbackLabel = "до 10%",
            artKind = TravelArtKind.MOSCOW
        ),
        CityTravelDestination(
            id = "tr_spb",
            title = "Отели в Санкт-Петербурге",
            priceFrom = "от 1 500 ₽",
            cashbackLabel = "до 10%",
            artKind = TravelArtKind.SPB
        ),
        CityTravelDestination(
            id = "tr_kzn",
            title = "Отели в Казани",
            priceFrom = "от 1 890 ₽",
            cashbackLabel = "до 10%",
            artKind = TravelArtKind.KAZAN
        )
    )

    val games: List<CityGameItem> = listOf(
        CityGameItem(
            id = "gm_quizzy",
            title = "Квизи",
            subtitle = "Проверяйте знания",
            artKind = GameArtKind.CONSOLE
        ),
        CityGameItem(
            id = "gm_five",
            title = "5 букв",
            subtitle = "Игра-головоломка",
            artKind = GameArtKind.FIVE_LETTERS
        ),
        CityGameItem(
            id = "gm_priz",
            title = "Призоград",
            subtitle = "Выигрывайте призы",
            artKind = GameArtKind.QUIZ_STAR
        )
    )

    val promoCodes: List<CityPromoCodeItem> = listOf(
        CityPromoCodeItem(
            code = "ZIMA10",
            title = "Скидка 10% в Шопинге",
            description = "На первый заказ от 3 000 ₽ в разделе «Шопинг»",
            expiry = "До 31 декабря"
        ),
        CityPromoCodeItem(
            code = "EDA300",
            title = "−300 ₽ в Перекрёстке",
            description = "На доставку продуктов от 1 500 ₽",
            expiry = "До 28 декабря"
        ),
        CityPromoCodeItem(
            code = "FUEL5",
            title = "+5% кэшбэка на Топливо",
            description = "На первую заправку от 1 000 ₽ через Город",
            expiry = "До 15 января"
        )
    )

    val recentOrders: List<CityOrderItem> = listOf(
        CityOrderItem(
            id = "ord_1",
            title = "Пятёрочка • Доставка продуктов",
            status = "Доставлен",
            date = "Вчера, 19:40",
            totalText = "1 840 ₽"
        ),
        CityOrderItem(
            id = "ord_2",
            title = "Топливо • АЗС № 114 (АИ-95)",
            status = "Оплачен • +120 ₽ кэшбэк",
            date = "14 декабря",
            totalText = "2 400 ₽"
        )
    )

    fun eventsForCity(city: String): List<CityEventPoster> {
        val safeCity = city.ifBlank { "Мытищи" }
        return listOf(
            CityEventPoster(
                id = "ev_disco",
                categoryAndDate = "Концерты · 4 января",
                title = "Дискотека Союз ($safeCity)",
                venue = "ДК «Яуза»",
                priceFrom = "от 1 800 ₽",
                artKind = EventArtKind.DISCO_BALL
            ),
            CityEventPoster(
                id = "ev_theater",
                categoryAndDate = "Театр · 12 января",
                title = "Щелкунчик. Праздничный балет",
                venue = "Центральный зал",
                priceFrom = "от 2 500 ₽",
                artKind = EventArtKind.THEATER_STAGE
            ),
            CityEventPoster(
                id = "ev_standup",
                categoryAndDate = "Стендап · 18 января",
                title = "Большой зимний концерт",
                venue = "Клуб «Арена»",
                priceFrom = "от 1 200 ₽",
                artKind = EventArtKind.STANDUP_MIC
            )
        )
    }

    fun search(query: String, city: String): List<CitySearchResult> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return emptyList()

        val results = mutableListOf<CitySearchResult>()
        val bento = listOf(
            CitySearchResult("b_fuel", "Топливо", "Оплата на АЗС без очереди", "до 10%"),
            CitySearchResult("b_super", "Супермаркеты", "Доставка продуктов домой", "1%"),
            CitySearchResult("b_shop", "Шопинг", "Скидки и кэшбэк у партнёров", "до 31%"),
            CitySearchResult("b_dolyami", "Здесь можно Долями", "Оплата покупок 4 частями", "0%"),
            CitySearchResult("b_blood", "Исследования крови", "Здоровье • популярные анализы", "до 5%"),
            CitySearchResult("b_vitamins", "Витамины", "Здоровье • чекап организма", "до 5%"),
            CitySearchResult("b_inf", "Инфекции", "Здоровье • лабораторные тесты", "до 5%")
        )

        bento.forEach { item ->
            if (item.title.contains(normalized, ignoreCase = true) ||
                item.subtitle.contains(normalized, ignoreCase = true)
            ) {
                results.add(item)
            }
        }

        shortcuts.forEach { sc ->
            if (sc.label.contains(normalized, ignoreCase = true) ||
                sc.description.contains(normalized, ignoreCase = true)
            ) {
                results.add(CitySearchResult(sc.id, sc.label, sc.description, "Сервис"))
            }
        }

        shoppingDeals.forEach { deal ->
            if (deal.title.contains(normalized, ignoreCase = true) ||
                deal.merchantName.contains(normalized, ignoreCase = true)
            ) {
                results.add(CitySearchResult(deal.id, deal.title, "${deal.merchantName} • ${deal.priceText}", "+${deal.bonusText}"))
            }
        }

        supermarkets.forEach { st ->
            if (st.name.contains(normalized, ignoreCase = true)) {
                results.add(CitySearchResult(st.id, st.name, "Доставка ${st.deliveryTime}", st.cashbackLabel))
            }
        }

        groceryProducts.forEach { prod ->
            if (prod.title.contains(normalized, ignoreCase = true)) {
                results.add(CitySearchResult(prod.id, prod.title, prod.storeName, prod.priceText))
            }
        }

        eventsForCity(city).forEach { ev ->
            if (ev.title.contains(normalized, ignoreCase = true) ||
                ev.categoryAndDate.contains(normalized, ignoreCase = true)
            ) {
                results.add(CitySearchResult(ev.id, ev.title, ev.categoryAndDate, ev.priceFrom))
            }
        }

        travelDestinations.forEach { tr ->
            if (tr.title.contains(normalized, ignoreCase = true)) {
                results.add(CitySearchResult(tr.id, tr.title, tr.priceFrom, tr.cashbackLabel))
            }
        }

        return results
    }
}
