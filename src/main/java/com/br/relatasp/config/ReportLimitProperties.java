package com.br.relatasp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.reports")
public record ReportLimitProperties(
        @DefaultValue("3") int dailyLimit
) {
}
