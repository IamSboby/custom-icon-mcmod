package com.customicon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import java.nio.file.Path;
import java.util.List;
public final class IconScreen extends Screen {
    private final Screen parent;
    private EditBox path;
    private Component status = IconText.of("customicon.hint");
    public IconScreen(Screen parent) { super(IconText.of("customicon.title")); this.parent = parent; }
    @Override protected void init() {
        int x = width / 2 - 150, y = Math.max(48, height / 2 - 72);
        String previous = path == null ? "" : path.getValue();
        path = new EditBox(font, x, y + 28, 204, 20, IconText.of("customicon.path"));
        path.setMaxLength(4096);
        path.setValue(previous);
        addRenderableWidget(path);
        addRenderableWidget(Button.builder(IconText.of("customicon.choose"), b -> {
            try {
                IconFilePicker.choose(IconText.of("customicon.choose").getString(), minecraft.getWindow().handle())
                    .whenComplete((selected, error) -> minecraft.execute(() -> {
                        if (error != null) {
                            status = IconText.of("customicon.error", error.getMessage());
                        } else if (selected != null) {
                            path.setValue(selected.toString());
                            run(() -> IconService.importIcon(selected, minecraft.getWindow().handle()));
                        }
                    }));
            } catch (Exception e) {
                status = IconText.of("customicon.error", e.getMessage());
                CustomIconClient.LOGGER.warn("Cannot open image picker", e);
            }
        }).bounds(x, y, 300, 20).build());
        addRenderableWidget(Button.builder(IconText.of("customicon.import"), b -> run(() -> {
            String value = path.getValue().trim();
            if (value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            IconService.importIcon(Path.of(value), minecraft.getWindow().handle());
        })).bounds(x + 208, y + 28, 92, 20).build());
        addRenderableWidget(Button.builder(IconText.of("customicon.reload"), b -> run(() ->
            IconService.setEnabled(true, minecraft.getWindow().handle())
        )).bounds(x, y + 56, 148, 20).build());
        addRenderableWidget(Button.builder(IconText.of("customicon.folder"), b -> run(() ->
            FolderOpener.open(IconService.root())
        )
        ).bounds(x + 152, y + 56, 148, 20).build());
        addRenderableWidget(Button.builder(IconText.of("customicon.restore"), b -> run(() ->
            IconService.setEnabled(false, minecraft.getWindow().handle())
        )).bounds(x, y + 82, 300, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(x, height - 28, 300, 20).build());
    }
    private interface Action { void run() throws Exception; }
    private void run(Action action) {
        try { action.run(); status = IconText.of("customicon.success"); }
        catch (Exception e) { status = IconText.of("customicon.error", e.getMessage()); CustomIconClient.LOGGER.warn("Icon action failed", e); }
    }
    @Override public void onFilesDrop(List<Path> paths) {
        if (!paths.isEmpty()) { path.setValue(paths.get(0).toString()); run(() -> IconService.importIcon(paths.get(0), minecraft.getWindow().handle())); }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {

        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        int y = Math.max(48, height / 2 - 72);
        context.text(font, IconText.of("customicon.subtitle"), width / 2 - 150, y - 14, 0xFFCCCCCC);
        int lineY = y + 110; for (var line : font.split(status, 300)) { context.text(font, line, width / 2 - 150, lineY, 0xFFDDDDDD); lineY += 10; }
    }
    @Override public void onClose() { ClientUi.show(minecraft, parent); }
}




