package com.br.relatasp.service;

import com.br.relatasp.config.ReportLimitProperties;
import com.br.relatasp.exception.DailyReportLimitException;
import com.br.relatasp.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@EnableConfigurationProperties(ReportLimitProperties.class)
public class ReportQuotaService {

    static final ZoneId CITY_ZONE = ZoneId.of("America/Sao_Paulo");

    private final ReportRepository reports;
    private final ReporterHasher reporterHasher;
    private final ReportLimitProperties properties;
    private final Clock clock;

    public void check(UUID reporterId) {
        int limit = properties.dailyLimit();
        if (limit <= 0) {
            return;
        }
        Instant now = Instant.now(clock);
        LocalDate today = LocalDate.ofInstant(now, CITY_ZONE);
        Instant startOfDay = today.atStartOfDay(CITY_ZONE).toInstant();
        long sent = reports.countByReporterHashAndCreatedAtGreaterThanEqual(reporterHasher.reporterHash(reporterId),
                startOfDay);
        if (sent >= limit) {
            Instant tomorrow = today.plusDays(1).atStartOfDay(CITY_ZONE).toInstant();
            throw new DailyReportLimitException(limit, Math.max(1, Duration.between(now, tomorrow).toSeconds()));
        }
    }
}
