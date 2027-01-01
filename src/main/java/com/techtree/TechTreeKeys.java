package com.techtree;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

@Mod.EventBusSubscriber(modid = TechTree.ID, value = Side.CLIENT)
public class TechTreeKeys {
    private static final KeyBinding OPEN = new KeyBinding("key.techtree.open", Keyboard.KEY_K, "TechTree");

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN);
    }

    @SubscribeEvent
    public static void onKey(InputEvent.KeyInputEvent e) {
        if (OPEN.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new GuiTechTree());
    }
}
