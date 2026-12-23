package com.madrugachan;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

/** Uma tecla que coloca os graficos no minimo pra ganhar FPS. */
public class AntiLag implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.madrugachan.antilag", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, "category.madrugachan"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) apply(mc);
        });
    }

    private static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        o.getViewDistance().setValue(5);
        o.getSimulationDistance().setValue(5);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getEntityShadows().setValue(false);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getAo().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getEnableVsync().setValue(false);
        o.write();
        mc.worldRenderer.reload();

        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("[Madrugachan] anti-lag aplicado").formatted(Formatting.GREEN), true);
        }
    }
}
