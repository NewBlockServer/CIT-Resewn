package top.newblock.citresewn.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import top.newblock.citresewn.CITResewn;
import top.newblock.citresewn.CITResewnCommand;
import top.newblock.citresewn.platform.CITPlatform;

/**
 * Fabric client entrypoint.
 */
public class CITResewnFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CITPlatform.set(new FabricPlatform());

        CITResewn.init();

        if (FabricLoader.getInstance().isModLoaded("fabric-command-api-v2"))
            ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                    dispatcher.register(CITResewnCommand.create((context, message) -> context.getSource().sendFeedback(message))));
    }
}
