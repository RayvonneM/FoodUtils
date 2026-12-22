package com.FoodUtils;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.itemstats.ItemStatPlugin;


@Slf4j
@PluginDescriptor(
	name = "FoodUtils"
)
@PluginDependency(ItemStatPlugin.class)
public class FoodUtilsPlugin extends Plugin
{
	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ConsumableOverlay overlay;

	@Override
	protected void startUp() throws Exception
	{
		overlayManager.add(overlay);
		log.debug("Food Utils Running");
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		log.debug("Food Utils Stopped");
	}

	@Provides
	FoodUtilsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FoodUtilsConfig.class);
	}
}
