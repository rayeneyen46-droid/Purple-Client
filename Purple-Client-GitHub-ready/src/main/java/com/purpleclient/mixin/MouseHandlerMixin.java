package com.purpleclient.mixin;

import com.purpleclient.PurpleClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void purpleclient$recordClick(long window, int button, int action, int modifiers, CallbackInfo ci) {
        PurpleClient.recordMouseClick(button, action);
    }
}