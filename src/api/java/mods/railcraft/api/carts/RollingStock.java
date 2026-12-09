package mods.railcraft.api.carts;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import mods.railcraft.api.container.manipulator.ContainerManipulator;
import mods.railcraft.api.container.manipulator.SlotAccessor;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.api.track.TrackUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Main capability for all things minecart/locomotive related.
 *
 * @author Sm0keySa1m0n
 */
public interface RollingStock {

  /**
   * The default max distance between linked rolling stock, divided by 2.
   */
  float MAX_LINK_DISTANCE = 1.25F;
  /**
   * The default distance between linked rolling stock, divided by 2.
   */
  float OPTIMAL_LINK_DISTANCE = 0.78F;
  /**
   * The fastest speed rolling stock can go before they are considered high speed.
   */
  float HIGH_SPEED_THRESHOLD = 0.499F;
  /**
   * The fastest speed rolling stock can go before they explode.
   */
  float EXPLOSION_SPEED_THRESHOLD = 0.5F;

  int MAX_BLOCKING_ITEM_SLOTS = 8;
  int MAX_BLOCKING_TANK_CAPACITY = 8 * FluidType.BUCKET_VOLUME;

  EntityCapability<RollingStock, Void> CAPABILITY =
      EntityCapability.createVoid(RailcraftConstants.id("rolling_stock"), RollingStock.class);

  static RollingStock getOrThrow(AbstractMinecart minecart) {
    return Optional.ofNullable(minecart.getCapability(CAPABILITY))
        .orElseThrow(() -> new IllegalStateException("RollingStock missing on " + minecart));
  }

  /**
   * Called upon minecart tick.
   *
   * @apiNote Called by Railcraft.
   */
  @ApiStatus.Internal
  void tick();

  /**
   * Called upon minecart removal.
   *
   * @param reason - the reason
   * @apiNote Called by Railcraft.
   */
  @ApiStatus.Internal
  void removed(Entity.RemovalReason reason);

  boolean hasLink(Side side);

  default boolean isLinked() {
    return this.hasLink(Side.FRONT) || this.hasLink(Side.BACK);
  }

  /**
   * @return if this {@link RollingStock} is at the front of the train.
   */
  default boolean isFront() {
    return !this.hasLink(Side.FRONT);
  }

  /**
   * @return if this {@link RollingStock} is at the back of the train.
   */
  default boolean isBack() {
    return !this.hasLink(Side.BACK);
  }

  /**
   * @return if this {@link RollingStock} is at the front or back of the train.
   */
  default boolean isEnd() {
    return this.isFront() || this.isBack();
  }

  /**
   * Retrieves the {@link RollingStock} linked to the specified {@link Side}.
   *
   * @param side - the {@link Side} to retrieve
   * @return the linked {@link RollingStock} or {@link Optional#empty()} if no link exists.
   */
  Optional<RollingStock> linkAt(Side side);

  default Optional<RollingStock> frontLink() {
    return this.linkAt(Side.FRONT);
  }

  default Optional<RollingStock> backLink() {
    return this.linkAt(Side.BACK);
  }

  /**
   * Retrieves the {@link Side} on which the specified {@link RollingStock} is linked.
   *
   * @param rollingStock - the {@link RollingStock} to check for
   * @return the {@link Side} on which it's linked or {@link Optional#empty()} if no link exists.
   */
  Optional<Side> sideOf(RollingStock rollingStock);

  default boolean isLinkedWith(RollingStock minecart) {
    return this.sideOf(minecart).isPresent();
  }

  default Optional<Side> disabledSide() {
    return this.entity() instanceof Linkable handler
        ? handler.disabledSide()
        : Optional.empty();
  }

  /**
   * Link with the specified {@link RollingStock}.
   *
   * @param rollingStock - the {@code RollingStock} to link
   * @return {@code true} if linking was successful, {@code false} otherwise
   */
  boolean link(RollingStock rollingStock);

  /**
   * Called when a link is completed.
   *
   * @param rollingStock - the {@code RollingStock} to link
   * @apiNote To be called by implementations of {@link RollingStock}
   */
  @ApiStatus.Internal
  void completeLink(RollingStock rollingStock, Side side);

  /**
   * Determine whether the specified {@link RollingStock} can be linked with.
   *
   * @param rollingStock - the {@link RollingStock} being linked
   * @return {@code true} if it can, {@code false} otherwise
   * @apiNote To be called by implementations of {@link RollingStock}
   */
  @ApiStatus.Internal
  default boolean isLinkableWith(RollingStock rollingStock) {
    if (this.disabledSide().map(Side::opposite).map(this::hasLink).orElse(false)) {
      return false;
    }
    if (this.entity() instanceof Linkable handler
        && !handler.isLinkableWith(rollingStock)) {
      return false;
    }
    return true;
  }

  /**
   * Called when a link is removed.
   *
   * @param side - the link side to be removed
   * @apiNote To be called by implementations of {@link RollingStock}
   */
  @ApiStatus.Internal
  void removeLink(Side side);

  default void unlinkAll() {
    Stream.of(Side.values()).forEach(this::unlink);
  }

  default boolean unlink(RollingStock minecart) {
    return this.sideOf(minecart).map(this::unlink).orElse(false);
  }

  boolean unlink(Side Link);

  /**
   * Traverses all {@link RollingStock} on the specified {@link Side} and swaps their front and back
   * links.
   *
   * @apiNote To be called by implementations of {@link RollingStock}.
   */
  @ApiStatus.Internal
  boolean swapLinks(Side side);

  default Stream<RollingStock> traverseTrain(Side side) {
    Spliterator<RollingStock> spliterator =
        new Spliterators.AbstractSpliterator<>(Long.MAX_VALUE,
            Spliterator.ORDERED | Spliterator.IMMUTABLE) {
      private final Set<RollingStock> visited =
          Collections.newSetFromMap(new IdentityHashMap<>());
      @Nullable
      private RollingStock current = RollingStock.this;

      {
        this.visited.add(RollingStock.this);
      }

      @Override
      public boolean tryAdvance(Consumer<? super RollingStock> action) {
        Objects.requireNonNull(action);

        if (this.current == null) {
          return false;
        }

        this.current = this.current.linkAt(side).orElse(null);
        // Stop on corrupted (cyclic) links instead of looping forever.
        if (this.current == null || !this.visited.add(this.current)) {
          this.current = null;
          return false;
        }

        action.accept(this.current);

        return true;
      }
    };
    return StreamSupport.stream(spliterator, false);
  }

  default Stream<RollingStock> traverseTrainWithSelf(Side side) {
    return Stream.concat(Stream.of(this), this.traverseTrain(side));
  }

  @Nullable
  Train train();

  default boolean isSameTrainAs(RollingStock rollingStock) {
    Objects.requireNonNull(rollingStock, "rollingStock cannot be null.");
    return this.train() == rollingStock.train();
  }

  /**
   * Pushes an {@link ItemStack} through a train.
   *
   * @param itemStack - the {@link ItemStack} to be pushed
   * @return the remaining {@link ItemStack}, or {@link ItemStack#EMPTY} if all items were pushed
   * @see ItemTransferHandler
   */
  default ItemStack pushItem(ItemStack itemStack) {
    for (var side : Side.values()) {
      Iterable<RollingStock> targets =
          () -> this.traverseTrain(side).iterator();
      for (var target : targets) {
        var cart = target.entity();
        var adaptor =
            Optional.ofNullable(cart.getCapability(Capabilities.Item.ENTITY, null))
                .map(ContainerManipulator::of)
                .orElse(null);
        if (adaptor != null && this.canAcceptPushedItem(cart, itemStack)) {
          itemStack = adaptor.insert(itemStack);
        }

        if (itemStack.isEmpty() || blocksItemRequests(cart, itemStack)) {
          break;
        }
      }

      if (itemStack.isEmpty()) {
        return ItemStack.EMPTY;
      }
    }

    return itemStack;
  }

  private boolean canAcceptPushedItem(AbstractMinecart cart, ItemStack stack) {
    return !(cart instanceof ItemTransferHandler handler)
        || handler.canAcceptPushedItem(this, stack);
  }

  /**
   * Pulls an {@link ItemStack} from a train.
   *
   * @param filter - a {@link Predicate} to filter the pulled item
   * @return the resulting {@link ItemStack} or {@link ItemStack#EMPTY} if not found
   * @see ItemTransferHandler
   */
  default ItemStack pullItem(Predicate<ItemStack> filter) {
    for (var side : Side.values()) {
      Iterable<RollingStock> targets = () -> this.traverseTrain(side).iterator();
      RollingStock resultProvider = null;
      SlotAccessor result = null;
      for (var target : targets) {
        var cart = target.entity();
        var slot = Optional.ofNullable(cart.getCapability(Capabilities.Item.ENTITY))
            .map(ContainerManipulator::of)
            .flatMap(manipulator -> manipulator.findFirstExtractable(
                filter.and(stack -> this.canProvidePulledItem(cart, stack))))
            .orElse(null);
        if (slot != null) {
          resultProvider = target;
          result = slot;
        }
      }

      if (result == null) {
        continue;
      }

      for (var target : targets) {
        if (target == resultProvider) {
          break;
        }
        if (blocksItemRequests(target.entity(), result.item())) {
          result = null;
          break;
        }
      }

      if (result != null) {
        return result.extract();
      }
    }

    return ItemStack.EMPTY;
  }

  private boolean canProvidePulledItem(AbstractMinecart cart, ItemStack stack) {
    return !(cart instanceof ItemTransferHandler handler)
        || handler.canProvidePulledItem(this, stack);
  }

  /**
   * Pushes an {@link ItemStack} through the train and drops any remaining items.
   *
   * @param itemStack - the {@link ItemStack} to be pushed
   */
  default void offerOrDropItem(ItemStack itemStack) {
    var remainder = this.pushItem(itemStack);
    if (!remainder.isEmpty()) {
      Containers.dropItemStack(this.level(),
          this.entity().getX(), this.entity().getY(), this.entity().getZ(),
          remainder);
    }
  }

  /**
   * Pushes the specified {@link FluidStack} through the train.
   *
   * @param fluidStack - the {@link FluidStack} to be pushed
   * @return the remaining {@link FluidStack}, or {@link FluidStack#EMPTY} if all fluid was pushed
   * @see FluidTransferHandler
   */
  default FluidStack pushFluid(FluidStack fluidStack) {
    var remainder = fluidStack.copy();
    for (var side : Side.values()) {
      Iterable<RollingStock> targets = () -> this.traverseTrain(side).iterator();
      for (var target : targets) {
        var cart = target.entity();
        if (this.canAcceptPushedFluid(cart, remainder)) {
          var fluidHandler = cart.getCapability(Capabilities.Fluid.ENTITY, null);
          if (fluidHandler != null) {
            try (var tx = Transaction.openRoot()) {
              var filled = fluidHandler.insert(FluidResource.of(remainder), remainder.getAmount(), tx);
              remainder.setAmount(remainder.getAmount() - filled);
              tx.commit();
            }
          }
        }
        if (remainder.isEmpty() || blocksFluidRequests(cart, remainder)) {
          break;
        }
      }

      if (remainder.isEmpty()) {
        return FluidStack.EMPTY;
      }
    }

    return remainder;
  }

  private boolean canAcceptPushedFluid(AbstractMinecart cart, FluidStack fluid) {
    return !(cart instanceof FluidTransferHandler handler)
        || handler.canAcceptPushedFluid(this, fluid);
  }

  /**
   * Pulls a {@link FluidStack} from a train.
   *
   * @param fluidStack - the {@link FluidStack} to pull
   * @return the resulting {@link FluidStack} or {@link FluidStack#EMPTY} if not found
   * @see FluidTransferHandler
   */
  default FluidStack pullFluid(FluidStack fluidStack) {
    if (fluidStack.isEmpty()) {
      return FluidStack.EMPTY;
    }

    for (var side : Side.values()) {
      Iterable<RollingStock> targets = () -> this.traverseTrain(side).iterator();
      for (var target : targets) {
        var cart = target.entity();
        if (this.canProvidePulledFluid(cart, fluidStack)) {
          var fluidHandler = cart.getCapability(Capabilities.Fluid.ENTITY, null);
          if (fluidHandler != null) {
            try (var tx = Transaction.openRoot()) {
              var extracted = fluidHandler.extract(FluidResource.of(fluidStack), fluidStack.getAmount(), tx);
              if (extracted != 0) {
                tx.commit();
                return new FluidStack(fluidStack.getFluid(), extracted);
              }
            }
          }
        }

        if (blocksFluidRequests(cart, fluidStack)) {
          break;
        }
      }
    }

    return FluidStack.EMPTY;
  }

  private boolean canProvidePulledFluid(AbstractMinecart cart, FluidStack fluid) {
    return !(cart instanceof FluidTransferHandler handler)
        || handler.canProvidePulledFluid(this, fluid);
  }

  default boolean isAutoLinkEnabled() {
    return Stream.of(Side.values()).anyMatch(this::isAutoLinkEnabled);
  }

  boolean isAutoLinkEnabled(Side link);

  boolean setAutoLinkEnabled(Side link, boolean enabled);

  default boolean setAutoLinkEnabled(boolean enabled) {
    var result = false;
    for (var link : Side.values()) {
      result |= this.setAutoLinkEnabled(link, enabled);
    }
    return result;
  }

  default boolean tryAutoLink(RollingStock cart2) {
    return (this.isAutoLinkEnabled() || cart2.isAutoLinkEnabled()) && this.link(cart2);
  }

  default boolean canCartBeAdjustedBy(RollingStock cart2) {
    if (this == cart2) {
      return false;
    }
    if (this.entity() instanceof Linkable handler && !handler.canBeAdjusted(cart2)) {
      return false;
    }
    return !TrackUtil.isCartLocked(this.entity());
  }

  boolean isLaunched();

  void launch();

  int getElevatorRemainingTicks();

  default boolean isOnElevator() {
    return this.getElevatorRemainingTicks() > 0;
  }

  void setElevatorRemainingTicks(int elevatorRemainingTicks);

  boolean isMountable();

  void setPreventMountRemainingTicks(int preventMountRemainingTicks);

  boolean isDerailed();

  void setDerailedRemainingTicks(int derailedRemainingTicks);

  void primeExplosion();

  boolean isHighSpeed();

  void checkHighSpeed(BlockPos blockPos);

  Optional<NameAndId> owner();

  AbstractMinecart entity();

  default Level level() {
    return this.entity().level();
  }

  private static boolean blocksItemRequests(AbstractMinecart cart, ItemStack stack) {
    return cart instanceof ItemTransferHandler handler
        ? !handler.canPassItemRequests(stack)
        : Optional.ofNullable(cart.getCapability(Capabilities.Item.ENTITY))
            .map(ResourceHandler::size)
            .orElse(0) < MAX_BLOCKING_ITEM_SLOTS;
  }

  private static boolean blocksFluidRequests(AbstractMinecart cart, FluidStack fluid) {
    return cart instanceof FluidTransferHandler fluidMinecart
        ? !fluidMinecart.canPassFluidRequests(fluid)
        : Optional.ofNullable(cart.getCapability(Capabilities.Fluid.ENTITY, null))
            .map(fluidHandler -> !hasMatchingTank(fluidHandler, fluid))
            .orElse(true);
  }

  private static boolean hasMatchingTank(ResourceHandler<FluidResource> handler, FluidStack fluid) {
    for (int i = 0; i < handler.size(); i++) {
      if (handler.getCapacityAsInt(i, FluidResource.EMPTY) >= MAX_BLOCKING_TANK_CAPACITY) {
        var tankFluid = FluidUtil.getStack(handler, i);
        if (tankFluid.isEmpty() || FluidStack.isSameFluidSameComponents(tankFluid, fluid)) {
          return true;
        }
      }
    }
    return false;
  }
}
