package com.hbm.items.tool;

import java.util.List;

import com.hbm.inventory.gui.GUIScreenDoorLinker;
import com.hbm.items.IItemControlReceiver;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.CompatExternal;
import com.hbm.util.i18n.I18nUtil;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemRTTYDoorLinker extends Item implements IItemControlReceiver, IGUIProvider {
	
	public static final String KEY_CHANNEL_CONTROL = "cchan";
	public static final String KEY_CHANNEL_STATE = "schan";
	public static final String KEY_POLLING_CONTROL = "cpoll";
	public static final String KEY_POLLING_STATE = "spoll";

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if(world.isRemote) player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
		return stack;
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float fX, float fY, float fZ) {
		if(!player.isSneaking()) return false;

		TileEntity te = CompatExternal.getCoreFromPos(world, x, y, z);
		if(!(te instanceof TileEntityDoorGeneric)) return false;

		if(world.isRemote) return true;

		TileEntityDoorGeneric door = (TileEntityDoorGeneric) te;

		if(door.isLocked() && !door.hasKey(player)) {
			sendMessage(player, "item.rtty_door_linker.needKey", EnumChatFormatting.RED);
			return true;
		}

		NBTTagCompound tag = stack.hasTagCompound() ? stack.stackTagCompound : new NBTTagCompound();
		String control = tag.getString(KEY_CHANNEL_CONTROL);
		String state = tag.getString(KEY_CHANNEL_STATE);

		if(!areChannelsValid(control, state)) {
			sendMessage(player, "item.rtty_door_linker.sameChannel", EnumChatFormatting.RED);
			return true;
		}

		door.linkROR(control, state, tag.getBoolean(KEY_POLLING_CONTROL), tag.getBoolean(KEY_POLLING_STATE));
		if(control.isEmpty() && state.isEmpty()) {
			sendMessage(player, "item.rtty_door_linker.removed", EnumChatFormatting.YELLOW);
		} else {
			sendMessage(player, "item.rtty_door_linker.installed", EnumChatFormatting.GREEN);
		}

		return true;
	}

	// If both channels were the same, the door would treat its own state as a command
	public static boolean areChannelsValid(String control, String state) {
		return control.isEmpty() || !control.equals(state);
	}

	private static void sendMessage(EntityPlayer player, String langKey, EnumChatFormatting color) {
		ChatComponentTranslation msg = new ChatComponentTranslation(langKey);
		msg.getChatStyle().setColor(color);
		player.addChatMessage(msg);
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
		addChannelInfo(stack, list, KEY_CHANNEL_CONTROL, "item.rtty_door_linker.control");
		addChannelInfo(stack, list, KEY_CHANNEL_STATE, "item.rtty_door_linker.state");
	}

	private static void addChannelInfo(ItemStack stack, List list, String nbtKey, String langKey) {
		String channel = stack.hasTagCompound() ? stack.stackTagCompound.getString(nbtKey) : "";
		String value = channel.isEmpty() ? EnumChatFormatting.RED + I18nUtil.resolveKey("item.rtty_door_linker.noChannel") : channel;
		list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey(langKey, value));
	}

	@Override
	public void receiveControl(EntityPlayer player, ItemStack stack, NBTTagCompound data) {
		if(data.hasKey(KEY_CHANNEL_CONTROL)) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setString(KEY_CHANNEL_CONTROL, data.getString(KEY_CHANNEL_CONTROL));
		}
		if(data.hasKey(KEY_CHANNEL_STATE)) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setString(KEY_CHANNEL_STATE, data.getString(KEY_CHANNEL_STATE));
		}
		if(data.hasKey(KEY_POLLING_CONTROL)) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setBoolean(KEY_POLLING_CONTROL, data.getBoolean(KEY_POLLING_CONTROL));
		}
		if(data.hasKey(KEY_POLLING_STATE)) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setBoolean(KEY_POLLING_STATE, data.getBoolean(KEY_POLLING_STATE));
		}
	}

	@Override public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) { return null; }
	@Override public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) { return new GUIScreenDoorLinker(player.getHeldItem()); }
}
