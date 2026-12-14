package com.br.relatasp.classifier.service;

import com.anthropic.models.messages.MessageCreateParams;

public interface VisionClient {

    Reply send(MessageCreateParams params);

    record Reply(String text, boolean refused, boolean truncated) {
    }
}
