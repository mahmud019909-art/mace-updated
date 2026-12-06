package dev.fx.instantmace;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class FxInstantMaceClient implements ClientModInitializer {
    public static final String MOD_ID = "fxims";

    /** Default OFF. */
    public static boolean enabled = false;

    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fxims.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        // K toggles ON/OFF (consumeClick -> exactly one toggle per press).
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
            }
        });

        // Small ON/OFF indicator.
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "indicator"),
                (graphics, deltaTracker) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.options.hideGui) return;
                    String text = "Mace Switch: " + (enabled ? "ON" : "OFF");
                    int color = enabled ? 0xFF55FF55 : 0xFFFF5555;
                    graphics.drawString(mc.font, text, 4, 4, color, true);
                });
    }
}
