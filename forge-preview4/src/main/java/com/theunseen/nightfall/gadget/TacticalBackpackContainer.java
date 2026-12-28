package com.theunseen.nightfall.gadget;

import com.theunseen.init.ModContainers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraftforge.common.util.Constants;

/**
 * 27-slot persistent tactical backpack container blocking nested backpacks (zero dupe risk!).
 */
public class TacticalBackpackContainer extends Container {

    private final ItemStack backpackStack;
    private final IInventory bagInv;

    public TacticalBackpackContainer(int windowId, PlayerInventory playerInv, ItemStack backpackStack) {
        super(ModContainers.TACTICAL_BACKPACK.get(), windowId);
        this.backpackStack = backpackStack;
        this.bagInv = new Inventory(27);
        loadFromStack();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(this.bagInv, col + row * 9, 8 + col * 18, 18 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !(stack.getItem() instanceof TacticalBackpackItem);
                    }
                });
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    private void loadFromStack() {
        if (this.backpackStack.isEmpty() || !this.backpackStack.hasTag()) {
            return;
        }
        CompoundNBT tag = this.backpackStack.getTag();
        if (tag != null && tag.contains("Items", Constants.NBT.TAG_LIST)) {
            ListNBT list = tag.getList("Items", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundNBT item = list.getCompound(i);
                int slot = item.getByte("Slot") & 255;
                if (slot < 27) {
                    this.bagInv.setItem(slot, ItemStack.of(item));
                }
            }
        }
    }

    private void saveToStack() {
        if (this.backpackStack.isEmpty()) {
            return;
        }
        ListNBT list = new ListNBT();
        for (int i = 0; i < 27; i++) {
            ItemStack s = this.bagInv.getItem(i);
            if (!s.isEmpty()) {
                CompoundNBT item = new CompoundNBT();
                item.putByte("Slot", (byte) i);
                s.save(item);
                list.add(item);
            }
        }
        this.backpackStack.getOrCreateTag().put("Items", list);
    }

    @Override
    public void removed(PlayerEntity player) {
        super.removed(player);
        saveToStack();
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return player.getMainHandItem() == this.backpackStack || player.getOffhandItem() == this.backpackStack;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack cur = slot.getItem();
            copy = cur.copy();
            if (index < 27) {
                if (!this.moveItemStackTo(cur, 27, 63, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!(cur.getItem() instanceof TacticalBackpackItem)) {
                if (!this.moveItemStackTo(cur, 0, 27, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
            if (cur.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }
}
