package mods.railcraft.client.particle;

import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.particle.RailcraftParticleTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class RailcraftParticleProviders {

  private static final DependentDeferredRegister.ParticleProviders deferredRegister =
      DependentDeferredRegister.createParticleProviders(RailcraftConstants.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.STEAM,
        SteamParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.LOCOMOTIVE_SMOKE,
        LocomotiveSmokeParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.SPARK,
        SparkParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.PUMPKIN,
        PumpkinParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.TUNING_AURA,
        TuningAuraParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.FIRE_SPARK,
        FireSparkParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.FORCE_SPAWN,
        ForceSpawnParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.CHIMNEY,
        ChimneyParticle.Provider::new);
    deferredRegister.registerSpriteRegistration(RailcraftParticleTypes.CHUNK_LOADER,
        ChunkLoaderParticle.Provider::new);
    deferredRegister.register(modEventBus);
  }
}
