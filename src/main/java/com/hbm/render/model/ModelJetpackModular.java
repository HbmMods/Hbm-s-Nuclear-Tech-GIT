package com.hbm.render.model;

import java.util.Random;

import org.lwjgl.opengl.GL11;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.interfaces.NotableComments;
import com.hbm.items.ModItems;
import com.hbm.items.armor.jetpack.JetpackModular;
import com.hbm.items.armor.jetpack.JetpackModular.JetpackMode;
import com.hbm.items.armor.jetpack.JetpackPart.EnumJetpackPart;
import com.hbm.items.weapon.sedna.factory.XFactoryJetpack;
import com.hbm.main.ModEventHandlerClient;
import com.hbm.main.ResourceManager;
import com.hbm.render.loader.ModelRendererObj;
import com.hbm.util.Vec3NT;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

@NotableComments
public class ModelJetpackModular extends ModelArmorBase {
	
	public static final ModelJetpackModular INSTANCE = new ModelJetpackModular();
	public static final Random engineRand = new Random();

	public ModelJetpackModular() {
		super(1);
		this.body = new ModelRendererJetpack();
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
		super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
		
		if(entity instanceof EntityLivingBase) {
			EntityLivingBase living = (EntityLivingBase) entity;
			((ModelRendererJetpack) this.body).setContext(living.getEquipmentInSlot(3), living, ModEventHandlerClient.globalInterp);
			this.body.render(scaleFactor);
		}
	}
	
	public static class ModelRendererJetpack extends ModelRendererObj {

		protected ItemStack stackCtx;
		protected EntityLivingBase entityCtx;
		protected double offsetCtx;
		protected float interpCtx;

		public ModelRendererJetpack() { super(null); }
		public void setContext(ItemStack stack, EntityLivingBase entity, float interp) {
			this.offsetCtx = 0D;
			
			if(stack != null) {
				if(stack.getItem() != ModItems.jetpack_modular) {
					this.offsetCtx = getOffsetFromArmor(stack);
					ItemStack jetpack = ArmorModHandler.pryMods(stack)[ArmorModHandler.plate_only];
					if(jetpack.getItem() == ModItems.jetpack_modular) stack = jetpack;
				}
			}
			this.stackCtx = stack;
			this.entityCtx = entity;
			this.interpCtx = interp;
		}
		
		@Override
		public void renderComponents() {
			double extension = 0;
			boolean enginesOn = false;
			if(entityCtx instanceof EntityPlayer) {
				HbmPlayerProps props = HbmPlayerProps.getData((EntityPlayer) entityCtx);
				extension = props.prevWingExtension + (props.wingExtension - props.prevWingExtension) * interpCtx;
				enginesOn = props.jetpackPowered;
			}
			renderFromItem(stackCtx, false, 0.0625F, 1 - extension, interpCtx, enginesOn, offsetCtx);
		}
	}
	
	public static void renderFromItem(ItemStack stack, boolean inSlot, float scaleFactor, double wings, float interp, boolean enginesOn, double offset) {

		GL11.glPushMatrix();
		GL11.glShadeModel(GL11.GL_SMOOTH);
		
		if(inSlot) {
			double scale = 0.5625D;
			GL11.glRotated(180, 1, 0, 0);
			GL11.glTranslated(0, -24, 0);
			GL11.glScaled(scale, scale, scale);
		} else {
			GL11.glTranslated(0, 0, offset);
		}

		bindTexture(ResourceManager.jetpack_base);
		ResourceManager.jetpack_universal.renderPart("Base");

		EnumJetpackPart thruster = JetpackModular.getInstalledThruster(stack);
		EnumJetpackPart tank = JetpackModular.getInstalledTank(stack);
		EnumJetpackPart flightModel = JetpackModular.getInstalledFlightModel(stack);

		if(thruster == EnumJetpackPart.THRUSTERS) {
			bindTexture(ResourceManager.jetpack_thruster); ResourceManager.jetpack_universal.renderPart("Thrusters");

			if(enginesOn) {
				double len1 = 0.8D + engineRand.nextDouble() * 0.4D;
				double len2 = 0.8D + engineRand.nextDouble() * 0.4D;
				renderEnginePlume(7, 15, 5, 1F, 0.8F, 0.2F, 0.75D, len1);
				renderEnginePlume(7, 15, 5, 0.25F, 0.2F, 0.05F, 1.5D, len1);
				
				renderEnginePlume(-7, 15, 5, 1F, 0.8F, 0.2F, 0.75D, len2);
				renderEnginePlume(-7, 15, 5, 0.25F, 0.2F, 0.05F, 1.5D, len2);
			}
		}
		if(thruster == EnumJetpackPart.THRUSTER_LARGE) {
			bindTexture(ResourceManager.jetpack_thruster_large); ResourceManager.jetpack_universal.renderPart("ThrusterLarge");

			if(enginesOn) {
				double len = 0.8D + engineRand.nextDouble() * 0.4D;
				renderEnginePlume(0, 23, 8, 0.2F, 0.8F, 1F, 1.5D, len);
				renderEnginePlume(0, 23, 8, 0.05F, 0.2F, 0.25F, 3D, len);
			}
		}
		if(tank != null) {
			bindTexture(ResourceManager.jetpack_tank);
			ResourceManager.jetpack_universal.renderPart("Tank");
			if(JetpackModular.isPartInstalled(stack, EnumJetpackPart.EXTENSION_TANKS)) {
				ResourceManager.jetpack_universal.renderPart("ExtensionTanks");
			}
		}
		if(flightModel == EnumJetpackPart.STABILIZER) {
			bindTexture(ResourceManager.jetpack_stabilizer);
			ResourceManager.jetpack_universal.renderPart("Stabilizer");
			JetpackMode mode = JetpackModular.getMode(stack);
			
			if(enginesOn && (mode == JetpackMode.STABILIZER || mode == JetpackMode.STABILIZER_HOVER)) {
				double len1 = 1.2D + engineRand.nextDouble() * 0.4D;
				double len2 = 1.2D + engineRand.nextDouble() * 0.4D;
				renderEnginePlume(9, 14, 9, 1F, 0.4F, 0.2F, 0.375D, len1);
				renderEnginePlume(9, 14, 9, 0.25F, 0.1F, 0.05F, 0.625D, len1);
				
				renderEnginePlume(-9, 14, 9, 1F, 0.4F, 0.2F, 0.375D, len2);
				renderEnginePlume(-9, 14, 9, 0.25F, 0.1F, 0.05F, 0.625D, len2);
			}
		}
		if(flightModel == EnumJetpackPart.WINGS) {
			
			bindTexture(ResourceManager.jetpack_wings);
			double extension = inSlot ? 12 : wings * 12;
			
			GL11.glPushMatrix();
			GL11.glTranslated(-extension, 0, 0);
			ResourceManager.jetpack_universal.renderPart("WingLeft");
			GL11.glPopMatrix();
			
			GL11.glPushMatrix();
			GL11.glTranslated(extension, 0, 0);
			ResourceManager.jetpack_universal.renderPart("WingRight");
			GL11.glPopMatrix();
		}
		
		if(flightModel == EnumJetpackPart.WINGS_LMG) {
			double extension = inSlot ? 12 : wings * 12;
			renderWings(extension, ResourceManager.jetpack_lmg, "LMGLeft", "LMGRight");
		}
		
		if(flightModel == EnumJetpackPart.WINGS_HMG) {
			double extension = inSlot ? 12 : wings * 12;
			renderWings(extension, ResourceManager.jetpack_hmg, "HMGLeft", "HMGRight");
		}
		
		if(flightModel == EnumJetpackPart.WINGS_LASER) {
			double extension = inSlot ? 12 : wings * 12;
			renderWings(extension, ResourceManager.jetpack_laser, "LaserLeft", "LaserRight");
		}
		
		if(flightModel == EnumJetpackPart.WINGS_ROCKET) {
			double extension = inSlot ? 12 : wings * 12;
			renderWings(extension, ResourceManager.jetpack_rocket, "RocketLeft", "RocketRight");
		}
		
		if(flightModel == EnumJetpackPart.WINGS_BOMB) {
			double extension = inSlot ? 12 : wings * 12;
			renderWings(extension, ResourceManager.jetpack_bomb, "BombLeft", "BombRight");
			
			int amount = inSlot ? 2 : XFactoryJetpack.MAG_BOMB.getAmount(stack, null);
			double bScale = 3;
			
			if(amount >= 2) {
				GL11.glPushMatrix();
				GL11.glTranslated(-extension + 23, 3, -3);
				GL11.glRotated(90, 1, 0, 0);
				GL11.glScaled(bScale, bScale, bScale);
				Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fatman_mininuke_tex);
				ResourceManager.fatman.renderPart("MiniNuke");
				GL11.glPopMatrix();
			}

			if(amount >= 1) {
				GL11.glPushMatrix();
				GL11.glTranslated(extension - 23, 3, -3);
				GL11.glRotated(90, 1, 0, 0);
				GL11.glScaled(bScale, bScale, bScale);
				Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fatman_mininuke_tex);
				ResourceManager.fatman.renderPart("MiniNuke");
				GL11.glPopMatrix();
			}
		}

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glPopMatrix();
	}
	
	public static void renderWings(double extension, ResourceLocation texture, String left, String right) {
		
		GL11.glPushMatrix();
		GL11.glTranslated(-extension, 0, 0);
		bindTexture(ResourceManager.jetpack_wings);
		ResourceManager.jetpack_universal.renderPart("WingLeft");
		bindTexture(texture);
		ResourceManager.jetpack_universal.renderPart(left);
		GL11.glPopMatrix();
		
		GL11.glPushMatrix();
		GL11.glTranslated(extension, 0, 0);
		bindTexture(ResourceManager.jetpack_wings);
		ResourceManager.jetpack_universal.renderPart("WingRight");
		bindTexture(texture);
		ResourceManager.jetpack_universal.renderPart(right);
		GL11.glPopMatrix();
	}
	
	public static void renderEnginePlume(double x, double y, double z, float r, float g, float b, double scale, double length) {
		
		Tessellator tess = Tessellator.instance;
		
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		float lastX = OpenGlHelper.lastBrightnessX;
		float lastY = OpenGlHelper.lastBrightnessY;
		GL11.glPushAttrib(GL11.GL_LIGHTING_BIT);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		GL11.glDepthMask(false);
		
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glScaled(scale, scale * length, scale);

		Vec3NT vec = new Vec3NT(1, 0, 0);
		
		double ring1 = 0.8;
		double ringDist = 1.5;
		double ring2 = 1;
		double endDist = 5;
		double ring3 = 0.125;
		float ringAlpha = 0.75F;
		float endAlpha = 0;
		float iMult = 5F;
		
		tess.startDrawingQuads();
		tess.setNormal(0F, 1F, 0F);
		
		for(int i = 0; i < 8; i++) {
			
			tess.setColorRGBA_F(r, g, b, 1F);
			tess.addVertex(vec.xCoord * ring1, 0, vec.zCoord * ring1);
			tess.setColorRGBA_F(r * iMult, g * iMult, b * iMult, 1F);
			tess.addVertex(0, 0, 0);
			vec.rotateAroundYDeg(-45D);
			tess.setColorRGBA_F(r * iMult, g * iMult, b * iMult, 1F);
			tess.addVertex(0, 0, 0);
			tess.setColorRGBA_F(r, g, b, 1F);
			tess.addVertex(vec.xCoord * ring1, 0, vec.zCoord * ring1);
		}
		
		for(int i = 0; i < 8; i++) {

			tess.setColorRGBA_F(r, g, b, 1F);
			tess.addVertex(vec.xCoord * ring1, 0, vec.zCoord * ring1);
			tess.setColorRGBA_F(r, g, b, ringAlpha);
			tess.addVertex(vec.xCoord * ring2, ringDist, vec.zCoord * ring2);
			vec.rotateAroundYDeg(-45D);
			tess.setColorRGBA_F(r, g, b, ringAlpha);
			tess.addVertex(vec.xCoord * ring2, ringDist, vec.zCoord * ring2);
			tess.setColorRGBA_F(r, g, b, 1F);
			tess.addVertex(vec.xCoord * ring1, 0, vec.zCoord * ring1);
		}
		
		for(int i = 0; i < 8; i++) {

			tess.setColorRGBA_F(r, g, b, ringAlpha);
			tess.addVertex(vec.xCoord * ring2, ringDist, vec.zCoord * ring2);
			tess.setColorRGBA_F(r, g, b, endAlpha);
			tess.addVertex(vec.xCoord * ring3, endDist, vec.zCoord * ring3);
			vec.rotateAroundYDeg(-45D);
			tess.setColorRGBA_F(r, g, b, endAlpha);
			tess.addVertex(vec.xCoord * ring3, endDist, vec.zCoord * ring3);
			tess.setColorRGBA_F(r, g, b, ringAlpha);
			tess.addVertex(vec.xCoord * ring2, ringDist, vec.zCoord * ring2);
		}
		
		tess.draw();
		
		GL11.glPopMatrix();

		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
		GL11.glEnable(GL11.GL_LIGHTING);
	}
	
	public static double getOffsetFromArmor(ItemStack stack) {
		Item item = stack.getItem();

		// making a hashmap with constant lookups would be overkill and perform worse
		// and using an array lookup table based on IDs would suck for various other reasons
		// so we just do this and pretend like the world is fine
		if(item == ModItems.steamsuit_plate) return 3D;
		if(item == ModItems.t51_plate) return 1D;
		if(item == ModItems.ajr_plate) return 1D;
		if(item == ModItems.ajro_plate) return 1D;
		if(item == ModItems.envsuit_plate) return 3D;
		if(item == ModItems.hev_plate) return 1D;
		if(item == ModItems.fau_plate) return 4D;
		if(item == ModItems.dns_plate) return 2D;
		if(item == ModItems.trenchmaster_plate) return 4D;
		if(item == ModItems.taurun_plate) return 4D;
		if(item == ModItems.ncrpa_plate) return 3D;
		
		return 0D;
	}
}
