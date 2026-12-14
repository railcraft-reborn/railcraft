package mods.railcraft.client.gui.screen.inventory;

import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.client.gui.screen.inventory.detector.AdvancedDetectorScreen;
import mods.railcraft.client.gui.screen.inventory.detector.ItemDetectorScreen;
import mods.railcraft.client.gui.screen.inventory.detector.LocomotiveDetectorScreen;
import mods.railcraft.client.gui.screen.inventory.detector.SheepDetectorScreen;
import mods.railcraft.client.gui.screen.inventory.detector.TankDetectorScreen;
import mods.railcraft.world.inventory.RailcraftMenuTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class RailcraftMenuScreens {

  private static final DependentDeferredRegister.MenuScreen deferredRegister =
      DependentDeferredRegister.createMenuScreens(RailcraftConstants.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.registerScreen(RailcraftMenuTypes.SOLID_FUELED_STEAM_BOILER,
        SolidFueledSteamBoilerScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.FLUID_FUELED_STEAM_BOILER,
        FluidFueledSteamBoilerScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.STEAM_TURBINE, SteamTurbineScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.HOBBYIST_STEAM_ENGINE,
        HobbyistSteamEngineScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.STEAM_ENGINE, SteamEngineScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TANK, TankScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.WATER_TANK_SIDING,
        WaterTankSidingScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TRACK_LAYER, TrackLayerScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TRACK_RELAYER, TrackRelayerScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TRACK_UNDERCUTTER,
        TrackUndercutterScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.BLAST_FURNACE, BlastFurnaceScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.FEED_STATION, FeedStationScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.CREATIVE_LOCOMOTIVE,
        CreativeLocomotiveScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ELECTRIC_LOCOMOTIVE,
        ElectricLocomotiveScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.DIESEL_LOCOMOTIVE,
        DieselLocomotiveScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.STEAM_LOCOMOTIVE,
        SteamLocomotiveScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.MANUAL_ROLLING_MACHINE,
        ManualRollingMachineScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.POWERED_ROLLING_MACHINE,
        PoweredRollingMachineScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.COKE_OVEN, CokeOvenScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.CRUSHER, CrusherScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.STEAM_OVEN, SteamOvenScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ITEM_MANIPULATOR,
        ItemManipulatorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.FLUID_MANIPULATOR,
        FluidManipulatorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.CART_DISPENSER, CartDispenserScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TRAIN_DISPENSER, TrainDispenserScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.CARGO_MINECART, CargoMinecartScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TANK_MINECART, TankMinecartScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ENERGY_MINECART, EnergyMinecartScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.SWITCH_TRACK_ROUTER,
        SwitchTrackRouterScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TUNNEL_BORE, TunnelBoreScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ROUTING_TRACK, RoutingTrackScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.DUMPING_TRACK, DumpingTrackScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.SHEEP_DETECTOR, SheepDetectorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.LOCOMOTIVE_DETECTOR,
        LocomotiveDetectorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.TANK_DETECTOR, TankDetectorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ADVANCED_DETECTOR,
        AdvancedDetectorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ITEM_DETECTOR, ItemDetectorScreen::new);
    deferredRegister.registerScreen(RailcraftMenuTypes.ROUTING_DETECTOR,
        RoutingDetectorScreen::new);
    deferredRegister.register(modEventBus);
  }
}
