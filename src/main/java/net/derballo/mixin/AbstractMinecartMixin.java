package net.derballo.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin extends VehicleEntity {

    protected AbstractMinecartMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * @author DerBallo
     * @reason Fixes the massive drag that minecarts experience in air by
     * accurately calculating the drag a real minecart would experience.
     */
    @Overwrite
    protected void comeOffTrack(ServerLevel level) {
        Vec3 velocity = this.getDeltaMovement();
        double speed = velocity.length();

        if (speed >= 1.0E-8) {
            if (this.onGround()) {
                this.setDeltaMovement(velocity.scale(0.5));
            } else {
                Vec3 dragVector = velocity
                        .normalize()
                        .scale(-0.0013475)
                        .scale(speed * speed);

                this.setDeltaMovement(velocity.add(dragVector));
            }
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
    }
}