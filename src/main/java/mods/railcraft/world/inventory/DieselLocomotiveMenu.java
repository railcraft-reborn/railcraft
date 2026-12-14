package mods.railcraft.world.inventory;

import mods.railcraft.gui.widget.FluidGaugeWidget;
import mods.railcraft.gui.widget.GaugeWidget;
import mods.railcraft.world.entity.vehicle.locomotive.DieselLocomotive;
import mods.railcraft.world.inventory.slot.OutputSlot;
import mods.railcraft.world.inventory.slot.RailcraftSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class DieselLocomotiveMenu extends LocomotiveMenu<DieselLocomotive> {

  public static final int HEIGHT = 205;

  public DieselLocomotiveMenu(int id, Inventory inventory, DieselLocomotive locomotive) {
    super(RailcraftMenuTypes.DIESEL_LOCOMOTIVE.get(), id, inventory, locomotive, HEIGHT);

    this.addWidget(
        new FluidGaugeWidget(locomotive.getTankManager().get(0), 30, 23, 176, 0, 16, 47));
    this.addWidget(new GaugeWidget(
        locomotive.engine().getTemperatureGauge(), 17, 25, 176, 61, 6, 43));
  }

  @Override
  protected void addSlots(DieselLocomotive locomotive) {
    this.addSlot(new RailcraftSlot(locomotive, DieselLocomotive.SLOT_FUEL_INPUT, 152, 20,
        Slot.Section.INPUT)
        .setStackLimit(4));
    this.addSlot(new OutputSlot(locomotive, DieselLocomotive.SLOT_FUEL_PROCESSING, 152, 56,
        Slot.Section.RESULT));
    this.addSlot(new OutputSlot(locomotive, DieselLocomotive.SLOT_FUEL_OUTPUT, 116, 56,
        Slot.Section.RESULT));
  }
}
