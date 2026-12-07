package dev.limegradient.achievementsets;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(AchievementSets.MODID)
public class AchievementSets {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "achievementsets";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final Path SETS_FOLDER = FMLPaths.GAMEDIR.get().resolve("advancementsets");
    private final AdvancementSetManager advancementSetManager = AdvancementSetManager.getInstance();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public AchievementSets(IEventBus modEventBus, ModContainer modContainer) throws IOException {
        advancementSetManager.loadDefaultSets();

        try {
            Files.createDirectories(SETS_FOLDER);
        } catch (IOException e) {
            LOGGER.error("Could not create {}", SETS_FOLDER, e);
        }

        advancementSetManager.loadModdedSets();
    }
}
