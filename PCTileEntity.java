package com.tvmod.tileentity;

import com.tvmod.container.PCContainer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

import javax.annotation.Nullable;

public class PCTileEntity extends TileEntity implements INamedContainerProvider {

    // The TV name this PC is linked to
    private String linkedTVName = "";
    // GUI step: 0 = enter TV name, 1 = main menu
    private int guiStep = 0;

    public PCTileEntity() {
        super(ModTileEntities.PC_TILE_ENTITY.get());
    }

    public String getLinkedTVName() { return linkedTVName; }
    public void setLinkedTVName(String name) { this.linkedTVName = name; setChanged(); }

    public int getGuiStep() { return guiStep; }
    public void setGuiStep(int step) { this.guiStep = step; setChanged(); }

    @Override
    public ITextComponent getDisplayName() {
        return new StringTextComponent("Компьютер");
    }

    @Nullable
    @Override
    public Container createMenu(int id, PlayerInventory inv, PlayerEntity player) {
        return new PCContainer(id, inv, this.worldPosition);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        tag.putString("LinkedTV", linkedTVName);
        tag.putInt("GuiStep", guiStep);
        return super.save(tag);
    }

    @Override
    public void load(net.minecraft.block.BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        linkedTVName = tag.getString("LinkedTV");
        guiStep = tag.getInt("GuiStep");
    }
}
