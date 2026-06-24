package io.github.snwlee.accessbroker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AccessBrokerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccessBrokerApplication.class, args);
    }
}
