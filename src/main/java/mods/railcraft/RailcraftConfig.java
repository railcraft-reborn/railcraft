package mods.railcraft;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.world.level.levelgen.placement.WorldgenOre;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class RailcraftConfig {

  public static final Client CLIENT;
  public static final Server SERVER;
  private static final ModConfigSpec CLIENT_SPEC, SERVER_SPEC;

  static {
    final var clientPair = new ModConfigSpec.Builder().configure(Client::new);
    CLIENT_SPEC = clientPair.getRight();
    CLIENT = clientPair.getLeft();

    final var serverPair = new ModConfigSpec.Builder().configure(Server::new);
    SERVER_SPEC = serverPair.getRight();
    SERVER = serverPair.getLeft();
  }

  public static void registerConfig(ModContainer container) {
    container.registerConfig(ModConfig.Type.CLIENT, RailcraftConfig.CLIENT_SPEC);
    container.registerConfig(ModConfig.Type.SERVER, RailcraftConfig.SERVER_SPEC);
  }

  public static boolean isOreEnabled(WorldgenOre ore) {
    return !SERVER_SPEC.isLoaded() || SERVER.oreGeneration.get(ore).get();
  }

  public static boolean isSmoothCartMovementEnabled() {
    return !SERVER_SPEC.isLoaded() || SERVER.smoothCartMovement.get();
  }

  public static boolean isIgnoredByHighSpeedCollisions(EntityType<?> type) {
    for (var entry : SERVER.highSpeedTrackIgnoredEntities.get()) {
      if (entry.startsWith("#")) {
        var tag = ResourceLocation.tryParse(entry.substring(1));
        if (tag != null && type.is(TagKey.create(Registries.ENTITY_TYPE, tag))) {
          return true;
        }
      } else if (entry.equals(EntityType.getKey(type).toString())) {
        return true;
      }
    }
    return false;
  }

  private static boolean isValidEntityEntry(Object obj) {
    var str = obj.toString();
    return isValidResourceLocation(str.startsWith("#") ? str.substring(1) : str);
  }

  private static boolean isValidResourceLocation(Object obj) {
    var str = obj.toString();
    if (str.isEmpty()) {
      return false;
    }
    if (!str.contains(":")) {
      return false;
    }
    return ResourceLocation.tryParse(str) != null;
  }

  // TODO 26.4.x: group related options (tankCart, tank, bore, locomotive, carts)
  public static class Server {

    public final DoubleValue highSpeedTrackMaxSpeed;
    public final ConfigValue<List<? extends String>> highSpeedTrackIgnoredEntities;
    public final DoubleValue strapIronTrackMaxSpeed;
    public final BooleanValue chestAllowFluids;
    public final ConfigValue<List<? extends String>> cargoBlacklist;
    public final BooleanValue locomotiveDamageMobs;
    public final DoubleValue locomotiveHorsepower;
    public final BooleanValue solidCarts;
    public final BooleanValue cartsCollideWithItems;
    public final BooleanValue smoothCartMovement;
    public final DoubleValue boreMiningSpeedMultiplier;
    public final BooleanValue boreDestroysBlocks;
    public final BooleanValue boreMinesAllBlocks;
    public final BooleanValue cartsBreakOnDrop;
    public final DoubleValue steamLocomotiveEfficiency;
    public final IntValue dieselLocomotiveTankCapacity;
    public final DoubleValue dieselLocomotiveFuelConsumption;
    public final IntValue tankCartFluidTransferRate;
    public final IntValue tankCartFluidCapacity;
    public final BooleanValue tankStackingEnabled;
    public final IntValue maxTankSize;
    public final IntValue tankCapacityPerBlock;
    public final IntValue waterCollectionRate;
    public final IntValue maxLauncherTrackForce;
    public final DoubleValue lossMultiplier;

    public final DoubleValue fuelMultiplier;
    public final DoubleValue fuelPerSteamMultiplier;
    public final BooleanValue boilersExplode;

    public final DoubleValue turbinePowerMultiplier;
    public final DoubleValue turbineEnergyOutputRateMultiplier;

    public final IntValue cartDispenserDelay;
    public final IntValue lockingTrackTrainDelay;

    public final BooleanValue changeDungeonLoot;
    public final ConfigValue<List<? extends String>> preferredOres;

    public final Map<WorldgenOre, BooleanValue> oreGeneration = new EnumMap<>(WorldgenOre.class);

    private Server(ModConfigSpec.Builder builder) {
      builder.comment("High Speed Track Configuration");
      builder.push("highSpeedTrack");
      {
        this.highSpeedTrackMaxSpeed = builder
            .comment(
                "Change to limit max speed on high speed rails, useful if your computer can't keep up with chunk loading",
                "iron tracks operate at 0.4 blocks per tick")
            .defineInRange("highSpeedTrackMaxSpeed", 1.0D, 0.6D, 1.2D);

        final var defaultEntities = List.of(
            "minecraft:bat", "minecraft:blaze", "minecraft:cave_spider",
            "minecraft:chicken", "minecraft:parrot", "minecraft:rabbit",
            "minecraft:spider", "minecraft:vex", "minecraft:bee",
            "minecraft:silverfish", "minecraft:endermite", "minecraft:allay",
            "minecraft:frog", "minecraft:axolotl", "minecraft:armadillo",
            "minecraft:cat", "minecraft:ocelot", "minecraft:fox");

        this.highSpeedTrackIgnoredEntities = builder
            .comment(
                "Add entity names to exclude them from explosions caused by high speed collisions",
                "Entity type tags are also accepted, prefixed with '#' (e.g. '#minecraft:arthropod')")
            .defineList("highSpeedTrackIgnoredEntities", () -> defaultEntities,
                () -> "minecraft:bat", RailcraftConfig::isValidEntityEntry);
      }
      builder.pop();

      this.strapIronTrackMaxSpeed = builder
          .comment(
              "Change to limit max speed on strap iron rails. Vanilla iron rails goes as fast as 0.4D/tick")
          .defineInRange("strapIronTrackMaxSpeed", 0.12D, 0.1D, 0.3D);

      this.chestAllowFluids = builder
          .comment("Change to 'true' to allow fluid containers in Chest and Cargo Carts")
          .define("chestAllowFluids", false);

      this.cargoBlacklist = builder
          .comment("List of items that the cargo loader will ignore")
          .defineList("cargoBlacklist", ArrayList::new, () -> "minecraft:dirt",
              RailcraftConfig::isValidResourceLocation);

      this.locomotiveDamageMobs = builder
          .comment(
              "Change to 'false' to disable Locomotive damage on mobs, they will still knockback mobs")
          .define("damageMobs", true);
      this.locomotiveHorsepower = builder
          .comment("Controls how much power locomotives have and how many carts they can pull",
              "be warned, longer trains have a greater chance for glitches",
              "as such it HIGHLY recommended you do not change this")
          .defineInRange("horsepower", 15.0D, 15.0D, 45.0D);

      this.solidCarts = builder
          .comment(
              "Change to false to return minecarts to vanilla player vs cart collision behavior",
              "In vanilla minecarts are ghost-like can be walked through",
              "but making carts solid also makes them harder to push by hand")
          .define("solidCarts", true);

      this.cartsCollideWithItems = builder
          .comment("Change to 'true' to restore minecart collisions with dropped items")
          .define("cartsCollideWithItems", false);

      this.smoothCartMovement = builder
          .comment(
              "Change to false to restore vanilla minecart movement on the client",
              "When true, the server sends a minecart's position every tick instead of every 3 ticks",
              "and the client follows it closely, so fast carts don't cut across curves")
          .define("smoothCartMovement", true);

      this.boreMiningSpeedMultiplier = builder
          .comment(
              "Adjust the speed at which the Bore mines blocks, min=0.1, default=1.0, max=50.0")
          .defineInRange("boreMiningSpeedMultiplier", 1.0D, 0.1D, 50.0D);

      this.boreDestroysBlocks = builder
          .comment(
              "Change to true to cause the Bore to destroy the blocks it mines instead of dropping them")
          .define("boreDestroysBlocks", false);

      this.boreMinesAllBlocks = builder
          .comment(
              "Change to false to enable mining checks, use true setting with caution, especially on servers")
          .define("boreMinesAllBlocks", true);

      this.cartsBreakOnDrop = builder
          .comment("Change to \"true\" to restore vanilla behavior")
          .define("cartsBreakOnDrop", false);

      this.steamLocomotiveEfficiency = builder
          .comment("Adjust the multiplier used when calculating fuel use.")
          .defineInRange("steamLocomotiveEfficiency", 3.0F, 0.2F, 12F);

      this.dieselLocomotiveTankCapacity = builder
          .comment("Diesel locomotive fuel tank capacity in buckets, min=4, default=16, max=64")
          .defineInRange("dieselLocomotiveTankCapacity", 16, 4, 64);

      this.dieselLocomotiveFuelConsumption = builder
          .comment("Adjust the multiplier used when calculating diesel locomotive fuel use.")
          .defineInRange("dieselLocomotiveFuelConsumption", 1.0D, 0.1D, 10.0D);

      this.tankCartFluidTransferRate = builder
          .comment(
              "Tank cart fluid transfer rate in milli-buckets per tick, min=4, default=32, max=2048.")
          .defineInRange("tankCartFluidTransferRate", 32, 4, 2048);

      this.tankCartFluidCapacity = builder
          .comment("Tank cart capacity in buckets, min=4, default=32, max=512")
          .defineInRange("tankCartFluidCapacity", 32, 4, 512);

      this.tankStackingEnabled = builder
          .comment("Change to false to disable the stacking of tanks.")
          .define("tankStackingEnabled", false);

      this.maxTankSize = builder
          .comment(
              "Allows you to set the max tank base dimension, valid values are 3, 5, 7, and 9.")
          .defineInRange("maxTankSize", 9, 3, 9);

      this.tankCapacityPerBlock = builder
          .comment(
              "Allows you to set how many buckets (1000 milliBuckets) of fluid each iron tank block can carry")
          .defineInRange("tankCapacityPerBlock", 16, 1, 1600);

      this.waterCollectionRate = builder
          .comment(
              "The base rate of water in milliBuckets that can be gathered from the local environment, applied every 16 ticks to every block that can see the sky")
          .defineInRange("waterCollectionRate", 4, 0, 1000);

      this.maxLauncherTrackForce = builder
          .comment("Change the value to your desired max launch rail force")
          .defineInRange("maxLauncherTrackForce", 30, 5, 50);

      this.cartDispenserDelay = builder
          .comment("Set the minimum number of seconds between cart dispensing")
          .defineInRange("cartDispenserDelay", 0, 0, Integer.MAX_VALUE);

      this.lockingTrackTrainDelay = builder
          .comment(
              "Number of seconds a locking track in a train mode ignores the train it just released")
          .defineInRange("lockingTrackTrainDelay", 10, 1, 60);

      builder.push("charge");
      {
        this.lossMultiplier = builder
            .comment("Adjust the losses for the Charge network")
            .defineInRange("lossMultiplier", 1.0D, 0.2D, 10.0D);
        this.turbinePowerMultiplier = builder
            .comment("Multiplier for the charge a Steam Turbine produces per tick.",
                "Steam consumption is not affected.")
            .defineInRange("turbinePowerMultiplier", 1.0D, 0.1D, 100.0D);
        this.turbineEnergyOutputRateMultiplier = builder
            .comment("Multiplier for the maximum energy (FE/t) a Steam Turbine pushes",
                "into adjacent blocks. Raise it together with turbinePowerMultiplier",
                "if the extra charge should also reach FE consumers.")
            .defineInRange("turbineEnergyOutputRateMultiplier", 1.0D, 0.1D, 100.0D);
      }
      builder.pop();

      builder.push("steam");
      {
        this.fuelMultiplier = builder
            .comment("Adjust the heat value of Fuel in a Boiler")
            .defineInRange("fuelMultiplier", 1.0F, 0.2F, 10F);
        this.fuelPerSteamMultiplier = builder
            .comment("Adjust the amount of fuel used to create steam.")
            .defineInRange("fuelPerSteamMultiplier", 1.0F, 0.2F, 6.0F);
        this.boilersExplode = builder
            .comment(
                "Change to 'false' to stop boilers, also the ones of steam locomotives, from exploding",
                "when water is added while they are superheated and empty")
            .define("boilersExplode", true);
      }
      builder.pop();

      this.changeDungeonLoot = builder
          .comment("Change the vanilla dungeon loot")
          .define("changeDungeonLoot", true);
      this.preferredOres = builder
          .comment("An ordered list of mod ids from which the items will be chosen, which Railcraft does not add, and which are necessary for recipes based on tags to work.")
          .defineList("preferredOres", () -> List.of(RailcraftConstants.ID, "minecraft"),
              () -> "modId", __ -> true);

      builder.comment("Ore generation. Changes only affect chunks generated afterwards.");
      builder.push("worldgen");
      for (var ore : WorldgenOre.values()) {
        this.oreGeneration.put(ore, builder
            .comment("Generate " + ore.getSerializedName() + " ore in new chunks")
            .define(ore.getConfigKey(), true));
      }
      builder.pop();
    }
  }

  public static class Client {

    public final BooleanValue seasonsEnabled;
    public final IntValue christmas;
    public final IntValue halloween;
    public final BooleanValue ghostTrainEnabled;
    public final BooleanValue polarExpressEnabled;
    public final BooleanValue showBetaMessage;
    public final IntValue locomotiveLightLevel;

    private Client(ModConfigSpec.Builder builder) {
      this.seasonsEnabled = builder
          .comment("Change to false to disable all the seasonal cart effects, including the ones set with the Seasons Crowbar")
          .define("seasonsEnabled", true);

      this.christmas = builder
          .comment("Controls whether Christmas mode is (0) enabled, (1) forced, or (2) disabled")
          .defineInRange("christmas", 0, 0, 2);

      this.halloween = builder
          .comment("Controls whether Halloween mode is (0) enabled, (1) forced, or (2) disabled")
          .defineInRange("halloween", 0, 0, 2);

      this.ghostTrainEnabled = builder
          .comment("Change to false to disable Ghost Train rendering")
          .define("ghostTrainEnabled", true);

      this.polarExpressEnabled = builder
          .comment("Change to false to disable Polar Express (snow) rendering")
          .define("polarExpressEnabled", true);

      this.locomotiveLightLevel = builder
          .comment(
              "Change '14' to a number ranging from '0' to '15' to represent the dynamic lighting of the locomotive when Dynamic Lights mod is present.",
              "If it is '0' then locomotive lightning will be disabled.")
          .defineInRange("locomotiveLightLevel", 14, 0, 15);

      this.showBetaMessage = builder
          .comment("Set to false to disable the message that informs you that you are using a beta version.")
          .define("showBetaMessage", true);
    }
  }
}
