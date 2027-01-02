package mods.railcraft.network.to_server;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

final class InteractionValidator {

  private InteractionValidator() {}

  static boolean canInteractWithBlock(Player player, BlockPos pos) {
    return player.level().isLoaded(pos)
        && player.canInteractWithBlock(pos, Container.DEFAULT_DISTANCE_BUFFER);
  }

  static boolean canInteractWithEntity(Player player, Entity entity) {
    return player.canInteractWithEntity(entity, Container.DEFAULT_DISTANCE_BUFFER);
  }
}
