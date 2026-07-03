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

        // 死亡菜单期间，ClientPlayer.tick() 停止调用
        // 需要在这里补充 onPlayerTick() 以保持反馈持续运行
        Minecraft client = (Minecraft) (Object) this;
        if (client.player != null && client.screen instanceof DeathScreen) {
            MinetifaceController.getInstance().onPlayerTick();
        }
    }
}
