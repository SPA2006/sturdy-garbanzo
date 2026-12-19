package com.example.tbankclone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportAssistantEngineTest {

    @Test
    fun creditRatingQuestionUsesLiveStateAndOffersCreditsAction() {
        val state = BankUiState(creditScore = 785, loans = emptyList())
        val plan = SupportAssistantEngine.buildReply(
            userText = "Покажи мой кредитный рейтинг",
            attachment = null,
            state = state,
            operatorConnected = false
        )

        assertTrue(plan.text.contains("785"))
        assertTrue(plan.text.contains("Высокий"))
        assertTrue(plan.text.contains("Активных кредитов сейчас нет"))
        assertTrue(plan.actions.any { it.type == ChatActionType.OPEN_CREDITS })
    }

    @Test
    fun transactionAttachmentOffersDisputeTicketAndOperatorActions() {
        val state = BankUiState()
        val txAttachment = ChatAttachment(
            kind = ChatAttachmentKind.TRANSACTION,
            title = "Пятёрочка",
            subtitle = "Супермаркеты • Сегодня",
            amountText = "−1 840 ₽",
            referenceId = "1"
        )

        val plan = SupportAssistantEngine.buildReply(
            userText = "Не узнаю списание",
            attachment = txAttachment,
            state = state,
            operatorConnected = false
        )

        assertTrue(plan.text.contains("Пятёрочка"))
        assertTrue(plan.actions.any { it.type == ChatActionType.CREATE_DISPUTE_TICKET })
        assertTrue(plan.actions.any { it.type == ChatActionType.CONNECT_OPERATOR })
    }

    @Test
    fun operatorRequestSwitchesSenderToOperator() {
        val plan = SupportAssistantEngine.buildReply(
            userText = "Позвать оператора",
            attachment = null,
            state = BankUiState(),
            operatorConnected = false
        )

        assertEquals(ChatSender.OPERATOR, plan.sender)
        assertTrue(plan.connectOperator)
        assertFalse(plan.canRate)
    }

    @Test
    fun freezeQuestionReflectsActualCardStatus() {
        val frozenCards = BankUiState().cards.mapIndexed { idx, card ->
            if (idx == 0) card.copy(isFrozen = true) else card
        }
        val state = BankUiState(cards = frozenCards)
        val plan = SupportAssistantEngine.buildReply(
            userText = "Заморозить карту",
            attachment = null,
            state = state,
            operatorConnected = false
        )

        assertTrue(plan.text.contains("уже заморожена"))
        val freezeAction = plan.actions.first { it.type == ChatActionType.TOGGLE_CARD_FREEZE }
        assertTrue(freezeAction.label.startsWith("Разморозить"))
    }

    @Test
    fun messageSearchMatchesTextAndAttachmentFields() {
        val messages = listOf(
            ChatMessage(
                id = "1",
                text = "Обычный текст",
                time = "10:00",
                sender = ChatSender.USER
            ),
            ChatMessage(
                id = "2",
                text = "Вопрос по операции",
                time = "10:01",
                sender = ChatSender.USER,
                attachment = ChatAttachment(
                    kind = ChatAttachmentKind.TRANSACTION,
                    title = "Яндекс Go",
                    subtitle = "Такси • Сегодня"
                )
            )
        )

        val matched = SupportAssistantEngine.filterMessages(messages, "яндекс")
        assertEquals(1, matched.size)
        assertEquals("2", matched.first().id)
        assertEquals(2, SupportAssistantEngine.filterMessages(messages, "   ").size)
    }

    @Test
    fun ticketValidationRejectsShortInputsAndCreatesInProgressTicket() {
        assertNotNull(SupportAssistantEngine.validateTicketInput("аб", "Подробное описание"))
        assertNotNull(SupportAssistantEngine.validateTicketInput("Тема", "да"))
        assertNull(SupportAssistantEngine.validateTicketInput("Оспаривание", "Двойное списание в магазине"))

        val ticket = SupportAssistantEngine.createTicket(
            topic = "Оспаривание",
            details = "Двойное списание в магазине",
            timestampMs = 1_700_000_123_456L
        )
        assertTrue(ticket.number.startsWith("№ 5-"))
        assertEquals(SupportTicketStatus.IN_PROGRESS, ticket.status)
    }
}
