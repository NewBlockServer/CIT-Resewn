package top.newblock.citresewn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import top.newblock.citresewn.CITResewnCommand;
import top.newblock.citresewn.config.CITResewnConfigScreenFactory;
import top.newblock.citresewn.platform.CITPlatform;

import static top.newblock.citresewn.CITResewnCommand.openConfig;

/**
 * Opens the config screen when running the "/citresewn config" command.
 * @see CITResewnCommand#openConfig
 */
@Mixin(ChatScreen.class)
public class ChatScreenMixin {
    /**
     * If {@link CITResewnCommand#openConfig} is true, changes the screen that's opened when the chat is closed to the config screen.
     * @see CITResewnCommand#openConfig
     */
    @ModifyArg(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    public Screen citresewn$redirectConfigScreen(Screen original) {
        if (openConfig) {
            openConfig = false;
            return CITPlatform.get().isAnyModLoaded("cloth-config2", "cloth_config") ?
                    CITResewnConfigScreenFactory.create(null) :
                    new AlertScreen(() -> Minecraft.getInstance().setScreenAndShow(null), Component.literal("CIT Resewn"), Component.literal("CIT Resewn requires Cloth Config to be able to show the config."));
        }

        return original;
    }
}
