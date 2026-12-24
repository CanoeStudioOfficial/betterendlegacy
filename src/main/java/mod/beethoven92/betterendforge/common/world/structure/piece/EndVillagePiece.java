package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModLootTables;
import mod.beethoven92.betterendforge.common.util.StructureHelper;
import mod.beethoven92.betterendforge.common.world.structure.EndVillageStructure;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class EndVillagePiece extends BasePiece
{
	private ResourceLocation template;
	private BlockPos origin;
	private Rotation rotation = Rotation.NONE;

	public EndVillagePiece()
	{
		super(0);
	}

	public EndVillagePiece(ResourceLocation template, BlockPos origin, Rotation rotation, StructureBoundingBox box)
	{
		super(0);
		this.template = template;
		this.origin = origin;
		this.rotation = rotation;
		this.boundingBox = box;
	}

	@Override
	protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
	{
		this.template = new ResourceLocation(nbt.getString("template"));
		this.origin = NBTUtil.getPosFromTag(nbt.getCompoundTag("origin"));
		try
		{
			this.rotation = Rotation.valueOf(nbt.getString("rotation"));
		}
		catch (IllegalArgumentException e)
		{
			this.rotation = Rotation.NONE;
		}
		EndVillageStructure.TemplateMeta meta = EndVillageStructure.getTemplateMeta(this.template.getPath());
		if (meta != null)
		{
			this.boundingBox = EndVillageStructure.computeBounds(this.origin, meta.size, this.rotation);
		}
		else
		{
			this.boundingBox = new StructureBoundingBox(this.origin, this.origin);
		}
	}

	@Override
	protected void writeStructureToNBT(NBTTagCompound nbt)
	{
		nbt.setString("template", this.template.toString());
		nbt.setTag("origin", NBTUtil.createPosTag(this.origin));
		nbt.setString("rotation", this.rotation.name());
	}

	@Override
	public boolean addComponentParts(World worldIn, Random randomIn, StructureBoundingBox structureBoundingBoxIn)
	{
		Template t = StructureHelper.readStructure(this.template);
		if (t == null)
		{
			return false;
		}
		PlacementSettings settings = new PlacementSettings()
				.setRotation(this.rotation)
				.setMirror(Mirror.NONE)
				.setIgnoreEntities(true)
				.setBoundingBox(structureBoundingBoxIn);
		t.addBlocksToWorld(worldIn, this.origin, settings, 2);
		applyVillageLoot(worldIn, structureBoundingBoxIn, settings, randomIn);
		return true;
	}

	/**
	 * 对应 26.3 模板 NBT 中写入的 LootTable。1.12 模板没有方块实体数据，
	 * 因此按模板路径和容器相对坐标在放置后补上战利品表。
	 */
	private static final BlockPos[] VILLAGE_CONTAINER_POSITIONS = new BlockPos[] {
			new BlockPos(7, 2, 8), new BlockPos(8, 2, 8), new BlockPos(6, 0, 6), new BlockPos(5, 0, 5),
			new BlockPos(2, 5, 4), new BlockPos(5, 2, 2), new BlockPos(2, 1, 5), new BlockPos(7, 1, 3),
			new BlockPos(7, 2, 3), new BlockPos(5, 1, 3), new BlockPos(7, 0, 7), new BlockPos(10, 1, 6),
			new BlockPos(11, 1, 8)
	};

	private void applyVillageLoot(World worldIn, StructureBoundingBox box, PlacementSettings settings, Random random)
	{
		String path = this.template.getPath();
		String relative = path.startsWith("end_village/") ? path.substring("end_village/".length()) : path;
		for (BlockPos localPos : VILLAGE_CONTAINER_POSITIONS)
		{
			ResourceLocation table = getLootTable(relative, localPos);
			if (table == null)
			{
				continue;
			}
			BlockPos pos = Template.transformedBlockPos(settings, localPos).add(this.origin);
			if (box.isVecInside(pos))
			{
				TileEntity tile = worldIn.getTileEntity(pos);
				if (tile instanceof TileEntityLockableLoot)
				{
					TileEntityLockableLoot loot = (TileEntityLockableLoot) tile;
					if (loot.getLootTable() == null)
					{
						loot.setLootTable(table, random.nextLong());
						tile.markDirty();
					}
				}
			}
		}
	}

	private static ResourceLocation getLootTable(String relative, BlockPos pos)
	{
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		switch (relative)
		{
			case "decoration/stable_01":
				if (x == 7 && y == 2 && z == 8) return ModLootTables.CHESTS_END_VILLAGE_LOOT;
				if (x == 8 && y == 2 && z == 8) return ModLootTables.CHESTS_END_VILLAGE_TEMPLATE_LOOT;
				return null;
			case "houses/small_house_01":
				return (x == 6 && y == 0 && z == 6) ? ModLootTables.CHESTS_END_VILLAGE_LOOT : null;
			case "houses/small_house_02":
				return (x == 5 && y == 0 && z == 5) ? ModLootTables.CHESTS_END_VILLAGE_LOOT : null;
			case "houses/small_house_04":
				return (x == 2 && y == 5 && z == 4) ? ModLootTables.CHESTS_END_VILLAGE_BONUS_LOOT : null;
			case "houses/small_house_05":
				return (x == 5 && y == 0 && z == 5) ? ModLootTables.CHESTS_END_VILLAGE_TEMPLATE_LOOT : null;
			case "houses/small_house_07":
				return (x == 5 && y == 2 && z == 2) ? ModLootTables.CHESTS_END_VILLAGE_LOOT : null;
			case "houses/small_house_08":
				return (x == 2 && y == 1 && z == 5) ? ModLootTables.CHESTS_END_VILLAGE_BONUS_LOOT : null;
			case "houses/small_house_09":
				if (x == 7 && y == 1 && z == 3) return ModLootTables.CHESTS_END_VILLAGE_BONUS_LOOT;
				if (x == 7 && y == 2 && z == 3) return ModLootTables.CHESTS_END_VILLAGE_LOOT;
				return null;
			case "houses/small_house_10":
				return (x == 5 && y == 1 && z == 3) ? ModLootTables.CHESTS_END_VILLAGE_LOOT : null;
			case "houses/small_house_13":
				return (x == 7 && y == 0 && z == 7) ? ModLootTables.CHESTS_END_VILLAGE_BONUS_LOOT : null;
			case "houses/small_house_14":
				return (x == 10 && y == 1 && z == 6) ? ModLootTables.CHESTS_END_VILLAGE_TEMPLATE_LOOT : null;
			case "houses/small_house_17":
				return (x == 11 && y == 1 && z == 8) ? ModLootTables.CHESTS_END_VILLAGE_LOOT : null;
			default:
				return null;
		}
	}
}
