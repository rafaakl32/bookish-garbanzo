package dev.lumen.modules.hud;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.modules.client.Theme;
import dev.lumen.render.R2D;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.util.Anim;
import dev.lumen.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.HitResult;

/** Свой прицел: несколько стилей, динамический разброс и индикатор перезарядки удара. */
public class Crosshair extends Module {
    public static final Crosshair INSTANCE = new Crosshair();

    public final ModeSetting style = add(new ModeSetting("Стиль", "Крест + точка", "Крест", "Крест + точка", "Точка", "Круг", "Уголки"));
    public final NumberSetting size = add(new NumberSetting("Длина", 4.5, 1, 10, 0.5));
    public final NumberSetting gap = add(new NumberSetting("Отступ", 2.5, 0, 8, 0.5));
    public final NumberSetting thickness = add(new NumberSetting("Толщина", 1.2, 0.5, 3, 0.1));
    public final BoolSetting dynamic = add(new BoolSetting("Динамический", true));
    public final BoolSetting outline = add(new BoolSetting("Обводка", true));
    public final BoolSetting cooldown = add(new BoolSetting("Перезарядка удара", true));
    public final BoolSetting targetColor = add(new BoolSetting("Красный на цели", true));
    public final BoolSetting themed = add(new BoolSetting("Цвет клиента", false));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFFFFFFF).visibleIf(() -> !INSTANCE.themed.on()));

    private float spread;
    private float onTarget;

    private Crosshair() {
        super("Crosshair", "Свой прицел с динамикой и индикатором перезарядки", Category.HUD);
    }

    @Override
    public void onRender2D(DrawContext ctx, float tickDelta) {
        if (mc.player == null || !mc.options.getPerspective().isFirstPerson()) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof dev.lumen.gui.ClickGui)) return;
        float cx = mc.getWindow().getScaledWidth() / 2f, cy = mc.getWindow().getScaledHeight() / 2f;
        float dt = Anim.dt();

        float cd = mc.player.getAttackCooldownProgress(0f);
        double speed = mc.player.getVelocity().horizontalLength();
        float targetSpread = dynamic.on() ? (float) Math.min(4, speed * 10) + (1f - cd) * 3f : 0f;
        spread = Anim.approach(spread, targetSpread, 14f, dt);
        boolean target = mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY;
        onTarget = Anim.approach(onTarget, target && targetColor.on() ? 1f : 0f, 14f, dt);

        int base = themed.on() ? Theme.color(0) : color.get();
        int c = ColorUtil.lerp(base, 0xFFFF4F5E, onTarget);
        int o = 0xC0000000;
        float t = thickness.getFloat(), len = size.getFloat(), g = gap.getFloat() + spread;

        switch (style.get()) {
            case "Точка" -> dot(ctx, cx, cy, t * 1.2f, c, o);
            case "Круг" -> {
                if (outline.on()) R2D.ringCircle(ctx, cx, cy, g + len * 0.6f, t + 1f, o);
                R2D.ringCircle(ctx, cx, cy, g + len * 0.6f, t, c);
                dot(ctx, cx, cy, t * 0.8f, c, o);
            }
            case "Уголки" -> {
                float d = g + 1;
                for (int i = 0; i < 4; i++) {
                    float sx = (i % 2 == 0 ? -1 : 1), sy = (i < 2 ? -1 : 1);
                    float ax = cx + sx * d, ay = cy + sy * d;
                    seg(ctx, ax, ay, ax + sx * len * 0.7f, ay, t, c, o);
                    seg(ctx, ax, ay, ax, ay + sy * len * 0.7f, t, c, o);
                }
            }
            default -> {
                seg(ctx, cx - g - len, cy, cx - g, cy, t, c, o);
                seg(ctx, cx + g, cy, cx + g + len, cy, t, c, o);
                seg(ctx, cx, cy - g - len, cx, cy - g, t, c, o);
                seg(ctx, cx, cy + g, cx, cy + g + len, t, c, o);
                if (style.is("Крест + точка")) dot(ctx, cx, cy, t * 0.75f, c, o);
            }
        }

        if (cooldown.on() && cd < 0.999f) {
            float r = g + len + 4;
            R2D.arc(ctx, cx, cy, r, 1.6f, 90 - 50, 100, 0x50000000);
            R2D.arc(ctx, cx, cy, r, 1.6f, 90 + 50, -100 * cd, ColorUtil.withAlpha(Theme.color(0), 230));
        }
    }

    private void seg(DrawContext ctx, float x1, float y1, float x2, float y2, float t, int c, int o) {
        if (outline.on()) R2D.line(ctx, x1, y1, x2, y2, t + 1.2f, o);
        R2D.line(ctx, x1, y1, x2, y2, t, c);
    }

    private void dot(DrawContext ctx, float x, float y, float r, int c, int o) {
        if (outline.on()) R2D.circle(ctx, x, y, r + 0.7f, o);
        R2D.circle(ctx, x, y, r, c);
    }
}
