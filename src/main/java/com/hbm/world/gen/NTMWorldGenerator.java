package com.hbm.world.gen;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.StructureConfig;
import com.hbm.main.StructureManager;
import com.hbm.world.gen.component.BunkerComponents.BunkerStart;
import com.hbm.world.gen.component.Component.CrabSpawners;
import com.hbm.world.gen.component.Component.GreenOoze;
import com.hbm.world.gen.component.Component.MeteorBricks;
import com.hbm.world.gen.component.Component.SupplyCrates;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.JigsawPool;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import com.hbm.world.gen.nbt.SpawnCondition.WorldCoordinate;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.event.terraingen.InitMapGenEvent.EventType;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.event.world.WorldEvent;

public class NTMWorldGenerator implements IWorldGenerator {

	boolean regTest = false;

	/** Includes all biomes tagged as ocean or river */
	public static boolean isWaterBiome(BiomeGenBase biome) {
		return BiomeDictionary.isBiomeOfType(biome, Type.WATER);
	}

	/** Includes biomes with little height variation and sparse vegetation, excludes water biomes */
	public static boolean isFlatBiome(BiomeGenBase biome) {
		return biome.heightVariation <= 0.2F && !isWaterBiome(biome) && BiomeDictionary.isBiomeOfType(biome, Type.SPARSE);
	}

	public static boolean isValidExcavatorBiome(BiomeGenBase biome) {
		return !isWaterBiome(biome)
			&& !BiomeDictionary.isBiomeOfType(biome, Type.BEACH)
			&& (BiomeDictionary.isBiomeOfType(biome, Type.SANDY)
			|| BiomeDictionary.isBiomeOfType(biome, Type.SNOWY))
			&& biome.heightVariation <= 0.15F;
	}

	public static boolean isExcavatorSpawnArea(WorldCoordinate coords) {
		int cx = coords.coords.chunkXPos * 16 + 8;
		int cz = coords.coords.chunkZPos * 16 + 8;

		return isValidExcavatorBiome(
			coords.world.getWorldChunkManager().getBiomeGenAt(cx - 32, cz - 32))
			&& isValidExcavatorBiome(
			coords.world.getWorldChunkManager().getBiomeGenAt(cx + 32, cz - 32))
			&& isValidExcavatorBiome(
			coords.world.getWorldChunkManager().getBiomeGenAt(cx - 32, cz + 32))
			&& isValidExcavatorBiome(
			coords.world.getWorldChunkManager().getBiomeGenAt(cx + 32, cz + 32));
	}

	public NTMWorldGenerator() {

		/// SPIRE ///
		NBTStructure.registerStructure(0, new SpawnCondition("spire") {{
			canSpawn = biome -> biome.heightVariation <= 0.05F && !isWaterBiome(biome);
			structure = new JigsawPiece("spire", StructureManager.spire, -1);
			spawnWeight = StructureConfig.spireSpawnWeight;
		}});
		/// ALTAR ///
		NBTStructure.registerStructure(0, new SpawnCondition("altar") {{
			canSpawn = biome -> biome.heightVariation <= 0.05F && !isWaterBiome(biome);
			structure = new JigsawPiece("altar", StructureManager.altar, -1);
			spawnWeight = StructureConfig.altarSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("features") {{
			canSpawn = biome -> !isWaterBiome(biome);
			start = d -> new MapGenNTMFeatures.Start(d.getW(), d.getX(), d.getY(), d.getZ());
			spawnWeight = StructureConfig.featuresSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("bunker") {{
			canSpawn = biome -> !isWaterBiome(biome);
			start = d -> new BunkerStart(d.getW(), d.getX(), d.getY(), d.getZ());
			spawnWeight = StructureConfig.bunkerSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("vertibird") {{
			canSpawn = biome -> !isWaterBiome(biome) && BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("vertibird", StructureManager.vertibird, -3);
			spawnWeight = StructureConfig.vertibirdSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("crashed_vertibird") {{
			canSpawn = biome -> !isWaterBiome(biome) && BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("crashed_vertibird", StructureManager.crashed_vertibird, -10);
			spawnWeight = StructureConfig.vertibirdCrashedSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("beached_patrol") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.BEACH);
			structure = new JigsawPiece("beached_patrol", StructureManager.beached_patrol, -5);
			minHeight = 58;
			maxHeight = 67;
			spawnWeight = StructureConfig.beachedPatrolSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("aircraft_carrier") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN);
			structure = new JigsawPiece("aircraft_carrier", StructureManager.aircraft_carrier, -6);
			maxHeight = 42;
			spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.aircraftCarrierSpawnWeight : 0;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("oil_rig") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN) && biome.rootHeight >= -1.5F;
			structure = new JigsawPiece("oil_rig", StructureManager.oil_rig, -20);
			maxHeight = 12;
			minHeight = 11;
			spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.oilRigSpawnWeight : 0;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("lighthouse") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH);
			structure = new JigsawPiece("lighthouse", StructureManager.lighthouse, -40);
			maxHeight = 29;
			minHeight = 28;
			spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.lighthouseSpawnWeight : 0;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("dish") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.PLAINS);
			structure = new JigsawPiece("dish", StructureManager.dish, -10);
			minHeight = 53;
			maxHeight = 65;
			spawnWeight = StructureConfig.dishSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("water_pump") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP);
			structure = new JigsawPiece("water_pump", StructureManager.water_pump, -10);
			spawnWeight = StructureConfig.waterPumpSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("forestchem") {{
			canSpawn = biome -> biome.heightVariation <= 0.3F && !isWaterBiome(biome);
			structure = new JigsawPiece("forest_chem", StructureManager.forest_chem, -9);
			spawnWeight = StructureConfig.forestChemSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("labolatory") {{
			canSpawn = biome -> isFlatBiome(biome);
			structure = new JigsawPiece("laboratory", StructureManager.laboratory, -10);
			minHeight = 53;
			maxHeight = 65;
			spawnWeight = StructureConfig.laboratorySpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("forest_post") {{
			canSpawn = biome -> biome.heightVariation <= 0.3F && !isWaterBiome(biome);
			structure = new JigsawPiece("forest_post", StructureManager.forest_post, -10);
			spawnWeight = StructureConfig.forestPostSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("radio") {{
			canSpawn = biome -> isFlatBiome(biome);
			structure = new JigsawPiece("radio_house", StructureManager.radio_house, -6);
			spawnWeight = StructureConfig.radioSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("factory") {{
			canSpawn = biome -> biome.heightVariation <= 0.2F && !isWaterBiome(biome);
			structure = new JigsawPiece("factory", StructureManager.factory, -10);
			spawnWeight = StructureConfig.factorySpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("crane") {{
			canSpawn = biome -> biome.heightVariation <= 0.2F && !isWaterBiome(biome);
			structure = new JigsawPiece("crane", StructureManager.crane, -13);
			spawnWeight = StructureConfig.craneSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("broadcaster_tower") {{
			canSpawn = biome -> isFlatBiome(biome);
			structure = new JigsawPiece("broadcaster_tower", StructureManager.broadcasting_tower, -9);
			spawnWeight = StructureConfig.broadcastingTowerSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("plane1") {{
			canSpawn = biome -> biome.heightVariation <= 0.3F && !isWaterBiome(biome);
			structure = new JigsawPiece("crashed_plane_1", StructureManager.plane1, -5);
			spawnWeight = StructureConfig.plane1SpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("plane2") {{
			canSpawn = biome -> biome.heightVariation <= 0.3F && !isWaterBiome(biome);
			structure = new JigsawPiece("crashed_plane_2", StructureManager.plane2, -8);
			spawnWeight = StructureConfig.plane2SpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("desert_shack_1") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("desert_shack_1", StructureManager.desert_shack_1, -7);
			spawnWeight = StructureConfig.desertShack1SpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("desert_shack_2") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("desert_shack_2", StructureManager.desert_shack_2, -7);
			spawnWeight = StructureConfig.desertShack2SpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("desert_shack_3") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("desert_shack_3", StructureManager.desert_shack_3, -5);
			spawnWeight = StructureConfig.desertShack3SpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("dead_dish_small") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("dead_dish_small", StructureManager.dead_dish_small, -5);
			spawnWeight = StructureConfig.deadDishSmallSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("ruinA") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsA", StructureManager.ntmruinsA, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsASpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinB") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsB", StructureManager.ntmruinsB, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsBSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinC") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsC", StructureManager.ntmruinsC, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsCSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinD") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsD", StructureManager.ntmruinsD, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsDSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinE") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsE", StructureManager.ntmruinsE, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsESpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinF") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsF", StructureManager.ntmruinsF, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsFSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinG") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsG", StructureManager.ntmruinsG, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsGSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinH") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsH", StructureManager.ntmruinsH, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsHSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinI") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsI", StructureManager.ntmruinsI, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsISpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("ruinJ") {{
			canSpawn = biome -> !isWaterBiome(biome) && biome.canSpawnLightningBolt();
			structure = new JigsawPiece("NTMRuinsJ", StructureManager.ntmruinsJ, -1) {{conformToTerrain = true;}};
			spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsJSpawnWeight : 0;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("tower_base") {{
			canSpawn = biome -> biome.heightVariation <= 0.3F && !isWaterBiome(biome) && !BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
			structure = new JigsawPiece("tower_base", StructureManager.tower_base, -6);
			spawnWeight = StructureConfig.towerBaseSpawnWeight;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("falloutshelter_house") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.PLAINS);
			structure = new JigsawPiece("falloutshelter_house", StructureManager.falloutshelter_house, -8);
			spawnWeight = StructureConfig.falloutShelterHouseSpawnWeight;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("abandoned_arcticstation") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
			structure = new JigsawPiece("abandoned_arcticstation", StructureManager.abandoned_arcticstation, 0);
			spawnWeight = StructureConfig.abandonedArcticStationSpawnWeight;
		}});
		NBTStructure.registerStructure(0, new SpawnCondition("military_base") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
			structure = new JigsawPiece("military_base", StructureManager.military_base, -5);
			spawnWeight = StructureConfig.militaryBaseSpawnWeight;
			}});
		NBTStructure.registerStructure(0, new SpawnCondition("submarine") {{
		    canSpawn = biome -> biome == BiomeGenBase.ocean || biome == BiomeGenBase.deepOcean;
		    structure = new JigsawPiece("submarine", StructureManager.submarine, -10);
		    spawnWeight = StructureConfig.submarineSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("excavator") {{
			canSpawn = biome -> isValidExcavatorBiome(biome);
			canSpawnAt = coords -> isExcavatorSpawnArea(coords);
			structure = new JigsawPiece("excavator", StructureManager.excavator, -5);
			spawnWeight = StructureConfig.excavatorSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("endothermic_lab") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SNOWY) || BiomeDictionary.isBiomeOfType(biome, Type.COLD);
			structure = new JigsawPiece("endothermic_lab", StructureManager.endothermic_lab, -18);
			spawnWeight = StructureConfig.endothermicLabSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("repeater_tower") {{
			canSpawn = biome -> biome.heightVariation <= 0.3F && !isWaterBiome(biome)
				&& !BiomeDictionary.isBiomeOfType(biome, Type.SAVANNA)
				&& !BiomeDictionary.isBiomeOfType(biome, Type.HILLS);
			structure = new JigsawPiece("repeater_tower", StructureManager.repeater_tower, -13);
			spawnWeight = StructureConfig.repeaterTowerSpawnWeight;
		}});

		NBTStructure.registerStructure(0, new SpawnCondition("earth_lance") {{
			canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN);
			structure = new JigsawPiece("earth_lance", StructureManager.earth_lance, -60);
			spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.earthLanceSpawnWeight : 0;
		}});


		NBTStructure.registerNullWeight(0, StructureConfig.plainsNullWeight, biome -> biome == BiomeGenBase.plains);
		NBTStructure.registerNullWeight(0, StructureConfig.oceanNullWeight, biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN));

		Map<Block, BlockSelector> bricks = new HashMap<Block, BlockSelector>() {{
			put(ModBlocks.meteor_brick, new MeteorBricks());
		}};
		Map<Block, BlockSelector> crates = new HashMap<Block, BlockSelector>() {{
			put(ModBlocks.meteor_brick, new MeteorBricks());
			put(ModBlocks.crate, new SupplyCrates());
			put(ModBlocks.meteor_spawner, new CrabSpawners());
		}};
		Map<Block, BlockSelector> ooze = new HashMap<Block, BlockSelector>() {{
			put(ModBlocks.meteor_brick, new MeteorBricks());
			put(ModBlocks.concrete_colored, new GreenOoze());
		}};

		NBTStructure.registerStructure(0, new SpawnCondition("meteor_dungeon") {{
			minHeight = 32;
			maxHeight = 32;
			sizeLimit = 128;
			canSpawn = biome -> biome.rootHeight >= 0;
			startPool = "start";
			pools = new HashMap<String, JigsawPool>() {{
				put("start", new JigsawPool() {{
					add(new JigsawPiece("meteor_core", StructureManager.meteor_core) {{ blockTable = bricks; }}, 1);
				}});
				put("spike", new JigsawPool() {{
					add(new JigsawPiece("meteor_spike", StructureManager.meteor_spike) {{ heightOffset = -3; conformToTerrain = true; }}, 1);
				}});
				put("default", new JigsawPool() {{
					add(new JigsawPiece("meteor_corner", StructureManager.meteor_corner) {{ blockTable = bricks; }}, 2);
					add(new JigsawPiece("meteor_t", StructureManager.meteor_t) {{ blockTable = bricks; }}, 3);
					add(new JigsawPiece("meteor_stairs", StructureManager.meteor_stairs) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_base_thru", StructureManager.meteor_room_base_thru) {{ blockTable = bricks; }}, 3);
					add(new JigsawPiece("meteor_room_base_end", StructureManager.meteor_room_base_end) {{ blockTable = bricks; }}, 4);
					fallback = "fallback";
				}});
				put("10room", new JigsawPool() {{
					add(new JigsawPiece("meteor_room_basic", StructureManager.meteor_room_basic) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_balcony", StructureManager.meteor_room_balcony) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_dragon", StructureManager.meteor_room_dragon) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_ladder", StructureManager.meteor_room_ladder) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_ooze", StructureManager.meteor_room_ooze) {{ blockTable = ooze; }}, 1);
					add(new JigsawPiece("meteor_room_split", StructureManager.meteor_room_split) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_stairs", StructureManager.meteor_room_stairs) {{ blockTable = bricks; }}, 1);
					add(new JigsawPiece("meteor_room_triple", StructureManager.meteor_room_triple) {{ blockTable = bricks; }}, 1);
					fallback = "roomback";
				}});
				put("3x3loot", new JigsawPool() {{
					add(new JigsawPiece("meteor_3_bale", StructureManager.meteor_3_bale), 1);
					add(new JigsawPiece("meteor_3_blank", StructureManager.meteor_3_blank), 1);
					add(new JigsawPiece("meteor_3_block", StructureManager.meteor_3_block), 1);
					add(new JigsawPiece("meteor_3_crab", StructureManager.meteor_3_crab), 1);
					add(new JigsawPiece("meteor_3_crab_tesla", StructureManager.meteor_3_crab_tesla), 1);
					add(new JigsawPiece("meteor_3_crate", StructureManager.meteor_3_crate), 1);
					add(new JigsawPiece("meteor_3_dirt", StructureManager.meteor_3_dirt), 1);
					add(new JigsawPiece("meteor_3_lead", StructureManager.meteor_3_lead), 1);
					add(new JigsawPiece("meteor_3_ooze", StructureManager.meteor_3_ooze), 1);
					add(new JigsawPiece("meteor_3_pillar", StructureManager.meteor_3_pillar), 1);
					add(new JigsawPiece("meteor_3_star", StructureManager.meteor_3_star), 1);
					add(new JigsawPiece("meteor_3_tesla", StructureManager.meteor_3_tesla), 1);
					add(new JigsawPiece("meteor_3_book", StructureManager.meteor_3_book), 1);
					add(new JigsawPiece("meteor_3_mku", StructureManager.meteor_3_mku), 1);
					add(new JigsawPiece("meteor_3_statue", StructureManager.meteor_3_statue), 1);
					add(new JigsawPiece("meteor_3_glow", StructureManager.meteor_3_glow), 1);
					fallback = "3x3loot"; // generate loot even if we're at the size limit
				}});
				put("headloot", new JigsawPool() {{
					add(new JigsawPiece("meteor_dragon_chest", StructureManager.meteor_dragon_chest) {{ blockTable = crates; }}, 1);
					add(new JigsawPiece("meteor_dragon_tesla", StructureManager.meteor_dragon_tesla) {{ blockTable = crates; }}, 1);
					add(new JigsawPiece("meteor_dragon_trap", StructureManager.meteor_dragon_trap) {{ blockTable = crates; }}, 1);
					add(new JigsawPiece("meteor_dragon_crate_crab", StructureManager.meteor_dragon_crate_crab) {{ blockTable = crates; }}, 1);
					fallback = "headback";
				}});
				put("fallback", new JigsawPool() {{
					add(new JigsawPiece("meteor_fallback", StructureManager.meteor_fallback) {{ blockTable = bricks; }}, 1);
				}});
				put("roomback", new JigsawPool() {{
					add(new JigsawPiece("meteor_room_fallback", StructureManager.meteor_room_fallback) {{ blockTable = bricks; }}, 1);
				}});
				put("headback", new JigsawPool() {{
					add(new JigsawPiece("meteor_loot_fallback", StructureManager.meteor_dragon_fallback) {{ blockTable = crates; }}, 1);
				}});
			}};
		}});
	}

	private NBTStructure.GenStructure nbtGen = new NBTStructure.GenStructure();

	private final Random rand = new Random(); //A central random, used to cleanly generate our stuff without affecting vanilla or modded seeds.

	/** Inits all MapGen upon the loading of a new world. Hopefully clears out structureMaps and structureData when a different world is loaded. */
	@SubscribeEvent
	public void onLoad(WorldEvent.Load event) {
		nbtGen = (NBTStructure.GenStructure) TerrainGen.getModdedMapGen(new NBTStructure.GenStructure(), EventType.CUSTOM);

		hasPopulationEvent = false;
	}

	/** Called upon the initial population of a chunk. Called in the pre-population event first; called again if pre-population didn't occur (flatland) */
	private void setRandomSeed(World world, int chunkX, int chunkZ) {
		rand.setSeed(world.getSeed() + world.provider.dimensionId);
		final long i = rand.nextLong() / 2L * 2L + 1L;
		final long j = rand.nextLong() / 2L * 2L + 1L;
		rand.setSeed((long)chunkX * i + (long)chunkZ * j ^ world.getSeed());
	}

	/*
	 * Pre-population Events / Structure Generation
	 * Used to generate structures without unnecessary intrusion by biome decoration, like trees.
	 */

	private boolean hasPopulationEvent = false; // Does the given chunkGenerator have a population event? If not (flatlands), default to using generate.

	@SubscribeEvent
	public void generateStructures(PopulateChunkEvent.Pre event) {
		hasPopulationEvent = true;

		if(StructureConfig.enableStructures == 0) return;
		if(StructureConfig.enableStructures == 2 && !event.world.getWorldInfo().isMapFeaturesEnabled()) return;

		setRandomSeed(event.world, event.chunkX, event.chunkZ); //Set random for population down the line.

		nbtGen.generateStructures(event.world, rand, event.chunkProvider, event.chunkX, event.chunkZ);
	}

	/*
	 * Post-Vanilla / Modded Generation
	 * Used to generate features that don't care about intrusions (ores, craters, caves, etc.)
	 */

	@Override
	public void generate(Random unusedRandom, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		if(hasPopulationEvent) return; //If we've failed to generate any structures (flatlands)

		if(StructureConfig.enableStructures == 0) return;
		if(StructureConfig.enableStructures == 2 && !world.getWorldInfo().isMapFeaturesEnabled()) return;

		setRandomSeed(world, chunkX, chunkZ); //Reset the random seed to compensate

		nbtGen.generateStructures(world, rand, chunkProvider, chunkX, chunkZ);
	}

	public SpawnCondition getStructureAt(World world, int chunkX, int chunkZ) {
		if(StructureConfig.enableStructures == 0) return null;
		if(StructureConfig.enableStructures == 2 && !world.getWorldInfo().isMapFeaturesEnabled()) return null;

		setRandomSeed(world, chunkX, chunkZ);

		return nbtGen.getStructureAt(world, chunkX, chunkZ);
	}

}
