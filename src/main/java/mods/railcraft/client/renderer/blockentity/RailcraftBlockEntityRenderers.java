package mods.railcraft.client.renderer.blockentity;

import java.util.function.Supplier;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.world.level.block.entity.RailcraftBlockEntityTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class RailcraftBlockEntityRenderers {

  private static final DependentDeferredRegister.BlockEntityRenderers deferredRegister =
      DependentDeferredRegister.createBlockEntityRenderers(RailcraftConstants.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.IRON_TANK,
        supply(TankRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.STEEL_TANK,
        supply(TankRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.BLOCK_SIGNAL,
        supply(SignalRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.DISTANT_SIGNAL,
        supply(SignalRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.TOKEN_SIGNAL,
        supply(SignalRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.DUAL_BLOCK_SIGNAL,
        supply(DualSignalRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.DUAL_DISTANT_SIGNAL,
        supply(DualSignalRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.DUAL_TOKEN_SIGNAL,
        supply(DualSignalRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.SIGNAL_CONTROLLER_BOX,
        supply(SignalControllerBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.TOKEN_SIGNAL_BOX,
        supply(TokenSignalBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.SIGNAL_CAPACITOR_BOX,
        supply(SignalCapacitorBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.SIGNAL_RECEIVER_BOX,
        supply(SignalReceiverBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.BLOCK_SIGNAL_RELAY_BOX,
        supply(SignalBlockRelayBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.ANALOG_SIGNAL_CONTROLLER_BOX,
        supply(AnalogSignalControllerBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.SIGNAL_SEQUENCER_BOX,
        supply(SignalSequencerBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.SIGNAL_INTERLOCK_BOX,
        supply(SignalInterlockBoxRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.FLUID_LOADER,
        supply(FluidLoaderRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.FLUID_UNLOADER,
        supply(FluidUnLoaderRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.STEAM_TURBINE,
        supply(SteamTurbineRenderer::new));
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.HOBBYIST_STEAM_ENGINE,
        SteamEngineRenderer::new);
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.STEAM_ENGINE,
        SteamEngineRenderer::new);
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.RITUAL,
        RitualBlockRenderer::new);
    deferredRegister.registerRenderer(RailcraftBlockEntityTypes.VOID_CHEST,
        VoidChestRenderer::new);
    deferredRegister.register(modEventBus);
  }

  private static <T extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRendererProvider<T, S> supply(
      Supplier<BlockEntityRenderer<T, S>> supplier) {
    return __ -> supplier.get();
  }
}
