package com.cleaning.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({AppProperties.class, S3Properties.class, TwilioProperties.class})
public class CleaningApplication {

    public static void main(String[] args) {
        SpringApplication.run(CleaningApplication.class, args);
    }
}
