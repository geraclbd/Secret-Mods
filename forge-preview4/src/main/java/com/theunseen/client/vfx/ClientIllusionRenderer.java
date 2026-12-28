package com.theunseen.client.vfx;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.config.ModConfig;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * Purely client-side temporary visual illusions (ZERO world block changes, ZERO OS effects):
 * - ILLUSION_EYES: watching eyes on walls/trees/cave stone that vanish when approached (<3.5m)
 * - ILLUSION_FALSE_BLOCKS: temporary dark fractured cubes from The Error
 * - ILLUSION_SHADOW_TREES: distant tall tree silhouettes for The Rootborn's Moving Forest
 * Uses fixed-size pooled arrays for ZERO per-frame heap allocations inside render().
 */
@OnlyIn(Dist.CLIENT)
public final class ClientIllusionRenderer {

    public static final ResourceLocation ILLUSION_EYE_TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/vfx/illusion_eye.png");

    private static final int POOL_SIZE = 48;

    private static final boolean[] ACTIVE = new boolean[POOL_SIZE];
    private static final int[] TYPE = new int[POOL_SIZE];
    private static final double[] POS_X = new double[POOL_SIZE];
    private static final double[] POS_Y = new double[POOL_SIZE];
    private static final double[] POS_Z = new double[POOL_SIZE];
    private static final int[] AUX = new int[POOL_SIZE];
    private static final int[] TICKS_LEFT = new int[POOL_SIZE];
    private static final int[] MAX_TICKS = new int[POOL_SIZE];
    private static int writeCursor = 0;

    private ClientIllusionRenderer() {
    }

    public static void addFromPacket(WorldIllusionPacket packet) {
        if (packet == null || packet.entries == null || packet.entries.isEmpty()) {
            return;
        }
        List<WorldIllusionPacket.Entry> list = packet.entries;
        for (int i = 0; i < list.size(); i++) {
            WorldIllusionPacket.Entry e = list.get(i);
            if (e == null || e.pos == null) {
                continue;
            }
            if (packet.illusionType == WorldIllusionPacket.ILLUSION_LIGHT_DIM) {
                ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.35F);
                continue;
            }
            int slot = findFreeOrOldest();
            ACTIVE[slot] = true;
            TYPE[slot] = packet.illusionType;
            POS_X[slot] = e.pos.getX() + 0.5D;
            POS_Y[slot] = e.pos.getY() + 0.5D;
            POS_Z[slot] = e.pos.getZ() + 0.5D;
            AUX[slot] = e.aux;
            TICKS_LEFT[slot] = e.durationTicks;
            MAX_TICKS[slot] = Math.max(1, e.durationTicks);
        }
    }

    private static int findFreeOrOldest() {
        for (int i = 0; i < POOL_SIZE; i++) {
            int idx = (writeCursor + i) % POOL_SIZE;
            if (!ACTIVE[idx]) {
                writeCursor = (idx + 1) % POOL_SIZE;
                return idx;
            }
        }
        int idx = writeCursor;
        writeCursor = (writeCursor + 1) % POOL_SIZE;
        return idx;
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.player == null) {
            clearAll();
            return;
        }
        double px = mc.player.getX();
        double py = mc.player.getEyeY();
        double pz = mc.player.getZ();

        for (int i = 0; i < POOL_SIZE; i++) {
            if (!ACTIVE[i]) {
                continue;
            }
            TICKS_LEFT[i]--;
            if (TICKS_LEFT[i] <= 0) {
                ACTIVE[i] = false;
                continue;
            }
            // Illusion eyes vanish quietly when approached
            if (TYPE[i] == WorldIllusionPacket.ILLUSION_EYES) {
                double dx = POS_X[i] - px;
                double dy = POS_Y[i] - py;
                double dz = POS_Z[i] - pz;
                if ((dx * dx + dy * dy + dz * dz) < 12.25D) {
                    ACTIVE[i] = false;
                }
            }
        }
    }

    public static void clearAll() {
        for (int i = 0; i < POOL_SIZE; i++) {
            ACTIVE[i] = false;
            TICKS_LEFT[i] = 0;
        }
        writeCursor = 0;
    }

    public static void render(MatrixStack ms, Minecraft mc, float partialTicks) {
        if (mc == null || mc.level == null || mc.gameRenderer == null) {
            return;
        }
        if (ModConfig.isVisualDistortionsDisabled()) {
            return;
        }
        boolean hasEyes = false;
        boolean hasSolids = false;
        for (int i = 0; i < POOL_SIZE; i++) {
            if (!ACTIVE[i]) {
                continue;
            }
            int t = TYPE[i];
            if (t == WorldIllusionPacket.ILLUSION_EYES) {
                hasEyes = true;
            } else if (t == WorldIllusionPacket.ILLUSION_FALSE_BLOCKS || t == WorldIllusionPacket.ILLUSION_SHADOW_TREES) {
                hasSolids = true;
            }
            if (hasEyes && hasSolids) {
                break;
            }
        }
        if (!hasEyes && !hasSolids) {
            return;
        }

        Vector3d cam = mc.gameRenderer.getMainCamera().getPosition();
        boolean safe = ModConfig.isPhotosensitivitySafeMode();
        long now = mc.level.getGameTime();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        abortIfBuilding(buf);

        // 1. Illusion Eyes billboards
        if (hasEyes) {
            mc.getTextureManager().bind(ILLUSION_EYE_TEX);
            try {
                buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
                for (int i = 0; i < POOL_SIZE; i++) {
                    if (!ACTIVE[i] || TYPE[i] != WorldIllusionPacket.ILLUSION_EYES) {
                        continue;
                    }
                    float lifeFrac = MathHelper.clamp(TICKS_LEFT[i] / (float) MAX_TICKS[i], 0.0F, 1.0F);
                    float alpha = Math.min(1.0F, lifeFrac * 2.2F) * (safe ? 0.65F : 0.92F);
                    float x = (float) (POS_X[i] - cam.x);
                    float y = (float) (POS_Y[i] - cam.y);
                    float z = (float) (POS_Z[i] - cam.z);

                    ms.pushPose();
                    ms.translate(x, y, z);
                    ms.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
                    Matrix4f m = ms.last().pose();
                    float s = 0.42F + (AUX[i] & 3) * 0.08F;
                    buf.vertex(m, -s, -s, 0.0F).uv(0.0F, 1.0F).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
                    buf.vertex(m, s, -s, 0.0F).uv(1.0F, 1.0F).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
                    buf.vertex(m, s, s, 0.0F).uv(1.0F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
                    buf.vertex(m, -s, s, 0.0F).uv(0.0F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
                    ms.popPose();
                }
                tess.end();
            } finally {
                abortIfBuilding(buf);
            }
        }

        // 2. Temporary false blocks & moving-forest shadow trees (untextured color quads)
        if (hasSolids) {
            RenderSystem.disableTexture();
            try {
                buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
                Matrix4f baseM = ms.last().pose();
                for (int i = 0; i < POOL_SIZE; i++) {
                    if (!ACTIVE[i]) {
                        continue;
                    }
                    int t = TYPE[i];
                    if (t != WorldIllusionPacket.ILLUSION_FALSE_BLOCKS && t != WorldIllusionPacket.ILLUSION_SHADOW_TREES) {
                        continue;
                    }
                    float lifeFrac = MathHelper.clamp(TICKS_LEFT[i] / (float) MAX_TICKS[i], 0.0F, 1.0F);
                    float alpha = Math.min(0.82F, lifeFrac * 1.8F) * (safe ? 0.55F : 1.0F);
                    float cx = (float) (POS_X[i] - cam.x);
                    float cy = (float) (POS_Y[i] - cam.y);
                    float cz = (float) (POS_Z[i] - cam.z);

                    if (t == WorldIllusionPacket.ILLUSION_FALSE_BLOCKS) {
                        float jitter = safe ? 0.0F : (float) Math.sin((now + i * 7L) * 0.45D) * 0.04F;
                        float r = ((AUX[i] & 1) == 0) ? 0.04F : 0.42F;
                        float g = 0.02F;
                        float b = ((AUX[i] & 1) == 0) ? 0.08F : 0.48F;
                        drawSimpleBox(buf, baseM, cx + jitter - 0.5F, cy - 0.5F, cz - 0.5F, cx + jitter + 0.5F, cy + 0.5F, cz + 0.5F, r, g, b, alpha);
                    } else {
                        // Tall shadow tree silhouette for Rootborn Moving Forest
                        float h = 5.5F + (AUX[i] & 3) * 1.5F;
                        drawSimpleBox(buf, baseM, cx - 0.35F, cy - 0.5F, cz - 0.35F, cx + 0.35F, cy + h, cz + 0.35F, 0.03F, 0.04F, 0.03F, alpha * 0.85F);
                        drawSimpleBox(buf, baseM, cx - 1.4F, cy + h - 2.0F, cz - 1.4F, cx + 1.4F, cy + h + 0.8F, cz + 1.4F, 0.02F, 0.04F, 0.02F, alpha * 0.78F);
                    }
                }
                tess.end();
            } finally {
                abortIfBuilding(buf);
            }
            RenderSystem.enableTexture();
        }

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void abortIfBuilding(BufferBuilder buf) {
        if (buf.building()) {
            buf.end();
            buf.discard();
        }
    }

    private static void drawSimpleBox(BufferBuilder buf, Matrix4f m,
                                      float x0, float y0, float z0,
                                      float x1, float y1, float z1,
                                      float r, float g, float b, float a) {
        // North/South
        buf.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y0, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y1, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y1, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y0, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y0, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y1, z1).color(r, g, b, a).endVertex();
        // West/East
        buf.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y0, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y1, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y1, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y0, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y0, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y1, z0).color(r, g, b, a).endVertex();
        // Top
        buf.vertex(m, x0, y1, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y1, z0).color(r, g, b, a).endVertex();
        buf.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        buf.vertex(m, x0, y1, z1).color(r, g, b, a).endVertex();
    }
}
