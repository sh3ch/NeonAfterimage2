package dev.neonafterimage.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.neonafterimage.client.AfterimageConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Shadow
    public Screen screen;

    @Unique
    private boolean neon$wasKeyDown = false;

    @Inject(method = "tick", at = @At("TAIL"))
    private void neon$onTick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.player == null || this.screen != null) {
            this.neon$wasKeyDown = false;
            return;
        }

        boolean isDown = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_K);
        if (isDown && !this.neon$wasKeyDown) {
            mc.setScreen(new AfterimageConfigScreen(null));
        }
        this.neon$wasKeyDown = isDown;
    }
}
