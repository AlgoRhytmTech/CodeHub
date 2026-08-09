package com.AlgoRhythmTech.codehub.common.util;

import com.AlgoRhythmTech.codehub.common.PathUtils;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PathUtilsTest {

    private final Path storageRoot = Path.of("data/codehub");

    @Test
    void allowsNormalRelativePath() {

        Path result = PathUtils.resolveSecure(
                storageRoot,
                "src/main/App.java"
        );

        assertTrue(result.startsWith(storageRoot.toAbsolutePath().normalize()));
        assertTrue(result.endsWith(Path.of("src/main/App.java")));
    }

    @Test
    void rejectsBlankPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PathUtils.resolveSecure(storageRoot, "")
        );
    }

    @Test
    void rejectsUnixAbsolutePath() {

        assertThrows(
                SecurityException.class,
                () -> PathUtils.resolveSecure(storageRoot, "/etc/passwd")
        );
    }

    @Test
    void rejectsWindowsAbsolutePath() {

        assertThrows(
                SecurityException.class,
                () -> PathUtils.resolveSecure(storageRoot, "C:\\Windows\\System32")
        );
    }

    @Test
    void rejectsParentDirectoryTraversal() {

        assertThrows(
                SecurityException.class,
                () -> PathUtils.resolveSecure(storageRoot, "../secret.txt")
        );
    }

    @Test
    void rejectsDeepParentDirectoryTraversal() {

        assertThrows(
                SecurityException.class,
                () -> PathUtils.resolveSecure(
                        storageRoot,
                        "../../../../../secret.txt"
                )
        );
    }

    @Test
    void rejectsWindowsStyleParentTraversal() {

        assertThrows(
                SecurityException.class,
                () -> PathUtils.resolveSecure(
                        storageRoot,
                        "..\\..\\secret.txt"
                )
        );
    }

    @Test
    void allowsNestedPathInsideStorageRoot() {

        Path result = PathUtils.resolveSecure(
                storageRoot,
                "repositories/1/objects/file.txt"
        );

        assertTrue(
                result.startsWith(
                        storageRoot.toAbsolutePath().normalize()
                )
        );
    }
    @Test
    void normalizesCurrentDirectorySegments() {

        Path result = PathUtils.resolveSecure(
                storageRoot,
                "src/./main/./App.java"
        );

        Path expected = storageRoot
                .toAbsolutePath()
                .normalize()
                .resolve("src/main/App.java")
                .normalize();

        assertEquals(expected, result);
    }

    @Test
    void handlesMixedPathSeparatorsSafely() {

        Path result = PathUtils.resolveSecure(
                storageRoot,
                "repositories\\1/objects\\file.txt"
        );

        assertTrue(
                result.startsWith(
                        storageRoot.toAbsolutePath().normalize()
                )
        );

        assertTrue(result.endsWith(Path.of("repositories", "1", "objects", "file.txt")));
    }
}