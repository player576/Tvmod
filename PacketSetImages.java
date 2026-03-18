package com.tvmod.network.packets;

import com.tvmod.tileentity.TVTileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class PacketSetImages {

    public final String tvName;
    public final List<String> images;
    public final boolean slideshow;

    public PacketSetImages(String tvName, List<String> images, boolean slideshow) {
        this.tvName = tvName;
        this.images = images;
        this.slideshow = slideshow;
    }

    public static void encode(PacketSetImages pkt, PacketBuffer buf) {
        buf.writeUtf(pkt.tvName);
        buf.writeBoolean(pkt.slideshow);
        buf.writeInt(pkt.images.size());
        for (String img : pkt.images) buf.writeUtf(img, 512);
    }

    public static PacketSetImages decode(PacketBuffer buf) {
        String name = buf.readUtf(32);
        boolean slideshow = buf.readBoolean();
        int size = buf.readInt();
        List<String> images = new ArrayList<>();
        for (int i = 0; i < size; i++) images.add(buf.readUtf(512));
        return new PacketSetImages(name, images, slideshow);
    }

    public static void handle(PacketSetImages pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraft.entity.player.ServerPlayerEntity player = ctx.get().getSender();
            if (player == null) return;
            ServerWorld world = player.getLevel();
            for (TileEntity te : world.loadedTileEntityList) {
                if (te instanceof TVTileEntity) {
                    TVTileEntity tv = (TVTileEntity) te;
                    if (tv.getName().equalsIgnoreCase(pkt.tvName)) {
                        tv.setImages(pkt.images);
                        tv.setSlideshowMode(pkt.slideshow);
                        world.sendBlockUpdated(te.getBlockPos(),
                                world.getBlockState(te.getBlockPos()),
                                world.getBlockState(te.getBlockPos()), 3);
                    }
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
