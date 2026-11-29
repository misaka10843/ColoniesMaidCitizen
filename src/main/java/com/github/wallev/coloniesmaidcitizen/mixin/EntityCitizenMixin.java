package com.github.wallev.coloniesmaidcitizen.mixin;

import com.github.wallev.coloniesmaidcitizen.config.AppearanceConfig;
import com.github.wallev.coloniesmaidcitizen.handler.CitizenMaidData;
import com.github.wallev.coloniesmaidcitizen.handler.ICitizenMaid;
import com.minecolonies.api.colony.ICivilianData;
import com.minecolonies.api.colony.IVisitorData;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.entity.citizen.EntityCitizen;
import com.minecolonies.core.entity.visitor.VisitorCitizen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityCitizen.class, VisitorCitizen.class})
public abstract class EntityCitizenMixin extends AbstractEntityCitizen implements ICitizenMaid {
    @Unique
    private boolean mc$hasAppearance;

    protected EntityCitizenMixin(EntityType<? extends PathfinderMob> type, Level worldIn) {
        super(type, worldIn);
    }

    @Inject(at = @At("TAIL"), method = "defineSynchedData()V")
    private void mc$defineSynchedData(CallbackInfo ci) {
        this.defineSynchedDataWithCitizen(entityData);
    }

    @Inject(at = @At("TAIL"), method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V")
    private void mc$readAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        CitizenMaidData appearance = CitizenMaidData.read(compound);
        if (appearance != null) {
            mc$applyAppearance(appearance);
        }
    }

    @Inject(at = @At("TAIL"), method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V")
    private void mc$addAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        if (mc$hasAppearance) {
            mc$snapshotAppearance().write(compound);
        }
    }

    @Inject(method = "setCivilianData", at = @At("TAIL"), remap = false)
    private void mc$bindAppearance(ICivilianData data, CallbackInfo ci) {
        if (level().isClientSide || data != getCitizenData() || !(data instanceof CitizenMaidData.Holder holder)) {
            return;
        }
        CitizenMaidData appearance = holder.mc$getAppearance();
        if (appearance == null) {
            appearance = mc$hasAppearance || data instanceof IVisitorData
                    ? mc$snapshotAppearance()
                    : AppearanceConfig.chooseAppearance(getRandom());
            holder.mc$setAppearance(appearance);
        }
        mc$applyAppearance(appearance);
    }

    @Unique
    private void mc$applyAppearance(CitizenMaidData appearance) {
        mc$hasAppearance = true;
        mc$setCitizenMaidModelId(entityData, appearance.modelId());
        mc$setEnableCitizenMaidModelRender(entityData, appearance.enableModelRender());
    }

    @Unique
    private CitizenMaidData mc$snapshotAppearance() {
        return new CitizenMaidData(mc$getCitizenMaidModelId(), mc$isEnableCitizenMaidModelRender());
    }

    @Unique
    private void mc$saveAppearance() {
        if (!level().isClientSide) {
            mc$hasAppearance = true;
            if (getCitizenData() instanceof CitizenMaidData.Holder holder) {
                holder.mc$setAppearance(mc$snapshotAppearance());
            }
        }
    }

    @Override
    public String mc$getCitizenMaidModelId() {
        return this.mc$getCitizenMaidModelId(entityData);
    }

    @Override
    public void mc$setCitizenMaidModelId(String modelId) {
        this.mc$setCitizenMaidModelId(entityData, modelId);
        mc$saveAppearance();
    }

    @Override
    public boolean mc$isEnableCitizenMaidModelRender() {
        return this.mc$isEnableCitizenMaidModelRender(entityData);
    }

    @Override
    public void mc$setEnableCitizenMaidModelRender(boolean enable) {
        this.mc$setEnableCitizenMaidModelRender(entityData, enable);
        mc$saveAppearance();
    }
}
