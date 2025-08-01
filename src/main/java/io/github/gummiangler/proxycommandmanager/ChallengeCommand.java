package io.github.gummiangler.proxycommandmanager;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;

import java.util.Optional;

public final class ChallengeCommand {
    public static BrigadierCommand createChallengeCommand(final ProxyServer proxy) {
        LiteralCommandNode<CommandSource> challengeNode = BrigadierCommand.literalArgumentBuilder("vchallenge")
                .then(BrigadierCommand.literalArgumentBuilder("randomizer")
                        .executes(context -> {
                            CommandSource source = context.getSource();
                            if (!(source instanceof Player player)) {
                                source.sendMessage(Component.text("Nur Spieler können diesen Befehl ausführen."));
                                return Command.SINGLE_SUCCESS;
                            }

                            Optional<RegisteredServer> optionalServer = proxy.getServer("event");
                            if (optionalServer.isEmpty()) {
                                player.sendMessage(Component.text("Server 'event' existiert nicht."));
                                return Command.SINGLE_SUCCESS;
                            }

                            RegisteredServer eventServer = optionalServer.get();
                            Optional<ServerConnection> serverConnection = player.getCurrentServer();

                            ByteArrayDataOutput out = ByteStreams.newDataOutput();
                            out.writeUTF("randomizer");
                            byte[] data = out.toByteArray();
                            MinecraftChannelIdentifier identifier = MinecraftChannelIdentifier.from("proxycommandmanager:teleport");

                            if (serverConnection.isEmpty()) {
                                player.sendMessage(Component.text("Du bist mit keinem Server verbunden."));
                                return Command.SINGLE_SUCCESS;
                            }

                            String currentServerName = serverConnection.get().getServer().getServerInfo().getName();

                            if (currentServerName.equalsIgnoreCase("event")) {
                                sendPluginMessageToBackendUsingPlayer(player, identifier, data);
                            } else {
                                player.createConnectionRequest(eventServer).connect().thenAccept(result -> {
                                    if (result.isSuccessful()) {
                                        player.sendMessage(Component.text("Du wurdest zu event verbunden."));
                                        sendPluginMessageToBackendUsingPlayer(player, identifier, data);
                                    } else {
                                        player.sendMessage(Component.text("Verbindung zu event fehlgeschlagen."));
                                    }
                                });
                            }
                            return Command.SINGLE_SUCCESS;
                        }))
                .build();

        return new BrigadierCommand(challengeNode);
    }

    public static boolean sendPluginMessageToBackendUsingPlayer(Player player, ChannelIdentifier identifier, byte[] data) {
        return player.getCurrentServer()
                .map(connection -> connection.sendPluginMessage(identifier, data))
                .orElse(false);
    }
}

