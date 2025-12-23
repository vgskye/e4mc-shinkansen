package link.e4mc.mixin;

import link.e4mc.Config;
import link.e4mc.Mirror;
import link.e4mc.TenFootPole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.SocketAddress;

@Mixin(targets = "net.minecraft.server.players.PlayerList")
public abstract class PlayerListMixin {
    @Inject(method = "/^<init>$/", at = @At("TAIL"))
    void injectListLoads(CallbackInfo ci) {
        if (Config.INSTANCE.restoreDedicatedCommands.value()) {
            Mirror.setUsingWhitelist(TenFootPole.playerListGetServer(this), this, Config.INSTANCE.useWhiteList.value());
            TenFootPole.loadPlayerList(this);
        }
    }

    @Inject(method = "/^(canPlayerLogin|method_14586|checkCanJoin|m_6418_)$/", at = @At("HEAD"), cancellable = true)
    public void allowOwnerLogin(SocketAddress socketAddress, @Coerce Object gameProfile, CallbackInfoReturnable<?> cir) {
        if (Mirror.isSingleplayerOwnerObj(TenFootPole.playerListGetServer(this), gameProfile)) {
            cir.setReturnValue(null);
        }
    }
}
