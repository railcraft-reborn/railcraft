package mods.railcraft.world.entity.vehicle.locomotive;

import org.jspecify.annotations.Nullable;
import mods.railcraft.RailcraftConfig;
import mods.railcraft.api.carts.FluidTransferHandler;
import mods.railcraft.api.carts.RollingStock;
import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.sounds.RailcraftSoundEvents;
import mods.railcraft.tags.RailcraftTags;
import mods.railcraft.util.container.ContainerMapper;
import mods.railcraft.util.container.ContainerTools;
import mods.railcraft.util.fluids.FluidTools;
import mods.railcraft.util.fluids.FluidTools.ProcessType;
import mods.railcraft.world.entity.RailcraftEntityTypes;
import mods.railcraft.world.inventory.DieselLocomotiveMenu;
import mods.railcraft.world.item.RailcraftItems;
import mods.railcraft.world.item.TicketItem;
import mods.railcraft.world.level.material.StandardTank;
import mods.railcraft.world.level.material.TankManager;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class DieselLocomotive extends Locomotive implements WorldlyContainer, FluidTransferHandler {

  public static final int SLOT_FUEL_INPUT = 0;
  public static final int SLOT_FUEL_PROCESSING = 1;
  public static final int SLOT_FUEL_OUTPUT = 2;
  private static final int SLOT_TICKET = 3;
  private static final int[] SLOTS = ContainerTools.buildSlotArray(0, 3);

  private static final int TANK_CART_PULL_INTERVAL = 10;

  private static final EntityDataAccessor<Boolean> SMOKE =
      SynchedEntityData.defineId(DieselLocomotive.class, EntityDataSerializers.BOOLEAN);

  private final StandardTank fuelTank =
      StandardTank.ofBuckets(RailcraftConfig.SERVER.dieselLocomotiveTankCapacity.get())
          .filter(RailcraftTags.Fluids.DIESEL_LOCOMOTIVE_FUEL);
  private final TankManager tankManager = new TankManager(this.fuelTank);
  private final DieselEngine engine = new DieselEngine(this.fuelTank);

  private final ContainerMapper fuelContainers =
      ContainerMapper.make(this, SLOT_FUEL_INPUT, 3).ignoreItemChecks();
  private final Container ticketContainer =
      new ContainerMapper(this, SLOT_TICKET, 2).ignoreItemChecks();

  private int fluidProcessingTimer = 0;
  private FluidTools.ProcessState processState = FluidTools.ProcessState.RESET;

  public DieselLocomotive(EntityType<?> type, Level level) {
    super(type, level);
  }

  public DieselLocomotive(ItemStack itemStack, Level level, double x, double y, double z) {
    super(itemStack, RailcraftEntityTypes.DIESEL_LOCOMOTIVE.get(), level, x, y, z);
    this.loadFromItemStack(itemStack);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(SMOKE, false);
  }

  @Override
  protected DyeColor getDefaultPrimaryColor() {
    return DyeColor.RED;
  }

  @Override
  protected DyeColor getDefaultSecondaryColor() {
    return DyeColor.BLACK;
  }

  @Override
  public SoundEvent getWhistleSound() {
    return RailcraftSoundEvents.ELECTRIC_WHISTLE.get();
  }

  @Override
  public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
    return FluidTools.interactWithFluidHandler(player, hand, this.tankManager)
        ? InteractionResult.SUCCESS
        : super.interact(player, hand, location);
  }

  @Override
  protected void serverTick(ServerLevel level) {
    if (this.getMode() == Mode.SHUTDOWN) {
      this.engine.stop();
    } else if (!this.engine.start()) {
      this.setMode(Mode.SHUTDOWN);
    }
    this.engine.tick();
    if (!this.engine.isRunning() && this.getMode() != Mode.SHUTDOWN) {
      this.setMode(Mode.SHUTDOWN);
    }

    super.serverTick(level);

    this.setSmoking(this.engine.isRunning());

    if (++this.fluidProcessingTimer >= FluidTools.BUCKET_FILL_TIME) {
      this.fluidProcessingTimer = 0;
      this.processState = FluidTools.processContainer(this.fuelContainers,
          this.fuelTank, ProcessType.DRAIN_ONLY, this.processState);
    }

    if (this.tickCount % TANK_CART_PULL_INTERVAL == 0
        && this.fuelTank.getFluidAmount() < this.fuelTank.getCapacity() / 2) {
      this.pullFuelFromTrain();
    }
  }

  private void pullFuelFromTrain() {
    var rollingStock = RollingStock.getOrThrow(this);
    int amount = RailcraftConfig.SERVER.tankCartFluidTransferRate.get()
        * TANK_CART_PULL_INTERVAL;
    var current = this.fuelTank.getFluidStack();
    if (!current.isEmpty()) {
      this.fillFuel(rollingStock.pullFluid(current.copyWithAmount(amount)));
      return;
    }
    for (var holder : BuiltInRegistries.FLUID
        .getTagOrEmpty(RailcraftTags.Fluids.DIESEL_LOCOMOTIVE_FUEL)) {
      var fluid = holder.value();
      if (!fluid.isSource(fluid.defaultFluidState())) {
        continue;
      }
      var pulled = rollingStock.pullFluid(new FluidStack(fluid, amount));
      if (!pulled.isEmpty()) {
        this.fillFuel(pulled);
        return;
      }
    }
  }

  private void fillFuel(FluidStack fluid) {
    if (fluid.isEmpty()) {
      return;
    }
    try (var tx = Transaction.openRoot()) {
      this.fuelTank.insert(FluidResource.of(fluid), fluid.getAmount(), tx);
      tx.commit();
    }
  }

  @Override
  protected void clientTick(Level level) {
    super.clientTick(level);
    if (!this.isSmoking()) {
      return;
    }
    // The two exhaust stacks sit at the back of the engine, one on each side.
    // The renderer turns the model to the cart's yaw plus 180 degrees while on rails.
    double rads = Math.toRadians(this.getYRot() + 180.0F);
    double cos = Math.cos(rads);
    double sin = Math.sin(rads);
    double back = 0.55;
    double side = 0.30;
    double y = this.getY() + 1.35;
    level.addParticle(ParticleTypes.SMOKE,
        this.getX() + cos * back + sin * side, y, this.getZ() + sin * back - cos * side,
        0, 0.05, 0);
    level.addParticle(ParticleTypes.SMOKE,
        this.getX() + cos * back - sin * side, y, this.getZ() + sin * back + cos * side,
        0, 0.05, 0);
  }

  public boolean isSmoking() {
    return this.entityData.get(SMOKE);
  }

  private void setSmoking(boolean smoke) {
    this.entityData.set(SMOKE, smoke);
  }

  public DieselEngine engine() {
    return this.engine;
  }

  public TankManager getTankManager() {
    return this.tankManager;
  }

  @Override
  protected double getHorsepower() {
    return super.getHorsepower() * this.engine.getPowerCoefficient();
  }

  @Override
  protected int getIdleFuelUse() {
    // The engine burns its idle fuel by itself while running.
    return 0;
  }

  @Override
  protected int retrieveFuel() {
    return this.engine.burn(1) ? 1 : 0;
  }

  @Override
  public boolean needsFuel() {
    return this.fuelTank.getFluidAmount() < this.fuelTank.getCapacity() / 2;
  }

  @Override
  protected Item getDropItem() {
    return RailcraftItems.DIESEL_LOCOMOTIVE.get();
  }

  @Override
  public float getOptimalDistance(RollingStock cart) {
    return 0.92F;
  }

  @Override
  protected Container ticketContainer() {
    return this.ticketContainer;
  }

  @Override
  public int getContainerSize() {
    return 5;
  }

  @Override
  public int[] getSlotsForFace(Direction side) {
    return SLOTS;
  }

  @Override
  public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
    return this.canPlaceItem(slot, stack);
  }

  @Override
  public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
    return slot == SLOT_FUEL_OUTPUT;
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    return switch (slot) {
      case SLOT_FUEL_INPUT -> isFuelContainer(stack);
      case SLOT_TICKET -> TicketItem.FILTER.test(stack);
      default -> false;
    };
  }

  public static boolean isFuelContainer(ItemStack stack) {
    var cap = ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);
    if (cap == null) {
      return false;
    }
    for (int i = 0; i < cap.size(); i++) {
      if (cap.getAmountAsLong(i) > 0
          && cap.getResource(i).is(RailcraftTags.Fluids.DIESEL_LOCOMOTIVE_FUEL)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isFuel(FluidStack fluid) {
    return fluid.is(RailcraftTags.Fluids.DIESEL_LOCOMOTIVE_FUEL);
  }

  @Override
  public boolean canPassFluidRequests(FluidStack fluid) {
    return isFuel(fluid);
  }

  @Override
  public boolean canAcceptPushedFluid(RollingStock requester, FluidStack fluid) {
    return isFuel(fluid);
  }

  @Override
  public boolean canProvidePulledFluid(RollingStock requester, FluidStack fluid) {
    return false;
  }

  @Override
  public void setFilling(boolean filling) {}

  @Override
  protected AbstractContainerMenu createMenu(int id, Inventory playerInventory) {
    return new DieselLocomotiveMenu(id, playerInventory, this);
  }

  @Override
  protected void addAdditionalSaveData(ValueOutput valueOutput) {
    super.addAdditionalSaveData(valueOutput);
    valueOutput.putChild(CompoundTagKeys.TANK_MANAGER, this.tankManager);
    valueOutput.putChild(CompoundTagKeys.ENGINE, this.engine);
    valueOutput.store(CompoundTagKeys.PROCESS_STATE, FluidTools.ProcessState.CODEC,
        this.processState);
  }

  @Override
  protected void readAdditionalSaveData(ValueInput valueInput) {
    super.readAdditionalSaveData(valueInput);
    valueInput.readChild(CompoundTagKeys.TANK_MANAGER, this.tankManager);
    valueInput.readChild(CompoundTagKeys.ENGINE, this.engine);
    this.processState = valueInput.read(CompoundTagKeys.PROCESS_STATE,
        FluidTools.ProcessState.CODEC).orElse(FluidTools.ProcessState.RESET);
  }
}
