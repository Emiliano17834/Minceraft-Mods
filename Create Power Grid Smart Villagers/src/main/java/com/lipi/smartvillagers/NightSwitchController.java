package com.lipi.smartvillagers;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

public class NightSwitchController {

    private static final GameProfile VILLAGER_ACTOR_PROFILE = new GameProfile(
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "SmartVillagerActor"
    );

    private static final long COOLDOWN_TICKS = 200L;
    private static final Map<String, Long> LAST_ACTION_TICK = new HashMap<>();
    private static final Set<UUID> LOGGED_NO_HOME = new HashSet<>();

    public static void handleNightSwitch(ServerLevel level, Villager villager) {
        if (villager.isSleeping()) {
            villager.getNavigation().stop();
            return;
        }

        if (villager.getBrain().getMemory(MemoryModuleType.HOME).isEmpty()) {
            if (LOGGED_NO_HOME.add(villager.getUUID())) {
                CreateSmartVillagers.LOGGER.info(
                        "Aldeano {} sin cama (HOME) vinculada aún",
                        villager.getId()
                );
            }
            return;
        }

        BlockPos targetPos = NightSwitchHelper.findHomeLvSwitch(level, villager);
        if (targetPos == null) {
            return;
        }

        BlockPos immutablePos = targetPos.immutable();
        BlockState state = level.getBlockState(immutablePos);

        Boolean isOpen = getOpenPropertyValue(state);
        boolean isNight = level.isNight();

        if (isOpen != null) {
            boolean needsToggle = isNight ? isOpen : !isOpen;
            if (!needsToggle) {
                return;
            }
        }

        String key = immutablePos.asLong() + (isNight ? ":N" : ":D");
        long currentTick = level.getGameTime();
        Long lastTick = LAST_ACTION_TICK.get(key);

        if (lastTick != null && (currentTick - lastTick) < COOLDOWN_TICKS) {
            return;
        }

        double distSq = villager.distanceToSqr(
                immutablePos.getX() + 0.5,
                immutablePos.getY() + 0.5,
                immutablePos.getZ() + 0.5
        );

        if (distSq > 4.84) {
            villager.getNavigation().moveTo(
                    immutablePos.getX() + 0.5,
                    immutablePos.getY(),
                    immutablePos.getZ() + 0.5,
                    0.6
            );
            return;
        }

        villager.getNavigation().stop();
        BlockState currentState = level.getBlockState(immutablePos);
        Boolean currentOpen = getOpenPropertyValue(currentState);
        if (currentOpen != null) {
            boolean stillNeedsToggle = isNight ? currentOpen : !currentOpen;
            if (!stillNeedsToggle) {
                return;
            }
        }

        FakePlayer fakePlayer = FakePlayerFactory.get(level, VILLAGER_ACTOR_PROFILE);
        fakePlayer.setPos(villager.getX(), villager.getY(), villager.getZ());

        Vec3 hitVec = Vec3.atCenterOf(immutablePos);
        BlockHitResult hitResult = new BlockHitResult(
                hitVec,
                villager.getDirection().getOpposite(),
                immutablePos,
                false
        );
        currentState.useWithoutItem(level, fakePlayer, hitResult);

        CreateSmartVillagers.LOGGER.info(
                "Aldeano {} accionó switch en {} (isNight={}, openAntes={})",
                villager.getId(), immutablePos, isNight, currentOpen
        );

        LAST_ACTION_TICK.put(key, currentTick);
    }

    private static Boolean getOpenPropertyValue(BlockState state) {
        for (Property<?> prop : state.getProperties()) {
            if (prop instanceof BooleanProperty boolProp && "open".equals(boolProp.getName())) {
                return state.getValue(boolProp);
            }
        }
        return null;
    }
}
