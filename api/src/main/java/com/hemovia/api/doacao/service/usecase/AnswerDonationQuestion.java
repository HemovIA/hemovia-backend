package com.hemovia.api.doacao.service.usecase;

import com.hemovia.api.doacao.dto.request.DonationChatRequest.Message;
import com.hemovia.api.doacao.dto.response.DonationChatResponse;
import com.hemovia.api.compartilhado.model.exception.InvalidDataException;
import com.hemovia.api.doacao.service.chat.DonationChatCatalog;
import com.hemovia.api.doacao.service.port.output.DonationChatInterpreter;

import java.util.List;

public class AnswerDonationQuestion {

    private final DonationChatCatalog catalog;
    private final DonationChatInterpreter interpreter;

    public AnswerDonationQuestion(DonationChatCatalog catalog, DonationChatInterpreter interpreter) {
        this.catalog = catalog;
        this.interpreter = interpreter;
    }

    public DonationChatResponse answer(List<Message> messages) {
        if (!"user".equals(messages.getLast().role())) {
            throw new InvalidDataException("A última mensagem deve ser uma pergunta do usuário.");
        }

        List<Message> context = messages.stream()
                .map(message -> new Message(message.role(), message.content().strip()))
                .toList();
        return catalog.respond(interpreter.selectCards(context));
    }
}

