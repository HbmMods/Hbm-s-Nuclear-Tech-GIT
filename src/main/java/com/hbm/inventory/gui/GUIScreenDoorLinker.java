package com.hbm.inventory.gui;

import java.util.Arrays;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.hbm.items.tool.ItemRTTYDoorLinker;
import com.hbm.lib.RefStrings;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTItemControlPacket;
import com.hbm.util.i18n.I18nUtil;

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
	public String startingChannelTransmit;
	public String startingChannelReceive;
	public String startingPropertyTransmit;
	protected int xSize = 256;
	protected int ySize = 101;
	protected int guiLeft;
	protected int guiTop;
	
	protected GuiTextField chanTrans;
    protected GuiTextField chanRec;
	protected GuiTextField propTrans;

    protected boolean pollingTrans;
    protected boolean pollingRec;

	public GUIScreenDoorLinker(ItemStack linker) {
		this.linker = linker;
		if(linker != null && linker.hasTagCompound()) {
			startingChannelTransmit = linker.stackTagCompound.getString(ItemRTTYDoorLinker.KEY_CHANNEL_TRANSMIT);
			startingChannelReceive = linker.stackTagCompound.getString(ItemRTTYDoorLinker.KEY_CHANNEL_RECEIVE);
			startingPropertyTransmit = linker.stackTagCompound.getString(ItemRTTYDoorLinker.KEY_PROPERTY_TRANSMIT);
            pollingTrans = linker.stackTagCompound.getBoolean(ItemRTTYDoorLinker.KEY_POLLING_TRANSMIT);
			pollingRec = linker.stackTagCompound.getBoolean(ItemRTTYDoorLinker.KEY_POLLING_RECEIVE);
        }
		if(startingChannelTransmit == null) this.startingChannelTransmit = "";
		if(startingChannelReceive == null) this.startingChannelReceive = "";
		if(startingPropertyTransmit == null) this.startingPropertyTransmit = "";
	}

	@Override
	public void initGui() {
		super.initGui();
		this.guiLeft = (this.width - this.xSize) / 2;
		this.guiTop = (this.height - this.ySize) / 2;

		Keyboard.enableRepeatEvents(true);
		
		int oX = 4;
		int oY = 4;
		
		chanTrans = new GuiTextField(this.fontRendererObj, guiLeft + 27 + oX, guiTop + 55 + oY, 72 - oX * 2, 14);
		propTrans = new GuiTextField(this.fontRendererObj, guiLeft + 121 + oX, guiTop + 55 + oY, 80 - oX * 2, 14);
        chanRec = new GuiTextField(this.fontRendererObj, guiLeft + 27 + oX, guiTop + 78 + oY, 174 - oX * 2, 14);
		GUIScreenRBMKKeyPad.setupTextFieldStandard(chanTrans, GUIScreenRadioTorch.MAX_CHAN_LENGTH, startingChannelTransmit);
        GUIScreenRBMKKeyPad.setupTextFieldStandard(chanRec, GUIScreenRadioTorch.MAX_CHAN_LENGTH, startingChannelReceive);
		GUIScreenRBMKKeyPad.setupTextFieldStandard(propTrans, 25, startingPropertyTransmit);

	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawDefaultBackground();
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
		GL11.glDisable(GL11.GL_LIGHTING);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	private void drawGuiContainerForegroundLayer(int x, int y) {
		String name = I18nUtil.resolveKey("container.rttyDoorLinker");
		this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
		
		if(guiLeft + 208 <= x && guiLeft + 208 + 18 > x && guiTop + 52 < y && guiTop + 52 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { pollingTrans ? "Polling" : "State Change" }), x, y);
		}

		if(guiLeft + 208 <= x && guiLeft + 208 + 18 > x && guiTop + 75 < y && guiTop + 75 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { pollingRec ? "Polling" : "State Change" }), x, y);
		}

		if(guiLeft + 24 <= x && guiLeft + 24 + 18 > x && guiTop + 17 < y && guiTop + 17 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { "Save Settings" }), x, y);
		}

		if(guiLeft + 230 <= x && guiLeft + 230 + 18 > x && guiTop + 75 < y && guiTop + 75 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { "Usable functions:", EnumChatFormatting.AQUA + "toggle", EnumChatFormatting.AQUA + "setopen!open"  }), x, y); //this is a hacky workaround but idk what else to do
		}

		if(guiLeft + 230 <= x && guiLeft + 230 + 18 > x && guiTop + 52 < y && guiTop + 52 + 18 >= y) {
			func_146283_a(Arrays.asList(new String[] { "Readable values:", EnumChatFormatting.LIGHT_PURPLE + "state" }), x, y); //this is also a hacky workaround
		}
	}

	private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);


        if(pollingTrans) {
			drawTexturedModalRect(guiLeft + 208, guiTop + 52, 0, 101, 18, 18);
		}

        if(pollingRec) {
			drawTexturedModalRect(guiLeft + 208, guiTop + 75, 0, 101, 18, 18);
		}

		chanTrans.drawTextBox();
		propTrans.drawTextBox();
        chanRec.drawTextBox();

	}

	@Override
	protected void mouseClicked(int x, int y, int b) {
		super.mouseClicked(x, y, b);
		
		if(guiLeft + 24 <= x && guiLeft + 24 + 18 > x && guiTop + 17 < y && guiTop + 17 + 18 >= y) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setString(ItemRTTYDoorLinker.KEY_CHANNEL_TRANSMIT, this.chanTrans.getText());
            data.setString(ItemRTTYDoorLinker.KEY_CHANNEL_RECEIVE, this.chanRec.getText());
			data.setString(ItemRTTYDoorLinker.KEY_PROPERTY_TRANSMIT, this.propTrans.getText());
			PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
			return;
		}
		if(guiLeft + 208 <= x && guiLeft + 208 + 18 > x && guiTop + 52 < y && guiTop + 52 + 18 >= y) {
            mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setBoolean(ItemRTTYDoorLinker.KEY_POLLING_TRANSMIT, !pollingTrans);
			pollingTrans = !pollingTrans;
            PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
            return;
        }
        if(guiLeft + 208 <= x && guiLeft + 208 + 18 > x && guiTop + 75 < y && guiTop + 75 + 18 >= y) {
            mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setBoolean(ItemRTTYDoorLinker.KEY_POLLING_RECEIVE, !pollingRec);
			pollingRec = !pollingRec;
			PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
            return;
        }

		this.chanTrans.mouseClicked(x, y, b);
		this.propTrans.mouseClicked(x, y, b);
		this.chanRec.mouseClicked(x, y, b);

	}

	@Override
	protected void keyTyped(char c, int b) {
		if(this.chanTrans.textboxKeyTyped(c, b)) return;
        if(this.chanRec.textboxKeyTyped(c, b)) return;
		if(this.propTrans.textboxKeyTyped(c, b)) return;

		if(b == 1 || b == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.thePlayer.closeScreen();
			this.mc.setIngameFocus();
		}
	}

	@Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
	@Override public boolean doesGuiPauseGame() { return false; }
}
