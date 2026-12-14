package uz.pulsehud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class PulseHud implements HudElement {
    // ARGB ranglar
    private static final int ACCENT = 0xFF8B5CF6;      // binafsha aksent
    private static final int PANEL = 0xB0101018;       // yarim shaffof qora
    private static final int PANEL_ON = 0xB08B5CF6;    // bosilgan tugma
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFFA0A0B0;

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!PulseHudClient.enabled || mc.player == null || mc.options.hudHidden) return;
        if (mc.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer tr = mc.textRenderer;
        drawInfoPanel(ctx, mc, tr);
        drawKeystrokes(ctx, mc, tr);
        drawArmor(ctx, mc, tr);
    }

    // ---------- Chap yuqori: FPS / Ping / XYZ ----------
    private void drawInfoPanel(DrawContext ctx, MinecraftClient mc, TextRenderer tr) {
        int fps = mc.getCurrentFps();
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) ping = e.getLatency();
        }
        String[] lines = {
                "FPS  " + fps,
                "PING " + ping + " ms",
                String.format("XYZ  %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
        };
        int w = 0;
        for (String s : lines) w = Math.max(w, tr.getWidth(s));
        int x = 6, y = 6, pad = 5;
        int h = lines.length * 11 + pad * 2 - 2;
        panel(ctx, x, y, w + pad * 2 + 2, h);
        ctx.fill(x, y, x + 2, y + h, ACCENT); // chap aksent chiziq
        for (int i = 0; i < lines.length; i++) {
            ctx.drawText(tr, lines[i], x + pad + 2, y + pad + i * 11, i == 0 ? TEXT : MUTED, true);
        }
    }

    // ---------- Chap pastki: Keystrokes + CPS ----------
    private void drawKeystrokes(DrawContext ctx, MinecraftClient mc, TextRenderer tr) {
        int size = 22, gap = 2;
        int baseX = 6;
        int baseY = ctx.getScaledWindowHeight() / 2 - 40;

        key(ctx, tr, "W", mc.options.forwardKey, baseX + size + gap, baseY, size, size);
        key(ctx, tr, "A", mc.options.leftKey, baseX, baseY + size + gap, size, size);
        key(ctx, tr, "S", mc.options.backKey, baseX + size + gap, baseY + size + gap, size, size);
        key(ctx, tr, "D", mc.options.rightKey, baseX + (size + gap) * 2, baseY + size + gap, size, size);

        int y2 = baseY + (size + gap) * 2;
        int mouseW = (size * 3 + gap * 2 - gap) / 2;
        mouse(ctx, tr, "LMB", ClickTracker.left(), mc.options.attackKey, baseX, y2, mouseW, size);
        mouse(ctx, tr, "RMB", ClickTracker.right(), mc.options.useKey, baseX + mouseW + gap, y2, mouseW, size);

        int y3 = y2 + size + gap;
        keyWide(ctx, tr, "SPACE", mc.options.jumpKey, baseX, y3, size * 3 + gap * 2, 14);
    }

    private void key(DrawContext ctx, TextRenderer tr, String label, KeyBinding kb, int x, int y, int w, int h) {
        panel(ctx, x, y, w, h, kb.isPressed() ? PANEL_ON : PANEL);
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, TEXT, true);
    }

    private void keyWide(DrawContext ctx, TextRenderer tr, String label, KeyBinding kb, int x, int y, int w, int h) {
        panel(ctx, x, y, w, h, kb.isPressed() ? PANEL_ON : PANEL);
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, MUTED, true);
    }

    private void mouse(DrawContext ctx, TextRenderer tr, String label, int cps, KeyBinding kb, int x, int y, int w, int h) {
        panel(ctx, x, y, w, h, kb.isPressed() ? PANEL_ON : PANEL);
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + 3, TEXT, true);
        String c = cps + " CPS";
        ctx.drawText(tr, c, x + (w - tr.getWidth(c)) / 2, y + 12, MUTED, true);
    }

    // ---------- O'ng pastki: Armor ----------
    private void drawArmor(DrawContext ctx, MinecraftClient mc, TextRenderer tr) {
        int x = ctx.getScaledWindowWidth() - 24;
        int y = ctx.getScaledWindowHeight() / 2 - 40;
        int row = 0;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack st = mc.player.getEquippedStack(slot);
            if (st.isEmpty()) continue;
            int yy = y + row * 20;
            panel(ctx, x - 2, yy - 2, 20, 20);
            ctx.drawItem(st, x, yy);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                String d = String.valueOf(left);
                ctx.drawText(tr, d, x - 4 - tr.getWidth(d), yy + 4, durabilityColor(st), true);
            }
            row++;
        }
    }

    private int durabilityColor(ItemStack st) {
        float f = (st.getMaxDamage() - st.getDamage()) / (float) st.getMaxDamage();
        if (f > 0.5f) return 0xFF55FF55;
        if (f > 0.2f) return 0xFFFFFF55;
        return 0xFFFF5555;
    }

    private void panel(DrawContext ctx, int x, int y, int w, int h) { panel(ctx, x, y, w, h, PANEL); }

    private void panel(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + h, color);
    }
}
