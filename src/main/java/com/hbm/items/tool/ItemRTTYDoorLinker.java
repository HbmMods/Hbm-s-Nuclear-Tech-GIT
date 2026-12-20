package com.hbm.items.tool;

import java.util.List;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.generic.BlockDoorGeneric;
import com.hbm.inventory.gui.GUIScreenDoorLinker;
import com.hbm.items.IItemControlReceiver;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.i18n.I18nUtil;

import net.minecraft.block.Block;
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
	
	public static final String KEY_CHANNEL_TRANSMIT = "tchan";
	public static final String KEY_CHANNEL_RECEIVE = "rchan";
	public static final String KEY_POLLING_TRANSMIT = "tpoll";
	public static final String KEY_POLLING_RECEIVE = "rpoll";
	public static final String KEY_PROPERTY_TRANSMIT = "tprop";

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if(world.isRemote) player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
		return stack;
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float fX, float fY, float fZ) {
		if(!player.isSneaking()) return false;

		Block block = world.getBlock(x, y, z);
		if(!(block instanceof BlockDoorGeneric)) return false;

		int[] core = ((BlockDummyable) block).findCore(world, x, y, z);
		if(core == null) return false;

		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if(!(te instanceof TileEntityDoorGeneric)) return false;

		if(world.isRemote) return true;

		TileEntityDoorGeneric door = (TileEntityDoorGeneric) te;
		NBTTagCompound tag = stack.hasTagCompound() ? stack.stackTagCompound : new NBTTagCompound();
		door.doorLinkerChannelTransmit = tag.getString(KEY_CHANNEL_TRANSMIT);
		door.doorLinkerChannelReceive = tag.getString(KEY_CHANNEL_RECEIVE);
		door.doorLinkerPollingTransmit = tag.getBoolean(KEY_POLLING_TRANSMIT);
		door.doorLinkerPollingReceive = tag.getBoolean(KEY_POLLING_RECEIVE);
		door.doorLinkerPropertyTransmit = tag.getString(KEY_PROPERTY_TRANSMIT);
		door.doorLinkerLastTransmittedValue = null;
		door.doorLinkerLastRTTYUpdate = 0;
		door.markDirty();

		ChatComponentTranslation msg = new ChatComponentTranslation("item.rtty_door_linker.installed");
		msg.getChatStyle().setColor(EnumChatFormatting.GREEN);
		player.addChatMessage(msg);

		return true;
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
		addChannelInfo(stack, list, KEY_CHANNEL_TRANSMIT, "item.rtty_door_linker.transmit");
		addChannelInfo(stack, list, KEY_CHANNEL_RECEIVE, "item.rtty_door_linker.receive");
	}

	private static void addChannelInfo(ItemStack stack, List list, String nbtKey, String langKey) {
		String channel = stack.hasTagCompound() ? stack.stackTagCompound.getString(nbtKey) : "";
		String value = channel.isEmpty() ? EnumChatFormatting.RED + I18nUtil.resolveKey("item.rtty_door_linker.noChannel") : channel;
		list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey(langKey, value));
	}

	@Override
	public void receiveControl(EntityPlayer player, ItemStack stack, NBTTagCompound data) {
		if(data.hasKey("tprop")) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setString(KEY_PROPERTY_TRANSMIT, data.getString(KEY_PROPERTY_TRANSMIT));
		}
		if(data.hasKey("tchan")) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setString(KEY_CHANNEL_TRANSMIT, data.getString(KEY_CHANNEL_TRANSMIT));
		}
		if(data.hasKey("rchan")) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setString(KEY_CHANNEL_RECEIVE, data.getString(KEY_CHANNEL_RECEIVE));
		}
		if(data.hasKey("tpoll")) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setBoolean(KEY_POLLING_TRANSMIT, data.getBoolean(KEY_POLLING_TRANSMIT));
		}
		if(data.hasKey("rpoll")) {
			if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
			stack.stackTagCompound.setBoolean(KEY_POLLING_RECEIVE, data.getBoolean(KEY_POLLING_RECEIVE));
		}
	}

	@Override public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) { return null; }
	@Override public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) { return new GUIScreenDoorLinker(player.getHeldItem()); }
}
