package dev.limegradient.achievementsets;

import com.google.gson.*;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.limegradient.achievementsets.mixins.ClientAdvancementsAccessor;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class AdvancementSetManager {
    private AdvancementSetManager() {}

    private static class Holder {
        private static final AdvancementSetManager INSTANCE = new AdvancementSetManager();
    }

    public static AdvancementSetManager getInstance() {
        return Holder.INSTANCE;
    }

    private final Map<Identifier, Optional<DisplayInfo>> advancementCache = new HashMap<>();
    public List<AdvancementSet> allSets = new ArrayList<>();
    public DisplayInfo getAdvancementByID(Identifier id) {
        return advancementCache.computeIfAbsent(id, AdvancementSetManager::load).orElse(null);
    }
    private static Optional<DisplayInfo> load(Identifier id) {
        final String[] FOLDERS = {"advancement", "advancements"};
        for (String folder : FOLDERS) {
            try (Reader reader = open(id, folder)) {
                if (reader == null) continue;

                JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) continue;

                JsonObject root = parsed.getAsJsonObject();
                if (!root.has("display")) return Optional.empty();

                return DisplayInfo.CODEC.parse(JsonOps.INSTANCE, root.get("display"))
                        .resultOrPartial(err ->
                                AchievementSets.LOGGER.warn("Bad display for {}: {}", id, err));
            } catch (Exception e) {
                AchievementSets.LOGGER.warn("Failed to read advancement {}", id, e);
            }
        }
        return Optional.empty();
    }

    private static Reader open(Identifier id, String folder) throws IOException {
        String relative = "data/" + id.getNamespace() + "/" + folder + "/" + id.getPath() + ".json";

        if (id.getNamespace().equals("minecraft")) {
            InputStream in = Minecraft.class.getResourceAsStream("/" + relative);
            return in == null ? null : new InputStreamReader(in, StandardCharsets.UTF_8);
        }

        IModFileInfo info = ModList.get().getModFileById(id.getNamespace());
        if (info == null) return null;

        Path modPath = info.getFile().getFilePath();

        if (Files.isDirectory(modPath)) {
            Path file = modPath.resolve(relative);
            return Files.exists(file) ? Files.newBufferedReader(file, StandardCharsets.UTF_8) : null;
        }

        try (FileSystem fs = FileSystems.newFileSystem(modPath)) {
            Path file = fs.getPath(relative);
            if (!Files.exists(file)) return null;
            String text = Files.readString(file, StandardCharsets.UTF_8);
            return new StringReader(text);
        }
    }

    public void loadDefaultSets() throws IOException {
        Gson gson = new Gson();

        try (InputStream in = AchievementSets.class.getResourceAsStream("/data/achievementsets/defaults/minecraft.json")) {
            if (in == null) throw new FileNotFoundException("/data/achievementsets/defaults/minecraft.json");
            AdvancementSet[] loadedSets = gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), AdvancementSet[].class);
            Collections.addAll(this.allSets, loadedSets);
        }
    }

    public void loadModdedSets() throws IOException {
        Gson gson = new Gson();

        try (Stream<Path> stream = Files.list(AchievementSets.SETS_FOLDER)) {
            List<Path> setFiles = stream
                    .filter(Files::isRegularFile)
                    .toList();


            for (Path setFile : setFiles) {
                try {
                    String setContent = Files.readString(setFile);
                    if (setContent.isBlank()) throw new FileNotFoundException(setFile.toString());
                    AdvancementSet[] loadedSets = gson.fromJson(setContent, AdvancementSet[].class);
                    Collections.addAll(this.allSets, loadedSets);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (JsonSyntaxException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public boolean hasAdvancement(Identifier id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;

        ClientAdvancements advancements = mc.player.connection.getAdvancements();
        AdvancementHolder holder = advancements.get(id);
        if (holder == null) return false;

        AdvancementProgress progress = ((ClientAdvancementsAccessor) advancements)
                .getProgress()
                .get(holder);

        return progress != null && progress.isDone();
    }

    public int getCompletedAdvancementsCount(AdvancementSet set) {
        int count = 0;

        for (String advancementID : set.advancements) {
            if (hasAdvancement(Identifier.parse(advancementID))) {
                count++;
            }
        }

        return count;
    }

    public int getCompletedSetsCount(List<AdvancementSet> sets) {
        int count = 0;

        for (AdvancementSet set : sets) {
            if (getCompletedAdvancementsCount(set) == set.advancements.length) {
                count++;
            }
        }

        return count;
    }
}
