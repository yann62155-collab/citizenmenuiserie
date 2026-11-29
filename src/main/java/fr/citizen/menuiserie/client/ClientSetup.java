package fr.citizen.menuiserie.client;

import fr.citizen.menuiserie.CitizenMenuiserie;
import fr.citizen.menuiserie.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = CitizenMenuiserie.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.MENUISERIE_MENU.get(), MenuiserieScreen::new);
        event.register(ModRegistry.KEY_MACHINE_MENU.get(), KeyMachineScreen::new);
    }
}
