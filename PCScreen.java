package com.tvmod.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tvmod.TVMod;
import com.tvmod.container.PCContainer;
import com.tvmod.network.PacketHandler;
import com.tvmod.network.packets.*;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

import java.util.ArrayList;
import java.util.List;

public class PCScreen extends ContainerScreen<PCContainer> {

    private static final ResourceLocation BG =
            new ResourceLocation(TVMod.MOD_ID, "textures/gui/pc_gui.png");

    // GUI state
    private int step = 0; // 0=enter TV name, 1=main menu, 2=photo select, 3=slideshow select
    private String tvName = "";

    // Widgets
    private TextFieldWidget nameField;
    private List<TextFieldWidget> imageFields = new ArrayList<>();
    private int slideshowCount = 1;

    public PCScreen(PCContainer container, PlayerInventory inv, net.minecraft.util.text.ITextComponent title) {
        super(container, inv, title);
        this.imageWidth = 220;
        this.imageHeight = 200;
    }

    @Override
    protected void init() {
        super.init();
        buildStep();
    }

    private void clearWidgets() {
        buttons.clear();
        children.clear();
        imageFields.clear();
        nameField = null;
    }

    private void buildStep() {
        clearWidgets();
        int cx = leftPos;
        int cy = topPos;

        if (step == 0) {
            // ── Enter TV Name ──────────────────────────────────────
            nameField = new TextFieldWidget(font, cx + 35, cy + 90, 150, 18,
                    new StringTextComponent(""));
            nameField.setMaxLength(32);
            nameField.setHint(new StringTextComponent("Название телевизора..."));
            children.add(nameField);
            setFocused(nameField);

            addButton(new Button(cx + 75, cy + 118, 70, 20,
                    new StringTextComponent("Подключить"), btn -> {
                tvName = nameField.getValue().trim();
                if (!tvName.isEmpty()) {
                    step = 1;
                    PacketHandler.sendToServer(new PacketSetTVName(menu.pos, tvName));
                    buildStep();
                }
            }));

        } else if (step == 1) {
            // ── Main menu ──────────────────────────────────────────
            addButton(new Button(cx + 60, cy + 70, 100, 24,
                    new StringTextComponent("📷  Фото"), btn -> {
                step = 2;
                slideshowCount = 1;
                buildStep();
            }));
            addButton(new Button(cx + 60, cy + 102, 100, 24,
                    new StringTextComponent("🎞  Слайд-шоу"), btn -> {
                step = 3;
                slideshowCount = 3;
                buildStep();
            }));
            addButton(new Button(cx + 60, cy + 155, 100, 20,
                    new StringTextComponent("◀ Назад"), btn -> {
                step = 0;
                tvName = "";
                buildStep();
            }));

        } else if (step == 2) {
            // ── Single photo ──────────────────────────────────────
            TextFieldWidget field = new TextFieldWidget(font, cx + 20, cy + 80, 180, 18,
                    new StringTextComponent(""));
            field.setMaxLength(256);
            field.setHint(new StringTextComponent("Путь к файлу или URL..."));
            imageFields.add(field);
            children.add(field);
            setFocused(field);

            addButton(new Button(cx + 60, cy + 110, 100, 20,
                    new StringTextComponent("▶ Показать"), btn -> {
                List<String> imgs = collectImages();
                if (!imgs.isEmpty()) {
                    PacketHandler.sendToServer(new PacketSetImages(tvName, imgs, false));
                    PacketHandler.sendToServer(new PacketTVCommand(tvName, "on"));
                    minecraft.player.displayClientMessage(
                            new StringTextComponent("§aТелевизор §e" + tvName + " §aвключён!"), false);
                }
            }));
            addButton(backButton(cx, cy));

        } else if (step == 3) {
            // ── Slideshow ─────────────────────────────────────────
            int yStart = cy + 40;
            for (int i = 0; i < slideshowCount; i++) {
                TextFieldWidget field = new TextFieldWidget(font, cx + 20, yStart + i * 22, 155, 18,
                        new StringTextComponent(""));
                field.setMaxLength(256);
                field.setHint(new StringTextComponent("Фото " + (i + 1) + "..."));
                imageFields.add(field);
                children.add(field);
            }
            if (slideshowCount < 10) {
                addButton(new Button(cx + 178, cy + 40, 18, 18,
                        new StringTextComponent("+"), btn -> {
                    slideshowCount++;
                    buildStep();
                }));
            }
            addButton(new Button(cx + 55, cy + 162, 110, 20,
                    new StringTextComponent("▶ Запустить слайд-шоу"), btn -> {
                List<String> imgs = collectImages();
                if (!imgs.isEmpty()) {
                    PacketHandler.sendToServer(new PacketSetImages(tvName, imgs, true));
                    PacketHandler.sendToServer(new PacketTVCommand(tvName, "on"));
                    minecraft.player.displayClientMessage(
                            new StringTextComponent("§aСлайд-шоу запущено на §e" + tvName), false);
                }
            }));
            addButton(backButton(cx, cy));
        }
    }

    private Button backButton(int cx, int cy) {
        return new Button(cx + 60, cy + 185, 100, 14,
                new StringTextComponent("◀ Назад"), btn -> { step = 1; buildStep(); });
    }

    private List<String> collectImages() {
        List<String> result = new ArrayList<>();
        for (TextFieldWidget f : imageFields) {
            String v = f.getValue().trim();
            if (!v.isEmpty()) result.add(v);
        }
        return result;
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float delta) {
        renderBackground(ms);
        renderBg(ms, delta, mx, my);
        // Draw text fields
        if (nameField != null) nameField.render(ms, mx, my, delta);
        for (TextFieldWidget f : imageFields) f.render(ms, mx, my, delta);
        super.render(ms, mx, my, delta);
        renderLabels(ms, mx, my);
    }

    @Override
    protected void renderBg(MatrixStack ms, float partial, int mx, int my) {
        RenderSystem.color4f(1f, 1f, 1f, 1f);
        // Draw a dark panel background
        fill(ms, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xDD111827);
        fill(ms, leftPos, topPos, leftPos + imageWidth, topPos + 28, 0xFF1a2744);
        // Border
        hLine(ms, leftPos, leftPos + imageWidth - 1, topPos, 0xFF4EB3F7);
        hLine(ms, leftPos, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xFF4EB3F7);
        vLine(ms, leftPos, topPos, topPos + imageHeight - 1, 0xFF4EB3F7);
        vLine(ms, leftPos + imageWidth - 1, topPos, topPos + imageHeight - 1, 0xFF4EB3F7);
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mx, int my) {
        // Title bar
        font.draw(ms, "§b⬛ Компьютер — TV Mod", 8, 9, 0xFFFFFF);

        if (step == 0) {
            font.draw(ms, "§fВведите название телевизора:", 20, 72, 0xAAAAAA);
        } else if (step == 1) {
            font.draw(ms, "§7Подключено к: §e" + tvName, 20, 50, 0xFFFFFF);
            font.draw(ms, "§fВыберите режим:", 20, 62, 0xAAAAAA);
        } else if (step == 2) {
            font.draw(ms, "§fРежим: §bФОТО", 20, 44, 0xFFFFFF);
            font.draw(ms, "§7Укажите путь к изображению:", 20, 66, 0xAAAAAA);
        } else if (step == 3) {
            font.draw(ms, "§fРежим: §bСЛАЙД-ШОУ §7(до 10 фото)", 20, 28, 0xFFFFFF);
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (nameField != null && nameField.isFocused()) return nameField.keyPressed(key, scan, mods);
        for (TextFieldWidget f : imageFields) if (f.isFocused()) return f.keyPressed(key, scan, mods);
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (nameField != null && nameField.isFocused()) return nameField.charTyped(c, mods);
        for (TextFieldWidget f : imageFields) if (f.isFocused()) return f.charTyped(c, mods);
        return super.charTyped(c, mods);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
