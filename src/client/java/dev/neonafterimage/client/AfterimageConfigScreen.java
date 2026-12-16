package dev.neonafterimage.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class AfterimageConfigScreen extends Screen {
    private final Screen parent;

    public AfterimageConfigScreen(Screen parent) {
        super(Component.literal("Настройки Neon Afterimage"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 4;
        int widgetWidth = 240;
        int widgetHeight = 20;
        int spacing = 26;

        this.addRenderableWidget(new LongSlider(
                centerX - widgetWidth / 2,
                startY,
                widgetWidth,
                widgetHeight,
                "Время жизни: ",
                " мс",
                100L,
                2000L,
                AfterimageConfig.lifetimeMs,
                val -> AfterimageConfig.lifetimeMs = val
        ));

        this.addRenderableWidget(new LongSlider(
                centerX - widgetWidth / 2,
                startY + spacing,
                widgetWidth,
                widgetHeight,
                "Интервал: ",
                " мс",
                10L,
                200L,
                AfterimageConfig.captureIntervalMs,
                val -> AfterimageConfig.captureIntervalMs = val
        ));

        this.addRenderableWidget(new IntSlider(
                centerX - widgetWidth / 2,
                startY + spacing * 2,
                widgetWidth,
                widgetHeight,
                "Макс. копий: ",
                "",
                1,
                40,
                AfterimageConfig.maxStates,
                val -> AfterimageConfig.maxStates = val
        ));

        this.addRenderableWidget(Button.builder(
                Component.literal("Цвет: " + AfterimageConfig.currentPresetName()),
                btn -> {
                    AfterimageConfig.cyclePreset();
                    btn.setMessage(Component.literal("Цвет: " + AfterimageConfig.currentPresetName()));
                }
        ).bounds(centerX - widgetWidth / 2, startY + spacing * 3, widgetWidth, widgetHeight).build());

        this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_DONE,
                btn -> this.onClose()
        ).bounds(centerX - 100, startY + spacing * 4 + 10, 200, widgetHeight).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        AfterimageConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private interface LongConsumer {
        void accept(long value);
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private static final class LongSlider extends AbstractSliderButton {
        private final String prefix;
        private final String suffix;
        private final long min;
        private final long max;
        private final LongConsumer onChange;

        LongSlider(int x, int y, int w, int h, String prefix, String suffix, long min, long max, long current, LongConsumer onChange) {
            super(x, y, w, h, Component.empty(), (double) (current - min) / (double) (max - min));
            this.prefix = prefix;
            this.suffix = suffix;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            this.updateMessage();
        }

        private long currentValue() {
            return Math.round(this.min + this.value * (this.max - this.min));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(this.prefix + currentValue() + this.suffix));
        }

        @Override
        protected void applyValue() {
            this.onChange.accept(currentValue());
        }
    }

    private static final class IntSlider extends AbstractSliderButton {
        private final String prefix;
        private final String suffix;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        IntSlider(int x, int y, int w, int h, String prefix, String suffix, int min, int max, int current, IntConsumer onChange) {
            super(x, y, w, h, Component.empty(), (double) (current - min) / (double) (max - min));
            this.prefix = prefix;
            this.suffix = suffix;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            this.updateMessage();
        }

        private int currentValue() {
            return (int) Math.round(this.min + this.value * (this.max - this.min));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(this.prefix + currentValue() + this.suffix));
        }

        @Override
        protected void applyValue() {
            this.onChange.accept(currentValue());
        }
    }
}
