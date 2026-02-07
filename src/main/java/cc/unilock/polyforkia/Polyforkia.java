package cc.unilock.polyforkia;

import cc.unilock.polyforkia.feature.HideArmor;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class Polyforkia implements ModInitializer {
	public static final String MOD_ID = "polyforkia";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final DynamicCommandExceptionType ERROR_INVALID_ITEM_COMPONENT = new DynamicCommandExceptionType(
		object -> Component.literal("Unknown data component type: "+object)
	);
	private static final DynamicCommandExceptionType ERROR_INVALID_ITEM_TAG = new DynamicCommandExceptionType(
		object -> Component.literal("Unknown item tag: "+object)
	);
	
	@Override
	public void onInitialize() {
		LOGGER.info("Polyforkia...");

		HideArmor.init();

		ServerPlayerEvents.JOIN.register(player -> {
			player.sendSystemMessage(Component.literal("Welcome!§f§a§i§r§x§a§e§r§o"));
		});

		// TODO: Port NeoForge's command
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
			dispatcher.register(literal("polyforkia").requires(ctx -> ctx.permissions().hasPermission(Permissions.COMMANDS_OWNER))
				.then(literal("dump")
					.then(literal("items_with")
						.then(literal("component")
							.then(argument("key", ResourceKeyArgument.key(Registries.DATA_COMPONENT_TYPE))
								.executes(ctx -> {
									ResourceKey<DataComponentType<?>> key = ResourceKeyArgument.getRegistryKey(ctx, "type", Registries.DATA_COMPONENT_TYPE, ERROR_INVALID_ITEM_COMPONENT);
									DataComponentType<?> type = ctx.getSource().registryAccess().lookupOrThrow(Registries.DATA_COMPONENT_TYPE).getValue(key);

									for (Holder<Item> holder : ctx.getSource().registryAccess().lookupOrThrow(Registries.ITEM).asHolderIdMap()) {
										if (holder.value().components().has(type)) {
											ctx.getSource().sendSystemMessage(Component.literal(holder.getRegisteredName()));
										}
									}

									return Command.SINGLE_SUCCESS;
								})
							)
						)
						.then(literal("tag")
							.then(argument("key", ResourceOrTagKeyArgument.resourceOrTagKey(Registries.ITEM))
								.executes(ctx -> {
									var key = ResourceOrTagKeyArgument.getResourceOrTagKey(ctx, "tag", Registries.ITEM, ERROR_INVALID_ITEM_TAG);

									for (Holder<Item> holder : ctx.getSource().registryAccess().lookupOrThrow(Registries.ITEM).asHolderIdMap()) {
										if (key.test(holder)) {
											ctx.getSource().sendSystemMessage(Component.literal(holder.getRegisteredName()));
										}
									}

									return Command.SINGLE_SUCCESS;
								})
							)
						)
					)
				)
			);
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
