package link.e4mc.fabric;

import link.e4mc.Agnos;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class AgnosImpl extends Agnos {
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType().equals(EnvType.CLIENT);
    }

    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public Path jarPath() {
        return FabricLoader.getInstance().getModContainer("e4mc_minecraft").get().getOrigin().getPaths().get(0);
    }
}
