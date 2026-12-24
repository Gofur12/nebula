package dev.nebula.client.cosmetic;

import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Loads every cosmetic JSON: first the pack bundled in the mod jar
 * ({@code assets/nebulaclient/cosmetics/<Category>/*.json}), then user files from
 * {@code config/nebulaclient/cosmetics/models/<Category>/*.json}. A user file with the same
 * category + file name replaces the bundled one. A broken file is reported and skipped; it never
 * stops the others from loading.
 */
public final class CosmeticLoader {
    public record Result(List<CosmeticModel> models, List<String> errors) {}

    private static final String RESOURCE_ROOT = "assets/nebulaclient/cosmetics";

    private CosmeticLoader() {}

    public static Path userModelDir() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebulaclient").resolve("cosmetics").resolve("models");
    }

    public static Result loadAll() {
        Map<String, CosmeticModel> byId = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();

        Optional<ModContainer> self = FabricLoader.getInstance().getModContainer(NebulaClient.MOD_ID)
                .or(() -> FabricLoader.getInstance().getModContainer("nebula"));
        if (self.isPresent()) {
            Optional<Path> root = self.get().findPath(RESOURCE_ROOT);
            if (root.isPresent()) scan(root.get(), "bundled", byId, errors);
            else errors.add("Bundled cosmetic folder not found in the mod jar");
        }
        Path user = userModelDir();
        if (Files.isDirectory(user)) scan(user, "config", byId, errors);

        List<CosmeticModel> list = new ArrayList<>(byId.values());
        list.sort(Comparator.<CosmeticModel>comparingInt(m -> m.category().ordinal())
                .thenComparing(m -> m.name().toLowerCase(Locale.ROOT)));
        return new Result(list, errors);
    }

    private static void scan(Path root, String source, Map<String, CosmeticModel> out, List<String> errors) {
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            Path dir = root.resolve(cat.folder);
            if (!Files.isDirectory(dir)) continue;
            List<Path> files;
            try (Stream<Path> s = Files.list(dir)) {
                files = s.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                        .sorted().toList();
            } catch (IOException e) {
                errors.add(cat.folder + ": cannot list folder (" + e.getMessage() + ")");
                continue;
            }
            for (Path file : files) {
                String fileName = file.getFileName().toString();
                String base = fileName.substring(0, fileName.length() - 5);
                try {
                    long size = Files.size(file);
                    if (size > CosmeticParser.MAX_JSON_BYTES) throw new IOException("file too large");
                    CosmeticModel m = CosmeticParser.parse(Files.readAllBytes(file), cat, base, source);
                    CosmeticModel old = out.put(m.id(), m);
                    if (old != null) NebulaClient.LOGGER.info("Cosmetic {} from {} replaces the {} copy", m.id(), source, old.source());
                } catch (IOException | RuntimeException e) {
                    errors.add(cat.folder + "/" + fileName + ": " + e.getMessage());
                    NebulaClient.LOGGER.warn("Skipping cosmetic {}/{}: {}", cat.folder, fileName, e.getMessage());
                }
            }
        }
    }
}
