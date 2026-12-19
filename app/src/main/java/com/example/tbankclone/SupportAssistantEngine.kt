package com.example.tbankclone

object SupportAssistantEngine {
    const val OPERATOR_DISPLAY_NAME = "Алина • Поддержка"
    const val ASSISTANT_DISPLAY_NAME = "Ассистент поддержки"
    const val SUPPORT_PHONE_FREE = "8 800 333-33-33"
    const val SUPPORT_PHONE_INTL = "+7 495 648-11-11"
    private const val TICKET_NUMBER_BASE = 1_000_000L
    private const val TICKET_NUMBER_MOD = 8_999_999L
    private const val MIN_TICKET_TOPIC_LENGTH = 3
    private const val MIN_TICKET_DETAILS_LENGTH = 5
    private const val MAX_GENERIC_TICKET_TOPIC_LEN = 60

    fun initialMessages(): List<ChatMessage> {
        return listOf(
            ChatMessage(
                id = "init_1",
                title = "Здравствуйте! Чем я могу помочь?",
                text = "Помогу с переводами, картами, справками, кредитным рейтингом, снятием наличных или оспариванием операций.\n\nЕсли нужен живой специалист, напишите «Позвать оператора» в этот чат.",
                time = "08:05",
                dateLabel = "Сегодня",
                sender = ChatSender.ASSISTANT,
                canRate = false
            ),
            ChatMessage(
                id = "init_rating",
                text = "Оцените работу поддержки",
                time = "08:05",
                dateLabel = "Сегодня",
                sender = ChatSender.ASSISTANT,
                isRatingPrompt = true
            )
        )
    }

    fun initialTickets(): List<SupportTicket> {
        return listOf(
            SupportTicket(
                id = "ticket_init_1",
                number = "№ 5-8421903",
                topic = "Начисление кэшбэка за такси",
                details = "Проверили операцию Яндекс Go: повышенный кэшбэк 5% начислен корректно.",
                dateLabel = "12 декабря",
                status = SupportTicketStatus.RESOLVED
            )
        )
    }

    fun faqItems(): List<SupportFaqItem> {
        return listOf(
            SupportFaqItem(
                id = "faq_sbp",
                category = "Переводы",
                question = "Какие лимиты на переводы по СБП?",
                answer = "Переводы себе в другие банки по СБП бесплатны до 30 000 000 ₽ в месяц. Переводы другим людям — без комиссии до 100 000 ₽ в месяц, далее 0,5% (максимум 1 500 ₽).",
                promptText = "Расскажи про лимиты СБП"
            ),
            SupportFaqItem(
                id = "faq_freeze",
                category = "Карты",
                question = "Чем заморозка отличается от блокировки карты?",
                answer = "Заморозка временно останавливает покупки и снятия наличных — вы можете в любой момент разморозить карту обратно. Постоянная блокировка закрывает пластик без возможности восстановления.",
                promptText = "Нужно заморозить карту"
            ),
            SupportFaqItem(
                id = "faq_dispute",
                category = "Операции",
                question = "Как оспорить списание или вернуть деньги за покупку?",
                answer = "Прикрепите нужную операцию в чат через кнопку «+» и выберите «Оспорить операцию». Мы зарегистрируем обращение и проверим списание.",
                promptText = "Хочу оспорить операцию"
            ),
            SupportFaqItem(
                id = "faq_cert",
                category = "Справки",
                question = "Как получить справку о доступном остатке?",
                answer = "Справку о доступном остатке, выписку по счёту или справку для визы можно сформировать прямо в чате за несколько секунд.",
                promptText = "Нужна справка о доступном остатке"
            ),
            SupportFaqItem(
                id = "faq_credit",
                category = "Кредиты",
                question = "Как проверить кредитный рейтинг и нагрузку?",
                answer = "Кредитный рейтинг от 1 до 999 баллов, факторы влияния и расчёт долговой нагрузки доступны в разделе «Кредиты» на главном экране.",
                promptText = "Покажи мой кредитный рейтинг"
            )
        )
    }

    fun filterMessages(messages: List<ChatMessage>, query: String): List<ChatMessage> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return messages
        return messages.filter { msg ->
            msg.text.contains(trimmed, ignoreCase = true) ||
                (msg.attachment?.title?.contains(trimmed, ignoreCase = true) == true) ||
                (msg.attachment?.subtitle?.contains(trimmed, ignoreCase = true) == true)
        }
    }

    fun validateTicketInput(topic: String, details: String): String? {
        if (topic.trim().length < MIN_TICKET_TOPIC_LENGTH) {
            return "Укажите тему обращения (от $MIN_TICKET_TOPIC_LENGTH символов)"
        }
        if (details.trim().length < MIN_TICKET_DETAILS_LENGTH) {
            return "Опишите ситуацию подробнее"
        }
        return null
    }

    fun createTicket(topic: String, details: String, timestampMs: Long): SupportTicket {
        val numericPart = TICKET_NUMBER_BASE + (timestampMs % TICKET_NUMBER_MOD)
        return SupportTicket(
            id = "ticket_$timestampMs",
            number = "№ 5-$numericPart",
            topic = topic.trim(),
            details = details.trim(),
            dateLabel = "Сегодня",
            status = SupportTicketStatus.IN_PROGRESS
        )
    }

    fun buildReply(
        userText: String,
        attachment: ChatAttachment?,
        state: BankUiState,
        operatorConnected: Boolean
    ): SupportReplyPlan {
        val lower = userText.lowercase()
        val currentSender = if (operatorConnected) ChatSender.OPERATOR else ChatSender.ASSISTANT

        if (attachment != null) {
            return buildAttachmentReply(attachment, state, currentSender, operatorConnected)
        }

        if ("оператор" in lower || "человек" in lower || "специалист" in lower) {
            return SupportReplyPlan(
                text = if (operatorConnected) {
                    "Я уже в чате, это Алина. Опишите ваш вопрос подробнее — помогу прямо сейчас."
                } else {
                    "Здравствуйте! К диалогу подключилась специалист Алина. Готова помочь по вашему вопросу."
                },
                sender = ChatSender.OPERATOR,
                canRate = false,
                connectOperator = true
            )
        }

        if ("заблок" in lower || "замороз" in lower || "потерял" in lower) {
            val primaryCard = state.cards.firstOrNull()
            val statusText = when {
                primaryCard == null -> "У вас пока нет активных карт."
                primaryCard.isFrozen -> "Карта ${primaryCard.title} •• ${primaryCard.lastFourDigits} уже заморожена — списания по ней остановлены."
                else -> "Вы можете мгновенно заморозить карту ${primaryCard.title} •• ${primaryCard.lastFourDigits} кнопкой ниже. Позже её можно разморозить в один клик."
            }
            val actions = if (primaryCard != null) {
                listOf(
                    ChatAction(
                        id = "act_freeze_${primaryCard.id}",
                        label = if (primaryCard.isFrozen) {
                            "Разморозить ${primaryCard.title} •• ${primaryCard.lastFourDigits}"
                        } else {
                            "Заморозить ${primaryCard.title} •• ${primaryCard.lastFourDigits}"
                        },
                        type = ChatActionType.TOGGLE_CARD_FREEZE,
                        targetId = primaryCard.id
                    ),
                    ChatAction(
                        id = "act_card_${primaryCard.id}",
                        label = "Открыть настройки карты",
                        type = ChatActionType.OPEN_CARD_DETAILS,
                        targetId = primaryCard.id
                    )
                )
            } else {
                emptyList()
            }
            return SupportReplyPlan(
                text = statusText,
                sender = currentSender,
                actions = actions
            )
        }

        if ("кредит" in lower || "рейтинг" in lower || "нагрузк" in lower || "досроч" in lower) {
            val zone = CreditHealthCalculator.resolveRatingZone(state.creditScore)
            val loansLine = if (state.loans.isEmpty()) {
                "Активных кредитов сейчас нет."
            } else {
                "Активных кредитов: ${state.loans.size}, общий долг ${formatRubles(state.loans.sumOf { it.remainingPrincipal })}."
            }
            return SupportReplyPlan(
                text = "Ваш кредитный рейтинг: ${state.creditScore} из ${CreditHealthCalculator.MAX_CREDIT_SCORE} (${zone.label}). $loansLine Детали факторов и расчёт нагрузки доступны в разделе «Кредиты».",
                sender = currentSender,
                actions = listOf(
                    ChatAction(
                        id = "act_open_credits",
                        label = "Открыть раздел «Кредиты»",
                        type = ChatActionType.OPEN_CREDITS
                    )
                )
            )
        }

        if ("справк" in lower || "выписк" in lower) {
            return SupportReplyPlan(
                text = "Выберите нужный документ — сформирую PDF и сразу отправлю сюда в чат:",
                sender = currentSender,
                actions = listOf(
                    ChatAction(
                        id = "act_cert_balance",
                        label = "Справка о доступном остатке",
                        type = ChatActionType.ORDER_CERTIFICATE,
                        payload = "Справка о доступном остатке"
                    ),
                    ChatAction(
                        id = "act_cert_statement",
                        label = "Выписка по счёту за 30 дней",
                        type = ChatActionType.ORDER_CERTIFICATE,
                        payload = "Выписка по счёту за 30 дней"
                    )
                )
            )
        }

        if ("сбп" in lower || "лимит" in lower || "комисси" in lower) {
            return SupportReplyPlan(
                text = "Лимиты по СБП: себе в другие банки — до 30 000 000 ₽ в месяц без комиссии, другим людям — до 100 000 ₽ в месяц бесплатно, свыше — 0,5% (не более 1 500 ₽).",
                sender = currentSender
            )
        }

        if ("баланс" in lower || "сколько денег" in lower) {
            val totalBalance = state.cards.sumOf { it.balance }
            val breakdown = state.cards.joinToString("\n") { card ->
                "• ${card.title} •• ${card.lastFourDigits}: ${formatRubles(card.balance)}"
            }
            return SupportReplyPlan(
                text = "Суммарный остаток на счетах — ${formatRubles(totalBalance)}:\n$breakdown",
                sender = currentSender
            )
        }

        if ("кэшбэк" in lower || "трат" in lower || ("операц" in lower && "оспор" !in lower)) {
            val totalSpent = state.transactions.filter { !it.isIncome }.sumOf { it.amount }
            val cashback = state.transactions.sumOf { it.cashback }
            return SupportReplyPlan(
                text = "В декабре потрачено ${formatRubles(totalSpent)}, начислено кэшбэка по операциям: ${formatRubles(cashback)}. Активные категории: 1% на всё, 5% на такси и 5% на фастфуд.",
                sender = currentSender,
                actions = listOf(
                    ChatAction(
                        id = "act_open_ops",
                        label = "Открыть «Все операции»",
                        type = ChatActionType.OPEN_OPERATIONS
                    )
                )
            )
        }

        if ("оспор" in lower || "мошен" in lower || "не делал" in lower || "списал" in lower) {
            return SupportReplyPlan(
                text = "Нажмите кнопку «+» слева от поля ввода и прикрепите спорную операцию — я сразу помогу оформить обращение на возврат средств.",
                sender = currentSender,
                actions = listOf(
                    ChatAction(
                        id = "act_call_op_dispute",
                        label = "Подключить специалиста",
                        type = ChatActionType.CONNECT_OPERATOR
                    )
                )
            )
        }

        return if (operatorConnected) {
            SupportReplyPlan(
                text = "Зафиксировала ваш запрос. Уточните детали или нажмите кнопку ниже, чтобы я зарегистрировала официальное обращение с номером.",
                sender = ChatSender.OPERATOR,
                actions = listOf(
                    ChatAction(
                        id = "act_create_ticket_generic",
                        label = "Оформить обращение",
                        type = ChatActionType.CREATE_DISPUTE_TICKET,
                        payload = userText.take(MAX_GENERIC_TICKET_TOPIC_LEN)
                    )
                )
            )
        } else {
            SupportReplyPlan(
                text = "Понял ваш вопрос, но лучше подключить специалиста, чтобы проверить детали счёта. Позвать оператора в чат?",
                sender = ChatSender.ASSISTANT,
                actions = listOf(
                    ChatAction(
                        id = "act_connect_operator",
                        label = "Позвать оператора",
                        type = ChatActionType.CONNECT_OPERATOR
                    )
                ),
                canRate = false
            )
        }
    }

    private fun buildAttachmentReply(
        attachment: ChatAttachment,
        state: BankUiState,
        sender: ChatSender,
        operatorConnected: Boolean
    ): SupportReplyPlan {
        return when (attachment.kind) {
            ChatAttachmentKind.TRANSACTION -> {
                val actions = mutableListOf(
                    ChatAction(
                        id = "act_dispute_${attachment.referenceId ?: "tx"}",
                        label = "Оспорить операцию",
                        type = ChatActionType.CREATE_DISPUTE_TICKET,
                        targetId = attachment.referenceId,
                        payload = "Оспаривание: ${attachment.title} (${attachment.amountText ?: ""})"
                    )
                )
                if (!operatorConnected) {
                    actions.add(
                        ChatAction(
                            id = "act_op_tx",
                            label = "Позвать оператора",
                            type = ChatActionType.CONNECT_OPERATOR
                        )
                    )
                }
                SupportReplyPlan(
                    text = "Вижу операцию «${attachment.title}» (${attachment.amountText ?: ""}). Могу сразу зарегистрировать обращение на оспаривание или подключить специалиста.",
                    sender = sender,
                    actions = actions
                )
            }
            ChatAttachmentKind.CARD -> {
                val card = state.cards.find { it.id == attachment.referenceId }
                val cardSummary = if (card != null) {
                    val stateLabel = if (card.isFrozen) "заморожена" else "активна"
                    "Карта ${card.title} •• ${card.lastFourDigits} сейчас $stateLabel, баланс ${formatRubles(card.balance)}."
                } else {
                    "Получил данные по карте «${attachment.title}». Чем помочь по этому счёту?"
                }
                val actions = if (card != null) {
                    listOf(
                        ChatAction(
                            id = "act_card_freeze_${card.id}",
                            label = if (card.isFrozen) "Разморозить карту" else "Заморозить карту",
                            type = ChatActionType.TOGGLE_CARD_FREEZE,
                            targetId = card.id
                        ),
                        ChatAction(
                            id = "act_card_open_${card.id}",
                            label = "Открыть карту",
                            type = ChatActionType.OPEN_CARD_DETAILS,
                            targetId = card.id
                        )
                    )
                } else {
                    emptyList()
                }
                SupportReplyPlan(
                    text = cardSummary,
                    sender = sender,
                    actions = actions
                )
            }
            ChatAttachmentKind.DOCUMENT -> {
                SupportReplyPlan(
                    text = "Документ «${attachment.title}» готов. Подписан электронной подписью банка и доступен для скачивания.",
                    sender = sender,
                    attachment = ChatAttachment(
                        kind = ChatAttachmentKind.DOCUMENT,
                        title = "${attachment.title}.pdf",
                        subtitle = "Готово • ЭЦП Т-Банка • 128 КБ"
                    )
                )
            }
            ChatAttachmentKind.PHOTO -> {
                SupportReplyPlan(
                    text = "Получил изображение «${attachment.title}». Проверим детали и вернёмся с ответом в течение минуты.",
                    sender = sender,
                    actions = if (operatorConnected) {
                        emptyList()
                    } else {
                        listOf(
                            ChatAction(
                                id = "act_op_photo",
                                label = "Позвать оператора",
                                type = ChatActionType.CONNECT_OPERATOR
                            )
                        )
                    }
                )
            }
        }
    }
}
