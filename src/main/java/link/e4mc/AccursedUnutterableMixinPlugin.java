package link.e4mc;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.jar.JarFile;

public class AccursedUnutterableMixinPlugin implements IMixinConfigPlugin {
    private static String remappingEnv;
    private static HashMap<String, String> notRefmap;

    @Override
    public void onLoad(String mixinPackage) {
        Agnos agnos = null;
        try {
            String gameVersion = FabricLoader.getInstance().getRawGameVersion();
            if (gameVersion.startsWith("1.") || gameVersion.contains("w")) {
                remappingEnv = "fabric";
                agnos = new link.e4mc.fabric.AgnosImpl();
            } else {
                remappingEnv = "mojmap";
            }
        } catch (Throwable ignored) {
            remappingEnv = "forge";
            agnos = new link.e4mc.forge.AgnosImpl();
        }
        if (!remappingEnv.equals("mojmap")) {
            Gson gson = new Gson();
            try (var jarFile = new JarFile(agnos.jarPath().toFile())) {
                try (var notRefmap = jarFile.getInputStream(jarFile.getEntry("e4mc_minecraft.not-refmap." + remappingEnv + ".json"))) {
                    AccursedUnutterableMixinPlugin.notRefmap = gson.fromJson(new String(notRefmap.readAllBytes(), StandardCharsets.UTF_8), HashMap.class);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public String getRefMapperConfig() {
        if (!remappingEnv.equals("mojmap")) {
            return "e4mc-refmap." + remappingEnv + ".json";
        }
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("link.e4mc.mixin.remap")) {
            return !"mojmap".equals(remappingEnv);
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.startsWith("link.e4mc.mixin.remap")) {
            for (MethodNode method : targetClass.methods) {
                method.desc = notRefmap.getOrDefault(method.desc, method.desc);
                method.signature = notRefmap.getOrDefault(method.signature, method.signature);
                for (LocalVariableNode localVariable : method.localVariables) {
                    localVariable.desc = notRefmap.getOrDefault(localVariable.desc, localVariable.desc);
                    localVariable.signature = notRefmap.getOrDefault(localVariable.signature, localVariable.signature);
                }
                for (AbstractInsnNode insn : method.instructions) {
                    if (insn instanceof FieldInsnNode) {
                        ((FieldInsnNode) insn).owner = notRefmap.getOrDefault(((FieldInsnNode) insn).owner, ((FieldInsnNode) insn).owner);
                        ((FieldInsnNode) insn).desc = notRefmap.getOrDefault(((FieldInsnNode) insn).desc, ((FieldInsnNode) insn).desc);
                        ((FieldInsnNode) insn).name = notRefmap.getOrDefault(((FieldInsnNode) insn).name, ((FieldInsnNode) insn).name);
                    } else if (insn instanceof InvokeDynamicInsnNode) {
                        for (int j = 0; j < ((InvokeDynamicInsnNode) insn).bsmArgs.length; j++) {
                            var bsmArg = ((InvokeDynamicInsnNode) insn).bsmArgs[j];
                            if (bsmArg instanceof Handle) {
                                var desc = ((Handle) bsmArg).getDesc();
                                var name = ((Handle) bsmArg).getName();
                                var owner = ((Handle) bsmArg).getOwner();
                                ((InvokeDynamicInsnNode) insn).bsmArgs[j] = new Handle(((Handle) bsmArg).getTag(), notRefmap.getOrDefault(owner, owner), notRefmap.getOrDefault(name, name), notRefmap.getOrDefault(desc, desc));
                            } else if (bsmArg instanceof Type) {
                                var desc = ((Type) bsmArg).getDescriptor();
                                ((InvokeDynamicInsnNode) insn).bsmArgs[j] = Type.getType(notRefmap.getOrDefault(desc, desc));
                            }
                        }
                        ((InvokeDynamicInsnNode) insn).desc = notRefmap.getOrDefault(((InvokeDynamicInsnNode) insn).desc, ((InvokeDynamicInsnNode) insn).desc);
                    } else if (insn instanceof TypeInsnNode) {
                        ((TypeInsnNode) insn).desc = notRefmap.getOrDefault(((TypeInsnNode) insn).desc, ((TypeInsnNode) insn).desc);
                    } else if (insn instanceof MethodInsnNode) {
                        var nameKey = ((MethodInsnNode) insn).owner + ";" + ((MethodInsnNode) insn).name;
                        ((MethodInsnNode) insn).owner = notRefmap.getOrDefault(((MethodInsnNode) insn).owner, ((MethodInsnNode) insn).owner);
                        ((MethodInsnNode) insn).desc = notRefmap.getOrDefault(((MethodInsnNode) insn).desc, ((MethodInsnNode) insn).desc);
                        ((MethodInsnNode) insn).name = notRefmap.getOrDefault(nameKey, ((MethodInsnNode) insn).name);
                    } else if (insn instanceof LdcInsnNode) {
                        var cst = ((LdcInsnNode) insn).cst;
                        if (cst instanceof Type) {
                            var desc = ((Type) cst).getDescriptor();
                            ((LdcInsnNode) insn).cst = Type.getType(notRefmap.getOrDefault(desc, desc));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}
