package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Snapshot of discoverable files; extensions alone do not guarantee playback support. */
final class ReplacementFileCatalog {
    private ReplacementFileCatalog() {}

    static List<Path> files(Path root) throws IOException {
        List<Path> result = new ArrayList<>();
        for (Path path : ReplacementFileScanner.scan(root)) {
            if (Files.isReadable(path) && Files.size(path) > 0) result.add(path);
        }
        return List.copyOf(result);
    }

    static List<Path> filesForSources(List<Path> roots) throws IOException {
        if (roots == null) return List.of();
        java.util.LinkedHashSet<Path> result = new java.util.LinkedHashSet<>();
        for (Path root : roots) result.addAll(files(root));
        return List.copyOf(result);
    }
}
