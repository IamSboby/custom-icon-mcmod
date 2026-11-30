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
    private Text status = IconText.of("customicon.hint");
    public IconScreen(Screen parent) { super(IconText.of("customicon.title")); this.parent = parent; }
    @Override protected void init() {
        int x = width / 2 - 150, y = Math.max(48, height / 2 - 72);
        String previous = path == null ? "" : path.getText();
        path = new TextFieldWidget(textRenderer, x, y + 28, 204, 20, IconText.of("customicon.path"));
        path.setMaxLength(4096);
        path.setText(previous);
        addDrawableChild(path);
        addDrawableChild(ButtonWidget.builder(IconText.of("customicon.choose"), b -> {
            try {
                IconFilePicker.choose(IconText.of("customicon.choose").getString(), client.getWindow().getHandle())
                    .whenComplete((selected, error) -> client.execute(() -> {
                        if (error != null) {
                            status = IconText.of("customicon.error", error.getMessage());
                        } else if (selected != null) {
                            path.setText(selected.toString());
                            run(() -> IconService.importIcon(selected, client.getWindow().getHandle()));
                        }
                    }));
            } catch (Exception e) {
                status = IconText.of("customicon.error", e.getMessage());
                CustomIconClient.LOGGER.warn("Cannot open image picker", e);
            }
        }).dimensions(x, y, 300, 20).build());
        addDrawableChild(ButtonWidget.builder(IconText.of("customicon.import"), b -> run(() -> {
            String value = path.getText().trim();
            if (value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            IconService.importIcon(Path.of(value), client.getWindow().getHandle());
        })).dimensions(x + 208, y + 28, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(IconText.of("customicon.reload"), b -> run(() ->
            IconService.setEnabled(true, client.getWindow().getHandle())
        )).dimensions(x, y + 56, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(IconText.of("customicon.folder"), b ->
            Util.getOperatingSystem().open(IconService.root().toFile())
        ).dimensions(x + 152, y + 56, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(IconText.of("customicon.restore"), b -> run(() ->
            IconService.setEnabled(false, client.getWindow().getHandle())
        )).dimensions(x, y + 82, 300, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close()).dimensions(x, height - 28, 300, 20).build());
    }
    private interface Action { void run() throws Exception; }
    private void run(Action action) {
        try { action.run(); status = IconText.of("customicon.success"); }
        catch (Exception e) { status = IconText.of("customicon.error", e.getMessage()); CustomIconClient.LOGGER.warn("Icon action failed", e); }
    }
    @Override protected void handleFiles(List<Path> paths) {
        if (!paths.isEmpty()) { path.setText(paths.get(0).toString()); run(() -> IconService.importIcon(paths.get(0), client.getWindow().getHandle())); }
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawMenuBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
        int y = Math.max(48, height / 2 - 72);
        context.drawTextWithShadow(textRenderer, IconText.of("customicon.subtitle"), width / 2 - 150, y - 14, 0xFFCCCCCC);
        int lineY = y + 110; for (var line : textRenderer.wrapLines(status, 300)) { context.drawTextWithShadow(textRenderer, line, width / 2 - 150, lineY, 0xFFDDDDDD); lineY += 10; }
    }
    @Override public void close() { client.setScreen(parent); }
}


