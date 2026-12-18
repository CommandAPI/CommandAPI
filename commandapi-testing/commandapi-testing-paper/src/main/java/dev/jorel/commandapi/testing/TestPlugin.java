package dev.jorel.commandapi.testing;

import com.mojang.brigadier.tree.CommandNode;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.CommandAPIPaper;
import dev.jorel.commandapi.arguments.AdvancementArgument;
import dev.jorel.commandapi.arguments.AngleArgument;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.AxisArgument;
import dev.jorel.commandapi.arguments.BiomeArgument;
import dev.jorel.commandapi.arguments.BlockPredicateArgument;
import dev.jorel.commandapi.arguments.BlockStateArgument;
import dev.jorel.commandapi.arguments.ChatArgument;
import dev.jorel.commandapi.arguments.ChatColorArgument;
import dev.jorel.commandapi.arguments.ChatComponentArgument;
import dev.jorel.commandapi.arguments.DoubleRangeArgument;
import dev.jorel.commandapi.arguments.EnchantmentArgument;
import dev.jorel.commandapi.arguments.EntitySelectorArgument;
import dev.jorel.commandapi.arguments.EntityTypeArgument;
import dev.jorel.commandapi.arguments.FunctionArgument;
import dev.jorel.commandapi.arguments.IntegerRangeArgument;
import dev.jorel.commandapi.arguments.ItemStackArgument;
import dev.jorel.commandapi.arguments.ItemStackPredicateArgument;
import dev.jorel.commandapi.arguments.Location2DArgument;
import dev.jorel.commandapi.arguments.LocationArgument;
import dev.jorel.commandapi.arguments.LocationType;
import dev.jorel.commandapi.arguments.LootTableArgument;
import dev.jorel.commandapi.arguments.MathOperationArgument;
import dev.jorel.commandapi.arguments.NamespacedKeyArgument;
import dev.jorel.commandapi.arguments.ObjectiveArgument;
import dev.jorel.commandapi.arguments.ObjectiveCriteriaArgument;
import dev.jorel.commandapi.arguments.ParticleArgument;
import dev.jorel.commandapi.arguments.PlayerProfileArgument;
import dev.jorel.commandapi.arguments.PotionEffectArgument;
import dev.jorel.commandapi.arguments.RecipeArgument;
import dev.jorel.commandapi.arguments.RotationArgument;
import dev.jorel.commandapi.arguments.ScoreHolderArgument;
import dev.jorel.commandapi.arguments.ScoreboardSlotArgument;
import dev.jorel.commandapi.arguments.SoundArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import dev.jorel.commandapi.arguments.TeamArgument;
import dev.jorel.commandapi.arguments.TimeArgument;
import dev.jorel.commandapi.arguments.UUIDArgument;
import dev.jorel.commandapi.arguments.WorldArgument;
import dev.jorel.commandapi.wrappers.DoubleRange;
import dev.jorel.commandapi.wrappers.FunctionWrapper;
import dev.jorel.commandapi.wrappers.IntegerRange;
import dev.jorel.commandapi.wrappers.Location2D;
import dev.jorel.commandapi.wrappers.MathOperation;
import dev.jorel.commandapi.wrappers.ParticleData;
import dev.jorel.commandapi.wrappers.Rotation;
import dev.jorel.commandapi.wrappers.ScoreboardSlot;
import net.kyori.adventure.chat.ChatType;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.advancement.Advancement;
import org.bukkit.block.Biome;
import org.bukkit.block.BlockState;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.loot.LootTable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class TestPlugin extends JavaPlugin {

	@Override
	public void onLoad() {
		register(() -> new AdvancementArgument("advancementtype"), Advancement.class, advancement -> advancement.key().asString());
		register(() -> new AngleArgument("angletype"), float.class, Object::toString);
		register(() -> new AxisArgument("axistype"), EnumSet.class, Object::toString);
		register(() -> new BiomeArgument("biome_biometype"), Biome.class, biome -> biome.getKey().asString());
		register(() -> new BiomeArgument.NamespacedKey("biome_keytype"), NamespacedKey.class, Object::toString);
		register(() -> new BlockPredicateArgument("blockpredicatetype"), Predicate.class, Object::toString);
		register(() -> new BlockStateArgument("blockstatetype"), BlockState.class, Object::toString);
		registerArgumentCommand(() -> new ChatArgument("chattype"), SignedMessage.class, (sender, message) -> sender.sendMessage(message, ChatType.CHAT.bind(Component.text("local"))));
		registerComponents(() -> new ChatColorArgument("chatcolortype"), NamedTextColor.class, color -> Component.text("Test", color));
		registerComponents(() -> new ChatComponentArgument("chatcomponenttype"), Component.class, Function.identity());
		register(() -> new EnchantmentArgument("enchantmenttype"), Enchantment.class, enchantment -> enchantment.key().asString());
		register(() -> new EntitySelectorArgument.OnePlayer("oneplayertype"), Player.class, Player::getName);
		register(() -> new EntitySelectorArgument.OneEntity("onenentitytype"), Entity.class, Entity::getName);
		register(() -> new EntitySelectorArgument.ManyPlayers("manyplayerstype"), Collection.class, Object::toString);
		register(() -> new EntitySelectorArgument.ManyEntities("manyentitiestype"), Collection.class, Object::toString);
		register(() -> new EntityTypeArgument("entitytype"), EntityType.class, Object::toString);
		register(() -> new DoubleRangeArgument("floatrangetype"), DoubleRange.class, range -> range.getLowerBound() + ".." + range.getUpperBound());
		register(() -> new FunctionArgument("functionstype"), FunctionWrapper[].class, Arrays::toString);
		register(() -> new IntegerRangeArgument("integerrangetype"), IntegerRange.class, range -> range.getLowerBound() + ".." + range.getUpperBound());
		register(() -> new ItemStackArgument("itemstacktype"), ItemStack.class, stack -> stack.getType().getItemTranslationKey());
		register(() -> new ItemStackPredicateArgument("itemstackpredicatetype"), Predicate.class, Object::toString);
		register(() -> new Location2DArgument("location2dblocktype", LocationType.BLOCK_POSITION), Location2D.class, loc -> loc.getX() + ", " + loc.getZ());
		register(() -> new Location2DArgument("location2dprecisetype", LocationType.PRECISE_POSITION, true), Location2D.class, loc -> loc.getX() + ", " + loc.getZ());
		register(() -> new LocationArgument("locationblocktype", LocationType.BLOCK_POSITION), Location.class, loc -> loc.getX() + ", " + loc.getY() + ", " + loc.getZ());
		register(() -> new LocationArgument("locationprecisetype", LocationType.PRECISE_POSITION, true), Location.class, loc -> loc.getX() + ", " + loc.getY() + ", " + loc.getZ());
		register(() -> new LootTableArgument("loottabletype"), LootTable.class, loot -> loot.key().asString());
		register(() -> new MathOperationArgument("mathoperationtype"), MathOperation.class, MathOperation::toString);
		register(() -> new NamespacedKeyArgument("namespacedkeytype"), NamespacedKey.class, NamespacedKey::asString);
		register(() -> new ObjectiveArgument("objectivetype"), Objective.class, Objective::getName);
		register(() -> new ObjectiveCriteriaArgument("objectivecriteriatype"), String.class, Function.identity());
		register(() -> new ParticleArgument("particletype"), ParticleData.class, data -> data.particle().toString());
		register(() -> new PlayerProfileArgument("playertype"), List.class, Object::toString);
		register(() -> new PotionEffectArgument("potioneffect_potioneffecttype"), PotionEffectType.class, PotionEffectType::toString);
		register(() -> new PotionEffectArgument.NamespacedKey("potioneffect_keytype"), NamespacedKey.class, NamespacedKey::asString);
		register(() -> new RecipeArgument("recipetype"), Recipe.class, recipe -> recipe.getResult().getType().getKey().asString());
		register(() -> new RotationArgument("rotationtype"), Rotation.class, rotation -> rotation.getYaw() + ", " + rotation.getPitch());
		register(() -> new ScoreboardSlotArgument("scoreboardslottype"), ScoreboardSlot.class, ScoreboardSlot::toString);
		register(() -> new ScoreHolderArgument.Single("scoreholder_singletype"), String.class, Function.identity());
		register(() -> new ScoreHolderArgument.Multiple("scoreholder_multipletype"), Collection.class, coll -> String.join(", ", coll));
		register(() -> new SoundArgument("sound_soundtype"), Sound.class, s -> s.key().asString());
		register(() -> new SoundArgument.NamespacedKey("sound_keytype"), NamespacedKey.class, NamespacedKey::asString);
		register(() -> new TeamArgument("teamtype"), Team.class, Team::getName);
		register(() -> new TimeArgument("timetype"), int.class, Object::toString);
		register(() -> new UUIDArgument("uuidtype"), UUID.class, UUID::toString);
		register(() -> new WorldArgument("worldtype"), World.class, World::getName);

		// Unregistration/Registration test commands
		registerExecutor(new StringArgument("register"), String.class, (name, sender) -> {
			new CommandAPICommand(name)
				.executes(info -> {
					info.sender().sendMessage(Component.text().content("Command /" + name + " was registered and executed successfully!"));
				})
				.register();
		});
		registerExecutor(new StringArgument("unregister")
				.replaceSuggestions(ArgumentSuggestions.strings(info -> CommandAPIPaper.getPaper()
					.getBrigadierDispatcher()
					.getRoot()
					.getChildren()
					.stream()
					.map(CommandNode::getName)
					.filter(name -> !fixedCommandNames.contains(name))
					.toArray(String[]::new)
				)),
			String.class,
			(name, sender) -> {
				if (fixedCommandNames.contains(name)) {
					sender.sendMessage(Component.text("Sorry, the command /" + name + " cannot be unregistered!", NamedTextColor.RED));
					return;
				}
				CommandAPI.unregister(name, true);
				sender.sendMessage(Component.text("Command " + name + " was unregistered successfully!", NamedTextColor.GREEN));
			}
		);
	}

	@Override
	public void onEnable() {
		CommandAPI.onEnable();
	}

	private final List<String> fixedCommandNames = new ArrayList<>();

	private <T> void registerArgumentCommand(Supplier<Argument<T>> argumentSupplier, Class<T> castType, BiConsumer<CommandSender, T> useArgument) {
		Argument<T> argument;
		try {
			argument = argumentSupplier.get();
		} catch (Throwable e) {
			CommandAPI.logException("Failed to create argument", e);
			return;
		}

		String commandName = argument.getNodeName();
		try {
			new CommandAPICommand(commandName)
				.withArguments(argument)
				.executes(info -> {
					T arg = info.args().getByClass(commandName, castType);
					useArgument.accept(info.sender(), arg);
				})
				.register();
		} catch (Throwable e) {
			CommandAPI.logException("Failed to create command", e);
			return;
		}

		fixedCommandNames.add(commandName);
	}

	private <T> void register(Supplier<Argument<T>> argument, Class<T> castType, Function<T, String> toString) {
		registerArgumentCommand(argument, castType, (sender, arg) -> sender.sendMessage(toString.apply(arg)));
	}

	private <T> void registerComponents(Supplier<Argument<T>> argument, Class<T> castType, Function<T, Component> toComponent) {
		registerArgumentCommand(argument, castType, (sender, arg) -> sender.sendMessage(toComponent.apply(arg)));
	}

	private <T> void registerExecutor(Argument<T> argument, Class<T> castType, BiConsumer<T, CommandSender> executor) {
		fixedCommandNames.add(argument.getNodeName());
		new CommandAPICommand(argument.getNodeName())
			.withArguments(argument)
			.executes(info -> {
				executor.accept(info.args().getByClass(argument.getNodeName(), castType), info.sender());
			})
			.register();
	}
}
