package ru.potustor;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PhoneScreen extends Screen {
    private final boolean dark;

    public PhoneScreen(boolean dark) {
        super(Text.literal(dark ? "DARKNET" : "Телефон"));
        this.dark = dark;
    }

    @Override
    protected void init() {
        if (dark) {
            add(0, "Фонари душ (3 изумр.)", 3);
            add(1, "Ночное зрение (5)", 4);
            add(2, "Посылка ??? (8)", 5);
            page(3, "< Назад", false);
        } else {
            add(0, "Вызвать духа", 0);
            add(1, "3 часа ночи", 1);
            add(2, "Страшная легенда", 2);
            page(3, "Даркнет", true);
        }
    }

    private void add(int row, String label, int action) {
        button(row, label, () -> {
            ClientPlayNetworking.send(new Action(action));
            close();
        });
    }

    private void page(int row, String label, boolean toDark) {
        button(row, label, () -> client.setScreen(new PhoneScreen(toDark)));
    }

    private void button(int row, String label, Runnable run) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> run.run())
                .dimensions(width / 2 - 65, height / 2 - 55 + row * 26, 130, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        int x = width / 2, y = height / 2;
        context.fill(x - 80, y - 100, x + 80, y + 100, 0xFF333333);
        context.fill(x - 75, y - 92, x + 75, y + 90, dark ? 0xFF050F05 : 0xFF15152A);
        context.drawCenteredTextWithShadow(textRenderer, title, x, y - 80, dark ? 0xFF33FF33 : 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
