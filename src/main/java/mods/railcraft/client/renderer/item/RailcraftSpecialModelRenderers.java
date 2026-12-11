package mods.railcraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import mods.railcraft.api.core.RailcraftConstants;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RailcraftSpecialModelRenderers {

  private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>>
      deferredRegister = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
          RailcraftConstants.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.register("void_chest", () -> VoidChestItemRenderer.Unbaked.MAP_CODEC);
    deferredRegister.register("steam_engine", () -> SteamEngineItemRenderer.Unbaked.MAP_CODEC);
    deferredRegister.register(modEventBus);
  }
}
