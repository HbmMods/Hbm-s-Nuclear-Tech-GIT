package com.hbm.items.armor.jetpack;

import java.util.List;

import org.lwjgl.opengl.GL11;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.handler.HbmKeybinds.EnumKeybind;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ItemArmorMod;
import com.hbm.items.armor.jetpack.JetpackPart.EnumJetpackPart;
import com.hbm.items.weapon.sedna.factory.XFactoryJetpack;
import com.hbm.main.NTMSounds;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelJetpackModular;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.util.ArmorUtil;
import com.hbm.util.EnumUtil;
import com.hbm.util.Vec3NT;
import com.hbm.util.i18n.I18nUtil;

import api.hbm.fluidmk2.IFillableItem;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.event.RenderPlayerEvent;

public class JetpackModular extends ItemArmorMod implements IItemRendererProvider, IFillableItem {

	public static final String KEY_FUEL = "fuel";
	public static final String KEY_MODE = "mode";
	public static final String KEY_COOLDOWN = "cooldown";
	public static final String KEY_SHOTSFIRED = "shotsfired";
	public static final String KEY_THROTTLE = "throttle";

	public JetpackModular() {
		super(ArmorModHandler.plate_only, false, true, false, false);
	}
	
	@Override
	public void modUpdate(EntityLivingBase entity, ItemStack armor) {
		if(!(entity instanceof EntityPlayer)) return;
		
		ItemStack jetpack = ArmorModHandler.pryMods(armor)[ArmorModHandler.plate_only];
		if(jetpack == null) return;
				
		onArmorTick(entity.worldObj, (EntityPlayer)entity, jetpack);
		ArmorModHandler.applyMod(armor, jetpack);
	}
	
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		
		if(!player.isSneaking()) {
			int i = 3 - 1;
			ItemStack currentArmor = player.getCurrentArmor(i);
	
			if(currentArmor == null) {
				player.setCurrentItemOrArmor(i + 1, stack.copy());
				stack.stackSize = 0;
			}
		} else if(!world.isRemote) {
			
			boolean[] parts = this.getInstalledParts(stack);
			
			for(int i = 0; i < parts.length; i++) {
				boolean installed = parts[i];
				if(!installed) continue;
				EnumJetpackPart part = EnumJetpackPart.values()[i];
				ItemStack partItem = new ItemStack(ModItems.jetpack_part, 1, part.ordinal());
				if(!player.inventory.addItemStackToInventory(partItem)) {
					player.entityDropItem(partItem, 0F);
				}
				this.togglePart(stack, part, false);
			}
			
			player.inventoryContainer.detectAndSendChanges();
		}

		return stack;
	}

	@Override
	public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
		HbmPlayerProps props = HbmPlayerProps.getData(player);
		props.prevVelocity = new Vec3NT(player.motionX, player.motionY, player.motionZ).lengthVector();
		props.wasFlying = false;
		props.jetpackPowered = false;
		
		if("HbMinecraft".equals(player.getCommandSenderName())) this.setFuel(stack, (int) (this.getMaxFuel(stack) * 0.95));
		
		int cooldown = getCooldown(stack);
		if(cooldown > 1) setCooldown(stack, cooldown - 1);
		
		if(!world.isRemote) {
			
			if(props.getKeyPressed(EnumKeybind.RELOAD) && player.onGround) {
				this.onReload(player, stack);
			}
			
			if(props.getKeyPressed(EnumKeybind.THROTTLE_UP_JETPACK)) this.setThrottle(stack, this.getThrottle(stack) + 1D / 60D);
			if(props.getKeyPressed(EnumKeybind.THROTTLE_DOWN_JETPACK)) this.setThrottle(stack, this.getThrottle(stack) - 1D / 60D);
		}
		
		if(player.ridingEntity != null) return;
		
		JetpackMode mode = this.getMode(stack);
		props.lastJetpackMode = mode;
		props.prevWingExtension = props.wingExtension;
		double speed = 0.2D;
		
		if(props.enableBackpack && (mode == JetpackMode.GLIDE || mode == JetpackMode.POWERED_GLIDER)) {
			props.wingExtension += speed;
			if(props.wingExtension > 1) props.wingExtension = 1D;
		} else {
			props.wingExtension -= speed;
			if(props.wingExtension < 0) props.wingExtension = 0D;
		}
		
		if(!props.enableBackpack) return;
		
		ArmorUtil.resetFlightTime(player);
		
		if(!world.isRemote && props.getKeyPressed(EnumKeybind.GUN_JETPACK) && cooldown <= 1) {
			if(!player.onGround && !player.capabilities.isFlying) this.onFireKeyHeld(player, stack);
		}
		
		double throttle = getThrottle(stack);
		
		EnumJetpackPart tank =  this.getInstalledTank(stack);
		EnumJetpackPart thruster = this.getInstalledThruster(stack);
		
		boolean hasFuel = hasFuel(stack);
		boolean useUpFuel = mode.flightModel.handleFlight(world, player, stack, hasFuel, props.isJetpackActive() && throttle > 0, thruster != null ? thruster.velocity * throttle : 0, tank != null ? tank.velocity : 0);

		if(mode == JetpackMode.GLIDE) useUpFuel = false;
		
		props.jetpackPowered = hasFuel && useUpFuel;
		
		if(useUpFuel && hasFuel && throttle > 0) {
			this.setFuel(stack, this.getFuel(stack) - this.getFuelConsumption(stack));
		}
		
		if(player.motionY > -0.2) player.fallDistance = 0F;
	}
	
	public static boolean[] getInstalledParts(ItemStack stack) {
		boolean[] parts = new boolean[EnumJetpackPart.values().length];
		
		if(stack.hasTagCompound()) {
			for(int i = 0; i < parts.length; i++) {
				parts[i] = stack.stackTagCompound.getBoolean("p" + i);
			}
		}
		
		return parts;
	}
	
	public static boolean isPartInstalled(ItemStack stack, EnumJetpackPart part) {
		if(!stack.hasTagCompound()) return false;
		return stack.stackTagCompound.getBoolean("p" + part.ordinal());
	}
	
	public static void togglePart(ItemStack stack, EnumJetpackPart part, boolean enable) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setBoolean("p" + part.ordinal(), enable);
		
		JetpackMode currentMode = getMode(stack);
		if(!supportsMode(stack, currentMode)) setMode(stack, JetpackMode.TILT_CONTROLS);
	}
	
	/// all of these are gonna look like ass because inventing an entirely new system for mutex would be overkill ///
	
	public static EnumJetpackPart getInstalledTank(ItemStack stack) {
		if(isPartInstalled(stack, EnumJetpackPart.TANK_JETFUEL)) return EnumJetpackPart.TANK_JETFUEL;
		if(isPartInstalled(stack, EnumJetpackPart.TANK_KEROSENE)) return EnumJetpackPart.TANK_KEROSENE;
		if(isPartInstalled(stack, EnumJetpackPart.TANK_COALGAS)) return EnumJetpackPart.TANK_COALGAS;
		return null;
	}
	
	public static EnumJetpackPart getInstalledFlightModel(ItemStack stack) {
		// real glunch code
		if(isPartInstalled(stack, EnumJetpackPart.STABILIZER)) return EnumJetpackPart.STABILIZER;
		if(isPartInstalled(stack, EnumJetpackPart.WINGS)) return EnumJetpackPart.WINGS;
		if(isPartInstalled(stack, EnumJetpackPart.WINGS_LMG)) return EnumJetpackPart.WINGS_LMG;
		if(isPartInstalled(stack, EnumJetpackPart.WINGS_HMG)) return EnumJetpackPart.WINGS_HMG;
		if(isPartInstalled(stack, EnumJetpackPart.WINGS_LASER)) return EnumJetpackPart.WINGS_LASER;
		if(isPartInstalled(stack, EnumJetpackPart.WINGS_ROCKET)) return EnumJetpackPart.WINGS_ROCKET;
		if(isPartInstalled(stack, EnumJetpackPart.WINGS_BOMB)) return EnumJetpackPart.WINGS_BOMB;
		return null;
	}
	
	public static EnumJetpackPart getInstalledThruster(ItemStack stack) {
		if(isPartInstalled(stack, EnumJetpackPart.THRUSTER_LARGE)) return EnumJetpackPart.THRUSTER_LARGE;
		if(isPartInstalled(stack, EnumJetpackPart.THRUSTERS)) return EnumJetpackPart.THRUSTERS;
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void modRender(RenderPlayerEvent.SetArmorModel event, ItemStack armor) {
		ModelJetpackModular.INSTANCE.renderFromEvent(event, armor);
	}

	@Override public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) { return armorType == 1; }

	@Override
	@SideOnly(Side.CLIENT)
	public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
		return ModelJetpackModular.INSTANCE;
	}

	@Override public Item getItemForRenderer() { return this; }

	@Override
	public IItemRenderer getRenderer() {
		return new ItemRenderBase( ) {
			public void renderInventory() { GL11.glScaled(1.125, 1.125, 1.125); GL11.glTranslated(3, -13, 0); }
			public void renderNonInv() { GL11.glTranslated(0, -6, 1); GL11.glScaled(0.375, 0.375, 0.375);  }
			public void renderCommonWithStack(ItemStack stack) {
				ModelJetpackModular.INSTANCE.renderFromItem(stack, true, 1F, 0D, 0F, false, 0D);
			}};
	}
	
	/** Fuel in µB */
	public static int getFuelConsumption(ItemStack stack) {
		EnumJetpackPart thruster = getInstalledThruster(stack);
		if(thruster == null) return 0;
		return (int) Math.ceil(1_000 * thruster.fuelUsageMult * getThrottle(stack));
	}
	
	public static boolean hasFuel(ItemStack stack) {
		return getFuel(stack) >= getFuelConsumption(stack);
	}

	/** Fuel in µB */
	public static int getFuel(ItemStack stack) {
		if(!stack.hasTagCompound()) return 0;
		return stack.stackTagCompound.getInteger(KEY_FUEL);
	}

	/** Fuel in µB */
	public static void setFuel(ItemStack stack, int fuel) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setInteger(KEY_FUEL, fuel);
	}
	
	/** Fuel in µB, should always be divisible by 1,000 to produce nice mB conversion numbers */
	public static int getMaxFuel(ItemStack stack) {
		EnumJetpackPart tank = getInstalledTank(stack);
		if(tank == null) return 0;
		return tank.tankSize + (isPartInstalled(stack, EnumJetpackPart.EXTENSION_TANKS) ? EnumJetpackPart.EXTENSION_TANKS.tankSize : 0);
	}

	@Override
	public boolean acceptsFluid(FluidType type, ItemStack stack) {
		EnumJetpackPart tank = JetpackModular.getInstalledTank(stack);
		return tank != null && tank.tankType == type;
	}

	@Override
	public int tryFill(FluidType type, int mb, ItemStack stack) {
		if(!acceptsFluid(type, stack)) return mb;
		
		// loaded fuel in mB, rounded up
		int fillMB = (int) Math.ceil(this.getFuel(stack) / 1000D);
		int req = (getMaxFuel(stack) / 1000) - fillMB;
		int toFill = Math.min(mb, req);
		this.setFuel(stack, this.getFuel(stack) + toFill * 1000 /* convert mB to µB */); 
		
		return mb - toFill;
	}

	@Override public boolean providesFluid(FluidType type, ItemStack stack) { return false; }
	@Override public int tryEmpty(FluidType type, int amount, ItemStack stack) { return 0; }
	@Override public FluidType getFirstFluidType(ItemStack stack) { return null; }
	@Override public int getFill(ItemStack stack) { return 0; }
	
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
		EnumJetpackPart tank = getInstalledTank(stack);
		if(tank != null) {
			list.add(EnumChatFormatting.AQUA + tank.tankType.getLocalizedName() + ": " + (int) Math.floor(this.getFuel(stack) / 1000D) + "mB / " + this.getMaxFuel(stack) / 1000 + "mB");
		}
		
		boolean[] parts = this.getInstalledParts(stack);
		
		for(int i = 0; i < parts.length; i++) {
			boolean installed = parts[i];
			if(!installed) continue;
			EnumJetpackPart part = EnumJetpackPart.values()[i];
			ItemStack partItem = new ItemStack(ModItems.jetpack_part, 1, part.ordinal());
			list.add(EnumChatFormatting.RED + "- " + partItem.getDisplayName());
		}
		
		for(String loc : I18nUtil.autoBreakWithParagraphs(Minecraft.getMinecraft().fontRenderer, I18nUtil.resolveKey(this.getUnlocalizedName(stack) + ".desc"), I18nUtil.STANDARD_AUTOBREAK)) {
			list.add(EnumChatFormatting.YELLOW + loc);
		}
		super.addInformation(stack, player, list, bool);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addDesc(List list, ItemStack stack, ItemStack armor) {
		EnumJetpackPart tank = getInstalledTank(stack);
		if(tank != null) {
			list.add(EnumChatFormatting.RED + stack.getDisplayName() + " (" + (int) Math.floor(this.getFuel(stack) / 1000D) + "mB / " + this.getMaxFuel(stack) / 1000 + "mB " + tank.tankType.getLocalizedName() + ")");
		} else {
			list.add(EnumChatFormatting.RED + stack.getDisplayName());
		}
	}
	
	public static enum JetpackMode {
		TILT_CONTROLS(		JetpackFlightModelTilt.INSTANCE),				// helicopter controls, default with no installed flight model
		TILT_HOVER(			JetpackFlightModelTiltHover.INSTANCE),			// helicopter controls, trying to stay on the same level
		STABILIZER_HOVER(	JetpackFlightModelStabilizerHover.INSTANCE),	// creative flight, if stabilizer is installed
		STABILIZER(			JetpackFlightModelStabilizer.INSTANCE),			// stabilized flight for stabilizers
		POWERED_GLIDER(		JetpackFlightModelWinged.INSTANCE),				// gliding flight for wings
		GLIDE(				JetpackFlightModelGlide.INSTANCE);				// unpowered gliding only if wings installed
		
		public final JetpackFlightModelBase flightModel;
		
		private JetpackMode(JetpackFlightModelBase flightModel) {
			this.flightModel = flightModel;
		}
	}
	
	public static boolean supportsMode(ItemStack jetpack, JetpackMode mode) {
		boolean hasThrust = getInstalledThruster(jetpack) != null && getInstalledTank(jetpack) != null;
		EnumJetpackPart flightModel = getInstalledFlightModel(jetpack);
		if(mode == JetpackMode.STABILIZER_HOVER)	return hasThrust && flightModel == EnumJetpackPart.STABILIZER;
		if(mode == JetpackMode.STABILIZER)			return hasThrust && flightModel == EnumJetpackPart.STABILIZER;
		if(mode == JetpackMode.POWERED_GLIDER)		return hasThrust && flightModel != null && flightModel.isWings();
		if(mode == JetpackMode.GLIDE)				return flightModel != null && flightModel.isWings();
		return hasThrust;
	}
	
	public static JetpackMode getMode(ItemStack stack) {
		if(!stack.hasTagCompound()) return JetpackMode.TILT_CONTROLS;
		return EnumUtil.grabEnumSafely(JetpackMode.class, stack.stackTagCompound.getInteger(KEY_MODE));
	}
	
	public static void setMode(ItemStack stack, JetpackMode mode) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setInteger(KEY_MODE, mode.ordinal());
	}
	
	public static int getCooldown(ItemStack stack) {
		if(!stack.hasTagCompound()) return 0;
		return stack.stackTagCompound.getInteger(KEY_COOLDOWN);
	}
	
	public static void setCooldown(ItemStack stack, int cooldown) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setInteger(KEY_COOLDOWN, cooldown);
	}
	
	public static int getShotsFired(ItemStack stack) {
		if(!stack.hasTagCompound()) return 0;
		return stack.stackTagCompound.getInteger(KEY_SHOTSFIRED);
	}
	
	public static void setShotsFired(ItemStack stack, int cooldown) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setInteger(KEY_SHOTSFIRED, cooldown);
	}
	
	public static double getThrottle(ItemStack stack) {
		if(!stack.hasTagCompound()) return 1D;
		return 1D - stack.stackTagCompound.getDouble(KEY_THROTTLE);
	}
	
	public static void setThrottle(ItemStack stack, double throttle) {
		throttle = MathHelper.clamp_double(throttle, 0D, 1D);
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setDouble(KEY_THROTTLE, 1D - throttle);
	}
	
	public static void cycleMode(EntityPlayerMP player, ItemStack stack) {
		
		int modeIndex = getMode(stack).ordinal();
		for(int i = 0; i < JetpackMode.values().length; i++) {
			modeIndex++;
			JetpackMode nextMode = EnumUtil.grabEnumSafely(JetpackMode.class, modeIndex);
			if(supportsMode(stack, nextMode)) {
				setMode(stack, nextMode);
				return;
			}
		}
	}
	
	public static void onCycleKeybind(EntityPlayerMP player) {
		
		ItemStack jetpack = JetpackPart.getWornJetpack(player);
		if(jetpack == null) return;
		
		cycleMode(player, jetpack);
	}
	
	public static void onFireKeyHeld(EntityPlayer player, ItemStack jetpack) {

		JetpackMode mode = getMode(jetpack);
		if(mode != mode.GLIDE && mode != mode.POWERED_GLIDER) return;
		
		EnumJetpackPart wings = getInstalledFlightModel(jetpack);

		if(wings == EnumJetpackPart.WINGS_LMG) JetpackGuns.fireLMG(player, jetpack);
		if(wings == EnumJetpackPart.WINGS_HMG) JetpackGuns.fireHMG(player, jetpack);
		if(wings == EnumJetpackPart.WINGS_LASER) JetpackGuns.fireLaser(player, jetpack);
		if(wings == EnumJetpackPart.WINGS_ROCKET) JetpackGuns.fireRocket(player, jetpack);
		if(wings == EnumJetpackPart.WINGS_BOMB) JetpackGuns.fireBomb(player, jetpack);
	}
	
	public static void onReload(EntityPlayer player, ItemStack jetpack) {
		if(!player.onGround) return; // can't reload mid-air
		
		EnumJetpackPart wings = getInstalledFlightModel(jetpack);
		
		if(wings == EnumJetpackPart.WINGS_ROCKET && XFactoryJetpack.MAG_ROCKET.canReload(jetpack, player.inventory)) {
			XFactoryJetpack.MAG_ROCKET.reloadAction(jetpack, player.inventory);
			player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.GUN_CANISTER_INSERT, 1F, 1F);
		}
		
		if(wings == EnumJetpackPart.WINGS_BOMB && XFactoryJetpack.MAG_BOMB.canReload(jetpack, player.inventory)) {
			XFactoryJetpack.MAG_BOMB.reloadAction(jetpack, player.inventory);
			player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.GUN_MAG_INSERT, 1F, 0.85F);
		}
	}
}
