package io.github.gummiangler.proxycommandmanager;

import com.google.inject.Inject;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.checkerframework.checker.units.qual.C;
import org.slf4j.Logger;

@Plugin(id = "proxycommandmanager", name = "ProxyCommandManager", version = BuildConstants.VERSION)
public class ProxyCommandManager {

    private final ProxyServer server;
    private final Logger logger;
    public static final MinecraftChannelIdentifier IDENTIFIER = MinecraftChannelIdentifier.from("proxycommandmanager:teleport");



    @Inject
    public ProxyCommandManager(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;

        logger.info("ProxyCommandManager v" + BuildConstants.VERSION);
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        server.getChannelRegistrar().register(IDENTIFIER);
        CommandManager commandManager = server.getCommandManager();
        CommandMeta commandMeta = commandManager.metaBuilder("vchallenge")
                .plugin(this)
                .build();
        BrigadierCommand commandToRegister = ChallengeCommand.createChallengeCommand(server);
        commandManager.register(commandMeta, commandToRegister);

    }
}
