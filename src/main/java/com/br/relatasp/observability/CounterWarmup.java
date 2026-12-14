package com.br.relatasp.observability;

import com.br.relatasp.model.Category;
import com.br.relatasp.model.ClassificationStatus;
import com.br.relatasp.repository.CategoryRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CounterWarmup {

    private static final List<String> REPORTER_EVENTS =
            List.of("registered", "refreshed", "refresh_reused");

    private final MeterRegistry meters;
    private final CategoryRepository categories;

    @EventListener(ApplicationReadyEvent.class)
    public void register() {
        categories.findAll().stream().map(Category::getCode)
                .forEach(code -> meters.counter("relatasp.reports.received", "category", code));
        for (ClassificationStatus status : ClassificationStatus.values()) {
            if (status != ClassificationStatus.PENDING) {
                meters.counter("relatasp.reports.classified", "status", status.name());
            }
        }
        REPORTER_EVENTS.forEach(event -> meters.counter("relatasp.reporters.events", "event", event));
        List.of("success", "failure").forEach(result -> meters.counter("relatasp.auth.logins", "result", result));
        List.of("sent", "throttled").forEach(result -> meters.counter("relatasp.auth.codes", "result", result));
    }
}
