package mods.railcraft.data.tags;

import java.util.concurrent.CompletableFuture;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.tags.RailcraftTags;
import mods.railcraft.world.level.material.RailcraftFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.neoforged.neoforge.common.Tags;

public class RailcraftFluidTagsProvider extends FluidTagsProvider {

  public RailcraftFluidTagsProvider(PackOutput packOutput,
      CompletableFuture<HolderLookup.Provider> registries) {
    super(packOutput, registries, RailcraftConstants.ID);
  }

  @Override
  protected void addTags(HolderLookup.Provider registries) {
    this.tag(RailcraftTags.Fluids.STEAM)
        .add(RailcraftFluids.STEAM.get());
    this.tag(Tags.Fluids.GASEOUS)
        .add(RailcraftFluids.STEAM.get());
    this.tag(RailcraftTags.Fluids.CREOSOTE)
        .add(RailcraftFluids.CREOSOTE.get());
    this.tag(RailcraftTags.Fluids.DIESEL_LOCOMOTIVE_FUEL)
        .addOptionalTag(RailcraftTags.Fluids.DIESEL)
        .addOptionalTag(RailcraftTags.Fluids.BIODIESEL)
        .addOptionalTag(RailcraftTags.Fluids.ETHENE);
  }
}
