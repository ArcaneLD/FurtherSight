package fr.arcane.furthersight.client;

import fr.arcane.furthersight.FurthersightClientChunkManager;
import fr.arcane.furthersight.compat.SodiumCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.loader.api.FabricLoader;

public class FurthersightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (FabricLoader.getInstance().isModLoaded("sodium")) {
            SodiumCompat.init();
        }

        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (world.getChunkManager() instanceof FurthersightClientChunkManager manager) {
                manager.onChunkLoad(chunk);
            }
        });

        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> {
            if (world.getChunkManager() instanceof FurthersightClientChunkManager manager) {
                manager.onChunkUnload(chunk);
            }
        });
    }
}
