package top.newblock.citresewn.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import top.newblock.citresewn.CITResewn;
import top.newblock.citresewn.CITResewnCommand;
import top.newblock.citresewn.config.CITResewnConfigScreenFactory;
import top.newblock.citresewn.platform.CITPlatform;

/**
 * NeoForge client entrypoint.
 */
@Mod(value = "citresewn", dist = Dist.CLIENT)
public class CITResewnNeoForge {
    public CITResewnNeoForge(IEventBus modBus, ModContainer container) {
        CITPlatform.set(new NeoForgePlatform());

        modBus.addListener(this::onClientSetup);
        NeoForge.EVENT_BUS.addListener(this::onRegisterClientCommands);

        if (CITPlatform.get().isModLoaded("cloth_config"))
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (mod, parent) -> CITResewnConfigScreenFactory.create(parent));
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        CITResewn.init();
    }

    private void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(CITResewnCommand.create(
                (context, message) -> context.getSource().sendSystemMessage(message)));
    }
}
