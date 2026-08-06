package com.sshakusora.create_enhanced_schematicannon.mixin.ae2.schematic;

import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.networking.CableBusBlockEntity;
import com.simibubi.create.api.schematic.requirement.SpecialBlockEntityItemRequirement;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.sshakusora.create_enhanced_schematicannon.util.ae2.AE2PrintContext;
import com.sshakusora.create_enhanced_schematicannon.util.ae2.AE2SchematicContentProvider;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SchematicPrinter.class)
public abstract class SchematicPrinterMixin {
    @Shadow(remap = false) private SchematicLevel blockReader;

    @Shadow(remap = false) private SchematicPrinter.PrintStage printStage;

    @Shadow(remap = false) public abstract BlockPos getCurrentTarget();

    @Inject(method = "getCurrentRequirement", at = @At("HEAD"), cancellable = true, remap = false)
    private void create_enhanced_schematicannon$getCableBusRequirement(CallbackInfoReturnable<ItemRequirement> cir) {
        if (this.printStage == SchematicPrinter.PrintStage.ENTITIES || this.blockReader == null) return;

        BlockPos target = this.getCurrentTarget();
        BlockState state = BlockHelper.setZeroAge(this.blockReader.getBlockState(target));
        BlockEntity blockEntity = this.blockReader.getBlockEntity(target);
        if (!(blockEntity instanceof AEBaseBlockEntity)
                || !(blockEntity instanceof SpecialBlockEntityItemRequirement)) return;

        // Create normally sanitizes and reloads the block entity before asking for its
        // requirement. That reload loses AE2 inventory/part data, so calculate from the original.
        // Only types with per-content skip handling may omit their contents here. Other
        // AE2 block entities retain their full requirement and are skipped as a whole.
        boolean canSkipContents = blockEntity instanceof CableBusBlockEntity
                || blockEntity instanceof AE2SchematicContentProvider;
        cir.setReturnValue(ItemRequirement.of(state,
                AE2PrintContext.isSkippingMissing() && canSkipContents ? null : blockEntity));
    }
}
