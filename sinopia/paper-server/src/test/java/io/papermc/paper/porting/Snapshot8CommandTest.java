package io.papermc.paper.porting;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import io.netty.buffer.Unpooled;
import io.papermc.paper.command.brigadier.argument.PaperArgumentTypes;
import io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.SerializableArgumentTypes;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.Validatable;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class Snapshot8CommandTest {
    @Test
    void brigadierBoundsSurviveTheNewVanillaWireCodec() throws Exception {
        var original = PaperArgumentTypes.serializable(IntegerArgumentType.integer(-4, 17)).argument();
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryHelper.registryAccess());
        try {
            SerializableArgumentTypes.STREAM_CODEC.encode(buffer, original);
            var decoded = SerializableArgumentTypes.STREAM_CODEC.decode(buffer).toBrigadier();
            assertEquals(17, decoded.parse(new StringReader("17")));
            assertThrows(CommandSyntaxException.class, () -> decoded.parse(new StringReader("18")));
            assertThrows(CommandSyntaxException.class, () -> decoded.parse(new StringReader("-5")));
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }

    @Test
    void publicRegistryArgumentCanStillParseWithoutAnExecutionSource() throws Exception {
        var arguments = new io.papermc.paper.command.brigadier.argument.VanillaArgumentProviderImpl();
        assertEquals(org.bukkit.Material.STONE, arguments.blockState().parse(new StringReader("minecraft:stone")).getType());
        assertNotNull(arguments.entities().parse(new StringReader("@e[type=minecraft:cow]")));
    }

    @Test
    void unknownArgumentsMustStillDeclareTheirNativeType() {
        ArgumentType<String> custom = StringReader::readString;
        assertFalse(PaperArgumentTypes.isRecognized(custom));
        assertThrows(IllegalArgumentException.class, () -> PaperArgumentTypes.serializable(custom));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void liveParseBoxRetainsPluginNodeParsingAndLateRegistration() throws Exception {
        Commands commands = new Commands(dispatcher -> {});
        CommandSourceStack source = Commands.createCompilationContext(PermissionSet.ALL_PERMISSIONS);
        ArgumentType<String> upper = new ArgumentType<>() {
            @Override
            public String parse(final StringReader reader) { return reader.readUnquotedString().toUpperCase(Locale.ROOT); }
            @Override
            public <S> String parse(final StringReader reader, final S sender) {
                assertSame(source, sender);
                return this.parse(reader);
            }
        };
        var root = Commands.literal("snapshot8plugin").build();
        root.addChild((CommandNode) new WrappedArgumentCommandNode<>("value", upper, StringArgumentType.word(), context -> 1,
            sender -> true, null, null, false, null));
        commands.getDispatcher().getRoot().addChild(root);
        var parsed = commands.parseBox().parse("snapshot8plugin mixed", source).unpack().getTopContext();
        assertEquals("MIXED", parsed.getArgument("value", String.class));
        assertSame(source, parsed.getSource());
    }

    @Test
    void liveSuggestionBoxKeepsThePluginSenderAndProvider() {
        CommandSourceStack source = Commands.createCompilationContext(PermissionSet.ALL_PERMISSIONS);
        Commands commands = new Commands(dispatcher -> dispatcher.register(Commands.literal("snapshot8suggest")
            .then(Commands.argument("value", StringArgumentType.word()).suggests((context, builder) -> {
                assertSame(source, context.getSource());
                return builder.suggest("plugin-value").buildFuture();
            }))));
        var suggestions = commands.suggestionBox().parse("snapshot8suggest ", source).computeSuggestions().join();
        assertEquals("plugin-value", suggestions.getList().getFirst().getText());
    }

    @Test
    void functionParsingKeepsTheOriginalCollectingValidationContext() throws Exception {
        var collecting = new ValidationWrapper.Provider.Collecting();
        ParseContext validation = new ParseContext.Simple(PermissionSet.ALL_PERMISSIONS, RegistryHelper.registryAccess(),
            FeatureFlags.REGISTRY.allFlags(), collecting);
        AtomicInteger validated = new AtomicInteger();
        Holder<Validatable> value = Holder.direct(context -> validated.incrementAndGet());
        ContextKeySet keys = new ContextKeySet.Builder().build();
        SerializableArgument<Integer> argument = new SerializableArgument<>() {
            @Override
            public Integer parse(final StringReader reader, final ParseContext context) throws CommandSyntaxException {
                assertSame(validation, context);
                context.getOrCreateValidationWrapper(value, keys);
                return reader.readInt();
            }
            @Override
            public Type<? extends SerializableArgument<Integer>> type() { return SerializableArgument.singletonType(this); }
        };
        Commands commands = new Commands(dispatcher -> dispatcher.register(Commands.literal("snapshot8validate")
            .then(Commands.argument("value", argument.toBrigadier()).executes(context -> 1))));
        commands.parseBox().parse("snapshot8validate 3", validation).unpack();
        assertEquals(0, validated.get(), "Compilation must collect validation rather than validate immediately");
        ProblemReporter.Collector problems = new ProblemReporter.Collector();
        collecting.validateAll(problems);
        assertEquals(1, validated.get());
        assertFalse(problems.hasErrors());
    }

    @Test
    void liveParseBoxRetainsPermissionChecks() throws Exception {
        Commands commands = new Commands(dispatcher -> dispatcher.register(Commands.literal("snapshot8permission")
            .requires(source -> source.permissions() == PermissionSet.ALL_PERMISSIONS).executes(context -> 1)));
        var denied = commands.parseBox().parse("snapshot8permission", Commands.createCompilationContext(PermissionSet.NO_PERMISSIONS));
        assertThrows(CommandSyntaxException.class, denied::unpack);
        assertNotNull(commands.parseBox().parse("snapshot8permission", Commands.createCompilationContext(PermissionSet.ALL_PERMISSIONS)).unpack());
    }
}
