package net.vinh.hatred.api.server;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ServerPropertiesEditor {
    private static final String FILE_NAME = "server.properties";

    private ServerPropertiesEditor() {}

    public static void setPropertyAndShutdownServer(MinecraftServer server, String key, String value, Text disconnectMessage) throws IOException {
        threadAssertion(server);
        setProperty(server.getRunDirectory(), key, value);
        disconnectAndShutdownServer(server, disconnectMessage);
    }

    public static void setPropertiesAndShutdownServer(MinecraftServer server, Map<String, String> properties, Text disconnectMessage) throws IOException {
        threadAssertion(server);
        setProperties(server.getRunDirectory(), properties);
        disconnectAndShutdownServer(server, disconnectMessage);
    }

    public static void setProperty(Path serverDirectory, String key, String value) throws IOException {
        setProperties(serverDirectory, Map.of(key, value));
    }

    public static void setProperties(Path serverDirectory, Map<String, String> properties) throws IOException {
        Objects.requireNonNull(serverDirectory, "serverDirectory");
        Objects.requireNonNull(properties, "properties");

        if (properties.isEmpty()) return;

        for (Map.Entry<String, String> entry : properties.entrySet()) {
            validateKey(entry.getKey());
            validateValue(entry.getValue());
        }

        Path file = serverDirectory.resolve(FILE_NAME);

        String content = Files.readString(file, StandardCharsets.ISO_8859_1);
        List<String> lines = new ArrayList<>(
                Arrays.asList(content.split("(?<=\\n)", -1))
        );

        Set<String> updatedKeys = new HashSet<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String lineEnding = line.endsWith("\r\n") ? "\r\n"
                    : line.endsWith("\n") ? "\n"
                    : "";

            String actualLine = line.substring(
                    0, line.length() - lineEnding.length()
            );

            String key = extractKey(actualLine);

            if (key == null || !properties.containsKey(key)) continue;

            int start = 0;

            while (start < actualLine.length()
                    && Character.isWhitespace(actualLine.charAt(start))) {
                start++;
            }

            int separator = findSeparator(actualLine, start);

            int valueStart = findValueStart(actualLine, separator);

            String prefix = actualLine.substring(0, valueStart);
            lines.set(i, prefix + escapeValue(properties.get(key)) + lineEnding);

            updatedKeys.add(key);
        }

        StringBuilder result = new StringBuilder();

        for (String line : lines) {
            result.append(line);
        }

        for (Map.Entry<String, String> entry : properties.entrySet()) {
            if (updatedKeys.contains(entry.getKey())) continue;

            if (!result.isEmpty()
                    && result.charAt(result.length() - 1) != '\n') {
                result.append(System.lineSeparator());
            }

            result.append(entry.getKey())
                    .append('=')
                    .append(escapeValue(entry.getValue()))
                    .append(System.lineSeparator());
        }

        Files.writeString(file, result, StandardCharsets.ISO_8859_1);
    }

    public static String getProperty(Path serverDirectory, String key) throws IOException {
        Objects.requireNonNull(serverDirectory, "serverDirectory");

        validateKey(key);

        Path file = serverDirectory.resolve(FILE_NAME);

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }

        return properties.getProperty(key);
    }

    private static String extractKey(String line) {
        int start = 0;

        while (start < line.length()
                && Character.isWhitespace(line.charAt(start))) {
            start++;
        }

        if (start >= line.length()
                || line.charAt(start) == '#'
                || line.charAt(start) == '!') {
            return null;
        }

        int end = findSeparator(line, start);

        if (end == start) return null;

        return line.substring(start, end);
    }

    private static int findValueStart(String line, int separator) {
        int start = separator;

        while (start < line.length()
                && Character.isWhitespace(line.charAt(start))) {
            start++;
        }

        if (start < line.length()
                && (line.charAt(start) == '=' || line.charAt(start) == ':')) {
            start++;
        }

        while (start < line.length()
                && Character.isWhitespace(line.charAt(start))) {
            start++;
        }

        return start;
    }

    private static int findSeparator(String line, int start) {
        for (int i = start; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '=' || c == ':' || Character.isWhitespace(c)) {
                return i;
            }
        }

        return line.length();
    }

    private static String escapeValue(String value) {
        StringBuilder escaped = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);

            switch (c) {
                case '\\' -> escaped.append("\\\\");
                case '\t' -> escaped.append("\\t");
                case '\f' -> escaped.append("\\f");
                case ' ' -> {
                    if (i == 0) escaped.append("\\ ");
                    else escaped.append(' ');
                }
                default -> {
                    if (c > 0xFF) {
                        escaped.append(String.format("\\u%04X", (int) c));
                    } else {
                        escaped.append(c);
                    }
                }
            }
        }

        return escaped.toString();
    }

    private static void validateKey(String key) {
        Objects.requireNonNull(key, "key");

        if (key.isBlank()
                || key.chars().anyMatch(c ->
                Character.isWhitespace(c)
                        || c == '=' || c == ':' || c == '\\'
                        || c == '#' || c == '!')) {
            throw new IllegalArgumentException("Invalid property key: " + key);
        }
    }

    private static void validateValue(String value) {
        Objects.requireNonNull(value, "value");

        if (value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(
                    "Property values cannot contain line breaks"
            );
        }
    }

    private static void threadAssertion(MinecraftServer server) {
        if(!server.isOnThread()) throw new IllegalStateException("This operation must be performed on the server thread");
    }

    private static void disconnectAndShutdownServer(MinecraftServer server, Text disconnectMessage) {
        threadAssertion(server);

        for (ServerPlayerEntity player : new ArrayList<>(PlayerLookup.all(server))) {
            player.networkHandler.disconnect(disconnectMessage);
        }

        server.stop(false);
    }
}
