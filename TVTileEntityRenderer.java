package com.tvmod.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tvmod.TVMod;
import com.tvmod.blocks.TVBlock;
import com.tvmod.tileentity.TVTileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class TVTileEntityRenderer extends TileEntityRenderer<TVTileEntity> {

    // Cache: imagePath -> ResourceLocation of dynamic texture
    private static final Map<String, ResourceLocation> textureCache = new HashMap<>();
    private static final Map<String, Boolean> loadingCache = new HashMap<>();

    public TVTileEntityRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(TVTileEntity te, float partial, MatrixStack ms, IRenderTypeBuffer buf,
                       int light, int overlay) {
        if (!te.isOn() || te.getImages().isEmpty()) return;

        String imagePath = te.getCurrentImage();
        if (imagePath == null || imagePath.isEmpty()) return;

        ResourceLocation texLoc = getOrLoadTexture(imagePath);
        if (texLoc == null) return;

        BlockState state = te.getLevel().getBlockState(te.getBlockPos());
        Direction facing = state.getValue(TVBlock.FACING);

        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);

        // Rotate to face the correct direction
        switch (facing) {
            case SOUTH: ms.mulPose(Vector3f.YP.rotationDegrees(180)); break;
            case WEST:  ms.mulPose(Vector3f.YP.rotationDegrees(90));  break;
            case EAST:  ms.mulPose(Vector3f.YP.rotationDegrees(-90)); break;
            default: break; // NORTH
        }

        ms.translate(0, 0, -0.5 + 0.01); // slightly in front of the block face

        // Scale to fit TV screen area
        float w = 0.7f;
        float h = 0.4f;
        ms.scale(w, h, 1f);

        Minecraft.getInstance().getTextureManager().bind(texLoc);
        Matrix4f matrix = ms.last().pose();

        var vb = buf.getBuffer(net.minecraft.client.renderer.RenderType.text(texLoc));
        float bri = 1.0f;
        int color = 0xFFFFFFFF;

        vb.vertex(matrix, -0.5f, -0.5f, 0).color(255, 255, 255, 255).uv(0, 1).uv2(0xF000F0).endVertex();
        vb.vertex(matrix,  0.5f, -0.5f, 0).color(255, 255, 255, 255).uv(1, 1).uv2(0xF000F0).endVertex();
        vb.vertex(matrix,  0.5f,  0.5f, 0).color(255, 255, 255, 255).uv(1, 0).uv2(0xF000F0).endVertex();
        vb.vertex(matrix, -0.5f,  0.5f, 0).color(255, 255, 255, 255).uv(0, 0).uv2(0xF000F0).endVertex();

        ms.popPose();
    }

    private ResourceLocation getOrLoadTexture(String path) {
        if (textureCache.containsKey(path)) return textureCache.get(path);
        if (loadingCache.getOrDefault(path, false)) return null;

        loadingCache.put(path, true);
        // Load async to avoid blocking render thread
        new Thread(() -> {
            try {
                NativeImage image;
                if (path.startsWith("http://") || path.startsWith("https://")) {
                    try (InputStream is = new URL(path).openStream()) {
                        image = NativeImage.read(is);
                    }
                } else {
                    try (InputStream is = Files.newInputStream(Paths.get(path))) {
                        image = NativeImage.read(is);
                    }
                }
                NativeImage finalImage = image;
                Minecraft.getInstance().execute(() -> {
                    DynamicTexture dynTex = new DynamicTexture(finalImage);
                    ResourceLocation loc = new ResourceLocation(TVMod.MOD_ID,
                            "tv_image_" + Math.abs(path.hashCode()));
                    Minecraft.getInstance().getTextureManager().register(loc, dynTex);
                    textureCache.put(path, loc);
                });
            } catch (IOException e) {
                System.err.println("[TVMod] Не удалось загрузить изображение: " + path);
            }
        }, "TVMod-ImageLoader").start();

        return null;
    }
}
