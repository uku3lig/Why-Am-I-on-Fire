package net.ellivers.whyamionfire.mixin;

import net.ellivers.whyamionfire.WhyAmIOnFire;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow private Level level;

    @Shadow public abstract AABB getBoundingBox();

    @Shadow
    public abstract void clearFire();

    @Inject(method = "setRemainingFireTicks", at = @At("TAIL"))
    private void setFireTicks(int remainingTicks, CallbackInfo ci) {
        if (remainingTicks > 0) extinguishIfResistantToFire();
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void baseTick(CallbackInfo ci) {
        if (((Entity) (Object) this).isOnFire()) extinguishIfResistantToFire();
    }

    @Unique
    public void extinguishIfResistantToFire() {
        Entity self = (Entity) (Object) this;
        if (WhyAmIOnFire.manager.getConfig().extinguishMobs && self instanceof LivingEntity livingEntity) {
            if (livingEntity instanceof Player player && player.isCreative()) {
                this.clearFire();
                return;
            }

            boolean hasFireResistance = false;
            int remainingDuration = 0;
            if (livingEntity.hasEffect(FIRE_RESISTANCE)) {
                remainingDuration = livingEntity.getEffect(FIRE_RESISTANCE).getDuration();
                hasFireResistance = true;
            }

            if (!(livingEntity instanceof Player) && hasFireResistance) {
                this.clearFire();
                return;
            }

            /* Extinguish the player if they have fire resistance and are on fire
            * But, if the player is standing in something that will set them on fire and:
            * their fire resistance is about to wear off, or
            * they are holding a bucket of milk (which can remove the fire resistance),
            * then don't extinguish the fire, as a warning.
             */
            if (self.getRemainingFireTicks() > 0 && hasFireResistance
                    && !(this.level.getBlockStatesIfLoaded(this.getBoundingBox().deflate(0.001D)).anyMatch((blockState)
                                    -> blockState.is(BlockTags.FIRE) || blockState.is(Blocks.LAVA))
                                    && (remainingDuration <= 200 || livingEntity.isHolding(WhyAmIOnFire::itemClearsEffects))
                        )
            )
            {
                this.clearFire();
            }

        }
    }
}
