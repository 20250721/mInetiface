package fr.fyustorm.minetiface.common;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import fr.fyustorm.minetiface.MinetifaceMod;
import fr.fyustorm.minetiface.commons.config.MinetifaceConfig;
import fr.fyustorm.minetiface.commons.intiface.ToyController;
import io.github.blackspherefollower.buttplug4j.client.ButtplugClientDevice;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URISyntaxException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MinetifaceCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinetifaceMod.class);

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        LiteralArgumentBuilder<CommandSourceStack> connectCommand = Commands.literal("minetiface-connect")
                .executes(o -> {
                    commandConnect(o);
                    return Command.SINGLE_SUCCESS;
                });

        LiteralArgumentBuilder<CommandSourceStack> disconnectCommand = Commands.literal("minetiface-disconnect")
                .executes(o -> {
                    commandDisconnect(o);
                    return Command.SINGLE_SUCCESS;
                });

        LiteralArgumentBuilder<CommandSourceStack> scanCommand = Commands.literal("minetiface-scan")
                .executes(o -> {
                    commandDisconnect(o);
                    return Command.SINGLE_SUCCESS;
                });

        dispatcher.register(connectCommand);
        dispatcher.register(disconnectCommand);
        dispatcher.register(scanCommand);

        LOGGER.info("Minetiface commands registered");
    }

    private static void commandConnect(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        LOGGER.info("Connect command");
        try {
            if (ToyController.instance().isConnected()) {
                commandScan(context);
                return;
            }

            ToyController.instance().connectServer();
            sendMessage(context, "commands.connect.success");
            commandScan(context);
        } catch (URISyntaxException e) {
            throw new SimpleCommandExceptionType(
                    Component.translatable("commands.connect.invalid_address", MinetifaceConfig.INSTANCE.serverUrl))
                    .create();
        } catch (Exception e) {
            throw new SimpleCommandExceptionType(Component.translatable("commands.connect.error")).create();
        }
    }

    private static void commandDisconnect(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        LOGGER.info("Disconnect command");
        ToyController.instance().disconnectServer();
        sendMessage(context, "commands.disconnected");
    }



    private static void commandScan(CommandContext<CommandSourceStack> context) {
        // 在主线程发送扫描提示
        sendMessageUnsafe(context, Component.translatable("commands.connect.scan"));

        executor.submit(() -> {
            LOGGER.info("Scanning devices");
            List<ButtplugClientDevice> devices;
            try {
                devices = ToyController.instance().scanDevices().get();

                context.getSource().getServer().execute(() -> {
                    if (devices.isEmpty()) {
                        sendMessageUnsafe(context, Component.translatable("commands.connect.no_device"));
                        return;
                    }

                    String devicesStr = ToyController.instance().getDevicesString();

                    sendMessageUnsafe(context, Component.translatable("commands.connect.devices", devices.size(), devicesStr));
                    sendMessageUnsafe(context, Component.translatable("commands.connect.add_more"));
                });
            } catch (Exception e) {
                LOGGER.error("Error while scanning devices", e);
                context.getSource().getServer().execute(() -> {
                    sendMessageUnsafe(context, Component.translatable("commands.connect.scan_failed", e.getMessage()));
                });
            }
        });
    }

    private static void sendMessage(CommandContext<CommandSourceStack> commandContext, Component finalText) throws CommandSyntaxException {
        Entity entity = commandContext.getSource().getEntity();
        if (entity == null) {
            return;
        }

        commandContext.getSource().getPlayerOrException().sendSystemMessage(finalText);
    }

    private static void sendMessage(CommandContext<CommandSourceStack> commandContext, String translationKey) throws CommandSyntaxException {
        Component finalText = Component.translatable(translationKey);
        sendMessage(commandContext, finalText);
    }

    private static void sendMessageUnsafe(CommandContext<CommandSourceStack> commandContext, Component finalText) {
        try {
            sendMessage(commandContext, finalText);
        } catch (CommandSyntaxException e) {
            LOGGER.error("Error while sending message", e);
        }
    }
}
