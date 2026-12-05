package com.animepowers.client;

import com.animepowers.AnimePowers;
import com.animepowers.network.ActivatePowerPacket;
import com.animepowers.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-Events auf dem Forge-Event-Bus: Tastendruck, Animations-Tick, Aufraeumen. */
@Mod.EventBusSubscriber(modid = AnimePowers.MOD_ID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();

        // Aktivierungstaste: der Server entscheidet anhand der bei ihm gespeicherten Auswahl
        while (ClientSetup.ACTIVATE_POWER_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                ModNetwork.CHANNEL.sendToServer(new ActivatePowerPacket());
            }
        }

        // Power Wheel oeffnen
        while (ClientSetup.POWER_WHEEL_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new PowerWheelScreen());
            }
        }

        if (!mc.isPaused()) {
            ClientPowerState.tick();
            ClientWingsState.tick(mc);
            ClientRasenganState.tick(mc);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientWingsState.clear();
        ClientRasenganState.clear();
        ClientPowerState.clear();
    }
}
