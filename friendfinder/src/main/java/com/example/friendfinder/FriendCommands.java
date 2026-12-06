
package com.example.friendfinder;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public class FriendCommands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("ff")
                .then(ClientCommandManager.literal("add")
                    .then(ClientCommandManager.argument("name", StringArgumentType.word())
                        .executes(c -> {
                            String n = StringArgumentType.getString(c, "name");
                            boolean ok = FriendConfig.INSTANCE.addFriend(n);
                            c.getSource().sendFeedback(Component.literal(ok ? "Added " + n : n + " is already a friend"));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("remove")
                    .then(ClientCommandManager.argument("name", StringArgumentType.word())
                        .executes(c -> {
                            String n = StringArgumentType.getString(c, "name");
                            boolean ok = FriendConfig.INSTANCE.removeFriend(n);
                            c.getSource().sendFeedback(Component.literal(ok ? "Removed " + n : n + " is not on your list"));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("list")
                    .executes(c -> {
                        c.getSource().sendFeedback(Component.literal("Friends: " + String.join(", ", FriendConfig.INSTANCE.friends)));
                        return 1;
                    }))));
    }
}
