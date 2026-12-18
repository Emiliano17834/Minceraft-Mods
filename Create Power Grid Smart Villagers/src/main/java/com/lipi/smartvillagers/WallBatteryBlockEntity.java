package com.lipi.smartvillagers;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.base.IElectricEntity;
import org.patryk3211.powergrid.electricity.sim.node.FloatingNode;

public class WallBatteryBlockEntity extends ElectricBlockEntity {
    public static final int PIN_IN_POS = 0;
    public static final int PIN_IN_NEG = 1;
    public static final int PIN_OUT_POS = 2;
    public static final int PIN_OUT_NEG = 3;

    public static final int CAPACITY_FE = 100_000;
    public static final int MAX_TRANSFER_FE = 1_000;

    private final EnergyStorage energyStorage = new EnergyStorage(
            CAPACITY_FE,
            MAX_TRANSFER_FE,
            MAX_TRANSFER_FE
    ) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int accepted = super.receiveEnergy(maxReceive, simulate);
            if (!simulate && accepted > 0) {
                setChanged();
                if (level != null && !level.isClientSide) {
                    level.invalidateCapabilities(worldPosition);
                }
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = super.extractEnergy(maxExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged();
                if (level != null && !level.isClientSide) {
                    level.invalidateCapabilities(worldPosition);
                }
            }
            return extracted;
        }
    };

    public WallBatteryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void buildCircuit(IElectricEntity.CircuitBuilder builder) {
        builder.setTerminalCount(4);
        FloatingNode inPos = builder.terminalNode(PIN_IN_POS);
        FloatingNode inNeg = builder.terminalNode(PIN_IN_NEG);
        FloatingNode outPos = builder.terminalNode(PIN_OUT_POS);
        FloatingNode outNeg = builder.terminalNode(PIN_OUT_NEG);

        builder.connect(1.0f, inPos, inNeg);
        builder.connect(1.0f, outPos, outNeg);
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energyStorage;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("EnergyFE", energyStorage.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("EnergyFE")) {
            energyStorage.deserializeNBT(registries, tag.get("EnergyFE"));
        }
    }
}
