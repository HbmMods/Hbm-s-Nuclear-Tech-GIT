package com.hbm.main;

import com.google.common.collect.ImmutableList;
import com.hbm.blocks.BlockEnums.EnumStoneType;
import com.hbm.blocks.BlockTags;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockToolConversion;
import com.hbm.commands.*;
import com.hbm.config.*;
import com.hbm.crafting.RodRecipes;
import com.hbm.creativetabs.*;
import com.hbm.entity.EntityMappings;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.entity.mob.siege.SiegeTier;
import com.hbm.handler.*;
import com.hbm.handler.ae2.AE2CompatHandler;
import com.hbm.handler.imc.*;
import com.hbm.handler.microblocks.MicroBlocksCompatHandler;
import com.hbm.handler.neutron.NeutronHandler;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.hazard.HazardRegistry;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.*;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums.EnumAchievementType;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.lib.HbmWorld;
import com.hbm.lib.RefStrings;
import com.hbm.packet.PacketDispatcher;
import com.hbm.potion.HbmPotion;
import com.hbm.saveddata.satellites.XSatelliteRegistry;
import com.hbm.tileentity.TileMappings;
import com.hbm.tileentity.bomb.TileEntityLaunchPadBase;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.util.*;
import com.hbm.world.biome.BiomeGenCraterBase;
import com.hbm.world.feature.BedrockOre;
import com.hbm.world.feature.OreCave;
import com.hbm.world.feature.OreLayer3D;
import com.hbm.world.feature.SchistStratum;
import com.hbm.world.gen.util.LogicBlockActions;
import com.hbm.world.gen.util.LogicBlockConditions;
import com.hbm.world.gen.util.LogicBlockInteractions;
import com.hbm.world.generator.CellularDungeonFactory;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.Mod.Metadata;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.event.FMLInterModComms.IMCEvent;
import cpw.mods.fml.common.event.FMLInterModComms.IMCMessage;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent.MissingMapping;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatBasic;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.AchievementPage;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.LoadingCallback;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.EnumHelper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Random;

@Mod(modid = RefStrings.MODID, name = RefStrings.NAME, version = RefStrings.VERSION)
public class MainRegistry {

	@Instance(RefStrings.MODID)
	public static MainRegistry instance;

	@SidedProxy(clientSide = RefStrings.CLIENTSIDE, serverSide = RefStrings.SERVERSIDE)
	public static ServerProxy proxy;

	@Metadata
	public static ModMetadata meta;

	public static Logger logger = LogManager.getLogger("HBM");

	// Tool Materials
	public static ToolMaterial tMatSchrab = EnumHelper.addToolMaterial("SCHRABIDIUM", 3, 10000, 50.0F, 100.0F, 200);
	public static ToolMaterial tMatHammmer = EnumHelper.addToolMaterial("SCHRABIDIUMHAMMER", 3, 0, 50.0F, 999999996F, 200);
	public static ToolMaterial tMatChainsaw = EnumHelper.addToolMaterial("CHAINSAW", 3, 1500, 50.0F, 22.0F, 0);
	public static ToolMaterial tMatSteel = EnumHelper.addToolMaterial("HBM_STEEL", 3, 750, 8.0F, 2.0F, 10);
	public static ToolMaterial tMatTitan = EnumHelper.addToolMaterial("HBM_TITANIUM", 3, 1000, 9.0F, 2.5F, 15);
	@Deprecated public static ToolMaterial tMatAlloy = EnumHelper.addToolMaterial("HBM_ALLOY", 3, 2000, 15.0F, 5.0F, 5);
	public static ToolMaterial tMatCMB = EnumHelper.addToolMaterial("HBM_CMB", 3, 8500, 40.0F, 55F, 100);
	public static ToolMaterial tMatElec = EnumHelper.addToolMaterial("HBM_ELEC", 3, 0, 30.0F, 12.0F, 2);
	public static ToolMaterial tMatDesh = EnumHelper.addToolMaterial("HBM_DESH", 2, 0, 7.5F, 2.0F, 10);
	public static ToolMaterial tMatCobalt = EnumHelper.addToolMaterial("HBM_COBALT", 3, 750, 9.0F, 2.5F, 60);

	public static ToolMaterial enumToolMaterialPipeLead = EnumHelper.addToolMaterial("PIPELEAD", 1, 250, 1.5F, 3F, 25);

	public static ToolMaterial enumToolMaterialBottleOpener = EnumHelper.addToolMaterial("OPENER", 1, 250, 1.5F, 0.5F, 200);
	public static ToolMaterial enumToolMaterialSledge = EnumHelper.addToolMaterial("SHIMMERSLEDGE", 1, 0, 25.0F, 26F, 200);

	public static ToolMaterial enumToolMaterialMultitool = EnumHelper.addToolMaterial("MULTITOOL", 3, 5000, 25F, 5.5F, 25);

	// Armor Materials
	public static ArmorMaterial aMatSchrab = EnumHelper.addArmorMaterial("HBM_SCHRABIDIUM", 100, new int[] { 3, 8, 6, 3 }, 50);
	public static ArmorMaterial aMatEuph = EnumHelper.addArmorMaterial("HBM_EUPHEMIUM", 15000000, new int[] { 3, 8, 6, 3 }, 100);
	public static ArmorMaterial aMatHaz = EnumHelper.addArmorMaterial("HBM_HAZMAT", 60, new int[] { 2, 5, 4, 1 }, 5);
	public static ArmorMaterial aMatHaz2 = EnumHelper.addArmorMaterial("HBM_HAZMAT2", 60, new int[] { 2, 5, 4, 1 }, 5);
	public static ArmorMaterial aMatHaz3 = EnumHelper.addArmorMaterial("HBM_HAZMAT3", 60, new int[] { 2, 5, 4, 1 }, 5);
	public static ArmorMaterial aMatSteel = EnumHelper.addArmorMaterial("HBM_STEEL", 30, new int[] { 3, 8, 6, 3 }, 5);
	@Deprecated public static ArmorMaterial aMatAlloy = EnumHelper.addArmorMaterial("HBM_ALLOY", 40, new int[] { 3, 8, 6, 3 }, 12);
	public static ArmorMaterial aMatAsbestos = EnumHelper.addArmorMaterial("HBM_ASBESTOS", 20, new int[] { 1, 4, 3, 1 }, 5);
	public static ArmorMaterial aMatTitan = EnumHelper.addArmorMaterial("HBM_TITANIUM", 25, new int[] { 3, 8, 6, 3 }, 9);
	public static ArmorMaterial aMatPaa = EnumHelper.addArmorMaterial("HBM_PAA", 75, new int[] { 3, 8, 6, 3 }, 25);
	public static ArmorMaterial aMatCMB = EnumHelper.addArmorMaterial("HBM_CMB", 60, new int[] { 3, 8, 6, 3 }, 50);
	public static ArmorMaterial aMatAus3 = EnumHelper.addArmorMaterial("HBM_AUSIII", 375, new int[] { 2, 6, 5, 2 }, 0);
	public static ArmorMaterial aMatSecurity = EnumHelper.addArmorMaterial("HBM_SECURITY", 100, new int[] { 3, 8, 6, 3 }, 15);
	public static ArmorMaterial aMatCobalt = EnumHelper.addArmorMaterial("HBM_COBALT", 70, new int[] { 3, 8, 6, 3 }, 60);
	public static ArmorMaterial aMatStarmetal = EnumHelper.addArmorMaterial("HBM_STARMETAL", 150, new int[] { 3, 8, 6, 3 }, 100);
	public static ArmorMaterial aMatBismuth = EnumHelper.addArmorMaterial("HBM_BISMUTH", 100, new int[] { 3, 8, 6, 3 }, 100);

	// Creative Tabs

	public static CreativeTabs partsTab = new PartsTab(CreativeTabs.getNextID(), "tabParts");					// ingots, nuggets, wires, machine parts
	public static CreativeTabs controlTab = new ControlTab(CreativeTabs.getNextID(), "tabControl");				// items that belong in machines, fuels, etc
	public static CreativeTabs templateTab = new TemplateTab(CreativeTabs.getNextID(), "tabTemplate");			// templates, siren tracks
	public static CreativeTabs blockTab = new BlockTab(CreativeTabs.getNextID(), "tabBlocks");					// ore and mineral blocks
	public static CreativeTabs machineTab = new MachineTab(CreativeTabs.getNextID(), "tabMachine");				// machines, structure parts
	public static CreativeTabs nukeTab = new NukeTab(CreativeTabs.getNextID(), "tabNuke");						// bombs
	public static CreativeTabs missileTab = new MissileTab(CreativeTabs.getNextID(), "tabMissile");				// missiles, satellites
	public static CreativeTabs weaponTab = new WeaponTab(CreativeTabs.getNextID(), "tabWeapon");				// turrets, weapons, ammo
	public static CreativeTabs consumableTab = new ConsumableTab(CreativeTabs.getNextID(), "tabConsumable");	// drinks, kits, tools

	// Statistics
	public static StatBase statLegendary;
	public static StatBase statMines;
	public static StatBase statBullets;

	// Achievements
	public static Achievement achSacrifice;
	public static Achievement achImpossible;
	public static Achievement achTOB;
	public static Achievement achPotato;
	public static Achievement achC20_5;
	public static Achievement achFiend;
	public static Achievement achFiend2;
	public static Achievement achRadPoison;
	public static Achievement achRadDeath;
	public static Achievement achStratum;
	public static Achievement achOmega12;
	public static Achievement achSomeWounds;
	public static Achievement achSlimeball;
	public static Achievement achSulfuric;
	public static Achievement achGoFish;
	public static Achievement achNo9;
	public static Achievement achInferno;
	public static Achievement achRedRoom;
	public static Achievement bobHidden;
	public static Achievement horizonsStart;
	public static Achievement horizonsEnd;
	public static Achievement horizonsBonus;
	public static Achievement bossCreeper;
	public static Achievement bossMeltdown;
	public static Achievement bossMaskman;
	public static Achievement bossWorm;
	public static Achievement bossUFO;
	public static Achievement digammaSee;
	public static Achievement digammaFeel;
	public static Achievement digammaKnow;
	public static Achievement digammaKauaiMoho;
	public static Achievement digammaUpOnTop;

	public static Achievement achBurnerPress;
	public static Achievement achBlastFurnace;
	public static Achievement achAssembly;
	public static Achievement achSelenium;
	public static Achievement achChemplant;
	public static Achievement achConcrete;
	public static Achievement achPolymer;
	public static Achievement achDesh;
	public static Achievement achTantalum;
	public static Achievement achRedBalloons;
	public static Achievement achManhattan;
	public static Achievement achGasCent;
	public static Achievement achCentrifuge;
	public static Achievement achSoyuz;
	public static Achievement achSpace;
	public static Achievement achSchrab;
	public static Achievement achAcidizer;
	public static Achievement achRadium;
	public static Achievement achTechnetium;
	public static Achievement achZIRNOXBoom;
	public static Achievement achChicagoPile;
	public static Achievement achSILEX;
	public static Achievement achWatz;
	public static Achievement achWatzBoom;
	public static Achievement achRBMK;
	public static Achievement achRBMKBoom;
	public static Achievement achBismuth;
	public static Achievement achBreeding;
	public static Achievement achFusion;

	public static int generalOverride = 0;
	public static int polaroidID = 1;

	public static long startupTime = 0;
	public static File configDir;
	public static File configHbmDir;

	public Random rand = new Random();

	@EventHandler
	public void PreLoad(FMLPreInitializationEvent PreEvent) {
		CrashHelper.init();

		startupTime = System.currentTimeMillis();
		configDir = PreEvent.getModConfigurationDirectory();
		configHbmDir = new File(configDir.getAbsolutePath() + File.separatorChar + "hbmConfig");

		if(!configHbmDir.exists()) configHbmDir.mkdir();
		Identity.init(configDir);

		logger.info("Let us celebrate the fact that the logger finally works again!");

		// Reroll Polaroid
		if(generalOverride > 0 && generalOverride < 19) {
			polaroidID = generalOverride;
		} else {
			polaroidID = rand.nextInt(18) + 1;
			while(polaroidID == 4 || polaroidID == 9)
				polaroidID = rand.nextInt(18) + 1;
		}

		loadConfig(PreEvent);
		HbmPotion.init();

		/* For whichever fucking reason, replacing the bolt items with a bolt autogen broke all autogen items, most likely due to the load order.
		 * This "fix" just makes sure that the material system is loaded first no matter what. */
		Mats.MAT_STONE.getUnlocalizedName();
		Mats.customMatsInit();
		Fluids.init();
		MaterialShapes.customShapesInit();
		proxy.registerPreRenderInfo();
		ModBlocks.mainRegistry();
		BlockTags.init();
		ModItems.mainRegistry();
		proxy.registerRenderInfo();
		HbmWorld.mainRegistry();
		GameRegistry.registerFuelHandler(new FuelHandler());
		BulletConfigSyncingUtil.loadConfigsForSync();
		CellularDungeonFactory.init();
		XSatelliteRegistry.register();
		HTTPHandler.loadStats();
		CraftingManager.mainRegistry();
		SiegeTier.registerTiers();
		HazardRegistry.registerItems();
		HazardRegistry.registerTrafos();
		XWeaponModManager.init();

		OreDictManager oreMan = new OreDictManager();
		MinecraftForge.EVENT_BUS.register(oreMan); //OreRegisterEvent
		OreDictManager.registerGroups(); //important to run first
		OreDictManager.registerOres();

		if(WorldConfig.enableCraterBiomes) BiomeGenCraterBase.initDictionary();
		//BiomeGenNoMansLand.initDictionary();

		aMatSchrab.customCraftingMaterial = ModItems.ingot_schrabidium;
		aMatHaz.customCraftingMaterial = ModItems.hazmat_cloth;
		aMatHaz2.customCraftingMaterial = ModItems.hazmat_cloth_red;
		aMatHaz3.customCraftingMaterial = ModItems.hazmat_cloth_grey;
		aMatTitan.customCraftingMaterial = ModItems.ingot_titanium;
		aMatSteel.customCraftingMaterial = ModItems.ingot_steel;
		aMatAsbestos.customCraftingMaterial = ModItems.asbestos_cloth;
		aMatPaa.customCraftingMaterial = ModItems.plate_paa;
		aMatCMB.customCraftingMaterial = ModItems.ingot_combine_steel;
		aMatAus3.customCraftingMaterial = ModItems.ingot_australium;
		aMatSecurity.customCraftingMaterial = ModItems.plate_kevlar;
		aMatCobalt.customCraftingMaterial = ModItems.ingot_cobalt;
		aMatStarmetal.customCraftingMaterial = ModItems.ingot_starmetal;
		aMatBismuth.customCraftingMaterial = ModItems.plate_bismuth;
		tMatSchrab.setRepairItem(new ItemStack(ModItems.ingot_schrabidium));
		tMatHammmer.setRepairItem(new ItemStack(Item.getItemFromBlock(ModBlocks.block_schrabidium)));
		tMatChainsaw.setRepairItem(new ItemStack(ModItems.ingot_steel));
		tMatTitan.setRepairItem(new ItemStack(ModItems.ingot_titanium));
		tMatSteel.setRepairItem(new ItemStack(ModItems.ingot_steel));
		tMatCMB.setRepairItem(new ItemStack(ModItems.ingot_combine_steel));
		enumToolMaterialBottleOpener.setRepairItem(new ItemStack(ModItems.plate_steel));
		tMatDesh.setRepairItem(new ItemStack(ModItems.ingot_desh));

		NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GUIHandler());

		TileMappings.writeMappings();
		MachineDynConfig.initialize();
		TileEntityLaunchPadBase.registerLaunchables();

		for(Entry<Class<? extends TileEntity>, String[]> e : TileMappings.map.entrySet()) {

			if(e.getValue().length == 1)
				GameRegistry.registerTileEntity(e.getKey(), e.getValue()[0]);
			else
				GameRegistry.registerTileEntityWithAlternatives(e.getKey(), e.getValue()[0], e.getValue());
		}

		ChestGenHooks.addItem(ChestGenHooks.VILLAGE_BLACKSMITH, new WeightedRandomChestContent(new ItemStack(ModItems.armor_polish), 1, 1, 3));
		ChestGenHooks.addItem(ChestGenHooks.VILLAGE_BLACKSMITH, new WeightedRandomChestContent(new ItemStack(ModItems.bathwater), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.MINESHAFT_CORRIDOR, new WeightedRandomChestContent(new ItemStack(ModItems.bathwater), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.MINESHAFT_CORRIDOR, new WeightedRandomChestContent(new ItemStack(ModItems.serum), 1, 1, 5));
		ChestGenHooks.addItem(ChestGenHooks.MINESHAFT_CORRIDOR, new WeightedRandomChestContent(new ItemStack(ModItems.no9), 1, 1, 5));
		ChestGenHooks.addItem(ChestGenHooks.MINESHAFT_CORRIDOR, new WeightedRandomChestContent(new ItemStack(ModItems.key_red_cracked), 1, 1, 5));
		ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.heart_piece), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.key_red_cracked), 1, 1, 5));
		ChestGenHooks.addItem(ChestGenHooks.PYRAMID_DESERT_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.heart_piece), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.PYRAMID_JUNGLE_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.heart_piece), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.scrumpy), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.PYRAMID_DESERT_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.scrumpy), 1, 1, 1));
		ChestGenHooks.addItem(ChestGenHooks.BONUS_CHEST, new WeightedRandomChestContent(new ItemStack(ModItems.no9), 1, 1, 7));

		EntityMappings.writeMappings();
		//CompatNER.init();

		ForgeChunkManager.setForcedChunkLoadingCallback(this, new LoadingCallback() {

			@Override
			public void ticketsLoaded(List<Ticket> tickets, World world) {
				for(Ticket ticket : tickets) {

					if(ticket.getEntity() instanceof IChunkLoader) {
						((IChunkLoader) ticket.getEntity()).init(ticket);
					}
				}
			}
		});

		DispenserBehaviorHandler.init();
		MicroBlocksCompatHandler.preInit();
	}

	@EventHandler
	public static void load(FMLInitializationEvent event) {

		RodRecipes.registerInit();

		statLegendary = new StatBasic("stat.ntmLegendary", new ChatComponentTranslation("stat.ntmLegendary")).registerStat();
		statMines = new StatBasic("stat.ntmMines", new ChatComponentTranslation("stat.ntmMines")).registerStat();
		statBullets = new StatBasic("stat.ntmBullets", new ChatComponentTranslation("stat.ntmBullets")).registerStat();

		achSacrifice = new Achievement("achievement.sacrifice", "sacrifice", -3, 1, ModItems.burnt_bark, null).initIndependentStat().setSpecial().registerStat();
		achImpossible = new Achievement("achievement.impossible", "impossible", 18, 10, ModItems.nothing, null).initIndependentStat().setSpecial().registerStat();
		achTOB = new Achievement("achievement.tasteofblood", "tasteofblood", 3, 10, new ItemStack(ModItems.fluid_icon, 1, Fluids.ASCHRAB.getID()), null).initIndependentStat().setSpecial().registerStat();
		achGoFish = new Achievement("achievement.goFish", "goFish", 5, 10, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.GOFISH), null).initIndependentStat().setSpecial().registerStat();
		achPotato = new Achievement("achievement.potato", "potato", -2, -2, ModItems.battery_potatos, null).initIndependentStat().setSpecial().registerStat();
		achC20_5 = new Achievement("achievement.c20_5", "c20_5", 3, 6, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.QUESTIONMARK), null).initIndependentStat().setSpecial().registerStat();
		achFiend = new Achievement("achievement.fiend", "fiend", -6, 8, ModItems.shimmer_sledge, null).initIndependentStat().setSpecial().registerStat();
		achFiend2 = new Achievement("achievement.fiend2", "fiend2", -4, 9, ModItems.shimmer_axe, null).initIndependentStat().setSpecial().registerStat();
		achStratum = new Achievement("achievement.stratum", "stratum", -4, -2, new ItemStack(ModBlocks.stone_gneiss), null).initIndependentStat().setSpecial().registerStat();
		achOmega12 = new Achievement("achievement.omega12", "omega12", 17, -1, ModItems.particle_digamma, null).initIndependentStat().setSpecial().registerStat();

		achNo9 = new Achievement("achievement.no9", "no9", -8, 12, ModItems.no9, null).initIndependentStat().registerStat();
		achSlimeball = new Achievement("achievement.slimeball", "slimeball", -10, 6, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.ACID), null).initIndependentStat().registerStat();
		achSulfuric = new Achievement("achievement.sulfuric", "sulfuric", -10, 8, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.BALLS), achSlimeball).initIndependentStat().setSpecial().registerStat();
		achInferno = new Achievement("achievement.inferno", "inferno", -8, 10, ModItems.canister_napalm, null).initIndependentStat().setSpecial().registerStat();
		achRedRoom = new Achievement("achievement.redRoom", "redRoom", -10, 10, ModItems.key_red, null).initIndependentStat().setSpecial().registerStat();

		bobHidden = new Achievement("achievement.hidden", "hidden", 15, -4, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.QUESTIONMARK), null).initIndependentStat().registerStat();

		horizonsStart = new Achievement("achievement.horizonsStart", "horizonsStart", -5, 4, ModItems.sat_gerald, null).initIndependentStat().registerStat();
		horizonsEnd = new Achievement("achievement.horizonsEnd", "horizonsEnd", -3, 4, ModItems.sat_gerald, horizonsStart).initIndependentStat().registerStat();
		horizonsBonus = new Achievement("achievement.horizonsBonus", "horizonsBonus", -1, 4, ModItems.sat_gerald, horizonsEnd).initIndependentStat().registerStat().setSpecial();

		bossCreeper = new Achievement("achievement.bossCreeper", "bossCreeper", -7, 1, ModItems.coin_creeper, null).initIndependentStat().registerStat();
		bossMeltdown = new Achievement("achievement.bossMeltdown", "bossMeltdown", -8, 3, ModItems.coin_radiation, bossCreeper).initIndependentStat().registerStat();
		bossMaskman = new Achievement("achievement.bossMaskman", "bossMaskman", -8, -1, ModItems.coin_maskman, bossCreeper).initIndependentStat().registerStat();
		bossWorm = new Achievement("achievement.bossWorm", "bossWorm", -8, -3, ModItems.coin_worm, bossMaskman).initIndependentStat().registerStat().setSpecial();
		bossUFO = new Achievement("achievement.bossUFO", "bossUFO", -6, -3, ModItems.coin_ufo, bossWorm).initIndependentStat().registerStat().setSpecial();

		achRadPoison = new Achievement("achievement.radPoison", "radPoison", -2, 6, ModItems.geiger_counter, null).initIndependentStat().registerStat();
		achRadDeath = new Achievement("achievement.radDeath", "radDeath", 0, 6, Items.skull, achRadPoison).initIndependentStat().registerStat().setSpecial();

		achSomeWounds = new Achievement("achievement.someWounds", "someWounds", -2, 10, ModItems.injector_knife, null).initIndependentStat().registerStat();

		digammaSee = new Achievement("achievement.digammaSee", "digammaSee", -1, 8, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.DIGAMMASEE), null).initIndependentStat().registerStat();
		digammaFeel = new Achievement("achievement.digammaFeel", "digammaFeel", 1, 8, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.DIGAMMAFEEL), digammaSee).initIndependentStat().registerStat();
		digammaKnow = new Achievement("achievement.digammaKnow", "digammaKnow", 3, 8, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.DIGAMMAKNOW), digammaFeel).initIndependentStat().registerStat().setSpecial();
		digammaKauaiMoho = new Achievement("achievement.digammaKauaiMoho", "digammaKauaiMoho", 5, 8, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.DIGAMMAKAUAIMOHO), digammaKnow).initIndependentStat().registerStat().setSpecial();
		digammaUpOnTop = new Achievement("achievement.digammaUpOnTop", "digammaUpOnTop", 7, 8, DictFrame.fromOne(ModItems.achievement_icon, EnumAchievementType.DIGAMMAUPONTOP), digammaKauaiMoho).initIndependentStat().registerStat().setSpecial();

		//progression achieves
		achBurnerPress = new Achievement("achievement.burnerPress", "burnerPress", 0, 0, new ItemStack(ModBlocks.machine_press), null).initIndependentStat().registerStat();
		achBlastFurnace = new Achievement("achievement.blastFurnace", "blastFurnace", 1, 3, new ItemStack(ModBlocks.machine_blast_furnace), achBurnerPress).initIndependentStat().registerStat();
		achAssembly = new Achievement("achievement.assembly", "assembly", 3, -1, new ItemStack(ModBlocks.machine_assembly_machine), achBurnerPress).initIndependentStat().registerStat();
		achSelenium = new Achievement("achievement.selenium", "selenium", 3, 2, ModItems.ingot_starmetal, achBurnerPress).initIndependentStat().setSpecial().registerStat();
		achChemplant = new Achievement("achievement.chemplant", "chemplant", 6, -1, new ItemStack(ModBlocks.machine_chemical_plant), achAssembly).initIndependentStat().registerStat();
		achConcrete	= new Achievement("achievement.concrete", "concrete", 6, -4, new ItemStack(ModBlocks.concrete), achChemplant).initIndependentStat().registerStat();
		achPolymer = new Achievement("achievement.polymer", "polymer", 9, -1, ModItems.ingot_polymer, achChemplant).initIndependentStat().registerStat();
		achDesh = new Achievement("achievement.desh", "desh", 9, 2, ModItems.ingot_desh, achChemplant).initIndependentStat().registerStat();
		achTantalum = new Achievement("achievement.tantalum", "tantalum", 7, 3, ModItems.gem_tantalium, achChemplant).initIndependentStat().setSpecial().registerStat();
		achGasCent = new Achievement("achievement.gasCent", "gasCent", 13, 2, ModItems.ingot_uranium_fuel, achDesh).initIndependentStat().registerStat();
		achCentrifuge = new Achievement("achievement.centrifuge", "centrifuge", 12, -2, new ItemStack(ModBlocks.machine_centrifuge), achPolymer).initIndependentStat().registerStat();
		achSoyuz = new Achievement("achievement.soyuz", "soyuz", 7, 6, Items.baked_potato, achDesh).initIndependentStat().setSpecial().registerStat();
		achSpace = new Achievement("achievement.space", "space", 9, 7, ModItems.missile_soyuz, achDesh).initIndependentStat().setSpecial().registerStat();
		achSchrab = new Achievement("achievement.schrab", "schrab", 11, 3, ModItems.ingot_schrabidium, achDesh).initIndependentStat().registerStat();
		achAcidizer = new Achievement("achievement.acidizer", "acidizer", 11, 5, new ItemStack(ModBlocks.machine_crystallizer), achDesh).initIndependentStat().registerStat();
		achRadium = new Achievement("achievement.radium", "radium", 13, -4, ModItems.coffee_radium, achCentrifuge).initIndependentStat().setSpecial().registerStat();
		achTechnetium = new Achievement("achievement.technetium", "technetium", 15, -2, ModItems.ingot_tcalloy, achCentrifuge).initIndependentStat().registerStat();
		achZIRNOXBoom = new Achievement("achievement.ZIRNOXBoom", "ZIRNOXBoom", 14, -1, ModItems.debris_element, achCentrifuge).initIndependentStat().setSpecial().registerStat();
		achChicagoPile = new Achievement("achievement.chicagoPile", "chicagoPile", 13, 0, ModItems.pile_rod_plutonium, achCentrifuge).initIndependentStat().registerStat();
		achSILEX = new Achievement("achievement.SILEX", "SILEX", 12, 7, new ItemStack(ModBlocks.machine_silex), achAcidizer).initIndependentStat().registerStat();
		achWatz = new Achievement("achievement.watz", "watz", 14, 3, ModItems.watz_pellet, achSchrab).initIndependentStat().registerStat();
		achWatzBoom = new Achievement("achievement.watzBoom", "watzBoom", 14, 5, ModItems.bucket_mud, achWatz).initIndependentStat().setSpecial().registerStat();
		achRBMK = new Achievement("achievement.RBMK", "RBMK", 9, -5, ModItems.rbmk_fuel_ueu, achConcrete).initIndependentStat().registerStat();
		achRBMKBoom = new Achievement("achievement.RBMKBoom", "RBMKBoom", 9, -7, ModItems.debris_fuel, achRBMK).initIndependentStat().setSpecial().registerStat();
		achBismuth = new Achievement("achievement.bismuth", "bismuth", 11, -6, ModItems.ingot_bismuth, achRBMK).initIndependentStat().registerStat();
		achBreeding = new Achievement("achievement.breeding", "breeding", 7, -6, ModItems.ingot_am_mix, achRBMK).initIndependentStat().setSpecial().registerStat();
		achFusion = new Achievement("achievement.fusion", "fusion", 13, -7, new ItemStack(ModBlocks.fusion_torus), achBismuth).initIndependentStat().setSpecial().registerStat();
		achRedBalloons = new Achievement("achievement.redBalloons", "redBalloons", 11, 0, ModItems.missile_nuclear, achPolymer).initIndependentStat().setSpecial().registerStat();
		achManhattan = new Achievement("achievement.manhattan", "manhattan", 11, -4, new ItemStack(ModBlocks.nuke_boy), achPolymer).initIndependentStat().setSpecial().registerStat();

		AchievementPage.registerAchievementPage(new AchievementPage("Nuclear Tech", new Achievement[] {
			achSacrifice,
			achImpossible,
			achTOB,
			achGoFish,
			achPotato,
			achC20_5,
			achFiend,
			achFiend2,
			achStratum,
			achOmega12,
			bobHidden,
			horizonsStart,
			horizonsEnd,
			horizonsBonus,
			achRadPoison,
			achRadDeath,
			achNo9,
			achInferno,
			achRedRoom,
			achSlimeball,
			achSulfuric,
			bossCreeper,
			bossMeltdown,
			bossMaskman,
			bossWorm,
			bossUFO,
			achSomeWounds,
			digammaSee,
			digammaFeel,
			digammaKnow,
			digammaKauaiMoho,
			digammaUpOnTop,

			achBurnerPress,
			achBlastFurnace,
			achAssembly,
			achSelenium,
			achChemplant,
			achConcrete,
			achPolymer,
			achDesh,
			achTantalum,
			achGasCent,
			achCentrifuge,
			achSoyuz,
			achSpace,
			achSchrab,
			achAcidizer,
			achRadium,
			achTechnetium,
			achZIRNOXBoom,
			achChicagoPile,
			achSILEX,
			achWatz,
			achWatzBoom,
			achRBMK,
			achRBMKBoom,
			achBismuth,
			achBreeding,
			achFusion,
			achRedBalloons,
			achManhattan
		}));

		// MUST be initialized AFTER achievements!!
		BobmazonOfferFactory.init();

		IMCHandler.registerHandler("blastfurnace", new IMCBlastFurnace());
		IMCHandler.registerHandler("crystallizer", new IMCCrystallizer());
		IMCHandler.registerHandler("centrifuge", new IMCCentrifuge());

		if (Loader.isModLoaded("NotEnoughItems")){
			if (Loader.instance().getIndexedModList().get("NotEnoughItems").getVersion().contains("GTNH")) {
				proxy.handleNHNEICompat();
			}
		}

		// Load compatibility for OC.
		CompatHandler.init();
	}

	@EventHandler
	public static void initIMC(IMCEvent event) {

		ImmutableList<IMCMessage> inbox = event.getMessages(); //tee-hee

		for(IMCMessage message : inbox) {
			IMCHandler handler = IMCHandler.getHandler(message.key);

			if(handler != null) {
				MainRegistry.logger.info("Received IMC of type >" + message.key + "< from " + message.getSender() + "!");
				handler.process(message);
			} else {
				MainRegistry.logger.error("Could not process unknown IMC type \"" + message.key + "\"");
			}
		}
	}

	@EventHandler
	public static void PostLoad(FMLPostInitializationEvent PostEvent) {
		// to make sure that foreign registered fluids are accounted for,
		// even when the reload listener is registered too late due to load order
		// IMPORTANT: fluids have to load before recipes. weird shit happens if not.
		Fluids.reloadFluids();
		FluidContainerRegistry.register();

		MagicRecipes.register();
		LemegetonRecipes.register();
		SILEXRecipes.register();
		GasCentrifugeRecipes.register();

		CustomMachineConfigJSON.initialize();

		//the good stuff
		SerializableRecipe.registerAllHandlers();
		SerializableRecipe.initialize();

		//Anvil has to come after serializables (i.e. anvil)
		AnvilRecipes.register();

		//has to register after cracking, and therefore after all serializable recipes
		RadiolysisRecipes.registerRadiolysis();

		FalloutConfigJSON.initialize();
		ItemPoolConfigJSON.initialize();

		ClientConfig.initConfig();
		ServerConfig.initConfig();

		TileEntityNukeCustom.registerBombItems();
		ArmorUtil.register();
		HazmatRegistry.registerHazmats();
		DamageResistanceHandler.init();
		BlockToolConversion.registerRecipes();
		AchievementHandler.register();

		MobUtil.intializeMobPools();

		LogicBlockActions.initialize();
		LogicBlockConditions.initialize();
		LogicBlockInteractions.initialize();

		proxy.registerMissileItems();

		// Load compatibility for OC.
		CompatHandler.postInit();

		// Load compatibility for AE2.
		AE2CompatHandler.init();

		//expand for the largest entity we have (currently Quackos who is 17.5m in diameter, that's one fat duck)
		World.MAX_ENTITY_RADIUS = Math.max(World.MAX_ENTITY_RADIUS, 8.75);

		MinecraftForge.EVENT_BUS.register(new SchistStratum()); //DecorateBiomeEvent.Pre
		//MinecraftForge.EVENT_BUS.register(new DeepLayer()); //DecorateBiomeEvent.Pre

		if(WorldConfig.enableSulfurCave) new OreCave(ModBlocks.stone_resource, 0).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20).withFluid(ModBlocks.sulfuric_acid_block);	//sulfur
		if(WorldConfig.enableAsbestosCave) new OreCave(ModBlocks.stone_resource, 1).setThreshold(1.75D).setRangeMult(20).setYLevel(25).setMaxRange(20);											//asbestos
		if(WorldConfig.enableHematite) new OreLayer3D(ModBlocks.stone_resource, EnumStoneType.HEMATITE.ordinal()).setScaleH(0.04D).setScaleV(0.25D).setThreshold(230);
		if(WorldConfig.enableBauxite) new OreLayer3D(ModBlocks.stone_resource, EnumStoneType.BAUXITE.ordinal()).setScaleH(0.03D).setScaleV(0.15D).setThreshold(300);
		if(WorldConfig.enableMalachite) new OreLayer3D(ModBlocks.stone_resource, EnumStoneType.MALACHITE.ordinal()).setScaleH(0.1D).setScaleV(0.15D).setThreshold(275);
		//new BiomeCave().setThreshold(1.5D).setRangeMult(20).setYLevel(40).setMaxRange(20);
		//new OreLayer(Blocks.coal_ore, 0.2F).setThreshold(4).setRangeMult(3).setYLevel(70);
		BedrockOre.init();

		Compat.handleRailcraftNonsense();
		SuicideThreadDump.register();
		CommandReloadClient.register();
		CommandClientDbg.register();
		CommandWikiRender.register();

		//ExplosionTests.runTest();
	}

	@EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		if(logger == null)
			logger = event.getModLog();

		ModEventHandler commonHandler = new ModEventHandler();
		FMLCommonHandler.instance().bus().register(commonHandler);
		MinecraftForge.EVENT_BUS.register(commonHandler);
		MinecraftForge.TERRAIN_GEN_BUS.register(commonHandler);
		MinecraftForge.ORE_GEN_BUS.register(commonHandler);

		ModEventHandlerImpact impactHandler = new ModEventHandlerImpact();
		FMLCommonHandler.instance().bus().register(impactHandler);
		MinecraftForge.EVENT_BUS.register(impactHandler);
		MinecraftForge.TERRAIN_GEN_BUS.register(impactHandler);

		PacketDispatcher.registerPackets();

		ChunkRadiationManager radiationSystem = new ChunkRadiationManager();
		MinecraftForge.EVENT_BUS.register(radiationSystem);
		FMLCommonHandler.instance().bus().register(radiationSystem);

		PollutionHandler pollution = new PollutionHandler();
		MinecraftForge.EVENT_BUS.register(pollution);
		FMLCommonHandler.instance().bus().register(pollution);

		DamageResistanceHandler dmgHandler = new DamageResistanceHandler();
		MinecraftForge.EVENT_BUS.register(dmgHandler);

		NeutronHandler neutronHandler = new NeutronHandler();
		MinecraftForge.EVENT_BUS.register(neutronHandler);
		FMLCommonHandler.instance().bus().register(neutronHandler);

		BlockMigrations migrations = new BlockMigrations();
		MinecraftForge.EVENT_BUS.register(migrations);
		FMLCommonHandler.instance().bus().register(migrations);

		if(event.getSide() == Side.CLIENT) {
			HbmKeybinds.register();
			HbmKeybinds keyHandler = new HbmKeybinds();
			FMLCommonHandler.instance().bus().register(keyHandler);
		}
	}

	//yes kids, this is where we would usually register commands
	@EventHandler
	public void serverStart(FMLServerStartingEvent event) {
		World world = event.getServer().getEntityWorld();
		RBMKDials.createDials(world);
		event.registerServerCommand(new CommandReloadRecipes());
		event.registerServerCommand(new CommandDebugChunkLoad());
		event.registerServerCommand(new CommandSatellites());
		event.registerServerCommand(new CommandRadiation());
		event.registerServerCommand(new CommandPacketInfo());
		event.registerServerCommand(new CommandReloadServer());
		event.registerServerCommand(new CommandLocate());
		event.registerServerCommand(new CommandCustomize());
		event.registerServerCommand(new CommandWikiRender()); // TODO: make this shitfuck be clientside
		event.registerServerCommand(new CommandReapNetworks());
		ArcFurnaceRecipes.registerFurnaceSmeltables(); // because we have to wait for other mods to take their merry ass time to register recipes
	}

	@EventHandler
	public void serverStart(FMLServerStartedEvent event) {

		if(GeneralConfig.enableStatReRegistering) {
			logger.info("Attempting to re-register item stats...");
			StatHelper.resetStatShitFuck(); //shit yourself
			logger.info("Item stats re-registered");
		}
	}

	private void loadConfig(FMLPreInitializationEvent event) {

		Configuration config = new Configuration(event.getSuggestedConfigurationFile());
		config.load();

		GeneralConfig.loadFromConfig(config);
		WorldConfig.loadFromConfig(config);
		MachineConfig.loadFromConfig(config);
		BombConfig.loadFromConfig(config);
		RadiationConfig.loadFromConfig(config);
		PotionConfig.loadFromConfig(config);
		ToolConfig.loadFromConfig(config);
		WeaponConfig.loadFromConfig(config);
		MobConfig.loadFromConfig(config);
		StructureConfig.loadFromConfig(config);

		config.save();

		try {
			if(GeneralConfig.enableThermosPreventer && Class.forName("thermos.ThermosClassTransformer") != null) {
				throw new IllegalStateException("The mod tried to start on a Thermos or its fork server and therefore stopped. To allow the server to start on Thermos, change the appropriate "
					+ "config entry (0.00 in hbm.cfg). This was done because, by default, Thermos "
					+ "uses a so-called \"optimization\" feature that reduces tile ticking a lot, which will inevitably break a lot of machines. Most people aren't even aware "
					+ "of this, and start blaming random mods for all their stuff breaking. In order to adjust or even disable this feature, edit \"tileentities.yml\" in your "
					+ "Thermos install folder. If you believe that crashing the server until a config option is changed is annoying, then I would agree, but it's still preferable "
					+ "over wasting hours trying to fix an issue that is really just an \"intended feature\" added by Thermos itself, and not a bug in the mod. You'll have to "
					+ "change Thermos' config anyway so that extra change in NTM's config can't be that big of a burden.");
			}
		} catch(ClassNotFoundException e) { }
	}

	private static HashSet<String> ignoreMappings = new HashSet();
	private static HashMap<String, Item> remapItems = new HashMap();


	@EventHandler
	public void handleMissingMappings(FMLMissingMappingsEvent event) {

		ignoreMappings.clear();
		remapItems.clear();

		/// IGNORE ///
		for(int i = 1; i <= 8; i++) ignoreMappings.add("hbm:item.gasflame" + i);
		ignoreMappings.add("hbm:item.cyclotron_tower");
		ignoreMappings.add("hbm:item.magnet_dee");
		ignoreMappings.add("hbm:item.centrifuge_tower");
		ignoreMappings.add("hbm:item.gun_revolver_nopip_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_pip_ammo");
		ignoreMappings.add("hbm:item.gun_calamity_ammo");
		ignoreMappings.add("hbm:item.gun_lacunae_ammo");
		ignoreMappings.add("hbm:item.gun_rpg_ammo");
		ignoreMappings.add("hbm:item.gun_mp40_ammo");
		ignoreMappings.add("hbm:item.gun_uzi_ammo");
		ignoreMappings.add("hbm:item.gun_uboinik_ammo");
		ignoreMappings.add("hbm:item.gun_lever_action_ammo");
		ignoreMappings.add("hbm:item.gun_bolt_action_ammo");
		ignoreMappings.add("hbm:item.gun_fatman_ammo");
		ignoreMappings.add("hbm:item.gun_mirv_ammo");
		ignoreMappings.add("hbm:item.gun_stinger_ammo");
		ignoreMappings.add("hbm:item.limiter");
		ignoreMappings.add("hbm:item.turret_biometry");
		ignoreMappings.add("hbm:item.thermo_unit_empty");
		ignoreMappings.add("hbm:item.thermo_unit_endo");
		ignoreMappings.add("hbm:item.thermo_unit_exo");
		ignoreMappings.add("hbm:item.gadget_explosive");
		ignoreMappings.add("hbm:item.man_explosive");
		ignoreMappings.add("hbm:item.crystal_energy");
		ignoreMappings.add("hbm:item.pellet_coolant");
		ignoreMappings.add("hbm:item.turret_control");
		ignoreMappings.add("hbm:tile.sellafield_0");
		ignoreMappings.add("hbm:tile.sellafield_1");
		ignoreMappings.add("hbm:tile.sellafield_2");
		ignoreMappings.add("hbm:tile.sellafield_3");
		ignoreMappings.add("hbm:tile.sellafield_4");
		ignoreMappings.add("hbm:tile.sellafield_core");
		ignoreMappings.add("hbm:tile.fusion_core");
		ignoreMappings.add("hbm:tile.machine_telelinker");
		ignoreMappings.add("hbm:item.dynosphere_base");
		ignoreMappings.add("hbm:item.dynosphere_desh");
		ignoreMappings.add("hbm:item.dynosphere_desh_charged");
		ignoreMappings.add("hbm:item.dynosphere_schrabidium");
		ignoreMappings.add("hbm:item.dynosphere_schrabidium_charged");
		ignoreMappings.add("hbm:item.dynosphere_euphemium");
		ignoreMappings.add("hbm:item.dynosphere_euphemium_charged");
		ignoreMappings.add("hbm:item.dynosphere_dineutronium");
		ignoreMappings.add("hbm:item.dynosphere_dineutronium_charged");
		ignoreMappings.add("hbm:item.factory_core_titanium");
		ignoreMappings.add("hbm:item.factory_core_advanced");
		ignoreMappings.add("hbm:tile.factory_titanium_core");
		ignoreMappings.add("hbm:tile.factory_advanced_core");
		ignoreMappings.add("hbm:tile.factory_titanium_conductor");
		ignoreMappings.add("hbm:tile.factory_advanced_conductor");
		ignoreMappings.add("hbm:tile.factory_titanium_furnace");
		ignoreMappings.add("hbm:tile.factory_advanced_furnace");
		ignoreMappings.add("hbm:tile.turret_light");
		ignoreMappings.add("hbm:tile.turret_heavy");
		ignoreMappings.add("hbm:tile.turret_rocket");
		ignoreMappings.add("hbm:tile.turret_flamer");
		ignoreMappings.add("hbm:tile.turret_tau");
		ignoreMappings.add("hbm:tile.turret_cwis");
		ignoreMappings.add("hbm:tile.turret_spitfire");
		ignoreMappings.add("hbm:tile.turret_cheapo");
		ignoreMappings.add("hbm:item.turret_light_ammo");
		ignoreMappings.add("hbm:item.turret_heavy_ammo");
		ignoreMappings.add("hbm:item.turret_rocket_ammo");
		ignoreMappings.add("hbm:item.turret_flamer_ammo");
		ignoreMappings.add("hbm:item.turret_tau_ammo");
		ignoreMappings.add("hbm:item.turret_cwis_ammo");
		ignoreMappings.add("hbm:item.turret_spitfire_ammo");
		ignoreMappings.add("hbm:item.turret_cheapo_ammo");
		ignoreMappings.add("hbm:tile.cel_prime");
		ignoreMappings.add("hbm:tile.cel_prime_terminal");
		ignoreMappings.add("hbm:tile.cel_prime_battery");
		ignoreMappings.add("hbm:tile.cel_prime_port");
		ignoreMappings.add("hbm:tile.cel_prime_tanks");
		ignoreMappings.add("hbm:tile.rf_cable");
		ignoreMappings.add("hbm:tile.test_container");
		ignoreMappings.add("hbm:tile.test_bb_bork");
		ignoreMappings.add("hbm:tile.test_bb_inf");
		ignoreMappings.add("hbm:tile.test_missile");
		ignoreMappings.add("hbm:tile.rotation_tester");
		ignoreMappings.add("hbm:tile.test_ticker");
		ignoreMappings.add("hbm:tile.dummy_block_flare");
		ignoreMappings.add("hbm:tile.dummy_port_flare");
		ignoreMappings.add("hbm:tile.dummy_block_chemplant");
		ignoreMappings.add("hbm:tile.dummy_port_chemplant");
		ignoreMappings.add("hbm:tile.dummy_block_pumpjack");
		ignoreMappings.add("hbm:tile.dummy_port_pumpjack");
		ignoreMappings.add("hbm:tile.dummy_block_radgen");
		ignoreMappings.add("hbm:tile.dummy_port_radgen");
		ignoreMappings.add("hbm:tile.test_conductor");
		ignoreMappings.add("hbm:tile.dummy_block_fluidtank");
		ignoreMappings.add("hbm:tile.dummy_port_fluidtank");
		ignoreMappings.add("hbm:item.telepad");
		ignoreMappings.add("hbm:item.rubber_gloves");
		ignoreMappings.add("hbm:item.pirfenidone");
		ignoreMappings.add("hbm:item.coin_siege");
		ignoreMappings.add("hbm:item.source");
		ignoreMappings.add("hbm:item.gun_brimstone");
		ignoreMappings.add("hbm:item.stamp_schrabidium_flat");
		ignoreMappings.add("hbm:item.stamp_schrabidium_plate");
		ignoreMappings.add("hbm:item.stamp_schrabidium_wire");
		ignoreMappings.add("hbm:item.stamp_schrabidium_circuit");
		ignoreMappings.add("hbm:item.blades_combine_steel");
		ignoreMappings.add("hbm:item.blades_schrabidium");
		ignoreMappings.add("hbm:item.blades_aluminium");
		ignoreMappings.add("hbm:item.blades_gold");
		ignoreMappings.add("hbm:item.blades_iron");
		ignoreMappings.add("hbm:item.cap_aluminium");
		ignoreMappings.add("hbm:tile.dummy_block_refinery");
		ignoreMappings.add("hbm:tile.dummy_port_refinery");
		ignoreMappings.add("hbm:item.gun_revolver_iron");
		ignoreMappings.add("hbm:item.gun_calamity_dual");
		ignoreMappings.add("hbm:item.gun_revolver_lead");
		ignoreMappings.add("hbm:tile.dummy_block_turbofan");
		ignoreMappings.add("hbm:tile.dummy_port_turbofan");
		ignoreMappings.add("hbm:item.canister_smear");
		ignoreMappings.add("hbm:item.canister_canola");
		ignoreMappings.add("hbm:item.canister_oil");
		ignoreMappings.add("hbm:item.canister_fuel");
		ignoreMappings.add("hbm:item.canister_kerosene");
		ignoreMappings.add("hbm:item.canister_reoil");
		ignoreMappings.add("hbm:item.canister_petroil");
		ignoreMappings.add("hbm:item.canister_gasoline");
		ignoreMappings.add("hbm:item.canister_fracksol");
		ignoreMappings.add("hbm:item.canister_NITAN");
		ignoreMappings.add("hbm:item.canister_heavyoil");
		ignoreMappings.add("hbm:item.canister_bitumen");
		ignoreMappings.add("hbm:item.canister_heatingoil");
		ignoreMappings.add("hbm:item.canister_naphtha");
		ignoreMappings.add("hbm:item.canister_lightoil");
		ignoreMappings.add("hbm:item.canister_biofuel");
		ignoreMappings.add("hbm:item.canister_ethanol");
		ignoreMappings.add("hbm:item.gun_revolver_nightmare2_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_iron_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_gold_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_cursed_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_nightmare_ammo");
		ignoreMappings.add("hbm:item.gun_mp_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_lead_ammo");
		ignoreMappings.add("hbm:item.gun_revolver_schrabidium_ammo");
		ignoreMappings.add("hbm:item.tank_waste");
		ignoreMappings.add("hbm:item.digamma_see");
		ignoreMappings.add("hbm:item.digamma_feel");
		ignoreMappings.add("hbm:item.digamma_know");
		ignoreMappings.add("hbm:item.digamma_kauai_moho");
		ignoreMappings.add("hbm:item.digamma_up_on_top");
		ignoreMappings.add("hbm:tile.oil_duct_solid");
		ignoreMappings.add("hbm:tile.oil_duct");
		ignoreMappings.add("hbm:tile.gas_duct_solid");
		ignoreMappings.add("hbm:tile.gas_duct");
		ignoreMappings.add("hbm:tile.dummy_block_assembler");
		ignoreMappings.add("hbm:tile.dummy_port_assembler");
		ignoreMappings.add("hbm:item.canned_beef");
		ignoreMappings.add("hbm:item.canned_tuna");
		ignoreMappings.add("hbm:item.canned_mystery");
		ignoreMappings.add("hbm:item.canned_pashtet");
		ignoreMappings.add("hbm:item.canned_cheese");
		ignoreMappings.add("hbm:item.canned_jizz");
		ignoreMappings.add("hbm:item.canned_milk");
		ignoreMappings.add("hbm:item.canned_ass");
		ignoreMappings.add("hbm:item.canned_pizza");
		ignoreMappings.add("hbm:item.canned_tube");
		ignoreMappings.add("hbm:item.canned_tomato");
		ignoreMappings.add("hbm:item.canned_asbestos");
		ignoreMappings.add("hbm:item.canned_bhole");
		ignoreMappings.add("hbm:item.canned_hotdogs");
		ignoreMappings.add("hbm:item.canned_leftovers");
		ignoreMappings.add("hbm:item.canned_yogurt");
		ignoreMappings.add("hbm:item.canned_stew");
		ignoreMappings.add("hbm:item.canned_chinese");
		ignoreMappings.add("hbm:item.canned_oil");
		ignoreMappings.add("hbm:item.canned_fist");
		ignoreMappings.add("hbm:item.canned_spam");
		ignoreMappings.add("hbm:item.canned_fried");
		ignoreMappings.add("hbm:item.canned_napalm");
		ignoreMappings.add("hbm:item.canned_diesel");
		ignoreMappings.add("hbm:item.canned_kerosene");
		ignoreMappings.add("hbm:item.canned_recursion");
		ignoreMappings.add("hbm:item.canned_bark");
		ignoreMappings.add("hbm:item.primer_357");
		ignoreMappings.add("hbm:item.primer_44");
		ignoreMappings.add("hbm:item.primer_9");
		ignoreMappings.add("hbm:item.primer_50");
		ignoreMappings.add("hbm:item.primer_buckshot");
		ignoreMappings.add("hbm:tile.ore_bedrock_coltan");
		ignoreMappings.add("hbm:item.recycled_ground");
		ignoreMappings.add("hbm:item.recycled_rock");
		ignoreMappings.add("hbm:item.recycled_metal");
		ignoreMappings.add("hbm:item.recycled_refined");
		ignoreMappings.add("hbm:item.recycled_organic");
		ignoreMappings.add("hbm:item.recycled_crystal");
		ignoreMappings.add("hbm:item.recycled_explosive");
		ignoreMappings.add("hbm:item.recycled_electronic");
		ignoreMappings.add("hbm:item.recycled_nuclear");
		ignoreMappings.add("hbm:item.recycled_misc");
		ignoreMappings.add("hbm:item.gun_bf_ammo");
		ignoreMappings.add("hbm:tile.brick_dungeon");
		ignoreMappings.add("hbm:tile.brick_dungeon_flat");
		ignoreMappings.add("hbm:tile.brick_dungeon_tile");
		ignoreMappings.add("hbm:tile.brick_dungeon_circle");
		ignoreMappings.add("hbm:tile.bomber");
		ignoreMappings.add("hbm:item.bolt_tungsten");
		ignoreMappings.add("hbm:item.bolt_dura_steel");
		ignoreMappings.add("hbm:tile.rail_large_curve_wide");
		ignoreMappings.add("hbm:tile.nuke_n45");
		ignoreMappings.add("hbm:tile.machine_coal_off");
		ignoreMappings.add("hbm:tile.machine_coal_on");
		ignoreMappings.add("hbm:tile.machine_drill");
		ignoreMappings.add("hbm:tile.drill_pipe");
		ignoreMappings.add("hbm:tile.dummy_block_drill");
		ignoreMappings.add("hbm:tile.dummy_port_drill");
		ignoreMappings.add("hbm:tile.machine_combine_factory");
		ignoreMappings.add("hbm:tile.watz_core");
		ignoreMappings.add("hbm:tile.watz_hatch");
		ignoreMappings.add("hbm:tile.marker_structure");
		ignoreMappings.add("hbm:tile.reactor_element");
		ignoreMappings.add("hbm:tile.reactor_control");
		ignoreMappings.add("hbm:tile.reactor_hatch");
		ignoreMappings.add("hbm:tile.reactor_ejector");
		ignoreMappings.add("hbm:tile.reactor_inserter");
		ignoreMappings.add("hbm:tile.reactor_conductor");
		ignoreMappings.add("hbm:tile.reactor_computer");
		ignoreMappings.add("hbm:tile.ff");
		ignoreMappings.add("hbm:tile.muffler");
		ignoreMappings.add("hbm:tile.basalt_sulfur");
		ignoreMappings.add("hbm:tile.basalt_fluorite");
		ignoreMappings.add("hbm:tile.basalt_asbestos");
		ignoreMappings.add("hbm:tile.basalt_gem");
		ignoreMappings.add("hbm:item.missile_endo");
		ignoreMappings.add("hbm:item.missile_exo");
		ignoreMappings.add("hbm:item.warhead_thermo_endo");
		ignoreMappings.add("hbm:item.warhead_thermo_exo");
		ignoreMappings.add("hbm:item.gun_dampfmaschine");
		ignoreMappings.add("hbm:item.canteen_13");
		ignoreMappings.add("hbm:tile.residue");
		ignoreMappings.add("hbm:item.powder_cloud");
		ignoreMappings.add("hbm:item.gun_detonator");
		ignoreMappings.add("hbm:item.gun_avenger");
		ignoreMappings.add("hbm:tile.block_cap_nuka");
		ignoreMappings.add("hbm:tile.block_cap_quantum");
		ignoreMappings.add("hbm:tile.block_cap_rad");
		ignoreMappings.add("hbm:tile.block_cap_sparkle");
		ignoreMappings.add("hbm:tile.block_cap_korl");
		ignoreMappings.add("hbm:tile.block_cap_fritz");
		ignoreMappings.add("hbm:tile.block_cap_sunset");
		ignoreMappings.add("hbm:tile.block_cap_star");
		ignoreMappings.add("hbm:tile.machine_deaerator");
		ignoreMappings.add("hbm:item.bottle2_sunset");
		ignoreMappings.add("hbm:item.cap_sunset");
		ignoreMappings.add("hbm:item.cap_star");
		ignoreMappings.add("hbm:tile.test_render");
		ignoreMappings.add("hbm:tile.test_bomb");
		ignoreMappings.add("hbm:tile.test_bomb_advanced");
		ignoreMappings.add("hbm:tile.test_nuke");
		ignoreMappings.add("hbm:tile.test_pipe");
		ignoreMappings.add("hbm:tile.test_ct");
		ignoreMappings.add("hbm:tile.test_rail");
		ignoreMappings.add("hbm:tile.block_niter_reinforced");
		ignoreMappings.add("hbm:tile.siege_shield");
		ignoreMappings.add("hbm:tile.siege_internal");
		ignoreMappings.add("hbm:tile.siege_circuit");
		ignoreMappings.add("hbm:tile.siege_emergency");
		ignoreMappings.add("hbm:tile.siege_hole");
		ignoreMappings.add("hbm:tile.machine_shredder_large");
		ignoreMappings.add("hbm:tile.turret_brandon");
		ignoreMappings.add("hbm:item.bottle2_sunset");
		ignoreMappings.add("hbm:item.pellet_schrabidium");
		ignoreMappings.add("hbm:item.pellet_hes");
		ignoreMappings.add("hbm:item.pellet_mes");
		ignoreMappings.add("hbm:item.pellet_les");
		ignoreMappings.add("hbm:item.pellet_beryllium");
		ignoreMappings.add("hbm:item.pellet_neptunium");
		ignoreMappings.add("hbm:item.pellet_lead");
		ignoreMappings.add("hbm:item.pellet_advanced");
		ignoreMappings.add("hbm:item.board_copper");
		ignoreMappings.add("hbm:item.titanium_filter");
		ignoreMappings.add("hbm:item.battery_steam");
		ignoreMappings.add("hbm:item.battery_steam_large");
		ignoreMappings.add("hbm:item.hull_small_steel");
		ignoreMappings.add("hbm:item.hull_small_aluminium");
		ignoreMappings.add("hbm:item.hull_big_steel");
		ignoreMappings.add("hbm:item.hull_big_aluminium");
		ignoreMappings.add("hbm:item.hull_big_titanium");
		ignoreMappings.add("hbm:item.rod_zirnox_natural_uranium_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_uranium_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_th232");
		ignoreMappings.add("hbm:item.rod_zirnox_thorium_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_mox_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_plutonium_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_u233_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_u235_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_les_fuel");
		ignoreMappings.add("hbm:item.rod_zirnox_lithium");
		ignoreMappings.add("hbm:item.rod_zirnox_zfb_mox");
		ignoreMappings.add("hbm:item.gas_petroleum");
		ignoreMappings.add("hbm:item.gas_biogas");
		ignoreMappings.add("hbm:item.gas_lpg");
		ignoreMappings.add("hbm:item.gun_coilgun_ammo");
		ignoreMappings.add("hbm:item.rotor_steel");
		ignoreMappings.add("hbm:item.generator_steel");
		ignoreMappings.add("hbm:item.bolt_compound");
		ignoreMappings.add("hbm:tile.anvil_meteorite");
		ignoreMappings.add("hbm:tile.anvil_starmetal");
		ignoreMappings.add("hbm:tile.anvil_bismuth");
		ignoreMappings.add("hbm:tile.lamp_uv_off");
		ignoreMappings.add("hbm:tile.lamp_uv_on");
		ignoreMappings.add("hbm:tile.ams_base");
		ignoreMappings.add("hbm:tile.ams_emitter");
		ignoreMappings.add("hbm:tile.ams_limiter");
		ignoreMappings.add("hbm:tile.dummy_block_ams_limiter");
		ignoreMappings.add("hbm:tile.dummy_port_ams_limiter");
		ignoreMappings.add("hbm:tile.dummy_block_ams_emitter");
		ignoreMappings.add("hbm:tile.dummy_port_ams_emitter");
		ignoreMappings.add("hbm:tile.dummy_block_ams_base");
		ignoreMappings.add("hbm:tile.dummy_port_ams_base");
		ignoreMappings.add("hbm:tile.machine_selenium");
		ignoreMappings.add("hbm:tile.fwatz_conductor");
		ignoreMappings.add("hbm:tile.fwatz_cooler");
		ignoreMappings.add("hbm:tile.fwatz_tank");
		ignoreMappings.add("hbm:tile.fwatz_scaffold");
		ignoreMappings.add("hbm:tile.fwatz_hatch");
		ignoreMappings.add("hbm:tile.fwatz_computer");
		ignoreMappings.add("hbm:tile.fwatz_core");
		ignoreMappings.add("hbm:tile.fwatz_plasma");
		ignoreMappings.add("hbm:tile.ore_meteor_uranium");
		ignoreMappings.add("hbm:tile.ore_meteor_thorium");
		ignoreMappings.add("hbm:tile.ore_meteor_titanium");
		ignoreMappings.add("hbm:tile.ore_meteor_sulfur");
		ignoreMappings.add("hbm:tile.ore_meteor_copper");
		ignoreMappings.add("hbm:tile.ore_meteor_tungsten");
		ignoreMappings.add("hbm:tile.ore_meteor_aluminium");
		ignoreMappings.add("hbm:tile.ore_meteor_lead");
		ignoreMappings.add("hbm:tile.ore_meteor_lithium");
		ignoreMappings.add("hbm:tile.ore_meteor_starmetal");
		ignoreMappings.add("hbm:tile.machine_generator");
		ignoreMappings.add("hbm:item.v1");
		ignoreMappings.add("hbm:item.arc_electrode_desh");
		ignoreMappings.add("hbm:tile.sand_gold");
		ignoreMappings.add("hbm:tile.sand_gold198");
		ignoreMappings.add("hbm:tile.ore_weidanium");
		ignoreMappings.add("hbm:tile.ore_reiium");
		ignoreMappings.add("hbm:tile.ore_unobtainium");
		ignoreMappings.add("hbm:tile.ore_daffergon");
		ignoreMappings.add("hbm:tile.ore_verticium");
		ignoreMappings.add("hbm:item.warhead_mirvlet");
		ignoreMappings.add("hbm:item.generator_front");
		ignoreMappings.add("hbm:tile.rbmk_heatex");
		ignoreMappings.add("hbm:tile.machine_boiler_on");
		ignoreMappings.add("hbm:tile.machine_boiler_electric_off");
		ignoreMappings.add("hbm:tile.machine_boiler_electric_on");
		ignoreMappings.add("hbm:tile.watz_control");
		ignoreMappings.add("hbm:item.circuit_raw");
		ignoreMappings.add("hbm:item.circuit_aluminium");
		ignoreMappings.add("hbm:item.circuit_copper");
		ignoreMappings.add("hbm:item.circuit_red_copper");
		ignoreMappings.add("hbm:item.circuit_gold");
		ignoreMappings.add("hbm:item.circuit_schrabidium");
		ignoreMappings.add("hbm:item.circuit_bismuth_raw");
		ignoreMappings.add("hbm:item.circuit_bismuth");
		ignoreMappings.add("hbm:item.circuit_arsenic_raw");
		ignoreMappings.add("hbm:item.circuit_arsenic");
		ignoreMappings.add("hbm:item.circuit_tantalium_raw");
		ignoreMappings.add("hbm:item.circuit_tantalium");
		ignoreMappings.add("hbm:item.circuit_targeting_tier1");
		ignoreMappings.add("hbm:item.circuit_targeting_tier2");
		ignoreMappings.add("hbm:item.circuit_targeting_tier3");
		ignoreMappings.add("hbm:item.circuit_targeting_tier4");
		ignoreMappings.add("hbm:item.circuit_targeting_tier5");
		ignoreMappings.add("hbm:item.circuit_targeting_tier6");
		ignoreMappings.add("hbm:tile.fluid_duct");
		ignoreMappings.add("hbm:tile.fluid_duct_solid");
		ignoreMappings.add("hbm:item.void_anim");
		ignoreMappings.add("hbm:item.pellet_mercury");
		ignoreMappings.add("hbm:item.pellet_meteorite");
		ignoreMappings.add("hbm:item.d_smoke1");
		ignoreMappings.add("hbm:item.d_smoke2");
		ignoreMappings.add("hbm:item.d_smoke3");
		ignoreMappings.add("hbm:item.d_smoke4");
		ignoreMappings.add("hbm:item.d_smoke5");
		ignoreMappings.add("hbm:item.d_smoke6");
		ignoreMappings.add("hbm:item.d_smoke7");
		ignoreMappings.add("hbm:item.d_smoke8");
		ignoreMappings.add("hbm:item.smoke1");
		ignoreMappings.add("hbm:item.smoke2");
		ignoreMappings.add("hbm:item.smoke3");
		ignoreMappings.add("hbm:item.smoke4");
		ignoreMappings.add("hbm:item.smoke5");
		ignoreMappings.add("hbm:item.smoke6");
		ignoreMappings.add("hbm:item.smoke7");
		ignoreMappings.add("hbm:item.smoke8");
		ignoreMappings.add("hbm:item.battery_su");
		ignoreMappings.add("hbm:item.battery_su_l");
		ignoreMappings.add("hbm:item.redstone_depleted");
		ignoreMappings.add("hbm:item.euphemium_stopper");
		ignoreMappings.add("hbm:item.energy_ball");
		ignoreMappings.add("hbm:item.discharge");
		ignoreMappings.add("hbm:item.empblast");
		ignoreMappings.add("hbm:tile.crystal_power");
		ignoreMappings.add("hbm:tile.crystal_energy");
		ignoreMappings.add("hbm:tile.crystal_robust");
		ignoreMappings.add("hbm:tile.crystal_trixite");
		ignoreMappings.add("hbm:tile.hazmat");
		ignoreMappings.add("hbm:item.pellet_coal");
		ignoreMappings.add("hbm:item.test_helmet");
		ignoreMappings.add("hbm:item.test_chestplate");
		ignoreMappings.add("hbm:item.test_leggings");
		ignoreMappings.add("hbm:item.test_boots");
		ignoreMappings.add("hbm:item.cape_test");
		ignoreMappings.add("hbm:item.spill1");
		ignoreMappings.add("hbm:item.spill2");
		ignoreMappings.add("hbm:item.spill3");
		ignoreMappings.add("hbm:item.spill4");
		ignoreMappings.add("hbm:item.spill5");
		ignoreMappings.add("hbm:item.spill6");
		ignoreMappings.add("hbm:item.spill7");
		ignoreMappings.add("hbm:item.spill8");
		ignoreMappings.add("hbm:item.gas1");
		ignoreMappings.add("hbm:item.gas2");
		ignoreMappings.add("hbm:item.gas3");
		ignoreMappings.add("hbm:item.gas4");
		ignoreMappings.add("hbm:item.gas5");
		ignoreMappings.add("hbm:item.gas6");
		ignoreMappings.add("hbm:item.gas7");
		ignoreMappings.add("hbm:item.gas8");
		ignoreMappings.add("hbm:tile.brick_forgotten");
		ignoreMappings.add("hbm:tile.watz_conductor");
		ignoreMappings.add("hbm:item.flame_1");
		ignoreMappings.add("hbm:item.flame_2");
		ignoreMappings.add("hbm:item.flame_3");
		ignoreMappings.add("hbm:item.flame_3");
		ignoreMappings.add("hbm:item.flame_4");
		ignoreMappings.add("hbm:item.flame_5");
		ignoreMappings.add("hbm:item.flame_6");
		ignoreMappings.add("hbm:item.flame_7");
		ignoreMappings.add("hbm:item.flame_8");
		ignoreMappings.add("hbm:item.flame_9");
		ignoreMappings.add("hbm:item.flame_10");
		ignoreMappings.add("hbm:tile.dummy_block_uf6");
		ignoreMappings.add("hbm:tile.dummy_block_puf6");
		ignoreMappings.add("hbm:item.wire_aluminium");
		ignoreMappings.add("hbm:item.wire_copper");
		ignoreMappings.add("hbm:item.wire_red_copper");
		ignoreMappings.add("hbm:item.wire_tungsten");
		ignoreMappings.add("hbm:item.wire_gold");
		ignoreMappings.add("hbm:item.wire_schrabidium");
		ignoreMappings.add("hbm:item.wire_advanced_alloy");
		ignoreMappings.add("hbm:item.wire_magnetized_tungsten");
		ignoreMappings.add("hbm:item.nugget_weidanium");
		ignoreMappings.add("hbm:item.nugget_reiium");
		ignoreMappings.add("hbm:item.nugget_unobtainium");
		ignoreMappings.add("hbm:item.nugget_daffergon");
		ignoreMappings.add("hbm:item.nugget_verticium");
		ignoreMappings.add("hbm:item.ingot_weidanium");
		ignoreMappings.add("hbm:item.ingot_reiium");
		ignoreMappings.add("hbm:item.ingot_unobtainium");
		ignoreMappings.add("hbm:item.ingot_daffergon");
		ignoreMappings.add("hbm:item.ingot_verticium");
		ignoreMappings.add("hbm:item.powder_weidanium");
		ignoreMappings.add("hbm:item.powder_reiium");
		ignoreMappings.add("hbm:item.powder_unobtainium");
		ignoreMappings.add("hbm:item.powder_daffergon");
		ignoreMappings.add("hbm:item.powder_verticium");
		ignoreMappings.add("hbm:tile.ore_random");
		ignoreMappings.add("hbm:item.crate_caller");
		ignoreMappings.add("hbm:item.pellet_rtg_berkelium");
		ignoreMappings.add("hbm:item.folly_shell");
		ignoreMappings.add("hbm:item.folly_bullet");
		ignoreMappings.add("hbm:item.folly_bullet_nuclear");
		ignoreMappings.add("hbm:item.folly_bullet_du");
		ignoreMappings.add("hbm:item.ammo_folly");
		ignoreMappings.add("hbm:item.ammo_folly_nuclear");
		ignoreMappings.add("hbm:item.ammo_folly_du");
		ignoreMappings.add("hbm:item.clip_revolver_iron");
		ignoreMappings.add("hbm:item.clip_revolver");
		ignoreMappings.add("hbm:item.clip_revolver_gold");
		ignoreMappings.add("hbm:item.clip_revolver_lead");
		ignoreMappings.add("hbm:item.clip_revolver_schrabidium");
		ignoreMappings.add("hbm:item.clip_revolver_cursed");
		ignoreMappings.add("hbm:item.clip_revolver_nightmare");
		ignoreMappings.add("hbm:item.clip_revolver_nightmare2");
		ignoreMappings.add("hbm:item.clip_revolver_pip");
		ignoreMappings.add("hbm:item.clip_revolver_nopip");
		ignoreMappings.add("hbm:item.clip_rpg");
		ignoreMappings.add("hbm:item.clip_stinger");
		ignoreMappings.add("hbm:item.clip_fatman");
		ignoreMappings.add("hbm:item.clip_mirv");
		ignoreMappings.add("hbm:item.clip_bf");
		ignoreMappings.add("hbm:item.clip_mp40");
		ignoreMappings.add("hbm:item.clip_uzi");
		ignoreMappings.add("hbm:item.clip_uboinik");
		ignoreMappings.add("hbm:item.clip_lever_action");
		ignoreMappings.add("hbm:item.clip_bolt_action");
		ignoreMappings.add("hbm:item.clip_xvl1456");
		ignoreMappings.add("hbm:item.clip_osipr");
		ignoreMappings.add("hbm:item.clip_immolator");
		ignoreMappings.add("hbm:item.clip_cryolator");
		ignoreMappings.add("hbm:item.clip_mp");
		ignoreMappings.add("hbm:item.clip_emp");
		ignoreMappings.add("hbm:item.clip_jack");
		ignoreMappings.add("hbm:item.clip_spark");
		ignoreMappings.add("hbm:item.clip_hp");
		ignoreMappings.add("hbm:item.clip_euthanasia");
		ignoreMappings.add("hbm:item.clip_defabricator");
		ignoreMappings.add("hbm:item.ammo_folly_du");
		ignoreMappings.add("hbm:tile.#null");
		ignoreMappings.add("hbm:tile.#void");
		ignoreMappings.add("hbm:tile.#ngtv");
		ignoreMappings.add("hbm:item.gun_rpg");
		ignoreMappings.add("hbm:item.gun_karl");
		ignoreMappings.add("hbm:item.gun_hk69");
		ignoreMappings.add("hbm:item.gun_skystinger");
		ignoreMappings.add("hbm:item.gun_revolver");
		ignoreMappings.add("hbm:item.gun_revolver_saturnite");
		ignoreMappings.add("hbm:item.gun_revolver_gold");
		ignoreMappings.add("hbm:item.gun_revolver_schrabidium");
		ignoreMappings.add("hbm:item.gun_revolver_cursed");
		ignoreMappings.add("hbm:item.gun_revolver_nightmare");
		ignoreMappings.add("hbm:item.gun_revolver_nightmare2");
		ignoreMappings.add("hbm:item.gun_revolver_pip");
		ignoreMappings.add("hbm:item.gun_revolver_nopip");
		ignoreMappings.add("hbm:item.gun_revolver_blackjack");
		ignoreMappings.add("hbm:item.gun_revolver_silver");
		ignoreMappings.add("hbm:item.gun_revolver_red");
		ignoreMappings.add("hbm:item.gun_bio_revolver");
		ignoreMappings.add("hbm:item.gun_deagle");
		ignoreMappings.add("hbm:item.gun_flechette");
		ignoreMappings.add("hbm:item.gun_ar15");
		ignoreMappings.add("hbm:item.gun_calamity");
		ignoreMappings.add("hbm:item.gun_lacunae");
		ignoreMappings.add("hbm:item.gun_proto");
		ignoreMappings.add("hbm:item.gun_mirv");
		ignoreMappings.add("hbm:item.gun_bf");
		ignoreMappings.add("hbm:item.gun_mp40");
		ignoreMappings.add("hbm:item.gun_thompson");
		ignoreMappings.add("hbm:item.gun_uzi_silencer");
		ignoreMappings.add("hbm:item.gun_uzi_saturnite");
		ignoreMappings.add("hbm:item.gun_uzi_saturnite_silencer");
		ignoreMappings.add("hbm:item.gun_uboinik");
		ignoreMappings.add("hbm:item.gun_remington");
		ignoreMappings.add("hbm:item.gun_supershotgun");
		ignoreMappings.add("hbm:item.gun_benelli");
		ignoreMappings.add("hbm:item.gun_ks23");
		ignoreMappings.add("hbm:item.gun_sauer");
		ignoreMappings.add("hbm:item.gun_lever_action");
		ignoreMappings.add("hbm:item.gun_lever_action_dark");
		ignoreMappings.add("hbm:item.gun_lever_action_sonata");
		ignoreMappings.add("hbm:item.gun_bolt_action");
		ignoreMappings.add("hbm:item.gun_bolt_action_green");
		ignoreMappings.add("hbm:item.gun_bolt_action_saturnite");
		ignoreMappings.add("hbm:item.gun_mymy");
		ignoreMappings.add("hbm:item.gun_b93");
		ignoreMappings.add("hbm:item.gun_xvl1456");
		ignoreMappings.add("hbm:item.gun_xvl1456_ammo");
		ignoreMappings.add("hbm:item.gun_osipr");
		ignoreMappings.add("hbm:item.gun_osipr_ammo");
		ignoreMappings.add("hbm:item.gun_osipr_ammo2");
		ignoreMappings.add("hbm:item.gun_immolator");
		ignoreMappings.add("hbm:item.gun_immolator_ammo");
		ignoreMappings.add("hbm:item.gun_cryolator");
		ignoreMappings.add("hbm:item.gun_mp");
		ignoreMappings.add("hbm:item.gun_bolter_digamma");
		ignoreMappings.add("hbm:item.gun_zomg");
		ignoreMappings.add("hbm:item.gun_super_shotgun");
		ignoreMappings.add("hbm:item.gun_moist_nugget");
		ignoreMappings.add("hbm:item.gun_revolver_inverted");
		ignoreMappings.add("hbm:item.gun_emp");
		ignoreMappings.add("hbm:item.gun_emp_ammo");
		ignoreMappings.add("hbm:item.gun_jack");
		ignoreMappings.add("hbm:item.gun_jack_ammo");
		ignoreMappings.add("hbm:item.gun_spark");
		ignoreMappings.add("hbm:item.gun_spark_ammo");
		ignoreMappings.add("hbm:item.gun_hp");
		ignoreMappings.add("hbm:item.gun_hp_ammo");
		ignoreMappings.add("hbm:item.gun_euthanasia");
		ignoreMappings.add("hbm:item.gun_euthanasia_ammo");
		ignoreMappings.add("hbm:item.gun_defabricator");
		ignoreMappings.add("hbm:item.gun_defabricator_ammo");
		ignoreMappings.add("hbm:item.gun_vortex");
		ignoreMappings.add("hbm:item.gun_waluigi");
		ignoreMappings.add("hbm:item.gun_darter");
		ignoreMappings.add("hbm:item.gun_glass_cannon");
		ignoreMappings.add("hbm:item.gun_lunatic_marksman");
		ignoreMappings.add("hbm:item.gun_uac_pistol");
		ignoreMappings.add("hbm:item.ammo_misc");
		ignoreMappings.add("hbm:item.ammo_12gauge");
		ignoreMappings.add("hbm:item.ammo_20gauge");
		ignoreMappings.add("hbm:item.ammo_4gauge");
		ignoreMappings.add("hbm:item.ammo_357");
		ignoreMappings.add("hbm:item.ammo_44");
		ignoreMappings.add("hbm:item.ammo_5mm");
		ignoreMappings.add("hbm:item.ammo_9mm");
		ignoreMappings.add("hbm:item.ammo_45");
		ignoreMappings.add("hbm:item.ammo_556");
		ignoreMappings.add("hbm:item.ammo_762");
		ignoreMappings.add("hbm:item.ammo_22lr");
		ignoreMappings.add("hbm:item.ammo_50ae");
		ignoreMappings.add("hbm:item.ammo_50bmg");
		ignoreMappings.add("hbm:item.ammo_75bolt");
		ignoreMappings.add("hbm:item.ammo_rocket");
		ignoreMappings.add("hbm:item.ammo_grenade");
		ignoreMappings.add("hbm:item.ammo_shell");
		ignoreMappings.add("hbm:item.ammo_nuke");
		ignoreMappings.add("hbm:item.ammo_fuel");
		ignoreMappings.add("hbm:item.ammo_fireext");
		ignoreMappings.add("hbm:item.ammo_dart");
		ignoreMappings.add("hbm:item.ammo_stinger_rocket");
		ignoreMappings.add("hbm:item.ammo_luna_sniper");
		ignoreMappings.add("hbm:item.ammo_coilgun");
		ignoreMappings.add("hbm:item.ammo_cell");
		ignoreMappings.add("hbm:item.b_smoke1");
		ignoreMappings.add("hbm:item.b_smoke2");
		ignoreMappings.add("hbm:item.b_smoke3");
		ignoreMappings.add("hbm:item.b_smoke4");
		ignoreMappings.add("hbm:item.b_smoke5");
		ignoreMappings.add("hbm:item.b_smoke6");
		ignoreMappings.add("hbm:item.b_smoke7");
		ignoreMappings.add("hbm:item.b_smoke8");
		ignoreMappings.add("hbm:item.ln2_1");
		ignoreMappings.add("hbm:item.ln2_2");
		ignoreMappings.add("hbm:item.ln2_3");
		ignoreMappings.add("hbm:item.ln2_4");
		ignoreMappings.add("hbm:item.ln2_5");
		ignoreMappings.add("hbm:item.ln2_6");
		ignoreMappings.add("hbm:item.ln2_7");
		ignoreMappings.add("hbm:item.ln2_8");
		ignoreMappings.add("hbm:item.ln2_9");
		ignoreMappings.add("hbm:item.ln2_10");
		ignoreMappings.add("hbm:item.casing_357");
		ignoreMappings.add("hbm:item.casing_44");
		ignoreMappings.add("hbm:item.casing_9");
		ignoreMappings.add("hbm:item.casing_50");
		ignoreMappings.add("hbm:item.casing_buckshot");
		ignoreMappings.add("hbm:item.assembly_iron");
		ignoreMappings.add("hbm:item.assembly_steel");
		ignoreMappings.add("hbm:item.assembly_lead");
		ignoreMappings.add("hbm:item.assembly_gold");
		ignoreMappings.add("hbm:item.assembly_schrabidium");
		ignoreMappings.add("hbm:item.assembly_nightmare");
		ignoreMappings.add("hbm:item.assembly_desh");
		ignoreMappings.add("hbm:item.assembly_nopip");
		ignoreMappings.add("hbm:item.assembly_smg");
		ignoreMappings.add("hbm:item.assembly_556");
		ignoreMappings.add("hbm:item.assembly_762");
		ignoreMappings.add("hbm:item.assembly_45");
		ignoreMappings.add("hbm:item.assembly_uzi");
		ignoreMappings.add("hbm:item.assembly_actionexpress");
		ignoreMappings.add("hbm:item.assembly_calamity");
		ignoreMappings.add("hbm:item.assembly_lacunae");
		ignoreMappings.add("hbm:item.assembly_luna");
		ignoreMappings.add("hbm:item.pellet_chlorophyte");
		ignoreMappings.add("hbm:item.pellet_canister");
		ignoreMappings.add("hbm:item.pellet_claws");
		ignoreMappings.add("hbm:item.pellet_flechette");
		ignoreMappings.add("hbm:item.bobmazon_materials");
		ignoreMappings.add("hbm:item.bobmazon_machines");
		ignoreMappings.add("hbm:item.bobmazon_weapons");
		ignoreMappings.add("hbm:item.bobmazon_tools");
		ignoreMappings.add("hbm:item.missile_carrier");
		ignoreMappings.add("hbm:item.magnet_circular");
		ignoreMappings.add("hbm:item.mechanism_revolver_1");
		ignoreMappings.add("hbm:item.mechanism_revolver_2");
		ignoreMappings.add("hbm:item.mechanism_rifle_1");
		ignoreMappings.add("hbm:item.mechanism_rifle_2");
		ignoreMappings.add("hbm:item.mechanism_launcher_1");
		ignoreMappings.add("hbm:item.mechanism_launcher_2");
		ignoreMappings.add("hbm:item.mechanism_special");
		ignoreMappings.add("hbm:tile.transission_hatch");
		ignoreMappings.add("hbm:tile.machine_nuke_furnace_off");
		ignoreMappings.add("hbm:tile.machine_nuke_furnace_on");
		ignoreMappings.add("hbm:item.singularity_micro");
		ignoreMappings.add("hbm:item.gun_cryocannon");
		ignoreMappings.add("hbm:item.gun_cryolator_ammo");
		ignoreMappings.add("hbm:item.canteen_fab");
		ignoreMappings.add("hbm:item.fabsols_vodka");
		ignoreMappings.add("hbm:item.test_nuke_igniter");
		ignoreMappings.add("hbm:item.test_nuke_propellant");
		ignoreMappings.add("hbm:item.test_nuke_tier1_shielding");
		ignoreMappings.add("hbm:item.test_nuke_tier2_shielding");
		ignoreMappings.add("hbm:item.test_nuke_tier1_bullet");
		ignoreMappings.add("hbm:item.test_nuke_tier2_bullet");
		ignoreMappings.add("hbm:item.test_nuke_tier1_target");
		ignoreMappings.add("hbm:item.test_nuke_tier2_target");
		ignoreMappings.add("hbm:tile.hadron_cooler");
		ignoreMappings.add("hbm:tile.machine_transformer_20");
		ignoreMappings.add("hbm:tile.machine_transformer_dnt_20");
		ignoreMappings.add("hbm:item.levitation_unit");
		ignoreMappings.add("hbm:item.letter");
		ignoreMappings.add("hbm:item.chopper_head");
		ignoreMappings.add("hbm:item.chopper_gun");
		ignoreMappings.add("hbm:item.chopper_torso");
		ignoreMappings.add("hbm:item.chopper_tail");
		ignoreMappings.add("hbm:item.chopper_wing");
		ignoreMappings.add("hbm:item.chopper_blades");
		ignoreMappings.add("hbm:item.component_emitter");
		ignoreMappings.add("hbm:item.component_limiter");
		ignoreMappings.add("hbm:item.bottle2_korl_special");
		ignoreMappings.add("hbm:item.bottle2_fritz_special");
		ignoreMappings.add("hbm:item.journal_pip");
		ignoreMappings.add("hbm:item.journal_bj");
		ignoreMappings.add("hbm:item.journal_silver");
		ignoreMappings.add("hbm:tile.machine_arc_furnace_off");
		ignoreMappings.add("hbm:tile.machine_arc_furnace_on");
		ignoreMappings.add("hbm:item.heavy_component");
		ignoreMappings.add("hbm:item.mp_w_20");
		ignoreMappings.add("hbm:item.mp_f_20");
		ignoreMappings.add("hbm:item.mp_thruster_10_kerosene_tec");
		ignoreMappings.add("hbm:item.mp_thruster_15_kerosene_tec");
		ignoreMappings.add("hbm:item.t45_kit");
		ignoreMappings.add("hbm:item.fusion_core_infinite");
		ignoreMappings.add("hbm:item.fluid_identifier");
		ignoreMappings.add("hbm:tile.sand_boron");
		ignoreMappings.add("hbm:tile.sand_lead");
		ignoreMappings.add("hbm:tile.sand_uranium");
		ignoreMappings.add("hbm:tile.sand_polonium");
		ignoreMappings.add("hbm:tile.sand_quartz");
		ignoreMappings.add("hbm:tile.hadron_power_10m");
		ignoreMappings.add("hbm:tile.hadron_power_100m");
		ignoreMappings.add("hbm:tile.hadron_power_1g");
		ignoreMappings.add("hbm:tile.hadron_power_10g");
		ignoreMappings.add("hbm:item.bob_metalworks");
		ignoreMappings.add("hbm:item.bob_assembly");
		ignoreMappings.add("hbm:item.bob_chemistry");
		ignoreMappings.add("hbm:item.bob_oil");
		ignoreMappings.add("hbm:item.bob_nuclear");
		ignoreMappings.add("hbm:item.multitool_hit");
		ignoreMappings.add("hbm:item.multitool_dig");
		ignoreMappings.add("hbm:item.multitool_silk");
		ignoreMappings.add("hbm:item.multitool_ext");
		ignoreMappings.add("hbm:item.multitool_miner");
		ignoreMappings.add("hbm:item.multitool_beam");
		ignoreMappings.add("hbm:item.multitool_sky");
		ignoreMappings.add("hbm:item.multitool_mega");
		ignoreMappings.add("hbm:item.multitool_joule");
		ignoreMappings.add("hbm:item.multitool_decon");
		ignoreMappings.add("hbm:tile.struct_iter_core");
		ignoreMappings.add("hbm:tile.struct_plasma_core");
		ignoreMappings.add("hbm:tile.machine_amgen");
		ignoreMappings.add("hbm:tile.machine_geo");
		ignoreMappings.add("hbm:tile.ore_coal_oil");
		ignoreMappings.add("hbm:tile.ore_coal_oil_burning");
		ignoreMappings.add("hbm:tile.block_weidanium");
		ignoreMappings.add("hbm:tile.block_reiium");
		ignoreMappings.add("hbm:tile.block_unobtainium");
		ignoreMappings.add("hbm:tile.block_daffergon");
		ignoreMappings.add("hbm:tile.block_verticium");
		ignoreMappings.add("hbm:tile.machine_schrabidium_transmutator");
		ignoreMappings.add("hbm:tile.fusion_conductor");
		ignoreMappings.add("hbm:tile.fusion_center");
		ignoreMappings.add("hbm:tile.fusion_motor");
		ignoreMappings.add("hbm:tile.machine_spp_bottom");
		ignoreMappings.add("hbm:tile.machine_spp_top");
		ignoreMappings.add("hbm:tile.sat_mapper");
		ignoreMappings.add("hbm:tile.sat_radar");
		ignoreMappings.add("hbm:tile.sat_scanner");
		ignoreMappings.add("hbm:tile.sat_laser");
		ignoreMappings.add("hbm:tile.sat_foeq");
		ignoreMappings.add("hbm:tile.sat_resonator");
		ignoreMappings.add("hbm:item.sliding_blast_door_skin");
		ignoreMappings.add("hbm:tile.dummy_block_vault");
		ignoreMappings.add("hbm:item.toothpicks");
		ignoreMappings.add("hbm:item.ams_focus_blank");
		ignoreMappings.add("hbm:item.ams_focus_limiter");
		ignoreMappings.add("hbm:item.ams_focus_booster");
		ignoreMappings.add("hbm:item.ams_muzzle");
		ignoreMappings.add("hbm:tile.machine_transformer_dnt");
		ignoreMappings.add("hbm:tile.hadron_plating");
		ignoreMappings.add("hbm:tile.hadron_plating_blue");
		ignoreMappings.add("hbm:tile.hadron_plating_black");
		ignoreMappings.add("hbm:tile.hadron_plating_yellow");
		ignoreMappings.add("hbm:tile.hadron_plating_striped");
		ignoreMappings.add("hbm:tile.hadron_plating_voltz");
		ignoreMappings.add("hbm:tile.hadron_plating_glass");
		ignoreMappings.add("hbm:tile.hadron_power");
		ignoreMappings.add("hbm:tile.hadron_diode");
		ignoreMappings.add("hbm:tile.hadron_analysis");
		ignoreMappings.add("hbm:tile.hadron_analysis_glass");
		ignoreMappings.add("hbm:tile.hadron_access");
		ignoreMappings.add("hbm:tile.hadron_core");
		ignoreMappings.add("hbm:tile.machine_assembler");
		ignoreMappings.add("hbm:tile.machine_assemfac");
		ignoreMappings.add("hbm:tile.machine_chemplant");
		ignoreMappings.add("hbm:tile.machine_chemfac");
		ignoreMappings.add("hbm:item.assembly_template");
		ignoreMappings.add("hbm:item.chemistry_template");
		ignoreMappings.add("hbm:item.chemistry_icon");
		ignoreMappings.add("hbm:item.particle_aproton");
		ignoreMappings.add("hbm:item.particle_aelectron");
		ignoreMappings.add("hbm:tile.test_core");
		ignoreMappings.add("hbm:tile.test_charge");
		ignoreMappings.add("hbm:item.t45_helmet");
		ignoreMappings.add("hbm:item.t45_plate");
		ignoreMappings.add("hbm:item.t45_legs");
		ignoreMappings.add("hbm:item.t45_boots");
		ignoreMappings.add("hbm:item.tritium_deuterium_cake");
		ignoreMappings.add("hbm:item.redcoil_capacitor");
		ignoreMappings.add("hbm:item.euphemium_capacitor");
		ignoreMappings.add("hbm:item.toolbox_legacy");
		ignoreMappings.add("hbm:item.crucible_template");
		ignoreMappings.add("hbm:tile.absorber");
		ignoreMappings.add("hbm:tile.absorber_red");
		ignoreMappings.add("hbm:tile.absorber_green");
		ignoreMappings.add("hbm:tile.absorber_pink");
		ignoreMappings.add("hbm:item.grenade_generic");
		ignoreMappings.add("hbm:item.grenade_strong");
		ignoreMappings.add("hbm:item.grenade_frag");
		ignoreMappings.add("hbm:item.grenade_fire");
		ignoreMappings.add("hbm:item.grenade_shrapnel");
		ignoreMappings.add("hbm:item.grenade_cluster");
		ignoreMappings.add("hbm:item.grenade_flare");
		ignoreMappings.add("hbm:item.grenade_electric");
		ignoreMappings.add("hbm:item.grenade_poison");
		ignoreMappings.add("hbm:item.grenade_gas");
		ignoreMappings.add("hbm:item.grenade_cloud");
		ignoreMappings.add("hbm:item.grenade_pink_cloud");
		ignoreMappings.add("hbm:item.grenade_smart");
		ignoreMappings.add("hbm:item.grenade_mirv");
		ignoreMappings.add("hbm:item.grenade_breach");
		ignoreMappings.add("hbm:item.grenade_burst");
		ignoreMappings.add("hbm:item.grenade_pulse");
		ignoreMappings.add("hbm:item.grenade_plasma");
		ignoreMappings.add("hbm:item.grenade_tau");
		ignoreMappings.add("hbm:item.grenade_schrabidium");
		ignoreMappings.add("hbm:item.grenade_nuke");
		ignoreMappings.add("hbm:item.grenade_lemon");
		ignoreMappings.add("hbm:item.grenade_gascan");
		ignoreMappings.add("hbm:item.grenade_kyiv");
		ignoreMappings.add("hbm:item.grenade_mk2");
		ignoreMappings.add("hbm:item.grenade_aschrab");
		ignoreMappings.add("hbm:item.grenade_nuclear");
		ignoreMappings.add("hbm:item.grenade_zomg");
		ignoreMappings.add("hbm:item.grenade_black_hole");
		ignoreMappings.add("hbm:item.grenade_if_generic");
		ignoreMappings.add("hbm:item.grenade_if_he");
		ignoreMappings.add("hbm:item.grenade_if_bouncy");
		ignoreMappings.add("hbm:item.grenade_if_sticky");
		ignoreMappings.add("hbm:item.grenade_if_impact");
		ignoreMappings.add("hbm:item.grenade_if_incendiary");
		ignoreMappings.add("hbm:item.grenade_if_toxic");
		ignoreMappings.add("hbm:item.grenade_if_concussion");
		ignoreMappings.add("hbm:item.grenade_if_brimstone");
		ignoreMappings.add("hbm:item.grenade_if_mystery");
		ignoreMappings.add("hbm:item.grenade_if_spark");
		ignoreMappings.add("hbm:item.grenade_if_hopwire");
		ignoreMappings.add("hbm:item.grenade_if_null");
		ignoreMappings.add("hbm:item.grenade_kit");
		ignoreMappings.add("hbm:item.nuclear_waste_pearl");
		ignoreMappings.add("hbm:tile.plasma");
		ignoreMappings.add("hbm:tile.cheater_virus");
		ignoreMappings.add("hbm:tile.cheater_virus_seed");
		ignoreMappings.add("hbm:tile.iter");
		ignoreMappings.add("hbm:tile.plasma_heater");
		ignoreMappings.add("hbm:item.battery_generic");
		ignoreMappings.add("hbm:item.battery_advanced");
		ignoreMappings.add("hbm:item.battery_lithium");
		ignoreMappings.add("hbm:item.battery_schrabidium");
		ignoreMappings.add("hbm:item.battery_red_cell");
		ignoreMappings.add("hbm:item.battery_red_cell_6");
		ignoreMappings.add("hbm:item.battery_red_cell_24");
		ignoreMappings.add("hbm:item.battery_advanced_cell");
		ignoreMappings.add("hbm:item.battery_advanced_cell_4");
		ignoreMappings.add("hbm:item.battery_advanced_cell_12");
		ignoreMappings.add("hbm:item.battery_lithium_cell");
		ignoreMappings.add("hbm:item.battery_lithium_cell_3");
		ignoreMappings.add("hbm:item.battery_lithium_cell_6");
		ignoreMappings.add("hbm:item.battery_schrabidium_cell");
		ignoreMappings.add("hbm:item.battery_schrabidium_cell_2");
		ignoreMappings.add("hbm:item.battery_schrabidium_cell_4");
		ignoreMappings.add("hbm:item.battery_spark_cell_6");
		ignoreMappings.add("hbm:item.battery_spark_cell_25");
		ignoreMappings.add("hbm:item.battery_spark_cell_100");
		ignoreMappings.add("hbm:item.battery_spark_cell_1000");
		ignoreMappings.add("hbm:item.battery_spark_cell_2500");
		ignoreMappings.add("hbm:item.battery_spark_cell_10000");
		ignoreMappings.add("hbm:item.battery_spark_cell_power");
		ignoreMappings.add("hbm:item.battery_sc_uranium");
		ignoreMappings.add("hbm:item.battery_sc_technetium");
		ignoreMappings.add("hbm:item.battery_sc_plutonium");
		ignoreMappings.add("hbm:item.battery_sc_polonium");
		ignoreMappings.add("hbm:item.battery_sc_gold");
		ignoreMappings.add("hbm:item.battery_sc_lead");
		ignoreMappings.add("hbm:item.battery_sc_americium");
		ignoreMappings.add("hbm:item.overfuse");
		ignoreMappings.add("hbm:item.weapon_saw");
		ignoreMappings.add("hbm:item.weapon_bat");
		ignoreMappings.add("hbm:item.weapon_bat_nail");
		ignoreMappings.add("hbm:item.weapon_golf_club");
		ignoreMappings.add("hbm:item.weapon_pipe_rusty");
		ignoreMappings.add("hbm:tile.crate_template");
		ignoreMappings.add("hbm:tile.barrel_iron");
		ignoreMappings.add("hbm:tile.factory_titanium_hull");
		ignoreMappings.add("hbm:tile.factory_advanced_hull");
		ignoreMappings.add("hbm:tile.vacuum");
		ignoreMappings.add("hbm:tile.ladder_iron");
		ignoreMappings.add("hbm:tile.ladder_aluminium");
		ignoreMappings.add("hbm:tile.ladder_lead");
		ignoreMappings.add("hbm:tile.ladder_cobalt");
		ignoreMappings.add("hbm:tile.ladder_tungsten");
		ignoreMappings.add("hbm:tile.geysir_water");
		ignoreMappings.add("hbm:tile.geysir_vapor");
		ignoreMappings.add("hbm:item.ingot_advanced_alloy");
		ignoreMappings.add("hbm:item.powder_advanced_alloy");
		ignoreMappings.add("hbm:item.plate_advanced_alloy");
		ignoreMappings.add("hbm:tile.block_advanced_alloy");
		ignoreMappings.add("hbm:item.coil_advanced_alloy");
		ignoreMappings.add("hbm:item.coil_advanced_torus");
		ignoreMappings.add("hbm:item.blades_advanced_alloy");
		ignoreMappings.add("hbm:tile.machine_minirtg");
		ignoreMappings.add("hbm:tile.machine_powerrtg");
		ignoreMappings.add("hbm:item.energy_core");
		ignoreMappings.add("hbm:item.drax");
		ignoreMappings.add("hbm:item.drax_mk2");
		ignoreMappings.add("hbm:item.drax_mk3");
		ignoreMappings.add("hbm:item.sat_base");
		ignoreMappings.add("hbm:item.sat_head_mapper");
		ignoreMappings.add("hbm:item.sat_head_scanner");
		ignoreMappings.add("hbm:item.sat_head_radar");
		ignoreMappings.add("hbm:item.sat_head_laser");
		ignoreMappings.add("hbm:item.sat_head_resonator");
		ignoreMappings.add("hbm:item.sat_interface");
		ignoreMappings.add("hbm:item.cape_radiation");
		ignoreMappings.add("hbm:item.cape_gasmask");
		ignoreMappings.add("hbm:item.cape_schrabidium");
		ignoreMappings.add("hbm:item.cape_hidden");
		ignoreMappings.add("hbm:tile.dummy_plate_cargo");
		ignoreMappings.add("hbm:tile.machine_turbine");
		ignoreMappings.add("hbm:tile.machine_fensu");
		ignoreMappings.add("hbm:item.plate_fuel_u233");
		ignoreMappings.add("hbm:item.plate_fuel_u235");
		ignoreMappings.add("hbm:item.plate_fuel_mox");
		ignoreMappings.add("hbm:item.plate_fuel_pu239");
		ignoreMappings.add("hbm:item.plate_fuel_sa326");
		ignoreMappings.add("hbm:item.plate_fuel_ra226be");
		ignoreMappings.add("hbm:item.plate_fuel_pu238be");
		ignoreMappings.add("hbm:item.ore_byproduct");
		ignoreMappings.add("hbm:item.ore_bedrock");
		ignoreMappings.add("hbm:item.ore_centrifuged");
		ignoreMappings.add("hbm:item.ore_cleaned");
		ignoreMappings.add("hbm:item.ore_separated");
		ignoreMappings.add("hbm:item.ore_purified");
		ignoreMappings.add("hbm:item.ore_nitrated");
		ignoreMappings.add("hbm:item.ore_nitrocrystalline");
		ignoreMappings.add("hbm:item.ore_deepcleaned");
		ignoreMappings.add("hbm:item.ore_seared");
		ignoreMappings.add("hbm:item.ore_enriched");
		ignoreMappings.add("hbm:item.waste_plate_u233");
		ignoreMappings.add("hbm:item.waste_plate_u235");
		ignoreMappings.add("hbm:item.waste_plate_mox");
		ignoreMappings.add("hbm:item.waste_plate_pu239");
		ignoreMappings.add("hbm:item.waste_plate_sa326");
		ignoreMappings.add("hbm:item.waste_plate_ra226be");
		ignoreMappings.add("hbm:item.waste_plate_pu238be");
		ignoreMappings.add("hbm:item.singularity_counter_resonant");
		ignoreMappings.add("hbm:item.singularity_super_heated");
		ignoreMappings.add("hbm:item.black_hole");
		ignoreMappings.add("hbm:item.singularity_spark");
		
		/// REMAP ///
		remapItems.put("hbm:item.gadget_explosive8", ModItems.early_explosive_lenses);
		remapItems.put("hbm:item.man_explosive8", ModItems.explosive_lenses);
		remapItems.put("hbm:item.briquette_lignite", ModItems.briquette);
		remapItems.put("hbm:item.antiknock", ModItems.fuel_additive);
		remapItems.put("hbm:item.kit_toolbox_empty", ModItems.toolbox);

		for(MissingMapping mapping : event.get()) {

			// ignore all ammo prefixes because those are from the time we threw out all the ammo items
			if(mapping.name.startsWith("hbm:item.ammo_")) {
				mapping.ignore();
				continue;
			}

			if(ignoreMappings.contains(mapping.name)) {
				mapping.ignore();
				continue;
			}

			if(mapping.type == GameRegistry.Type.ITEM) {
				if(remapItems.get(mapping.name) != null) {
					mapping.remap(remapItems.get(mapping.name));
					continue;
				}
			}
		}
	}
}
