package com.hbm.render.util;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.OpenGlHelper;

public class GLUtil {
	
	public static final int EMPTY = -1;
	public static final int REWIND_SIZE = 10;
	
	public static int[] REWIND_TYPE = new int[REWIND_SIZE];
	public static RewindAction[] REWIND_ACTION = new RewindAction[REWIND_SIZE];
	
	static { clear(); }
	
	/// REWIND SYSTEM ///
	public static void push(int type, RewindAction action) {
		for(int i = 0; i < REWIND_SIZE; i++) {
			if(REWIND_TYPE[i] == EMPTY) {
				REWIND_TYPE[i] = type;
				REWIND_ACTION[i] = action;
			}
		}
	}

	public static void setCull(boolean enable) { toggle(GL11.GL_CULL_FACE, enable); }
	public static void setLight(boolean enable) { toggle(GL11.GL_LIGHTING, enable); }
	public static void setBlend(boolean enable) { toggle(GL11.GL_BLEND, enable); }
	
	public static void toggle(int type, boolean enable) {
		if(GL11.glIsEnabled(type) == enable) return;
		if(enable)	GL11.glEnable(type);
		else		GL11.glDisable(type);
		push(type, enable ? RewindAction.DISABLE : RewindAction.ENABLE); // if we enable now, queue a disable for the rewind
	}
	
	public static void clear() {
		for(int i = 0; i < REWIND_SIZE; i++) {
			REWIND_TYPE[i] = EMPTY;
			REWIND_ACTION[i] = RewindAction.NONE;
		}
	}
	
	public static void rewind() { // TODO: blargle

		for(int i = 0; i < REWIND_SIZE; i++) {
			
			if(REWIND_TYPE[i] != EMPTY) {
				RewindAction action = REWIND_ACTION[i];
				if(action == RewindAction.ENABLE) GL11.glEnable(REWIND_TYPE[i]);
				if(action == RewindAction.DISABLE) GL11.glDisable(REWIND_TYPE[i]);
			}

			REWIND_TYPE[i] = EMPTY;
			REWIND_ACTION[i] = RewindAction.NONE;
		}
	}
	
	/// GENERAL PURPOSE STATE SETTING ///
	public static void setupTile() {
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_CULL_FACE);
	}
	
	public static void blendModeAsYouWouldExpect() {
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
	}
	
	public static void blendModeAdditive() {
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
	}

	public static enum RewindAction {
		ENABLE, DISABLE, NONE;
	}
}
