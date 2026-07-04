package fr.fyustorm.minetiface;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import fr.fyustorm.minetiface.commons.config.MinetifaceConfig;
import fr.fyustorm.minetiface.commons.intiface.ToyController;
import io.github.blackspherefollower.buttplug4j.client.ButtplugClientDevice;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Mod("minetiface")
public class MinetifaceMod {
    public static final Logger LOGGER = LoggerFactory.getLogger(MinetifaceMod.class);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public MinetifaceMod() {
        LOGGER.info("Initializing minetiface");

        // Load config
        Path configFolder = Path.of("config");
        MinetifaceConfig.loadConfig(configFolder);

        // Register event listener for commands
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("minetiface-connect")
                .executes(this::commandConnect));

        event.getDispatcher().register(Commands.literal("minetiface-disconnect")
                .executes(this::commandDisconnect));
    }

    private int commandConnect(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        LOGGER.info("Connect command");
        try {
            if (ToyController.instance().isConnected()) {
                commandScan(context);
                return Command.SINGLE_SUCCESS;
            }

            ToyController.instance().connectServer();
            context.getSource().sendSuccess(() -> Component.translatable("commands.connect.success"), false);
            commandScan(context);
        } catch (URISyntaxException e) {
            throw new SimpleCommandExceptionType(
                    Component.translatable("commands.connect.invalid_address", MinetifaceConfig.INSTANCE.serverUrl))
                    .create();
        } catch (Exception e) {
            throw new SimpleCommandExceptionType(Component.translatable("commands.connect.error")).create();
        }
        return Command.SINGLE_SUCCESS;
    }

    private int commandDisconnect(CommandContext<CommandSourceStack> context) {
        LOGGER.info("Disconnect command");
        ToyController.instance().disconnectServer();
        context.getSource().sendSuccess(() -> Component.translatable("commands.disconnected"), false);
        return Command.SINGLE_SUCCESS;
    }

    private int commandScan(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        // Send scanning message on main thread
        context.getSource().sendSuccess(() -> Component.translatable("commands.connect.scan"), false);

        executor.submit(() -> {
            LOGGER.info("Scanning devices");
            List<ButtplugClientDevice> devices;
            try {
                devices = ToyController.instance().scanDevices().get();

                // Execute on main thread to update UI
                if (context.getSource().getServer() != null) {
                    context.getSource().getServer().execute(() -> {
                        if (devices.isEmpty()) {
                            context.getSource().sendSuccess(() -> Component.translatable("commands.connect.no_device"), false);
                            return;
                        }

                        String devicesStr = ToyController.instance().getDevicesString();

                        context.getSource().sendSuccess(() -> Component.translatable("commands.connect.devices", devices.size(), devicesStr), false);

                        context.getSource().sendSuccess(() -> Component.translatable("commands.connect.add_more"), false);
                    });
                }
            } catch (Exception e) {
                LOGGER.error("Error while scanning devices", e);
                if (context.getSource().getServer() != null) {
                    context.getSource().getServer().execute(() ->
                            context.getSource().sendFailure(Component.translatable("commands.connect.scan_failed", e.getMessage()))
                    );
                }
            }
        });
        return Command.SINGLE_SUCCESS;
    }
}
