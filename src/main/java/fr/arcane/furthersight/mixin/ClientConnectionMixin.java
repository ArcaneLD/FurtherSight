package fr.arcane.furthersight.mixin;

import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    @Inject(method = "exceptionCaught", at = @At("HEAD"))
    private void catchThatNPE(ChannelHandlerContext context, Throwable ex, CallbackInfo ci) {
        if (ex != null) {
            System.err.println("[FurtherSight Debug] Internal Exception Caught:");
            ex.printStackTrace();
        }
    }
}
