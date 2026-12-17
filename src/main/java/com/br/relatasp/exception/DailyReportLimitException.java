package com.br.relatasp.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class DailyReportLimitException extends ApiException {

    private final int limit;
    private final long retryAfterSeconds;

    public DailyReportLimitException(int limit, long retryAfterSeconds) {
        super(HttpStatus.TOO_MANY_REQUESTS, "Limite de relatos do dia",
                "Você já enviou " + limit + (limit == 1 ? " relato" : " relatos")
                        + " hoje, o limite por pessoa. Amanhã você pode relatar de novo.");
        this.limit = limit;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    @Override
    public Map<String, Object> properties() {
        return Map.of("dailyLimit", limit);
    }

    @Override
    public HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfterSeconds));
        return headers;
    }
}
