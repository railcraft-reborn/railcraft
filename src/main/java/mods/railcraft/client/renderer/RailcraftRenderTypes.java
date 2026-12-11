package mods.railcraft.client.renderer;

import java.util.function.Function;
import mods.railcraft.api.core.RailcraftConstants;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class RailcraftRenderTypes {

  private static final RenderSetup POSITION_COLOR_LIGHTMAP_SETUP =
      RenderSetup.nonOitBuilder(RenderPipelines.OUTLINE_CULL)
          .useLightmap()
          .createRenderSetup();

  public static final RenderType POSITION_COLOR_LIGHTMAP = RenderType.create(
      RailcraftConstants.id("leash").toString(),
      POSITION_COLOR_LIGHTMAP_SETUP);

  private static final Function<Identifier, RenderType> ENTITY_TRANSLUCENT_CULL = Util.memoize(
      texture -> RenderType.create(
          RailcraftConstants.id("entity_translucent_cull").toString(),
          RenderSetup.nonOitBuilder(RenderPipelines.entity(
              new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT_CULL, null)))
              .withTexture("Sampler0", texture)
              .useLightmap()
              .useOverlay()
              .affectsCrumbling()
              .sortOnUpload()
              .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
              .createRenderSetup()));

  /**
   * Like {@link net.minecraft.client.renderer.rendertype.RenderTypes#entityTranslucent} but with
   * back faces culled, so the inside of see-through models isn't drawn over the outside.
   */
  public static RenderType entityTranslucentCull(Identifier texture) {
    return ENTITY_TRANSLUCENT_CULL.apply(texture);
  }
}
