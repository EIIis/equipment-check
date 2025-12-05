package ellis;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@PluginDescriptor(
	name = "Gear Check",
	description = "Checks equipped gear and reports missing slots via !gearc command",
	tags = {"gear", "equipment", "pvm", "inventory"}
)
public class GearCheckPlugin extends Plugin
{
	private static final String COMMAND_TRIGGER = "!gearc";

	@Inject
	private Client client;

	@Inject
	private ItemManager itemManager;

	@Inject
	private GearCheckConfig config;

	@Override
	protected void startUp() throws Exception
	{
		log.info("Gear Check plugin started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.info("Gear Check plugin stopped!");
	}

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		// Check if plugin is enabled
		if (!config.enabled())
		{
			return;
		}

		// Check if message is the command
		String message = chatMessage.getMessage();
		if (message == null || !message.equals(COMMAND_TRIGGER))
		{
			return;
		}

		// Check if command is from local player
		if (!isCommandFromLocalPlayer(chatMessage))
		{
			return;
		}

		// Check if we should respond to this channel
		if (!shouldRespondToChannel(chatMessage.getType()))
		{
			return;
		}

		// Perform gear check
		performGearCheck();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		// Placeholder for future features
		// Could be used for:
		// Automatic gear checks on death
		// Gear check reminders when entering certain areas
		// Statistics tracking
	}

	/**
	 * Verifies that the command was sent by the local player
	 */
	private boolean isCommandFromLocalPlayer(ChatMessage chatMessage)
	{
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null)
		{
			return false;
		}

		String localPlayerName = localPlayer.getName();
		String messageSender = chatMessage.getName();

		return localPlayerName != null && localPlayerName.equals(messageSender);
	}

	/**
	 * Checks if the plugin should respond to commands in this chat channel
	 */
	private boolean shouldRespondToChannel(ChatMessageType chatMessageType)
	{
		switch (chatMessageType)
		{
			case FRIENDSCHAT:
				return config.friendsChatEnabled();
			case PUBLICCHAT:
				return config.publicChatEnabled();
			case CLAN_CHAT:
			case CLAN_GIM_CHAT:
			case CLAN_MESSAGE:
				return config.clanChatEnabled();
			case PRIVATECHAT:
			case PRIVATECHATOUT:
				return config.privateChatEnabled();
			default:
				return false;
		}
	}

	/**
	 * Performs the gear check and sends results to player
	 */
	private void performGearCheck()
	{
		ItemContainer equipment = client.getItemContainer(InventoryID.EQUIPMENT);

		if (equipment == null)
		{
			sendGearCheckResult("Unable to check equipment. Please try again.");
			return;
		}

		List<EquipmentInventorySlot> missingSlots = findMissingSlots(equipment);

		if (missingSlots.isEmpty())
		{
			sendGearCheckResult("All equipment slots are filled");
		}
		else
		{
			String message = formatMissingSlots(missingSlots);
			sendGearCheckResult(message);
		}
	}

	/**
	 * Finds all missing equipment slots
	 */
	private List<EquipmentInventorySlot> findMissingSlots(ItemContainer equipment)
	{
		List<EquipmentInventorySlot> missing = new ArrayList<>();

		// Check all equipment slots
		for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
		{
			Item item = equipment.getItem(slot.getSlotIdx());

			// Skip if slot has an item
			if (item != null && item.getId() != -1)
			{
				continue;
			}

			// Special case: Shield slot when two-handed weapon equipped
			if (slot == EquipmentInventorySlot.SHIELD)
			{
				Item weapon = equipment.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
				if (weapon != null && weapon.getId() != -1 && isTwoHanded(weapon))
				{
					continue; // Skip shield slot if 2H weapon equipped
				}
			}

			missing.add(slot);
		}

		return missing;
	}

	/**
	 * Detects if a weapon is two-handed by checking the weapon's name
	 * This is a practical approach using common naming patterns in OSRS
	 */
	private boolean isTwoHanded(Item weapon)
	{
		ItemComposition itemComposition = itemManager.getItemComposition(weapon.getId());

		if (itemComposition == null)
		{
			return false;
		}

		String itemName = itemComposition.getName().toLowerCase();

		// Check for common two-handed weapon patterns
		// Bows and crossbows (except Karil's)
		if (itemName.contains("bow") && !itemName.contains("karil"))
		{
			return true;
		}

		// Two-handed swords and weapons with "2h" in the name
		if (itemName.contains("2h") || itemName.contains("two-hand") || itemName.contains("two hand"))
		{
			return true;
		}

		// Godswords
		if (itemName.contains("godsword"))
		{
			return true;
		}

		// Specific two-handed weapons
		if (itemName.contains("halberd") || itemName.contains("spear") ||
			itemName.contains("lance") || itemName.contains("scythe") ||
			itemName.contains("banner") || itemName.contains("staff") ||
			itemName.contains("salamander") || itemName.contains("chinchompa"))
		{
			return true;
		}

		// Crystal bow variants
		if (itemName.contains("crystal bow"))
		{
			return true;
		}

		// Specific items that are two-handed
		if (itemName.equals("saradomin sword") || itemName.equals("elder maul") ||
			itemName.equals("ancient mace") || itemName.equals("battleaxe") ||
			itemName.contains("greataxe") || itemName.contains("maul"))
		{
			return true;
		}

		return false;
	}

	/**
	 * Converts equipment slot enum to human-readable name
	 */
	private String getSlotDisplayName(EquipmentInventorySlot slot)
	{
		switch (slot)
		{
			case HEAD:
				return "Head";
			case CAPE:
				return "Cape";
			case AMULET:
				return "Amulet";
			case WEAPON:
				return "Weapon";
			case BODY:
				return "Body";
			case SHIELD:
				return "Shield";
			case LEGS:
				return "Legs";
			case GLOVES:
				return "Gloves";
			case BOOTS:
				return "Boots";
			case RING:
				return "Ring";
			case AMMO:
				return "Ammo";
			default:
				return slot.name();
		}
	}

	/**
	 * Formats missing slots into a comma-separated message
	 */
	private String formatMissingSlots(List<EquipmentInventorySlot> missingSlots)
	{
		StringBuilder sb = new StringBuilder("Missing slots: ");

		for (int i = 0; i < missingSlots.size(); i++)
		{
			sb.append(getSlotDisplayName(missingSlots.get(i)));

			if (i < missingSlots.size() - 1)
			{
				sb.append(", ");
			}
		}

		return sb.toString();
	}

	/**
	 * Sends a private game message to the player
	 */
	private void sendGearCheckResult(String message)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", message, null);
	}

	@Provides
	GearCheckConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(GearCheckConfig.class);
	}
}
