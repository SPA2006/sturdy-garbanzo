package com.example.tbankclone

object AppContactsCatalog {
    const val MY_PHONE_NUMBER = "+7 915 350-69-97"
    const val RECENT_TOP_UP_NUMBER = "+7 925 062-79-97"
    const val RUSSIAN_MOBILE_DIGIT_COUNT = 11

    val mySelfContact: AppContact = AppContact(
        id = "ct_self",
        name = "Себе",
        shortLabel = "Себе",
        initials = "Т",
        phone = MY_PHONE_NUMBER,
        isTBankClient = true
    )

    val allContacts: List<AppContact> = listOf(
        AppContact("ct_evgeniy", "Евгений Голубев", "Евгений\nГолубев", "ЕГ", "+7 926 962-87-82", isTBankClient = true),
        AppContact("ct_angelina", "Ангелина", "Ангелина", "А", "+7 915 045-30-76", isTBankClient = true),
        AppContact("ct_andrey", "Андрей", "Андрей", "А", "+7 965 338-86-82", isTBankClient = true),
        AppContact("ct_anna", "Анна Беляева", "Анна\nБеляева", "АБ", "+7 985 284-30-32", isTBankClient = true),
        AppContact("ct_anton", "Антон Хохлов", "Антон\nХохлов", "АХ", "+7 920 162-12-00", isTBankClient = true),
        AppContact("ct_konstantin", "Константин Пчелин", "Константин\nПчелин", "КП", "+7 991 443-49-47", isTBankClient = true),
        AppContact("ct_raisa", "Раиса", "Раиса", "Р", "+7 964 525-52-74", isTBankClient = true),
        AppContact("ct_galina", "Галина Динховна", "Галина\nДинховна", "ГД", "+7 980 186-48-25"),
        AppContact("ct_gelya", "Геля", "Геля", "Г", "+7 991 885-99-15"),
        AppContact("ct_georgiy", "Георгий", "Георгий", "Г", "+7 964 775-60-92"),
        AppContact("ct_diana", "Диана", "Диана", "Д", "+7 968 358-17-07"),
        AppContact("ct_egor", "Егор Александрович (Сеченовка)", "Егор\nАлександрович", "Е", "+7 931 513-12-25"),
        AppContact("ct_megafon", "МегаФон", "МегаФон", "М", "+7 0500"),
        AppContact("ct_misha", "Миша (Яхт-клуб)", "Миша", "М", "+7 915 013-41-79"),
        AppContact("ct_my_short", "Мой номер", "Мой номер", "МН", "+7 205"),
        AppContact("ct_mts_qa", "МТС Отдел качества", "МТС Отдел\nкачества", "МК", "+7 916 892-08-51"),
        AppContact("ct_lk_pass", "Пароль Личный кабинет", "Пароль ЛК", "ПК", "+7 10500"),
        AppContact("ct_emergency", "Служба спасения", "Служба\nспасения", "СС", "+7 112"),
        AppContact("ct_stanislav", "Станислав Капитонов", "Станислав\nКапитонов", "СК", "+7 985 739-65-59"),
        AppContact("ct_english", "English (Translator)", "English", "E", "+7 985 999-60-41"),
        AppContact("ct_sim_12", "12 МТС-Плеер", "МТС-Плеер", "", "+7 0548", useGenericAvatar = true),
        AppContact("ct_sim_11", "11 GOOD'OK", "GOOD'OK", "", "+7 0550", useGenericAvatar = true),
        AppContact("ct_sim_07", "07 Услуги МТС", "Услуги МТС", "", "+7 0590", useGenericAvatar = true),
        AppContact("ct_sim_10", "10 Развлечения", "Развлечения", "", "+7 0770", useGenericAvatar = true),
        AppContact("ct_sim_13", "13 Знакомства", "Знакомства", "", "+7 077011", useGenericAvatar = true),
        AppContact("ct_sim_08", "08 Выручай", "Выручай", "", "+7 0880", useGenericAvatar = true),
        AppContact("ct_sim_05", "05 Мой номер", "Мой номер", "", "+7 0887", useGenericAvatar = true),
        AppContact("ct_sim_01", "01 Баланс", "Баланс", "", "+7 100", useGenericAvatar = true),
        AppContact("ct_sim_06", "06 МТС Сервис", "МТС Сервис", "", "+7 111", useGenericAvatar = true),
        AppContact("ct_sim_09", "09 Вторая память", "Вторая память", "", "+7 1114001", useGenericAvatar = true),
        AppContact("ct_sim_04", "04 Служба спасения", "Служба спасения", "", "+7 112", useGenericAvatar = true),
        AppContact("ct_sim_03", "03 Мои расходы", "Мои расходы", "", "+7 152", useGenericAvatar = true)
    )

    val quickTransferContacts: List<AppContact> = listOf(
        mySelfContact,
        allContacts[0],
        allContacts[1],
        allContacts[2]
    )

    val transferableContacts: List<AppContact> = listOf(mySelfContact) +
        allContacts.filter { canTopUpBalance(it.phone) }

    fun normalizeDigits(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.length == 11 && digits.startsWith("8") -> "7" + digits.substring(1)
            digits.length == 10 && digits.startsWith("9") -> "7$digits"
            else -> digits
        }
    }

    fun canTopUpBalance(phone: String): Boolean {
        val digits = normalizeDigits(phone)
        return digits.length == RUSSIAN_MOBILE_DIGIT_COUNT && digits.startsWith("79")
    }

    fun findByPhone(phone: String): AppContact? {
        val target = normalizeDigits(phone)
        if (target.isEmpty()) return null
        if (normalizeDigits(MY_PHONE_NUMBER) == target) return mySelfContact
        return allContacts.firstOrNull { normalizeDigits(it.phone) == target }
    }

    fun filterContacts(query: String, source: List<AppContact> = allContacts): List<AppContact> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return source
        val queryDigits = trimmed.filter { it.isDigit() }
        return source.filter { contact ->
            contact.name.contains(trimmed, ignoreCase = true) ||
                contact.phone.contains(trimmed, ignoreCase = true) ||
                (queryDigits.isNotEmpty() && contact.phone.filter { it.isDigit() }.contains(queryDigits))
        }
    }

    fun formatRussianMobile(raw: String): String {
        val digits = normalizeDigits(raw)
        if (digits.length != RUSSIAN_MOBILE_DIGIT_COUNT) return raw.trim()
        return "+7 ${digits.substring(1, 4)} ${digits.substring(4, 7)}-${digits.substring(7, 9)}-${digits.substring(9, 11)}"
    }
}
