package fr.fyustorm.minetiface.mixin;

import fr.fyustorm.minetiface.commons.intiface.MinetifaceController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

import java.util.UUID;

@Mixin(LivingEntity.class)
public class LivingEntityMixins {

    @Inject(at = @At("TAIL"), method = "damage(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/damage/DamageSource;F)Z")
    public void onDamage(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> ci) {
        LivingEntity target = (LivingEntity) (Object) this;

        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) {
            return;
        }

        UUID clientId = MinecraftClient.getInstance().player.getUuid();
        UUID playerEventId = null;

        if (target instanceof PlayerEntity && target.getUuid().equals(clientId)) {
            // Self damage
        } else if (source.getAttacker() instanceof PlayerEntity playerAttacker) {
            playerEventId = playerAttacker.getUuid();
        }

        // On attack
        if (clientId.equals(playerEventId)) {
            MinetifaceController.getInstance().onDamage(amount);
        }
    }
}