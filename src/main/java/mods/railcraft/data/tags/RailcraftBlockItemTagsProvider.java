package mods.railcraft.data.tags;

import java.util.function.Function;
import java.util.stream.Stream;
import mods.railcraft.tags.RailcraftTags;
import mods.railcraft.world.level.block.DecorativeBlock;
import mods.railcraft.world.level.block.RailcraftBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;

public class RailcraftBlockItemTagsProvider extends BlockItemTagsProvider {

  public RailcraftBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
    super(tagSupplier);
  }

  @Override
  protected void run() {
    this.tag(RailcraftTags.BlockItems.ABANDONED_TRACK)
        .add(id(RailcraftBlocks.ABANDONED_TRACK),
            id(RailcraftBlocks.ABANDONED_LOCKING_TRACK),
            id(RailcraftBlocks.ABANDONED_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.ABANDONED_MESSENGER_TRACK),
            id(RailcraftBlocks.ABANDONED_ACTIVATOR_TRACK),
            id(RailcraftBlocks.ABANDONED_BOOSTER_TRACK),
            id(RailcraftBlocks.ABANDONED_CONTROL_TRACK),
            id(RailcraftBlocks.ABANDONED_GATED_TRACK),
            id(RailcraftBlocks.ABANDONED_DETECTOR_TRACK),
            id(RailcraftBlocks.ABANDONED_COUPLER_TRACK),
            id(RailcraftBlocks.ABANDONED_EMBARKING_TRACK),
            id(RailcraftBlocks.ABANDONED_DISEMBARKING_TRACK),
            id(RailcraftBlocks.ABANDONED_DUMPING_TRACK),
            id(RailcraftBlocks.ABANDONED_TURNOUT_TRACK),
            id(RailcraftBlocks.ABANDONED_WYE_TRACK),
            id(RailcraftBlocks.ABANDONED_JUNCTION_TRACK),
            id(RailcraftBlocks.ABANDONED_LAUNCHER_TRACK),
            id(RailcraftBlocks.ABANDONED_ONE_WAY_TRACK),
            id(RailcraftBlocks.ABANDONED_WHISTLE_TRACK),
            id(RailcraftBlocks.ABANDONED_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.ABANDONED_THROTTLE_TRACK),
            id(RailcraftBlocks.ABANDONED_ROUTING_TRACK),
            id(RailcraftBlocks.ABANDONED_BUFFER_STOP_TRACK));
    this.tag(RailcraftTags.BlockItems.ELECTRIC_TRACK)
        .add(id(RailcraftBlocks.ELECTRIC_TRACK),
            id(RailcraftBlocks.ELECTRIC_LOCKING_TRACK),
            id(RailcraftBlocks.ELECTRIC_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.ELECTRIC_MESSENGER_TRACK),
            id(RailcraftBlocks.ELECTRIC_ACTIVATOR_TRACK),
            id(RailcraftBlocks.ELECTRIC_BOOSTER_TRACK),
            id(RailcraftBlocks.ELECTRIC_CONTROL_TRACK),
            id(RailcraftBlocks.ELECTRIC_GATED_TRACK),
            id(RailcraftBlocks.ELECTRIC_DETECTOR_TRACK),
            id(RailcraftBlocks.ELECTRIC_COUPLER_TRACK),
            id(RailcraftBlocks.ELECTRIC_EMBARKING_TRACK),
            id(RailcraftBlocks.ELECTRIC_DISEMBARKING_TRACK),
            id(RailcraftBlocks.ELECTRIC_DUMPING_TRACK),
            id(RailcraftBlocks.ELECTRIC_TURNOUT_TRACK),
            id(RailcraftBlocks.ELECTRIC_WYE_TRACK),
            id(RailcraftBlocks.ELECTRIC_JUNCTION_TRACK),
            id(RailcraftBlocks.ELECTRIC_LAUNCHER_TRACK),
            id(RailcraftBlocks.ELECTRIC_ONE_WAY_TRACK),
            id(RailcraftBlocks.ELECTRIC_WHISTLE_TRACK),
            id(RailcraftBlocks.ELECTRIC_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.ELECTRIC_THROTTLE_TRACK),
            id(RailcraftBlocks.ELECTRIC_ROUTING_TRACK),
            id(RailcraftBlocks.ELECTRIC_BUFFER_STOP_TRACK));
    this.tag(RailcraftTags.BlockItems.HIGH_SPEED_TRACK)
        .add(id(RailcraftBlocks.HIGH_SPEED_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_TRANSITION_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_LOCKING_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_MESSENGER_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ACTIVATOR_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_BOOSTER_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_DETECTOR_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_TURNOUT_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_WYE_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_JUNCTION_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_WHISTLE_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_THROTTLE_TRACK));
    this.tag(RailcraftTags.BlockItems.HIGH_SPEED_ELECTRIC_TRACK)
        .add(id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_TRANSITION_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_LOCKING_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_MESSENGER_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_ACTIVATOR_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_BOOSTER_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_DETECTOR_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_TURNOUT_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_WYE_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_JUNCTION_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_WHISTLE_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.HIGH_SPEED_ELECTRIC_THROTTLE_TRACK));
    this.tag(RailcraftTags.BlockItems.IRON_TRACK)
        .add(id(RailcraftBlocks.IRON_LOCKING_TRACK),
            id(RailcraftBlocks.IRON_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.IRON_MESSENGER_TRACK),
            id(RailcraftBlocks.IRON_ACTIVATOR_TRACK),
            id(RailcraftBlocks.IRON_BOOSTER_TRACK),
            id(RailcraftBlocks.IRON_CONTROL_TRACK),
            id(RailcraftBlocks.IRON_GATED_TRACK),
            id(RailcraftBlocks.IRON_DETECTOR_TRACK),
            id(RailcraftBlocks.IRON_COUPLER_TRACK),
            id(RailcraftBlocks.IRON_EMBARKING_TRACK),
            id(RailcraftBlocks.IRON_DISEMBARKING_TRACK),
            id(RailcraftBlocks.IRON_DUMPING_TRACK),
            id(RailcraftBlocks.IRON_TURNOUT_TRACK),
            id(RailcraftBlocks.IRON_WYE_TRACK),
            id(RailcraftBlocks.IRON_JUNCTION_TRACK),
            id(RailcraftBlocks.IRON_LAUNCHER_TRACK),
            id(RailcraftBlocks.IRON_ONE_WAY_TRACK),
            id(RailcraftBlocks.IRON_WHISTLE_TRACK),
            id(RailcraftBlocks.IRON_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.IRON_THROTTLE_TRACK),
            id(RailcraftBlocks.IRON_ROUTING_TRACK),
            id(RailcraftBlocks.IRON_BUFFER_STOP_TRACK));
    this.tag(RailcraftTags.BlockItems.REINFORCED_TRACK)
        .add(id(RailcraftBlocks.REINFORCED_TRACK),
            id(RailcraftBlocks.REINFORCED_LOCKING_TRACK),
            id(RailcraftBlocks.REINFORCED_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.REINFORCED_MESSENGER_TRACK),
            id(RailcraftBlocks.REINFORCED_ACTIVATOR_TRACK),
            id(RailcraftBlocks.REINFORCED_BOOSTER_TRACK),
            id(RailcraftBlocks.REINFORCED_CONTROL_TRACK),
            id(RailcraftBlocks.REINFORCED_GATED_TRACK),
            id(RailcraftBlocks.REINFORCED_DETECTOR_TRACK),
            id(RailcraftBlocks.REINFORCED_COUPLER_TRACK),
            id(RailcraftBlocks.REINFORCED_EMBARKING_TRACK),
            id(RailcraftBlocks.REINFORCED_DISEMBARKING_TRACK),
            id(RailcraftBlocks.REINFORCED_DUMPING_TRACK),
            id(RailcraftBlocks.REINFORCED_TURNOUT_TRACK),
            id(RailcraftBlocks.REINFORCED_WYE_TRACK),
            id(RailcraftBlocks.REINFORCED_JUNCTION_TRACK),
            id(RailcraftBlocks.REINFORCED_LAUNCHER_TRACK),
            id(RailcraftBlocks.REINFORCED_ONE_WAY_TRACK),
            id(RailcraftBlocks.REINFORCED_WHISTLE_TRACK),
            id(RailcraftBlocks.REINFORCED_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.REINFORCED_THROTTLE_TRACK),
            id(RailcraftBlocks.REINFORCED_ROUTING_TRACK),
            id(RailcraftBlocks.REINFORCED_BUFFER_STOP_TRACK));
    this.tag(RailcraftTags.BlockItems.STRAP_IRON_TRACK)
        .add(id(RailcraftBlocks.STRAP_IRON_TRACK),
            id(RailcraftBlocks.STRAP_IRON_LOCKING_TRACK),
            id(RailcraftBlocks.STRAP_IRON_DELAYED_LOCKING_TRACK),
            id(RailcraftBlocks.STRAP_IRON_MESSENGER_TRACK),
            id(RailcraftBlocks.STRAP_IRON_ACTIVATOR_TRACK),
            id(RailcraftBlocks.STRAP_IRON_BOOSTER_TRACK),
            id(RailcraftBlocks.STRAP_IRON_CONTROL_TRACK),
            id(RailcraftBlocks.STRAP_IRON_GATED_TRACK),
            id(RailcraftBlocks.STRAP_IRON_DETECTOR_TRACK),
            id(RailcraftBlocks.STRAP_IRON_COUPLER_TRACK),
            id(RailcraftBlocks.STRAP_IRON_EMBARKING_TRACK),
            id(RailcraftBlocks.STRAP_IRON_DISEMBARKING_TRACK),
            id(RailcraftBlocks.STRAP_IRON_DUMPING_TRACK),
            id(RailcraftBlocks.STRAP_IRON_TURNOUT_TRACK),
            id(RailcraftBlocks.STRAP_IRON_WYE_TRACK),
            id(RailcraftBlocks.STRAP_IRON_JUNCTION_TRACK),
            id(RailcraftBlocks.STRAP_IRON_LAUNCHER_TRACK),
            id(RailcraftBlocks.STRAP_IRON_ONE_WAY_TRACK),
            id(RailcraftBlocks.STRAP_IRON_WHISTLE_TRACK),
            id(RailcraftBlocks.STRAP_IRON_LOCOMOTIVE_TRACK),
            id(RailcraftBlocks.STRAP_IRON_THROTTLE_TRACK),
            id(RailcraftBlocks.STRAP_IRON_ROUTING_TRACK),
            id(RailcraftBlocks.STRAP_IRON_BUFFER_STOP_TRACK));

    this.tag(RailcraftTags.BlockItems.STRENGTHENED_GLASS)
        .addAll(RailcraftBlocks.STRENGTHENED_GLASS.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.IRON_TANK_GAUGE)
        .addAll(RailcraftBlocks.IRON_TANK_GAUGE.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.IRON_TANK_VALVE)
        .addAll(RailcraftBlocks.IRON_TANK_VALVE.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.IRON_TANK_WALL)
        .addAll(RailcraftBlocks.IRON_TANK_WALL.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.STEEL_TANK_GAUGE)
        .addAll(RailcraftBlocks.STEEL_TANK_GAUGE.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.STEEL_TANK_VALVE)
        .addAll(RailcraftBlocks.STEEL_TANK_VALVE.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.STEEL_TANK_WALL)
        .addAll(RailcraftBlocks.STEEL_TANK_WALL.map(RailcraftBlockItemTagsProvider::id).asList());
    this.tag(RailcraftTags.BlockItems.POST)
        .addAll(RailcraftBlocks.POST.map(RailcraftBlockItemTagsProvider::id).asList());

    for (var type : DecorativeBlock.values()) {
      this.tag(RailcraftTags.BlockItems.DECORATIVE_MATERIALS.pick(type))
          .addAll(Stream.of(RailcraftBlocks.DECORATIVE_STONE,
                  RailcraftBlocks.DECORATIVE_COBBLESTONE,
                  RailcraftBlocks.POLISHED_DECORATIVE_STONE,
                  RailcraftBlocks.CHISELED_DECORATIVE_STONE,
                  RailcraftBlocks.ETCHED_DECORATIVE_STONE,
                  RailcraftBlocks.DECORATIVE_BRICKS,
                  RailcraftBlocks.DECORATIVE_PAVER)
              .map(blocks -> id(blocks.pick(type)))
              .toList());
    }

    this.tag(RailcraftTags.BlockItems.DETECTOR)
        .add(id(RailcraftBlocks.ADVANCED_DETECTOR),
            id(RailcraftBlocks.AGE_DETECTOR),
            id(RailcraftBlocks.ANIMAL_DETECTOR),
            id(RailcraftBlocks.ANY_DETECTOR),
            id(RailcraftBlocks.EMPTY_DETECTOR),
            id(RailcraftBlocks.ITEM_DETECTOR),
            id(RailcraftBlocks.LOCOMOTIVE_DETECTOR),
            id(RailcraftBlocks.MOB_DETECTOR),
            id(RailcraftBlocks.PLAYER_DETECTOR),
            id(RailcraftBlocks.ROUTING_DETECTOR),
            id(RailcraftBlocks.SHEEP_DETECTOR),
            id(RailcraftBlocks.TANK_DETECTOR),
            id(RailcraftBlocks.TRAIN_DETECTOR),
            id(RailcraftBlocks.VILLAGER_DETECTOR));

    this.tag(Tags.BlockItems.ORE_RATES_SINGULAR)
        .add(id(RailcraftBlocks.LEAD_ORE))
        .add(id(RailcraftBlocks.NICKEL_ORE))
        .add(id(RailcraftBlocks.SILVER_ORE))
        .add(id(RailcraftBlocks.TIN_ORE))
        .add(id(RailcraftBlocks.ZINC_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_LEAD_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_NICKEL_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_SILVER_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_TIN_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_ZINC_ORE))
        .add(id(RailcraftBlocks.FIRESTONE_ORE));

    this.tag(Tags.BlockItems.ORE_RATES_DENSE)
        .add(id(RailcraftBlocks.SULFUR_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_SULFUR_ORE))
        .add(id(RailcraftBlocks.SALTPETER_ORE));

    this.tag(RailcraftTags.BlockItems.LEAD_ORE)
        .add(id(RailcraftBlocks.LEAD_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_LEAD_ORE));

    this.tag(RailcraftTags.BlockItems.NICKEL_ORE)
        .add(id(RailcraftBlocks.NICKEL_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_NICKEL_ORE));

    this.tag(RailcraftTags.BlockItems.SILVER_ORE)
        .add(id(RailcraftBlocks.SILVER_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_SILVER_ORE));

    this.tag(RailcraftTags.BlockItems.SULFUR_ORE)
        .add(id(RailcraftBlocks.SULFUR_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_SULFUR_ORE));

    this.tag(RailcraftTags.BlockItems.TIN_ORE)
        .add(id(RailcraftBlocks.TIN_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_TIN_ORE));

    this.tag(RailcraftTags.BlockItems.ZINC_ORE)
        .add(id(RailcraftBlocks.ZINC_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_ZINC_ORE));

    this.tag(RailcraftTags.BlockItems.SALTPETER_ORE)
        .add(id(RailcraftBlocks.SALTPETER_ORE));

    this.tag(Tags.BlockItems.ORES)
        .add(id(RailcraftBlocks.FIRESTONE_ORE))
        .addTag(RailcraftTags.BlockItems.LEAD_ORE,
            RailcraftTags.BlockItems.NICKEL_ORE,
            RailcraftTags.BlockItems.SILVER_ORE,
            RailcraftTags.BlockItems.SULFUR_ORE,
            RailcraftTags.BlockItems.TIN_ORE,
            RailcraftTags.BlockItems.ZINC_ORE,
            RailcraftTags.BlockItems.SALTPETER_ORE);

    this.tag(Tags.BlockItems.ORES_IN_GROUND_STONE)
        .add(id(RailcraftBlocks.LEAD_ORE))
        .add(id(RailcraftBlocks.NICKEL_ORE))
        .add(id(RailcraftBlocks.SILVER_ORE))
        .add(id(RailcraftBlocks.TIN_ORE))
        .add(id(RailcraftBlocks.ZINC_ORE))
        .add(id(RailcraftBlocks.SULFUR_ORE))
        .add(id(RailcraftBlocks.SALTPETER_ORE));
    this.tag(Tags.BlockItems.ORES_IN_GROUND_DEEPSLATE)
        .add(id(RailcraftBlocks.DEEPSLATE_LEAD_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_NICKEL_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_SILVER_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_TIN_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_ZINC_ORE))
        .add(id(RailcraftBlocks.DEEPSLATE_SULFUR_ORE));
    this.tag(Tags.BlockItems.ORES_IN_GROUND_NETHERRACK)
        .add(id(RailcraftBlocks.FIRESTONE_ORE));
  }

  private static BlockItemId id(DeferredHolder<Block, ? extends Block> block) {
    return new BlockItemId(block.key(), ResourceKey.create(Registries.ITEM, block.getId()));
  }
}
