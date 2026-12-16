package dev.neonafterimage.mixin;

import dev.neonafterimage.client.AfterimageConfig;
import dev.neonafterimage.client.AfterimageStore;
import dev.neonafterimage.client.AfterimageStore.Snapshot;
import java.util.List;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "extractEntity", at = @At("RETURN"))
    private <E extends Entity> void neon$captureLocalPlayer(
            E entity, float partialTicks,
            CallbackInfoReturnable<EntityRenderState> cir
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || entity != minecraft.player) return;

        Player player = (Player) entity;
        if (!player.hasEffect(MobEffects.SPEED)) {
            AfterimageStore.clear();
            return;
        }

        AfterimageStore.capture(
                cir.getReturnValue(),
                entity.getX(),
                entity.getY(),
                entity.getZ()
        );
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private <S extends EntityRenderState> void neon$submitAfterimages(
            S state,
            CameraRenderState camera,
            double x, double y, double z,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CallbackInfo ci
    ) {
        if (AfterimageStore.isRenderingGhost()) return;

        Snapshot current = AfterimageStore.current();
        if (current == null || current.state() != state) return;

        long now = System.currentTimeMillis();
        long lifetime = Math.max(1L, AfterimageConfig.lifetimeMs);
        List<Snapshot> oldStates = AfterimageStore.previousSnapshots();
        int count = oldStates.size();
        for (int i = 0; i < count; i++) {
            Snapshot old = oldStates.get(i);

            float lifeProgress = 1.0f - ((float) (now - old.timestampMs()) / lifetime);
            lifeProgress = Math.max(0.0f, Math.min(1.0f, lifeProgress));
            int alpha = Math.max(5, Math.round(lifeProgress * 140));

            int tint = AfterimageConfig.tintForIndex(i);

            AfterimageStore.beginGhost(alpha, tint);
            try {
                ((EntityRenderDispatcher) (Object) this).submit(
                        old.state(),
                        camera,
                        x + old.x() - current.x(),
                        y + old.y() - current.y(),
                        z + old.z() - current.z(),
                        poseStack,
                        submitNodeCollector
                );
            } finally {
                AfterimageStore.endGhost();
            }
        }
    }
}
