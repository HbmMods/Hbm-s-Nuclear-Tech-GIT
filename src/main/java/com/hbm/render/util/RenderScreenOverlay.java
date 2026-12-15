package com.hbm.render.util;

import java.util.Locale;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.hbm.config.ClientConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.config.MobConfig;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.HbmKeybinds;
import com.hbm.interfaces.Spaghetti;
import com.hbm.interfaces.Untested;
import com.hbm.items.ModItems;
import com.hbm.items.armor.jetpack.JetpackModular;
import com.hbm.items.armor.jetpack.JetpackModular.JetpackMode;
import com.hbm.items.armor.jetpack.JetpackPart.EnumJetpackPart;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.factory.XFactoryJetpack;
import com.hbm.items.weapon.sedna.impl.ItemGunStinger;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.lib.RefStrings;
import com.hbm.util.Clock;
import com.hbm.util.Vec3NT;
import com.hbm.util.i18n.I18nUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;

public class RenderScreenOverlay {

	public static final ResourceLocation misc = new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_misc.png");
	public static final RenderItem itemRenderer = RenderItem.getInstance();
	
	private static long lastSurvey;
	private static float prevResult;
	private static float lastResult;
	
	private static float fadeOut = 0F;
	
	public static void renderRadCounter(ScaledResolution resolution, float in, Gui gui) {
		GL11.glPushMatrix();

		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);

		float radiation = 0;

		radiation = lastResult - prevResult;

		if(Clock.get_ms() >= lastSurvey + 1000) {
			lastSurvey = Clock.get_ms();
			prevResult = lastResult;
			lastResult = in;
		}

		int length = 74;
		int maxRad = 1000;

		int bar = getScaled(in, maxRad, 74);

		int posX = 16 + ClientConfig.GEIGER_OFFSET_HORIZONTAL.get();
		int posY = resolution.getScaledHeight() - 20 - ClientConfig.GEIGER_OFFSET_VERTICAL.get();

		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		gui.drawTexturedModalRect(posX, posY, 0, 0, 94, 18);
		gui.drawTexturedModalRect(posX + 1, posY + 1, 1, 19, bar, 16);

		if(radiation >= 25) gui.drawTexturedModalRect(posX + length + 2, posY - 18, 36, 36, 18, 18);
		else if(radiation >= 10) gui.drawTexturedModalRect(posX + length + 2, posY - 18, 18, 36, 18, 18);
		else if(radiation >= 2.5) gui.drawTexturedModalRect(posX + length + 2, posY - 18, 0, 36, 18, 18);

		if(radiation > 1000) Minecraft.getMinecraft().fontRenderer.drawString(">1000 RAD/s", posX, posY - 8, 0xFF0000);
		else if(radiation >= 1) Minecraft.getMinecraft().fontRenderer.drawString(((int) Math.round(radiation)) + " RAD/s", posX, posY - 8, 0xFF0000);
		else if(radiation > 0) Minecraft.getMinecraft().fontRenderer.drawString("<1 RAD/s", posX, posY - 8, 0xFF0000);

		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(true);
		GL11.glPopMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
	}
	
	private static int getScaled(double cur, double max, double scale) {
		return (int) Math.min(cur / max * scale, scale);
	}

	
	public static void renderCustomCrosshairs(ScaledResolution resolution, Gui gui, Crosshair cross) {

		if(cross == Crosshair.NONE) {
			Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
			return;
		}

		int size = cross.size;

		GL11.glPushMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ONE_MINUS_SRC_COLOR, 1, 0);
		gui.drawTexturedModalRect(resolution.getScaledWidth() / 2 - (size / 2), resolution.getScaledHeight() / 2 - (size / 2), cross.x, cross.y, size, size);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
	}
	
	public static void renderStingerLockon(ScaledResolution resolution, Gui gui) {

		int progress = (int) (ItemGunStinger.lockon * 28);
		
		GL11.glPushMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		GL11.glDisable(GL11.GL_BLEND);
		gui.drawTexturedModalRect(resolution.getScaledWidth() / 2 - 15, resolution.getScaledHeight() / 2  + 18, 146, 18, 30, 10);
		gui.drawTexturedModalRect(resolution.getScaledWidth() / 2 - 14, resolution.getScaledHeight() / 2  + 19, 147, 29, progress, 8);
		GL11.glPopMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
	}
	
	public static void renderAmmo(ScaledResolution resolution, Gui gui, ItemStack ammo, int count, int max, int dura, boolean renderCount) {
		
		GL11.glPushMatrix();
        
		Minecraft mc = Minecraft.getMinecraft();
		
		int pX = resolution.getScaledWidth() / 2 + 62 + 36;
		int pZ = resolution.getScaledHeight() - 21;
		
		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		gui.drawTexturedModalRect(pX, pZ + 16, 94, 0, 52, 3);
		gui.drawTexturedModalRect(pX + 1, pZ + 16, 95, 3, 50 - dura, 3);
		
		String cap = max == -1 ? ("∞") : ("" + max);
		
		if(renderCount)
			Minecraft.getMinecraft().fontRenderer.drawString(count + " / " + cap, pX + 16, pZ + 6, 0xFFFFFF);
		
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.enableGUIStandardItemLighting();
		itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), ammo, pX, pZ);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		
		GL11.glPopMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
	}
	
	public static void renderAmmoAlt(ScaledResolution resolution, Gui gui, ItemStack ammo, int count) {
		
		GL11.glPushMatrix();
        
		Minecraft mc = Minecraft.getMinecraft();
		
		int pX = resolution.getScaledWidth() / 2 + 62 + 36 + 18;
		int pZ = resolution.getScaledHeight() - 21 - 16;
		
		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		
		Minecraft.getMinecraft().fontRenderer.drawString(count + "x", pX + 16, pZ + 6, 0xFFFFFF);

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        	itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), ammo, pX, pZ);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        
        GL11.glPopMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
	}
	
	@Spaghetti ("like a fella once said, aint that a kick in the head")
	public static void renderDashBar(ScaledResolution resolution, Gui gui, HbmPlayerProps props) {

		GL11.glPushMatrix();
		
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(false);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		
		Minecraft mc = Minecraft.getMinecraft();
		
		int width = 30;
		int posX = 16;
		int posY = resolution.getScaledHeight() - 40 - 2;
		
		mc.renderEngine.bindTexture(misc);
		
		gui.drawTexturedModalRect(posX-10, posY, 107, 18, 7, 10); 
		
		int stamina = props.getStamina();
		int dashes = props.getDashCount();
		int rows = dashes / 3;
		int finalColumns = dashes % 3;
		
		for(int y = 0; y < rows; y++) {
			for(int x = 0; x < 3; x++) {
				if(y == rows && x > finalColumns) 
					break;
				gui.drawTexturedModalRect(posX + (width+2)*x, posY - 12*y, 76, 48, width, 10);
				int staminaDiv = stamina / 30;
				int staminaMod = stamina % 30;
				int barID = (3*y)+x;
				int barStatus = 1; //0 = red, 1 = normal, 2 = greyed, 3 = dashed, 4 = ascended
				int barSize = width;
				if(staminaDiv < barID) {
					barStatus = 3;
				} else if(staminaDiv == barID) {
					barStatus = 2;
					barSize = (int) ((float) (stamina % 30) * (width/30F));
					if(barID == 0) barStatus = 0;
				}
				gui.drawTexturedModalRect(posX + (width+2)*x, posY - 12*y, 76, 18+(10*barStatus), barSize, 10);
				
				if(staminaDiv == barID && staminaMod >= 27) {
					fadeOut = 1F;
				}
				if(fadeOut > 0 && staminaDiv-1 == barID) {
					GL11.glColor4f(1F, 1F, 1F, fadeOut);
					int bar = barID;
					if(stamina % 30 >= 25) bar++;
					if(bar / 3 != y) y++;
					
					bar = bar % 3;
					gui.drawTexturedModalRect(posX + (width + 2) * bar, posY - 12 * y, 76, 58, width, 10);
					fadeOut -= 0.04F;
					GL11.glColor4f(1F, 1F, 1F, 1F);
				}
			}
		}
		
		
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(true);
		GL11.glPopMatrix();
		mc.renderEngine.bindTexture(Gui.icons);
	}
	
	//call in post health bar rendering event
	public static void renderShieldBar(ScaledResolution resolution, Gui gui) {
		
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		HbmPlayerProps props = HbmPlayerProps.getData(player);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;

		int width = resolution.getScaledWidth();
		int height = resolution.getScaledHeight();
		int left = width / 2 - 91;
		int top = height - GuiIngameForge.left_height;

		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		gui.drawTexturedModalRect(left, top, 146, 0, 81, 9);
		int i = (int) Math.ceil(props.shield * 79 / props.getEffectiveMaxShield());
		gui.drawTexturedModalRect(left + 1, top, 147, 9, i, 9);
		
		String label = "" + ((int) (props.shield * 10F)) / 10D;
		font.drawString(label, left + 41 - font.getStringWidth(label) / 2, top + 1, 0x0000);
		font.drawString(label, left + 39 - font.getStringWidth(label) / 2, top + 1, 0x0000);
		font.drawString(label, left + 40 - font.getStringWidth(label) / 2, top, 0x0000);
		font.drawString(label, left + 40 - font.getStringWidth(label) / 2, top + 2, 0x0000);
		font.drawString(label, left + 40 - font.getStringWidth(label) / 2, top + 1, 0xFFFF80);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		
		GuiIngameForge.left_height += 10;
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
	}
	
	@Untested
	public static void renderScope(ScaledResolution res, ResourceLocation tex) {

		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		
		Minecraft.getMinecraft().renderEngine.bindTexture(tex);
		Tessellator tess = Tessellator.instance;

		double w = res.getScaledWidth();
		double h = res.getScaledHeight();
		
		double smallest = Math.min(w, h);
		double divisor = smallest / (9D / 16D);
		smallest = 9D / 16D;
		double largest = Math.max(w, h) / divisor;

		double hMin = h < w ? 0.5 - smallest / 2D : 0.5 - largest / 2D;
		double hMax = h < w ? 0.5 + smallest / 2D : 0.5 + largest / 2D;
		double wMin = w < h ? 0.5 - smallest / 2D : 0.5 - largest / 2D;
		double wMax = w < h ? 0.5 + smallest / 2D : 0.5 + largest / 2D;
		
		double depth = -300D;
		
		tess.startDrawingQuads();
		
		tess.addVertexWithUV(0, h, depth, wMin, hMax);
		tess.addVertexWithUV(w, h, depth, wMax, hMax);
		tess.addVertexWithUV(w, 0, depth, wMax, hMin);
		tess.addVertexWithUV(0, 0, depth, wMin, hMin);
		tess.draw();
		
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}
	
	public static void renderBadges(ScaledResolution res, Gui gui) {
		
		GL11.glPushMatrix();
		
		Minecraft.getMinecraft().entityRenderer.setupOverlayRendering();
		
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(false);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);

		Minecraft.getMinecraft().renderEngine.bindTexture(misc);
		
		int offsetX = 2;
		int offsetY = 2;
		int width = 26;
		
		boolean true528 = GeneralConfig.true528();
		boolean trueExp = GeneralConfig.trueExp();
		boolean trueRam = MobConfig.trueRam();
		boolean true328 = true528 && trueExp && trueRam;
		
		if(true528) { gui.drawTexturedModalRect(offsetX, offsetY, 0, 218, 24, 8); offsetX += width; }
		if(trueExp) { gui.drawTexturedModalRect(offsetX, offsetY, 0, 226, 24, 8); offsetX += width; }
		if(trueRam) { gui.drawTexturedModalRect(offsetX, offsetY, 0, 234, 24, 8); offsetX += width; }
		if(true328) { gui.drawTexturedModalRect(offsetX, offsetY, 0, 242, 24, 8); offsetX += width; }
		
		Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);

		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPopMatrix();
	}
	
	public static void renderJetpackHUD(ScaledResolution res, Gui gui, ItemStack jetpack) {

		GL11.glPushMatrix();
		int x = ClientConfig.JETPACK_HUD_OFFSET_VERTICAL.get();
		int y = ClientConfig.JETPACK_HUD_OFFSET_HORIZONTAL.get();
		
		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc.thePlayer;
		FontRenderer font = mc.fontRenderer;
		HbmPlayerProps props = HbmPlayerProps.getData(player);
		
		int yOff = 4;
		int inset = 4;
		int colorFont = 0xb0b0b0;
		int colorBG = 0xff404040;
		int colorFrame = 0xff000000;
		int lineHeight = 10; // height for lines with just text
		int iconHeight = 18; // height for lines with item icons
		int sepHeight = 2; // height for separator lines
		int postIconInset = 22;
		int width = 120;
		
		int modeCount = 0;
		
		for(JetpackMode mode : JetpackMode.values()) {
			if(JetpackModular.supportsMode(jetpack, mode)) {
				modeCount++;
				String name = I18nUtil.resolveKey("jetpack." + mode.name().toLowerCase(Locale.US));
				int length = font.getStringWidth(name) + 10;
				if(width < length) width = length;
			}
		}
		
		double scale = ClientConfig.JETPACK_HUD_SCALE.get();
		if(scale <= 0.01) scale = 0.01D;
		
		EnumJetpackPart tank = JetpackModular.getInstalledTank(jetpack);
		
		IMagazine mag = null;
		EnumJetpackPart wings = JetpackModular.getInstalledFlightModel(jetpack);
		if(wings == EnumJetpackPart.WINGS_LMG) mag = XFactoryJetpack.MAG_LMG;
		if(wings == EnumJetpackPart.WINGS_HMG) mag = XFactoryJetpack.MAG_HMG;
		if(wings == EnumJetpackPart.WINGS_LASER) mag = XFactoryJetpack.MAG_LASER;
		if(wings == EnumJetpackPart.WINGS_ROCKET) mag = XFactoryJetpack.MAG_ROCKET;
		if(wings == EnumJetpackPart.WINGS_BOMB) mag = XFactoryJetpack.MAG_BOMB;
		
		int height = lineHeight * (4 + modeCount) + sepHeight + 8;
		if(tank != null && tank.tankType != null) height += iconHeight + sepHeight;
		if(mag != null) height += iconHeight + sepHeight;

		if(ClientConfig.JETPACK_HUD_MIRROR_HORIZONTALLY.get())
			x = (int) ((res.getScaledWidth() / scale) - x - width);
		if(ClientConfig.JETPACK_HUD_MIRROR_VERTICALLY.get())
			y = (int) ((res.getScaledHeight() / scale) - y - height);
		
		GL11.glScaled(scale, scale, 1);

		gui.drawRect(x, y, x + width, y + height, colorBG);
		gui.drawRect(x + 1, y + 1, x + 2, y + height - 1, colorFrame);
		gui.drawRect(x + width - 2, y + 1, x + width - 1, y + height - 1, colorFrame);
		gui.drawRect(x + 1, y + 1, x + width - 1, y + 2, colorFrame);
		gui.drawRect(x + 1, y + height - 2, x + width - 1, y + height - 1, colorFrame);
		
		Vec3NT vec = new Vec3NT(player.posX - player.prevPosX, player.posY - player.prevPosY, player.posZ - player.prevPosZ);

		String enabledDisabled = props.enableBackpack ? "Jetpack Enabled" : "Jetpack Disabled";
		String toggleKeybind = "[" + GameSettings.getKeyDisplayString(HbmKeybinds.jetpackKey.getKeyCode()) + "]";
		
		String throttleDown = "[" + GameSettings.getKeyDisplayString(HbmKeybinds.jetpackThrottleDown.getKeyCode()) + "]";
		String throttleUp = "[" + GameSettings.getKeyDisplayString(HbmKeybinds.jetpackThrottleUp.getKeyCode()) + "]";
		
		String speed = "Speed:";
		String vel = ((int) Math.round(vec.lengthVector() * 20 * 100)) / 100D + "";
		if(vel.charAt(vel.length() - 3) != '.') vel += "0";
		int velOffset = vel.length() < 5 ? 12 : vel.length() < 6 ? 6 : 0;
		vel += " m/s";
		
		String availableModes = "Jetpack Modes";
		String cycleKeybind = "[" + GameSettings.getKeyDisplayString(HbmKeybinds.jetpackCycleKey.getKeyCode()) + "]";

		font.drawStringWithShadow(toggleKeybind, x + inset, y + yOff, colorFont);
		font.drawStringWithShadow(enabledDisabled, x + inset + font.getStringWidth(toggleKeybind) + 4, y + yOff, props.enableBackpack ? 0x00ff00 : 0xff0000);
		yOff += lineHeight;
		
		font.drawStringWithShadow(throttleDown, x + inset, y + yOff, colorFont);
		int throttleStart = x + inset + font.getStringWidth(throttleDown) + 4;
		int throttleLength = (int) Math.round(JetpackModular.getThrottle(jetpack) * 40);
		gui.drawRect(throttleStart, y + yOff, throttleStart + 40, y + yOff + 7, 0xff000000);
		gui.drawRect(throttleStart, y + yOff, throttleStart + throttleLength, y + yOff + 7, 0xffffffff);
		font.drawStringWithShadow(throttleUp, x + inset + font.getStringWidth(throttleDown) + 8 + 40, y + yOff, colorFont);
		yOff += lineHeight;
		
		font.drawStringWithShadow(speed, x + inset, y + yOff, colorFont);
		font.drawStringWithShadow(vel, x + inset + velOffset + font.getStringWidth(speed) + 4, y + yOff, 0xffffff);
		yOff += lineHeight + sepHeight;
		
		gui.drawRect(x + 1, y + yOff - 2, x + width - 1, y + yOff - 1, colorFrame);
		
		if(mag != null) {
	
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			RenderHelper.enableGUIStandardItemLighting();
			itemRenderer.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), mag.getIconForHUD(jetpack, player), x + inset, y + yOff);
			RenderHelper.disableStandardItemLighting();
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			
			font.drawStringWithShadow(mag.reportAmmoStateForHUD(jetpack, player), x + inset + postIconInset, y + yOff + 9 - font.FONT_HEIGHT / 2, mag.getAmount(jetpack, player.inventory) > 0 ? 0xffffff : 0xff0000);
			
			yOff += iconHeight + sepHeight;
			gui.drawRect(x + 1, y + yOff - 3, x + width - 1, y + yOff - 2, colorFrame);
		}
		
		if(tank != null && tank.tankType != null) {
	
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			RenderHelper.enableGUIStandardItemLighting();
			itemRenderer.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), new ItemStack(ModItems.canister_full, 1, tank.tankType.getID()), x + inset, y + yOff - 1);
			RenderHelper.disableStandardItemLighting();
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			
			int percent = (int) Math.round(JetpackModular.getFuel(jetpack) * 100D / JetpackModular.getMaxFuel(jetpack));
			font.drawStringWithShadow(percent + "%", x + inset + postIconInset, y + yOff + 8 - font.FONT_HEIGHT / 2, percent > 25 ? 0x00ff00 : percent > 10 ? 0xffff00 : 0xff0000);
			
			yOff += iconHeight + sepHeight;
			gui.drawRect(x + 1, y + yOff - 3, x + width - 1, y + yOff - 2, colorFrame);
		}

		font.drawStringWithShadow(cycleKeybind, x + inset, y + yOff, colorFont);
		font.drawStringWithShadow(availableModes, x + inset + font.getStringWidth(cycleKeybind) + 4, y + yOff, 0xff8000);
		yOff += lineHeight;
		
		for(JetpackMode mode : JetpackMode.values()) {
			if(JetpackModular.supportsMode(jetpack, mode)) {
				String name = I18nUtil.resolveKey("jetpack." + mode.name().toLowerCase(Locale.US));
				font.drawStringWithShadow(name, x + inset, y + yOff, JetpackModular.getMode(jetpack) == mode ? 0xffff00 : 0xffffff);
				yOff += lineHeight;
			}
		}
		GL11.glPopMatrix();
	}
}
