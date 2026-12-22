package com.madrugachan;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class MadrugachanClient implements ClientModInitializer {

    public static final Config CONFIG = Config.load();

    private static KeyBinding toggleKey;
    private static KeyBinding resyncKey;

    private int cooldown;
    private int lastTotemCount = -1;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.madrugachan.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_T, "category.madrugachan"));
        resyncKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.madrugachan.resync", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.madrugachan"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        while (toggleKey.wasPressed()) {
            CONFIG.enabled = !CONFIG.enabled;
            CONFIG.save();
            chat(mc, "[Madrugachan] " + (CONFIG.enabled ? "ligado" : "desligado"),
                    CONFIG.enabled ? Formatting.GREEN : Formatting.RED);
        }
        while (resyncKey.wasPressed()) {
            resync(mc);
            chat(mc, "[Madrugachan] resync enviado", Formatting.YELLOW);
        }

        if (!CONFIG.enabled) return;

        PlayerEntity player = mc.player;

        if (CONFIG.warnWhenEmpty) {
            int c = countTotems(player);
            if (c == 0 && lastTotemCount > 0) {
                chat(mc, "[Madrugachan] ACABARAM OS TOTENS", Formatting.RED);
            }
            lastTotemCount = c;
        }

        if (cooldown > 0) { cooldown--; return; }
        if (mc.currentScreen != null && !CONFIG.allowInScreens) return;

        ScreenHandler handler = player.currentScreenHandler;
        if (handler != player.playerScreenHandler) return;
        if (!handler.getCursorStack().isEmpty()) return;

        ItemStack offhand = player.getOffHandStack();
        if (isTotem(offhand)) return;
        if (CONFIG.emptyOnly && !offhand.isEmpty()) return;

        int slot = findTotemSlot(player);
        if (slot < 0) return;

        mc.interactionManager.clickSlot(handler.syncId, slot, 40, SlotActionType.SWAP, player);
        cooldown = CONFIG.delayTicks;
    }

    private void renderHud(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!CONFIG.showHud || mc.player == null || mc.options.hudHidden) return;

        int count = countTotems(mc.player);
        Text line = Text.literal("Madrugachan " + (CONFIG.enabled ? "ON" : "OFF") + "  totens: " + count)
                .formatted(CONFIG.enabled ? (count == 0 ? Formatting.GOLD : Formatting.GREEN) : Formatting.RED);
        ctx.drawText(mc.textRenderer, line, CONFIG.hudX, CONFIG.hudY, 0xFFFFFFFF, true);
    }

    private static void chat(MinecraftClient mc, String msg, Formatting fmt) {
        if (mc.player == null) return;
        mc.player.sendMessage(Text.literal(msg).formatted(fmt), true);
    }

    /** Slot -999 com PICKUP faz o servidor reenviar o inventario inteiro. */
    public static void resync(MinecraftClient mc) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        ScreenHandler h = mc.player.currentScreenHandler;
        mc.getNetworkHandler().sendPacket(new ClickSlotC2SPacket(
                h.syncId, h.getRevision(), -999, 0, SlotActionType.PICKUP,
                ItemStack.EMPTY, Int2ObjectMaps.emptyMap()));
    }

    private static boolean isTotem(ItemStack stack) {
        return stack.isOf(Items.TOTEM_OF_UNDYING);
    }

    public static int countTotems(PlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        int count = 0;
        for (int i = 0; i < 36; i++) if (isTotem(inv.getStack(i))) count++;
        return count;
    }

    /** Procura na main inventory primeiro (9-35) e so depois na hotbar (0-8). */
    private static int findTotemSlot(PlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        for (int i = 9; i < 36; i++) if (isTotem(inv.getStack(i))) return i;
        for (int i = 0; i < 9; i++) if (isTotem(inv.getStack(i))) return 36 + i;
        return -1;
    }
}
