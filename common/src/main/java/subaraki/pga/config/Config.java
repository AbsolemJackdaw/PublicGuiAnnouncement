package subaraki.pga.config;

import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import subaraki.pga.mod.Constants;

@com.teamresourceful.resourcefulconfig.api.annotations.Config(value = Constants.MODID)
@ConfigInfo(titleTranslation = "config.title")
public class Config {
    @ConfigEntry(
            id = "thinkbubble",
            translation = "config.thinkbubble"
    )
    public static boolean THINK_BUBBLE = false;

    @ConfigEntry(
            id = "followbubble",
            translation = "config.followbubble"
    )
    public static Bubble FOLLOW_BUBBLE = Bubble.NONE;

    public static boolean renderDefault() {
        return !THINK_BUBBLE;
    }

    public enum Bubble {
        NONE,
        PLAYER,
        CAMERA
    }
}
