package mods.railcraft.world.inventory.slot;

import mods.railcraft.util.container.StackFilter;
import net.minecraft.world.Container;

public class PhantomMinecartSlot extends ItemFilterSlot {

  public PhantomMinecartSlot(Container container, int index, int x, int y, Section section) {
    super(StackFilter.MINECART, container, index, x, y, section);
    this.setPhantom();
    this.setStackLimit(1);
  }
}
