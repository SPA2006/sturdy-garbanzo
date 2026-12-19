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
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TRANSPORT_RED = Color(0xFFF14E58)
private val TRANSPORT_BLUE = Color(0xFF428BF9)
private val TRANSPORT_PURPLE = Color(0xFF9E6DE0)
private val TRANSPORT_ORANGE = Color(0xFFE8922D)
private val TRANSPORT_GREEN = Color(0xFF43A047)
private val TRANSPORT_PINK = Color(0xFFE94B8B)
private val TRANSPORT_CYAN = Color(0xFF19A8C7)
private val TRANSPORT_TEAL = Color(0xFF26A69A)
private val TRANSPORT_PERIWINKLE = Color(0xFF8C9EFF)
private val TRANSPORT_CORAL = Color(0xFFF06A6A)

object PaymentDirectoryCatalog {
    val onlineServices: List<PaymentCatalogEntry> = listOf(
        PaymentCatalogEntry("os_claude", "Claude", iconRes = R.drawable.ic_srv_claude, category = "Онлайн-сервисы", defaultAmount = 2000.0),
        PaymentCatalogEntry("os_chatgpt", "ChatGPT", iconRes = R.drawable.ic_srv_chatgpt, category = "Онлайн-сервисы", defaultAmount = 2000.0),
        PaymentCatalogEntry("os_grok", "Grok", iconRes = R.drawable.ic_srv_grok, category = "Онлайн-сервисы", defaultAmount = 1500.0),
        PaymentCatalogEntry("os_cursor", "Cursor", iconRes = R.drawable.ic_srv_cursor, category = "Онлайн-сервисы", defaultAmount = 2000.0),
        PaymentCatalogEntry("os_midjourney", "Midjourney", iconRes = R.drawable.ic_srv_midjourney, category = "Онлайн-сервисы", defaultAmount = 1000.0),
        PaymentCatalogEntry("os_figma", "Figma", iconRes = R.drawable.ic_srv_figma, category = "Онлайн-сервисы", defaultAmount = 1500.0),
        PaymentCatalogEntry("os_telegram", "Telegram", iconRes = R.drawable.ic_srv_telegram, category = "Онлайн-сервисы", defaultAmount = 299.0),
        PaymentCatalogEntry("os_youtube", "YouTube", iconRes = R.drawable.ic_srv_youtube, category = "Онлайн-сервисы", defaultAmount = 500.0),
        PaymentCatalogEntry("os_netflix", "Netflix", iconRes = R.drawable.ic_srv_netflix, category = "Онлайн-сервисы", defaultAmount = 1200.0),
        PaymentCatalogEntry("os_spotify", "Spotify", iconRes = R.drawable.ic_srv_spotify, category = "Онлайн-сервисы", defaultAmount = 500.0),
        PaymentCatalogEntry("os_google", "Google", iconRes = R.drawable.ic_srv_google, category = "Онлайн-сервисы", defaultAmount = 1000.0),
        PaymentCatalogEntry("os_adobe", "Adobe", iconRes = R.drawable.ic_srv_adobe, category = "Онлайн-сервисы", defaultAmount = 2500.0),
        PaymentCatalogEntry("os_jetbrains", "JetBrains", iconRes = R.drawable.ic_srv_jetbrains, category = "Онлайн-сервисы", defaultAmount = 2500.0),
        PaymentCatalogEntry("os_duolingo", "Duolingo", iconRes = R.drawable.ic_srv_duolingo, category = "Онлайн-сервисы", defaultAmount = 700.0),
        PaymentCatalogEntry("os_apple_music", "Apple Music", iconRes = R.drawable.ic_srv_default_cloud, category = "Онлайн-сервисы", defaultAmount = 399.0),
        PaymentCatalogEntry("os_coursera", "Coursera", iconRes = R.drawable.ic_srv_coursera, category = "Онлайн-сервисы", defaultAmount = 3500.0),
        PaymentCatalogEntry("os_miro", "Miro Business", iconRes = R.drawable.ic_srv_miro, category = "Онлайн-сервисы", defaultAmount = 1600.0),
        PaymentCatalogEntry("os_higgsfield", "Higgsfield", iconRes = R.drawable.ic_srv_higgsfield, category = "Онлайн-сервисы", defaultAmount = 1500.0),
        PaymentCatalogEntry("os_1password", "1Password", iconRes = R.drawable.ic_srv_onepassword, category = "Онлайн-сервисы", defaultAmount = 400.0),
        PaymentCatalogEntry("os_capcut", "CapCut", iconRes = R.drawable.ic_srv_capcut, category = "Онлайн-сервисы", defaultAmount = 900.0),
        PaymentCatalogEntry("os_gamma", "Gamma", iconRes = R.drawable.ic_srv_gamma, category = "Онлайн-сервисы", defaultAmount = 1000.0),
        PaymentCatalogEntry("os_disney", "Disney+", iconRes = R.drawable.ic_srv_disney, category = "Онлайн-сервисы", defaultAmount = 900.0),
        PaymentCatalogEntry("os_apple_dev", "Apple Developer", iconRes = R.drawable.ic_srv_default_cloud, category = "Онлайн-сервисы", defaultAmount = 9900.0),
        PaymentCatalogEntry("os_notion", "Notion Business", iconRes = R.drawable.ic_srv_notion, category = "Онлайн-сервисы", defaultAmount = 1500.0),
        PaymentCatalogEntry("os_grammarly", "Grammarly", iconRes = R.drawable.ic_srv_grammarly, category = "Онлайн-сервисы", defaultAmount = 1200.0),
        PaymentCatalogEntry("os_runway", "Runway", iconRes = R.drawable.ic_srv_runway, category = "Онлайн-сервисы", defaultAmount = 1500.0),
        PaymentCatalogEntry("os_elevenlabs", "ElevenLabs", iconRes = R.drawable.ic_srv_elevenlabs, category = "Онлайн-сервисы", defaultAmount = 1000.0),
        PaymentCatalogEntry("os_leonardo", "Leonardo", iconRes = R.drawable.ic_srv_leonardo, category = "Онлайн-сервисы", defaultAmount = 1200.0),
        PaymentCatalogEntry("os_krea", "Krea", iconRes = R.drawable.ic_srv_krea, category = "Онлайн-сервисы", defaultAmount = 1000.0),
        PaymentCatalogEntry("os_lovable", "Lovable", iconRes = R.drawable.ic_srv_lovable, category = "Онлайн-сервисы", defaultAmount = 2000.0),
        PaymentCatalogEntry("os_bolt", "Bolt.new", iconRes = R.drawable.ic_srv_bolt, category = "Онлайн-сервисы", defaultAmount = 2000.0),
        PaymentCatalogEntry("os_magnific", "Magnific", iconRes = R.drawable.ic_srv_magnific, category = "Онлайн-сервисы", defaultAmount = 3500.0),
        PaymentCatalogEntry("os_heygen", "HeyGen Creator", iconRes = R.drawable.ic_srv_heygen, category = "Онлайн-сервисы", defaultAmount = 2900.0),
        PaymentCatalogEntry("os_kling", "Kling", iconRes = R.drawable.ic_srv_kling, category = "Онлайн-сервисы", defaultAmount = 1000.0),
        PaymentCatalogEntry("os_envato", "Envato", iconRes = R.drawable.ic_srv_envato, category = "Онлайн-сервисы", defaultAmount = 1650.0),
        PaymentCatalogEntry("os_datacamp", "DataCamp", iconRes = R.drawable.ic_srv_default_cloud, category = "Онлайн-сервисы", defaultAmount = 2500.0),
        PaymentCatalogEntry("os_bitwarden", "Bitwarden Families", iconRes = R.drawable.ic_srv_bitwarden, category = "Онлайн-сервисы", defaultAmount = 400.0),
        PaymentCatalogEntry("os_myfitnesspal", "MyFitnessPal", iconRes = R.drawable.ic_srv_default_cloud, category = "Онлайн-сервисы", defaultAmount = 990.0)
    )

    val charities: List<PaymentCatalogEntry> = listOf(
        PaymentCatalogEntry("ch_nika", "Ника: Т-Банк удвоит вашу помощь", iconRes = R.drawable.ic_ch_nika, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_dusha_mamy", "Душа мамы", iconRes = R.drawable.ic_ch_dusha_mamy, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_dom_dlya_mamy", "АНО Дом для Мамы", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_demenciya", "АНО Деменция.Нет", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_luchshie_druzya", "БФ Лучшие Друзья", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_narodny_front", "БФ Народный фронт. Все для победы", iconRes = R.drawable.ic_ch_narodny_front, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_iva", "Ива", iconRes = R.drawable.ic_ch_iva, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_sestry", "АНО Центр Сёстры", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_zhivi", "БФ Живи", iconRes = R.drawable.ic_ch_zhivi, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_dobromira", "АНО Добромира", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_podarok_sudby", "Фонд Подарок Судьбы", iconRes = R.drawable.ic_ch_podarok_sudby, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_kraski_mira", "Ассоциация Семей Краски Этого Мира (Москва)", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_svet_v_rukah", "БФ Свет в руках", iconRes = R.drawable.ic_ch_svet_v_rukah, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_yom_yom", "Инклюзивный Центр Йом-Йом", iconRes = R.drawable.ic_ch_yom_yom, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_ruka_pomoshi", "БФ Рука Помощи Бездомным Животным", iconRes = R.drawable.ic_ch_ruka_pomoshi, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_nochlezhka", "Ночлежка", iconRes = R.drawable.ic_ch_nochlezhka, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_podari_zhizn", "БФ Подари Жизнь", iconRes = R.drawable.ic_ch_podari_zhizn, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_turmalin", "Центр Турмалин", iconRes = R.drawable.ic_ch_turmalin, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_vyruchaem", "Фонд Выручаем", iconRes = R.drawable.ic_ch_vyruchaem, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_dolgo_schastlivo", "БФ Долго и Счастливо", iconRes = R.drawable.ic_ch_dolgo_schastlivo, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_obnazhennye", "Фонд Обнаженные Сердца", iconRes = R.drawable.ic_ch_obnazhennye, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_novy_uchitel", "БФ Новый учитель", iconRes = R.drawable.ic_ch_novy_uchitel, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_rey", "БФ Рэй", iconRes = R.drawable.ic_ch_rey, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_everland", "Пространство Равных Возможностей (Everland)", iconRes = R.drawable.ic_ch_everland, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_sborka", "Экоцентр Сборка", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_anton_ryadom", "Антон тут рядом", iconRes = R.drawable.ic_ch_anton_ryadom, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_golfstrim", "БФ Гольфстрим", iconRes = R.drawable.ic_ch_golfstrim, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_upsala", "Упсала-Цирк", iconRes = R.drawable.ic_ch_upsala, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_pamyat", "БФ Память поколений", iconRes = R.drawable.ic_ch_pamyat, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_teply_dom", "БФ Теплый дом", iconRes = R.drawable.ic_ch_teply_dom, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_krug", "БФ Творческое Объединение Круг", iconRes = R.drawable.ic_ch_krug, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_providenie", "БФ Провидение", iconRes = R.drawable.ic_ch_providenie, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_dogs", "БФ Помощь Бездомным Собакам (Животным)", iconRes = R.drawable.ic_ch_dogs, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_stray", "БФ Помощь бездомным беспородным животным", iconRes = R.drawable.ic_ch_stray, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_hrupkie", "БФ Хрупкие Люди", iconRes = R.drawable.ic_ch_hrupkie, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_redcross", "Российский Красный Крест, РКК", iconRes = R.drawable.ic_ch_redcross, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_hearts", "БФ Детские сердца", iconRes = R.drawable.ic_ch_hearts, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_vverh", "АНО Центр Вверх", iconRes = R.drawable.ic_ch_vverh, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_leukemia", "Фонд Борьбы с Лейкемией", iconRes = R.drawable.ic_ch_leukemia, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_soedinenie", "Фонд Со-Единение", iconRes = R.drawable.ic_ch_soedinenie, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_city_animals", "Фонд Защиты Городских Животных", iconRes = R.drawable.ic_ch_city_animals, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_lapa", "Фонд Лапа Дружбы", iconRes = R.drawable.ic_ch_lapa, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_izmeni", "БФ Измени Одну Жизнь", iconRes = R.drawable.ic_ch_izmeni, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_tvoy_dom", "АНО Твой Дом", iconRes = R.drawable.ic_ch_tvoy_dom, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_orbi", "Фонд ОРБИ", iconRes = R.drawable.ic_ch_orbi, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_shagi", "Фонд Шаги", iconRes = R.drawable.ic_ch_shagi, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_zdes", "БФ Здесь и Сейчас", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_hospis", "БФ Первый детский хоспис Свердловской области", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_protyani", "БФ Протяни Руку", iconRes = R.drawable.ic_ch_protyani, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_priyutino", "Фонд Приютино", iconRes = R.drawable.ic_ch_priyutino, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_fizteh", "Физтех-Союз", iconRes = R.drawable.ic_ch_fizteh, category = "Благотворительность", defaultAmount = 1000.0),
        PaymentCatalogEntry("ch_poveryat", "АНО Тебе Поверят (СПб)", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_volontery", "БФ Волонтеры В Помощь Детям Сиротам", iconRes = R.drawable.ic_ch_volontery, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_zastupnik", "АНО Центр помощи Заступник", iconRes = R.drawable.ic_ch_zastupnik, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_kraski", "Благотворительный Фонд Краски Жизни", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_arifmetika", "БФ Арифметика Добра", iconRes = R.drawable.ic_ch_arifmetika, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_sobaki_lyubyat", "Собаки, Которые Любят", iconRes = R.drawable.ic_ch_sobaki_lyubyat, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_prostye", "Простые вещи", iconRes = R.drawable.ic_ch_prostye, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_vershina", "АНО Вершина Первая Помощь", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_pacient", "НО Фонд Поддержки Пациентских Инициатив", iconRes = R.drawable.ic_ch_pacient, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_ne_naprasno", "Фонд Медицинских Решений Не Напрасно", iconRes = R.drawable.ic_ch_ne_naprasno, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_dobrodely", "Доброделы", iconRes = R.drawable.ic_ch_dobrodely, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_redkiy", "Фонд Редкий Случай", iconRes = R.drawable.ic_ch_redkiy, category = "Благотворительность", defaultAmount = 500.0),
        PaymentCatalogEntry("ch_kotodetki", "БФ Котодетки", iconRes = R.drawable.ic_ch_kotodetki, category = "Благотворительность", defaultAmount = 300.0),
        PaymentCatalogEntry("ch_podarok", "БФ Подарок Ангелу", iconRes = R.drawable.ic_ch_default_heart, category = "Благотворительность", defaultAmount = 500.0)
    )

    val transportProviders: List<PaymentCatalogEntry> = listOf(
        PaymentCatalogEntry("tr_troika", "Тройка", iconRes = R.drawable.ic_tr_troika, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_podorozhnik", "Подорожник", iconRes = R.drawable.ic_tr_podorozhnik, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_strelka", "Стрелка", iconRes = R.drawable.ic_tr_strelka, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_avtodor_bal", "Автодор: пополнение баланса", iconRes = R.drawable.ic_tr_avtodor, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_maxim", "Сервис заказа такси Максим", iconRes = R.drawable.ic_tr_maxim, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_taxsee", "Taxsee Driver", iconRes = R.drawable.ic_tr_taxsee, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_zsd", "Западный скоростной диаметр", iconRes = R.drawable.ic_tr_zsd, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_parkovki", "Парковки России. Пополнение парковки", iconRes = R.drawable.ic_tr_parkovki, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_m11", "Платная дорога М11", iconRes = R.drawable.ic_tr_m11, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_avtodor_toll", "Автодор: платные дороги", iconRes = R.drawable.ic_tr_avtodor, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_volga_zubov", "Транспортная карта Волга Зубов", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_gazelkin_cargo", "Газелькин Грузовое такси", iconRes = R.drawable.ic_tr_gazelkin, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_gazelkin_drv", "Газелькин для водителей", iconRes = R.drawable.ic_tr_gazelkin, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_intertos", "Intertos Такси", badgeColor = TRANSPORT_ORANGE, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_parking3", "ТСН Паркинг-3. Город Набережных", badgeColor = TRANSPORT_GREEN, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_garazh_mytishi", "Гараж-Сервис (Мытищи)", badgeColor = TRANSPORT_BLUE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_yaya", "Транспортная Карта Яя", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 300.0),
        PaymentCatalogEntry("tr_prom", "Транспортная Карта Промышленная", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 300.0),
        PaymentCatalogEntry("tr_tayga", "Транспортная Карта Тайга", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 300.0),
        PaymentCatalogEntry("tr_nv", "Транспортная карта Нижневартовск", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_tehkom", "УК Техкомсервис-Королев, машино-место", badgeColor = TRANSPORT_PURPLE, category = "Транспорт", defaultAmount = 2000.0),
        PaymentCatalogEntry("tr_krasnogorka", "ГСК Красногорка-4, гараж", badgeColor = TRANSPORT_ORANGE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_moy_garazh", "ТСН Мой Гараж, гаражи и стоянки", badgeColor = TRANSPORT_ORANGE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_parkingprof", "Паркингпроф-Юг, машино-место", badgeColor = TRANSPORT_PURPLE, category = "Транспорт", defaultAmount = 2000.0),
        PaymentCatalogEntry("tr_shkolnaya", "Ассоциация Школьная 1а, гараж", badgeColor = TRANSPORT_ORANGE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_tushino", "ТСН Новое Тушино", badgeColor = TRANSPORT_PERIWINKLE, category = "Транспорт", defaultAmount = 2000.0),
        PaymentCatalogEntry("tr_molodezhny", "ГПК Молодежный, гаражи и стоянки", badgeColor = TRANSPORT_GREEN, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_veteran", "ГСПК Ветеран, членские взносы", badgeColor = TRANSPORT_CYAN, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_kubinka", "ТСН Кубинка, ЖКУ, машино-место", badgeColor = TRANSPORT_BLUE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_sever", "ГСК Север, гараж: Краснознаменск", badgeColor = TRANSPORT_ORANGE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_zodchiy", "ГСК Зодчий, гаражи и стоянки", badgeColor = TRANSPORT_TEAL, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_baykonur", "ГСК Байконур, членские взносы", badgeColor = TRANSPORT_PERIWINKLE, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_blok2", "ГК Блок-2, гаражи и стоянки", badgeColor = TRANSPORT_PERIWINKLE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_boldyreva", "ТСЖ Болдырева, 5, машино-место", badgeColor = TRANSPORT_ORANGE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_mechta", "ГСК Мечта, услуги", badgeColor = TRANSPORT_PINK, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_govorova173", "КУ, Говорова, 173, гаражи", badgeColor = TRANSPORT_CORAL, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_mozhayskoe", "КУ, Можайское, 87а, гаражи", badgeColor = TRANSPORT_PERIWINKLE, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_chikina", "КУ, Чикина, 12, гаражи", badgeColor = TRANSPORT_CORAL, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_krylova", "КУ, Крылова, 25, гаражи", badgeColor = TRANSPORT_CYAN, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_govorova26b", "КУ, Говорова, 26б, гаражи", badgeColor = TRANSPORT_CORAL, category = "Транспорт", defaultAmount = 1500.0),
        PaymentCatalogEntry("tr_esk_mordovia", "Единая социальная карта (Республика Мордовия)", iconRes = R.drawable.ic_tr_esk_mordovia, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_omka", "Омка", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_etk_chuvashia", "Единая транспортная карта (Чувашская Респ.)", iconRes = R.drawable.ic_tr_etk_chuvashia, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_sitikard", "Транспортная карта Ситикард", iconRes = R.drawable.ic_tr_sitikard, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_tts_tyumen", "ТТС (Тюмень)", badgeColor = TRANSPORT_PURPLE, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kuzbass_nk", "Транспортная карта Кузбасса (Новокузнецк)", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_rubtsovsk", "Транспортная карта Рубцовск", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kuzbass_kaltan", "Транспортная карта Кузбасса (Калтан)", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_moy_vozduh", "Транспортная карта Мой Воздух", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kuzbass_kis", "Транспортная карта Кузбасса (Киселёвск)", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kimry", "Транспортная карта Кимры", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kuzbass_gur", "Транспортная карта Кузбасса (Гурьевск)", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kaspiy", "Транспортная Карта Каспий", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_angarsk", "Социальная система Ангарск", badgeColor = TRANSPORT_PINK, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kamchatka", "Транспортная карта Камчатский край", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kaluga", "Транспортная карта Калужской области", iconRes = R.drawable.ic_tr_kaluga, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_snezhinsk", "Транспортная карта Снежинск", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_hm", "Транспортная карта Ханты-Мансийск", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_etk_school", "Пополнение карты ЕТК и карты школьника", badgeColor = TRANSPORT_BLUE, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_tambov", "Транспортная карта Тамбов", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_staritsa", "Транспортная карта Старица", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_volga_rzhev", "Транспортная карта Волга Ржев", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_kuzbass_belovo", "Транспортная карта Кузбасса (Белово)", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_konakovo", "Транспортная карта Конаково", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_palma_sochi", "Транспортная карта Пальма Сочи", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_volga_tver", "Транспортная карта Волга Тверь", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_stavropol", "Транспортная карта Ставрополье", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_saratov", "Транспортная карта Саратов", iconRes = R.drawable.ic_tr_saratov, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_spb_pass", "Проездной билет Санкт-Петербург", badgeColor = TRANSPORT_PURPLE, category = "Транспорт", defaultAmount = 1000.0),
        PaymentCatalogEntry("tr_lipetsk", "Транспортная карта Липецк", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0),
        PaymentCatalogEntry("tr_orenburg", "Транспортная карта Оренбург", badgeColor = TRANSPORT_RED, category = "Транспорт", defaultAmount = 500.0)
    )

    val internetTvProviders: List<PaymentCatalogEntry> = listOf(
        PaymentCatalogEntry("net_rostelecom", "Ростелеком", iconRes = R.drawable.ic_net_rostelecom, category = "Интернет, ТВ и телефония", defaultAmount = 850.0),
        PaymentCatalogEntry("net_beeline", "билайн: интернет", iconRes = R.drawable.ic_net_beeline, category = "Интернет, ТВ и телефония", defaultAmount = 750.0),
        PaymentCatalogEntry("net_mts_mgts", "МТС и МГТС: интернет, ТВ и телефония", iconRes = R.drawable.ic_logo_mts, category = "Интернет, ТВ и телефония", defaultAmount = 900.0),
        PaymentCatalogEntry("net_mgts", "МГТС", iconRes = R.drawable.ic_logo_mts, category = "Интернет, ТВ и телефония", defaultAmount = 790.0),
        PaymentCatalogEntry("net_domru", "Дом.ру", iconRes = R.drawable.ic_net_domru, category = "Интернет, ТВ и телефония", defaultAmount = 800.0),
        PaymentCatalogEntry("net_mts_home", "МТС Home", iconRes = R.drawable.ic_logo_mts, category = "Интернет, ТВ и телефония", defaultAmount = 850.0),
        PaymentCatalogEntry("net_lovit", "Lovit", iconRes = R.drawable.ic_net_lovit, category = "Интернет, ТВ и телефония", defaultAmount = 700.0),
        PaymentCatalogEntry("net_yota", "Yota: интернет", iconRes = R.drawable.ic_net_yota, category = "Интернет, ТВ и телефония", defaultAmount = 600.0),
        PaymentCatalogEntry("net_ufanet", "Уфанет", iconRes = R.drawable.ic_net_ufanet, category = "Интернет, ТВ и телефония", defaultAmount = 650.0),
        PaymentCatalogEntry("net_ttk", "ТТК: Интернет и ТВ", iconRes = R.drawable.ic_net_ttk, category = "Интернет, ТВ и телефония", defaultAmount = 700.0),
        PaymentCatalogEntry("net_akado", "АКАДО", iconRes = R.drawable.ic_net_akado, category = "Интернет, ТВ и телефония", defaultAmount = 750.0),
        PaymentCatalogEntry("net_sibmedved", "Сибирский Медведь", badgeColor = TRANSPORT_CYAN, badgeIcon = CatalogBadgeIcon.WIFI, category = "Интернет, ТВ и телефония", defaultAmount = 650.0)
    )

    val utilitiesProviders: List<PaymentCatalogEntry> = listOf(
        PaymentCatalogEntry("jkh_gis", "Оплата ЖКУ: ГИС ЖКХ", iconRes = R.drawable.ic_jkh_gis, category = "ЖКХ", defaultAmount = 5200.0),
        PaymentCatalogEntry("jkh_zhku_msk", "ЖКУ-Москва", iconRes = R.drawable.ic_jkh_zhku_moscow, category = "ЖКХ", defaultAmount = 6400.0),
        PaymentCatalogEntry("jkh_mosenergo", "МосЭнергоСбыт", iconRes = R.drawable.ic_jkh_mosenergosbyt, category = "ЖКХ", defaultAmount = 1450.0),
        PaymentCatalogEntry("jkh_mosobleirc_06799", "МосОблЕИРЦ р/с ...06799", iconRes = R.drawable.ic_jkh_mosobleirc, category = "ЖКХ", defaultAmount = 5600.0),
        PaymentCatalogEntry("jkh_bels", "БЭЛС, электроэнергия", iconRes = R.drawable.ic_jkh_bels, category = "ЖКХ", defaultAmount = 1200.0),
        PaymentCatalogEntry("jkh_fkr", "ФКР МКД Московской области (Котловой)", iconRes = R.drawable.ic_jkh_fkr, category = "ЖКХ", defaultAmount = 1100.0),
        PaymentCatalogEntry("jkh_mosobleirc_06635", "МосОблЕИРЦ р/с ...06635", iconRes = R.drawable.ic_jkh_mosobleirc, category = "ЖКХ", defaultAmount = 4800.0),
        PaymentCatalogEntry("jkh_elektroset_myt", "Электросеть (Мытищи)", iconRes = R.drawable.ic_jkh_elektroset, category = "ЖКХ", defaultAmount = 1350.0),
        PaymentCatalogEntry("jkh_mosoblgaz", "Мособлгаз", iconRes = R.drawable.ic_jkh_mosoblgaz, category = "ЖКХ", defaultAmount = 1800.0),
        PaymentCatalogEntry("jkh_samolet_srv", "Самолет Сервис", iconRes = R.drawable.ic_jkh_samolet_servis, category = "ЖКХ", defaultAmount = 5100.0),
        PaymentCatalogEntry("jkh_mosvodokanal", "Мосводоканал (Москва)", iconRes = R.drawable.ic_jkh_mosvodokanal, category = "ЖКХ", defaultAmount = 1600.0),
        PaymentCatalogEntry("jkh_gazprom_mrg", "Газпром межрегионгаз Москва", iconRes = R.drawable.ic_jkh_gazprom_mrg, category = "ЖКХ", defaultAmount = 1900.0),
        PaymentCatalogEntry("jkh_erc_upravdom", "ЕРЦ Управдом Москва", badgeColor = TRANSPORT_BLUE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4900.0),
        PaymentCatalogEntry("jkh_kvartplata24", "Квартплата 24", iconRes = R.drawable.ic_jkh_kvartplata24, category = "ЖКХ", defaultAmount = 4500.0),
        PaymentCatalogEntry("jkh_czhku_mo", "ФГБУ ЦЖКУ Минобороны России", iconRes = R.drawable.ic_jkh_czhku_mo, category = "ЖКХ", defaultAmount = 3700.0),
        PaymentCatalogEntry("jkh_ekolayn", "Эколайн-Воскресенск (Раменское)", iconRes = R.drawable.ic_jkh_ekolayn, category = "ЖКХ", defaultAmount = 750.0),
        PaymentCatalogEntry("jkh_vk_komfort", "ВК Комфорт (Москва)", iconRes = R.drawable.ic_jkh_vk_komfort, category = "ЖКХ", defaultAmount = 5300.0),
        PaymentCatalogEntry("jkh_ekspert_srv", "Эксперт-Сервис (Москва)", iconRes = R.drawable.ic_jkh_ekspert_servis, category = "ЖКХ", defaultAmount = 4800.0),
        PaymentCatalogEntry("jkh_rkc_mytishi", "РКЦ (Мытищи)", badgeColor = TRANSPORT_BLUE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4600.0),
        PaymentCatalogEntry("jkh_triumf", "Триумф (Остров)", badgeColor = TRANSPORT_CYAN, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4200.0),
        PaymentCatalogEntry("jkh_globus", "Глобус (Электросталь)", badgeColor = TRANSPORT_ORANGE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4400.0),
        PaymentCatalogEntry("jkh_vertikal", "Вертикаль (Красногорск)", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5100.0),
        PaymentCatalogEntry("jkh_vysota4884", "УК Высота 4884. Сервис (Химки)", badgeColor = TRANSPORT_GREEN, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5400.0),
        PaymentCatalogEntry("jkh_transinzhstroy", "СЭУ Трансинжстрой (Одинцово)", iconRes = R.drawable.ic_jkh_transinzhstroy, category = "ЖКХ", defaultAmount = 4900.0),
        PaymentCatalogEntry("jkh_vsk_servis", "Высокие Стандарты Качества-Сервис", badgeColor = TRANSPORT_ORANGE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5200.0),
        PaymentCatalogEntry("jkh_hartiya", "Хартия (филиал Московской области)", iconRes = R.drawable.ic_jkh_hartiya, category = "ЖКХ", defaultAmount = 700.0),
        PaymentCatalogEntry("jkh_kp_shelkovo", "КП (Щёлково)", badgeColor = TRANSPORT_ORANGE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4300.0),
        PaymentCatalogEntry("jkh_ekopromservis", "Экопромсервис (Химки)", badgeColor = TRANSPORT_CYAN, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 750.0),
        PaymentCatalogEntry("jkh_zhilekspl", "Жилэксплуатация (Красногорск)", iconRes = R.drawable.ic_jkh_zhilekspl, category = "ЖКХ", defaultAmount = 4700.0),
        PaymentCatalogEntry("jkh_irc_dubna", "ИРЦ Дубна", badgeColor = TRANSPORT_PINK, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4100.0),
        PaymentCatalogEntry("jkh_startstroy", "Стартстрой+ (Чехов)", badgeColor = TRANSPORT_BLUE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4200.0),
        PaymentCatalogEntry("jkh_rembilding", "Рембилдинг (Голубое)", badgeColor = TRANSPORT_RED, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4600.0),
        PaymentCatalogEntry("jkh_ruzskiy_ro", "Рузский Региональный оператор", badgeColor = TRANSPORT_BLUE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 720.0),
        PaymentCatalogEntry("jkh_sp_ro", "Сергиево-Посадский Региональный оператор", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 720.0),
        PaymentCatalogEntry("jkh_kashirskiy_full", "Каширский Региональный оператор", badgeColor = TRANSPORT_RED, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 720.0),
        PaymentCatalogEntry("jkh_guk_dolgoprudny", "ГУК (Долгопрудный)", badgeColor = TRANSPORT_CORAL, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4800.0),
        PaymentCatalogEntry("jkh_zhilremstroy", "Жилремстрой (Голубое)", badgeColor = TRANSPORT_GREEN, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4500.0),
        PaymentCatalogEntry("jkh_allyur", "УК Аллюр (Красногорск)", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5200.0),
        PaymentCatalogEntry("jkh_samolet", "Самолет Энерго (Видное)", badgeColor = TRANSPORT_CORAL, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 3800.0),
        PaymentCatalogEntry("jkh_evrogorod", "УК Еврогород (Химки)", badgeColor = TRANSPORT_RED, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4900.0),
        PaymentCatalogEntry("jkh_dez6", "Управляющая Компания ДЭЗ №6 (Видное)", iconRes = R.drawable.ic_jkh_dez6, category = "ЖКХ", defaultAmount = 4200.0),
        PaymentCatalogEntry("jkh_dom_sc2002", "УК Дом Сервис Центр 2002 (Одинцово)", badgeColor = TRANSPORT_PINK, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5100.0),
        PaymentCatalogEntry("jkh_sonet", "Сонет-Дом", badgeColor = TRANSPORT_PERIWINKLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 3500.0),
        PaymentCatalogEntry("jkh_otrada", "УК Отрада (Отрадное)", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4800.0),
        PaymentCatalogEntry("jkh_khimki_komfort", "Химки-Комфорт, р/с ...869, ЖКУ", badgeColor = TRANSPORT_GREEN, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5400.0),
        PaymentCatalogEntry("jkh_vesta", "Веста-Уют (Раменское)", badgeColor = TRANSPORT_RED, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4300.0),
        PaymentCatalogEntry("jkh_erc_dmd", "ЕРЦ Домодедово", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4600.0),
        PaymentCatalogEntry("jkh_nekrasovskiy", "Некрасовский Водоканал", badgeColor = TRANSPORT_ORANGE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 1900.0),
        PaymentCatalogEntry("jkh_zhilkom_dubna", "Жилкомсервис (Дубна)", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4100.0),
        PaymentCatalogEntry("jkh_megapolis", "Мегаполис (Красногорск)", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5000.0),
        PaymentCatalogEntry("jkh_kashirskiy", "Каширский РО (Домодедово)", badgeColor = TRANSPORT_RED, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 850.0),
        PaymentCatalogEntry("jkh_polet", "УК Полёт (Ногинск)", badgeColor = TRANSPORT_PURPLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4400.0),
        PaymentCatalogEntry("jkh_elitstroy", "Элитстрой (Одинцово)", badgeColor = TRANSPORT_PINK, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5300.0),
        PaymentCatalogEntry("jkh_sukhanovo", "УК Усадьба Суханово (Видное)", badgeColor = TRANSPORT_PERIWINKLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 6100.0),
        PaymentCatalogEntry("jkh_dom_service", "Дом-Сервис (Москва)", badgeColor = TRANSPORT_CORAL, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 5500.0),
        PaymentCatalogEntry("jkh_kit", "Кит - Эксплуатация (Мытищи)", badgeColor = TRANSPORT_TEAL, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4700.0),
        PaymentCatalogEntry("jkh_sk_zheu", "СК ЖЭУ (Химки)", badgeColor = TRANSPORT_PERIWINKLE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4600.0),
        PaymentCatalogEntry("jkh_teleatelye", "Телеателье (Домодедово)", badgeColor = TRANSPORT_PINK, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 650.0),
        PaymentCatalogEntry("jkh_dmd_vodokanal", "Домодедовский Водоканал", badgeColor = TRANSPORT_ORANGE, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 1600.0),
        PaymentCatalogEntry("jkh_tektonika", "Тектоника (Балашиха)", badgeColor = TRANSPORT_TEAL, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 4900.0),
        PaymentCatalogEntry("jkh_lesnoy", "МУП Лесной (Пушкино)", badgeColor = TRANSPORT_CORAL, badgeIcon = CatalogBadgeIcon.UTILITY_BUILDING, category = "ЖКХ", defaultAmount = 3900.0)
    )
}

@Composable
fun OnlineServicesScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    PaymentDirectoryScreen(
        title = "Онлайн-сервисы",
        subtitle = null,
        entries = PaymentDirectoryCatalog.onlineServices,
        cards = cards,
        actionLabel = "Оплатить",
        presetAmounts = listOf(500.0, 1000.0, 2000.0, 5000.0),
        alwaysShowSearchBar = true,
        onBack = onBack,
        onPay = onPay
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharityScreen(
    regionSubtitle: String,
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var showTrustInfo by remember { mutableStateOf(false) }

    PaymentDirectoryScreen(
        title = "Благотворительность",
        subtitle = regionSubtitle,
        entries = PaymentDirectoryCatalog.charities,
        cards = cards,
        actionLabel = "Перевести пожертвование",
        presetAmounts = listOf(100.0, 300.0, 500.0, 1000.0),
        alwaysShowSearchBar = true,
        listHeaderContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { showTrustInfo = true },
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_charity_verify_heart),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Как мы проверяем фонды\nи почему им можно доверять",
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = "Кому помочь",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
        },
        onBack = onBack,
        onPay = onPay
    )

    if (showTrustInfo) {
        ModalBottomSheet(
            onDismissRequest = { showTrustInfo = false },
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
                    text = "Как мы проверяем фонды",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Каждый благотворительный фонд в каталоге проходит юридическую и финансовую проверку: открытая отчётность, регистрация в Минюсте, отсутствие претензий и прозрачные реквизиты. Переводы зачисляются без комиссии банка.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { showTrustInfo = false },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransportScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var showScanReceiptSheet by remember { mutableStateOf(false) }

    PaymentDirectoryScreen(
        title = "Транспорт",
        subtitle = null,
        entries = PaymentDirectoryCatalog.transportProviders,
        cards = cards,
        actionLabel = "Пополнить",
        presetAmounts = listOf(300.0, 500.0, 1000.0, 2000.0),
        alwaysShowSearchBar = false,
        listHeaderContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .clickable { showScanReceiptSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Сканировать квитанцию",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.blue
                )
            }
        },
        onBack = onBack,
        onPay = onPay
    )

    if (showScanReceiptSheet) {
        ModalBottomSheet(
            onDismissRequest = { showScanReceiptSheet = false },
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
                    text = "Сканировать квитанцию",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Наведите камеру на QR-код или штрихкод квитанции парковки, гаражного кооператива или транспортной карты для автоматического заполнения реквизитов.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { showScanReceiptSheet = false },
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilitiesScreen(
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var showScanReceiptSheet by remember { mutableStateOf(false) }

    PaymentDirectoryScreen(
        title = "ЖКХ",
        subtitle = null,
        entries = PaymentDirectoryCatalog.utilitiesProviders,
        cards = cards,
        actionLabel = "Оплатить ЖКУ",
        presetAmounts = listOf(1000.0, 3000.0, 5000.0, 8000.0),
        alwaysShowSearchBar = false,
        listHeaderContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .clickable { showScanReceiptSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Сканировать квитанцию",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.blue
                )
            }
        },
        onBack = onBack,
        onPay = onPay
    )

    if (showScanReceiptSheet) {
        ModalBottomSheet(
            onDismissRequest = { showScanReceiptSheet = false },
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
                    text = "Сканировать квитанцию ЖКХ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Наведите камеру на QR-код квитанции ЕПД, МосОблЕИРЦ или МосЭнергоСбыта — лицевой счёт и сумма заполнятся автоматически.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
                Button(
                    onClick = { showScanReceiptSheet = false },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InternetTvScreen(
    regionSubtitle: String,
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var showQrSheet by remember { mutableStateOf(false) }

    PaymentDirectoryScreen(
        title = "Интернет, ТВ и телефония",
        subtitle = regionSubtitle,
        entries = PaymentDirectoryCatalog.internetTvProviders,
        cards = cards,
        actionLabel = "Оплатить",
        presetAmounts = listOf(500.0, 750.0, 1000.0, 1500.0),
        alwaysShowSearchBar = true,
        showTopBarQrAction = true,
        onTopBarQrClick = { showQrSheet = true },
        onBack = onBack,
        onPay = onPay
    )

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
                    text = "Оплата по QR-коду",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Отсканируйте QR-код с квитанции провайдера интернета или телевидения для быстрой оплаты без ввода номера договора.",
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

@Composable
private fun CatalogEntryAvatar(
    entry: PaymentCatalogEntry,
    size: Dp = 44.dp
) {
    if (entry.iconRes != null) {
        Image(
            painter = painterResource(entry.iconRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(entry.badgeColor ?: TRANSPORT_RED),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (entry.badgeIcon) {
                    CatalogBadgeIcon.BUS -> Icons.Rounded.DirectionsBus
                    CatalogBadgeIcon.UTILITY_BUILDING -> Icons.Rounded.HomeWork
                    CatalogBadgeIcon.WIFI -> Icons.Rounded.Wifi
                },
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentDirectoryScreen(
    title: String,
    subtitle: String?,
    entries: List<PaymentCatalogEntry>,
    cards: List<BankCard>,
    actionLabel: String,
    presetAmounts: List<Double>,
    alwaysShowSearchBar: Boolean,
    showTopBarQrAction: Boolean = false,
    onTopBarQrClick: () -> Unit = {},
    listHeaderContent: (@Composable () -> Unit)? = null,
    onBack: () -> Unit,
    onPay: (String, String, String, Double) -> String?
) {
    val colors = TBankTheme.colors
    var searchExpanded by remember { mutableStateOf(alwaysShowSearchBar) }
    var query by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<PaymentCatalogEntry?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val filtered = remember(entries, query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) entries
        else entries.filter { it.name.contains(trimmed, ignoreCase = true) }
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
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            fontSize = 13.sp,
                            color = colors.blue
                        )
                    }
                }
                if (showTopBarQrAction) {
                    IconButton(onClick = onTopBarQrClick) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = colors.blue
                        )
                    }
                } else if (!alwaysShowSearchBar) {
                    IconButton(
                        onClick = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) query = ""
                        }
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.blue
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (searchExpanded) {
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
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (query.isBlank() && listHeaderContent != null) {
                    item(key = "catalog_header") {
                        listHeaderContent()
                    }
                }

                items(filtered, key = { it.id }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedEntry = entry }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CatalogEntryAvatar(entry = entry)
                        Text(
                            text = entry.name,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    selectedEntry?.let { entry ->
        var selectedCardId by remember(entry.id) { mutableStateOf(cards.firstOrNull()?.id ?: "") }
        var amountText by remember(entry.id) { mutableStateOf(entry.defaultAmount.toInt().toString()) }
        var errorText by remember(entry.id) { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { selectedEntry = null },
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
                    CatalogEntryAvatar(entry = entry)
                    Column {
                        Text(
                            text = entry.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = entry.category,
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
                    items(presetAmounts) { preset ->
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
                        val err = onPay(selectedCardId, entry.name, entry.category, parsed)
                        if (err == null) {
                            statusBanner = "Оплачено ${formatRubles(parsed)} → ${entry.name}"
                            selectedEntry = null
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
                        text = actionLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
