package mods.railcraft.world.inventory.slot;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;

public class LimitedWaterSlot extends WaterSlot {

  public LimitedWaterSlot(Container container, int slotIndex, int posX, int posY, Section section) {
    super(container, slotIndex, posX, posY, section);
    this.setStackLimit(4);
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    var fluidStack = FluidUtil.getFirstStackContained(stack);
    return fluidStack.is(Tags.Fluids.WATER) && fluidStack.getAmount() <= FluidInstance.BUCKET_VOLUME;
  }
}
