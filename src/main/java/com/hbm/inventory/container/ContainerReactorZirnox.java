package com.hbm.inventory.container;

import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.SlotTakeOnly;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerReactorZirnox extends Container {

	private TileEntityReactorZirnox zirnox;

	public ContainerReactorZirnox(InventoryPlayer invPlayer, TileEntityReactorZirnox te) {
		zirnox = te;

		// Rods
		this.addSlotToContainer(new Slot(te, 0, 28, 10));
		this.addSlotToContainer(new Slot(te, 1, 64, 10));
		this.addSlotToContainer(new Slot(te, 2, 100, 10));
		this.addSlotToContainer(new Slot(te, 3, 10, 28));
		this.addSlotToContainer(new Slot(te, 4, 46, 28));
		this.addSlotToContainer(new Slot(te, 5, 82, 28));
		this.addSlotToContainer(new Slot(te, 6, 118, 28));
		this.addSlotToContainer(new Slot(te, 7, 28, 46));
		this.addSlotToContainer(new Slot(te, 8, 64, 46));
		this.addSlotToContainer(new Slot(te, 9, 100, 46));
		this.addSlotToContainer(new Slot(te, 10, 10, 64));
		this.addSlotToContainer(new Slot(te, 11, 46, 64));
		this.addSlotToContainer(new Slot(te, 12, 82, 64));
		this.addSlotToContainer(new Slot(te, 13, 118, 64));
		this.addSlotToContainer(new Slot(te, 14, 28, 82));
		this.addSlotToContainer(new Slot(te, 15, 64, 82));
		this.addSlotToContainer(new Slot(te, 16, 100, 82));
		this.addSlotToContainer(new Slot(te, 17, 10, 100));
		this.addSlotToContainer(new Slot(te, 18, 46, 100));
		this.addSlotToContainer(new Slot(te, 19, 82, 100));
		this.addSlotToContainer(new Slot(te, 20, 118, 100));
		this.addSlotToContainer(new Slot(te, 21, 28, 118));
		this.addSlotToContainer(new Slot(te, 22, 64, 118));
		this.addSlotToContainer(new Slot(te, 23, 100, 118));

		// Fluid IO
		this.addSlotToContainer(new Slot(te, 24, 154, 122));
		this.addSlotToContainer(new SlotTakeOnly(te, 25, 172, 122));

		for(int i = 0; i < 3; i++) {
			for(int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 35 + j * 18, 169 + i * 18));
			}
		}

		for(int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 35 + i * 18, 227));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {

		ItemStack var3 = null;
		Slot slot = (Slot) this.inventorySlots.get(index);

		if(slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			var3 = stack.copy();

			if(index <= 25) {
				if(!this.mergeItemStack(stack, 25, this.inventorySlots.size(), true)) {
					return null;
				}
			} else {

				if(FluidContainerRegistry.getFluidContent(stack, Fluids.CARBONDIOXIDE) > 0) {
					if(!this.mergeItemStack(stack, 24, 25, false))
						return null;

				} else {

					if(stack.getItem() instanceof ItemZirnoxRod) {

						if(!this.mergeItemStack(stack, 0, 24, true))
							return null;
					} else {
						return null;
					}
				}
			}

			if(stack.stackSize == 0) {
				slot.putStack((ItemStack) null);
			} else {
				slot.onSlotChanged();
			}
		}

		return var3;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return zirnox.isUseableByPlayer(player);
	}
}