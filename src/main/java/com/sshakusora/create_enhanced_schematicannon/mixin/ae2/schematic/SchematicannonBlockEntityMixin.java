package com.sshakusora.create_enhanced_schematicannon.mixin.ae2.schematic;

import appeng.api.inventories.InternalInventory;
import appeng.api.parts.IFacadePart;
import appeng.api.parts.IPart;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.parts.automation.UpgradeablePart;
import appeng.parts.crafting.PatternProviderPart;
import appeng.parts.misc.InterfacePart;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.sshakusora.create_enhanced_schematicannon.mixin.ae2.blockentity.accessor.CableBusContainerAccessor;
import com.sshakusora.create_enhanced_schematicannon.mixin.ae2.blockentity.accessor.CableBusStorageAccessor;
import com.sshakusora.create_enhanced_schematicannon.util.ae2.AE2PrintContext;
import com.sshakusora.create_enhanced_schematicannon.util.ae2.AE2SchematicContentProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonBlockEntityMixin {
    @Shadow(remap = false) public boolean skipMissing;

    @Shadow(remap = false)
    protected abstract boolean grabItemsFromAttachedInventories(ItemRequirement.StackRequirement requirement, boolean simulate);

    @Unique
    private CompoundTag create_enhanced_schematicannon$cableBusSnapshot;

    @Unique
    private CableBusBlockEntity create_enhanced_schematicannon$snapshottedCableBus;

    @Unique
    private CompoundTag create_enhanced_schematicannon$contentSnapshot;

    @Unique
    private BlockEntity create_enhanced_schematicannon$snapshottedContent;

    @Inject(method = "tickPrinter", at = @At("HEAD"), remap = false)
    private void create_enhanced_schematicannon$enterAE2PrintContext(CallbackInfo ci) {
        AE2PrintContext.setSkippingMissing(this.skipMissing);
    }

    @Inject(method = "tickPrinter", at = @At("RETURN"), remap = false)
    private void create_enhanced_schematicannon$leaveAE2PrintContext(CallbackInfo ci) {
        AE2PrintContext.clear();
    }

    @Inject(
            method = "launchBlockOrBelt",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/foundation/utility/BlockHelper;prepareBlockEntityData(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/nbt/CompoundTag;"
            ),
            remap = false
    )
    private void create_enhanced_schematicannon$consumeAvailableCableBusParts(BlockPos target, ItemStack icon, BlockState blockState, BlockEntity blockEntity, CallbackInfo ci) {
        this.create_enhanced_schematicannon$restoreCableBus();
        this.create_enhanced_schematicannon$restoreContent();
        if (!this.skipMissing || !(blockEntity instanceof CableBusBlockEntity cableBus)) return;

        this.create_enhanced_schematicannon$cableBusSnapshot = new CompoundTag();
        cableBus.saveAdditional(this.create_enhanced_schematicannon$cableBusSnapshot);
        this.create_enhanced_schematicannon$snapshottedCableBus = cableBus;

        for (Direction direction : Direction.values()) {
            IPart part = cableBus.getPart(direction);
            if (part != null) this.create_enhanced_schematicannon$consumeOrRemovePart(cableBus, direction, part);

            IFacadePart facade = cableBus.getFacadeContainer().getFacade(direction);
            if (facade != null && !this.create_enhanced_schematicannon$consumeFacade(facade)) {
                ((CableBusStorageAccessor) ((CableBusContainerAccessor) cableBus.getCableBus()).getStorage())
                        .invokeRemoveFacade(direction);
            }
        }

        IPart center = cableBus.getPart(null);
        if (center != null) this.create_enhanced_schematicannon$consumeOrRemovePart(cableBus, null, center);
    }

    @Inject(
            method = "launchBlockOrBelt",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/foundation/utility/BlockHelper;prepareBlockEntityData(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/nbt/CompoundTag;"
            ),
            remap = false
    )
    private void create_enhanced_schematicannon$consumeAvailableStandaloneAE2Contents(BlockPos target, ItemStack icon, BlockState blockState, BlockEntity blockEntity, CallbackInfo ci) {
        if (!this.skipMissing || blockEntity instanceof CableBusBlockEntity
                || !(blockEntity instanceof AE2SchematicContentProvider content)) return;

        this.create_enhanced_schematicannon$snapshotContent(blockEntity);
        for (AE2SchematicContentProvider.Content entry : content.create_enhanced_schematicannon$getSchematicContents()) {
            ItemStack required = entry.getRequiredStack();
            if (!required.isEmpty() && !this.create_enhanced_schematicannon$consume(required)) entry.remove();
        }
    }

    @Inject(
            method = "launchBlockOrBelt",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/schematics/cannon/SchematicannonBlockEntity;launchBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/nbt/CompoundTag;)V",
                    ordinal = 1,
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void create_enhanced_schematicannon$restoreCableBusAfterLaunch(BlockPos target, ItemStack icon, BlockState blockState, BlockEntity blockEntity, CallbackInfo ci) {
        this.create_enhanced_schematicannon$restoreCableBus();
        this.create_enhanced_schematicannon$restoreContent();
    }

    @Unique
    private void create_enhanced_schematicannon$consumeOrRemovePart(CableBusBlockEntity cableBus, Direction direction, IPart part) {
        List<ItemStack> drops = new ArrayList<>();
        part.addPartDrop(drops, false);
        if (!this.create_enhanced_schematicannon$consumeAll(drops)) {
            CableBusStorageAccessor storage = (CableBusStorageAccessor) ((CableBusContainerAccessor) cableBus.getCableBus()).getStorage();
            if (direction == null) storage.invokeSetCenter(null);
            else storage.invokeSetPart(direction, null);
            return;
        }

        this.create_enhanced_schematicannon$consumeAvailablePartContents(part);
    }

    @Unique
    private void create_enhanced_schematicannon$consumeAvailablePartContents(IPart part) {
        IUpgradeInventory upgrades = null;
        if (part instanceof UpgradeablePart upgradeablePart) {
            upgrades = upgradeablePart.getUpgrades();
        } else if (part instanceof InterfacePart interfacePart) {
            upgrades = interfacePart.getInterfaceLogic().getUpgrades();
        } else if (part instanceof PatternProviderPart patternProviderPart) {
            this.create_enhanced_schematicannon$consumeAvailablePatterns(patternProviderPart.getLogic().getPatternInv());
        }

        this.create_enhanced_schematicannon$consumeAvailableUpgrades(upgrades);
    }

    @Unique
    private void create_enhanced_schematicannon$consumeAvailableUpgrades(IUpgradeInventory upgrades) {
        if (upgrades == null) return;
        for (int slot = 0; slot < upgrades.size(); slot++) {
            ItemStack upgrade = upgrades.getStackInSlot(slot);
            if (!upgrade.isEmpty() && !this.create_enhanced_schematicannon$consume(upgrade)) {
                upgrades.setItemDirect(slot, ItemStack.EMPTY);
            }
        }
    }

    @Unique
    private void create_enhanced_schematicannon$consumeAvailablePatterns(InternalInventory patterns) {
        for (int slot = 0; slot < patterns.size(); slot++) {
            if (!patterns.getStackInSlot(slot).isEmpty()
                    && !this.create_enhanced_schematicannon$consume(new ItemStack(AEItems.BLANK_PATTERN))) {
                patterns.setItemDirect(slot, ItemStack.EMPTY);
            }
        }
    }

    @Unique
    private boolean create_enhanced_schematicannon$consumeFacade(IFacadePart facade) {
        ItemStack texture = facade.getTextureItem();
        return texture != null && this.create_enhanced_schematicannon$consumeAll(List.of(texture, AEParts.CABLE_ANCHOR.stack()));
    }

    @Unique
    private boolean create_enhanced_schematicannon$consumeAll(List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty() && !this.create_enhanced_schematicannon$consume(stack)) return false;
        }
        return true;
    }

    @Unique
    private boolean create_enhanced_schematicannon$consume(ItemStack stack) {
        ItemRequirement.StackRequirement requirement = new ItemRequirement.StackRequirement(stack, ItemRequirement.ItemUseType.CONSUME);
        if (!this.grabItemsFromAttachedInventories(requirement, true)) return false;
        this.grabItemsFromAttachedInventories(requirement, false);
        return true;
    }

    @Unique
    private void create_enhanced_schematicannon$restoreCableBus() {
        if (this.create_enhanced_schematicannon$cableBusSnapshot == null) return;

        // The snapshot belongs to the schematic's in-memory block entity, not the world block.
        // Restoring it keeps future placements and the material checklist unchanged.
        // It is restored after Create has serialized the stripped data for the launched block.
        this.create_enhanced_schematicannon$snapshottedCableBus.loadTag(this.create_enhanced_schematicannon$cableBusSnapshot);
        this.create_enhanced_schematicannon$cableBusSnapshot = null;
        this.create_enhanced_schematicannon$snapshottedCableBus = null;
    }

    @Unique
    private void create_enhanced_schematicannon$snapshotContent(BlockEntity blockEntity) {
        this.create_enhanced_schematicannon$contentSnapshot = blockEntity.saveWithFullMetadata();
        this.create_enhanced_schematicannon$snapshottedContent = blockEntity;
    }

    @Unique
    private void create_enhanced_schematicannon$restoreContent() {
        if (this.create_enhanced_schematicannon$contentSnapshot == null) return;

        this.create_enhanced_schematicannon$snapshottedContent.load(this.create_enhanced_schematicannon$contentSnapshot);
        this.create_enhanced_schematicannon$contentSnapshot = null;
        this.create_enhanced_schematicannon$snapshottedContent = null;
    }
}
