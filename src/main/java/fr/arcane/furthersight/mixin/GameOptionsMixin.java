package fr.arcane.furthersight.mixin;

import fr.arcane.furthersight.Furthersight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public abstract class GameOptionsMixin {

    @Mutable
    @Shadow
    @Final
    private SimpleOption<Integer> viewDistance;

    @Mutable
    @Shadow
    @Final
    private SimpleOption<Integer> simulationDistance;

    @Shadow
    public static Text getGenericValueText(final Text prefix, final Text value) {
        return null;
    }

    @Inject(method = "load", at = @At("HEAD"))
    private void onInit(final CallbackInfo ci) {
        this.viewDistance = new SimpleOption<Integer>(
                "options.renderDistance",
                SimpleOption.emptyTooltip(),
                (optionText, value) -> GameOptions.getGenericValueText(optionText,
                        Text.translatable("options.chunks", value)),
                new SimpleOption.ValidatingIntSliderCallbacks(2,
                        Furthersight.config.getCommonConfig().maxRenderDistance),
                12,
                (value) -> {
                    if (MinecraftClient.getInstance().worldRenderer != null) {
                        MinecraftClient.getInstance().worldRenderer.scheduleTerrainUpdate();
                    }
                });

        this.simulationDistance = new SimpleOption<Integer>(
                "options.simulationDistance",
                SimpleOption.emptyTooltip(),
                (optionText, value) -> GameOptions.getGenericValueText(optionText,
                        Text.translatable("options.chunks", value)),
                new SimpleOption.ValidatingIntSliderCallbacks(5,
                        Furthersight.config.getCommonConfig().maxRenderDistance),
                12,
                (value) -> {
                });
    }
}
