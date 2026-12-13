package net.vinh.hatred.internal;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.registry.AutoInitializer;
import net.vinh.hatred.api.registry.InitializationEnvironment;

import java.io.*;
import java.lang.invoke.MethodHandles;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class AutoRegistry {
    public static void autoServerBootstrap() {
        bootstrap(InitializationEnvironment.SERVER);
    }

    public static void autoClientBootstrap() {
        bootstrap(InitializationEnvironment.CLIENT);
    }

    public static void autoCommonBootstrap() {
        bootstrap(InitializationEnvironment.COMMON);
    }

    private static void bootstrap(InitializationEnvironment environment) {
        AmphoreanHatred.LOGGER.info("Bootstrapping for: {}", environment);

        for(ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            CustomValue value = mod.getMetadata().getCustomValue("hatred:registry");
            if (value == null) {
                AmphoreanHatred.LOGGER.debug(
                        "The \"hatred:registry\" key is not present for {}",
                        mod.getMetadata().getId()
                );

                continue;
            };

            try {
                String key = switch (environment) {
                    case COMMON -> "common";
                    case CLIENT -> "client";
                    case SERVER -> "server";
                };

                AmphoreanHatred.LOGGER.info(
                        "Loading {} registry classes for {}",
                        key,
                        mod.getMetadata().getId()
                );

                load(value, key, mod);
            } catch (ReflectiveOperationException | IOException e) {
                throw new RuntimeException("Failed loading registry for mod " + mod.getMetadata().getId(), e);
            }
        }
    }

    private static void load(CustomValue value, String key, ModContainer mod) throws ReflectiveOperationException, IOException {
        if (value.getType() != CustomValue.CvType.STRING) {
            throw new IllegalStateException(
                    "'" + key + "' must be a string pointing to the generated json file."
            );
        }

        String fileName = value.getAsString();

        InputStream input = findRegistry(mod, fileName);

        if (input == null) {
            AmphoreanHatred.LOGGER.debug(
                    "No registry file '{}' found for {}. Skipping.",
                    fileName,
                    mod.getMetadata().getId()
            );
            return;
        }

        JsonObject registry = parseRegistry(input);

        JsonElement entries = registry.get(key);

        if (entries == null)
            return;

        if (!entries.isJsonArray()) {
            throw new JsonParseException(
                    "'" + key + "' must be an array"
            );
        }

        InitializationEnvironment expectedEnvironment = switch (key) {
            case "common" -> InitializationEnvironment.COMMON;
            case "client" -> InitializationEnvironment.CLIENT;
            case "server" -> InitializationEnvironment.SERVER;
            default -> throw new IllegalArgumentException("Unexpected environment provided: " + key);
        };

        for(JsonElement entry : entries.getAsJsonArray()) {
            if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                throw new JsonParseException(
                        "Every entry in '" + key + "' must be a class name string"
                );
            }

            String className = entry.getAsString();

            AmphoreanHatred.LOGGER.info("Attempting to load initializer: {}", className);

            Class<?> clazz = Class.forName(
                    className,
                    false,
                    AutoInitializer.class.getClassLoader()
            );

            AutoInitializer annotation = clazz.getAnnotation(AutoInitializer.class);

            if (annotation == null) {
                throw new IllegalStateException(clazz.getName() + " is missing @AutoInitializer");
            }

            if (annotation.value() != expectedEnvironment) {
                throw new IllegalStateException("Environment mismatch for " + clazz.getName());
            }

            AmphoreanHatred.LOGGER.debug("Initializing class: {}", clazz.getName());

            MethodHandles.lookup().ensureInitialized(clazz);

            AmphoreanHatred.LOGGER.debug("Successfully initialized: {}", clazz.getName());
        }
    }

    private static InputStream findRegistry(ModContainer mod, String fileName) throws IOException {
        InputStream generated = AutoInitializer.class
                .getClassLoader()
                .getResourceAsStream(fileName);

        if (generated != null) {
            AmphoreanHatred.LOGGER.debug("Found generated registry: {}", fileName);
            return generated;
        }

        Optional<Path> fallback = mod.findPath(fileName);

        if (fallback.isPresent() && Files.isRegularFile(fallback.get())) {
            AmphoreanHatred.LOGGER.debug("Found packaged registry: {}", fileName);
            return Files.newInputStream(fallback.get());
        }

        return null;
    }

    private static JsonObject parseRegistry(InputStream input) throws IOException {
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);

            if (!element.isJsonObject()) {
                throw new JsonParseException("Registry root must be a JSON object");
            }

            return element.getAsJsonObject();
        }
    }
}
