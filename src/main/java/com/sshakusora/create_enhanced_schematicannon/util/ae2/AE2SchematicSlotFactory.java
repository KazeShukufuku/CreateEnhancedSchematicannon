package com.sshakusora.create_enhanced_schematicannon.util.ae2;

import appeng.api.inventories.InternalInventory;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.core.definitions.AEItems;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AE2SchematicSlotFactory {
    public static void addInventoryContents(List<AE2SchematicContentProvider.Content> contents, InternalInventory inventory) {
        for (int slot = 0; slot < inventory.size(); slot++) {
            addInventorySlot(contents, inventory, slot);
        }
    }

    public static void addInventorySlot(List<AE2SchematicContentProvider.Content> contents, InternalInventory inventory, int slot) {
        contents.add(new AE2SchematicContentProvider.Content(
                () -> inventory.getStackInSlot(slot),
                () -> inventory.setItemDirect(slot, ItemStack.EMPTY)
        ));
    }

    public static void addUpgradeContents(List<AE2SchematicContentProvider.Content> contents, IUpgradeInventory upgrades) {
        if (upgrades == null) return;
        addInventoryContents(contents, upgrades);
    }

    public static void addBlankPatternContents(List<AE2SchematicContentProvider.Content> contents, InternalInventory patterns) {
        for (int slot = 0; slot < patterns.size(); slot++) {
            int patternSlot = slot;
            contents.add(new AE2SchematicContentProvider.Content(
                    () -> patterns.getStackInSlot(patternSlot).isEmpty() ? ItemStack.EMPTY : new ItemStack(AEItems.BLANK_PATTERN),
                    () -> patterns.setItemDirect(patternSlot, ItemStack.EMPTY)
            ));
        }
    }
}
