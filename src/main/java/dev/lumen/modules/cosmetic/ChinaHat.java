package dev.lumen.modules.cosmetic;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.modules.client.Theme;
import dev.lumen.render.R3D;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.util.ColorUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Конусная «шляпа» над головой с переливом цветов. */
public class ChinaHat extends Module {
    public static final ChinaHat INSTANCE = new ChinaHat();

    public final NumberSetting radius = add(new NumberSetting("Ширина", 0.65, 0.3, 1.2, 0.01));
    public final NumberSetting height = add(new NumberSetting("Высота", 0.3, 0.1, 0.8, 0.01));
    public final NumberSetting opacity = add(new NumberSetting("Непрозрачность", 55, 10, 100, 1, "%"));
    public final BoolSetting outline = add(new BoolSetting("Светящийся край", true));
    public final BoolSetting themed = add(new BoolSetting("Цвет клиента", true));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFF8B5CFF).visibleIf(() -> !INSTANCE.themed.on()));
    public final BoolSetting others = add(new BoolSetting("На всех игроках", false));

    private ChinaHat() {
        super("China Hat", "Светящаяся конусная шляпа над головой", Category.COSMETIC);
    }

    @Override
    public void onRender3D(R3D r) {
        if (mc.world == null || mc.player == null) return;
        if (others.on()) {
            for (PlayerEntity p : mc.world.getPlayers()) draw(r, p);
        } else {
            draw(r, mc.player);
        }
    }

    private void draw(R3D r, PlayerEntity p) {
        if (p == mc.player && mc.options.getPerspective().isFirstPerson()) return;
        if (p.isInvisible()) return;
        Vec3d pos = p.getLerpedPos(r.tickDelta);
        double base = pos.y + p.getHeight() + (p.isSneaking() ? -0.05 : 0.02);
        float a = opacity.getFloat() / 100f;
        double rad = radius.get();
        r.cone(pos.x, base, pos.z, rad, base + height.get(), 48,
                t -> ColorUtil.fade(col((int) (t * 720)), a),
                ColorUtil.fade(col(0), Math.min(1f, a + 0.25f)), false);
        if (outline.on()) {
            r.ring(pos.x, base, pos.z, rad - 0.015, rad + 0.015, 48,
                    t -> ColorUtil.fade(col((int) (t * 720)), 0.95f),
                    t -> ColorUtil.fade(col((int) (t * 720)), 0.95f), true);
        }
    }

    private int col(int offset) {
        return themed.on() ? Theme.color(offset) : color.get();
    }
}
