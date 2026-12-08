package mods.railcraft;

import mods.railcraft.api.carts.RollingStock;
import mods.railcraft.api.carts.Side;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.world.entity.RailcraftEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RailcraftConstants.ID)
@PrefixGameTestTemplate(false)
public class DimensionLinkTest {

  private static final BlockPos LOCO_POS = new BlockPos(2, 2, 3);
  private static final BlockPos TANK_POS = new BlockPos(3, 2, 3);

  @GameTest(template = "platform_7x7", timeoutTicks = 100)
  public static void linkSurvivesRoundTripThroughNether(GameTestHelper helper) {
    var train = spawnLinkedTrain(helper);
    var nether = nether(helper);
    var netherPos = Vec3.atBottomCenterOf(helper.absolutePos(LOCO_POS)).with(Direction.Axis.Y, 200);
    var chunk = new ChunkPos(BlockPos.containing(netherPos));
    nether.setChunkForced(chunk.x, chunk.z, true);

    helper.runAtTickTime(2, () -> train[0] = teleport(train[0], nether, netherPos));
    helper.runAtTickTime(4, () -> {
      assertConsistent(helper, train);
      train[1] = teleport(train[1], nether, netherPos.add(1, 0, 0));
    });
    helper.runAtTickTime(6, () -> {
      assertConsistent(helper, train);
      assertLinked(helper, train);
      train[0] = teleport(train[0], helper.getLevel(), Vec3.atBottomCenterOf(helper.absolutePos(LOCO_POS)));
    });
    helper.runAtTickTime(8, () -> {
      assertConsistent(helper, train);
      train[1] = teleport(train[1], helper.getLevel(), Vec3.atBottomCenterOf(helper.absolutePos(TANK_POS)));
    });
    helper.runAtTickTime(10, () -> {
      nether.setChunkForced(chunk.x, chunk.z, false);
      assertConsistent(helper, train);
      assertLinked(helper, train);
      helper.succeed();
    });
  }

  /**
   * The tank cart goes through a portal and back on its own, then the player links it again.
   */
  @GameTest(template = "platform_7x7", timeoutTicks = 100)
  public static void relinkAfterDimensionChangeDoesNotCycle(GameTestHelper helper) {
    var train = spawnLinkedTrain(helper);
    var nether = nether(helper);
    var netherPos = Vec3.atBottomCenterOf(helper.absolutePos(TANK_POS)).with(Direction.Axis.Y, 200);
    var chunk = new ChunkPos(BlockPos.containing(netherPos));
    nether.setChunkForced(chunk.x, chunk.z, true);

    helper.runAtTickTime(2, () -> train[1] = teleport(train[1], nether, netherPos));
    helper.runAtTickTime(4, () -> train[1] =
            teleport(train[1], helper.getLevel(), Vec3.atBottomCenterOf(helper.absolutePos(TANK_POS))));
    helper.runAtTickTime(6, () -> {
      nether.setChunkForced(chunk.x, chunk.z, false);
      train[0].link(train[1]);
      train[1].link(train[0]);
      assertConsistent(helper, train);
      assertLinked(helper, train);
      helper.succeed();
    });
  }

  @GameTest(template = "platform_7x7", timeoutTicks = 100)
  public static void traverseTrainStopsOnCyclicLinks(GameTestHelper helper) {
    var train = spawnTrain(helper);
    train[0].completeLink(train[1], Side.BACK);
    train[1].completeLink(train[0], Side.BACK);
    helper.assertTrue(train[0].traverseTrain(Side.BACK).count() == 1,
        "Traversal should stop at the first repeated cart");
    helper.assertTrue(train[0].pullItem(stack -> true).isEmpty(),
        "Nothing should be pulled from an empty train");
    train[0].removeLink(Side.BACK);
    train[1].removeLink(Side.BACK);
    helper.succeed();
  }

  private static RollingStock[] spawnTrain(GameTestHelper helper) {
    for (int x = 0; x <= 6; x++) {
      helper.setBlock(new BlockPos(x, 2, 3), Blocks.RAIL);
    }
    var loco = helper.spawn(RailcraftEntityTypes.STEAM_LOCOMOTIVE.get(), LOCO_POS);
    var tank = helper.spawn(RailcraftEntityTypes.TANK_MINECART.get(), TANK_POS);
    return new RollingStock[] {RollingStock.getOrThrow(loco), RollingStock.getOrThrow(tank)};
  }

  private static RollingStock[] spawnLinkedTrain(GameTestHelper helper) {
    var train = spawnTrain(helper);
    helper.assertTrue(train[0].link(train[1]), "Locomotive and tank cart should link");
    assertLinked(helper, train);
    return train;
  }

  private static ServerLevel nether(GameTestHelper helper) {
    var nether = helper.getLevel().getServer().getLevel(Level.NETHER);
    if (nether == null) {
      throw new IllegalStateException("The Nether is not loaded");
    }
    return nether;
  }

  private static RollingStock teleport(RollingStock stock, ServerLevel level, Vec3 pos) {
    var moved = stock.entity()
            .changeDimension(new DimensionTransition(level, pos, Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
    if (!(moved instanceof AbstractMinecart minecart)) {
      throw new IllegalStateException("Minecart did not change dimension");
    }
    return RollingStock.getOrThrow(minecart);
  }

  private static void assertLinked(GameTestHelper helper, RollingStock[] train) {
    helper.assertTrue(train[0].isLinkedWith(train[1]) && train[1].isLinkedWith(train[0]),
        "Locomotive and tank cart should be linked to each other");
    helper.assertTrue(train[0].train().size() == 2, "Train should have 2 carts, got "
        + train[0].train().size());
  }

  /**
   * Every link points to a cart that links back on one side only, and to the current instance of
   * that cart once it is in the same level.
   */
  private static void assertConsistent(GameTestHelper helper, RollingStock[] train) {
    for (var stock : train) {
      for (var side : Side.values()) {
        var link = stock.linkAt(side).orElse(null);
        if (link == null) {
          continue;
        }
        var name = stock.entity().getName().getString() + " " + side;
        var level = (ServerLevel) stock.entity().level();
        helper.assertFalse(link.entity().isRemoved()
            && level.getEntity(link.entity().getUUID()) != null,
            name + " links to a removed cart whose new instance is in the same level");
        helper.assertTrue(link.isLinkedWith(stock), name + " is not linked back");
        helper.assertTrue(stock.linkAt(side.opposite()).orElse(null) != link,
            name + " links the same cart on both sides");
      }
    }
  }
}
