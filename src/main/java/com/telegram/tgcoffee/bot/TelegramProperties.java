package com.telegram.tgcoffee.bot;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@ConfigurationProperties("telegram-bot")
@Getter
@Setter
@EnableJpaAuditing
public class TelegramProperties {
    private String token;
    private String path;
    private String username;
}
