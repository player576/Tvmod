package com.tvmod.network.packets;

import com.tvmod.tileentity.TVTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class PacketSyncTV {

    public final BlockPos pos;
    public final boolean on;
    public final boolean slideshow;
    public final int currentIndex;
    public final List<String> images;

    public PacketSyncTV(BlockPos pos, boolean on, boolean slideshow, int currentIndex, List<String> images) {
        this.pos = pos;
        this.on = on;
        this.slideshow = slideshow;
        this.currentIndex = currentIndex;
        this.images = images;
    }

    public static void encode(PacketSyncTV pkt, PacketBuffer buf) {
        buf.writeBlockPos(pkt.pos);
        buf.writeBoolean(pkt.on);
        buf.writeBoolean(pkt.slideshow);
        buf.writeInt(pkt.currentIndex);
        buf.writeInt(pkt.images.size());
        for (String img : pkt.images) buf.writeUtf(img, 512);
    }

    public static PacketSyncTV decode(PacketBuffer buf) {
        BlockPos pos = buf.readBlockPos();
        boolean on = buf.readBoolean();
        boolean slideshow = buf.readBoolean();
        int idx = buf.readInt();
        int size = buf.readInt();
        List<String> images = new ArrayList<>();
        for (int i = 0; i < size; i++) images.add(buf.readUtf(512));
        return new PacketSyncTV(pos, on, slideshow, idx, images);
    }

    public static void handle(PacketSyncTV pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Client side
            net.minecraft.world.World world = Minecraft.getInstance().level;
            if (world == null) return;
            TileEntity te = world.getBlockEntity(pkt.pos);
            if (te instanceof TVTileEntity) {
                TVTileEntity tv = (TVTileEntity) te;
                tv.setOn(pkt.on);
                tv.setSlideshowMode(pkt.slideshow);
                tv.setImages(pkt.images);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
