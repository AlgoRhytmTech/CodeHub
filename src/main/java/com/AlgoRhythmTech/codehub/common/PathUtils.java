package com.AlgoRhythmTech.codehub.common;

import java.nio.file.Path;
import java.util.Objects;


public final class PathUtils {
    private PathUtils() {}

    public static Path resolveSecure(Path storageRoot, String logicalPath){
        Objects.requireNonNull(storageRoot,"Storage root must not be NULL");

        if(logicalPath == null || logicalPath.isBlank()){
            throw new IllegalArgumentException("Path must not be blank");

        }
        String normalizedInput = logicalPath.replace('\\','/');

        if(normalizedInput.startsWith("/")
        || normalizedInput.matches("^[A-Za-z]:.*")){
            throw new SecurityException("Absolute Paths are not allowed");

        }
        Path root = storageRoot.toAbsolutePath().normalize();

        Path resolved = root.resolve(normalizedInput).normalize();

        if(!resolved.startsWith(root)){
            throw new SecurityException("Path outside of Storage root");

        }
        return resolved;
    }
}
