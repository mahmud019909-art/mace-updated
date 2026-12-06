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

public class FxInstantMaceClient implements ClientModInitializer {
    public static final String MOD_ID = "fxims";

    /** Default OFF. */
    public static boolean enabled = false;

    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        toggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.fxims.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
            }
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "indicator"),
                (graphics, deltaTracker) -> {
                    Minecraft mc = Minecraft.getInstance();
                    String text = "Mace Switch: " + (enabled ? "ON" : "OFF");
                    int color = enabled ? 0xFF55FF55 : 0xFFFF5555;
                    graphics.text(mc.font, text, 4, 4, color, true);
                });
    }
}
