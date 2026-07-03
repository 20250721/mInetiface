package fr.fyustorm.minetiface.mixin;

import fr.fyustorm.minetiface.commons.intiface.MinetifaceController;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixins {
    @Unique
    private float minetiface_lastHealth = -1f;
    @Unique
    private Vec3d minetiface_lastPos = null;
    @Unique
    private int minetiface_teleportCooldown = 0;

    @Unique
    private boolean minetiface_wasAlive = true;

    @Inject(at = @At("TAIL"), method = "tick()V")
    private void playerTick(CallbackInfo ci) {
        MinetifaceController.getInstance().onPlayerTick();

        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        boolean isAlive = player.isAlive();

        // Detect death transition
        if (minetiface_wasAlive && !isAlive) {
            MinetifaceController.getInstance().onDeath();
        }
        minetiface_wasAlive = isAlive;

        if (!isAlive) {
            minetiface_lastHealth = player.getHealth();
            minetiface_lastPos = new Vec3d(player.getX(), player.getY(), player.getZ());
            return;
        }

        Vec3d currentPos = new Vec3d(player.getX(), player.getY(), player.getZ());
        if (minetiface_lastPos == null) {
            minetiface_lastPos = currentPos;
        } else {
            double distanceSquared = minetiface_lastPos.squaredDistanceTo(currentPos);
            if (distanceSquared > 64.0) {
                minetiface_teleportCooldown = 20;
            }
            minetiface_lastPos = currentPos;
        }

        if (minetiface_teleportCooldown > 0) {
            minetiface_teleportCooldown--;
            minetiface_lastHealth = player.getHealth();
            return;
        }

        float currentHealth = player.getHealth();
        if (minetiface_lastHealth < 0f) {
            minetiface_lastHealth = currentHealth;
            return;
        }

        if (currentHealth < minetiface_lastHealth && ((LivingEntityAccessor) player).minetiface$getHurtTime() > 0) {
            MinetifaceController.getInstance().onHurt(minetiface_lastHealth - currentHealth);
        }

        minetiface_lastHealth = currentHealth;
    }

    @Inject(at = @At("HEAD"), method = "setExperience(FII)V")
    private void onXpAdded(float progress, int total, int level, CallbackInfo ci) {
        MinetifaceController.getInstance().onXpChange(progress, total, level);
    }
}
