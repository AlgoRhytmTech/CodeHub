package com.AlgoRhythmTech.codehub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class StorageConfig {

    @Bean
    public Path storageRoot(
            @Value("${devhub.storage.root:./data/devhub}") String storageRoot
    ) throws IOException {

        Path root = Path.of(storageRoot).toAbsolutePath().normalize();

        Files.createDirectories(root);

        return root;
    }
}