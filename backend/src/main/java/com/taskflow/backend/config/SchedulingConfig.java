package com.taskflow.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableScheduling
public class SchedulingConfig {

    @Bean
    public Clock applicationClock(

            @Value("${taskflow.reminders.zone:Europe/Bratislava}")
            String zone

    ) {

        return Clock.system(
                ZoneId.of(zone)
        );
    }
}