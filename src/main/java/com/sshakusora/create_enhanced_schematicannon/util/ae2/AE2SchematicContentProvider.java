package com.sshakusora.create_enhanced_schematicannon.util.ae2;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public interface AE2SchematicContentProvider {
    List<Content> create_enhanced_schematicannon$getSchematicContents();

    class Content {
        private final Supplier<ItemStack> requiredStack;
        private final Runnable remove;

        public Content(Supplier<ItemStack> requiredStack, Runnable remove) {
            this.requiredStack = requiredStack;
            this.remove = remove;
        }

        public ItemStack getRequiredStack() {
            ItemStack stack = this.requiredStack.get();
            return stack == null ? ItemStack.EMPTY : stack;
        }

        public void remove() {
            this.remove.run();
        }
    }
}
