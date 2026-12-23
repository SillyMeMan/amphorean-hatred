package net.vinh.hatred.api.world;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Pair;
import net.minecraft.util.WorldSavePath;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.server.ServerPropertiesEditor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;

public final class WorldCopier {
    private final String prefix;
    private final String suffix;
    private final String newName;
    private final boolean sendAllToNewWorld;
    private final Text disconnectMessage;

    public WorldCopier(String prefix, String suffix, String newName, boolean sendAllToNewWorld, Text disconnectMessage) {
        this.prefix = prefix;
        this.suffix = suffix;
        this.newName = newName;
        this.sendAllToNewWorld = sendAllToNewWorld;
        this.disconnectMessage = disconnectMessage;
    }

    public Path copyAndFinish(MinecraftServer server) throws IOException {
        if (!server.isOnThread()) {
            throw new IllegalStateException("World copying must run on the server thread");
        }

        Path copiedWorld = startCopy(server);
        endCopy(server, copiedWorld);
        return copiedWorld;
    }

    private Path startCopy(MinecraftServer server) throws IOException {
        Path source = server.getSavePath(WorldSavePath.ROOT)
                .toAbsolutePath()
                .normalize();
        Path parent = source.getParent();
        if(parent == null) throw new IOException("Could not determine the saves directory");

        server.save(true, true, true);

        Pair<Path, String> destinationPathAndName = createDestination(parent, newName);

        try {
            copyDirectory(source, destinationPathAndName.getLeft());
            updateLevelName(destinationPathAndName.getLeft(), destinationPathAndName.getRight());
        } catch (Exception exception) {
            try {
                deleteDirectory(destinationPathAndName.getLeft());
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw new IOException("Failed to copy the world", exception);
        }

        return destinationPathAndName.getLeft();
    }

    private void endCopy(MinecraftServer server, Path copiedWorld) {
        if (!sendAllToNewWorld) return;

        if (server.isDedicated()) {
            WorldTransition.transition(server, copiedWorld, disconnectMessage);
            return;
        }

        if (server.isSingleplayer()) {
            for (ServerPlayerEntity player : new ArrayList<>(PlayerLookup.all(server))) {
                if (server.getHostProfile() != null && server.getHostProfile().equals(player.getGameProfile())) {
                    // Nothing for now, this is incomplete
                } else {
                    player.networkHandler.disconnect(disconnectMessage);
                }
            }
        }
    }

    private Pair<Path, String> createDestination(Path parent, String newName) throws IOException {
        String baseName = prefix + newName + suffix;
        int attempt = 0;

        while (true) {
            String name = attempt == 0
                    ? baseName
                    : baseName + " (" + attempt + ")";
            Path destination = parent.resolve(name);

            try {
                Files.createDirectory(destination);
                return new Pair<>(destination, name);
            } catch (FileAlreadyExistsException ignored) {
                attempt++;
            }
        }
    }

    private void copyDirectory(Path source, Path destination) throws IOException {
        Files.walkFileTree(
                source,
                new SimpleFileVisitor<>() {
                    @Override
                    public @NotNull FileVisitResult preVisitDirectory(@NotNull Path dir, @NotNull BasicFileAttributes attrs) throws IOException {
                        Path relative = source.relativize(dir);

                        if(!relative.toString().isEmpty()) {
                            Files.createDirectories(destination.resolve(relative));
                        }

                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                        if (file.getFileName().toString().equals("session.lock")) {
                            return FileVisitResult.CONTINUE;
                        }

                        Path target = destination.resolve(source.relativize(file));

                        Files.createDirectories(target.getParent());

                        Files.copy(file, target, StandardCopyOption.COPY_ATTRIBUTES, LinkOption.NOFOLLOW_LINKS);

                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public @NotNull FileVisitResult postVisitDirectory(@NotNull Path dir, @Nullable IOException exc) throws IOException {
                        if (exc != null) throw exc;
                        return FileVisitResult.CONTINUE;
                    }
                }
        );
    }

    private void updateLevelName(Path directory, String newName) throws IOException {
        Path levelDat = directory.resolve("level.dat");

        NbtCompound root = NbtIo.readCompressed(
                levelDat,
                NbtSizeTracker.ofUnlimitedBytes()
        );

        root.getCompound("Data").ifPresent(nbtCompound -> nbtCompound.putString("LevelName", newName));

        NbtIo.writeCompressed(root, levelDat);

        Path oldLevelDat = directory.resolve("level.dat_old");

        if (Files.exists(oldLevelDat)) {
            NbtCompound oldRoot = NbtIo.readCompressed(
                    oldLevelDat,
                    NbtSizeTracker.ofUnlimitedBytes()
            );

            oldRoot.getCompound("Data").ifPresent(nbtCompound -> nbtCompound.putString("LevelName", newName));

            NbtIo.writeCompressed(oldRoot, oldLevelDat);
        }
    }

    private void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) return;

        Files.walkFileTree(
                directory,
                new SimpleFileVisitor<>() {
                    @Override
                    public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public @NotNull FileVisitResult postVisitDirectory(@NotNull Path dir, @Nullable IOException exc) throws IOException {
                        if (exc != null) throw exc;
                        Files.delete(dir);
                        return FileVisitResult.CONTINUE;
                    }
                }
        );
    }

    public static final class WorldTransition {
        private WorldTransition() {}

        public static void transition(MinecraftServer server, Path copiedWorld, Text disconnectMessage) {
            if (!server.isOnThread()) {
                server.execute(() -> transition(server, copiedWorld, disconnectMessage));
                return;
            }

            try {
                String worldName = copiedWorld.getFileName().toString();

                Path serverDirectory = server.getRunDirectory();

                ServerPropertiesEditor.setProperty(serverDirectory, "level-name", worldName);

                for (ServerPlayerEntity player : new ArrayList<>(PlayerLookup.all(server))) {
                    player.networkHandler.disconnect(disconnectMessage);
                }

                server.stop(false);
            } catch (Exception exception) {
                AmphoreanHatred.LOGGER.error("Failed to transition to the copied world.", exception);
            }
        }
    }
}
