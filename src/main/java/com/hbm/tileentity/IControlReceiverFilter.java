package com.hbm.tileentity;

import com.hbm.interfaces.IControlReceiver;

import com.hbm.interfaces.ICopiable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface IControlReceiverFilter extends IControlReceiver, ICopiable {
	
	void nextMode(int slot);
	String getFilterMode(int slot);
	void setFilterMode(int slot, String mode);

	@Override
	default void receiveControl(EntityPlayer player, NBTTagCompound data) {
		if(data.hasKey("slot")) {
			setFilterContents(data);
		}
	}

	/**
	 * Expects the implementor to be a tile entity and an IInventory
	 * @param nbt
	 */
	default void setFilterContents(NBTTagCompound nbt) {
		TileEntity tile = (TileEntity) this;
		IInventory inv = (IInventory) this;
		int slot = nbt.getInteger("slot");
		int[] filterRange = this.getFilterSlots();
		if (slot < filterRange[0] || slot >= filterRange[1]) return;
		NBTTagCompound stack = nbt.getCompoundTag("stack");
		ItemStack item = ItemStack.loadItemStackFromNBT(stack);
		if (item == null) return;
		item.stackSize = 1;
		inv.setInventorySlotContents(slot, item);
		setFilterMode(slot, null);  // Reset the filter mode
		nextMode(slot);
		tile.getWorldObj().markTileEntityChunkModified(tile.xCoord, tile.yCoord, tile.zCoord, tile);
	}
	/**
	 * Used for the copy tool
	 * @return The start and end (start inclusive, end exclusive) of the filter slots of the TE // seven, what the fuck?
	 */
	int[] getFilterSlots();

	@Override
	default NBTTagCompound getSettings(World world, int x, int y, int z) {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("items", copyFilters());
		return nbt;
	}

	@Override
	default void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
		pasteFilters(nbt, index);
	}

	/** Saves all filters with their match modes. Slots are counted from the first filter slot */
	default NBTTagList copyFilters() {
		IInventory inv = (IInventory) this;
		NBTTagList tags = new NBTTagList();
		int[] range = getFilterSlots();

		for (int i = range[0]; i < range[1]; i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack == null) continue;
			NBTTagCompound slotNBT = new NBTTagCompound();
			slotNBT.setByte("slot", (byte) (i - range[0]));
			stack.writeToNBT(slotNBT);
			String mode = getFilterMode(i);
			if (mode != null) {
				slotNBT.setString("mode", mode);
			}
			tags.appendTag(slotNBT);
		}

		return tags;
	}

	/** Pastes whatever filters fit. If the settings are from a sorter, index is the side to take the five filters from */
	default void pasteFilters(NBTTagCompound nbt, int index) {
		boolean router = nbt.hasKey("modes");
		if (!router && index != 0) return;

		int[] range = getFilterSlots();
		int offset = router ? index * 5 : 0;
		int count = router ? Math.min(5, range[1] - range[0]) : range[1] - range[0];
		NBTTagList items = nbt.getTagList("items", 10);

		for (int i = 0; i < items.tagCount(); i++) {
			NBTTagCompound slotNBT = items.getCompoundTagAt(i);
			int slot = slotNBT.getByte("slot") - offset;
			if (slot >= 0 && slot < count) {
				pasteFilter(slotNBT, slot + range[0]);
			}
		}
	}

	/** Puts a single filter from copyFilters into the given slot */
	default void pasteFilter(NBTTagCompound slotNBT, int slot) {
		ItemStack stack = ItemStack.loadItemStackFromNBT(slotNBT);
		if (stack == null) return;

		TileEntity tile = (TileEntity) this;
		((IInventory) this).setInventorySlotContents(slot, stack);

		if (slotNBT.hasKey("mode")) {
			setFilterMode(slot, slotNBT.getString("mode"));
		} else {
			setFilterMode(slot, null);
			nextMode(slot);
		}

		tile.getWorldObj().markTileEntityChunkModified(tile.xCoord, tile.yCoord, tile.zCoord, tile);
	}

	@Override
	default String[] infoForDisplay(World world, int x, int y, int z) {
		return new String[] { "copytool.filter" };
	}
}
