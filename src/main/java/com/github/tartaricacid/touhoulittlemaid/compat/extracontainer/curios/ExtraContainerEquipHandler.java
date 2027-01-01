package com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.curios;

import com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.ExtraContainerManager;
import com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.MaidContainerCache;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import dev.arakiel.curiosfabric.api.event.CurioChangeEvent;
import net.minecraft.world.item.ItemStack;

public class ExtraContainerEquipHandler {

    public static void onCurioChange(CurioChangeEvent event) {
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }

        ItemStack from = event.getFrom();
        ItemStack to = event.getTo();
        String slotType = event.getIdentifier();
        int slotIndex = event.getSlotIndex();

        boolean wasBackpack = ExtraContainerManager.isAnyBackpack(from);
        boolean isBackpack = ExtraContainerManager.isAnyBackpack(to);

        if (wasBackpack && !isBackpack) {
            MaidContainerCache.onUnequipped(maid, slotType, slotIndex);
        } else if (!wasBackpack && isBackpack) {
            MaidContainerCache.onEquipped(maid, to, slotType, slotIndex);
        }
    }
}