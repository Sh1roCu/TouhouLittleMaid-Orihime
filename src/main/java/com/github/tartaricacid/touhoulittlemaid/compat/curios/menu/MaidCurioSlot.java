package com.github.tartaricacid.touhoulittlemaid.compat.curios.menu;

import cn.sh1rocu.touhoulittlemaid.util.itemhandler.IItemHandlerModifiable;
import cn.sh1rocu.touhoulittlemaid.util.itemhandler.SlotItemHandler;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.datafixers.util.Pair;
import dev.arakiel.curiosfabric.api.CuriosApi;
import dev.arakiel.curiosfabric.api.SlotContext;
import dev.arakiel.curiosfabric.api.type.inventory.IDynamicStackHandler;
import dev.arakiel.curiosfabric.mixin.core.AccessorEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;

public class MaidCurioSlot extends SlotItemHandler {
    private final String identifier;
    private final EntityMaid maid;
    private final SlotContext slotContext;

    private NonNullList<Boolean> renderStatuses;
    private boolean canToggleRender;
    private boolean showCosmeticToggle;
    private boolean isCosmetic;

    public MaidCurioSlot(EntityMaid maid, IDynamicStackHandler handler, int index, String identifier,
                         int xPosition, int yPosition, NonNullList<Boolean> renders,
                         boolean canToggleRender, boolean showCosmeticToggle, boolean isCosmetic) {
        this(maid, handler, index, identifier, xPosition, yPosition, renders, canToggleRender);
        this.showCosmeticToggle = showCosmeticToggle;
        this.isCosmetic = isCosmetic;
    }

    public MaidCurioSlot(EntityMaid maid, IDynamicStackHandler handler, int index, String identifier,
                         int xPosition, int yPosition, NonNullList<Boolean> renders,
                         boolean canToggleRender) {
        super(new IItemHandlerModifiable() {
            @Override
            public void setStackInSlot(int slot, ItemStack stack) {
                handler.setStackInSlot(slot, stack);
            }

            @Override
            public int getSlots() {
                return handler.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return handler.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return handler.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return handler.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return handler.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return handler.isItemValid(slot, stack);
            }
        }, index, xPosition, yPosition);
        this.identifier = identifier;
        this.renderStatuses = renders;
        this.maid = maid;
        this.canToggleRender = canToggleRender;
        this.slotContext = new SlotContext(identifier, maid, index, false, renders.get(index));
    }

    public String getIdentifier() {
        return this.identifier;
    }

    public boolean canToggleRender() {
        return this.canToggleRender;
    }

    public boolean isCosmetic() {
        return this.isCosmetic;
    }

    public boolean showCosmeticToggle() {
        return this.showCosmeticToggle;
    }

    public boolean getRenderStatus() {
        if (!this.canToggleRender) {
            return true;
        }
        return this.renderStatuses.size() > this.getContainerSlot() &&
                this.renderStatuses.get(this.getContainerSlot());
    }

    @Override
    public @Nullable Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        var slotType = CuriosApi.getSlot(identifier, maid.level()).orElse(null);
        return Pair.of(InventoryMenu.BLOCK_ATLAS, slotType == null ? null : slotType.getIcon());
    }

    @Environment(EnvType.CLIENT)
    public String getSlotName() {
        StringBuilder builder = new StringBuilder();

        if (this.isCosmetic) {
            builder.append(I18n.get("curiosfabric.cosmetic")).append(" ");
        }
        String key = "curiosfabric.identifier." + this.identifier;
        if (I18n.exists(key)) {
            builder.append(I18n.get(key));
            return builder.toString();
        }
        builder.append(Character.toUpperCase(this.identifier.charAt(0)))
                .append(this.identifier.substring(1).toLowerCase());
        return builder.toString();
    }

    @Override
    public void set(@Nonnull ItemStack stack) {
        ItemStack current = this.getItem();
        boolean flag = current.isEmpty() && stack.isEmpty();
        super.set(stack);

        if (!flag && !ItemStack.matches(current, stack) &&
                !((AccessorEntity) maid).getFirstTick()) {
            CuriosApi.getCurio(stack).ifPresent(curio -> curio.onEquipFromUse(this.slotContext));
        }
    }

    @Override
    public boolean allowModification(@Nonnull Player pPlayer) {
        return true;
    }
}