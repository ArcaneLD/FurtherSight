package fr.arcane.furthersight.mixin;

import fr.arcane.furthersight.Furthersight;
import net.caffeinemc.mods.sodium.client.gui.SodiumConfigBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(SodiumConfigBuilder.class)
public class SodiumConfigBuilderMixin {
    @ModifyConstant(method = "buildGeneralPage", constant = @Constant(intValue = 32, ordinal = 0), remap = false)
    private int modifyMaxRenderDistance(int originalMax) {
        return Furthersight.config.getCommonConfig().maxRenderDistance;
    }
}
