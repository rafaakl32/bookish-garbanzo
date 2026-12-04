package dev.lumen;

import dev.lumen.config.ConfigManager;
import dev.lumen.gui.ClickGui;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.modules.visual.BlockOverlay;
import dev.lumen.render.R3D;
import dev.lumen.util.Anim;
import dev.lumen.util.Targets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class Lumen implements ClientModInitializer {
    public static final String NAME = "Lumen";
    public static final Logger LOG = LoggerFactory.getLogger("lumen");

    public static KeyBinding guiKey;
    public static KeyBinding zoomKey;
    public static KeyBinding freelookKey;

    /** Прошлое состояние клавиш, чтобы ловить именно нажатие, а не удержание. */
    private static final Map<Integer, Boolean> keyStates = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lumen.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.lumen"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lumen.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.lumen"));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lumen.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "category.lumen"));

        ClientTickEvents.END_CLIENT_TICK.register(Lumen::tick);

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden) return;
            ModuleManager.render2D(ctx, tickCounter.getTickDelta(true));
        });

        WorldRenderEvents.START.register(context -> Anim.tickFrame());

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            R3D r = new R3D(context);
            if (!r.valid()) return;
            try {
                ModuleManager.render3D(r);
            } finally {
                r.flush();
            }
        });

        // false = отменить стандартную обводку блока
        WorldRenderEvents.BLOCK_OUTLINE.register((context, outline) -> !BlockOverlay.INSTANCE.isEnabled());

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient) {
                Targets.onAttack(entity);
                ModuleManager.attack(entity);
            }
            return ActionResult.PASS;
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            dev.lumen.modules.visual.Fullbright.INSTANCE.restore();
            ConfigManager.save();
        });

        dev.lumen.modules.pvp.PvPSave.register();

        LOG.info("Lumen Visuals загружен: {} модулей", ModuleManager.all().size());
    }

    private static void tick(MinecraftClient mc) {
        while (guiKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new ClickGui());
        }

        long window = mc.getWindow().getHandle();
        for (Module m : ModuleManager.all()) {
            int key = m.getKey();
            if (key <= 0) continue;
            boolean down = InputUtil.isKeyPressed(window, key);
            boolean was = keyStates.getOrDefault(key, false);
            if (down && !was && mc.currentScreen == null && mc.player != null) m.toggleByUser();
        }
        // обновляем состояния после обработки, чтобы несколько модулей на одной клавише работали
        for (Module m : ModuleManager.all()) {
            int key = m.getKey();
            if (key > 0) keyStates.put(key, InputUtil.isKeyPressed(window, key));
        }

        Targets.tick();
        ModuleManager.tick();
    }

    /** Проверка «только что нажата» для клавиш внутри модулей (например, свап элитры). */
    private static final Map<Integer, Boolean> actionStates = new HashMap<>();

    public static boolean keyJustPressed(int key) {
        if (key <= 0) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean down = InputUtil.isKeyPressed(mc.getWindow().getHandle(), key);
        boolean was = actionStates.getOrDefault(key, false);
        actionStates.put(key, down);
        return down && !was && mc.currentScreen == null;
    }
}
