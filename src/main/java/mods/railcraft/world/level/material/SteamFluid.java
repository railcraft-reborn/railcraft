package mods.railcraft.world.level.material;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SteamFluid extends Fluid {

  public SteamFluid(Fluid.Properties properties) {
    super(properties);
  }

  @Override
  protected boolean canBeReplacedWith(FluidState fluidState, BlockGetter level,
      BlockPos blockPos, FluidState other, Direction direction) {
    return false;
  }

  @Override
  protected Vec3 getFlow(BlockGetter level, BlockPos blockPos, FluidState fluidState) {
    return Vec3.ZERO;
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return 0;
  }

  @Override
  public float getHeight(FluidState fluidState, BlockGetter level, BlockPos blockPos) {
    return 0;
  }

  @Override
  public float getOwnHeight(FluidState fluidState) {
    return 0;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState fluidState) {
    return Blocks.AIR.defaultBlockState();
  }

  @Override
  public boolean isSource(FluidState fluidState) {
    return true;
  }

  @Override
  public boolean isFalling(FluidState fluidState) {
    return false;
  }

  @Override
  public int getAmount(FluidState fluidState) {
    return 0;
  }

  @Override
  public VoxelShape getShape(FluidState fluidState, BlockGetter level, BlockPos blockPos) {
    return Shapes.empty();
  }
}
