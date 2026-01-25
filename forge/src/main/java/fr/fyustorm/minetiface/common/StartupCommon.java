package fr.fyustorm.minetiface.common;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class StartupCommon {
    private static final Logger LOGGER = LoggerFactory.getLogger(StartupCommon.class);

    @SubscribeEvent
    public static void onCommonSetupEvent(FMLCommonSetupEvent event) {
        RegisterCommandsEvent.BUS.addListener(RegisterCommandEvent::onRegisterCommandEvent);
        LOGGER.info("Minetiface common setup");
    }
}
