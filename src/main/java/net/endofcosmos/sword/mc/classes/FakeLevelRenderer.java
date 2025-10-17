package net.endofcosmos.sword.mc.classes;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.EntityUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static net.endofcosmos.sword.util.EntityUtils.fakeEntityRenderDispatcher;

public class FakeLevelRenderer extends LevelRenderer {
    public FakeLevelRenderer(Minecraft p_234245_, EntityRenderDispatcher p_234246_, BlockEntityRenderDispatcher p_234247_, RenderBuffers p_234248_) {
        super(p_234245_, p_234246_, p_234247_, p_234248_);
    }

    @Override
    public void renderLevel(PoseStack p_109600_, float p_109601_, long p_109602_, boolean p_109603_, Camera p_109604_, GameRenderer p_109605_, LightTexture p_109606_, Matrix4f p_254120_) {
        Native.putClass(this.entityRenderDispatcher, fakeEntityRenderDispatcher);
        RenderSystem.setShaderGameTime(this.level.getGameTime(), p_109601_);
        ProfilerFiller profilerfiller = this.level.getProfiler();

        profilerfiller.popPush("light_update_queue");
        this.level.pollLightUpdates();
        profilerfiller.popPush("light_updates");
        this.level.getChunkSource().getLightEngine().runLightUpdates();

        Vec3 vec3 = p_109604_.getPosition();
        double d0 = vec3.x();
        double d1 = vec3.y();
        double d2 = vec3.z();

        Matrix4f matrix4f = p_109600_.last().pose();
        profilerfiller.popPush("culling");
        boolean flag = this.capturedFrustum != null;
        Frustum frustum;
        if (flag) {
            frustum = this.capturedFrustum;
            frustum.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
        } else {
            frustum = this.cullingFrustum;
        }

        this.minecraft.getProfiler().popPush("captureFrustum");
        if (this.captureFrustum) {
            this.captureFrustum(matrix4f, p_254120_, vec3.x, vec3.y, vec3.z, flag ? new Frustum(matrix4f, p_254120_) : frustum);
            this.captureFrustum = false;
        }

        profilerfiller.popPush("clear");
        FogRenderer.setupColor(p_109604_, p_109601_, this.minecraft.level, this.minecraft.options.getEffectiveRenderDistance(), p_109605_.getDarkenWorldAmount(p_109601_));
        FogRenderer.levelFogColor();
        RenderSystem.clear(16640, Minecraft.ON_OSX);

        float f = p_109605_.getRenderDistance();
        boolean flag1 = this.minecraft.level.effects().isFoggyAt(Mth.floor(d0), Mth.floor(d1)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
        FogRenderer.setupFog(p_109604_, FogRenderer.FogMode.FOG_SKY, f, flag1, p_109601_);

        profilerfiller.popPush("fog");
        FogRenderer.setupFog(p_109604_, FogRenderer.FogMode.FOG_TERRAIN, Math.max(f, 32.0F), false, p_109601_);

        profilerfiller.popPush("terrain_setup");
        this.setupRender(p_109604_, frustum, flag, this.minecraft.player.isSpectator());

        profilerfiller.popPush("compilechunks");
        this.compileChunks(p_109604_);

        profilerfiller.popPush("terrain");
        this.renderChunkLayer(RenderType.solid(), p_109600_, d0, d1, d2, p_254120_);
        this.minecraft.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).setBlurMipmap(false, (Integer)this.minecraft.options.mipmapLevels().get() > 0);
        this.renderChunkLayer(RenderType.cutoutMipped(), p_109600_, d0, d1, d2, p_254120_);
        this.minecraft.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).restoreLastBlurMipmap();
        this.renderChunkLayer(RenderType.cutout(), p_109600_, d0, d1, d2, p_254120_);

        if (Minecraft.getInstance().gameRenderer.getMainCamera().isDetached() && !Minecraft.getInstance().player.isSleeping()) {
            this.renderEntity(Minecraft.getInstance().player, d0, d1, d2, p_109601_, p_109600_, this.renderBuffers.bufferSource());
        }

        for(Entity entity : EntityUtils.myEntitiesForRendering) {
            if (entity.tickCount == 0) {
                entity.xOld = entity.getX();
                entity.yOld = entity.getY();
                entity.zOld = entity.getZ();
            }
            bastTick(entity);

            MultiBufferSource multibuffersource;
            if (this.shouldShowEntityOutlines() && this.minecraft.shouldEntityAppearGlowing(entity)) {
                OutlineBufferSource outlinebuffersource = this.renderBuffers.outlineBufferSource();
                multibuffersource = outlinebuffersource;
                int i = entity.getTeamColor();
                outlinebuffersource.setColor(FastColor.ARGB32.red(i), FastColor.ARGB32.green(i), FastColor.ARGB32.blue(i), 255);
            } else {
                multibuffersource = this.renderBuffers.bufferSource();
            }

            this.renderEntity(entity, d0, d1, d2, p_109601_, p_109600_, multibuffersource);
        }

        if (this.level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel(p_109600_.last().pose());
        } else {
            Lighting.setupLevel(p_109600_.last().pose());
        }

        profilerfiller.popPush("translucent");
        if (this.translucentTarget != null) {
            this.translucentTarget.clear(Minecraft.ON_OSX);
        }
        this.renderChunkLayer(RenderType.translucent(), p_109600_, d0, d1, d2, p_254120_);

        profilerfiller.popPush("string");
        this.renderChunkLayer(RenderType.tripwire(), p_109600_, d0, d1, d2, p_254120_);

        profilerfiller.popPush("particles");
        this.minecraft.particleEngine.render(p_109600_, this.renderBuffers.bufferSource(), p_109606_, p_109604_, p_109601_, frustum);

        this.renderDebug(p_109600_, this.renderBuffers.bufferSource(), p_109604_);

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        FogRenderer.setupNoFog();
    }

    @Override
    public void renderEntity(Entity p_109518_, double p_109519_, double p_109520_, double p_109521_, float p_109522_, PoseStack p_109523_, MultiBufferSource p_109524_) {
        double d0 = Mth.lerp((double)p_109522_, p_109518_.xOld, p_109518_.getX());
        double d1 = Mth.lerp((double)p_109522_, p_109518_.yOld, p_109518_.getY());
        double d2 = Mth.lerp((double)p_109522_, p_109518_.zOld, p_109518_.getZ());
        float f = Mth.lerp(p_109522_, p_109518_.yRotO, p_109518_.getYRot());
        this.entityRenderDispatcher.render(p_109518_, d0 - p_109519_, d1 - p_109520_, d2 - p_109521_, f, p_109522_, p_109523_, p_109524_, this.entityRenderDispatcher.getPackedLightCoords(p_109518_, p_109522_));
    }

    private void bastTick(Entity living) {
        living.walkDistO = living.walkDist;
        living.xRotO = living.getXRot();
        living.yRotO = living.getYRot();
    }
}
