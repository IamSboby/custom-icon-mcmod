package com.customicon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
public final class ClientUi { public static void show(Minecraft client, Screen screen) { client.gui.setScreen(screen); } }
