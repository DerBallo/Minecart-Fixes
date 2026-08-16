package net.derballo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NewMinecartBehavior.class)
public abstract class ExperimentalMinecartControllerMixin extends MinecartBehavior {

    protected ExperimentalMinecartControllerMixin(AbstractMinecart minecart) {
        super(minecart);
    }

    @Shadow
    public abstract void moveAlongTrack(ServerLevel level);


    @Inject(
            method = "moveAlongTrack",
            require = 1,
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target =
                            "Lnet/minecraft/world/level/block/BaseRailBlock;" +
                                    "isRail(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private void snapMinecartDown(
            ServerLevel level,
            CallbackInfo ci,
            @Local LocalRef<BlockPos> blockPos,
            @Local LocalRef<BlockState> blockState,
            @Local LocalBooleanRef blockStateIsRail
    ) {
        if (!blockStateIsRail.get()) {
            BlockPos below = this.minecart
                    .blockPosition()
                    .below();

            BlockState belowState = level.getBlockState(below);

            if (BaseRailBlock.isRail(belowState)) {
                blockPos.set(below);
                blockState.set(belowState);
                blockStateIsRail.set(true);
            }
        }
    }

    @Override
    public Direction getMotionDirection() {
        return this.minecart.isFlipped()
                ? this.minecart.getDirection().getOpposite().getClockWise()
                : this.minecart.getDirection().getClockWise();
    }
}