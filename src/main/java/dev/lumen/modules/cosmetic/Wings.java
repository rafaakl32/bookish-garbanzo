package dev.lumen.modules.cosmetic;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.modules.client.Theme;
import dev.lumen.render.R3D;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.util.ColorUtil;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Светящиеся крылья за спиной, которые плавно взмахивают. */
public class Wings extends Module {
    public static final Wings INSTANCE = new Wings();

    public final ModeSetting shape = add(new ModeSetting("Форма", "Ангел", "Ангел", "Демон", "Бабочка"));
    public final NumberSetting size = add(new NumberSetting("Размер", 1.0, 0.5, 1.8, 0.05, "x"));
    public final NumberSetting speed = add(new NumberSetting("Скорость взмаха", 1.0, 0.2, 3.0, 0.1, "x"));
    public final NumberSetting opacity = add(new NumberSetting("Непрозрачность", 45, 10, 100, 1, "%"));
    public final BoolSetting themed = add(new BoolSetting("Цвет клиента", true));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFFFFFFF).visibleIf(() -> !INSTANCE.themed.on()));

    // контуры крыла в локальных координатах (наружу, вверх), начиная от корня
    private static final float[][] ANGEL = {{0, 0.12f}, {0.18f, 0.38f}, {0.42f, 0.56f}, {0.72f, 0.64f}, {1.0f, 0.58f}, {0.92f, 0.38f},
            {0.98f, 0.22f}, {0.8f, 0.12f}, {0.86f, -0.04f}, {0.64f, -0.06f}, {0.66f, -0.24f}, {0.44f, -0.2f}, {0.4f, -0.4f}, {0.22f, -0.26f}, {0.1f, -0.42f}, {0.02f, -0.12f}};
    private static final float[][] DEMON = {{0, 0.15f}, {0.25f, 0.45f}, {0.55f, 0.7f}, {1.0f, 0.82f}, {0.86f, 0.4f}, {0.98f, 0.14f},
            {0.72f, 0.12f}, {0.8f, -0.16f}, {0.55f, -0.08f}, {0.56f, -0.36f}, {0.34f, -0.2f}, {0.22f, -0.42f}, {0.1f, -0.2f}, {0.02f, -0.1f}};
    private static final float[][] BUTTERFLY = {{0, 0.06f}, {0.2f, 0.5f}, {0.5f, 0.74f}, {0.82f, 0.7f}, {0.94f, 0.46f}, {0.7f, 0.2f},
            {0.5f, 0.06f}, {0.74f, -0.08f}, {0.8f, -0.32f}, {0.6f, -0.5f}, {0.34f, -0.44f}, {0.14f, -0.2f}, {0.02f, -0.06f}};

    private Wings() {
        super("Wings", "Светящиеся крылья за спиной", Category.COSMETIC);
    }

    @Override
    public void onRender3D(R3D r) {
        if (mc.player == null || mc.player.isInvisible() || mc.options.getPerspective().isFirstPerson()) return;
        float td = r.tickDelta;
        Vec3d pos = mc.player.getLerpedPos(td);
        float bodyYaw = MathHelper.lerpAngleDegrees(td, mc.player.prevBodyYaw, mc.player.bodyYaw);
        double yaw = Math.toRadians(bodyYaw);
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d back = forward.multiply(-1);
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        boolean sneak = mc.player.isSneaking();
        Vec3d anchor = pos.add(0, mc.player.getHeight() * (sneak ? 0.62 : 0.7), 0).add(back.multiply(sneak ? 0.32 : 0.2));

        double time = System.currentTimeMillis() / 1000.0 * speed.get();
        double flap = Math.toRadians(25 + Math.sin(time * 2.6) * 22);
        float[][] outline = switch (shape.get()) {
            case "Демон" -> DEMON;
            case "Бабочка" -> BUTTERFLY;
            default -> ANGEL;
        };
        double s = size.get() * 1.1;
        float a = opacity.getFloat() / 100f;

        for (int side = -1; side <= 1; side += 2) {
            Vec3d out = right.multiply(side * Math.cos(flap)).add(back.multiply(Math.sin(flap)));
            Vec3d up = new Vec3d(0, 1, 0).add(back.multiply(0.15));
            List<Vec3d> perimeter = new ArrayList<>(outline.length + 1);
            for (float[] p : outline) perimeter.add(anchor.add(out.multiply(p[0] * s)).add(up.multiply(p[1] * s)));
            perimeter.add(perimeter.get(0));
            Vec3d root = anchor.add(out.multiply(0.06 * s));
            int base = col(0);
            r.fan(root, perimeter, ColorUtil.fade(base, a * 0.9f), t -> ColorUtil.fade(col((int) (t * 300)), a * 0.35f), true);
            r.polyline(perimeter, t -> ColorUtil.fade(col((int) (t * 300)), Math.min(1f, a + 0.35f)));
        }
    }

    private int col(int offset) {
        return themed.on() ? Theme.color(offset) : color.get();
    }
}
