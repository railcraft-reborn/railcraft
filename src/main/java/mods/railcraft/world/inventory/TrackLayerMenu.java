package mods.railcraft.world.inventory;

import mods.railcraft.world.entity.vehicle.TrackLayer;
import mods.railcraft.world.inventory.slot.SlotLinked;
import mods.railcraft.world.inventory.slot.SlotTrackFilter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class TrackLayerMenu extends RailcraftMenu {

  private final TrackLayer trackLayer;

  public TrackLayerMenu(int id, Inventory inventory, TrackLayer trackLayer) {
    super(RailcraftMenuTypes.TRACK_LAYER.get(), id, inventory.player, trackLayer::stillValid);
    this.trackLayer = trackLayer;

    var track = new SlotTrackFilter(trackLayer.getPattern(), 0, 49, 43, Slot.Section.CONTAINER);
    this.addSlot(track);
    this.addSlot(new SlotLinked(trackLayer, 0, 130, 43, Slot.Section.CONTAINER, track));

    this.addInventorySlots(inventory);
  }

  public TrackLayer getTrackLayer() {
    return trackLayer;
  }
}
