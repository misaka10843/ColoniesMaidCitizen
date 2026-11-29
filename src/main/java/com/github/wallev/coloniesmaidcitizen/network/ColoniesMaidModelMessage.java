package com.github.wallev.coloniesmaidcitizen.network;

import com.github.wallev.coloniesmaidcitizen.handler.ICitizenMaid;
import com.github.wallev.coloniesmaidcitizen.handler.YsmAppearance;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ColoniesMaidModelMessage(int id, String modelId) {

    public static void encode(ColoniesMaidModelMessage message, FriendlyByteBuf buf) {
        buf.writeInt(message.id);
        buf.writeUtf(message.modelId);
    }

    public static ColoniesMaidModelMessage decode(FriendlyByteBuf buf) {
        return new ColoniesMaidModelMessage(buf.readInt(), buf.readUtf());
    }

    public static void handle(ColoniesMaidModelMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection().getReceptionSide().isServer()) {
            context.enqueueWork(() -> {
                ServerPlayer sender = context.getSender();
                if (sender == null) {
                    return;
                }
                Entity entity = sender.serverLevel().getEntity(message.id);
                if (entity instanceof AbstractEntityCitizen citizen && citizen instanceof ICitizenMaid coloniesMaid) {
                    YsmAppearance ysm = YsmAppearance.read(message.modelId);
                    if (ysm != null) {
                        var colony = citizen.getCitizenColonyHandler().getColony();
                        if (YsmAppearance.isSupported() && sender.distanceToSqr(citizen) <= 64
                                && colony != null && colony.getPermissions().getRank(sender).getId() <= 1) {
                            coloniesMaid.mc$setCitizenMaidModelId(ysm.encode());
                        }
                    } else {
                        ResourceLocation modelId = ResourceLocation.tryParse(message.modelId);
                        if (modelId != null) {
                            coloniesMaid.mc$setCitizenMaidModelId(modelId.toString());
                        }
                    }
                }
            });
        }
        context.setPacketHandled(true);
    }
}
