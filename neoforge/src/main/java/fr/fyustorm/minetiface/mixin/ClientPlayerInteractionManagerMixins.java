package fr.fyustorm.minetiface.mixin;

import fr.fyustorm.minetiface.commons.intiface.MinetifaceController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class ClientPlayerInteractionManagerMixins {

    private final static Logger LOGGER = LoggerFactory.getLogger(ClientPlayerInteractionManagerMixins.class);

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"))
    private void onBreak(BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
        net.minecraft.world.level.Level world = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (world == null || player == null) {
            return;
        }

        BlockState state = world.getBlockState(pos);
        MinetifaceController.getInstance().onBreak(state.getBlock().getDescriptionId());
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void onAttack(Player player, Entity target, CallbackInfo ci) {
        double damage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        MinetifaceController.getInstance().onDamage((float) damage);
    }
}
