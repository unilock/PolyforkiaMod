/**
 * This class taken from Fabrication (https://github.com/FalsehoodMC/Fabrication/blob/3.0/1.21/src/main/java/com/unascribed/fabrication/features/FeatureHideArmor.java).
 * License:
 *
 * MIT License
 *
 * Copyright (c) 2020-2022 Una Thompson (unascribed), SFort, and contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package cc.unilock.polyforkia.feature;

import cc.unilock.polyforkia.Polyforkia;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.impl.attachment.sync.clientbound.ClientboundAttachmentSyncPayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.List;

import static net.minecraft.commands.Commands.literal;

@SuppressWarnings("UnstableApiUsage")
public class HideArmor {
	public static final AttachmentType<EnumSet<EquipmentSlot>> SUPPRESSED_SLOTS = AttachmentRegistry.create(
		Polyforkia.id("suppressed_slots"),
		builder -> builder
			.persistent(EquipmentSlot.CODEC.listOf().xmap(list -> Sets.newEnumSet(list, EquipmentSlot.class), Lists::newArrayList))
			.syncWith(EquipmentSlot.STREAM_CODEC.apply(ByteBufCodecs.list()).map(list -> Sets.newEnumSet(list, EquipmentSlot.class), Lists::newArrayList), (_, player) -> ServerPlayNetworking.canSend(player, ClientboundAttachmentSyncPayload.TYPE))
			.copyOnDeath()
			.initializer(() -> EnumSet.noneOf(EquipmentSlot.class))
	);

	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
			dispatcher.register(
				literal("hidearmor")
					.then(literal("head").executes(ctx -> toggle(ctx, true, EquipmentSlot.HEAD)))
					.then(literal("chest").executes(ctx -> toggle(ctx, true, EquipmentSlot.CHEST)))
					.then(literal("legs").executes(ctx -> toggle(ctx, true, EquipmentSlot.LEGS)))
					.then(literal("feet").executes(ctx -> toggle(ctx, true, EquipmentSlot.FEET)))
					.executes(ctx -> toggle(ctx, true, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET))
			);
			dispatcher.register(
				literal("showarmor")
					.then(literal("head").executes(ctx -> toggle(ctx, false, EquipmentSlot.HEAD)))
					.then(literal("chest").executes(ctx -> toggle(ctx, false, EquipmentSlot.CHEST)))
					.then(literal("legs").executes(ctx -> toggle(ctx, false, EquipmentSlot.LEGS)))
					.then(literal("feet").executes(ctx -> toggle(ctx, false, EquipmentSlot.FEET)))
					.executes(ctx -> toggle(ctx, false, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET))
			);
		});
	}

	private static int toggle(CommandContext<CommandSourceStack> ctx, boolean hide, EquipmentSlot... slots) throws CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();

		EnumSet<EquipmentSlot> suppressed = player.getAttachedOrCreate(SUPPRESSED_SLOTS);
		int toggled = 0;
		for (EquipmentSlot slot : slots) {
			if (hide) {
				if (suppressed.add(slot)) {
					toggled++;
				}
			} else {
				if (suppressed.remove(slot)) {
					toggled++;
				}
			}
		}
		player.setAttached(SUPPRESSED_SLOTS, suppressed);

		List<Pair<EquipmentSlot, ItemStack>> muddled = Lists.newArrayList();
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			muddled.add(Pair.of(slot, suppressed.contains(slot) ? ItemStack.EMPTY : player.getItemBySlot(slot)));
		}

		player.level().getChunkSource().sendToTrackingPlayers(player, new ClientboundSetEquipmentPacket(player.getId(), muddled));

		String verb = hide ? "hidden" : "shown";
		Component msg = toggled > 0 ? Component.literal((toggled == 4 ? "All" : toggled)+" armor slots "+verb) : Component.literal("All specified slots are already "+verb);
		ctx.getSource().sendSuccess(()->msg, false);

		return Command.SINGLE_SUCCESS;
	}

	public static List<Pair<EquipmentSlot, ItemStack>> muddle(Entity entity, List<Pair<EquipmentSlot, ItemStack>> equipmentList) {
		return Lists.transform(equipmentList, pair -> (pair != null && getSuppressedSlots(entity).contains(pair.getFirst())) ? Pair.of(pair.getFirst(), ItemStack.EMPTY) : pair);
	}

	public static EnumSet<EquipmentSlot> getSuppressedSlots(Entity entity) {
		if (entity.hasAttached(SUPPRESSED_SLOTS)) {
			return entity.getAttachedOrThrow(SUPPRESSED_SLOTS);
		}
		return EnumSet.noneOf(EquipmentSlot.class);
	}
}
