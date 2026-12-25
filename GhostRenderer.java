package com.macc.observer.render;

import com.macc.observer.config.ModConfig;
import com.macc.observer.placement.SupportedBlock;
import com.macc.observer.preview.PreviewManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class GhostRenderer {
    private static final Direction[] FACES =
            {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
    private static final Random RANDOM = Random.create();

    private GhostRenderer() {}

    public static void render(WorldRenderContext context) {
        PreviewManager.Preview preview = PreviewManager.current();
        MatrixStack matrices = context.matrixStack();
        if (preview == null || matrices == null) return;
        ModConfig c = ModConfig.get();
        MinecraftClient client = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();
        Vec3d camera = context.camera().getPos();
        BlockState state = preview.state();

        matrices.push();
        matrices.translate(preview.pos().getX() - camera.x, preview.pos().getY() - camera.y,
                preview.pos().getZ() - camera.z);

        if (state != null) {
            RenderLayer layer = TexturedRenderLayers.getEntityTranslucentCull();
            VertexConsumer buffer = consumers.getBuffer(layer);
            BakedModel model = client.getBlockRenderManager().getModel(state);
            matrices.push();
            matrices.translate(0.001, 0.001, 0.001);
            matrices.scale(0.998f, 0.998f, 0.998f);
            for (Direction face : FACES) {
                RANDOM.setSeed(42L);
                for (BakedQuad quad : model.getQuads(state, face, RANDOM)) {
                    buffer.quad(matrices.peek(), quad, 1f, 1f, 1f, c.ghostOpacity,
                            LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
                }
            }
            matrices.pop();
            consumers.draw(layer);
        }

        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        if (state == null) {
            WorldRenderer.drawBox(matrices, lines, 0, 0, 0, 1, 1, 1, 1f, 0.1f, 0.1f, 1f);
        } else if (state.contains(Properties.FACING)) {
            Direction facing = state.get(Properties.FACING);
            boolean observer = SupportedBlock.of(state.getBlock()) == SupportedBlock.OBSERVER;
            if (c.outline) WorldRenderer.drawBox(matrices, lines, 0, 0, 0, 1, 1, 1, 1f, 1f, 1f, 0.6f);
            // Observer: cyan = detection face, red = output. Others: green = front, grey = back.
            face(matrices, lines, facing, observer ? 0f : 0.2f, 1f, observer ? 1f : 0.2f);
            face(matrices, lines, facing.getOpposite(), observer ? 1f : 0.5f, observer ? 0.15f : 0.5f,
                    observer ? 0.15f : 0.5f);
            if (c.arrow) arrow(matrices, lines, observer ? facing.getOpposite() : facing);
        }
        consumers.draw(RenderLayer.getLines());
        matrices.pop();
    }

    private static void face(MatrixStack matrices, VertexConsumer lines, Direction d, float r, float g, float b) {
        double[] min = {0.08, 0.08, 0.08}, max = {0.92, 0.92, 0.92};
        int axis = d.getAxis().ordinal();
        double plane = d.getDirection() == Direction.AxisDirection.POSITIVE ? 1.01 : -0.01;
        min[axis] = plane;
        max[axis] = plane;
        WorldRenderer.drawBox(matrices, lines, min[0], min[1], min[2], max[0], max[1], max[2], r, g, b, 1f);
    }

    /** Arrow along the output direction (observer redstone output, piston head, item output). */
    private static void arrow(MatrixStack matrices, VertexConsumer lines, Direction d) {
        float x = d.getOffsetX(), y = d.getOffsetY(), z = d.getOffsetZ();
        float tx = 0.5f + x * 1.1f, ty = 0.5f + y * 1.1f, tz = 0.5f + z * 1.1f;
        line(matrices, lines, 0.5f, 0.5f, 0.5f, tx, ty, tz);
        for (Direction side : Direction.values()) {
            if (side.getAxis() == d.getAxis()) continue;
            line(matrices, lines, tx, ty, tz, tx - x * 0.2f + side.getOffsetX() * 0.15f,
                    ty - y * 0.2f + side.getOffsetY() * 0.15f, tz - z * 0.2f + side.getOffsetZ() * 0.15f);
        }
    }

    private static void line(MatrixStack matrices, VertexConsumer lines, float x1, float y1, float z1,
                             float x2, float y2, float z2) {
        MatrixStack.Entry e = matrices.peek();
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        lines.vertex(e, x1, y1, z1).color(1f, 0.85f, 0f, 1f).normal(e, dx / len, dy / len, dz / len);
        lines.vertex(e, x2, y2, z2).color(1f, 0.85f, 0f, 1f).normal(e, dx / len, dy / len, dz / len);
    }
}
