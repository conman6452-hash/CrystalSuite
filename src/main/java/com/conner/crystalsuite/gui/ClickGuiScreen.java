package com.conner.crystalsuite.gui;

import com.conner.crystalsuite.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int BG = 0xF20B0D12;
    private static final int PANEL = 0xF2131720;
    private static final int CARD = 0xFF191E28;
    private static final int CARD_HOVER = 0xFF222936;
    private static final int PINK = 0xFFFF668E;
    private static final int MUTED = 0xFF8993A4;
    private static final String[] CATEGORIES = {"Combat", "Player", "Movement", "Render", "Misc"};
    private String category = "Combat";
    private String selectedModule = "AutoCrystal";
    private String search = "";
    private boolean searching;
    private int panelX, panelY, panelW, panelH;

    public ClickGuiScreen() { super(Text.literal("CrystalSuite ClickGUI")); }

    @Override
    protected void init() {
        panelW = Math.min(720, width - 36);
        panelH = Math.min(430, height - 36);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        ctx.fill(panelX, panelY, panelX + 150, panelY + panelH, PANEL);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 34, 0xFF10141B);
        ctx.fill(panelX + 10, panelY + 9, panelX + 22, panelY + 21, 0xFF3977FF);
        ctx.drawTextWithShadow(textRenderer, "CrystalSuite", panelX + 29, panelY + 8, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "PvP utility client", panelX + 29, panelY + 19, MUTED);
        ctx.fill(panelX + panelW - 152, panelY + 7, panelX + panelW - 10, panelY + 27, CARD);
        ctx.drawTextWithShadow(textRenderer, "⌕  " + (search.isEmpty() ? "Search modules..." : search), panelX + panelW - 144, panelY + 13, MUTED);

        int sideY = panelY + 51;
        for (String cat : CATEGORIES) {
            boolean active = category.equals(cat);
            int y = sideY;
            if (active) ctx.fill(panelX + 7, y - 4, panelX + 143, y + 19, 0xFF29313F);
            ctx.drawTextWithShadow(textRenderer, categoryIcon(cat), panelX + 17, y + 2, active ? PINK : MUTED);
            ctx.drawTextWithShadow(textRenderer, cat, panelX + 36, y + 2, active ? 0xFFFFFFFF : 0xFFB8C0CC);
            sideY += 31;
        }
        ctx.drawTextWithShadow(textRenderer, "SETTINGS", panelX + 14, panelY + panelH - 44, MUTED);
        ctx.drawTextWithShadow(textRenderer, "Keybind: Right Shift", panelX + 14, panelY + panelH - 28, 0xFFB8C0CC);

        int contentX = panelX + 162;
        int contentW = panelW - 325;
        int gap = 8;
        int cardW = (contentW - gap) / 2;
        List<Modules.Module> visible = new ArrayList<>();
        for (Modules.Module m : Modules.ALL.values()) {
            if (m.category.equals(category) && (search.isEmpty() || m.name.toLowerCase().contains(search.toLowerCase()))) visible.add(m);
        }
        for (int i = 0; i < visible.size(); i++) {
            Modules.Module m = visible.get(i);
            int col = i % 2, row = i / 2;
            int x = contentX + col * (cardW + gap);
            int y = panelY + 48 + row * 57;
            boolean hover = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 48;
            ctx.fill(x, y, x + cardW, y + 48, hover || selectedModule.equals(m.name) ? CARD_HOVER : CARD);
            ctx.drawTextWithShadow(textRenderer, m.name, x + 9, y + 8, m.enabled ? PINK : 0xFFE1E5EC);
            ctx.drawTextWithShadow(textRenderer, shortDescription(m.description), x + 9, y + 23, MUTED);
            drawSwitch(ctx, x + cardW - 32, y + 14, m.enabled);
        }

        int detailX = panelX + panelW - 154;
        ctx.fill(detailX, panelY + 39, panelX + panelW - 8, panelY + panelH - 9, 0xFF11161E);
        Modules.Module selected = Modules.ALL.get(selectedModule);
        if (selected != null) {
            ctx.drawTextWithShadow(textRenderer, selected.name, detailX + 10, panelY + 52, selected.enabled ? PINK : 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, selected.enabled ? "Enabled" : "Disabled", detailX + 10, panelY + 69, MUTED);
            ctx.drawTextWithShadow(textRenderer, "SETTINGS", detailX + 10, panelY + 100, MUTED);
            ctx.drawTextWithShadow(textRenderer, "Click module card", detailX + 10, panelY + 119, 0xFFD4D9E2);
            ctx.drawTextWithShadow(textRenderer, "to toggle it.", detailX + 10, panelY + 132, 0xFFD4D9E2);
            if (selected.name.equals("AutoTotem")) {
                ctx.drawTextWithShadow(textRenderer, "Totem HP: " + (int) Modules.totemHealth, detailX + 10, panelY + 169, PINK);
                ctx.drawTextWithShadow(textRenderer, "Click to adjust", detailX + 10, panelY + 184, MUTED);
            } else if (selected.name.equals("FastPlace")) {
                ctx.drawTextWithShadow(textRenderer, "Delay: " + Modules.fastPlaceDelay + " tick(s)", detailX + 10, panelY + 169, PINK);
                ctx.drawTextWithShadow(textRenderer, "Click to adjust", detailX + 10, panelY + 184, MUTED);
            } else if (selected.name.equals("AutoCrystal")) {
                ctx.drawTextWithShadow(textRenderer, "Range: " + String.format("%.1f", Modules.crystalRange), detailX + 10, panelY + 169, PINK);
                ctx.drawTextWithShadow(textRenderer, "Click to adjust", detailX + 10, panelY + 184, MUTED);
            }
        }
        ctx.drawTextWithShadow(textRenderer, "ESC  Close", panelX + panelW - 72, panelY + panelH - 24, MUTED);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawSwitch(DrawContext ctx, int x, int y, boolean on) {
        ctx.fill(x, y, x + 23, y + 12, on ? PINK : 0xFF454D5B);
        int knobX = on ? x + 13 : x + 2;
        ctx.fill(knobX, y + 2, knobX + 8, y + 10, 0xFFFFFFFF);
    }

    private String categoryIcon(String cat) {
        return switch (cat) { case "Combat" -> "⚔"; case "Player" -> "♟"; case "Movement" -> "➤"; case "Render" -> "◉"; default -> "✦"; };
    }
    private String shortDescription(String s) { return s.length() > 37 ? s.substring(0, 34) + "..." : s; }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubled);
        int sideY = panelY + 51;
        for (String cat : CATEGORIES) {
            if (mouseX >= panelX + 5 && mouseX <= panelX + 145 && mouseY >= sideY - 5 && mouseY <= sideY + 20) {
                category = cat;
                return true;
            }
            sideY += 31;
        }
        int contentX = panelX + 162;
        int contentW = panelW - 325;
        int gap = 8;
        int cardW = (contentW - gap) / 2;
        List<Modules.Module> visible = new ArrayList<>();
        for (Modules.Module m : Modules.ALL.values()) if (m.category.equals(category) && (search.isEmpty() || m.name.toLowerCase().contains(search.toLowerCase()))) visible.add(m);
        for (int i = 0; i < visible.size(); i++) {
            Modules.Module m = visible.get(i);
            int x = contentX + (i % 2) * (cardW + gap);
            int y = panelY + 48 + (i / 2) * 57;
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 48) {
                m.enabled = !m.enabled;
                selectedModule = m.name;
                return true;
            }
        }
        if (mouseX >= panelX + panelW - 152 && mouseX <= panelX + panelW - 10 && mouseY >= panelY + 7 && mouseY <= panelY + 27) { searching = true; return true; }
        int detailX = panelX + panelW - 154;
        if (mouseX >= detailX && mouseX <= panelX + panelW - 8) {
            if (selectedModule.equals("AutoTotem")) Modules.totemHealth = Modules.totemHealth >= 16 ? 4 : Modules.totemHealth + 2;
            else if (selectedModule.equals("FastPlace")) Modules.fastPlaceDelay = Modules.fastPlaceDelay >= 5 ? 1 : Modules.fastPlaceDelay + 1;
            else if (selectedModule.equals("AutoCrystal")) Modules.crystalRange = Modules.crystalRange >= 6.0 ? 3.0 : Modules.crystalRange + 0.5;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean charTyped(CharInput input) {
        String typed = input.asString();
        if (searching && input.isValidChar() && !typed.isEmpty()) { search += typed; return true; }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (searching && keyCode == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        if (keyCode == 256 && searching) { searching = false; return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
