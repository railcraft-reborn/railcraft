package mods.railcraft.client.model;

import mods.railcraft.world.entity.vehicle.locomotive.Locomotive;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * Diesel locomotive model, based on the design by barty32.
 */
public class DieselLocomotiveModel extends HierarchicalModel<Locomotive> {

  private final ModelPart root;

  public DieselLocomotiveModel(ModelPart root) {
    super(RenderType::entityTranslucentCull);
    this.root = root;
  }

  public static LayerDefinition createBodyLayer(CubeDeformation deformation) {
    var mesh = new MeshDefinition();
    var root = mesh.getRoot();
    var pose = PartPose.offset(8, 8, 8);
    root.addOrReplaceChild("wheels",
        CubeListBuilder.create()
            .texOffs(1, 25)
            .addBox(-20, -5, -16, 23, 2, 16, deformation),
        pose);
    root.addOrReplaceChild("frame",
        CubeListBuilder.create()
            .texOffs(1, 1)
            .addBox(-21, -8, -17, 25, 3, 18, deformation),
        pose);
    root.addOrReplaceChild("cab",
        CubeListBuilder.create()
            .texOffs(74, 9)
            .addBox(-6, -21, -16, 6, 13, 16, deformation),
        pose);
    root.addOrReplaceChild("hood",
        CubeListBuilder.create()
            .texOffs(32, 46)
            .addBox(-20, -19, -11, 14, 11, 6, deformation),
        pose);
    root.addOrReplaceChild("light",
        CubeListBuilder.create()
            .texOffs(1, 55)
            .addBox(-21, -20, -10, 6, 4, 4, deformation),
        pose);
    root.addOrReplaceChild("engine",
        CubeListBuilder.create()
            .texOffs(73, 41)
            .addBox(-19, -18, -14, 13, 10, 12, deformation),
        pose);
    root.addOrReplaceChild("rear",
        CubeListBuilder.create()
            .texOffs(107, 3)
            .addBox(0, -19, -11, 3, 11, 6, deformation),
        pose);
    root.addOrReplaceChild("exhaustA",
        CubeListBuilder.create()
            .texOffs(23, 50)
            .addBox(0, -21, -14, 2, 11, 2, deformation)
            .texOffs(25, 46)
            .addBox(0.5F, -23, -13.5F, 1, 2, 1, deformation)
            .texOffs(18, 47)
            .addBox(-0.5F, -10, -13.5F, 2, 1, 1, deformation),
        pose);
    root.addOrReplaceChild("exhaustB",
        CubeListBuilder.create()
            .texOffs(23, 50)
            .addBox(0, -21, -4, 2, 11, 2, deformation)
            .texOffs(25, 46)
            .addBox(0.5F, -23, -3.5F, 1, 2, 1, deformation)
            .texOffs(18, 47)
            .addBox(-0.5F, -10, -3.5F, 2, 1, 1, deformation),
        pose);
    return LayerDefinition.create(mesh, 128, 64);
  }

  @Override
  public void setupAnim(Locomotive entity, float limbSwing, float limbSwingAmount,
      float ageInTicks, float netHeadYaw, float headPitch) {}

  @Override
  public ModelPart root() {
    return this.root;
  }
}
