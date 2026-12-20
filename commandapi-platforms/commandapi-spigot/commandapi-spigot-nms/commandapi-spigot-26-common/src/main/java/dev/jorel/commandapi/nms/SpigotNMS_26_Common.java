package dev.jorel.commandapi.nms;

import com.google.common.collect.Collections2;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.JsonOps;
import dev.jorel.commandapi.CommandAPISpigot;
import dev.jorel.commandapi.CommandRegistrationStrategy;
import dev.jorel.commandapi.InternalSpigotConfig;
import dev.jorel.commandapi.SpigotCommandRegistration;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.command.BukkitCommandWrapper;
import org.bukkit.craftbukkit.command.NullCommandSender;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import org.bukkit.profile.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public abstract class SpigotNMS_26_Common extends CommandAPISpigot<CommandSourceStack> {
	public SpigotNMS_26_Common(InternalSpigotConfig config) {
		super(config);
	}

	// Implementation taken from io.papermc.paper.adventure.WrapperAwareSerializer#deserialize(Component)
	private String toJson(net.minecraft.network.chat.Component component) {
		MinecraftServer server = bukkitNMS().getMinecraftServer();
		RegistryAccess.Frozen access = server.registryAccess();
		RegistryOps<JsonElement> ops = access.createSerializationContext(JsonOps.INSTANCE);
		JsonElement element = ComponentSerialization.CODEC.encodeStart(ops, component)
			.getOrThrow(s -> new RuntimeException("Failed to encode Minecraft Component: " + component + "; " + s));
		return new Gson().toJson(element);
	}

	@Override
	public BaseComponent[] getChat(CommandContext<CommandSourceStack> cmdCtx, String key) throws CommandSyntaxException {
		return ComponentSerializer.parse(toJson(MessageArgument.getMessage(cmdCtx, key)));
	}

	@Override
	public BaseComponent[] getChatComponent(CommandContext<CommandSourceStack> cmdCtx, String key) throws CommandSyntaxException {
		return ComponentSerializer.parse(toJson(ComponentArgument.getResolvedComponent(cmdCtx, key)));
	}

	@Override
	public final List<PlayerProfile> getProfile(CommandContext<CommandSourceStack> cmdCtx, String key) throws CommandSyntaxException {
		GameProfileArgument.Result result = cmdCtx.getArgument(key, GameProfileArgument.Result.class);
		return new ArrayList<>(Collections2.transform(result.getNames(cmdCtx.getSource()), CraftPlayerProfile::new));
	}

	@Override
	public abstract NMS_Mojang_Common bukkitNMS();

	@Override
	public boolean isNullCommandSender(CommandSender sender) {
		return sender instanceof NullCommandSender;
	}

	@Override
	public CommandRegistrationStrategy<CommandSourceStack> createCommandRegistrationStrategy() {
		return new SpigotCommandRegistration<>(
			getDispatcherFromCommands(bukkitNMS().<MinecraftServer>getMinecraftServer().vanillaCommandDispatcher),
			(SimpleCommandMap) getCommandMap(),
			() -> getDispatcherFromCommands(bukkitNMS().<MinecraftServer>getMinecraftServer().getCommands()),
			command -> command instanceof VanillaCommandWrapper,
			node -> new VanillaCommandWrapper(bukkitNMS().<MinecraftServer>getMinecraftServer().vanillaCommandDispatcher, node),
			node -> node.getCommand() instanceof BukkitCommandWrapper
		);
	}

	protected abstract CommandDispatcher<CommandSourceStack> getDispatcherFromCommands(Commands commands);
}
