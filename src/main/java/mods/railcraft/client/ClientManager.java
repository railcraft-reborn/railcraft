package mods.railcraft.client;

import java.net.URI;
import java.util.List;
import java.util.Set;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import com.mojang.math.Axis;
import dev.lambdaurora.lambdynlights.api.DynamicLightHandlers;
import mods.railcraft.RailcraftConfig;
import mods.railcraft.Translations;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.api.signal.SignalAspect;
import mods.railcraft.api.signal.SignalUtil;
import mods.railcraft.client.color.item.RailcraftItemTintSources;
import mods.railcraft.client.gui.screen.inventory.RailcraftMenuScreens;
import mods.railcraft.client.model.RailcraftLayerDefinitions;
import mods.railcraft.client.particle.RailcraftParticleProviders;
import mods.railcraft.client.renderer.ShuntingAuraRenderer;
import mods.railcraft.client.renderer.blockentity.RailcraftBlockEntityRenderers;
import mods.railcraft.client.renderer.blockentity.VoidChestRenderer;
import mods.railcraft.client.renderer.entity.RailcraftEntityRenderers;
import mods.railcraft.client.renderer.item.RailcraftSpecialModelRenderers;
import mods.railcraft.client.renderer.item.SteamEngineItemRenderer;
import mods.railcraft.client.renderer.item.VoidChestItemRenderer;
import mods.railcraft.integrations.jei.JeiRecipeSync;
import mods.railcraft.integrations.patchouli.Patchouli;
import mods.railcraft.network.to_server.SetLocomotiveByKeyMessage;
import mods.railcraft.network.to_server.SleepInBedMinecartMessage;
import mods.railcraft.world.entity.RailcraftEntityTypes;
import mods.railcraft.world.entity.vehicle.BedMinecart;
import mods.railcraft.world.item.GogglesItem;
import mods.railcraft.world.item.component.RailcraftDataComponents;
import mods.railcraft.world.item.crafting.RailcraftRecipeTypes;
import mods.railcraft.world.level.block.ForceTrackEmitterBlock;
import mods.railcraft.world.level.block.RailcraftBlocks;
import mods.railcraft.world.level.block.track.ForceTrackBlock;
import mods.railcraft.world.level.material.RailcraftFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterBlockModelsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.VersionChecker;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import vazkii.patchouli.api.PatchouliAPI;

public class ClientManager {

  private static final ShuntingAuraRenderer shuntingAuraRenderer = new ShuntingAuraRenderer();

  public static void init(IEventBus modEventBus) {
    modEventBus.addListener(ClientManager::handleClientSetup);
    modEventBus.addListener(ClientManager::handleBlockColors);
    modEventBus.addListener(ClientManager::handleRegisterLayerDefinitions);
    modEventBus.addListener(ClientManager::handleKeyRegister);
    modEventBus.addListener(ClientManager::handleClientExtensions);
    modEventBus.addListener(ClientManager::handleFluidModels);
    modEventBus.addListener(ClientManager::handleSpecialBlockRenderers);
    NeoForge.EVENT_BUS.register(ClientManager.class);

    RailcraftMenuScreens.register(modEventBus);
    RailcraftParticleProviders.register(modEventBus);
    RailcraftEntityRenderers.register(modEventBus);
    RailcraftBlockEntityRenderers.register(modEventBus);
    RailcraftSpecialModelRenderers.register(modEventBus);
    RailcraftItemTintSources.register(modEventBus);

    SignalUtil._setTuningAuraHandler(new TuningAuraHandlerImpl());
  }

  public static ShuntingAuraRenderer getShuntingAuraRenderer() {
    return shuntingAuraRenderer;
  }

  // ================================================================================
  // Mod Events
  // ================================================================================

  private static void handleClientSetup(FMLClientSetupEvent event) {
    if (ModList.get().isLoaded(PatchouliAPI.MOD_ID)) {
      Patchouli.setup();
    }
    if (ModList.get().isLoaded("sodiumdynamiclights")) {
      DynamicLightHandlers.registerDynamicLightHandler(RailcraftEntityTypes.CREATIVE_LOCOMOTIVE.get(),
          loco -> loco.isRunning() ? 12 : 0);
      DynamicLightHandlers.registerDynamicLightHandler(RailcraftEntityTypes.ELECTRIC_LOCOMOTIVE.get(),
          loco -> loco.isRunning() ? Math.round(loco.getLightLevel()) : 0);
      DynamicLightHandlers.registerDynamicLightHandler(RailcraftEntityTypes.DIESEL_LOCOMOTIVE.get(),
          loco -> loco.isRunning() ? 12 : 0);
    }
  }

  private static void handleBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
    event.register(List.of(new BlockTintSource() {
      @Override
      public int color(BlockState state) {
        return MapColor.DYE_TO_DEFAULT_COLOR.pick(state.getValue(ForceTrackEmitterBlock.COLOR)).col;
      }

      @Override
      public Set<Property<?>> relevantProperties() {
        return Set.of(ForceTrackEmitterBlock.COLOR);
      }
    }), RailcraftBlocks.FORCE_TRACK_EMITTER.get());

    event.register(List.of(new BlockTintSource() {
      @Override
      public int color(BlockState state) {
        return MapColor.DYE_TO_DEFAULT_COLOR.pick(state.getValue(ForceTrackBlock.COLOR)).col;
      }

      @Override
      public Set<Property<?>> relevantProperties() {
        return Set.of(ForceTrackBlock.COLOR);
      }
    }), RailcraftBlocks.FORCE_TRACK.get());

    event.register(List.of(new BlockTintSource() {
      @Override
      public int color(BlockState state) {
        return GrassColor.get(0.5D, 1.0D);
      }

      @Override
      public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return BiomeColors.getAverageGrassColor(level, pos);
      }
    }), RailcraftBlocks.ABANDONED_TRACK.get());
  }

  private static void handleRegisterLayerDefinitions(
      EntityRenderersEvent.RegisterLayerDefinitions event) {
    RailcraftLayerDefinitions.createRoots(event::registerLayerDefinition);
  }

  private static void handleKeyRegister(RegisterKeyMappingsEvent event) {
    for (var keyBinding : KeyBinding.values()) {
      event.register(keyBinding.getKeyMapping());
    }
    event.registerCategory(RailcraftKeyMappingCategory.DEFAULT);
  }

  private static void handleClientExtensions(RegisterClientExtensionsEvent event) {
    event.registerBlock(new IClientBlockExtensions() {
      @Override
      public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos,
          ParticleEngine particleEngine) {
        return true;
      }

      @Override
      public boolean addHitEffects(BlockState state, Level level, BlockPos pos, Direction face,
          ParticleEngine particleEngine) {
        return true;
      }
    }, RailcraftBlocks.RITUAL.get());

    event.registerFluid(new IClientFluidExtensions() {

      @Override
      public void modifyFogColor(Camera camera, float partialTick,
          ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
        var x = Integer.parseInt("6A", 16) / 255f;
        var y = Integer.parseInt("62", 16) / 255f;
        var z = Integer.parseInt("00", 16) / 255f;
        fluidFogColor.set(x, y, z, fluidFogColor.w());
      }

      @Override
      public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment,
          float renderDistance, float partialTick, FogData fogData) {
        fogData.renderDistanceStart = 0;
        fogData.renderDistanceEnd = 3f;
      }
    }, RailcraftFluids.CREOSOTE.get());
  }

  private static void handleFluidModels(RegisterFluidModelsEvent event) {
    var steamTexture = new Material(RailcraftConstants.id("block/steam_still"));
    event.register(RailcraftFluids.STEAM, new FluidModel.Unbaked(steamTexture, steamTexture, null,
        FluidTintSources.constant(0xFFF5F5F5)));

    event.register(RailcraftFluids.CREOSOTE, new FluidModel.Unbaked(
        new Material(Identifier.withDefaultNamespace("block/water_still")),
        new Material(Identifier.withDefaultNamespace("block/water_flow")),
        null,
        FluidTintSources.constant(0xFF6A6200)));
  }

  private static void handleSpecialBlockRenderers(RegisterBlockModelsEvent event) {
    event.register(
        BuiltInBlockModels.special(
            new VoidChestItemRenderer.Unbaked(VoidChestRenderer.VOID_CHEST.texture())),
        RailcraftBlocks.VOID_CHEST.get());
    for (var block : List.of(RailcraftBlocks.HOBBYIST_STEAM_ENGINE.get(),
        RailcraftBlocks.COMMERCIAL_STEAM_ENGINE.get(),
        RailcraftBlocks.INDUSTRIAL_STEAM_ENGINE.get())) {
      event.register(
          BuiltInBlockModels.special(new SteamEngineItemRenderer.Unbaked(block.getTier())),
          block);
    }
  }

  // ================================================================================
  // NeoForge Events
  // ================================================================================

  @SubscribeEvent
  static void handleClientTick(ClientTickEvent.Pre event) {
    if (Minecraft.getInstance().level != null && !Minecraft.getInstance().isPaused()) {
      SignalAspect.tickBlinkState();
    }
  }

  @SubscribeEvent
  static void handleRenderWorldLast(RenderLevelStageEvent.AfterOpaqueFeatures event) {
    var gizmos = new SimpleGizmoCollector();
    try (var ignored = Gizmos.withCollector(gizmos)) {
      shuntingAuraRenderer.render(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }
    Minecraft.getInstance().levelRenderer.addMainThreadGizmos(gizmos.drainGizmos());
  }

  @SubscribeEvent
  static void handleClientLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
    shuntingAuraRenderer.clearCarts();
    JeiRecipeSync.clearAll();
  }

  @SuppressWarnings("unused")
  @SubscribeEvent
  static void handleClientLoggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
    var modInfo = ModList.get().getModFileById(RailcraftConstants.ID).getMods().getFirst();
    var result = VersionChecker.getResult(modInfo);
    var versionStatus = result.status();

    if (versionStatus.shouldDraw()) {
      var newVersion = result.target().toString();
      var modUrl = modInfo.getModURL().orElseThrow().toString();
      var message = Component.literal(RailcraftConstants.NAME + ": ").withStyle(ChatFormatting.GREEN)
          .append(Component.literal(
              "A new version (%s) is available to download.".formatted(newVersion))
              .withStyle(style -> style
                  .withColor(ChatFormatting.WHITE)
                  .withUnderlined(true)
                  .withClickEvent(new ClickEvent.OpenUrl(URI.create(modUrl)))));
      event.getPlayer().sendSystemMessage(message);
    }

    var qualifier = modInfo.getVersion().getQualifier();
    boolean isSnapshot = qualifier != null && qualifier.equals("snapshot");
    boolean isBeta = Boolean.parseBoolean(
        String.valueOf(modInfo.getModProperties().getOrDefault("beta", "false")));
    boolean showMessageBeta = isBeta && RailcraftConfig.CLIENT.showBetaMessage.get();
    if (DevUtil.IS_RUNNING_IN_IDE || isSnapshot || showMessageBeta) {
      var type = isSnapshot ? "development" : "beta";
      var issueUrl = ((ModFileInfo) (modInfo.getOwningFile())).getIssueURL().toString();
      var message = CommonComponents.joinLines(
          Component.literal("You are using a %s version of %s.".formatted(type, RailcraftConstants.NAME))
              .withStyle(ChatFormatting.RED),
          /*Component.literal("- World saves are not stable and may break between versions.")
              .withStyle(ChatFormatting.GRAY),*/
          /*Component.literal("- Features might be missing or only partially implemented.")
              .withStyle(ChatFormatting.GRAY),*/
          /*Component.literal("You have been warned.")
              .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC),*/
          Component.literal("Bug reports are welcome at our issue tracker.")
              .withStyle(style -> style
                  .withColor(ChatFormatting.GREEN)
                  .withUnderlined(true)
                  .withClickEvent(new ClickEvent.OpenUrl(URI.create(issueUrl)))),
          Component.literal("- Sm0keySa1m0n, Edivad99")
              .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
      event.getPlayer().sendSystemMessage(message);
    }

    var minecartImprovedFeatureFlag =
        event.getPlayer().level().enabledFeatures().contains(FeatureFlags.MINECART_IMPROVEMENTS);
    if (minecartImprovedFeatureFlag) {
      var message = CommonComponents.joinLines(
          Component.literal("The 'Minecart Improvements' experiment is enabled.")
              .withStyle(ChatFormatting.GOLD, ChatFormatting.UNDERLINE),
          Component.literal("Some Railcraft features may not work as intended.")
              .withStyle(ChatFormatting.YELLOW)
      );
      event.getPlayer().sendSystemMessage(message);
    }
  }

  @SubscribeEvent
  static void handleItemTooltip(ItemTooltipEvent event) {
    var itemStack = event.getItemStack();
    var clickToCraft = itemStack.getOrDefault(RailcraftDataComponents.CLICK_TO_CRAFT, false);
    if (clickToCraft) {
      event.getToolTip().add(Component.translatable(Translations.Tips.CLICK_TO_CRAFT)
          .withStyle(ChatFormatting.YELLOW));
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  static void handleRenderPlayerPre(RenderPlayerEvent.Pre<?> event) {
    var cart = getSleepingBedMinecart(event.getRenderState());
    if (cart != null) {
      // Without a bed block the player lies along its body rotation, so we make it lie towards
      // west and then we align it with the cart, center it and lift it over the ends of the cart.
      var renderState = event.getRenderState();
      renderState.bodyRot = 0;
      renderState.yRot = 0;
      var poseStack = event.getPoseStack();
      poseStack.pushPose();
      var yaw = Mth.rotLerp(event.getPartialTick(), cart.yRotO, cart.getYRot());
      poseStack.rotateDegrees(Axis.YP, 180 - yaw);
      var height = cart.getFirstPassenger().getDimensions(Pose.STANDING).height();
      poseStack.translate(height / 2, 0.625F, 0);
    }
  }

  @SubscribeEvent
  static void handleRenderPlayerPost(RenderPlayerEvent.Post<?> event) {
    if (getSleepingBedMinecart(event.getRenderState()) != null) {
      event.getPoseStack().popPose();
    }
  }

  @Nullable
  private static BedMinecart getSleepingBedMinecart(AvatarRenderState renderState) {
    var level = Minecraft.getInstance().level;
    if (level == null || !renderState.hasPose(Pose.SLEEPING)) {
      return null;
    }
    var entity = level.getEntity(renderState.id);
    return entity != null && entity.getVehicle() instanceof BedMinecart cart ? cart : null;
  }

  @SubscribeEvent
  static void handleRecipesReceived(RecipesReceivedEvent event) {
    JeiRecipeSync.setBlastFurnaceRecipes(
        event.getRecipeMap().byType(RailcraftRecipeTypes.BLASTING.get()));
    JeiRecipeSync.setRollingRecipes(
        event.getRecipeMap().byType(RailcraftRecipeTypes.ROLLING.get()));
    JeiRecipeSync.setCokingRecipes(
        event.getRecipeMap().byType(RailcraftRecipeTypes.COKING.get()));
    JeiRecipeSync.setCrushingRecipes(
        event.getRecipeMap().byType(RailcraftRecipeTypes.CRUSHING.get()));
  }

  @SubscribeEvent
  static void handleKeyInput(InputEvent.Key event) {
    var player = Minecraft.getInstance().player;
    if (player == null) {
      return;
    }
    if (Minecraft.getInstance().gui.screen() instanceof ChatScreen) {
      return;
    }

    if (KeyBinding.CHANGE_AURA.consumeClick()) {
      GogglesItem.changeAuraByKey(player);
    }
    if (KeyBinding.SLEEP.consumeClick() && player.getVehicle() instanceof BedMinecart) {
      ClientPacketDistributor.sendToServer(new SleepInBedMinecartMessage());
    }
    // Locomotive Keybindings
    if (!(player.getVehicle() instanceof Minecart)) {
      return;
    }
    if (KeyBinding.REVERSE.consumeClick()) {
      ClientPacketDistributor.sendToServer(
          new SetLocomotiveByKeyMessage(SetLocomotiveByKeyMessage.LocomotiveKeyBinding.REVERSE));
    }
    if (KeyBinding.FASTER.consumeClick()) {
      ClientPacketDistributor.sendToServer(
          new SetLocomotiveByKeyMessage(SetLocomotiveByKeyMessage.LocomotiveKeyBinding.FASTER));
    }
    if (KeyBinding.SLOWER.consumeClick()) {
      ClientPacketDistributor.sendToServer(
          new SetLocomotiveByKeyMessage(SetLocomotiveByKeyMessage.LocomotiveKeyBinding.SLOWER));
    }
    if (KeyBinding.MODE_CHANGE.consumeClick()) {
      ClientPacketDistributor.sendToServer(
          new SetLocomotiveByKeyMessage(SetLocomotiveByKeyMessage.LocomotiveKeyBinding.MODE_CHANGE));
    }
    if (KeyBinding.WHISTLE.consumeClick()) {
      ClientPacketDistributor.sendToServer(
          new SetLocomotiveByKeyMessage(SetLocomotiveByKeyMessage.LocomotiveKeyBinding.WHISTLE));
    }
  }
}
