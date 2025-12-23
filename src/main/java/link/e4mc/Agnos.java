package link.e4mc;

import java.nio.file.Path;

public abstract class Agnos {
    public static Agnos INSTANCE = null;

    public abstract boolean isClient();
    public abstract Path configDir();
    public abstract Path jarPath();
}
