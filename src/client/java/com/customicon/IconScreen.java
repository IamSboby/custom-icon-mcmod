package com.customicon;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.nio.file.Path;
import java.util.List;
public final class IconScreen extends IconScreenBase {
    private final Screen parent;
    private TextFieldWidget path;
    private Text status = Text.translatable("customicon.hint");
    public IconScreen(Screen parent) { super(Text.translatable("customicon.title")); this.parent = parent; }
    @Override protected void init() {
        int x = width / 2 - 150, y = Math.max(35, height / 2 - 65);
        String previous = path == null ? "" : path.getText();
        path = new TextFieldWidget(textRenderer, x, y, 300, 20, Text.translatable("customicon.path"));
        path.setMaxLength(4096);
        path.setText(previous);
        addDrawableChild(path);
        addDrawableChild(ButtonWidget.builder(Text.translatable("customicon.import"), b -> run(() -> {
            String value = path.getText().trim();
            if (value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            IconService.importIcon(Path.of(value), client.getWindow().getHandle());
        })).dimensions(x, y + 26, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("customicon.reload"), b -> run(() ->
            IconService.setEnabled(true, client.getWindow().getHandle())
        )).dimensions(x + 152, y + 26, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("customicon.folder"), b ->
            Util.getOperatingSystem().open(IconService.root().toFile())
        ).dimensions(x, y + 52, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("customicon.restore"), b -> run(() ->
            IconService.setEnabled(false, client.getWindow().getHandle())
        )).dimensions(x + 152, y + 52, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close()).dimensions(x, height - 28, 300, 20).build());
    }
    private interface Action { void run() throws Exception; }
    private void run(Action action) {
        try { action.run(); status = Text.translatable("customicon.success"); }
        catch (Exception e) { status = Text.translatable("customicon.error", e.getMessage()); CustomIconClient.LOGGER.warn("Icon action failed", e); }
    }
    @Override protected void handleFiles(List<Path> paths) {
        if (!paths.isEmpty()) { path.setText(paths.get(0).toString()); run(() -> IconService.importIcon(paths.get(0), client.getWindow().getHandle())); }
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF0202430);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
        int y = Math.max(35, height / 2 - 65);
        context.drawTextWithShadow(textRenderer, Text.translatable("customicon.path"), width / 2 - 150, y - 12, 0xFFCCCCCC);
        int lineY = y + 80; for (var line : textRenderer.wrapLines(status, 300)) { context.drawTextWithShadow(textRenderer, line, width / 2 - 150, lineY, 0xFFDDDDDD); lineY += 10; }
    }
    @Override public void close() { client.setScreen(parent); }
}


