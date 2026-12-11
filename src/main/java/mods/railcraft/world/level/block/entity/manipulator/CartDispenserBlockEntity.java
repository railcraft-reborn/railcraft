package mods.railcraft.world.level.block.entity.manipulator;

import org.jspecify.annotations.Nullable;
import mods.railcraft.RailcraftConfig;
import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.util.EntitySearcher;
import mods.railcraft.util.LevelUtil;
import mods.railcraft.util.container.AdvancedContainer;
import mods.railcraft.world.entity.vehicle.MinecartUtil;
import mods.railcraft.world.inventory.CartDispenserMenu;
import mods.railcraft.world.level.block.entity.BlockEntityMenuProvider;
import mods.railcraft.world.level.block.entity.RailcraftBlockEntityTypes;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CartDispenserBlockEntity extends ManipulatorBlockEntity implements BlockEntityMenuProvider {

  protected boolean powered;
  protected int timeSinceLastSpawn;

  public CartDispenserBlockEntity(BlockPos pos, BlockState state) {
    super(RailcraftBlockEntityTypes.CART_DISPENSER.get(), pos, state);
    this.setContainerSize(3);
  }

  protected CartDispenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  public static void serverTick(Level level, BlockPos blockPos, BlockState blockState,
      CartDispenserBlockEntity blockEntity) {
    if (blockEntity.timeSinceLastSpawn < Integer.MAX_VALUE) {
      blockEntity.timeSinceLastSpawn++;
    }
  }

  @Override
  protected boolean hasWorkForCart(AbstractMinecart cart) {
    return false;
  }

  @Override
  protected void processCart(AbstractMinecart cart) {}

  public void onNeighborChange() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }

    boolean newPowered = this.isPowered();
    if (!this.powered && newPowered) {
      this.powered = true;
      this.setPowered(true);
      this.onPulse(serverLevel);
    } else {
      this.powered = newPowered;
      this.setPowered(this.powered);
    }
  }

  protected void onPulse(ServerLevel serverLevel) {
    EntitySearcher.findMinecarts()
        .at(this.getBlockPos().offset(this.getFacing().getUnitVec3i()))
        .stream(serverLevel)
        .findAny()
        .ifPresentOrElse(cart -> {
          if (!cart.isAlive()) {
            return;
          }
          var coppiedContainer = AdvancedContainer.copyOf(this);
          var cartStack = cart.getPickResult();
          if (cart.hasCustomName()) {
            cartStack.set(DataComponents.CUSTOM_NAME, cart.getName());
          }
          var remainder = coppiedContainer.insert(cartStack.copy());
          if (remainder.isEmpty()) {
            this.insert(cartStack);
            if (!cart.getPassengers().isEmpty()) {
              MinecartUtil.removePassengers(cart);
            }
            cart.kill(serverLevel);
          }
        }, () -> {
          if (this.timeSinceLastSpawn > RailcraftConfig.SERVER.cartDispenserDelay.get() * SharedConstants.TICKS_PER_SECOND) {
            for (int i = 0; i < this.getContainerSize(); i++) {
              var cartStack = this.getItem(i);
              if (!cartStack.isEmpty()) {
                var pos = this.getBlockPos().offset(this.getFacing().getUnitVec3i());
                var placedCart = MinecartUtil.placeCart(cartStack, serverLevel, pos);

                if (placedCart != null) {
                  this.removeItem(i, 1);
                  this.timeSinceLastSpawn = 0;
                  break;
                } else {
                  LevelUtil.spewItem(cartStack, this.level, pos.getX(), pos.getY(), pos.getZ());
                  this.setItem(i, ItemStack.EMPTY);
                }
              }
            }
          }
        });
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
    return new CartDispenserMenu(id, inventory, this);
  }

  @Override
  protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.putBoolean(CompoundTagKeys.POWERED, this.powered);
    output.putInt(CompoundTagKeys.TIME_SINCE_LAST_SPAWN, this.timeSinceLastSpawn);
  }

  @Override
  protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    this.powered = input.getBooleanOr(CompoundTagKeys.POWERED, false);
    this.timeSinceLastSpawn = input.getIntOr(CompoundTagKeys.TIME_SINCE_LAST_SPAWN, 0);
  }

  @Override
  public void writeToBuf(RegistryFriendlyByteBuf data) {
    super.writeToBuf(data);
    data.writeBoolean(this.powered);
    data.writeInt(this.timeSinceLastSpawn);
  }

  @Override
  public void readFromBuf(RegistryFriendlyByteBuf data) {
    super.readFromBuf(data);
    this.powered = data.readBoolean();
    this.timeSinceLastSpawn = data.readInt();
  }
}
