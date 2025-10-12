package net.endofcosmos.sword.worldparticle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class RainParticle extends TextureSheetParticle {
    private static final Random RAND = new Random();

    public RainParticle(ClientLevel level, double x, double y, double z,
                        double mx, double my, double mz, SpriteSet sprites) {
        super(level, x, y, z, mx, my, mz);

        float blueFactor = RAND.nextFloat();
        setColor(0, 0, blueFactor);

        this.alpha = 0.75f;

        setSprite(sprites.get(level.random));
        this.gravity = 0.1F;
        this.lifetime = 1000;
    }

    @Override
    public void tick() {
        --lifetime;

        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.onGround && this.lifetime > 40) {
            this.lifetime = 40;
            this.yd = 0;
            this.xd = 0;
            this.zd = 0;
            this.gravity = 0;
        }

        if (lifetime <= 0) {
            this.remove();
        }

        this.yd -= 0.04 * this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.yd -= 0.04 * this.gravity;
        this.move(this.xd, this.yd, this.zd);

        if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
        }

        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet s) { this.sprites = s; }
        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel level,
                                       double x, double y, double z,
                                       double mx, double my, double mz) {
            return new RainParticle(level, x, y, z, mx, my, mz, sprites);
        }
    }
}