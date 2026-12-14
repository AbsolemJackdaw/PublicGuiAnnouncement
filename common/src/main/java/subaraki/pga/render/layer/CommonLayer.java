package subaraki.pga.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import subaraki.pga.capability.IPGAState;
import subaraki.pga.config.Config;
import subaraki.pga.mod.Constants;

public class CommonLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final Identifier CLOUD = Identifier.fromNamespaceAndPath(Constants.MODID, "textures/gui/cloud.png");
    private static final float PIXELSCALE = 1f / 16f;
    private static final float TEXTURESCALE = 1 / 255f;

    public CommonLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState avatarRenderState, float v, float v1) {

        if (Minecraft.getInstance().gui.screen() instanceof InventoryScreen
                || Minecraft.getInstance().gui.screen() instanceof CreativeModeInventoryScreen) {
            return;
        }

        if (avatarRenderState instanceof IPGAState state)
            state.pga$getDataOptional().ifPresent(data -> {
                if (data.getClientScreen() != null) {
                    Identifier resLoc = data.lookupResloc();

                    if (resLoc != null) {
                        int gX = (data.getClientScreen().getSizeX());
                        int gY = (data.getClientScreen().getSizeY());

                        int tX = (data.getClientScreen().getTexX());
                        int tY = (data.getClientScreen().getTexY());

                        stack.pushPose();

                        if (Config.renderDefault()) {
                            getParentModel().getHead().translateAndRotate(stack);
                        } else {
                            // undo body rotation. render independant of player rotation
                            float f = Mth.rotLerp(avatarRenderState.walkAnimationPos, avatarRenderState.bodyRot, avatarRenderState.bodyRot);
                            stack.rotate(Axis.YP.rotationDegrees(180.0F - f));
                        }

                        if (Config.renderDefault()) {
                            float headToCenterOffset = 4 * PIXELSCALE;
                            float centerX = (gX / 2.0F) * TEXTURESCALE;
                            float centerY = (gY / 2.0F) * TEXTURESCALE;
                            float translateX = centerX * PIXELSCALE;
                            float translateY = -centerY - headToCenterOffset;
                            float translateZ = -12 * PIXELSCALE;

                            stack.translate(centerX, translateY, translateZ);
                            stack.scale(TEXTURESCALE, TEXTURESCALE, TEXTURESCALE);
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(resLoc), (pose, vertexConsumer) ->
                                    renderOnFace(pose, vertexConsumer, gX, gY, tX, tY, lightCoords));

                        } else {

                            if (Minecraft.getInstance().getCameraEntity() != null)
                                if (!Config.FOLLOW_BUBBLE.equals(Config.Bubble.NONE))
                                    rotateToCamera(stack, avatarRenderState.x, avatarRenderState.y, avatarRenderState.z);

                            stack.translate(PIXELSCALE * 8, PIXELSCALE * -30f, 0);

                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(CLOUD), (pose, vertex) -> {
                                renderCloud(pose, vertex, lightCoords);
                            });
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(resLoc), (pose, vertex) -> {
                                renderScreenAroundCloud(pose, vertex, gX, gY, tX, tY, lightCoords, true);
                            });
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(resLoc), (pose, vertex) -> {
                                renderScreenAroundCloud(pose, vertex, gX, gY, tX, tY, lightCoords, false);
                            });
                        }
                        stack.popPose();
                    }
                }
            });
    }

    private void renderCloud(PoseStack.Pose pose, VertexConsumer vertex, int packedLight) {
        pose.scale(TEXTURESCALE, TEXTURESCALE, TEXTURESCALE);
        blitRect(pose, vertex, packedLight, OverlayTexture.NO_OVERLAY, 255, 255, 255, 255, false);
    }

    private void renderScreenAroundCloud(PoseStack.Pose pose, VertexConsumer vertex, float gX, float gY, int tX, int tY, int packedLight, boolean mirrored) {
        //calculate difference between texture and ui size to correctly translate blit image.
        var difX = tX - gX;
        var centerX = tX + difX;
        var difY = tY - gY;
        var centerY = tY + difY;
        //subtract difference from cloud size to find true center of image.
        pose.translate((255f - centerX) / 2f * TEXTURESCALE, (255f - centerY) / 2f * TEXTURESCALE, 0);

        //scale ui inside cloud so it fits
        var scale = Config.bubbleUIscale;
        pose.translate(-(tX * ((1 - scale) / 2) * TEXTURESCALE), (tY * ((1 - scale) / 2) * TEXTURESCALE), mirrored ? -0.02f : 0.02f);
        pose.scale(scale, scale, 1);

        //downscale to factual pixel size, based off of cloud texture base (255f)
        pose.scale(TEXTURESCALE, TEXTURESCALE, TEXTURESCALE);

        blitRect(pose, vertex, packedLight, OverlayTexture.NO_OVERLAY, gX, gY, tX, tY, mirrored);
    }

    protected static void blitRect(PoseStack.Pose pose, VertexConsumer builder, int packedLight, int overlay, float width, float height, int tWidth, int tHeight, boolean mirrored) {

        float tx0 = 0;
        float ty0 = 0;
        float tx1 = width / tWidth;
        float ty1 = height / tHeight;

        float x1 = -width;
        float y1 = height;

        if (mirrored) {
            float temp = tx0;
            tx0 = tx1;
            tx1 = temp;
        }

        Matrix4f matrix = pose.pose();
        builder.addVertex(matrix, 0, y1, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(tx0, ty1).setOverlay(overlay).setLight(packedLight).setNormal(pose, 0, 0, 1);
        builder.addVertex(matrix, x1, y1, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(tx1, ty1).setOverlay(overlay).setLight(packedLight).setNormal(pose, 0, 0, 1);
        builder.addVertex(matrix, x1, 0, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(tx1, ty0).setOverlay(overlay).setLight(packedLight).setNormal(pose, 0, 0, 1);
        builder.addVertex(matrix, 0, 0, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(tx0, ty0).setOverlay(overlay).setLight(packedLight).setNormal(pose, 0, 0, 1);

    }

    private void renderOnFace(PoseStack.Pose stack, VertexConsumer vertex, float gX, float gY, int tX, int tY, int packedLight) {
        blitRect(stack, vertex, packedLight, OverlayTexture.NO_OVERLAY, gX, gY, tX, tY, false);
    }

    private void rotateToCamera(PoseStack stack, double x, double y, double z) {
        float off = 1 / 255f;
        stack.translate(off, 0, 0);
        if (Config.FOLLOW_BUBBLE.equals(Config.Bubble.PLAYER)) {
            Vec3 cam = Minecraft.getInstance().getCameraEntity().position();
            Vec3 player = new Vec3(x, y, z);
            float rotY = (float) Math.atan2((cam.x - player.x), (cam.z - player.z));
            stack.rotate(Axis.YP.rotation(-rotY));
        } else if (Config.FOLLOW_BUBBLE.equals(Config.Bubble.CAMERA)) {
            float rotY = Minecraft.getInstance().getCameraEntity().getYRot();
            stack.rotate(Axis.YP.rotationDegrees(rotY));
        }
        stack.translate(-off, 0, 0);
    }
}