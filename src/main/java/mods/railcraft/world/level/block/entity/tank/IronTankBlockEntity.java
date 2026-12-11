package mods.railcraft.world.level.block.entity.tank;

import java.util.Collection;
import mods.railcraft.RailcraftConfig;
import mods.railcraft.tags.RailcraftTags;
import mods.railcraft.world.level.block.entity.RailcraftBlockEntityTypes;
import mods.railcraft.world.level.block.entity.multiblock.MultiblockPattern;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidInstance;

public class IronTankBlockEntity extends TankBlockEntity {

  private static final Collection<MultiblockPattern<Void>> PATTERNS =
      buildPatterns(RailcraftTags.BlockItems.IRON_TANK_WALL.block(),
          RailcraftTags.BlockItems.IRON_TANK_GAUGE.block(),
          RailcraftTags.BlockItems.IRON_TANK_VALVE.block());

  public IronTankBlockEntity(BlockPos blockPos, BlockState blockState) {
    super(RailcraftBlockEntityTypes.IRON_TANK.get(), blockPos, blockState, PATTERNS);
  }

  public static void serverTick(Level level, BlockPos blockPos, BlockState blockState,
      IronTankBlockEntity blockEntity) {
    blockEntity.serverTick();
    blockEntity.moduleDispatcher.serverTick();
  }

  @Override
  protected int getCapacityPerBlock() {
    return RailcraftConfig.SERVER.tankCapacityPerBlock.get() * FluidInstance.BUCKET_VOLUME;
  }
}
