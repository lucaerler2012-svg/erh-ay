package de.example.autototem.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void autototem$onEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || mc.level == null) return;

        Entity entity = packet.getEntity(mc.level);
        if (entity != player || packet.getEventId() != 35) return; // 35 = Totem Pop

        mc.execute(() -> {
            if (player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;

            // InventoryMenu: 9-35 Inventar, 36-44 Hotbar, 45 Offhand
            int slot = -1;
            for (int i = 36; i <= 44 && slot == -1; i++)
                if (player.inventoryMenu.getSlot(i).getItem().is(Items.TOTEM_OF_UNDYING)) slot = i;
            for (int i = 9; i <= 35 && slot == -1; i++)
                if (player.inventoryMenu.getSlot(i).getItem().is(Items.TOTEM_OF_UNDYING)) slot = i;
            if (slot == -1) return;

            // Entspricht: Maus ueber Totem + F (Button 40 = Offhand-Tausch)
            mc.gameMode.handleInventoryMouseClick(
                player.inventoryMenu.containerId, slot, 40, ClickType.SWAP, player);
        });
    }
}
