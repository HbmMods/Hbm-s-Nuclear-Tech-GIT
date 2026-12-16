package com.hbm.config;

import java.io.File;
import java.util.HashMap;

import com.google.gson.Gson;
import com.hbm.items.weapon.sedna.factory.GunValues;

public class ServerConfig extends RunningConfig {

	public static final Gson gson = new Gson();
	public static HashMap<String, ConfigWrapper> configMap = new HashMap();

	public static ConfigWrapper<Boolean> DAMAGE_COMPATIBILITY_MODE =	new ConfigWrapper(false);
	public static ConfigWrapper<Float> MINE_AP_DAMAGE =					new ConfigWrapper(10F);
	public static ConfigWrapper<Float> MINE_HE_DAMAGE =					new ConfigWrapper(35F);
	public static ConfigWrapper<Float> MINE_SHRAP_DAMAGE =				new ConfigWrapper(7.5F);
	public static ConfigWrapper<Float> MINE_NUKE_DAMAGE =				new ConfigWrapper(100F);
	public static ConfigWrapper<Float> MINE_NAVAL_DAMAGE =				new ConfigWrapper(60F);
	public static ConfigWrapper<Boolean> ENTITY_TAINT_TRAILS =			new ConfigWrapper(false);
	public static ConfigWrapper<Boolean> CRATE_OPEN_HELD =				new ConfigWrapper(true);
	public static ConfigWrapper<Boolean> CRATE_KEEP_CONTENTS =			new ConfigWrapper(true);
	public static ConfigWrapper<Integer> ITEM_HAZARD_DROP_TICKRATE =	new ConfigWrapper(2);
	public static ConfigWrapper<Boolean> ENABLE_MKU =					new ConfigWrapper(true);
	public static ConfigWrapper<Boolean> STRUCTURE_DEBUG =				new ConfigWrapper(false);
	public static ConfigWrapper<Integer> AUTOCAL_MAX_CLOCK =			new ConfigWrapper(20);
	public static ConfigWrapper<Integer> MAX_BUFFER_LENGTH =			new ConfigWrapper(256);
	public static ConfigWrapper<Integer> MAX_STACK_SIZE =				new ConfigWrapper(256);
	public static ConfigWrapper<Boolean> ROR_ALLOW_PING =				new ConfigWrapper(true);
	public static ConfigWrapper<Integer> CONVEYOR_CRAM_MAX =			new ConfigWrapper(25);
	public static ConfigWrapper<Boolean> CONVEYOR_CRAM_EXPLODE =		new ConfigWrapper(true);
	public static ConfigWrapper<Boolean> ULTRA_LARP_MODE =				new ConfigWrapper(false);
	public static ConfigWrapper<Boolean> DEBUG_PORT_VIEW =				new ConfigWrapper(false);
	public static ConfigWrapper<Boolean> ARMOR_PASSIVE_DRAIN =			new ConfigWrapper(true);

	private static void initDefaults() {
		configMap.put("DAMAGE_COMPATIBILITY_MODE", DAMAGE_COMPATIBILITY_MODE);
		configMap.put("MINE_AP_DAMAGE", MINE_AP_DAMAGE);
		configMap.put("MINE_HE_DAMAGE", MINE_HE_DAMAGE);
		configMap.put("MINE_SHRAP_DAMAGE", MINE_SHRAP_DAMAGE);
		configMap.put("MINE_NUKE_DAMAGE", MINE_NUKE_DAMAGE);
		configMap.put("MINE_NAVAL_DAMAGE", MINE_NAVAL_DAMAGE);
		configMap.put("ENTITY_TAINT_TRAILS", ENTITY_TAINT_TRAILS);
		configMap.put("CRATE_OPEN_HELD", CRATE_OPEN_HELD);
		configMap.put("CRATE_KEEP_CONTENTS", CRATE_KEEP_CONTENTS);
		configMap.put("ITEM_HAZARD_DROP_TICKRATE", ITEM_HAZARD_DROP_TICKRATE);
		configMap.put("ENABLE_MKU", ENABLE_MKU);
		configMap.put("STRUCTURE_DEBUG", STRUCTURE_DEBUG);
		configMap.put("AUTOCAL_MAX_CLOCK", AUTOCAL_MAX_CLOCK);
		configMap.put("MAX_BUFFER_LENGTH", MAX_BUFFER_LENGTH);
		configMap.put("MAX_STACK_SIZE", MAX_STACK_SIZE);
		configMap.put("ROR_ALLOW_PING", ROR_ALLOW_PING);
		configMap.put("CONVEYOR_CRAM_MAX", CONVEYOR_CRAM_MAX);
		configMap.put("CONVEYOR_CRAM_EXPLODE", CONVEYOR_CRAM_EXPLODE);
		configMap.put("ULTRA_LARP_MODE", ULTRA_LARP_MODE);
		configMap.put("DEBUG_PORT_VIEW", DEBUG_PORT_VIEW);
		configMap.put("ARMOR_PASSIVE_DRAIN", ARMOR_PASSIVE_DRAIN);
		
		GunValues.initDefaults();
	}

	/** Initializes defaults, then reads the config file if it exists, then writes the config file. */
	public static void initConfig() {
		initDefaults();
		File config = getConfig("hbmServer.json");
		if(config.exists()) readConfig(config);
		refresh();
	}

	/** Writes over the config file using the running config. */
	public static void refresh() {
		File config = getConfig("hbmServer.json");
		writeConfig(config);
	}

	/** Writes over the running config using the config file. */
	public static void reload() {
		File config = getConfig("hbmServer.json");
		if(config.exists()) readConfig(config);
	}

	private static void readConfig(File config) {
		RunningConfig.readConfig(config, configMap);
	}

	private static void writeConfig(File config) {
		RunningConfig.writeConfig(config, configMap, "This file can be edited ingame using the /ntmserver command.");
	}
}
