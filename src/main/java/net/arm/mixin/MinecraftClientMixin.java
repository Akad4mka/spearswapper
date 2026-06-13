package net.arm.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {

    @Unique private static boolean isSwapping = false;
    @Unique private static int originalSlot = -1;
    @Unique private static int ticksActive = 0;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTickHead(CallbackInfo info) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player == null || client.getNetworkHandler() == null) return;

        var swapKey = net.arm.SpearSwapperClient.getSwapKeyBinding();
        PlayerInventory inventory = client.player.getInventory();

        if (swapKey.isPressed() && !isSwapping) {

            if (client.player.getAttackCooldownProgress(0.0f) < 0.99f) {
                return;
            }

            ItemStack currentStack = client.player.getMainHandStack();
            if (!currentStack.isEmpty() && client.player.getItemCooldownManager().isCoolingDown(currentStack)) {
                return;
            }

            int spearSlot = findSpearInHotbar(inventory);
            if (spearSlot != -1) {
                originalSlot = inventory.getSelectedSlot();

                inventory.setSelectedSlot(spearSlot);
                client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(spearSlot));

                client.options.attackKey.setPressed(true);
                ((MinecraftClientAccessor) client).invokeDoAttack();

                isSwapping = true;
                ticksActive = 0;
                return;
            }
        }

        if (isSwapping) {
            ticksActive++;

            if (ticksActive == 1) {
                client.options.attackKey.setPressed(false);
            }

            ItemStack spearStack = client.player.getMainHandStack();
            boolean spearTriggered = client.player.getAttackCooldownProgress(0.0f) < 0.2f
                    || client.player.getItemCooldownManager().isCoolingDown(spearStack);

            if ((spearTriggered && ticksActive > 2) || ticksActive > 20) {
                client.options.attackKey.setPressed(false);

                if (originalSlot != -1) {

                    inventory.setSelectedSlot(originalSlot);
                    client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(originalSlot));
                }

                isSwapping = false;
                originalSlot = -1;
                ticksActive = 0;
            }
        }
    }

    @Unique
    private int findSpearInHotbar(PlayerInventory inventory) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty()) {
                String itemIdentifier = Registries.ITEM.getId(stack.getItem()).toString().toLowerCase();
                if (itemIdentifier.contains("spear")) {
                    return i;
                }
            }
        }
        return -1;
    }
}