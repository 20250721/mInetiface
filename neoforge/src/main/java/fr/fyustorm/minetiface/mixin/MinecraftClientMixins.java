package fr.fyustorm.minetiface.mixin;

import fr.fyustorm.minetiface.commons.intiface.MinetifaceController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientMixins {
    @Inject(at = @At("TAIL"), method = "tick()V")
    private void onTickEnd(CallbackInfo ci) {
        MinetifaceController.getInstance().onClientTick();

        // During death menu, ClientPlayerEntity.tick() stops being called
        // Need to supplement onPlayerTick() here to keep feedback running
        Minecraft client = (Minecraft) (Object) this;
        if (client.player != null && client.screen instanceof DeathScreen) {
            MinetifaceController.getInstance().onPlayerTick();
        }
    }
}
