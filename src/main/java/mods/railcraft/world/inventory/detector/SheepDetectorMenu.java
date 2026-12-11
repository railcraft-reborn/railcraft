package mods.railcraft.world.inventory.detector;

import mods.railcraft.world.inventory.RailcraftMenu;
import mods.railcraft.world.inventory.RailcraftMenuTypes;
import mods.railcraft.world.inventory.slot.ColorFilterSlot;
import mods.railcraft.world.level.block.entity.detector.SheepDetectorBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class SheepDetectorMenu extends RailcraftMenu {

  public SheepDetectorMenu(int id, Inventory inventory, SheepDetectorBlockEntity blockEntity) {
    super(RailcraftMenuTypes.SHEEP_DETECTOR.get(), id, inventory.player, blockEntity::isStillValid);
    this.addSlot(new ColorFilterSlot(blockEntity.getInvFilters(), 0, 60 ,24,
        Slot.Section.CONTAINER));
    this.addInventorySlots(inventory, 140);
  }
}
