package fr.arcane.furthersight;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.UnloadChunkS2CPacket;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.network.packet.s2c.play.ChunkData;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.jctools.maps.NonBlockingHashMapLong;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class FurthersightClientChunkManager extends ClientChunkManager {
    private static final int EXTRA_CHUNK_DATA_LEEWAY = 10;
    private final NonBlockingHashMapLong<WorldChunk> chunks = new NonBlockingHashMapLong<>();
    private final Long2ObjectOpenHashMap<UnloadChunkS2CPacket> unloadedOnServer = new Long2ObjectOpenHashMap<>();
    private final ClientWorld world;
    public ClientPlayNetworkHandler packetListener = null;

    public static List<BiConsumer<ClientWorld, WorldChunk>> unloadCallback = new ArrayList<>();
    public static List<BiConsumer<ClientWorld, WorldChunk>> loadCallback = new ArrayList<>();

    public FurthersightClientChunkManager(final ClientWorld world) {
        super(world, Furthersight.config.getCommonConfig().maxRenderDistance);
        this.world = world;
    }

    @Override
    public WorldChunk getChunk(int x, int z, ChunkStatus leastStatus, boolean create) {
        final WorldChunk chunk = chunks.get(ChunkPos.toLong(x, z));
        if (chunk != null) {
            return chunk;
        }

        if (create) {
            return emptyChunk;
        }

        return null;
    }

    @Override
    public String getDebugString() {
        return chunks.size() + ", " + this.getLoadedChunkCount();
    }

    @Override
    public int getLoadedChunkCount() {
        return chunks.size();
    }

    public void setChunkMapRadius(int loadDistance) {
    }

    @Override
    public WorldChunk loadChunkFromPacket(int x, int z, PacketByteBuf buf, Map<Heightmap.Type, long[]> heightmaps,
            Consumer<ChunkData.BlockEntityVisitor> consumer) {
        WorldChunk worldChunk = chunks.get(ChunkPos.toLong(x, z));
        if (worldChunk == null) {
            worldChunk = new WorldChunk(this.world, new ChunkPos(x, z));
            worldChunk.loadFromPacket(buf, heightmaps, consumer);
            this.chunks.put(ChunkPos.toLong(x, z), worldChunk);
        } else {
            world.unloadBlockEntities(worldChunk);
            worldChunk.loadFromPacket(buf, heightmaps, consumer);
        }

        for (BiConsumer<ClientWorld, WorldChunk> loadCallbackEntry : loadCallback) {
            loadCallbackEntry.accept(world, worldChunk);
        }

        unloadedOnServer.remove(ChunkPos.toLong(x, z));
        this.world.resetChunkColor(new ChunkPos(x, z));

        return worldChunk;
    }

    public void unload(final ChunkPos pos) {
        final WorldChunk chunk = chunks.remove(pos.toLong());
        if (chunk == null) {
            return;
        }

        for (final BiConsumer<ClientWorld, WorldChunk> unloader : unloadCallback) {
            unloader.accept(world, chunk);
        }

        world.unloadBlockEntities(chunk);
    }

    public int getChebyshevDistance(int chunkXa, int chunkZa, int chunkXb, int chunkZb) {
        return Math.max(Math.abs(chunkXa - chunkXb), Math.abs(chunkZa - chunkZb));
    }

    boolean unloading = false;

    public boolean delayUnload(final UnloadChunkS2CPacket packet) {
        if (unloading) {
            return false;
        }

        final PlayerEntity player = MinecraftClient.getInstance().player;

        if (player == null) {
            unloadedOnServer.clear();
            return false;
        }

        if (player.getChunkPos().getChebyshevDistance(packet.pos()) > MinecraftClient.getInstance().options
                .getViewDistance().getValue() + EXTRA_CHUNK_DATA_LEEWAY) {
            return false;
        }

        unloadedOnServer.put(ChunkPos.toLong(packet.pos().x, packet.pos().z), packet);
        for (ObjectIterator<Long2ObjectMap.Entry<UnloadChunkS2CPacket>> iterator = unloadedOnServer
                .long2ObjectEntrySet().fastIterator(); iterator.hasNext();) {
            final Long2ObjectMap.Entry<UnloadChunkS2CPacket> entry = iterator.next();
            final long chunkLong = entry.getLongKey();
            if (getChebyshevDistance(player.getChunkPos().x, player.getChunkPos().z, ChunkPos.getPackedX(chunkLong),
                    ChunkPos.getPackedZ(chunkLong)) > MinecraftClient.getInstance().options.getViewDistance().getValue()
                            + EXTRA_CHUNK_DATA_LEEWAY) {
                unloading = true;
                if (packetListener != null) {
                    packetListener.onUnloadChunk(entry.getValue());
                }
                unloading = false;
                iterator.remove();
            }
        }

        return true;
    }

    public void onChunkLoad(WorldChunk chunk) {
        for (BiConsumer<ClientWorld, WorldChunk> callback : loadCallback) {
            callback.accept(world, chunk);
        }
    }

    public void onChunkUnload(WorldChunk chunk) {
        for (BiConsumer<ClientWorld, WorldChunk> callback : unloadCallback) {
            callback.accept(world, chunk);
        }
    }
}
