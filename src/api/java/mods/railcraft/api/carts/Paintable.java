/*------------------------------------------------------------------------------
 Copyright (c) Railcraft Reborn, 2023+

 This work (the API) is licensed under the "MIT" License,
 see LICENSE.md for details.
 -----------------------------------------------------------------------------*/
package mods.railcraft.api.carts;

import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;

public interface Paintable {

  default int getPrimaryColor() {
    return CommonColors.TEXTURE_TINT_COLORS.pick(getPrimaryDyeColor());
  }

  default int getSecondaryColor() {
    return CommonColors.TEXTURE_TINT_COLORS.pick(getSecondaryDyeColor());
  }

  DyeColor getPrimaryDyeColor();

  DyeColor getSecondaryDyeColor();
}
