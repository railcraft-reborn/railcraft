package mods.railcraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class LocomotiveSmokeParticle extends SolidSmokeParticle {

  private LocomotiveSmokeParticle(ClientLevel level, double x, double y, double z, double dx,
      double dy, double dz, SpriteSet sprites) {
    super(level, x, y, z, dx, dy, dz, sprites);
    this.scale(0.5F);
    this.rCol = this.gCol = this.bCol = 0.2F + this.random.nextFloat() * 0.2F;
  }

  @Override
  public float getQuadSize(float partialTicks) {
    // Leave the chimney narrow, then expand during the first third of the lifetime
    float progress = (this.age + partialTicks) / this.lifetime;
    return this.quadSize * Mth.clampedLerp(0.5F, 1.0F, progress * 3.0F);
  }

  public static class Provider implements ParticleProvider<SimpleParticleType> {

    private final SpriteSet spriteSet;

    public Provider(SpriteSet spriteSet) {
      this.spriteSet = spriteSet;
    }

    @Override
    public Particle createParticle(SimpleParticleType type, ClientLevel level,
        double x, double y, double z, double dx, double dy, double dz, RandomSource randomSource) {
      return new LocomotiveSmokeParticle(level, x, y, z, dx, dy, dz, this.spriteSet);
    }
  }
}
