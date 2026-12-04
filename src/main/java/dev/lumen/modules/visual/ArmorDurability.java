package dev.lumen.modules.visual;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.util.ColorUtil;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.item.ItemStack;

/**
 * Перекрашивает надетую броню (и элитру) по прочности: зелёная — целая,
 * жёлтая — около половины, красная — почти сломана. Видно на всех игроках вокруг.
 */
public class ArmorDurability extends Module {
    public static final ArmorDurability INSTANCE = new ArmorDurability();

    public final ModeSetting mode = add(new ModeSetting("Переход цвета", "Ступени", "Ступени", "Плавно"));
    public final NumberSetting yellowAt = add(new NumberSetting("Жёлтая ниже", 60, 20, 90, 5, "%"));
    public final NumberSetting redAt = add(new NumberSetting("Красная ниже", 25, 5, 50, 5, "%"));
    public final NumberSetting strength = add(new NumberSetting("Сила окраски", 75, 20, 100, 5, "%"));
    public final BoolSetting colorFull = add(new BoolSetting("Красить целую броню", true));
    public final BoolSetting blink = add(new BoolSetting("Мигать при поломке", true));
    public final BoolSetting playersOnly = add(new BoolSetting("Только игроки", true));
    public final BoolSetting self = add(new BoolSetting("Своя броня", true));
    public final BoolSetting elytra = add(new BoolSetting("Элитра", true));
    public final ColorSetting green = add(new ColorSetting("Цвет «целая»", 0xFF3DE36B));
    public final ColorSetting yellow = add(new ColorSetting("Цвет «половина»", 0xFFFFD23A));
    public final ColorSetting red = add(new ColorSetting("Цвет «ломается»", 0xFFFF3030));

    /** Можно ли красить броню у сущности, которую сейчас рисуют. */
    private static boolean entityAllowed;
    private static ItemStack currentStack = ItemStack.EMPTY;

    private ArmorDurability() {
        super("Armor Durability", "Броня игроков меняет цвет по прочности: зелёная → жёлтая → красная", Category.VISUAL);
    }

    // ---- вызываются из миксинов

    public static void beginEntity(BipedEntityRenderState state, boolean isElytra) {
        ArmorDurability m = INSTANCE;
        entityAllowed = false;
        if (!m.isEnabled()) return;
        if (isElytra && !m.elytra.on()) return;
        if (state instanceof PlayerEntityRenderState player) {
            if (!m.self.on() && m.mc_player_id() == player.id) return;
            entityAllowed = true;
        } else {
            entityAllowed = !m.playersOnly.on();
        }
    }

    public static void endEntity() {
        entityAllowed = false;
        currentStack = ItemStack.EMPTY;
    }

    public static void setStack(ItemStack stack) {
        currentStack = stack == null ? ItemStack.EMPTY : stack;
    }

    /** Цвет слоя брони (ARGB), который игра умножит на текстуру. */
    public static int tint(int vanillaColor) {
        if (!entityAllowed || currentStack.isEmpty()) return vanillaColor;
        ArmorDurability m = INSTANCE;
        ItemStack st = currentStack;
        if (!st.isDamageable() || st.getMaxDamage() <= 0) return vanillaColor;
        float f = 1f - st.getDamage() / (float) st.getMaxDamage();
        if (f >= 0.999f && !m.colorFull.on()) return vanillaColor;

        int c = m.colorFor(f);
        float k = m.strength.getFloat() / 100f;
        if (m.blink.on() && f * 100 < m.redAt.get() * 0.5) {
            k *= 0.55f + 0.45f * (float) ((Math.sin(System.currentTimeMillis() / 120.0) + 1) / 2);
        }
        int mix = ColorUtil.lerp(0xFFFFFFFF, c, k);
        // перемножаем с исходным цветом слоя, чтобы крашеная кожаная броня не теряла оттенок
        return ColorUtil.argb(ColorUtil.alpha(vanillaColor) == 0 ? 255 : ColorUtil.alpha(vanillaColor),
                ColorUtil.red(vanillaColor) * ColorUtil.red(mix) / 255,
                ColorUtil.green(vanillaColor) * ColorUtil.green(mix) / 255,
                ColorUtil.blue(vanillaColor) * ColorUtil.blue(mix) / 255);
    }

    public int colorFor(float f) {
        float y = yellowAt.getFloat() / 100f, r = redAt.getFloat() / 100f;
        if (mode.is("Плавно")) {
            if (f >= y) return ColorUtil.lerp(yellow.get(), green.get(), (f - y) / Math.max(0.01f, 1f - y));
            if (f >= r) return ColorUtil.lerp(red.get(), yellow.get(), (f - r) / Math.max(0.01f, y - r));
            return red.get();
        }
        if (f < r) return red.get();
        if (f < y) return yellow.get();
        return green.get();
    }

    private int mc_player_id() {
        return mc.player == null ? Integer.MIN_VALUE : mc.player.getId();
    }
}
