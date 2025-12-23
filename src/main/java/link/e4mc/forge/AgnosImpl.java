package link.e4mc.forge;

import link.e4mc.Agnos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

public class AgnosImpl extends Agnos {
    public boolean isClient() {
        return FMLLoader.getDist().equals(Dist.CLIENT);
    }

    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public Path jarPath() {
        return FMLLoader.getLoadingModList().getMods().stream().filter(modInfo -> modInfo.getModId().equals("e4mc_minecraft")).findAny().get().getOwningFile().getFile().getFilePath();
    }
}
