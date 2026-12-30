package mods.railcraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;

public abstract class SolidSmokeParticle extends CampfireSmokeParticle {

  private final SpriteSet sprites;

  protected SolidSmokeParticle(ClientLevel level, double x, double y, double z, double dx,
      double dy, double dz, SpriteSet sprites) {
    super(level, x, y, z, dx, dy, dz, false);
    this.sprites = sprites;
    this.setSpriteFromAge(sprites);
  }

  @Override
  public void tick() {
    super.tick();
    // Undo the campfire fade out, the shader discards pixels with a low alpha
    this.alpha = 1.0F;
    this.setSpriteFromAge(this.sprites);
  }

  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
  }
}
