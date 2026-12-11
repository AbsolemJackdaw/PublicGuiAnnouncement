package subaraki.pga.mod;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import subaraki.pga.network.FabricNetwork;
import subaraki.pga.util.ScreenPackReader;

public class ScreenModClient extends Constants implements net.fabricmc.api.ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricNetwork.registerClient();
        ResourceLoader.get(PackType.CLIENT_RESOURCES)
                .registerReloadListener(
                        Constants.Reslocs.RELOADLISTENER,
                        new ScreenPackReader()
                );
    }
}
