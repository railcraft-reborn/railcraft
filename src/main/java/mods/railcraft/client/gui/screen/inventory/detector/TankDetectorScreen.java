package mods.railcraft.client.gui.screen.inventory.detector;

import mods.railcraft.Translations;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.client.gui.screen.IngameWindowScreen;
import mods.railcraft.client.gui.screen.inventory.RailcraftMenuScreen;
import mods.railcraft.client.gui.widget.button.ButtonTexture;
import mods.railcraft.client.gui.widget.button.MultiButton;
import mods.railcraft.network.to_server.SetTankDetectorMessage;
import mods.railcraft.world.inventory.detector.TankDetectorMenu;
import mods.railcraft.world.level.block.entity.detector.TankDetectorBlockEntity;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class TankDetectorScreen extends RailcraftMenuScreen<TankDetectorMenu> {

  private static final Identifier BACKGROUND_TEXTURE =
      RailcraftConstants.id("textures/gui/container/tank_detector.png");
  private static final int REFRESH_INTERVAL_TICKS = SharedConstants.TICKS_PER_SECOND;
  private final TankDetectorBlockEntity tankDetectorBlockEntity;
  private MultiButton<TankDetectorBlockEntity.Mode> mode;
  private int refreshTimer;

  public TankDetectorScreen(TankDetectorMenu menu, Inventory inventory, Component title) {
    super(menu, inventory, title, 140);
    this.inventoryLabelY = this.imageHeight - 94;
    this.tankDetectorBlockEntity = this.menu.getTankDetectorBlockEntity();
  }

  @Override
  public Identifier getWidgetsTexture() {
    return BACKGROUND_TEXTURE;
  }

  @Override
  public void init() {
    super.init();
    int centreX = (this.width - this.getImageWidth()) / 2;
    int centreY = (this.height - this.getImageHeight()) / 2;

    this.addRenderableWidget(
        this.mode = MultiButton
            .builder(ButtonTexture.LARGE_BUTTON, this.tankDetectorBlockEntity.getMode())
            .bounds(centreX + 95, centreY + 22, 60, 16)
            .stateCallback(this::setMode)
            .build());
  }

  private void setMode(TankDetectorBlockEntity.Mode mode) {
    if (mode != this.tankDetectorBlockEntity.getMode()) {
      this.tankDetectorBlockEntity.setMode(mode);
      ClientPacketDistributor.sendToServer(
          new SetTankDetectorMessage(this.tankDetectorBlockEntity.getBlockPos(), mode));
    }
  }

  @Override
  public void containerTick() {
    super.containerTick();
    if (this.refreshTimer++ >= REFRESH_INTERVAL_TICKS) {
      this.mode.setState(this.tankDetectorBlockEntity.getMode());
    }
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
    super.extractLabels(graphics, xm, ym);
    graphics.text(this.font, Component.translatable(Translations.Screen.FILTER), 50,
        29, IngameWindowScreen.TEXT_COLOR, false);
  }
}
