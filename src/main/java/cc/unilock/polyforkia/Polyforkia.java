package cc.unilock.polyforkia;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Polyforkia implements ModInitializer {
	public static final String MOD_ID = "polyforkia";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Polyforkia...");

		ServerPlayerEvents.JOIN.register(player -> {
			player.sendSystemMessage(Component.literal("Welcome!§f§a§i§r§x§a§e§r§o"));
		});
	}
}
