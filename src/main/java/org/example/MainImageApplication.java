package org.example;

import org.example.config.S3Properties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(S3Properties.class)
public class MainImageApplication {

    public static void main(String[] args) {
        SpringApplication.run(MainImageApplication.class, args);
    }
}
