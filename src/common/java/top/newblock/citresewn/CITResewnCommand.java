package top.newblock.citresewn;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.network.chat.Component;
import top.newblock.citresewn.cit.*;
import top.newblock.citresewn.config.CITResewnConfig;
import top.newblock.citresewn.mixin.ChatScreenMixin;
import top.newblock.citresewn.pack.format.PropertyKey;
import top.newblock.citresewn.pack.format.PropertyValue;
import top.newblock.citresewn.platform.CITPlatform;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Logic for the /citresewn client command. The command tree itself is loader independent; each loader
 * registers it with its own dispatcher and feedback adapter.
 * Structure:
 * <pre>
 * /citresewn - General info command
 * /citresewn config - Opens the config gui(only when Cloth Config is present)
 * /citresewn analyze pack &lt;pack&gt; - Displays data for the given loaded cit pack.
 * </pre>
 */
public class CITResewnCommand {
    /**
     * @see ChatScreenMixin
     */
    public static boolean openConfig = false;

    /**
     * Sends a component back to the command source. Each loader provides its own adapter.
     * @param <S> the loader's command source type
     */
    @FunctionalInterface
    public interface FeedbackSender<S> {
        void send(CommandContext<S> context, Component message);
    }

    /**
     * Builds the loader independent /citresewn command tree.
     * @param feedback loader specific feedback adapter
     * @param <S> the loader's command source type
     * @return the command tree root
     */
    public static <S> LiteralArgumentBuilder<S> create(FeedbackSender<S> feedback) {
        return LiteralArgumentBuilder.<S>literal("citresewn")
                .executes(context -> {
                    feedback.send(context, Component.literal("CIT Resewn v" + CITPlatform.get().getModVersion() + ":"));
                    feedback.send(context, Component.literal("  Registered: " + CITRegistry.TYPES.values().stream().distinct().count() + " types and " + CITRegistry.CONDITIONS.values().stream().distinct().count() + " conditions"));

                    final boolean active = CITResewnConfig.INSTANCE.enabled && ActiveCITs.isActive();
                    feedback.send(context, Component.literal("  Active: " + (active ? "yes" : ("no, " + (CITResewnConfig.INSTANCE.enabled ? "no cit packs loaded" : "disabled in config")))));
                    if (active) {
                        feedback.send(context, Component.literal("   Loaded: " + ActiveCITs.getActive().cits.values().stream().mapToLong(Collection::size).sum() + " CITs from " + ActiveCITs.getActive().cits.values().stream().flatMap(Collection::stream).map(cit -> cit.packName).distinct().count() + " resourcepacks"));
                    }
                    feedback.send(context, Component.literal(""));

                    return 1;
                })
                .then(LiteralArgumentBuilder.<S>literal("config")
                        .executes(context -> { //citresewn config
                            openConfig = true;

                            return 1;
                        }))
                .then(LiteralArgumentBuilder.<S>literal("analyze")
                        .then(LiteralArgumentBuilder.<S>literal("pack")
                                .then(RequiredArgumentBuilder.<S, String>argument("pack", new LoadedCITPackArgument())
                                        .executes(context -> { //citresewn analyze <pack>
                                            final String pack = context.getArgument("pack", String.class);
                                            if (ActiveCITs.isActive()) {
                                                feedback.send(context, Component.literal("Analyzed CIT data of \"" + pack + "§r\":"));

                                                List<Component> builder = new ArrayList<>();

                                                for (Map.Entry<PropertyKey, Set<PropertyValue>> entry : ActiveCITs.getActive().globalProperties.properties.entrySet())
                                                    for (PropertyValue value : entry.getValue())
                                                        if (value.packName().equals(pack))
                                                            builder.add(Component.literal("  " + entry.getKey().toString() + (value.keyMetadata() == null ? "" : "." + value.keyMetadata()) + " = " + value.value()));
                                                if (!builder.isEmpty()) {
                                                    feedback.send(context, Component.literal(" Global Properties:"));
                                                    for (Component text : builder)
                                                        feedback.send(context, text);

                                                    builder.clear();
                                                }

                                                for (Map.Entry<Class<? extends CITType>, List<CIT<?>>> entry : ActiveCITs.getActive().cits.entrySet())
                                                    if (!entry.getValue().isEmpty()) {
                                                        long count = entry.getValue().stream().filter(cit -> cit.packName.equals(pack)).count();
                                                        if (count > 0)
                                                            builder.add(Component.literal("  " + CITRegistry.idOfType(entry.getKey()).toString() + " = " + count));
                                                    }
                                                if (!builder.isEmpty()) {
                                                    feedback.send(context, Component.literal(" Types:"));
                                                    for (Component text : builder)
                                                        feedback.send(context, text);

                                                    builder.clear();
                                                }

                                                List<CITCondition> conditions = ActiveCITs.getActive().cits.values().stream()
                                                        .flatMap(Collection::stream)
                                                        .filter(cit -> cit.packName.equals(pack))
                                                        .flatMap(cit -> Arrays.stream(cit.conditions))
                                                        .toList();
                                                if (!conditions.isEmpty())
                                                    feedback.send(context, Component.literal(" Utilizing " + conditions.size() + " conditions(" + conditions.stream().map(Object::getClass).distinct().count() + " unique condition types)"));
                                            } else
                                                feedback.send(context, Component.literal("Not active"));

                                            return 1;
                                        })
                                )
                        )
                );
    }

    /**
     * Greedy string argument that is limited to cit pack names loaded in {@link ActiveCITs}.
     */
    private static class LoadedCITPackArgument implements ArgumentType<String> {
        @Override
        public String parse(StringReader reader) throws CommandSyntaxException {
            StringBuilder builder = new StringBuilder();
            while (reader.canRead())
                builder.append(reader.read());

            String pack = builder.toString().trim();

            if (!getPacks().contains(pack)) {
                LiteralMessage message = new LiteralMessage("Could not find CIT pack");
                throw new CommandSyntaxException(new SimpleCommandExceptionType(message), message);
            }

            return pack;
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            return CompletableFuture.supplyAsync(() -> {
                for (String pack : getPacks()) {
                    builder.suggest(pack);
                }
                return builder.build();
            });
        }

        private static Set<String> getPacks() {
            if (ActiveCITs.isActive())
                return ActiveCITs.getActive().cits.values().stream()
                        .flatMap(Collection::stream)
                        .map(cit -> cit.packName)
                        .collect(Collectors.toSet());
            else
                return Collections.emptySet();
        }
    }
}
