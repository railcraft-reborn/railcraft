package mods.railcraft.world.entity;

import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.util.LevelUtil;
import mods.railcraft.world.item.CrackedFirestoneItem;
import mods.railcraft.world.item.FirestoneItem;
import mods.railcraft.world.level.block.RailcraftBlocks;
import mods.railcraft.world.level.block.RitualBlock;
import mods.railcraft.world.level.block.entity.RitualBlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

public class FirestoneItemEntity extends ItemEntity {

  private int clock;
  private boolean refined;

  public FirestoneItemEntity(EntityType<? extends FirestoneItemEntity> type, Level level) {
    super(type, level);
    this.setExtendedLifetime();
    this.setDeltaMovement(this.random.nextDouble() * 0.2D - 0.1D, 0.2D,
        this.random.nextDouble() * 0.2D - 0.1D);
  }

  public FirestoneItemEntity(Level level, Vec3 position, ItemStack itemStack) {
    this(RailcraftEntityTypes.FIRESTONE.get(), level);
    this.setPos(position.x, position.y, position.z);
    this.setItem(itemStack);
    this.lifespan = itemStack.getEntityLifespan(level);
  }

  @Override
  public void tick() {
    super.tick();
    if (!(this.level() instanceof ServerLevel serverLevel)) {
      return;
    }
    if (++this.clock % 4 == 0
        && this.getItem().getItem() instanceof FirestoneItem item
        && item.spawnsFire()
        && serverLevel.getGameRules().get(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER) != 0) {
      FirestoneItem.trySpawnFire(serverLevel, this.blockPosition(), getItem(), this.getOwner());
    }
  }

  @Override
  public void lavaHurt() {
    if (!this.refined || !this.isAlive() || !(this.level() instanceof ServerLevel serverLevel)) {
      return;
    }
    var firestoneBlock = RailcraftBlocks.RITUAL.get().defaultBlockState();
    var surface = this.blockPosition();
    if (!serverLevel.getFluidState(surface).is(Tags.Fluids.LAVA)
        && !serverLevel.getFluidState(surface.above()).is(Tags.Fluids.LAVA)) {
      return;
    }

    for (int i = 0; i < 10; i++) {
      surface = surface.above();
      if (!serverLevel.getBlockState(surface).isAir()
          || !serverLevel.getFluidState(surface.below()).is(Tags.Fluids.LAVA)) {
        continue;
      }

      var cracked = getItem().getItem() instanceof CrackedFirestoneItem;
      if (LevelUtil.setBlockState(serverLevel, surface,
          firestoneBlock.setValue(RitualBlock.CRACKED, cracked), this.getOwner())) {
        var blockEntity = serverLevel.getBlockEntity(surface);
        if (blockEntity instanceof RitualBlockEntity fireEntity) {
          var firestone = getItem();
          fireEntity.setCharge(firestone.getMaxDamage() - firestone.getDamageValue());
          if (firestone.has(DataComponents.CUSTOM_NAME)) {
            fireEntity.setItemName(firestone.getDisplayName());
          }
          this.kill(serverLevel);
          return;
        }
      }
    }
  }

  public void setRefined(boolean refined) {
    this.refined = refined;
  }

  @Override
  protected void addAdditionalSaveData(ValueOutput valueOutput) {
    super.addAdditionalSaveData(valueOutput);
    valueOutput.putBoolean(CompoundTagKeys.REFINED, this.refined);
  }

  @Override
  protected void readAdditionalSaveData(ValueInput valueInput) {
    super.readAdditionalSaveData(valueInput);
    this.refined = valueInput.getBooleanOr(CompoundTagKeys.REFINED, false);
  }
}
