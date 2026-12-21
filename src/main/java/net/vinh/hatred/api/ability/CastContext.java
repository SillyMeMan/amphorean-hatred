package net.vinh.hatred.api.ability;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public record CastContext(ServerWorld world, Vec3d lookDirection, Entity caster, Vec3d originPos, BlockPos originBlockPos) {
}
