package dev.lumen.modules.cosmetic;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.modules.client.Theme;
import dev.lumen.render.R3D;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.util.ColorUtil;
import net.minecraft.util.math.Vec3d;

/** Светящийся нимб, парящий над головой. */
public class Nimbus extends Module {
    public static final Nimbus INSTANCE = new Nimbus();

    public final NumberSetting radius = add(new NumberSetting("Радиус", 0.32, 0.15, 0.7, 0.01));
    public final NumberSetting thickness = add(new NumberSetting("Толщина", 0.05, 0.02, 0.15, 0.005));
    public final BoolSetting floating = add(new BoolSetting("Парение", true));
    public final BoolSetting themed = add(new BoolSetting("Цвет клиента", true));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFFFE27A).visibleIf(() -> !INSTANCE.themed.on()));

    private Nimbus() {
        super("Nimbus", "Светящийся нимб над головой", Category.COSMETIC);
    }

    @Override
    public void onRender3D(R3D r) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson() || mc.player.isInvisible()) return;
        Vec3d p = mc.player.getLerpedPos(r.tickDelta);
        double bob = floating.on() ? Math.sin(System.currentTimeMillis() / 400.0) * 0.04 : 0;
        double y = p.y + mc.player.getHeight() + 0.22 + bob;
        double rad = radius.get();
        double th = thickness.get();
        r.ring(p.x, y, p.z, rad - th, rad + th, 48,
                t -> ColorUtil.fade(col((int) (t * 720)), 0.15f),
                t -> ColorUtil.fade(col((int) (t * 720)), 0.15f), true);
        r.ring(p.x, y, p.z, rad - th * 0.4, rad + th * 0.4, 48,
                t -> col((int) (t * 720)),
                t -> col((int) (t * 720)), true);
    }

    private int col(int offset) {
        return themed.on() ? Theme.color(offset) : color.get();
    }
}
