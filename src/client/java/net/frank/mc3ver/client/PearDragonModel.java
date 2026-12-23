package net.frank.mc3ver.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * Zwei Körper mit denselben Teilen und derselben Bewegung. Jung: birnenförmiger Rumpf (hinten dick, vorn schmal), großer
 * Kopf, kurze Flügel. Ausgewachsen: tiefe Brust, langer Hals mit Blattkamm, kleiner Kopf, weite Schwingen, langer
 * Schwanz. Hörner sind Zweige, Flügel und Schwanzspitze Blätter.
 */
final class PearDragonModel extends EntityModel<PearDragonRenderState> {

    private static final float FLAP_SPEED = 0.7f;

    private final ModelPart head;
    // Nur der ausgewachsene Drache hat einen
    @Nullable
    private final ModelPart saddle;

    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart tail;
    private final ModelPart tailEnd;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;

    PearDragonModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        ModelPart body = root.getChild("body");
        this.saddle = body.hasChild("saddle") ? body.getChild("saddle") : null;
        this.leftWing = body.getChild("left_wing");
        this.rightWing = body.getChild("right_wing");
        this.tail = body.getChild("tail");
        this.tailEnd = tail.getChild("tail_end");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
    }

    static LayerDefinition createYoungLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5f, -3.5f, -1.0f, 7.0f, 7.0f, 6.0f)
                        .texOffs(26, 0)
                        .addBox(-2.5f, -2.5f, -6.0f, 5.0f, 5.0f, 5.0f),
                PartPose.offset(0.0f, 17.0f, 0.0f));
        body.addOrReplaceChild(
                "neck",
                CubeListBuilder.create().texOffs(46, 0).addBox(-1.5f, -5.0f, -1.5f, 3.0f, 5.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -0.5f, -4.5f, 0.4f, 0.0f, 0.0f));
        body.addOrReplaceChild(
                "left_wing",
                CubeListBuilder.create().texOffs(0, 30).addBox(0.0f, 0.0f, -4.0f, 11.0f, 0.0f, 8.0f),
                PartPose.offset(2.0f, -3.0f, -1.0f));
        body.addOrReplaceChild(
                "right_wing",
                CubeListBuilder.create().texOffs(0, 30).mirror().addBox(-11.0f, 0.0f, -4.0f, 11.0f, 0.0f, 8.0f),
                PartPose.offset(-2.0f, -3.0f, -1.0f));
        PartDefinition tail = body.addOrReplaceChild(
                "tail",
                CubeListBuilder.create().texOffs(0, 13).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 6.0f),
                PartPose.offset(0.0f, -0.5f, 4.5f));
        tail.addOrReplaceChild(
                "tail_end",
                CubeListBuilder.create()
                        .texOffs(0, 22)
                        .addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f)
                        .texOffs(18, 22)
                        .addBox(-2.5f, 0.0f, 5.0f, 5.0f, 0.0f, 5.0f),
                PartPose.offset(0.0f, 0.0f, 5.5f));

        PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(26, 10)
                        .addBox(-2.5f, -3.0f, -4.0f, 5.0f, 4.0f, 5.0f)
                        .texOffs(46, 8)
                        .addBox(-1.5f, -1.0f, -7.0f, 3.0f, 2.0f, 3.0f),
                PartPose.offset(0.0f, 12.0f, -6.0f));
        CubeListBuilder horn = CubeListBuilder.create().texOffs(46, 13).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f);
        head.addOrReplaceChild("left_horn", horn, PartPose.offsetAndRotation(1.5f, -2.5f, 0.0f, -0.5f, 0.0f, 0.3f));
        head.addOrReplaceChild("right_horn", horn, PartPose.offsetAndRotation(-1.5f, -2.5f, 0.0f, -0.5f, 0.0f, -0.3f));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(50, 13).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f);
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0f, 20.0f, -4.0f));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0f, 20.0f, -4.0f));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.5f, 20.0f, 3.0f));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.5f, 20.0f, 3.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition createGrownLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0f, -3.5f, -7.0f, 6.0f, 7.0f, 6.0f)
                        .texOffs(24, 0)
                        .addBox(-3.0f, -3.0f, -1.0f, 6.0f, 6.0f, 6.0f),
                PartPose.offset(0.0f, 15.0f, 0.0f));
        body.addOrReplaceChild(
                "neck",
                CubeListBuilder.create()
                        .texOffs(48, 0)
                        .addBox(-1.5f, -8.0f, -1.5f, 3.0f, 8.0f, 3.0f)
                        // Blattkamm im Nacken
                        .texOffs(102, 0)
                        .addBox(0.0f, -8.0f, 1.5f, 0.0f, 8.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -1.5f, -5.5f, 0.95f, 0.0f, 0.0f));
        // Sitz und Bauchgurt
        body.addOrReplaceChild(
                "saddle",
                CubeListBuilder.create()
                        .texOffs(0, 34)
                        .addBox(-3.0f, -4.5f, -2.0f, 6.0f, 1.0f, 5.0f)
                        .texOffs(22, 34)
                        .addBox(-3.0f, -3.0f, 0.0f, 6.0f, 6.0f, 2.0f, new CubeDeformation(0.25f)),
                PartPose.ZERO);
        body.addOrReplaceChild(
                "left_wing",
                CubeListBuilder.create().texOffs(0, 24).addBox(0.0f, 0.0f, -5.0f, 20.0f, 0.0f, 10.0f),
                PartPose.offset(2.5f, -3.0f, -4.0f));
        body.addOrReplaceChild(
                "right_wing",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(-20.0f, 0.0f, -5.0f, 20.0f, 0.0f, 10.0f),
                PartPose.offset(-2.5f, -3.0f, -4.0f));
        PartDefinition tail = body.addOrReplaceChild(
                "tail",
                CubeListBuilder.create().texOffs(0, 13).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 8.0f),
                PartPose.offset(0.0f, -0.5f, 4.5f));
        tail.addOrReplaceChild(
                "tail_end",
                CubeListBuilder.create()
                        .texOffs(22, 13)
                        .addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 8.0f)
                        .texOffs(42, 13)
                        .addBox(-3.5f, 0.0f, 7.0f, 7.0f, 0.0f, 7.0f),
                PartPose.offset(0.0f, 0.0f, 7.5f));

        PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(60, 0)
                        .addBox(-2.0f, -2.0f, -3.0f, 4.0f, 3.0f, 4.0f)
                        .texOffs(76, 0)
                        .addBox(-1.5f, -1.0f, -7.0f, 3.0f, 2.0f, 4.0f),
                PartPose.offset(0.0f, 9.0f, -11.5f));
        CubeListBuilder horn = CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -5.0f, -0.5f, 1.0f, 5.0f, 1.0f);
        head.addOrReplaceChild("left_horn", horn, PartPose.offsetAndRotation(1.3f, -1.5f, 0.0f, -0.9f, 0.0f, 0.3f));
        head.addOrReplaceChild("right_horn", horn, PartPose.offsetAndRotation(-1.3f, -1.5f, 0.0f, -0.9f, 0.0f, -0.3f));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(94, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f);
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0f, 18.0f, -5.0f));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0f, 18.0f, -5.0f));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0f, 18.0f, 3.0f));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0f, 18.0f, 3.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PearDragonRenderState state) {
        super.setupAnim(state);
        float spread = state.wingSpread;
        if (saddle != null) {
            saddle.visible = state.saddled;
        }
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;

        // Im Flug schlagen die Flügel, im Sitzen liegen sie schräg nach hinten am Rumpf
        float flap = Mth.sin(state.ageInTicks * FLAP_SPEED) * 0.7f - 0.1f;
        leftWing.yRot = Mth.lerp(spread, -1.0f, 0.0f);
        leftWing.zRot = Mth.lerp(spread, 0.35f, flap);
        rightWing.yRot = -leftWing.yRot;
        rightWing.zRot = -leftWing.zRot;

        float sway = Mth.sin(state.ageInTicks * 0.1f) * 0.2f;
        tail.yRot = sway;
        tailEnd.yRot = sway * 1.5f;
        tail.xRot = Mth.lerp(spread, -0.35f, -0.1f);
        tailEnd.xRot = Mth.lerp(spread, 0.3f, -0.1f);

        float walk = Mth.cos(state.walkAnimationPos * 0.9f) * state.walkAnimationSpeed * (1.0f - spread);
        float tucked = spread * 0.9f;
        leftFrontLeg.xRot = walk + tucked;
        rightFrontLeg.xRot = -walk + tucked;
        leftHindLeg.xRot = -walk + tucked;
        rightHindLeg.xRot = walk + tucked;
    }
}
