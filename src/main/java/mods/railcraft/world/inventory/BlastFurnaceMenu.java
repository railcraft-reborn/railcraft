package mods.railcraft.world.inventory;

import mods.railcraft.world.inventory.slot.ItemFilterSlot;
import mods.railcraft.world.inventory.slot.OutputSlot;
import mods.railcraft.world.inventory.slot.RailcraftSlot;
import mods.railcraft.world.level.block.entity.BlastFurnaceBlockEntity;
import mods.railcraft.world.module.BlastFurnaceModule;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public final class BlastFurnaceMenu extends CrafterMenu {

  private final BlastFurnaceBlockEntity blastFurnace;

  public BlastFurnaceMenu(int id, Inventory inventory, BlastFurnaceBlockEntity blastFurnace) {
    super(RailcraftMenuTypes.BLAST_FURNACE.get(), id, inventory.player, blastFurnace.getBlastFurnaceModule());

    this.blastFurnace = blastFurnace;

    var logic = blastFurnace.getBlastFurnaceModule();
    this.addSlot(new RailcraftSlot(this.module, BlastFurnaceModule.SLOT_INPUT, 56, 17,
        Slot.Section.INPUT));
    this.addSlot(new ItemFilterSlot(logic::isFuel, this.module,
        BlastFurnaceModule.SLOT_FUEL, 56, 53, Slot.Section.FUEL));
    this.addSlot(new OutputSlot(this.module, BlastFurnaceModule.SLOT_OUTPUT, 116, 21,
        Slot.Section.RESULT));
    this.addSlot(new OutputSlot(this.module, BlastFurnaceModule.SLOT_SLAG, 116, 53,
        Slot.Section.RESULT));

    this.addInventorySlots(inventory);

    this.addDataSlot(new SimpleDataSlot(logic::getBurnTime, logic::setBurnTime));
    this.addDataSlot(
        new SimpleDataSlot(logic::getCurrentItemBurnTime, logic::setCurrentItemBurnTime));
  }

  public BlastFurnaceBlockEntity getBlastFurnace() {
    return this.blastFurnace;
  }
}
