package mods.railcraft.world.level.material;

import mods.railcraft.world.level.block.RailcraftBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class CreosoteFluid extends FlowingFluid {

  public CreosoteFluid(Properties properties) {
    super(properties);
  }

  @Override
  protected int getSlopeFindDistance(LevelReader level) {
    return 4;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState fluidState) {
    return RailcraftBlocks.CREOSOTE.get()
        .defaultBlockState()
        .setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
  }

  @Override
  protected int getDropOff(LevelReader level) {
    return 1;
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return 5;
  }

  @Override
  protected boolean canBeReplacedWith(FluidState fluidState, BlockGetter level,
      BlockPos blockPos, FluidState other, Direction direction) {
    return direction == Direction.DOWN && !other.is(this);
  }

  @Override
  public Vec3 getFlow(BlockGetter level, BlockPos blockPos, FluidState fluidState) {
    return Vec3.ZERO;
  }

  @Override
  public boolean canConvertToSource(FluidState state, ServerLevel level, BlockPos pos) {
    return false;
  }

  @Override
  protected boolean canConvertToSource(ServerLevel level) {
    return false;
  }

  @Override
  protected void beforeDestroyingBlock(LevelAccessor level, BlockPos blockPos,
      BlockState blockState) {
    var blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
    Block.dropResources(blockState, level, blockPos, blockEntity);
  }
}
