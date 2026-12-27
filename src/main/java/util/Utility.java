package util;

import com.google.gson.Gson;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Utility implements ClientModInitializer {
    public static class Config {
        public Set<String> esp = new LinkedHashSet<>(List.of("minecraft:diamond_ore", "minecraft:deepslate_diamond_ore"));
        public Set<String> xray = new LinkedHashSet<>();
        public int radius = 4;
    }
    public static Config config = new Config();
    public static boolean esp, xray, freecam;
    public static Vec3 pos = Vec3.ZERO, prev = Vec3.ZERO;
    public static float yaw, pitch;
    private static final List<BlockPos> found = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("utility.json");
    private int ticks;

    @Override
    public void onInitializeClient() {
        for (String ore : new String[]{"coal", "iron", "copper", "gold", "redstone", "lapis", "diamond", "emerald"}) {
            config.xray.add("minecraft:" + ore + "_ore");
            config.xray.add("minecraft:deepslate_" + ore + "_ore");
        }
        config.xray.add("minecraft:ancient_debris");
        try {
            if (Files.exists(FILE)) config = new Gson().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) { e.printStackTrace(); }

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("utility", "main"));
        KeyMapping xrayKey = key("xray", InputConstants.KEY_X, category);
        KeyMapping espKey = key("esp", InputConstants.KEY_Y, category);
        KeyMapping camKey = key("freecam", InputConstants.KEY_F6, category);
        KeyMapping menuKey = key("menu", InputConstants.KEY_RSHIFT, category);

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null || !allowed(mc)) {
                if (xray) toggleXray(mc);
                esp = freecam = false;
                found.clear();
                return;
            }
            while (xrayKey.consumeClick()) toggleXray(mc);
            while (espKey.consumeClick()) { esp = !esp; ticks = 0; }
            while (camKey.consumeClick()) toggleFreecam(mc);
            while (menuKey.consumeClick()) mc.gui.setScreen(new Menu());
            if (freecam) move(mc);
            if (esp) {
                if (ticks++ % 20 == 0) scan(mc);
                for (BlockPos p : found)
                    Gizmos.cuboid(new AABB(p), GizmoStyle.stroke(0xFF00FFFF)).setAlwaysOnTop();
            }
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.utility." + name, InputConstants.Type.KEYBOARD, code, category));
    }

    /** Single player, or a test server on this machine or local network. */
    private static boolean allowed(Minecraft mc) {
        if (mc.hasSingleplayerServer()) return true;
        return mc.getCurrentServer() != null && mc.getCurrentServer().ip.matches(
            "(localhost|127(\\.\\d+){3}|10(\\.\\d+){3}|192\\.168(\\.\\d+){2}|172\\.(1[6-9]|2\\d|3[01])(\\.\\d+){2})(:\\d+)?");
    }

    public static void toggleXray(Minecraft mc) {
        xray = !xray;
        if (mc.level != null) mc.levelExtractor.allChanged();
    }

    public static void toggleFreecam(Minecraft mc) {
        freecam = !freecam;
        if (freecam) {
            pos = prev = mc.player.getEyePosition();
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
        }
    }

    private static void move(Minecraft mc) {
        prev = pos;
        if (mc.gui.screen() != null) return;
        var o = mc.options;
        int forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        int side = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        int up = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);
        double r = Math.toRadians(yaw), sin = Math.sin(r), cos = Math.cos(r);
        double speed = o.keySprint.isDown() ? 1.5 : 0.5;
        pos = pos.add((cos * side - sin * forward) * speed, up * speed, (sin * side + cos * forward) * speed);
    }

    private static void scan(Minecraft mc) {
        found.clear();
        int cx = mc.player.getBlockX() >> 4, cz = mc.player.getBlockZ() >> 4;
        for (int x = cx - config.radius; x <= cx + config.radius; x++)
            for (int z = cz - config.radius; z <= cz + config.radius; z++) {
                var chunk = mc.level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                var sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    var s = sections[i];
                    if (s.hasOnlyAir() || !s.maybeHas(b -> config.esp.contains(id(b.getBlock())))) continue;
                    int baseY = (mc.level.getMinSectionY() + i) << 4;
                    for (int n = 0; n < 4096 && found.size() < 2000; n++) {
                        int bx = n & 15, bz = (n >> 4) & 15, by = n >> 8;
                        if (config.esp.contains(id(s.getBlockState(bx, by, bz).getBlock())))
                            found.add(new BlockPos((x << 4) + bx, baseY + by, (z << 4) + bz));
                    }
                }
            }
    }

    public static String id(Block block) { return BuiltInRegistries.BLOCK.getKey(block).toString(); }

    public static boolean shown(Block block) { return config.xray.contains(id(block)); }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(config)); } catch (Exception e) { e.printStackTrace(); }
    }

    /** Adds the block to the list, or removes it if already listed. */
    public static void edit(Set<String> list, String text) {
        Identifier id = Identifier.tryParse(text.trim());
        var player = Minecraft.getInstance().player;
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
            player.sendSystemMessage(Component.literal("Unknown block: " + text));
            return;
        }
        boolean added = list.add(id.toString());
        if (!added) list.remove(id.toString());
        player.sendSystemMessage(Component.literal((added ? "Added " : "Removed ") + id));
        save();
    }
}
