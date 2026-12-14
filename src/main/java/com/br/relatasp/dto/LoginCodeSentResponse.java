package com.br.relatasp.dto;

import java.time.Instant;

public record LoginCodeSentResponse(Instant expiresAt, long resendAfterSeconds) {
}
