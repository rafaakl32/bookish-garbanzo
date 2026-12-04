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
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Светящийся след за игроком. */
public class Trails extends Module {
    public static final Trails INSTANCE = new Trails();

    public final ModeSetting mode = add(new ModeSetting("Вид", "Лента", "Лента", "Линия", "Искры"));
    public final NumberSetting length = add(new NumberSetting("Длина", 1200, 300, 4000, 100, " мс"));
    public final NumberSetting height = add(new NumberSetting("Высота ленты", 0.6, 0.1, 2.0, 0.05).visibleIf(() -> INSTANCE.mode.is("Лента")));
    public final BoolSetting firstPerson = add(new BoolSetting("В первом лице", false));
    public final BoolSetting themed = add(new BoolSetting("Цвет клиента", true));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFF8B5CFF).visibleIf(() -> !INSTANCE.themed.on()));

    private record Point(Vec3d pos, long time) {
    }

    private final List<Point> points = new ArrayList<>();

    private Trails() {
        super("Trails", "Светящийся след за персонажем", Category.COSMETIC);
    }

    @Override
    public void onDisable() {
        points.clear();
    }

    @Override
    public void onRender3D(R3D r) {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        Vec3d pos = mc.player.getLerpedPos(r.tickDelta);
        if (points.isEmpty() || points.get(points.size() - 1).pos.squaredDistanceTo(pos) > 0.0025) {
            points.add(new Point(pos, now));
        }
        long maxAge = (long) length.get().doubleValue();
        points.removeIf(p -> now - p.time > maxAge);
        if (points.size() > 600) points.subList(0, points.size() - 600).clear();

        if (mc.options.getPerspective().isFirstPerson() && !firstPerson.on()) return;
        if (points.size() < 2) return;

        List<Vec3d> list = new ArrayList<>(points.size());
        for (Point p : points) list.add(p.pos);

        switch (mode.get()) {
            case "Линия" -> {
                List<Vec3d> raised = new ArrayList<>(list.size());
                for (Vec3d v : list) raised.add(v.add(0, 0.1, 0));
                r.polyline(raised, t -> ColorUtil.fade(col((int) (t * 360)), t));
                r.ribbon(raised, 0.04, t -> ColorUtil.fade(col((int) (t * 360)), t * 0.8f),
                        t -> ColorUtil.fade(col((int) (t * 360)), t * 0.8f), true);
            }
            case "Искры" -> {
                int n = list.size();
                for (int i = 0; i < n; i += 2) {
                    Vec3d v = list.get(i);
                    float t = i / (float) n;
                    double wobble = Math.sin((now / 150.0) + i) * 0.05;
                    int c = col((int) (t * 360));
                    r.glowDot(v.x, v.y + 0.5 + wobble, v.z, 0.05 + 0.08 * t, ColorUtil.fade(c, t), ColorUtil.withAlpha(c, 0), 8);
                }
            }
            default -> r.ribbon(list, height.get(),
                    t -> ColorUtil.fade(col((int) (t * 360)), t * 0.7f),
                    t -> ColorUtil.fade(col((int) (t * 360)), 0f), true);
        }
    }

    private int col(int offset) {
        return themed.on() ? Theme.color(offset) : color.get();
    }
}
