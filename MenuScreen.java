package begula;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("Begula Visuals")); }

    @Override
    protected void init() {
        int y = height / 2 - 60;
        for (Module m : Begula.ALL) {
            addDrawableChild(ButtonWidget.builder(label(m), button -> {
                m.on = !m.on;
                button.setMessage(label(m));
            }).dimensions(width / 2 - 90, y, 180, 20).build());
            y += 24;
        }
    }

    private static Text label(Module m) {
        return Text.literal(m.name + (m.on ? " ✔" : " ✘")).withColor(m.on ? 0xFF69B4 : 0xFFD6E8);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = width / 2 - 105, y = height / 2 - 90;
        ctx.fillGradient(x, y, x + 210, y + 160, 0xE0FFC1DC, 0xE0FF69B4);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 10, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
