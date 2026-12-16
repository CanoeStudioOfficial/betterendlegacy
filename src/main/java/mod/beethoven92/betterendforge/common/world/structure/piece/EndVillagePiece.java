package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Random;

import mod.beethoven92.betterendforge.common.util.StructureHelper;
import mod.beethoven92.betterendforge.common.world.structure.EndVillageStructure;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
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
		return true;
	}
}
