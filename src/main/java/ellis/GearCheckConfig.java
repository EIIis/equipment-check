package ellis;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("gearcheck")
public interface GearCheckConfig extends Config
{
	@ConfigSection(
		name = "General",
		description = "General plugin settings",
		position = 0
	)
	String generalSection = "general";

	@ConfigSection(
		name = "Chat Channels",
		description = "Enable or disable command in different chat channels",
		position = 1
	)
	String channelsSection = "channels";

	@ConfigSection(
		name = "Output",
		description = "Control how results are displayed",
		position = 2
	)
	String outputSection = "output";

	@ConfigItem(
		keyName = "enabled",
		name = "Enable Plugin",
		description = "Master toggle for the gear check plugin",
		position = 0,
		section = generalSection
	)
	default boolean enabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "friendsChatEnabled",
		name = "Friends Chat",
		description = "Respond to !gearc in Friends Chat",
		position = 0,
		section = channelsSection
	)
	default boolean friendsChatEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "publicChatEnabled",
		name = "Public Chat",
		description = "Respond to !gearc in Public Chat",
		position = 1,
		section = channelsSection
	)
	default boolean publicChatEnabled()
	{
		return false;
	}

	@ConfigItem(
		keyName = "clanChatEnabled",
		name = "Clan Chat",
		description = "Respond to !gearc in Clan Chat",
		position = 2,
		section = channelsSection
	)
	default boolean clanChatEnabled()
	{
		return false;
	}

	@ConfigItem(
		keyName = "privateChatEnabled",
		name = "Private Messages",
		description = "Respond to !gearc in Private Messages",
		position = 3,
		section = channelsSection
	)
	default boolean privateChatEnabled()
	{
		return false;
	}

	@ConfigItem(
		keyName = "broadcastResults",
		name = "Broadcast Results",
		description = "Broadcast gear check results to chat (currently not implemented, results are always private)",
		position = 0,
		section = outputSection
	)
	default boolean broadcastResults()
	{
		return false;
	}
}
