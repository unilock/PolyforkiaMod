package cc.unilock.polyforkia.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VillagerTrades.EnchantBookForEmeralds.class)
public class VillagerTradesEnchantBookForEmeraldsMixin {
	@WrapOperation(method = "getOffer", at = @At(value = "NEW", target = "(Lnet/minecraft/core/Holder;I)Lnet/minecraft/world/item/enchantment/EnchantmentInstance;"))
	private EnchantmentInstance alwaysMaxLevel(Holder<Enchantment> enchantment, int level, Operation<EnchantmentInstance> original) {
		return original.call(enchantment, enchantment.value().getMaxLevel());
	}

	@Redirect(method = "getOffer", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
	private int alwaysLeastCost(RandomSource instance, int i) {
		return 0;
	}
}
