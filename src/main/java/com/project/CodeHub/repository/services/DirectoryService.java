package com.project.CodeHub.repository.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.stereotype.Service;

@Service
public class DirectoryService {
    
    private final String ROOT_DIRECTORY = "repositories";

    public String createRepositoryDirectory(Long repositoryId) {

        try {
            Path path = Paths.get(ROOT_DIRECTORY, String.valueOf(repositoryId));

            Files.createDirectories(path);

            return path.toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to create repository directory", e);
        }
    }

    public String createBranchDirectory(Long repositoryId, String branchName) {

        try {
            Path path = Paths.get(
                    ROOT_DIRECTORY,
                    String.valueOf(repositoryId),
                    branchName
            );

            Files.createDirectories(path);

            return path.toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to create branch directory", e);
        }
    }
}