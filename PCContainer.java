package com.tvmod.container;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.math.BlockPos;

public class PCContainer extends Container {

    public final BlockPos pos;

    public PCContainer(int id, PlayerInventory inv, BlockPos pos) {
        super(ModContainers.PC_CONTAINER.get(), id);
        this.pos = pos;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return player.blockPosition().distSqr(pos) < 64;
    }
}
