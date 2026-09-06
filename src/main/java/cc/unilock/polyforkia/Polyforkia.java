package cc.unilock.polyforkia;

import cc.unilock.polyforkia.feature.HideArmor;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Polyforkia implements ModInitializer {
	public static final String MOD_ID = "polyforkia";

	@Override
	public void onInitialize() {
		HideArmor.init();

//		ServerPlayerEvents.JOIN.register(player -> {
//			player.sendSystemMessage(Component.literal("Welcome!§f§a§i§r§x§a§e§r§o"));
//		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
