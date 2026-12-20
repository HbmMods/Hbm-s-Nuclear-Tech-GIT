package com.hbm.inventory.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.hbm.items.tool.ItemRTTYDoorLinker;
import com.hbm.lib.RefStrings;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTItemControlPacket;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.i18n.I18nUtil;

import api.hbm.redstoneoverradio.IRORInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class GUIScreenDoorLinker extends GuiScreen {

	private static ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/machine/gui_rtty_door_linker.png");
	public ItemStack linker;
	public String startingChannelControl;
	public String startingChannelState;
	protected int xSize = 208;
	protected int ySize = 64;
	protected int guiLeft;
	protected int guiTop;
	
	protected GuiTextField channelControl;
	protected GuiTextField channelState;

	protected boolean pollingControl;
	protected boolean pollingState;

	public GUIScreenDoorLinker(ItemStack linker) {
		this.linker = linker;
		if(linker != null && linker.hasTagCompound()) {
			startingChannelControl = linker.stackTagCompound.getString(ItemRTTYDoorLinker.KEY_CHANNEL_CONTROL);
			startingChannelState = linker.stackTagCompound.getString(ItemRTTYDoorLinker.KEY_CHANNEL_STATE);
			pollingControl = linker.stackTagCompound.getBoolean(ItemRTTYDoorLinker.KEY_POLLING_CONTROL);
			pollingState = linker.stackTagCompound.getBoolean(ItemRTTYDoorLinker.KEY_POLLING_STATE);
		}
		if(startingChannelControl == null) this.startingChannelControl = "";
		if(startingChannelState == null) this.startingChannelState = "";
	}

	@Override
	public void initGui() {
		super.initGui();
		this.guiLeft = (this.width - this.xSize) / 2;
		this.guiTop = (this.height - this.ySize) / 2;

		Keyboard.enableRepeatEvents(true);
		
		int oX = 4;
		int oY = 4;
		
		channelControl = new GuiTextField(this.fontRendererObj, guiLeft + 27 + oX, guiTop + 19 + oY, 90 - oX * 2, 14);
		channelState = new GuiTextField(this.fontRendererObj, guiLeft + 27 + oX, guiTop + 41 + oY, 90 - oX * 2, 14);
		GUIScreenRBMKKeyPad.setupTextFieldStandard(channelControl, GUIScreenRadioTorch.MAX_CHAN_LENGTH, startingChannelControl);
		GUIScreenRBMKKeyPad.setupTextFieldStandard(channelState, GUIScreenRadioTorch.MAX_CHAN_LENGTH, startingChannelState);

	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawDefaultBackground();
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
		GL11.glDisable(GL11.GL_LIGHTING);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	private boolean areChannelsValid() {
		return ItemRTTYDoorLinker.areChannelsValid(this.channelControl.getText(), this.channelState.getText());
	}

	private void drawGuiContainerForegroundLayer(int x, int y) {
		String name = I18nUtil.resolveKey("container.rttyDoorLinker");
		this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
		
		if(guiLeft + 123 <= x && guiLeft + 123 + 18 > x && guiTop + 17 < y && guiTop + 17 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { pollingControl ? "Polling" : "State Change" }), x, y);
		}

		if(guiLeft + 123 <= x && guiLeft + 123 + 18 > x && guiTop + 39 < y && guiTop + 39 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { pollingState ? "Polling" : "State Change" }), x, y);
		}

		if(guiLeft + 145 <= x && guiLeft + 145 + 18 > x && guiTop + 17 < y && guiTop + 17 + 18 >= y) {
			List<String> lines = new ArrayList();
			lines.add("Usable functions:");
			for(String s : TileEntityDoorGeneric.ROR_INFO) {
				if(s.startsWith(IRORInfo.PREFIX_FUNCTION)) lines.add(EnumChatFormatting.AQUA + s.substring(4));
			}
			lines.add("Numbers: 0 closes, anything above opens");
			func_146283_a(lines, x, y);
		}

		if(guiLeft + 145 <= x && guiLeft + 145 + 18 > x && guiTop + 39 < y && guiTop + 39 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { "Will always read " + EnumChatFormatting.LIGHT_PURPLE + "state" }), x, y);
		}

		if(guiLeft + 175 <= x && guiLeft + 175 + 18 > x && guiTop + 29 < y && guiTop + 29 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { areChannelsValid() ? "Save Settings" : EnumChatFormatting.RED + I18nUtil.resolveKey("item.rtty_door_linker.sameChannel") }), x, y);
		}
	}

	private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);


		if(pollingControl) {
			drawTexturedModalRect(guiLeft + 123, guiTop + 17, 0, 64, 18, 18);
		}

		if(pollingState) {
			drawTexturedModalRect(guiLeft + 123, guiTop + 39, 0, 64, 18, 18);
		}

		int color = areChannelsValid() ? 0x00ff00 : 0xff0000;
		channelControl.setTextColor(color);
		channelState.setTextColor(color);
		channelControl.drawTextBox();
		channelState.drawTextBox();

	}

	@Override
	protected void mouseClicked(int x, int y, int b) {
		super.mouseClicked(x, y, b);
		
		if(guiLeft + 175 <= x && guiLeft + 175 + 18 > x && guiTop + 29 < y && guiTop + 29 + 18 >= y) {
			if(!areChannelsValid()) return;
			mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setString(ItemRTTYDoorLinker.KEY_CHANNEL_CONTROL, this.channelControl.getText());
			data.setString(ItemRTTYDoorLinker.KEY_CHANNEL_STATE, this.channelState.getText());
			PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
			return;
		}
		if(guiLeft + 123 <= x && guiLeft + 123 + 18 > x && guiTop + 17 < y && guiTop + 17 + 18 >= y) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setBoolean(ItemRTTYDoorLinker.KEY_POLLING_CONTROL, !pollingControl);
			pollingControl = !pollingControl;
			PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
			return;
		}
		if(guiLeft + 123 <= x && guiLeft + 123 + 18 > x && guiTop + 39 < y && guiTop + 39 + 18 >= y) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setBoolean(ItemRTTYDoorLinker.KEY_POLLING_STATE, !pollingState);
			pollingState = !pollingState;
			PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
			return;
		}

		this.channelControl.mouseClicked(x, y, b);
		this.channelState.mouseClicked(x, y, b);

	}

	@Override
	protected void keyTyped(char c, int b) {
		if(this.channelControl.textboxKeyTyped(c, b)) return;
		if(this.channelState.textboxKeyTyped(c, b)) return;

		if(b == 1 || b == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.thePlayer.closeScreen();
			this.mc.setIngameFocus();
		}
	}

	@Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
	@Override public boolean doesGuiPauseGame() { return false; }
}
