package net.hydra.jojomod.mixin;

import net.hydra.jojomod.access.ITongueEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class TongueChatMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleChat", at = @At("HEAD"), cancellable = true, require = 0)
    private void roundabout$blockChatWithoutTongue(ServerboundChatPacket packet, CallbackInfo ci) {
        this.roundabout$blockChatIfTongueless(ci);
    }

    @Inject(method = "handleChatCommand", at = @At("HEAD"), cancellable = true, require = 0)
    private void roundabout$blockCommandsWithoutTongue(ServerboundChatCommandPacket packet, CallbackInfo ci) {
        this.roundabout$blockChatIfTongueless(ci);
    }

    @Unique
    private void roundabout$blockChatIfTongueless(CallbackInfo ci) {
        if (!((ITongueEntity) this.player).roundabout$hasTongue()) {
            this.player.sendSystemMessage(Component.translatable("message.roundabout.no_tongue_to_speak"));
            ci.cancel();
        }
    }
}