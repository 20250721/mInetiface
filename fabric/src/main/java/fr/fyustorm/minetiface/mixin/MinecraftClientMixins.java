package fr.fyustorm.minetiface.mixin;

import fr.fyustorm.minetiface.commons.intiface.MinetifaceController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixins {
    @Inject(at = @At("TAIL"), method = "tick()V")
    private void onTickEnd(CallbackInfo ci) {
        MinetifaceController.getInstance().onClientTick();

        // 死亡菜单期间，ClientPlayerEntity.tick() 停止调用
        // 需要在这里补充 onPlayerTick() 以保持反馈持续运行
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player != null && client.currentScreen instanceof DeathScreen) {
            MinetifaceController.getInstance().onPlayerTick();
        }
    }
}
