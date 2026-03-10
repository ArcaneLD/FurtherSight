package fr.arcane.furthersight.mixin;

import fr.arcane.furthersight.FurthersightClientChunkManager;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {

    @Mutable
    @Shadow
    private ClientChunkManager chunkManager;

    @Inject(method = "<init>", at = @At("RETURN"))
    public void onInit(
            final ClientPlayNetworkHandler networkHandler,
            final ClientWorld.Properties properties,
            final RegistryKey registryKey,
            final RegistryEntry registryEntry,
            final int loadDistance,
            final int simulationDistance,
            final WorldRenderer worldRenderer,
            final boolean debugWorld,
            final long seed,
            final int maxChainedNeighborUpdates,
            final CallbackInfo ci) {
        if (this.chunkManager.getClass().equals(ClientChunkManager.class)) {
            this.chunkManager = new FurthersightClientChunkManager((ClientWorld) (Object) this);
        }
    }
}
