package fr.fyustorm.minetiface.mixin;

import fr.fyustorm.minetiface.commons.intiface.MinetifaceController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(LivingEntity.class)
public class LivingEntityMixins {

    @Inject(at = @At("TAIL"), method = "hurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    public void onDamage(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> ci) {
        LivingEntity target = (LivingEntity) (Object) this;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        UUID clientId = Minecraft.getInstance().player.getUUID();
        UUID playerEventId = null;

        if (target instanceof Player && target.getUUID().equals(clientId)) {
            // Self damage
        } else if (source.getDirectEntity() instanceof Player playerAttacker) {
            playerEventId = playerAttacker.getUUID();
        }

        // On attack
        if (clientId.equals(playerEventId)) {
            MinetifaceController.getInstance().onDamage(amount);
        }
    }
}
