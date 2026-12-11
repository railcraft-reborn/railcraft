package mods.railcraft.world.level.material;

import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.world.item.RailcraftItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RailcraftFluids {

  private static final DeferredRegister<Fluid> deferredRegister =
      DeferredRegister.create(Registries.FLUID, RailcraftConstants.ID);

  public static final DeferredHolder<Fluid, SteamFluid> STEAM =
      deferredRegister.register("steam", () -> new SteamFluid(Fluid.Properties.of()));

  public static final DeferredHolder<Fluid, CreosoteFluid> CREOSOTE =
      deferredRegister.register("creosote", () -> new CreosoteFluid(Fluid.Properties.of()
          .bucketItem(RailcraftItems.CREOSOTE_BUCKET.key())
          .explosionResistance(50.0F)));

  public static void register(IEventBus modEventBus) {
    deferredRegister.register(modEventBus);
  }
}
