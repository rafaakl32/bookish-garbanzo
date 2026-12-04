package dev.lumen.modules.cosmetic;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.modules.client.Theme;
import dev.lumen.render.R3D;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.util.Anim;
import dev.lumen.util.ColorUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Расходящиеся круги на земле при прыжке и приземлении. */
public class JumpCircles extends Module {
    public static final JumpCircles INSTANCE = new JumpCircles();

    public final NumberSetting size = add(new NumberSetting("Размер", 1.1, 0.4, 3.0, 0.05));
    public final NumberSetting duration = add(new NumberSetting("Длительность", 900, 300, 2500, 50, " мс"));
    public final BoolSetting onLand = add(new BoolSetting("При приземлении", false));
    public final BoolSetting others = add(new BoolSetting("Для всех игроков", false));
    public final BoolSetting themed = add(new BoolSetting("Цвет клиента", true));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFF2FD6FF).visibleIf(() -> !INSTANCE.themed.on()));

    private record Circle(Vec3d pos, long start) {
    }

    private final List<Circle> circles = new ArrayList<>();
    private final Map<UUID, Boolean> grounded = new HashMap<>();

    private JumpCircles() {
        super("Jump Circles", "Круги на земле при прыжке", Category.COSMETIC);
    }

    @Override
    public void onDisable() {
        circles.clear();
        grounded.clear();
    }

    @Override
    public void onTick() {
        if (mc.world == null || mc.player == null) return;
        if (others.on()) {
            for (PlayerEntity p : mc.world.getPlayers()) check(p);
        } else {
            check(mc.player);
        }
        if (grounded.size() > 200) grounded.clear();
    }

    private void check(PlayerEntity p) {
        boolean now = p.isOnGround();
        Boolean was = grounded.put(p.getUuid(), now);
        if (was == null) return;
        if (was && !now && p.getVelocity().y > 0.1) spawn(p.getPos());
        else if (!was && now && onLand.on()) spawn(p.getPos());
    }

    private void spawn(Vec3d pos) {
        circles.add(new Circle(pos.add(0, 0.02, 0), System.currentTimeMillis()));
        if (circles.size() > 40) circles.remove(0);
    }

    @Override
    public void onRender3D(R3D r) {
        long now = System.currentTimeMillis();
        double dur = duration.get();
        Iterator<Circle> it = circles.iterator();
        while (it.hasNext()) {
            Circle c = it.next();
            float t = (float) ((now - c.start) / dur);
            if (t >= 1f) {
                it.remove();
                continue;
            }
            float grow = Anim.easeOutCubic(t);
            float fade = 1f - t * t;
            double outer = size.get() * (0.2 + grow * 0.8);
            double inner = outer * (0.55 + 0.35 * grow);
            r.ring(c.pos.x, c.pos.y, c.pos.z, inner, outer, 64,
                    k -> ColorUtil.fade(col((int) (k * 720)), 0f),
                    k -> ColorUtil.fade(col((int) (k * 720)), fade), true);
            r.ring(c.pos.x, c.pos.y, c.pos.z, outer, outer + 0.03, 64,
                    k -> ColorUtil.fade(col((int) (k * 720)), fade),
                    k -> ColorUtil.fade(col((int) (k * 720)), 0f), true);
        }
    }

    private int col(int offset) {
        return themed.on() ? Theme.color(offset) : color.get();
    }
}
