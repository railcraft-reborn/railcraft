package mods.railcraft.world.inventory.slot;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class UnmodifiableSlot extends RailcraftSlot {

  public UnmodifiableSlot(Container container, int id, int x, int y, Section section) {
    super(container, id, x, y, section);
    this.setPhantom();
    this.setCanAdjustPhantom(false);
    this.blockShift();
  }

  @Override
  public boolean mayPlace(ItemStack item) {
    return false;
  }
}
