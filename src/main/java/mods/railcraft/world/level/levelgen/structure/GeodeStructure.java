package mods.railcraft.world.level.levelgen.structure;

import java.util.Optional;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class GeodeStructure extends Structure {

  private static final int BIOME_CHECK_RADIUS = 29;

  public GeodeStructure(StructureSettings settings) {
    super(settings);
  }

  @Override
  protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
    int x = context.chunkPos().getBlockX(9);
    int z = context.chunkPos().getBlockZ(9);

    if (!isSurroundedByDeepOcean(context, x, context.chunkGenerator().getSeaLevel(), z)) {
      return Optional.empty();
    }
    return onTopOfChunkCenter(context, Heightmap.Types.OCEAN_FLOOR_WG, (structurePiecesBuilder) -> {
      generatePieces(structurePiecesBuilder, context);
    });
  }

  private static boolean isSurroundedByDeepOcean(GenerationContext context, int x, int y, int z) {
    if (!isDeepOcean(context, QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z))) {
      return false;
    }

    int minX = QuartPos.fromBlock(x - BIOME_CHECK_RADIUS);
    int minY = QuartPos.fromBlock(y - BIOME_CHECK_RADIUS);
    int minZ = QuartPos.fromBlock(z - BIOME_CHECK_RADIUS);
    int maxX = QuartPos.fromBlock(x + BIOME_CHECK_RADIUS);
    int maxY = QuartPos.fromBlock(y + BIOME_CHECK_RADIUS);
    int maxZ = QuartPos.fromBlock(z + BIOME_CHECK_RADIUS);

    // One horizontal layer at a time, biomes mostly vary horizontally.
    for (int quartY = minY; quartY <= maxY; quartY++) {
      for (int quartZ = minZ; quartZ <= maxZ; quartZ++) {
        for (int quartX = minX; quartX <= maxX; quartX++) {
          if (!isDeepOcean(context, quartX, quartY, quartZ)) {
            return false;
          }
        }
      }
    }
    return true;
  }

  private static boolean isDeepOcean(GenerationContext context, int quartX, int quartY, int quartZ) {
    return context.biomeSource()
        .getNoiseBiome(quartX, quartY, quartZ, context.randomState().sampler())
        .is(BiomeTags.IS_DEEP_OCEAN);
  }

  private void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
    var chunkPos = context.chunkPos();
    var generator = context.chunkGenerator();
    var heightAccessor = context.heightAccessor();
    var random = context.random();
    var state = context.randomState();

    int x = chunkPos.getBlockX(random.nextInt(16));
    int z = chunkPos.getBlockZ(random.nextInt(16));
    int y = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR, heightAccessor, state);
    builder.addPiece(new GeodeStructurePiece(x, y - 6, z));
  }

  @Override
  public StructureType<?> type() {
    return RailcraftStructureTypes.GEODE.get();
  }
}
