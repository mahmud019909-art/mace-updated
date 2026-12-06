package dev.fx.instantmace.mixin;

import dev.fx.instantmace.FxInstantMaceClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks the vanilla left-click handler. The slot is changed at HEAD, so the very same
 * call continues into the vanilla attack code: MultiPlayerGameMode#attack() first syncs the
 * selected slot to the server and only then sends the attack packet. Result: one click,
 * one attack, performed with the Mace. The slot is restored at RETURN of the same call.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow public net.minecraft.client.player.LocalPlayer player;
    @Shadow public HitResult hitResult;

    /** Slot to restore, or -1 if we did not switch during this click. */
    @Unique private int fxims$previousSlot = -1;

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void fxims$switchToMace(CallbackInfoReturnable<Boolean> cir) {
        fxims$previousSlot = -1;

        if (!FxInstantMaceClient.enabled || player == null) return;
        if (!(hitResult instanceof EntityHitResult ehr)) return;
        if (!(ehr.getEntity() instanceof Player target) || target == player) return;

        Inventory inv = player.getInventory();
        int current = inv.getSelectedSlot();

        // Already holding a Mace -> vanilla attack, no switching.
        if (inv.getItem(current).is(Items.MACE)) return;

        // Hotbar only (slots 0-8 = keys 1-9).
        for (int slot = 0; slot < 9; slot++) {
            if (inv.getItem(slot).is(Items.MACE)) {
                fxims$previousSlot = current;
                inv.setSelectedSlot(slot);
                return;
            }
        }
        // No Mace in hotbar -> normal vanilla attack.
    }

    @Inject(method = "startAttack", at = @At("RETURN"))
    private void fxims$restoreSlot(CallbackInfoReturnable<Boolean> cir) {
        if (fxims$previousSlot != -1 && player != null) {
            // Attack packet has already been sent after the slot-sync packet;
            // the restore is synced to the server on the next tick.
            player.getInventory().setSelectedSlot(fxims$previousSlot);
        }
        fxims$previousSlot = -1;
    }
}
