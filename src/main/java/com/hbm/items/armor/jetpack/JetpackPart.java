package com.hbm.items.armor.jetpack;

import java.util.List;

import org.lwjgl.opengl.GL11;

import com.hbm.handler.ArmorModHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;

public class JetpackPart extends ItemEnumMulti implements IItemRendererProvider {

	public JetpackPart() {
		super(EnumJetpackPart.class, true, true);
	}

	public static enum EnumJetpackPart {
		TANK_COALGAS(Fluids.COALGAS, 2_000_000, 0.75F),
		TANK_KEROSENE(Fluids.KEROSENE, 4_000_000, 1F),
		TANK_JETFUEL(Fluids.KEROSENE_REFORM, 8_000_000, 1.25F),
		EXTENSION_TANKS(12_000_000),
		THRUSTERS(0.1, 0.5D),
		THRUSTER_LARGE(0.3, 2.5D),
		STABILIZER,
		WINGS(true),
		WINGS_LMG(true),
		WINGS_HMG(true),
		WINGS_LASER(true),
		WINGS_ROCKET(true),
		WINGS_BOMB(true);
		
		public FluidType tankType;
		/** In µB */
		public int tankSize;
		public double velocity;
		public double fuelUsageMult = 1D;
		private boolean wings = false;
		
		private EnumJetpackPart() { }
		private EnumJetpackPart(int tankSize) { this(null, tankSize, 0F); }
		private EnumJetpackPart(boolean wings) { this.wings = wings; }
		
		private EnumJetpackPart(double velocity, double fuelUsageMult) {
			this.velocity = velocity;
			this.fuelUsageMult = fuelUsageMult;
		}

		private EnumJetpackPart(FluidType tankType, int tankSize, double velocity) {
			this.tankType = tankType;
			this.tankSize = tankSize;
			this.velocity = velocity;
		}
		
		public boolean isWings() { return wings; }
	}
	
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if(world.isRemote) return stack;
		ItemStack jetpack = getWornJetpack(player);
		if(jetpack == null) return stack;
		
		EnumJetpackPart part = EnumUtil.grabEnumSafely(EnumJetpackPart.class, stack.getItemDamage());
		
		// can't install anything that's already installed
		if(JetpackModular.isPartInstalled(jetpack, part)) return stack;
		
		// tank
		if(part.tankType != null) {
			EnumJetpackPart existingTank = JetpackModular.getInstalledTank(jetpack);
			JetpackModular.setFuel(jetpack, 0); // reset fuel on type change
			ejectAndReplace(stack, jetpack, player, existingTank, part);
			return stack;
		}
		
		// flight model
		if(part == EnumJetpackPart.STABILIZER || part.isWings()) {
			EnumJetpackPart existingModel = JetpackModular.getInstalledFlightModel(jetpack);
			ejectAndReplace(stack, jetpack, player, existingModel, part);
			return stack;
		}
		
		// thruster
		if(part.velocity > 0) {
			EnumJetpackPart existingThruster = JetpackModular.getInstalledThruster(jetpack);
			ejectAndReplace(stack, jetpack, player, existingThruster, part);
			return stack;
		}
		
		// extension tanks can't be installed without having tanks first
		if(part == EnumJetpackPart.EXTENSION_TANKS && JetpackModular.getInstalledTank(jetpack) == null) {
			return stack;
		}
		
		JetpackModular.togglePart(jetpack, part, true);
		stack.stackSize--;
		return stack;
	}
	
	/** If there supplied existing part is installed, eject it, finally install the new part */
	public static void ejectAndReplace(ItemStack stack, ItemStack jetpack, EntityPlayer player, EnumJetpackPart existing, EnumJetpackPart newPart) {
		JetpackModular.togglePart(jetpack, newPart, true);
		if(existing != null) {
			ejectPart(player, existing);
			JetpackModular.togglePart(jetpack, existing, false);
		}
		stack.stackSize--;
	}
	
	/** Tries to give the player that part, if that fails the part is dropped */
	public static void ejectPart(EntityPlayer player, EnumJetpackPart part) {
		if(player.capabilities.isCreativeMode) return;
		ItemStack stack = new ItemStack(ModItems.jetpack_part, 1, part.ordinal());
		if(!player.inventory.addItemStackToInventory(stack)) {
			player.entityDropItem(stack, 0F);
		}
	}
	
	public static ItemStack getWornJetpack(EntityPlayer player) {
		ItemStack stack = player.inventory.armorInventory[2];
		
		if(stack != null) {
			
			if(stack.getItem() == ModItems.jetpack_modular) {
				return stack;
			}
			
			ItemStack mod = ArmorModHandler.pryMods(stack)[ArmorModHandler.plate_only];
			
			if(mod != null && mod.getItem() == ModItems.jetpack_modular) {
				return mod;
			}
		}
		
		return null;
	}
	
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {

		for(String loc : I18nUtil.autoBreakWithParagraphs(Minecraft.getMinecraft().fontRenderer, I18nUtil.resolveKey(this.getUnlocalizedName(stack) + ".desc"), I18nUtil.STANDARD_AUTOBREAK)) {
			list.add(EnumChatFormatting.YELLOW + loc);
		}
	}

	@Override
	public Item getItemForRenderer() {
		return this;
	}

	@Override
	public IItemRenderer getRenderer() {
		return new ItemRenderBase( ) {
			public void renderInventory() { GL11.glTranslated(5, 13, 0); }
			public void renderNonInv() {
				GL11.glTranslated(1, 2, 1);
				GL11.glScaled(0.25, 0.25, 0.25);
			}
			public void renderCommonWithStack(ItemStack stack) {
				TextureManager texMan = Minecraft.getMinecraft().renderEngine;
				EnumJetpackPart part = EnumUtil.grabEnumSafely(EnumJetpackPart.class, stack.getItemDamage());
				double extension = 12;
				GL11.glRotated(180, 1, 0, 0);
				GL11.glShadeModel(GL11.GL_SMOOTH);
				switch(part) {
				case TANK_COALGAS:
				case TANK_JETFUEL:
				case TANK_KEROSENE:
					texMan.bindTexture(ResourceManager.jetpack_tank);
					ResourceManager.jetpack_universal.renderPart("Tank");
					break;
				case EXTENSION_TANKS:
					GL11.glTranslated(3, -2, 0);
					GL11.glScaled(0.875, 0.875, 0.875);
					texMan.bindTexture(ResourceManager.jetpack_tank);
					ResourceManager.jetpack_universal.renderPart("Tank");
					ResourceManager.jetpack_universal.renderPart("ExtensionTanks");
					break;
				case THRUSTERS:
					GL11.glScaled(0.75, 0.75, 0.75);
					texMan.bindTexture(ResourceManager.jetpack_thruster); ResourceManager.jetpack_universal.renderPart("Thrusters");
					break;
				case THRUSTER_LARGE:
					GL11.glTranslated(0, -0.5, 0);
					GL11.glScaled(0.625, 0.625, 0.625);
					texMan.bindTexture(ResourceManager.jetpack_thruster_large); ResourceManager.jetpack_universal.renderPart("ThrusterLarge");
					break;
				case STABILIZER:
					GL11.glTranslated(1, -0.5, 0);
					GL11.glScaled(0.75, 0.75, 0.75);
					texMan.bindTexture(ResourceManager.jetpack_stabilizer); ResourceManager.jetpack_universal.renderPart("Stabilizer");
					break;
				case WINGS:
					GL11.glTranslated(-1, 2, 0);
					GL11.glScaled(0.75, 0.75, 0.75);
					texMan.bindTexture(ResourceManager.jetpack_wings);
					GL11.glPushMatrix();
					GL11.glTranslated(-extension, 0, 0);
					ResourceManager.jetpack_universal.renderPart("WingLeft");
					GL11.glPopMatrix();
					GL11.glPushMatrix();
					GL11.glTranslated(extension, 0, 0);
					ResourceManager.jetpack_universal.renderPart("WingRight");
					GL11.glPopMatrix();
					break;
				case WINGS_LMG:
					GL11.glTranslated(-4.5, 6, 0);
					GL11.glScaled(0.625, 0.625, 0.625);
					renderWings(extension, ResourceManager.jetpack_lmg, "LMGLeft", "LMGRight");
					break;
				case WINGS_HMG:
					GL11.glTranslated(-4.5, 6, 0);
					GL11.glScaled(0.625, 0.625, 0.625);
					renderWings(extension, ResourceManager.jetpack_hmg, "HMGLeft", "HMGRight");
					break;
				case WINGS_LASER:
					GL11.glTranslated(-2.5, 3, 0);
					GL11.glScaled(0.75, 0.75, 0.75);
					renderWings(extension, ResourceManager.jetpack_laser, "LaserLeft", "LaserRight");
					break;
				case WINGS_ROCKET:
					GL11.glTranslated(-3, 5, 0);
					GL11.glScaled(0.6875, 0.6875, 0.6875);
					renderWings(extension, ResourceManager.jetpack_rocket, "RocketLeft", "RocketRight");
					break;
				case WINGS_BOMB:
					GL11.glTranslated(-4, 5, 0);
					GL11.glScaled(0.625, 0.625, 0.625);
					renderWings(extension, ResourceManager.jetpack_bomb, "BombLeft", "BombRight");
					double bScale = 3;
					GL11.glPushMatrix();
					GL11.glTranslated(-extension + 23, 3, -3);
					GL11.glRotated(90, 1, 0, 0);
					GL11.glScaled(bScale, bScale, bScale);
					Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fatman_mininuke_tex);
					ResourceManager.fatman.renderPart("MiniNuke");
					GL11.glPopMatrix();

					GL11.glPushMatrix();
					GL11.glTranslated(extension - 23, 3, -3);
					GL11.glRotated(90, 1, 0, 0);
					GL11.glScaled(bScale, bScale, bScale);
					Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fatman_mininuke_tex);
					ResourceManager.fatman.renderPart("MiniNuke");
					GL11.glPopMatrix();
					break;
				}
				texMan.bindTexture(ResourceManager.jetpack_base); ResourceManager.jetpack_universal.renderPart("Base");
				GL11.glShadeModel(GL11.GL_FLAT);
			}
			
			protected void renderWings(double extension, ResourceLocation texture, String left, String right) {
				TextureManager texMan = Minecraft.getMinecraft().renderEngine;
				
				GL11.glPushMatrix();
				GL11.glTranslated(-extension, 0, 0);
				texMan.bindTexture(ResourceManager.jetpack_wings);
				ResourceManager.jetpack_universal.renderPart("WingLeft");
				texMan.bindTexture(texture);
				ResourceManager.jetpack_universal.renderPart(left);
				GL11.glPopMatrix();
				GL11.glPushMatrix();
				GL11.glTranslated(extension, 0, 0);
				texMan.bindTexture(ResourceManager.jetpack_wings);
				ResourceManager.jetpack_universal.renderPart("WingRight");
				texMan.bindTexture(texture);
				ResourceManager.jetpack_universal.renderPart(right);
				GL11.glPopMatrix();
			}};
	}
}
