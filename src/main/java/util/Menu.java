package util;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class Menu extends Screen {
    Menu() { super(Component.literal("Utility")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 70;
        button("ESP: " + onOff(Utility.esp), x, y, () -> Utility.esp = !Utility.esp);
        button("X-ray: " + onOff(Utility.xray), x, y + 24, () -> Utility.toggleXray(minecraft));
        button("Freecam: " + onOff(Utility.freecam), x, y + 48, () -> Utility.toggleFreecam(minecraft));
        EditBox box = new EditBox(font, x, y + 78, 200, 20, Component.literal("block id"));
        box.setMaxLength(100);
        box.setHint(Component.literal("block id, e.g. chest"));
        addRenderableWidget(box);
        button("Add/remove ESP block", x, y + 102, () -> Utility.edit(Utility.config.esp, box.getValue()));
        button("Add/remove X-ray block", x, y + 126, () -> {
            Utility.edit(Utility.config.xray, box.getValue());
            if (Utility.xray) minecraft.levelExtractor.allChanged();
        });
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void button(String label, int x, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            if (label.contains(": ")) rebuildWidgets();
        }).bounds(x, y, 200, 20).build());
    }
}
