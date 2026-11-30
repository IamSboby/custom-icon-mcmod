package com.customicon;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.nio.file.Path;
import java.util.List;
/** Version adapter keeps the file-drop override checked by the compiler. */
abstract class IconScreenBase extends BackgroundScreen {
    protected IconScreenBase(Text title) { super(title); }
    protected abstract void handleFiles(List<Path> paths);
    @Override public void onFilesDropped(List<Path> paths) { handleFiles(paths); }
}
