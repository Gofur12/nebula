package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Discover candidate replacement files. Decoder support is checked separately. */
final class ReplacementFileScanner {
    private ReplacementFileScanner() {}

    static boolean supportedExtension(Path path) {
        if (path == null || path.getFileName() == null) return false;
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".wav") || name.endsWith(".ogg") || name.endsWith(".mp3");
    }

    static List<Path> scan(Path source) throws IOException {
        if (source == null) return List.of();
        Path root = source.toAbsolutePath().normalize();
        if (Files.isRegularFile(root)) return supportedExtension(root) ? List.of(root) : List.of();
        if (!Files.isDirectory(root)) return List.of();
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(ReplacementFileScanner::supportedExtension)
                    .sorted()
                    .toList();
        }
    }
}
