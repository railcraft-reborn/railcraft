package mods.railcraft.world.item.crafting;

import java.util.List;
import java.util.Objects;
import com.mojang.serialization.MapCodec;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.world.item.RailcraftItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import vazkii.patchouli.api.PatchouliAPI;

public class PatchouliBookCrafting extends ShapelessRecipe {

  private static final Identifier BOOK_ID = RailcraftConstants.id("guide_book");

  private static final PatchouliBookCrafting INSTANCE = new PatchouliBookCrafting();
  private static final MapCodec<ShapelessRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
  private static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> STREAM_CODEC =
      StreamCodec.unit(INSTANCE);
  public static final RecipeSerializer<ShapelessRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  public PatchouliBookCrafting() {
    super(new Recipe.CommonInfo(true),
        new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
        Objects.requireNonNull(PatchouliAPI.get().getBookStackTemplate(BOOK_ID)),
        List.of(Ingredient.of(Items.BOOK), Ingredient.of(RailcraftItems.IRON_CROWBAR.get())));
  }

  @Override
  public RecipeSerializer<ShapelessRecipe> getSerializer() {
    return SERIALIZER;
  }
}
