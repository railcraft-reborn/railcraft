package mods.railcraft.world.inventory.slot;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;

public class WaterSlot extends RailcraftSlot {

  public WaterSlot(Container container, int slotIndex, int posX, int posY, Section section) {
    super(container, slotIndex, posX, posY, section);
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    return FluidUtil.getFirstStackContained(stack).is(Tags.Fluids.WATER);
  }
}
