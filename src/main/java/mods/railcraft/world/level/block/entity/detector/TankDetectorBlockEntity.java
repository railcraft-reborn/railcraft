package mods.railcraft.world.level.block.entity.detector;

import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import mods.railcraft.Translations;
import mods.railcraft.api.core.CompoundTagKeys;
import mods.railcraft.api.util.EnumUtil;
import mods.railcraft.client.gui.widget.button.ButtonTexture;
import mods.railcraft.client.gui.widget.button.TexturePosition;
import mods.railcraft.gui.button.ButtonState;
import mods.railcraft.util.fluids.AdvancedFluidHandler;
import mods.railcraft.world.inventory.detector.TankDetectorMenu;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;

public class TankDetectorBlockEntity extends FilterDetectorBlockEntity {

  private Mode mode = Mode.VOID;

  public TankDetectorBlockEntity(BlockPos blockPos, BlockState blockState) {
    super(RailcraftBlockEntityTypes.TANK_DETECTOR.get(), blockPos, blockState, 1);
  }

  public FluidStack getFilterFluid() {
    var item = this.invFilters.getItem(0);
    if (item.isEmpty()) {
      return FluidStack.EMPTY;
    }
    return FluidUtil.getFirstStackContained(item);
  }

  @Override
  protected int testCarts(List<AbstractMinecart> minecarts) {
    for (var cart : minecarts) {
      var fluidHandler = cart.getCapability(Capabilities.Fluid.ENTITY, null);
      if (fluidHandler != null) {
        var tank = new AdvancedFluidHandler(fluidHandler);
        boolean liquidMatches = false;
        var filterFluid = this.getFilterFluid();
        var tankLiquid = FluidUtil.getStack(tank, 0);

        if (filterFluid.isEmpty())
          liquidMatches = true;
        else if (FluidStack.isSameFluidSameComponents(filterFluid, tankLiquid))
          liquidMatches = true;
        else if (tank.canPutFluid(FluidResource.of(filterFluid), 1))
          liquidMatches = true;
        boolean quantityMatches = false;
        switch (mode) {
          case VOID:
            quantityMatches = true;
            break;
          case EMPTY:
            if (!filterFluid.isEmpty() && tank.isTankEmpty(filterFluid))
              quantityMatches = true;
            else if (filterFluid.isEmpty() && tank.areTanksEmpty())
              quantityMatches = true;
            break;
          case NOT_EMPTY:
            if (!filterFluid.isEmpty() && tank.getFluidQty(filterFluid) > 0)
              quantityMatches = true;
            else if (filterFluid.isEmpty() && tank.isFluidInTank())
              quantityMatches = true;
            break;
          case FULL:
            if (!filterFluid.isEmpty() && tank.isTankFull(filterFluid))
              quantityMatches = true;
            else if (filterFluid.isEmpty() && tank.areTanksFull())
              quantityMatches = true;
            break;
          default:
            float level = !filterFluid.isEmpty() ? tank.getFluidLevel(filterFluid) : tank.getFluidLevel();
            if (mode == Mode.ANALOG) {
              return (int) (Redstone.SIGNAL_MAX * level);
            }
            quantityMatches = switch (mode) {
              case QUARTER -> level >= 0.25f;
              case HALF -> level >= 0.5f;
              case MOST -> level >= 0.75f;
              case LESS_THAN_QUARTER -> level < 0.25f;
              case LESS_THAN_HALF -> level < 0.5f;
              case LESS_THAN_MOST -> level < 0.75f;
              case LESS_THAN_FULL -> level < 1f;
              default -> false;
            };
        }
        return liquidMatches && quantityMatches ? Redstone.SIGNAL_MAX : Redstone.SIGNAL_NONE;
      }
    }
    return Redstone.SIGNAL_NONE;
  }

  @Override
  protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.store(CompoundTagKeys.MODE, Mode.CODEC, this.mode);
  }

  @Override
  protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    this.mode = input.read(CompoundTagKeys.MODE, Mode.CODEC).orElse(Mode.VOID);
  }

  @Override
  public void writeToBuf(RegistryFriendlyByteBuf data) {
    super.writeToBuf(data);
    Mode.STREAM_CODEC.encode(data, this.mode);
  }

  @Override
  public void readFromBuf(RegistryFriendlyByteBuf data) {
    super.readFromBuf(data);
    this.mode = Mode.STREAM_CODEC.decode(data);
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
    return new TankDetectorMenu(id, inventory, this);
  }

  public Mode getMode() {
    return this.mode;
  }

  public void setMode(Mode mode) {
    this.mode = mode;
  }

  public enum Mode implements ButtonState<Mode>, StringRepresentable {

    VOID("void", "L = *"),
    EMPTY("empty", "L = 0%"),
    NOT_EMPTY("not_empty", "L > 0%"),
    FULL("full", "L = 100%"),
    QUARTER("quarter", "L >= 25%"),
    HALF("half", "L >= 50%"),
    MOST("most", "L >= 75%"),
    LESS_THAN_QUARTER("less_than_quarter", "L < 25%"),
    LESS_THAN_HALF("less_than_half", "L < 50%"),
    LESS_THAN_MOST("less_than_most", "L < 75%"),
    LESS_THAN_FULL("less_than_full", "L < 100%"),
    ANALOG("analog", "L = ~");

    private static final StringRepresentable.EnumCodec<Mode> CODEC =
        StringRepresentable.fromEnum(Mode::values);
    public static final StreamCodec<FriendlyByteBuf, Mode> STREAM_CODEC =
        NeoForgeStreamCodecs.enumCodec(Mode.class);

    private final String name;
    private final String label;

    Mode(String name, String label) {
      this.name = name;
      this.label = label;
    }

    @Override
    public Component label() {
      return Component.literal(this.label);
    }

    @Override
    public TexturePosition texturePosition() {
      return ButtonTexture.LARGE_BUTTON;
    }

    @Override
    public Optional<Component> tooltip() {
      return Optional.of(Component.translatable(
          Translations.makeKey("screen", "tank_detector." + name)));
    }

    @Override
    public Mode next() {
      return EnumUtil.next(this, values());
    }

    @Override
    public String getSerializedName() {
      return this.name;
    }
  }
}
