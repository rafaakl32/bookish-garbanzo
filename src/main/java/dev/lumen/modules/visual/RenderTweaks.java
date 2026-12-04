package dev.lumen.modules.visual;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.BoolSetting;

/** Убирает отвлекающие эффекты. Сами проверки — в миксинах. */
public class RenderTweaks extends Module {
    public static final RenderTweaks INSTANCE = new RenderTweaks();

    public final BoolSetting noWeather = add(new BoolSetting("Без погоды", true));
    public final BoolSetting noHurtCam = add(new BoolSetting("Без тряски от урона", true));
    public final BoolSetting noFire = add(new BoolSetting("Без огня на экране", true));
    public final BoolSetting noTotem = add(new BoolSetting("Без анимации тотема", false));
    public final BoolSetting noBossBar = add(new BoolSetting("Без боссбара", false));
    public final BoolSetting noBob = add(new BoolSetting("Без покачивания камеры", false));
    public final BoolSetting noVignette = add(new BoolSetting("Без виньетки", true));
    public final BoolSetting noPumpkin = add(new BoolSetting("Без тыквы на голове", true));
    public final BoolSetting noPortal = add(new BoolSetting("Без эффекта портала", false));

    private RenderTweaks() {
        super("Render Tweaks", "Отключает погоду, тряску, огонь на экране, анимацию тотема и боссбар", Category.VISUAL);
    }

    public static boolean weather() {
        return INSTANCE.isEnabled() && INSTANCE.noWeather.on();
    }

    public static boolean hurtCam() {
        return INSTANCE.isEnabled() && INSTANCE.noHurtCam.on();
    }

    public static boolean fire() {
        return INSTANCE.isEnabled() && INSTANCE.noFire.on();
    }

    public static boolean totem() {
        return INSTANCE.isEnabled() && INSTANCE.noTotem.on();
    }

    public static boolean bossBar() {
        return INSTANCE.isEnabled() && INSTANCE.noBossBar.on();
    }

    public static boolean bob() {
        return INSTANCE.isEnabled() && INSTANCE.noBob.on();
    }

    public static boolean vignette() {
        return INSTANCE.isEnabled() && INSTANCE.noVignette.on();
    }

    public static boolean pumpkin() {
        return INSTANCE.isEnabled() && INSTANCE.noPumpkin.on();
    }

    public static boolean portal() {
        return INSTANCE.isEnabled() && INSTANCE.noPortal.on();
    }
}
