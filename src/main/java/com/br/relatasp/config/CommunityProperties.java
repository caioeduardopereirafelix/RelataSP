package com.br.relatasp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.community")
public record CommunityProperties(
        @DefaultValue("3") int fixedConfirmations
) {
}
