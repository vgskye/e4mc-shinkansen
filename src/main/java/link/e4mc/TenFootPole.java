package link.e4mc;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;

import java.io.IOException;
import java.util.function.Predicate;

public class TenFootPole {
    public static ArgumentBuilder<?, ?> allowOwner(LiteralArgumentBuilder<?> instance, Predicate<?> predicate) {
        return ((LiteralArgumentBuilder<CommandSourceStack>) instance).requires(src -> {
            try {
                if (Mirror.isSingleplayerOwner(src.getServer(), src.getPlayerOrException()))
                    return true;
            } catch (CommandSyntaxException ignored) {
            }
            return ((Predicate<CommandSourceStack>) predicate).test(src);
        });
    }

    public static Object playerListGetServer(Object playerList) {
        return ((PlayerList) playerList).getServer();
    }

    public static void loadPlayerList(Object playerList) {
        try {
            ((PlayerList) playerList).getBans().load();
        } catch (IOException e) {
            E4mcClient.LOGGER.warn("Failed to load user banlist: ", e);
        }
        try {
            ((PlayerList) playerList).getWhiteList().load();
        } catch (IOException e) {
            E4mcClient.LOGGER.warn("Failed to load whitelist: ", e);
        }
    }

    public static void sendMessage(Object message) {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().gui.getChat().addMessage((Component) message));
    }
}
