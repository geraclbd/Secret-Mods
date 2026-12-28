package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.client.vfx.HorrorPostProcessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ISkyRenderHandler;
import org.lwjgl.opengl.GL11;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public final class UnseenSkyRenderer implements ISkyRenderHandler {

    public static final UnseenSkyRenderer INSTANCE = new UnseenSkyRenderer();

    private static final ResourceLocation SUN_LOCATION =
            new ResourceLocation("textures/environment/sun.png");
    public static final ResourceLocation BLOOD_MOON_LOCATION =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/environment/blood_moon.png");
    public static final ResourceLocation EYE_MOON_LOCATION =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/environment/eye_moon.png");

    // Предрасчитанные 4 вершины (12 float) каждого звёздного квадрата, ориентированного точно на наблюдателя
    private static final float[] STAR_QUADS = buildStarField(180);
    private static boolean skyRenderFailed = false;

    private UnseenSkyRenderer() {
    }

    public static void resetErrorFlag() {
        skyRenderFailed = false;
    }

    private static float[] buildStarField(int count) {
        Random rng = new Random(10842L);
        float[] quads = new float[count * 12];
        for (int i = 0; i < count; i++) {
            double x = rng.nextDouble() * 2.0D - 1.0D;
            double y = rng.nextDouble() * 2.0D - 1.0D;
            double z = rng.nextDouble() * 2.0D - 1.0D;
            double lenSq = x * x + y * y + z * z;
            if (lenSq < 0.01D || lenSq > 1.0D) {
                x = 0.0D;
                y = -1.0D;
                z = 0.0D;
                lenSq = 1.0D;
            }
            double len = Math.sqrt(lenSq);
            double nx = x / len;
            double ny = y / len;
            double nz = z / len;

            double cx = nx * 110.0D;
            double cy = ny * 110.0D;
            double cz = nz * 110.0D;
            double r = 0.24D + rng.nextDouble() * 0.26D;

            // Строим ортонормированный базис (u, v), перпендикулярный направлению на звезду
            double refX = (Math.abs(ny) < 0.9D) ? 0.0D : 1.0D;
            double refY = (Math.abs(ny) < 0.9D) ? 1.0D : 0.0D;
            double refZ = 0.0D;

            double ux = ny * refZ - nz * refY;
            double uy = nz * refX - nx * refZ;
            double uz = nx * refY - ny * refX;
            double uLen = Math.sqrt(ux * ux + uy * uy + uz * uz);
            ux = (ux / uLen) * r;
            uy = (uy / uLen) * r;
            uz = (uz / uLen) * r;

            double vx = (ny * uz - nz * uy);
            double vy = (nz * ux - nx * uz);
            double vz = (nx * uy - ny * ux);
            double vLen = Math.sqrt(vx * vx + vy * vy + vz * vz);
            vx = (vx / vLen) * r;
            vy = (vy / vLen) * r;
            vz = (vz / vLen) * r;

            int base = i * 12;
            quads[base]      = (float) (cx - ux - vx);
            quads[base + 1]  = (float) (cy - uy - vy);
            quads[base + 2]  = (float) (cz - uz - vz);
            quads[base + 3]  = (float) (cx + ux - vx);
            quads[base + 4]  = (float) (cy + uy - vy);
            quads[base + 5]  = (float) (cz + uz - vz);
            quads[base + 6]  = (float) (cx + ux + vx);
            quads[base + 7]  = (float) (cy + uy + vy);
            quads[base + 8]  = (float) (cz + uz + vz);
            quads[base + 9]  = (float) (cx - ux + vx);
            quads[base + 10] = (float) (cy - uy + vy);
            quads[base + 11] = (float) (cz - uz + vz);
        }
        return quads;
    }

    @Override
    public void render(int ticks, float partialTicks, MatrixStack matrixStack, ClientWorld world, Minecraft mc) {
        if (skyRenderFailed
                || world == null
                || !World.OVERWORLD.equals(world.dimension())
                || !ClientHorrorState.shouldUseCustomSky()
                || HorrorPostProcessor.isExternalShaderPackActive()) {
            return;
        }

        BufferBuilder bufferbuilder = Tessellator.getInstance().getBuilder();
        abortIfBuilding(bufferbuilder);

        try {
            RenderSystem.disableTexture();
            RenderSystem.disableCull();
            Vector3d skyColor = world.getSkyColor(mc.gameRenderer.getMainCamera().getBlockPosition(), partialTicks);
            float r = (float) skyColor.x;
            float g = (float) skyColor.y;
            float b = (float) skyColor.z;

            // Багровое затемнение неба на 10–19 днях
            if (ClientHorrorState.shouldRenderEyeMoon()) {
                r = MathHelper.clamp(r * 0.45F + 0.14F, 0.0F, 1.0F);
                g *= 0.10F;
                b *= 0.12F;
            } else if (ClientHorrorState.shouldRenderBloodMoon()) {
                r = MathHelper.clamp(r * 0.80F + 0.08F, 0.0F, 1.0F);
                g *= 0.42F;
                b *= 0.42F;
            }

            RenderSystem.depthMask(false);
            RenderSystem.enableFog();
            RenderSystem.color3f(r, g, b);

            // Замкнутый скайбокс (6 граней), чтобы на горизонте не было просветов
            Matrix4f domeMatrix = matrixStack.last().pose();
            float s = 128.0F;
            drawSafe(bufferbuilder, () -> {
                bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
                // Верх
                bufferbuilder.vertex(domeMatrix, -s, s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, s, s).endVertex();
                // Низ
                bufferbuilder.vertex(domeMatrix, -s, -s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, -s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, -s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, -s, -s).endVertex();
                // Север / Юг / Запад / Восток
                bufferbuilder.vertex(domeMatrix, -s, -s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, -s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, s, -s).endVertex();

                bufferbuilder.vertex(domeMatrix, s, -s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, -s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, s, s).endVertex();

                bufferbuilder.vertex(domeMatrix, -s, -s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, -s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, -s, s, s).endVertex();

                bufferbuilder.vertex(domeMatrix, s, -s, -s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, -s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, s, s).endVertex();
                bufferbuilder.vertex(domeMatrix, s, s, -s).endVertex();
            });

            RenderSystem.disableFog();
            RenderSystem.disableAlphaTest();
            RenderSystem.enableBlend();

            matrixStack.pushPose();
            try {
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(-90.0F));
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(world.getTimeOfDay(partialTicks) * 360.0F));

                Matrix4f celestialMatrix = matrixStack.last().pose();

                // Тусклые кроваво-пепельные звёзды ночью (каждая повёрнута к наблюдателю)
                float starAlpha = world.getStarBrightness(partialTicks) * (1.0F - world.getRainLevel(partialTicks) * 0.5F);
                if (starAlpha > 0.01F) {
                    RenderSystem.defaultBlendFunc();
                    if (ClientHorrorState.day21Active || ClientHorrorState.moonOverrideMode == 3) {
                        RenderSystem.color4f(0.76F, 0.56F, 1.0F, MathHelper.clamp(starAlpha + 0.25F, 0.0F, 0.95F));
                    } else {
                        RenderSystem.color4f(1.0F, 0.72F, 0.72F, MathHelper.clamp(starAlpha, 0.0F, 0.85F));
                    }
                    drawSafe(bufferbuilder, () -> {
                        bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
                        for (int i = 0; i < STAR_QUADS.length; i += 12) {
                            bufferbuilder.vertex(celestialMatrix, STAR_QUADS[i], STAR_QUADS[i + 1], STAR_QUADS[i + 2]).endVertex();
                            bufferbuilder.vertex(celestialMatrix, STAR_QUADS[i + 3], STAR_QUADS[i + 4], STAR_QUADS[i + 5]).endVertex();
                            bufferbuilder.vertex(celestialMatrix, STAR_QUADS[i + 6], STAR_QUADS[i + 7], STAR_QUADS[i + 8]).endVertex();
                            bufferbuilder.vertex(celestialMatrix, STAR_QUADS[i + 9], STAR_QUADS[i + 10], STAR_QUADS[i + 11]).endVertex();
                        }
                    });
                }

                RenderSystem.enableTexture();

                // Солнце (аддитивное смешивание как в ванили)
                RenderSystem.blendFuncSeparate(
                        GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                );
                float sunAlpha = 1.0F - world.getRainLevel(partialTicks);
                RenderSystem.color4f(1.0F, 0.75F, 0.75F, sunAlpha);
                mc.getTextureManager().bind(SUN_LOCATION);
                float sunSize = 30.0F;
                drawSafe(bufferbuilder, () -> {
                    bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                    bufferbuilder.vertex(celestialMatrix, -sunSize, 100.0F, -sunSize).uv(0.0F, 0.0F).endVertex();
                    bufferbuilder.vertex(celestialMatrix, sunSize, 100.0F, -sunSize).uv(1.0F, 0.0F).endVertex();
                    bufferbuilder.vertex(celestialMatrix, sunSize, 100.0F, sunSize).uv(1.0F, 1.0F).endVertex();
                    bufferbuilder.vertex(celestialMatrix, -sunSize, 100.0F, sunSize).uv(0.0F, 1.0F).endVertex();
                });

                // Кровавая луна (дни 10–14) или гигантский смотрящий глаз (дни 15–19)
                boolean eyeMoon = ClientHorrorState.shouldRenderEyeMoon();
                mc.getTextureManager().bind(eyeMoon ? EYE_MOON_LOCATION : BLOOD_MOON_LOCATION);
                float moonSize = eyeMoon
                        ? (40.0F + MathHelper.sin((ticks + partialTicks) * 0.05F) * 1.8F)
                        : 28.0F;

                RenderSystem.defaultBlendFunc();
                RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                drawSafe(bufferbuilder, () -> {
                    bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                    bufferbuilder.vertex(celestialMatrix, -moonSize, -100.0F, moonSize).uv(0.0F, 1.0F).endVertex();
                    bufferbuilder.vertex(celestialMatrix, moonSize, -100.0F, moonSize).uv(1.0F, 1.0F).endVertex();
                    bufferbuilder.vertex(celestialMatrix, moonSize, -100.0F, -moonSize).uv(1.0F, 0.0F).endVertex();
                    bufferbuilder.vertex(celestialMatrix, -moonSize, -100.0F, -moonSize).uv(0.0F, 0.0F).endVertex();
                });
            } finally {
                matrixStack.popPose();
            }
        } catch (Throwable t) {
            skyRenderFailed = true;
            TheUnseenMod.LOGGER.error("UnseenSkyRenderer encountered an error; disabling custom sky until reload.", t);
        } finally {
            abortIfBuilding(bufferbuilder);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableTexture();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.enableAlphaTest();
            RenderSystem.enableFog();
            RenderSystem.depthMask(true);
        }
    }

    private static void drawSafe(BufferBuilder bufferbuilder, Runnable fillVertices) {
        abortIfBuilding(bufferbuilder);
        try {
            fillVertices.run();
            if (bufferbuilder.building()) {
                bufferbuilder.end();
                WorldVertexBufferUploader.end(bufferbuilder);
            }
        } finally {
            abortIfBuilding(bufferbuilder);
        }
    }

    private static void abortIfBuilding(BufferBuilder bufferbuilder) {
        if (bufferbuilder.building()) {
            bufferbuilder.end();
            bufferbuilder.discard();
        }
    }
}
