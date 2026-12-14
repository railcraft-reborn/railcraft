package mods.railcraft.world.entity.vehicle.locomotive;

import java.util.List;
import mods.railcraft.RailcraftConfig;
import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.gui.widget.Gauge;
import mods.railcraft.world.level.material.StandardTank;
import mods.railcraft.world.level.material.steam.SteamConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * The engine of a {@link DieselLocomotive}. It burns fuel from a tank, idles while the locomotive
 * is not shut down and has a temperature that affects the power it delivers.
 */
public class DieselEngine implements ValueIOSerializable {

  public static final float TARGET_TEMPERATURE = 105.0F;
  public static final float MAX_TEMPERATURE = 200.0F;

  private static final int TICKS_PER_IDLE_CYCLE = 40;
  private static final int IDLE_FUEL_PER_CYCLE = 1;
  private static final int STARTUP_FUEL = 10;
  private static final float IDLE_HEAT = 0.5F;

  private final StandardTank tank;
  private final Gauge temperatureGauge = new TemperatureGauge();

  private boolean running;
  private float temperature = SteamConstants.COLD_TEMP;
  private int idleCycle;
  private float pendingFuel;

  public DieselEngine(StandardTank tank) {
    this.tank = tank;
  }

  public void tick() {
    if (this.running) {
      if (++this.idleCycle >= TICKS_PER_IDLE_CYCLE) {
        this.idleCycle = 0;
        if (!this.consume(IDLE_FUEL_PER_CYCLE)) {
          this.stop();
          return;
        }
      }
      this.heat(IDLE_HEAT);
    } else {
      this.cool();
    }
  }

  /**
   * Starts the engine, consuming the fuel needed to crank it.
   *
   * @return {@code true} if the engine is running
   */
  public boolean start() {
    if (this.running) {
      return true;
    }
    if (this.tank.getFluidAmount() < STARTUP_FUEL || !this.consume(STARTUP_FUEL)) {
      return false;
    }
    this.running = true;
    this.idleCycle = 0;
    return true;
  }

  public void stop() {
    this.running = false;
  }

  public boolean isRunning() {
    return this.running;
  }

  /**
   * Burns fuel to move the locomotive.
   *
   * @param units - the units of locomotive fuel requested
   * @return {@code true} if the fuel was available and burnt
   */
  public boolean burn(int units) {
    if (!this.running || !this.consume(units)) {
      return false;
    }
    this.heat(units);
    return true;
  }

  private boolean consume(int units) {
    if (this.tank.isEmpty()) {
      return false;
    }
    this.pendingFuel += units * RailcraftConfig.SERVER.dieselLocomotiveFuelConsumption.get();
    int amount = Mth.floor(this.pendingFuel);
    if (amount > 0) {
      this.pendingFuel -= amount;
      try (var tx = Transaction.openRoot()) {
        this.tank.internalExtract(this.tank.getResource(0), amount, tx);
        tx.commit();
      }
    }
    return true;
  }

  private void heat(float amount) {
    float percentCold = (TARGET_TEMPERATURE - this.temperature) / TARGET_TEMPERATURE;
    this.setTemperature(this.temperature + percentCold * amount * 0.05F);
  }

  private void cool() {
    if (this.temperature <= SteamConstants.COLD_TEMP) {
      return;
    }
    float step = SteamConstants.HEAT_STEP * 0.1F;
    this.setTemperature(this.temperature - step - (this.temperature / MAX_TEMPERATURE) * step * 3);
  }

  public float getTemperature() {
    return this.temperature;
  }

  public void setTemperature(float temperature) {
    this.temperature = Math.clamp(temperature, SteamConstants.COLD_TEMP, MAX_TEMPERATURE);
  }

  /**
   * The share of power delivered at the current temperature: about half when cold, slightly
   * more than full power at the target temperature.
   */
  public double getPowerCoefficient() {
    double delta = (this.temperature - TARGET_TEMPERATURE) / 100.0;
    return 1.1 / Math.exp(delta * delta);
  }

  public Gauge getTemperatureGauge() {
    return this.temperatureGauge;
  }

  @Override
  public void serialize(ValueOutput valueOutput) {
    valueOutput.putBoolean(CompoundTagKeys.RUNNING, this.running);
    valueOutput.putFloat(CompoundTagKeys.TEMPERATURE, this.temperature);
  }

  @Override
  public void deserialize(ValueInput valueInput) {
    this.running = valueInput.getBooleanOr(CompoundTagKeys.RUNNING, false);
    this.setTemperature(valueInput.getFloatOr(CompoundTagKeys.TEMPERATURE,
        SteamConstants.COLD_TEMP));
  }

  private class TemperatureGauge implements Gauge {

    private List<Component> tooltip = List.of();

    @Override
    public void refresh() {
      this.tooltip = List.of(
          Component.literal(String.format("%.0f°C", DieselEngine.this.getTemperature())));
    }

    @Override
    public List<Component> getTooltip() {
      return this.tooltip;
    }

    @Override
    public float getMeasurement() {
      return (DieselEngine.this.getTemperature() - SteamConstants.COLD_TEMP)
          / (MAX_TEMPERATURE - SteamConstants.COLD_TEMP);
    }

    @Override
    public float getServerValue() {
      return DieselEngine.this.getTemperature();
    }

    @Override
    public float getClientValue() {
      return DieselEngine.this.getTemperature();
    }

    @Override
    public void setClientValue(float value) {
      DieselEngine.this.setTemperature(value);
    }
  }
}
