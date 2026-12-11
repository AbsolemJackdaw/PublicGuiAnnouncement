package subaraki.pga.mod;

import com.teamresourceful.resourcefulconfig.api.loader.Configurator;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import subaraki.pga.capability.ScreenData;
import subaraki.pga.config.Config;

import java.util.Optional;

public class Constants {

    public static final String MODID = "publicguiannouncement";
    public static final Logger LOG = LogManager.getLogger(MODID);
    public static final Configurator config = new Configurator(MODID);

    public static void registerConfig() {
        Constants.config.register(Config.class);
    }

    public class Reslocs {
        public static final Identifier RELOADLISTENER = Identifier.fromNamespaceAndPath(Constants.MODID, "screen_pack_reader");
    }
}
