package fr.arcane.furthersight.compat;

import fr.arcane.furthersight.FurthersightClientChunkManager;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkStatus;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTrackerHolder;

public class SodiumCompat {
        public static void init() {
                FurthersightClientChunkManager.loadCallback.add((clientWorld, worldChunk) -> {
                        ChunkTrackerHolder.get(clientWorld).onChunkStatusAdded(worldChunk.getPos().x,
                                        worldChunk.getPos().z, ChunkStatus.FLAG_ALL);
                });

                FurthersightClientChunkManager.unloadCallback.add((clientWorld, worldChunk) -> {
                        ChunkTrackerHolder.get(clientWorld).onChunkStatusRemoved(worldChunk.getPos().x,
                                        worldChunk.getPos().z, ChunkStatus.FLAG_ALL);
                });
        }
}
