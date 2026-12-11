package mods.railcraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * A {@link MenuProvider} for block entities whose menu is created on the client from the block
 * entity's position.
 */
public interface BlockEntityMenuProvider extends MenuProvider {

  BlockPos getBlockPos();

  @Override
  default void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
    buffer.writeBlockPos(this.getBlockPos());
  }
}
