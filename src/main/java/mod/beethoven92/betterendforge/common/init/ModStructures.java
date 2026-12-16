package mod.beethoven92.betterendforge.common.init;

import git.jbredwards.nether_api.api.registry.INetherAPIRegistry;
import git.jbredwards.nether_api.mod.common.registry.NetherAPIRegistry;
import mod.beethoven92.betterendforge.common.world.structure.*;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenStructureIO;

public class ModStructures 
{

//	public static final MapGenStructure MOUNTAIN = new MountainStructure(3, 2, 1234567890);
//	public static final MapGenStructure MEGALAKE = new MegaLakeStructure(4, 1, 1237890);
//	public static final MapGenStructure MEGALAKE_SMALL = new MegaLakeStructure(4, 1, 1223462190);
//	public static final MapGenStructure GIANT_MOSSY_GLOWSHROOM = new GiantMossyGlowshroomStructure(16, 8, 1234560);
//	public static final MapGenStructure PAINTED_MOUNTAIN = new PaintedMountainStructure(3, 2, 12890);
//	//public static final WorldGenerator ETERNAL_PORTAL = new EternalPortalStructure(16, 6, 1289052454);
//	public static final MapGenStructure GIANT_ICE_STAR = new GiantIceStarStructure(16, 8, 128954);

	public static void registerStructures(INetherAPIRegistry registry)
    {
		registry.registerStructure("mountain_structure", (provider)->new MountainStructure(provider, 3, 2, 1192828158));
		registry.registerStructure("megalake_structure", (provider)->new MegaLakeStructure(provider, 4, 1, 1890982538));
		registry.registerStructure("megalake_small_structure", (provider)->new MegaLakeSmallStructure(provider, 4, 1, 1890982538));
		registry.registerStructure("giant_mossy_glowshroom_structure", (provider)->new GiantMossyGlowshroomStructure(provider, 16, 8, 1234560));
		registry.registerStructure("painted_mountain_structure", (provider)->new PaintedMountainStructure(provider, 3, 2, 1192828158));
		registry.registerStructure("eternal_portal_structure", (provider)->new EternalPortalStructure(provider, 16, 6, 1289052454));
		registry.registerStructure("giant_ice_star_structure", (provider)->new GiantIceStarStructure(provider, 16, 8, 128954));
		registry.registerStructure("end_bridge_structure", (provider)->new EndBridgeStructure(provider, 6, 2, 1298462));
		registry.registerStructure("end_lake_structure", (provider)->new EndLakeStructure(provider, 6, 1, 656268008));
		registry.registerStructure("end_lake_normal_structure", (provider)->new EndLakeNormalStructure(provider, 5, 2, 8955736));
		registry.registerStructure("end_lake_rare_structure", (provider)->new EndLakeRareStructure(provider, 6, 2, 1340454045));
		registry.registerStructure("sulphuric_cave_structure", (provider)->new SulphuricCaveStructure(provider, 9, 4, 1073037128));
		registry.registerStructure("end_village_structure", (provider)->new EndVillageStructure(provider, 34, 8, 147624381));

		MapGenStructureIO.registerStructure(MountainStructure.Start.class, "mountain_structure");
		MapGenStructureIO.registerStructure(MegaLakeStructure.SDFStructureStart.class, "megalake_structure");
		MapGenStructureIO.registerStructure(MegaLakeSmallStructure.SDFStructureStart.class,  "megalake_small_structure");
		MapGenStructureIO.registerStructure(GiantMossyGlowshroomStructure.SDFStructureStart.class,  "giant_mossy_glowshroom_structure");
		MapGenStructureIO.registerStructure(PaintedMountainStructure.Start.class,  "painted_mountain_structure");
		MapGenStructureIO.registerStructure(EternalPortalStructure.Start.class, "eternal_portal_structure");
		MapGenStructureIO.registerStructure(GiantIceStarStructure.Start.class,  "giant_ice_star_structure");
		MapGenStructureIO.registerStructure(EndBridgeStructure.Start.class, "end_bridge_structure");
		MapGenStructureIO.registerStructure(EndLakeStructure.Start.class, "end_lake_structure");
		MapGenStructureIO.registerStructure(EndLakeStructure.NormalStart.class, "end_lake_normal_structure");
		MapGenStructureIO.registerStructure(EndLakeStructure.RareStart.class, "end_lake_rare_structure");
		MapGenStructureIO.registerStructure(SulphuricCaveStructure.Start.class, "sulphuric_cave_structure");
		MapGenStructureIO.registerStructure(EndVillageStructure.Start.class, "end_village_structure");

//    	setupStructure(MOUNTAIN, new StructureSeparationSettings(3, 2, 1234567890));
//    	setupStructure(MEGALAKE, new StructureSeparationSettings(4, 1, 1237890));
//    	setupStructure(MEGALAKE_SMALL, new StructureSeparationSettings(4, 1, 1223462190));
//    	setupStructure(GIANT_MOSSY_GLOWSHROOM, new StructureSeparationSettings(16, 8, 1234560));
//    	setupStructure(PAINTED_MOUNTAIN, new StructureSeparationSettings(3, 2, 12890));
//    	setupStructure(ETERNAL_PORTAL, new StructureSeparationSettings(16, 6, 1289052454));
//    	setupStructure(GIANT_ICE_STAR, new StructureSeparationSettings(16, 8, 128954));

        ModStructurePieces.registerAllPieces();
    }
    
//    public static <F extends Structure<?>> void setupStructure(F structure,
//    		StructureSeparationSettings structureSeparationSettings)
//    {
//        Structure.NAME_STRUCTURE_BIMAP.put(structure.getRegistryName().toString(), structure);
//
//        DimensionStructuresSettings.field_236191_b_ =
//                ImmutableMap.<Structure<?>, StructureSeparationSettings>builder()
//                        .putAll(DimensionStructuresSettings.field_236191_b_)
//                        .put(structure, structureSeparationSettings)
//                        .build();
//    }

}
