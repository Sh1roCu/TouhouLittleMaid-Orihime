package com.github.tartaricacid.touhoulittlemaid.event.maid;

import com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.util.MaidItemStorageHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.function.Consumers;

public final class SlabClickEvent {
    public static void onInteract(InteractMaidEvent event) {
        Player player = event.getPlayer();
        EntityMaid maid = event.getMaid();
        ItemStack stack = event.getStack();

        if (!stack.is(InitItems.SMART_SLAB_EMPTY)) {
            return;
        }

        event.setCanceled(true);
        ItemStack empty = InitItems.SMART_SLAB_EMPTY.getDefaultInstance();
        if (player.getCooldowns().isOnCooldown(empty)) {
            return;
        }

        // Client leash data may lack the attachment needed to serialize the maid.
        if (maid.level().isClientSide()) {
            maid.spawnExplosionParticle();
            return;
        }

        ItemStack output = InitItems.SMART_SLAB_HAS_MAID.getDefaultInstance();
        MaidItemStorageHelper.saveMaid(output, maid, Consumers.nop());

        maid.playSound(SoundEvents.PLAYER_SPLASH, 1.0F, maid.level.getRandom().nextFloat() * 0.1F + 0.9F);
        maid.discard();

        player.setItemInHand(InteractionHand.MAIN_HAND, output);
        player.getCooldowns().addCooldown(output, 20);
    }
}
