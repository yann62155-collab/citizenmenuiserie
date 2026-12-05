package fr.citizen.menuiserie.network;

import fr.citizen.menuiserie.DoorType;
import fr.citizen.menuiserie.KeyStyle;
import fr.citizen.menuiserie.menu.KeyMachineMenu;
import fr.citizen.menuiserie.menu.MenuiserieMenu;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(CraftDoorPayload.TYPE, CraftDoorPayload.STREAM_CODEC, ModNetwork::handleCraftDoor);
        registrar.playToServer(CraftExtraPayload.TYPE, CraftExtraPayload.STREAM_CODEC, ModNetwork::handleCraftExtra);
        registrar.playToServer(KeyMachinePayload.TYPE, KeyMachinePayload.STREAM_CODEC, ModNetwork::handleKeyMachine);
    }

    // Les gestionnaires s'exécutent sur le thread principal du serveur (comportement par défaut de NeoForge 21.1).
    private static void handleCraftDoor(CraftDoorPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        if (!(player.containerMenu instanceof MenuiserieMenu menu) || !menu.stillValid(player)) return;
        DoorType door = DoorType.byIndex(payload.doorType());
        KeyStyle key = KeyStyle.byIndex(payload.keyStyle());
        if (door == null || key == null) return;
        menu.craft(player, door, key, payload.lockName());
    }

    private static void handleCraftExtra(CraftExtraPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        if (!(player.containerMenu instanceof MenuiserieMenu menu) || !menu.stillValid(player)) return;
        menu.craftExtra(player, payload.id());
    }

    private static void handleKeyMachine(KeyMachinePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        if (!(player.containerMenu instanceof KeyMachineMenu menu) || !menu.stillValid(player)) return;
        menu.handleAction(player, payload.action(), payload.holder());
    }
}
