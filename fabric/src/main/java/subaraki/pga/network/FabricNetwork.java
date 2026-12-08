package subaraki.pga.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class FabricNetwork {

    public static void registerPackets() {
        PayloadTypeRegistry.clientboundPlay().register(CommonChannel.CPACKETSELF_TYPE, CommonChannel.CPACKETSELF_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CommonChannel.CPACKETTRACKING_TYPE, CommonChannel.CPACKETTRACKING_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CommonChannel.SPACKETSELF_TYPE, CommonChannel.SPACKETSELF_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CommonChannel.SPACKETTRACKING_TYPE, CommonChannel.SPACKETTRACKING_CODEC);

    }

    public static void registerServer() {
        ServerNetwork.registerPayloadHandler();
    }

    public static void registerClient() {
        ClientNetwork.registerPayloadHandler();
    }
}
