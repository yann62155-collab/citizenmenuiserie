package fr.citizen.menuiserie.bow;

import fr.citizen.menuiserie.CitizenMenuiserie;
import fr.citizen.menuiserie.ModRegistry;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Animation de bandage (proprietes pull / pulling) pour les arcs de la menuiserie. */
@EventBusSubscriber(modid = CitizenMenuiserie.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BowClient {
    private BowClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var holder : ModRegistry.BOWS.values()) {
                CitizenBowItem bow = holder.get();
                float draw = bow.type().drawTicks();
                ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> {
                    if (entity == null || entity.getUseItem() != stack) return 0.0F;
                    return (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / draw;
                });
                ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            }
        });
    }
}
