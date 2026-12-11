package mods.railcraft.client.color.item;

import com.mojang.serialization.MapCodec;
import mods.railcraft.api.core.RailcraftConstants;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RailcraftItemTintSources {

  private static final DeferredRegister<MapCodec<? extends ItemTintSource>> deferredRegister =
      DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, RailcraftConstants.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.register("locomotive_color", () -> LocomotiveColor.MAP_CODEC);
    deferredRegister.register(modEventBus);
  }
}
