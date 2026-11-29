package com.customicon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import java.awt.Desktop;
import java.nio.file.Path;
import java.util.List;
public final class IconScreen extends Screen {
    private final Screen parent;
    private EditBox path;
    private Component status = Component.translatable("customicon.hint");
    public IconScreen(Screen parent) { super(Component.translatable("customicon.title")); this.parent = parent; }
    @Override protected void init() {
        int x = width / 2 - 150, y = Math.max(35, height / 2 - 65);
        String previous = path == null ? "" : path.getValue();
        path = new EditBox(font, x, y, 300, 20, Component.translatable("customicon.path"));
        path.setMaxLength(4096);
        path.setValue(previous);
        addRenderableWidget(path);
        addRenderableWidget(Button.builder(Component.translatable("customicon.import"), b -> run(() -> {
            String value = path.getValue().trim();
            if (value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            IconService.importIcon(Path.of(value), minecraft.getWindow().handle());
        })).bounds(x, y + 26, 148, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("customicon.reload"), b -> run(() ->
            IconService.setEnabled(true, minecraft.getWindow().handle())
        )).bounds(x + 152, y + 26, 148, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("customicon.folder"), b -> run(() ->
            Desktop.getDesktop().open(IconService.root().toFile())
        )
        ).bounds(x, y + 52, 148, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("customicon.restore"), b -> run(() ->
            IconService.setEnabled(false, minecraft.getWindow().handle())
        )).bounds(x + 152, y + 52, 148, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(x, height - 28, 300, 20).build());
    }
    private interface Action { void run() throws Exception; }
    private void run(Action action) {
        try { action.run(); status = Component.translatable("customicon.success"); }
        catch (Exception e) { status = Component.translatable("customicon.error", e.getMessage()); CustomIconClient.LOGGER.warn("Icon action failed", e); }
    }
    @Override public void onFilesDrop(List<Path> paths) {
        if (!paths.isEmpty()) { path.setValue(paths.get(0).toString()); run(() -> IconService.importIcon(paths.get(0), minecraft.getWindow().handle())); }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF0202430);
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        int y = Math.max(35, height / 2 - 65);
        context.text(font, Component.translatable("customicon.path"), width / 2 - 150, y - 12, 0xFFCCCCCC);
        int lineY = y + 80; for (var line : font.split(status, 300)) { context.text(font, line, width / 2 - 150, lineY, 0xFFDDDDDD); lineY += 10; }
    }
    @Override public void onClose() { ClientUi.show(minecraft, parent); }
}





