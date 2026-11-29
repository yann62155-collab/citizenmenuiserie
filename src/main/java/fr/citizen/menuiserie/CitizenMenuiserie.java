package fr.citizen.menuiserie;

import fr.citizen.menuiserie.network.ModNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Citizen Menuiserie : portes à clé, clés, établi de menuiserie et machine à clés.
 * NeoForge 21.1.215 / Minecraft 1.21.1 / Java 21.
 */
@Mod(CitizenMenuiserie.MODID)
public class CitizenMenuiserie {
    public static final String MODID = "citizenmenuiserie";

    public CitizenMenuiserie(IEventBus modBus, ModContainer container) {
        ModRegistry.register(modBus);
        modBus.addListener(ModNetwork::register);
    }
}
