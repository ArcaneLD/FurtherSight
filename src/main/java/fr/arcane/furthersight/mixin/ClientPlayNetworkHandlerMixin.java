package fr.arcane.furthersight.mixin;

import fr.arcane.furthersight.Furthersight;
import fr.arcane.furthersight.FurthersightClientChunkManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.UnloadChunkS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Shadow
    private ClientWorld world;

    @org.spongepowered.asm.mixin.injection.Redirect(method = "onChunkLoadDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/ChunkLoadDistanceS2CPacket;getDistance()I"))
    private int modifyViewDistance(net.minecraft.network.packet.s2c.play.ChunkLoadDistanceS2CPacket packet) {
        return Furthersight.config.getCommonConfig().maxRenderDistance;
    }

    @org.spongepowered.asm.mixin.injection.Redirect(method = "onGameJoin", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;viewDistance()I"))
    private int modifyGameJoinViewDistance(net.minecraft.network.packet.s2c.play.GameJoinS2CPacket packet) {
        return Furthersight.config.getCommonConfig().maxRenderDistance;
    }

    @Inject(method = "onUnloadChunk", at = @At("HEAD"), cancellable = true)
    private void onChunkUnload(final UnloadChunkS2CPacket packet, final CallbackInfo ci) {
        if (world != null) {
            ClientChunkManager chunkManager = world.getChunkManager();
            if (chunkManager instanceof FurthersightClientChunkManager fmanager) {
                fmanager.packetListener = (ClientPlayNetworkHandler) (Object) this;
                if (fmanager.delayUnload(packet)) {
                    ci.cancel();
                }
            }
        }
    }
}
