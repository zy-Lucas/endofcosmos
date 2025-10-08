package net.endofcosmos.sword.worldparticle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

public class RainParticle extends TextureSheetParticle {
    protected RainParticle(ClientLevel level, double x, double y, double z, double mx, double my, double mz, SpriteSet sprites) {
        super(level, x, y, z, mx, my, mz);
        this.setSprite(sprites.get(level.random));
        this.gravity = 0.1F;
        this.lifetime = 1000;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.yd -= 0.04 * (double)this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.yd -= 0.04 * (double)this.gravity;
        this.move(this.xd, this.yd, this.zd);
        if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
        }

        this.xd *= (double)this.friction;
        this.yd *= (double)this.friction;
        this.zd *= (double)this.friction;
        if (this.onGround) {
            this.xd *= (double)0.7F;
            this.zd *= (double)0.7F;
        }
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet s) { this.sprites = s; }
        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel level, double x, double y, double z, double mx, double my, double mz) {
            return new RainParticle(level, x, y, z, mx, my, mz, sprites);
        }
    }
}