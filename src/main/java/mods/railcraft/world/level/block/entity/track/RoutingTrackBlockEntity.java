package mods.railcraft.world.level.block.entity.track;

import org.jspecify.annotations.Nullable;
import mods.railcraft.api.carts.Routable;
import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.util.container.AdvancedContainer;
import mods.railcraft.util.container.ForwardingContainer;
import mods.railcraft.world.inventory.RoutingTrackMenu;
import mods.railcraft.world.level.block.entity.BlockEntityMenuProvider;
import mods.railcraft.world.level.block.entity.RailcraftBlockEntityTypes;
import mods.railcraft.world.level.block.track.outfitted.PoweredOutfittedTrackBlock;
import mods.railcraft.world.level.block.track.outfitted.RoutingTrackBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class RoutingTrackBlockEntity extends LockableTrackBlockEntity implements ForwardingContainer,
    BlockEntityMenuProvider {

  private final AdvancedContainer container;

  public RoutingTrackBlockEntity(BlockPos blockPos, BlockState blockState) {
    super(RailcraftBlockEntityTypes.ROUTING_TRACK.get(), blockPos, blockState);
    this.container = new AdvancedContainer(1).listener((Container) this);
  }

  public void minecartPassed(AbstractMinecart cart) {
    if (PoweredOutfittedTrackBlock.isPowered(this.getBlockState())) {
      var stack = container.getItem(0);
      if (!stack.isEmpty() && cart instanceof Routable routable) {
        routable.setDestination(stack);
      }
    }
  }

  @Override
  public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    super.preRemoveSideEffects(pos, state);
    Containers.updateNeighboursAfterDestroy(state, this.level, pos);
    if (this.level instanceof ServerLevel serverLevel) {
      var block = (RoutingTrackBlock) state.getBlock();
      if (block.getTrackType().isElectric()) {
        block.deregisterNode(serverLevel, pos);
      }
    }
  }

  @Override
  protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.putChild(CompoundTagKeys.CONTAINER, this.container);
  }

  @Override
  protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    input.readChild(CompoundTagKeys.CONTAINER, this.container);
  }

  @Override
  public Container container() {
    return this.container;
  }

  @Override
  public boolean stillValid(Player player) {
    return isStillValid(player);
  }

  @Override
  public Component getName() {
    return this.getDisplayName();
  }

  @Override
  public Component getDisplayName() {
    return this.getBlockState().getBlock().getName();
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
    return new RoutingTrackMenu(id, inventory, this);
  }
}
