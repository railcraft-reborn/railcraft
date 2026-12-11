package mods.railcraft.world.level.block.entity.detector;

import java.util.List;
import org.jspecify.annotations.Nullable;
import mods.railcraft.Translations;
import mods.railcraft.api.container.manipulator.ContainerManipulator;
import mods.railcraft.api.container.manipulator.SlotAccessor;
import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.api.util.EnumUtil;
import mods.railcraft.util.container.StackFilter;
import mods.railcraft.world.inventory.detector.ItemDetectorMenu;
import mods.railcraft.world.level.block.entity.RailcraftBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

public class ItemDetectorBlockEntity extends FilterDetectorBlockEntity {

  private PrimaryMode primaryMode = PrimaryMode.ANYTHING;
  private FilterMode filterMode = FilterMode.AT_LEAST;

  public ItemDetectorBlockEntity(BlockPos blockPos, BlockState blockState) {
    super(RailcraftBlockEntityTypes.ITEM_DETECTOR.get(), blockPos, blockState, 9);
  }

  @Override
  protected int testCarts(List<AbstractMinecart> minecarts) {
    for (var cart : minecarts) {
      var itemHandler = cart.getCapability(Capabilities.Item.ENTITY);
      if (itemHandler != null) {
        var containerManipulator = ContainerManipulator.of(itemHandler);
        if (itemHandler.size() > 0) {
          switch (primaryMode) {
            case ANYTHING:
              return Redstone.SIGNAL_MAX;
            case EMPTY:
              if (containerManipulator.hasNoItems())
                return Redstone.SIGNAL_MAX;
              continue;
            case FULL:
              if (containerManipulator.isFull())
                return Redstone.SIGNAL_MAX;
              continue;
            case FILTERED:
              if (matchesFilter(containerManipulator))
                return Redstone.SIGNAL_MAX;
              continue;
            case NOT_EMPTY:
              if (containerManipulator.hasItems())
                return Redstone.SIGNAL_MAX;
              continue;
            case ANALOG:
              return containerManipulator.getRedstoneSignal();
          }
        }

      }
    }
    return Redstone.SIGNAL_NONE;
  }

  private boolean matchesFilter(ContainerManipulator<SlotAccessor> containerManipulator) {
    for (int i = 0; i < this.invFilters.getContainerSize(); i++) {
      var filter = this.invFilters.getItem(i);
      if (filter.isEmpty())
        continue;
      var stackFilter = StackFilter.anyMatch(filter);
      int amountFilter = stream()
          .filter(x -> x.matches(stackFilter))
          .map(x -> x.item().getCount())
          .reduce(Integer::sum)
          .orElse(0);
      int amountCart = containerManipulator.countItems(stackFilter);
      switch (filterMode) {
        case EXACTLY:
          if (amountCart != amountFilter)
            return false;
          break;
        case AT_LEAST:
          if (amountCart < amountFilter)
            return false;
          break;
        case AT_MOST:
          if (amountCart > amountFilter)
            return false;
          break;
        case GREATER_THAN:
          if (amountCart <= amountFilter)
            return false;
          break;
        case LESS_THAN:
          if (amountCart >= amountFilter)
            return false;
          break;
      }
    }
    return true;
  }

  @Override
  protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    this.primaryMode = input.read(CompoundTagKeys.PRIMARY_MODE, PrimaryMode.CODEC)
        .orElse(PrimaryMode.ANYTHING);
    this.filterMode = input.read(CompoundTagKeys.FILTER_MODE, FilterMode.CODEC)
        .orElse(FilterMode.AT_LEAST);
  }

  @Override
  protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.store(CompoundTagKeys.PRIMARY_MODE, PrimaryMode.CODEC, this.primaryMode);
    output.store(CompoundTagKeys.FILTER_MODE, FilterMode.CODEC, this.filterMode);
  }

  @Override
  public void writeToBuf(RegistryFriendlyByteBuf out) {
    super.writeToBuf(out);
    PrimaryMode.STREAM_CODEC.encode(out, this.primaryMode);
    FilterMode.STREAM_CODEC.encode(out, this.filterMode);
  }

  @Override
  public void readFromBuf(RegistryFriendlyByteBuf in) {
    super.readFromBuf(in);
    this.primaryMode = PrimaryMode.STREAM_CODEC.decode(in);
    this.filterMode = FilterMode.STREAM_CODEC.decode(in);
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
    return new ItemDetectorMenu(id, inventory, this);
  }

  public PrimaryMode getPrimaryMode() {
    return this.primaryMode;
  }

  public FilterMode getFilterMode() {
    return this.filterMode;
  }

  public void setPrimaryMode(PrimaryMode value) {
    this.primaryMode = value;
  }

  public void setFilterMode(FilterMode value) {
    this.filterMode = value;
  }

  public enum PrimaryMode implements StringRepresentable {

    EMPTY("empty"),
    FULL("full"),
    ANYTHING("anything"),
    FILTERED("filtered"),
    NOT_EMPTY("not_empty"),
    ANALOG("analog");

    private static final StringRepresentable.EnumCodec<PrimaryMode> CODEC =
        StringRepresentable.fromEnum(PrimaryMode::values);
    public static final StreamCodec<FriendlyByteBuf, PrimaryMode> STREAM_CODEC =
        NeoForgeStreamCodecs.enumCodec(PrimaryMode.class);

    private final String name;

    PrimaryMode(String name) {
      this.name = name;
    }

    public PrimaryMode next() {
      return EnumUtil.next(this, values());
    }

    public PrimaryMode previous() {
      return EnumUtil.previous(this, values());
    }

    public Component getName() {
      return Component.translatable(
          Translations.makeKey("screen", "item_detector.primary_mode." + this.name));
    }

    @Override
    public String getSerializedName() {
      return this.name;
    }
  }

  public enum FilterMode implements StringRepresentable {
    AT_LEAST("at_least"),
    AT_MOST("at_most"),
    EXACTLY("exactly"),
    LESS_THAN("less_than"),
    GREATER_THAN("greater_than");

    private static final StringRepresentable.EnumCodec<FilterMode> CODEC =
        StringRepresentable.fromEnum(FilterMode::values);
    public static final StreamCodec<FriendlyByteBuf, FilterMode> STREAM_CODEC =
        NeoForgeStreamCodecs.enumCodec(FilterMode.class);

    private final String name;

    FilterMode(String name) {
      this.name = name;
    }

    public FilterMode next() {
      return EnumUtil.next(this, values());
    }

    public FilterMode previous() {
      return EnumUtil.previous(this, values());
    }

    public Component getName() {
      return Component.translatable(
          Translations.makeKey("screen", "item_detector.filter_mode." + this.name));
    }

    @Override
    public String getSerializedName() {
      return this.name;
    }
  }
}
