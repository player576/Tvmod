package com.tvmod.tileentity;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.List;

public class TVTileEntity extends TileEntity {

    private String name = "";
    private boolean on = false;
    private List<String> images = new ArrayList<>(); // image paths/URLs
    private int currentIndex = 0;
    private boolean slideshowMode = false;

    public TVTileEntity() {
        super(ModTileEntities.TV_TILE_ENTITY.get());
    }

    // ── Getters / Setters ──────────────────────────────────────────

    public String getName() { return name; }
    public void setName(String name) { this.name = name; setChanged(); }

    public boolean isOn() { return on; }
    public void setOn(boolean on) { this.on = on; setChanged(); }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) {
        this.images = new ArrayList<>(images);
        this.currentIndex = 0;
        setChanged();
    }

    public boolean isSlideshowMode() { return slideshowMode; }
    public void setSlideshowMode(boolean slideshowMode) { this.slideshowMode = slideshowMode; setChanged(); }

    public int getCurrentIndex() { return currentIndex; }

    public String getCurrentImage() {
        if (images.isEmpty()) return "";
        return images.get(currentIndex % images.size());
    }

    /** Switches to next image in slideshow. Returns the new image path. */
    public String nextImage() {
        if (images.isEmpty()) return "";
        currentIndex = (currentIndex + 1) % images.size();
        setChanged();
        return getCurrentImage();
    }

    // ── NBT ───────────────────────────────────────────────────────

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        tag.putString("TVName", name);
        tag.putBoolean("On", on);
        tag.putBoolean("Slideshow", slideshowMode);
        tag.putInt("CurrentIndex", currentIndex);

        ListNBT list = new ListNBT();
        for (String img : images) list.add(StringNBT.valueOf(img));
        tag.put("Images", list);

        return super.save(tag);
    }

    @Override
    public void load(net.minecraft.block.BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        name = tag.getString("TVName");
        on = tag.getBoolean("On");
        slideshowMode = tag.getBoolean("Slideshow");
        currentIndex = tag.getInt("CurrentIndex");

        images.clear();
        ListNBT list = tag.getList("Images", Constants.NBT.TAG_STRING);
        for (int i = 0; i < list.size(); i++) images.add(list.getString(i));
    }

    @Override
    public CompoundNBT getUpdateTag() { return save(new CompoundNBT()); }
}
