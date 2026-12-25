package com.hbm.tileentity.network;

import api.hbm.conveyor.IConveyorBelt;
import api.hbm.conveyor.IEnterableBlock;

import com.hbm.entity.item.EntityMovingItem;
import com.hbm.inventory.container.ContainerCraneExtractor;
import com.hbm.inventory.gui.GUICraneExtractor;
import com.hbm.items.ModItems;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.InventoryUtil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCraneExtractor extends TileEntityCraneBase implements IGUIProvider, IControlReceiverFilter {
	
	public boolean isWhitelist = false;
	public boolean maxEject = false;
	public ModulePatternMatcher matcher;

	public TileEntityCraneExtractor() {
		super(20);
		this.matcher = new ModulePatternMatcher(9);
	}

	@Override
	public String getName() {
		return "container.craneExtractor";
	}

	@Override
	public void setInventorySlotContents(int i, ItemStack stack) {
		super.setInventorySlotContents(i, stack);
		
		if(stack != null) {
			
			if((stack.getItem() == ModItems.upgrade_ejector && i == 19) || (stack.getItem() == ModItems.upgrade_stack && i == 18)) {
				worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
			}
		}
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if(!worldObj.isRemote) {
			
			int delay = 20;
			
			if(slots[19] != null && slots[19].getItem() == ModItems.upgrade_ejector) {
				switch(slots[19].getItemDamage()) {
				case 0: delay = 10; break;
				case 1: delay = 5; break;
				case 2: delay = 2; break;
				}
			}
			
			if(worldObj.getTotalWorldTime() % delay == 0 && !this.worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord)) {
				int amount = 1;
				
				if(slots[18] != null && slots[18].getItem() == ModItems.upgrade_stack) {
					switch(slots[18].getItemDamage()) {
					case 0: amount = 4; break;
					case 1: amount = 16; break;
					case 2: amount = 64; break;
					}
				}

				ForgeDirection inputSide = getOutputSide(); // note the switcheroo!
				ForgeDirection outputSide = getInputSide();
				TileEntity te = worldObj.getTileEntity(xCoord + inputSide.offsetX, yCoord + inputSide.offsetY, zCoord + inputSide.offsetZ);
				Block b = worldObj.getBlock(xCoord + outputSide.offsetX, yCoord + outputSide.offsetY, zCoord + outputSide.offsetZ);
				
				int[] access = null;
				ISidedInventory sided = null;
				
				if(te instanceof ISidedInventory) {
					sided = (ISidedInventory) te;
					//access = sided.getAccessibleSlotsFromSide(dir.ordinal());
					access = masquerade(sided, inputSide.getOpposite().ordinal());
				}
				
				boolean hasSent = false;

				IConveyorBelt belt = null;
				
				if(b instanceof IConveyorBelt) {
					belt = (IConveyorBelt) b;
				}
					
				/* try to send items from a connected inv, if present */
				if(te instanceof IInventory) {
					
					IInventory inv = (IInventory) te;
					int size = access == null ? inv.getSizeInventory() : access.length;
					
					for(int i = 0; i < size; i++) {
						int index = access == null ? i : access[i];
						ItemStack stack = inv.getStackInSlot(index);
						
						if(stack != null && (sided == null || sided.canExtractItem(index, stack, inputSide.getOpposite().ordinal()))) {

							int maxTarget = Math.min(amount, stack.getMaxStackSize());
							if(this.maxEject && stack.stackSize < maxTarget) continue;
							boolean match = this.matchesFilter(stack);
							
							if((isWhitelist && match) || (!isWhitelist && !match)) {
								stack = stack.copy();
								int toSend = Math.min(amount, stack.stackSize);
								
								if (belt != null) {
									inv.decrStackSize(index, toSend);
									stack.stackSize = toSend;
									sendItem(stack, belt, outputSide);
								} else {
									stack.stackSize = toSend;
									ItemStack remaining = InventoryUtil.tryAddItemToInventory(this.slots, 9, 17, stack);
									inv.decrStackSize(index, toSend - (remaining == null ? 0 : remaining.stackSize));
								}
								hasSent = true;
								break;
							}
						}
					}
				}
				
				/* if no item has been sent, send buffered items while ignoring the filter */
				if(!hasSent && belt != null) {
					
					for(int i = 9; i < 18; i++) {
						ItemStack stack = slots[i];
						
						if(stack != null){
							stack = stack.copy();
							int toSend = Math.min(amount, stack.stackSize);
							
							int maxTarget = Math.min(amount, stack.getMaxStackSize());
							if(this.maxEject && stack.stackSize < maxTarget) continue;

							decrStackSize(i, toSend);
							stack.stackSize = toSend;
							sendItem(stack, belt, outputSide);

							break;
						}
					}
				}
			}

			this.networkPackNT(15);
		}
	}

	private void sendItem(ItemStack stack, IConveyorBelt belt, ForgeDirection outputSide) {
		EntityMovingItem moving = new EntityMovingItem(worldObj);
		Vec3 pos = Vec3.createVectorHelper(xCoord + 0.5 + outputSide.offsetX * 0.55, yCoord + 0.5 + outputSide.offsetY * 0.55, zCoord + 0.5 + outputSide.offsetZ * 0.55);
		Vec3 snap = belt.getClosestSnappingPosition(worldObj, xCoord + outputSide.offsetX, yCoord + outputSide.offsetY, zCoord + outputSide.offsetZ, pos);
		moving.setPosition(snap.xCoord, snap.yCoord, snap.zCoord);
		moving.setItemStack(stack);
		worldObj.spawnEntityInWorld(moving);

		if(belt instanceof IEnterableBlock) {
			IEnterableBlock enterable = (IEnterableBlock) belt;

			if(enterable.canItemEnter(worldObj, xCoord + outputSide.offsetX, yCoord + outputSide.offsetY, zCoord + outputSide.offsetZ, outputSide.getOpposite(), moving)) {
				enterable.onItemEnter(worldObj, xCoord + outputSide.offsetX, yCoord + outputSide.offsetY, zCoord + outputSide.offsetZ, outputSide.getOpposite(), moving);
				moving.setDead();
			}
		}
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		buf.writeBoolean(isWhitelist);
		buf.writeBoolean(maxEject);
		this.matcher.serialize(buf);
	}
	
	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		isWhitelist = buf.readBoolean();
		maxEject = buf.readBoolean();
		this.matcher.deserialize(buf);
	}
	
	public static int[] masquerade(ISidedInventory sided, int side) {
		
		if(sided instanceof TileEntityFurnace) {
			return new int[] {2};
		}
		
		return sided.getAccessibleSlotsFromSide(side);
	}
	
	public boolean matchesFilter(ItemStack stack) {
		
		for(int i = 0; i < 9; i++) {
			ItemStack filter = slots[i];
			
			if(filter != null && this.matcher.isValidForFilter(filter, i, stack)) {
				return true;
			}
		}
		
		return false;
	}

	@Override
	public void nextMode(int slot) {
		this.matcher.nextMode(worldObj, slots[slot], slot);
	}

	@Override
	public String getFilterMode(int slot) {
		return matcher.modes[slot];
	}

	@Override
	public void setFilterMode(int slot, String mode) {
		matcher.modes[slot] = mode;
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
		return new int[] { 9, 10, 11, 12, 13, 14, 15, 16, 17 };
	}

	@Override
	public boolean isItemValidForSlot(int i, ItemStack itemStack) {
		boolean match = this.matchesFilter(itemStack);
		
		return i > 8 && i < 18 && ((isWhitelist && match) || (!isWhitelist && !match));
	}

	@Override
	public boolean canExtractItem(int i, ItemStack itemStack, int j) {
		return i > 8 && i < 18;
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new ContainerCraneExtractor(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new GUICraneExtractor(player.inventory, this);
	}
	
	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		this.isWhitelist = nbt.getBoolean("isWhitelist");
		this.maxEject = nbt.getBoolean("maxEject");
		this.matcher.readFromNBT(nbt);
	}
	
	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("isWhitelist", this.isWhitelist);
		nbt.setBoolean("maxEject", this.maxEject);
		this.matcher.writeToNBT(nbt);
	}

	@Override
	public boolean hasPermission(EntityPlayer player) {
		return Vec3.createVectorHelper(xCoord - player.posX, yCoord - player.posY, zCoord - player.posZ).lengthVector() < 20;
	}

	@Override
	public void receiveControl(EntityPlayer player, NBTTagCompound data) {
		if(data.hasKey("whitelist")) {
			this.isWhitelist = !this.isWhitelist;
		}
		if(data.hasKey("maxEject")) {
			this.maxEject = !this.maxEject;
		}
		if(data.hasKey("slot")){
			setFilterContents(data);
		}
		this.markDirty();
	}

	@Override
	public int[] getFilterSlots() {
		return new int[] {0, 9};
	}
}
