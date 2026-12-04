package dev.lumen.module;

import net.minecraft.client.gui.DrawContext;

/** Элемент HUD, который можно перетаскивать в меню. */
public abstract class HudModule extends Module {
    public float x;
    public float y;
    protected int width = 60;
    protected int height = 16;

    protected HudModule(String name, String description, float defaultX, float defaultY) {
        super(name, description, Category.HUD);
        this.x = defaultX;
        this.y = defaultY;
    }

    /**
     * Рисует элемент в точке (x, y) и обновляет width/height.
     *
     * @param preview true, когда открыт редактор: показываем пример, даже если данных нет
     */
    public abstract void render(DrawContext ctx, float tickDelta, boolean preview);

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /** Не даём элементу уйти за экран. */
    public void clampToScreen() {
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        x = Math.max(0, Math.min(sw - width, x));
        y = Math.max(0, Math.min(sh - height, y));
    }

    public boolean isHovered(double mx, double my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }
}
