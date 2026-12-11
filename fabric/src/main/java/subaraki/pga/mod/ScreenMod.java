package subaraki.pga.mod;

import net.fabricmc.api.ModInitializer;
import subaraki.pga.network.FabricNetwork;

public class ScreenMod extends Constants implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricNetwork.registerPackets();
        FabricNetwork.registerServer();
        Constants.registerConfig();
    }
}


