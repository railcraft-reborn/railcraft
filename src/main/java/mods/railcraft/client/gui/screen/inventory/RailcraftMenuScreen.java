package mods.railcraft.client.gui.screen.inventory;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import com.mojang.blaze3d.platform.InputConstants;
import mods.railcraft.world.inventory.RailcraftMenu;
import mods.railcraft.world.inventory.slot.RailcraftSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public abstract class RailcraftMenuScreen<T extends RailcraftMenu>
    extends AbstractContainerScreen<T> {

  private final List<WidgetRenderer<?>> widgetRenderers = new ArrayList<>();

  protected final Inventory inventory;

  protected void registerWidgetRenderer(WidgetRenderer<?> renderer) {
    this.widgetRenderers.add(renderer);
  }

  protected RailcraftMenuScreen(T menu, Inventory inventory, Component title) {
    super(menu, inventory, title);
    this.inventory = inventory;
  }

  protected RailcraftMenuScreen(T menu, Inventory inventory, Component title, int imageWidth,
      int imageHeight) {
    super(menu, inventory, title, imageWidth, imageHeight);
    this.inventory = inventory;
  }

  protected RailcraftMenuScreen(T menu, Inventory inventory, Component title, int imageHeight) {
    this(menu, inventory, title, 176, imageHeight);
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor graphics) {
    super.extractRenderState(graphics);
    int mouseX = graphics.mouseX();
    int mouseY = graphics.mouseY();
    var left = this.leftPos;
    var top = this.topPos;

    if (this.menu.getCarried().isEmpty()) {
      for (var renderer : this.widgetRenderers) {
        if (!renderer.widget.hidden) {
          var tooltip = renderer.getTooltip();
          if (!tooltip.isEmpty() && renderer.isMouseOver(mouseX - left, mouseY - top)) {
            graphics.tooltip(
                this.font,
                tooltip,
                mouseX,
                mouseY,
                DefaultTooltipPositioner.INSTANCE,
                null,
                0);
          }
        }
      }
    }
  }

  @Override
  protected void updateSlotWidgets() {
    var widgets = new ArrayList<SlotWidget>();
    for (var slot : this.menu.slots) {
      widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos,
          SlotWidget.defaultTooltipWithCustomEmpty(this.minecraft, this::getEmptySlotTooltip)));
    }
    this.setSlotWidgets(widgets);
  }

  /**
   * Returns the tooltip shown when hovering the given slot while it is empty.
   */
  @Nullable
  protected Tooltip getEmptySlotTooltip(Slot slot) {
    return null;
  }

  public abstract Identifier getWidgetsTexture();

  @Override
  public void extractBackground(GuiGraphicsExtractor graphics) {
    super.extractBackground(graphics);
    int x = (this.width - this.getImageWidth()) / 2;
    int y = (this.height - this.getImageHeight()) / 2;

    graphics.blit(GuiPipeline.TEXTURED, getWidgetsTexture(), x, y, 0, 0, this.getImageWidth(),
        this.getImageHeight(), 256, 256);

    int relativeMouseX = graphics.mouseX() - this.leftPos;
    int relativeMouseY = graphics.mouseY() - this.topPos;

    for (var renderer : this.widgetRenderers) {
      if (!renderer.widget.hidden) {
        renderer.render(getWidgetsTexture(), graphics, x, y, relativeMouseX, relativeMouseY);
      }
    }
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
    double relativeMouseX = event.x()- this.leftPos;
    double relativeMouseY = event.y() - this.topPos;

    if (this.widgetRenderers.stream()
        .filter(element -> !element.widget.hidden)
        .filter(element -> element.isMouseOver(relativeMouseX, relativeMouseY))
        .anyMatch(element -> element.mouseClicked(relativeMouseX, relativeMouseY, event.button()))) {
      return true;
    }

    return super.mouseClicked(event, doubleClick);
  }

  @Override
  public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
    var slotWidget = this.getHoveredSlot();
    if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && slotWidget != null
        && slotWidget.slot() instanceof RailcraftSlot railcraftSlot && railcraftSlot.isPhantom())
      return true;
    return super.mouseDragged(event, deltaX, deltaY);
  }
}
