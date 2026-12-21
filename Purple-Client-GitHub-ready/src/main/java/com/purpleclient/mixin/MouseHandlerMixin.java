package com.purpleclient.mixin;

import com.purpleclient.PurpleClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void purpleclient$recordClick(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        PurpleClient.recordMouseClick(buttonInfo.button(), action);
    }
}