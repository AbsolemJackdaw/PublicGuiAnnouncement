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
    private static final float WORLDSCALE = 1f / 16f;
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
                        int guiSizeX = (data.getClientScreen().getSizeX());
                        int guiSizeY = (data.getClientScreen().getSizeY());

                        int texSizeX = (data.getClientScreen().getTexX());
                        int texSizeY = (data.getClientScreen().getTexY());

                        stack.pushPose();

                        if (Config.renderDefault()) {
                            getParentModel().getHead().translateAndRotate(stack);
                        } else {
                            // undo body rotation. render independant of player rotation
                            float f = Mth.rotLerp(avatarRenderState.walkAnimationPos, avatarRenderState.bodyRot, avatarRenderState.bodyRot);
                            stack.rotate(Axis.YP.rotationDegrees(180.0F - f));
                        }

                        if (Config.renderDefault()) {
                            float headToCenterOffset = 4 * WORLDSCALE;
                            float centerX = (guiSizeX / 2.0F) * TEXTURESCALE;
                            float centerY = -(guiSizeY / 2.0F) * TEXTURESCALE - headToCenterOffset;
                            float translateZ = -12 * WORLDSCALE;
                            stack.translate(centerX, centerY, translateZ);
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(resLoc), (pose, vertexConsumer) ->
                                    blitRect(pose, vertexConsumer, lightCoords, guiSizeX, guiSizeY, texSizeX, texSizeY, false));

                        } else {
                            if (Minecraft.getInstance().getCameraEntity() != null)
                                if (!Config.FOLLOW_BUBBLE.equals(Config.Bubble.NONE))
                                    rotateToCamera(stack, avatarRenderState.x, avatarRenderState.y, avatarRenderState.z);
                            //translate to above head
                            stack.translate(WORLDSCALE * 8, WORLDSCALE * -30f, 0);

                            //render cloud
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(CLOUD), (pose, vertex) -> {
                                blitRect(pose, vertex, lightCoords, 255, 255, 255, 255, false);
                            });
                            //render ui in front and in back of cloud
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(resLoc), (pose, vertex) -> {
                                renderScreenAroundCloud(pose, vertex, guiSizeX, guiSizeY, texSizeX, texSizeY, lightCoords, true);
                            });
                            submitNodeCollector.submitCustomGeometry(stack, RenderTypes.entityCutout(resLoc), (pose, vertex) -> {
                                renderScreenAroundCloud(pose, vertex, guiSizeX, guiSizeY, texSizeX, texSizeY, lightCoords, false);
                            });
                        }
                        stack.popPose();
                    }
                }
            });
    }

    private void renderScreenAroundCloud(PoseStack.Pose pose, VertexConsumer vertex, float gX, float gY, int tX, int tY, int packedLight, boolean mirrored) {
        var uiScale = Config.bubbleUIscale;
        var cloudCenter = 255f / 2f * TEXTURESCALE;
        //offset x and y by the ui size difference of cloud size and texture size
        var offsetX = (tX * (3 - uiScale) - gX) / 2f * TEXTURESCALE;
        var offsetY = (tY * (1 + uiScale) - gY) / 2f * TEXTURESCALE;

        pose.translate(cloudCenter - offsetX, cloudCenter - offsetY, mirrored ? -0.02f : 0.02f);
        pose.scale(uiScale, uiScale, 1);

        blitRect(pose, vertex, packedLight, gX, gY, tX, tY, mirrored);
    }

    protected static void blitRect(PoseStack.Pose pose, VertexConsumer builder, int packedLight, float width, float height, int tWidth, int tHeight, boolean mirrored) {
        float uvX0 = 0;
        float uvY0 = 0;
        float uvX1 = width / tWidth;
        float uvY1 = height / tHeight;

        float vertexX = -width * TEXTURESCALE;
        float vertexY = height * TEXTURESCALE;
        float vertexO = 0;
        if (mirrored) {
            float temp = uvX0;
            uvX0 = uvX1;
            uvX1 = temp;
        }

        Matrix4f matrix = pose.pose();
        builder.addVertex(matrix, vertexO, vertexY, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(uvX0, uvY1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0, 0, 1);
        builder.addVertex(matrix, vertexX, vertexY, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(uvX1, uvY1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0, 0, 1);
        builder.addVertex(matrix, vertexX, vertexO, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(uvX1, uvY0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0, 0, 1);
        builder.addVertex(matrix, vertexO, vertexO, 0.0f).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(uvX0, uvY0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0, 0, 1);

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