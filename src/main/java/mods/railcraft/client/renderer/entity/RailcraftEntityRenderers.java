package mods.railcraft.client.renderer.entity;

import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.client.renderer.entity.cart.BedMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.CargoMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.DieselLocomotiveRenderer;
import mods.railcraft.client.renderer.entity.cart.ElectricLocomotiveRenderer;
import mods.railcraft.client.renderer.entity.cart.EnergyMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.SteamLocomotiveRenderer;
import mods.railcraft.client.renderer.entity.cart.TankMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.TrackLayerMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.TrackRelayerMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.TrackRemoverMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.TrackUndercutterMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.TunnelBoreRenderer;
import mods.railcraft.client.renderer.entity.cart.VoidChestMinecartRenderer;
import mods.railcraft.client.renderer.entity.cart.WorldSpikeMinecartRenderer;
import mods.railcraft.world.entity.RailcraftEntityTypes;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class RailcraftEntityRenderers {

  private static final DependentDeferredRegister.EntityRenderers deferredRegister =
      DependentDeferredRegister.createEntityRenderers(RailcraftConstants.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.registerRenderer(RailcraftEntityTypes.CARGO_MINECART,
        CargoMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.TANK_MINECART,
        TankMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.ENERGY_MINECART,
        EnergyMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.VOID_CHEST_MINECART,
        VoidChestMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.BED_MINECART,
        BedMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.WORLD_SPIKE,
        WorldSpikeMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.TRACK_LAYER,
        TrackLayerMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.TRACK_RELAYER,
        TrackRelayerMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.TRACK_REMOVER,
        TrackRemoverMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.TRACK_UNDERCUTTER,
        TrackUndercutterMinecartRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.CREATIVE_LOCOMOTIVE,
        ElectricLocomotiveRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.STEAM_LOCOMOTIVE,
        SteamLocomotiveRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.ELECTRIC_LOCOMOTIVE,
        ElectricLocomotiveRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.DIESEL_LOCOMOTIVE,
        DieselLocomotiveRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.TUNNEL_BORE,
        TunnelBoreRenderer::new);
    deferredRegister.registerRenderer(RailcraftEntityTypes.FIRESTONE,
        ItemEntityRenderer::new);
    deferredRegister.register(modEventBus);
  }
}
