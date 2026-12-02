package org.example.chargewisebackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class ChargeWiseBackendApplication {

    @org.springframework.context.annotation.Bean
    RestClient carbonIntensityClient(@org.springframework.beans.factory.annotation.Value("${carbon-intensity.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }

    public static void main(String[] args) {
        SpringApplication.run(ChargeWiseBackendApplication.class, args);
    }

}
