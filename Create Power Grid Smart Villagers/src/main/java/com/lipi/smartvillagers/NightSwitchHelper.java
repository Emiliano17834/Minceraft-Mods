package com.lipi.smartvillagers;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class NightSwitchHelper {
    private static final ResourceLocation LV_SWITCH_ID =
            ResourceLocation.fromNamespaceAndPath("powergrid", "lv_switch");
    private static final int HOUSE_RADIUS = 12;

    public static BlockPos findHomeLvSwitch(ServerLevel level, Villager villager) {
        Optional<GlobalPos> homeOpt = villager.getBrain().getMemory(MemoryModuleType.HOME);
        if (homeOpt.isEmpty()) {
            return null;
        }

        GlobalPos home = homeOpt.get();
        if (!home.dimension().equals(level.dimension())) {
            return null;
        }

        Block targetBlock = BuiltInRegistries.BLOCK.get(LV_SWITCH_ID);
        if (targetBlock == null) {
            return null;
        }

        BlockPos homePos = home.pos();
        BlockPos closestPos = null;
        double closestDistSq = Double.MAX_VALUE;

        for (int dx = -HOUSE_RADIUS; dx <= HOUSE_RADIUS; dx++) {
            for (int dy = -4; dy <= 5; dy++) {
                for (int dz = -HOUSE_RADIUS; dz <= HOUSE_RADIUS; dz++) {
                    BlockPos candidatePos = homePos.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(candidatePos);

                    if (state.is(targetBlock)) {
                        double distSq = homePos.distSqr(candidatePos);
                        if (distSq < closestDistSq) {
                            closestDistSq = distSq;
                            closestPos = candidatePos.immutable();
                        }
                    }
                }
            }
        }

        return closestPos;
    }
}
