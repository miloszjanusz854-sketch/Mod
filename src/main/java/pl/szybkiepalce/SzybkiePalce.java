package pl.szybkiepalce;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SzybkiePalce implements ClientModInitializer {
    private static final Pattern WZOR = Pattern.compile(
            "^\\s*SZYBKIE PALCE!\\s*Przepisz słowo:\\s*([A-Za-z0-9]+)");
    private static final int OPOZNIENIE = 20; // 20 ticków = 1 sekunda

    private String slowo;
    private int licznik;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;
            String tekst = message.getString().replaceAll("§.", "");
            Matcher m = WZOR.matcher(tekst);
            if (m.find()) {
                slowo = m.group(1);
                licznik = OPOZNIENIE;
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (slowo == null || --licznik > 0) return;
            if (client.player != null) {
                client.player.networkHandler.sendChatMessage(slowo);
            }
            slowo = null;
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> slowo = null);
    }
}
