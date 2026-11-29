package com.github.wallev.coloniesmaidcitizen.mixin;

import com.github.wallev.coloniesmaidcitizen.handler.CitizenMaidData;
import com.minecolonies.core.colony.CitizenData;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CitizenData.class, remap = false)
public abstract class CitizenDataMixin implements CitizenMaidData.Holder {
    @Unique
    private CitizenMaidData mc$appearance;

    @Override
    public CitizenMaidData mc$getAppearance() {
        return mc$appearance;
    }

    @Override
    public void mc$setAppearance(CitizenMaidData appearance) {
        if (!appearance.equals(mc$appearance)) {
            mc$appearance = appearance;
            ((CitizenData) (Object) this).getColony().markDirty();
        }
    }

    @Inject(method = "serializeNBT()Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"))
    private void mc$writeAppearance(CallbackInfoReturnable<CompoundTag> cir) {
        if (mc$appearance != null) {
            mc$appearance.write(cir.getReturnValue());
        }
    }

    @Inject(method = "deserializeNBT(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"))
    private void mc$readAppearance(CompoundTag tag, CallbackInfo ci) {
        mc$appearance = CitizenMaidData.read(tag);
    }
}
