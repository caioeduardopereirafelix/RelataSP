package com.br.relatasp.service;

import com.br.relatasp.config.ReporterProperties;
import com.br.relatasp.util.Crypto;
import org.springframework.stereotype.Component;

import java.util.UUID;
import javax.crypto.SecretKey;

@Component
public class ReporterHasher {

    private final SecretKey key;

    public ReporterHasher(ReporterProperties properties) {
        this.key = Crypto.hmacKey(properties.hashSecret(), "app.reporter.hash-secret (REPORTER_HASH)");
    }

    public String reporterHash(UUID reporterId) {
        return Crypto.hmacHex(key, reporterId.toString());
    }

    public static String tokenHash(String token) {
        return Crypto.sha256Hex(token);
    }
}
