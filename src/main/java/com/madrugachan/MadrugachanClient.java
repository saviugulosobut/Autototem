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
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class MadrugachanClient implements ClientModInitializer {

    public static final Config CONFIG = Config.load();

    private static KeyBinding resyncKey;

    private int lastTotemCount = -1;

    @Override
    public void onInitializeClient() {
        resyncKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.madrugachan.resync", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.madrugachan"));

        // Inicio e fim do tick, para repor o quanto antes.
        ClientTickEvents.START_CLIENT_TICK.register(this::refill);
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void onEndTick(MinecraftClient mc) {
        if (mc.player == null) {
            lastTotemCount = -1;
            return;
        }

        while (resyncKey.wasPressed()) {
            resync(mc);
            chat(mc, "[Madrugachan] resync enviado", Formatting.YELLOW);
        }

        refill(mc);

        if (CONFIG.warnWhenEmpty) {
            int c = countTotems(mc.player);
            if (c == 0 && lastTotemCount > 0) {
                chat(mc, "[Madrugachan] ACABARAM OS TOTENS", Formatting.RED);
            }
            lastTotemCount = c;
        }
    }

    private void refill(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        PlayerEntity player = mc.player;
        if (player.isSpectator() || isTotem(player.getOffHandStack())) return;

        ScreenHandler handler = player.currentScreenHandler;
        int slot = findTotemSlot(player, handler);
        if (slot >= 0) {
            mc.interactionManager.clickSlot(handler.syncId, slot, 40, SlotActionType.SWAP, player);
        } else if (handler == player.playerScreenHandler && isTotem(handler.getCursorStack())) {
            // Totem preso no cursor: coloca direto na offhand (slot 45).
            mc.interactionManager.clickSlot(handler.syncId, 45, 0, SlotActionType.PICKUP, player);
        }
    }

    private void renderHud(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!CONFIG.showHud || mc.player == null || mc.options.hudHidden) return;

        int count = countTotems(mc.player);
        Text line = Text.literal("Madrugachan  totens: " + count)
                .formatted(count <= 1 ? Formatting.RED : Formatting.GREEN);
        ctx.drawText(mc.textRenderer, line, CONFIG.hudX, CONFIG.hudY, 0xFFFFFFFF, true);
    }

    private static void chat(MinecraftClient mc, String msg, Formatting fmt) {
        if (mc.player == null) return;
        mc.player.sendMessage(Text.literal(msg).formatted(fmt), true);
    }

    /**
     * Revisao -1 nunca bate com a do servidor, entao ele reenvia o inventario.
     * THROW no slot -999 nao move nem dropa nada.
     */
    public static void resync(MinecraftClient mc) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        ScreenHandler h = mc.player.currentScreenHandler;
        mc.getNetworkHandler().sendPacket(new ClickSlotC2SPacket(
                h.syncId, -1, -999, 0, SlotActionType.THROW,
                ItemStack.EMPTY, Int2ObjectMaps.emptyMap()));
    }

    private static boolean isTotem(ItemStack stack) {
        return stack.isOf(Items.TOTEM_OF_UNDYING);
    }

    /** Conta inventario, hotbar e offhand (indice 40). */
    public static int countTotems(PlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        int count = 0;
        for (int i = 0; i < inv.size(); i++) if (isTotem(inv.getStack(i))) count += inv.getStack(i).getCount();
        return count;
    }

    /** Inventario principal, depois hotbar, depois a grade 2x2 de craft. */
    private static int findTotemSlot(PlayerEntity player, ScreenHandler handler) {
        PlayerInventory inv = player.getInventory();
        int hotbar = -1;
        for (Slot s : handler.slots) {
            if (s.inventory != inv || s.getIndex() >= 36 || !isTotem(s.getStack())) continue;
            if (s.getIndex() >= 9) return s.id;
            if (hotbar < 0) hotbar = s.id;
        }
        if (hotbar >= 0) return hotbar;
        if (handler == player.playerScreenHandler) {
            for (int i = 1; i <= 4; i++) if (isTotem(handler.getSlot(i).getStack())) return i;
        }
        return -1;
    }
}
