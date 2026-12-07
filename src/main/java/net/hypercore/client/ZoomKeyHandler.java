package net.hypercore.client;

import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class ZoomKeyHandler {

    private static final KeyBinding ZOOM_KEY = new KeyBinding("key.hypercore.zoom", Keyboard.KEY_C, "key.categories.hypercore");
    private float currentZoomFactor = 1.0f;

    public ZoomKeyHandler() {
        ClientRegistry.registerKeyBinding(ZOOM_KEY);
    }

    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        float target = ZOOM_KEY.isKeyDown() ? 0.25f : 1.0f;
        currentZoomFactor += (target - currentZoomFactor) * 0.35f;
        if (Math.abs(1.0f - currentZoomFactor) > 0.005f) {
            event.setNewfov(event.getFov() * currentZoomFactor);
        }
    }
}
