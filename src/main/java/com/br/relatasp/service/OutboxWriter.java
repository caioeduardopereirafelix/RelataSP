package com.br.relatasp.service;

import com.br.relatasp.config.TraceContext;
import com.br.relatasp.model.OutboxEvent;
import com.br.relatasp.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OutboxWriter {

    private final OutboxEventRepository outbox;
    private final JsonMapper json;
    private final TraceContext traceContext;

    public void append(Long aggregateId, String type, Map<String, ?> payload, Instant now) {
        outbox.save(OutboxEvent.of(aggregateId, type, json.writeValueAsString(payload), now,
                traceContext.currentTraceParent()));
    }
}
