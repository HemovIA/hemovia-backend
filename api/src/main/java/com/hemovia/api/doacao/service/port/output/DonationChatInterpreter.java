package com.hemovia.api.doacao.service.port.output;

import com.hemovia.api.doacao.dto.request.DonationChatRequest.Message;

import java.util.List;

public interface DonationChatInterpreter {

    List<String> selectCards(List<Message> messages);
}

