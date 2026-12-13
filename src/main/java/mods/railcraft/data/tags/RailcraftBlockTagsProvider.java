package mods.railcraft.data.tags;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import mods.railcraft.tags.RailcraftTags;
import mods.railcraft.world.level.block.RailcraftBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

public class RailcraftBlockTagsProvider extends BlockTagsProvider {

  public RailcraftBlockTagsProvider(PackOutput packOutput,
      CompletableFuture<HolderLookup.Provider> registries) {
    super(packOutput, registries);
  }

  @SuppressWarnings("unchecked")
  @Override
  protected void addTags(HolderLookup.Provider registries) {
    new RailcraftBlockItemTagsProvider(
        tagId -> BlockItemTagsProvider.wrapForBlocks(this.tag(tagId.block()))).run();
    this.tag(RailcraftTags.Blocks.BALLAST)
        .addTag(Tags.BlockItems.GRAVELS.block());
    this.tag(RailcraftTags.Blocks.TRACK_UNDERCUTTER_INVALID_BALLAST)
        .addTags(Tags.BlockItems.SANDS.block(), BlockTags.SAND);
    this.tag(RailcraftTags.Blocks.SWITCH_TRACK_ACTUATOR)
        .add(RailcraftBlocks.SWITCH_TRACK_LEVER.key())
        .add(RailcraftBlocks.SWITCH_TRACK_MOTOR.key())
        .add(RailcraftBlocks.SWITCH_TRACK_ROUTER.key());
    this.tag(BlockTags.RAILS)
        .addTag(RailcraftTags.BlockItems.ABANDONED_TRACK.block())
        .addTag(RailcraftTags.BlockItems.ELECTRIC_TRACK.block())
        .addTag(RailcraftTags.BlockItems.HIGH_SPEED_TRACK.block())
        .addTag(RailcraftTags.BlockItems.HIGH_SPEED_ELECTRIC_TRACK.block())
        .addTag(RailcraftTags.BlockItems.IRON_TRACK.block())
        .addTag(RailcraftTags.BlockItems.REINFORCED_TRACK.block())
        .addTag(RailcraftTags.BlockItems.STRAP_IRON_TRACK.block())
        .add(RailcraftBlocks.FORCE_TRACK.key());
    this.tag(BlockTags.CLIMBABLE)
        .add(RailcraftBlocks.ELEVATOR_TRACK.key());
    this.tag(RailcraftTags.Blocks.ASPECT_EMITTER)
        .add(RailcraftBlocks.SIGNAL_CAPACITOR_BOX.key(),
            RailcraftBlocks.SIGNAL_RECEIVER_BOX.key(),
            RailcraftBlocks.SIGNAL_BLOCK_RELAY_BOX.key(),
            RailcraftBlocks.SIGNAL_SEQUENCER_BOX.key(),
            RailcraftBlocks.TOKEN_SIGNAL_BOX.key());
    this.tag(RailcraftTags.Blocks.ASPECT_RECEIVER)
        .add(RailcraftBlocks.SIGNAL_CAPACITOR_BOX.key(),
            RailcraftBlocks.SIGNAL_CONTROLLER_BOX.key(),
            RailcraftBlocks.SIGNAL_INTERLOCK_BOX.key(),
            RailcraftBlocks.SIGNAL_SEQUENCER_BOX.key());
    this.tag(RailcraftTags.Blocks.SIGNAL)
        .add(RailcraftBlocks.BLOCK_SIGNAL.key(), RailcraftBlocks.DISTANT_SIGNAL.key(),
            RailcraftBlocks.TOKEN_SIGNAL.key(), RailcraftBlocks.DUAL_BLOCK_SIGNAL.key(),
            RailcraftBlocks.DUAL_DISTANT_SIGNAL.key(), RailcraftBlocks.DUAL_TOKEN_SIGNAL.key());
    this.tag(RailcraftTags.Blocks.MINEABLE_WITH_CROWBAR)
        .add(RailcraftBlocks.ANALOG_SIGNAL_CONTROLLER_BOX.key(),
            RailcraftBlocks.ELEVATOR_TRACK.key())
        .addTag(RailcraftTags.Blocks.ASPECT_EMITTER)
        .addTag(RailcraftTags.Blocks.ASPECT_RECEIVER)
        .addTag(RailcraftTags.Blocks.SIGNAL)
        .addTag(RailcraftTags.Blocks.SWITCH_TRACK_ACTUATOR)
        .addTag(BlockTags.RAILS)
        .addTag(RailcraftTags.BlockItems.DETECTOR.block());

    this.tag(BlockTags.ANVIL)
        .add(RailcraftBlocks.STEEL_ANVIL.key(),
            RailcraftBlocks.CHIPPED_STEEL_ANVIL.key(),
            RailcraftBlocks.DAMAGED_STEEL_ANVIL.key());

    this.tag(BlockTags.MINEABLE_WITH_AXE)
        .add(RailcraftBlocks.MANUAL_ROLLING_MACHINE.key())
        .add(RailcraftBlocks.WATER_TANK_SIDING.key());

    this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .add(RailcraftBlocks.FIRESTONE_ORE.key())
        .add(RailcraftBlocks.LOW_PRESSURE_STEAM_BOILER_TANK.key())
        .add(RailcraftBlocks.HIGH_PRESSURE_STEAM_BOILER_TANK.key())
        .add(RailcraftBlocks.SOLID_FUELED_FIREBOX.key())
        .add(RailcraftBlocks.FLUID_FUELED_FIREBOX.key())
        .add(RailcraftBlocks.STEAM_TURBINE.key())
        .add(RailcraftBlocks.HOBBYIST_STEAM_ENGINE.key())
        .add(RailcraftBlocks.COMMERCIAL_STEAM_ENGINE.key())
        .add(RailcraftBlocks.INDUSTRIAL_STEAM_ENGINE.key())
        .add(RailcraftBlocks.COKE_OVEN_BRICKS.key())
        .add(RailcraftBlocks.BLAST_FURNACE_BRICKS.key())
        .add(RailcraftBlocks.POWERED_ROLLING_MACHINE.key())
        .add(RailcraftBlocks.CRUSHER.key())
        .add(RailcraftBlocks.STEAM_OVEN.key())
        .add(RailcraftBlocks.FEED_STATION.key())
        .add(RailcraftBlocks.CHIMNEY.key())
        .add(RailcraftBlocks.LOGBOOK.key())
        .add(RailcraftBlocks.COAL_COKE_BLOCK.key())
        .add(RailcraftBlocks.CRUSHED_OBSIDIAN.key())
        .add(RailcraftBlocks.ADVANCED_ITEM_LOADER.key())
        .add(RailcraftBlocks.ADVANCED_ITEM_UNLOADER.key())
        .add(RailcraftBlocks.ITEM_LOADER.key())
        .add(RailcraftBlocks.ITEM_UNLOADER.key())
        .add(RailcraftBlocks.FLUID_LOADER.key())
        .add(RailcraftBlocks.FLUID_UNLOADER.key())
        .add(RailcraftBlocks.CART_DISPENSER.key())
        .add(RailcraftBlocks.TRAIN_DISPENSER.key())
        .add(RailcraftBlocks.STEEL_BLOCK.key())
        .add(RailcraftBlocks.BRASS_BLOCK.key())
        .add(RailcraftBlocks.BRONZE_BLOCK.key())
        .add(RailcraftBlocks.INVAR_BLOCK.key())
        .add(RailcraftBlocks.LEAD_BLOCK.key())
        .add(RailcraftBlocks.NICKEL_BLOCK.key())
        .add(RailcraftBlocks.SILVER_BLOCK.key())
        .add(RailcraftBlocks.TIN_BLOCK.key())
        .add(RailcraftBlocks.ZINC_BLOCK.key())
        .add(RailcraftBlocks.FORCE_TRACK_EMITTER.key())
        .add(RailcraftBlocks.NICKEL_IRON_BATTERY.key())
        .add(RailcraftBlocks.NICKEL_ZINC_BATTERY.key())
        .add(RailcraftBlocks.ZINC_SILVER_BATTERY.key())
        .add(RailcraftBlocks.ZINC_SILVER_BATTERY_EMPTY.key())
        .add(RailcraftBlocks.ZINC_CARBON_BATTERY.key())
        .add(RailcraftBlocks.ZINC_CARBON_BATTERY_EMPTY.key())
        .add(RailcraftBlocks.FRAME.key())
        .add(RailcraftBlocks.WIRE.key())
        .add(RailcraftBlocks.PERSONAL_WORLD_SPIKE.key())
        .add(RailcraftBlocks.WORLD_SPIKE.key())
        .add(RailcraftBlocks.VOID_CHEST.key())
        .add(RailcraftBlocks.LEAD_ORE.key(), RailcraftBlocks.DEEPSLATE_LEAD_ORE.key())
        .add(RailcraftBlocks.NICKEL_ORE.key(), RailcraftBlocks.DEEPSLATE_NICKEL_ORE.key())
        .add(RailcraftBlocks.SILVER_ORE.key(), RailcraftBlocks.DEEPSLATE_SILVER_ORE.key())
        .add(RailcraftBlocks.SULFUR_ORE.key(), RailcraftBlocks.DEEPSLATE_SULFUR_ORE.key())
        .add(RailcraftBlocks.TIN_ORE.key(), RailcraftBlocks.DEEPSLATE_TIN_ORE.key())
        .add(RailcraftBlocks.ZINC_ORE.key(), RailcraftBlocks.DEEPSLATE_ZINC_ORE.key())
        .add(RailcraftBlocks.SALTPETER_ORE.key())
        .addTags(RailcraftTags.BlockItems.POST.block(),
            RailcraftTags.BlockItems.STRENGTHENED_GLASS.block(),
            RailcraftTags.BlockItems.IRON_TANK_GAUGE.block(),
            RailcraftTags.BlockItems.IRON_TANK_VALVE.block(),
            RailcraftTags.BlockItems.IRON_TANK_WALL.block(),
            RailcraftTags.BlockItems.STEEL_TANK_GAUGE.block(),
            RailcraftTags.BlockItems.STEEL_TANK_VALVE.block(),
            RailcraftTags.BlockItems.STEEL_TANK_WALL.block());
    var mineableWithPickaxe = this.tag(BlockTags.MINEABLE_WITH_PICKAXE);
    RailcraftTags.BlockItems.DECORATIVE_MATERIALS
        .forEach(tag -> mineableWithPickaxe.addTag(tag.block()));
    this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .addAll(RailcraftBlocks.DECORATIVE_BRICK_STAIRS.map(DeferredHolder::key).asList());
    this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .addAll(RailcraftBlocks.DECORATIVE_PAVER_STAIRS.map(DeferredHolder::key).asList());
    this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .addAll(RailcraftBlocks.DECORATIVE_BRICK_SLAB.map(DeferredHolder::key).asList());
    this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .addAll(RailcraftBlocks.DECORATIVE_PAVER_SLAB.map(DeferredHolder::key).asList());

    this.tag(BlockTags.NEEDS_DIAMOND_TOOL)
        .add(RailcraftBlocks.FIRESTONE_ORE.key())
        .add(RailcraftBlocks.CRUSHED_OBSIDIAN.key())
        .add(RailcraftBlocks.WORLD_SPIKE.key())
        .add(RailcraftBlocks.PERSONAL_WORLD_SPIKE.key())
        .add(RailcraftBlocks.VOID_CHEST.key());

    this.tag(BlockTags.NEEDS_IRON_TOOL)
        .add(RailcraftBlocks.STEEL_BLOCK.key())
        .add(RailcraftBlocks.BRASS_BLOCK.key())
        .add(RailcraftBlocks.BRONZE_BLOCK.key())
        .add(RailcraftBlocks.INVAR_BLOCK.key())
        .add(RailcraftBlocks.LEAD_BLOCK.key())
        .add(RailcraftBlocks.NICKEL_BLOCK.key())
        .add(RailcraftBlocks.SILVER_BLOCK.key())
        .add(RailcraftBlocks.TIN_BLOCK.key())
        .add(RailcraftBlocks.ZINC_BLOCK.key())
        .add(RailcraftBlocks.FORCE_TRACK_EMITTER.key());

    this.tag(BlockTags.NEEDS_STONE_TOOL)
        .add(RailcraftBlocks.LOW_PRESSURE_STEAM_BOILER_TANK.key())
        .add(RailcraftBlocks.HIGH_PRESSURE_STEAM_BOILER_TANK.key())
        .add(RailcraftBlocks.SOLID_FUELED_FIREBOX.key())
        .add(RailcraftBlocks.FLUID_FUELED_FIREBOX.key())
        .add(RailcraftBlocks.STEAM_TURBINE.key())
        .add(RailcraftBlocks.HOBBYIST_STEAM_ENGINE.key())
        .add(RailcraftBlocks.COMMERCIAL_STEAM_ENGINE.key())
        .add(RailcraftBlocks.INDUSTRIAL_STEAM_ENGINE.key())
        .add(RailcraftBlocks.COAL_COKE_BLOCK.key())
        .add(RailcraftBlocks.CRUSHER.key())
        .add(RailcraftBlocks.STEAM_OVEN.key())
        .add(RailcraftBlocks.BLAST_FURNACE_BRICKS.key())
        .add(RailcraftBlocks.FEED_STATION.key())
        .add(RailcraftBlocks.CHIMNEY.key())
        .add(RailcraftBlocks.LOGBOOK.key())
        .add(RailcraftBlocks.LEAD_ORE.key(), RailcraftBlocks.DEEPSLATE_LEAD_ORE.key())
        .add(RailcraftBlocks.NICKEL_ORE.key(), RailcraftBlocks.DEEPSLATE_NICKEL_ORE.key())
        .add(RailcraftBlocks.SILVER_ORE.key(), RailcraftBlocks.DEEPSLATE_SILVER_ORE.key())
        .add(RailcraftBlocks.SULFUR_ORE.key(), RailcraftBlocks.DEEPSLATE_SULFUR_ORE.key())
        .add(RailcraftBlocks.TIN_ORE.key(), RailcraftBlocks.DEEPSLATE_TIN_ORE.key())
        .add(RailcraftBlocks.ZINC_ORE.key(), RailcraftBlocks.DEEPSLATE_ZINC_ORE.key())
        .add(RailcraftBlocks.SALTPETER_ORE.key())
        .addTags(RailcraftTags.BlockItems.POST.block(),
            RailcraftTags.BlockItems.STRENGTHENED_GLASS.block(),
            RailcraftTags.BlockItems.IRON_TANK_GAUGE.block(),
            RailcraftTags.BlockItems.IRON_TANK_VALVE.block(),
            RailcraftTags.BlockItems.IRON_TANK_WALL.block(),
            RailcraftTags.BlockItems.STEEL_TANK_GAUGE.block(),
            RailcraftTags.BlockItems.STEEL_TANK_VALVE.block(),
            RailcraftTags.BlockItems.STEEL_TANK_WALL.block());

    this.tag(RailcraftTags.Blocks.QUARRIED_REPLACEABLE_BLOCKS)
        .addTags(BlockTags.DIRT)
        .addTags(BlockTags.BASE_STONE_OVERWORLD)
        .addTags(Tags.BlockItems.ORES.block())
        .add(key(Blocks.CLAY))
        .add(key(Blocks.GRAVEL));

    this.tag(Tags.Blocks.ENDERMAN_PLACE_ON_BLACKLIST)
        .addTag(RailcraftTags.BlockItems.STRENGTHENED_GLASS.block())
        .addTag(RailcraftTags.BlockItems.IRON_TANK_GAUGE.block())
        .addTag(RailcraftTags.BlockItems.IRON_TANK_VALVE.block())
        .addTag(RailcraftTags.BlockItems.IRON_TANK_WALL.block())
        .addTag(RailcraftTags.BlockItems.STEEL_TANK_GAUGE.block())
        .addTag(RailcraftTags.BlockItems.STEEL_TANK_VALVE.block())
        .addTag(RailcraftTags.BlockItems.STEEL_TANK_WALL.block());
    this.tag(RailcraftTags.Blocks.TUNNEL_BORE_MINEABLE_BLOCKS)
        .addAll(Stream.of(Blocks.CLAY,
            Blocks.SNOW,
            Blocks.CACTUS,
            Blocks.CARROTS,
            Blocks.MOSSY_COBBLESTONE,
            Blocks.COCOA,
            Blocks.WHEAT,
            Blocks.DEAD_BUSH,
            Blocks.FIRE,
            Blocks.GLOWSTONE,
            Blocks.ICE,
            Blocks.MELON,
            Blocks.MELON_STEM,
            Blocks.BROWN_MUSHROOM,
            Blocks.BROWN_MUSHROOM_BLOCK,
            Blocks.RED_MUSHROOM,
            Blocks.RED_MUSHROOM_BLOCK,
            Blocks.MYCELIUM,
            Blocks.NETHER_WART,
            Blocks.POTATOES,
            Blocks.PUMPKIN,
            Blocks.PUMPKIN_STEM,
            Blocks.SAND,
            Blocks.SANDSTONE,
            Blocks.SOUL_SAND,
            Blocks.FARMLAND,
            Blocks.TORCH,
            Blocks.VINE,
            Blocks.COBWEB,
            Blocks.END_STONE)
            .map(RailcraftBlockTagsProvider::key))
        .addTags(Tags.BlockItems.ORES.block(),
            Tags.BlockItems.NETHERRACKS.block(),
            Tags.BlockItems.COBBLESTONES.block(),
            Tags.BlockItems.STONES.block(),
            Tags.BlockItems.OBSIDIANS.block(),
            Tags.BlockItems.GRAVELS.block(),
            BlockTags.DIRT,
            BlockTags.LEAVES,
            BlockTags.SAPLINGS,
            BlockTags.LOGS,
            BlockTags.FLOWERS,
            BlockTags.REPLACEABLE);
    this.tag(RailcraftTags.Blocks.TUNNEL_BORE_REPLACEABLE_BLOCKS)
        .add(key(Blocks.TORCH))
        .addTags(BlockTags.FLOWERS,
            BlockTags.REPLACEABLE);
  }

  private static ResourceKey<Block> key(Block block) {
    return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
  }
}
