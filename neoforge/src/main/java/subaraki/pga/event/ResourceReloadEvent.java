package subaraki.pga.event;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import subaraki.pga.mod.Constants;
import subaraki.pga.mod.ScreenMod;
import subaraki.pga.util.ScreenPackReader;

@EventBusSubscriber(modid = ScreenMod.MODID)
public class ResourceReloadEvent {

    @SubscribeEvent
    public static void registerReloadListener(AddClientReloadListenersEvent event) {

        event.addListener(Identifier.fromNamespaceAndPath(Constants.MODID, "reload_key"), new ScreenPackReader());
    }

}
