package com.xalispain.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class TimeConfig {

    private static final ZoneId ZONE_SENEGAL = ZoneId.of("Africa/Dakar");

    @Bean
    public Clock applicationClock() {
        return Clock.system(ZONE_SENEGAL);
    }
}
