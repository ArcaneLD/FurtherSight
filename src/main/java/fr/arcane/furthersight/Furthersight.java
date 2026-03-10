package fr.arcane.furthersight;

import com.cupboard.config.CupboardConfig;
import fr.arcane.furthersight.config.FurthersightConfig;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientChunkManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Furthersight implements ModInitializer {
    public static final String MOD_ID = "furthersight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static CupboardConfig<FurthersightConfig> config = new CupboardConfig<>(MOD_ID, new FurthersightConfig());

    @Override
    public void onInitialize() {
        LOGGER.info("Furthersight initialized!");
    }
}
