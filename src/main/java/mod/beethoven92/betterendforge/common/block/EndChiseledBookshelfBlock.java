package mod.beethoven92.betterendforge.common.block;

import com.canoestudio.retrofuturetrailsandtales.bookshelf.BlockChiseledBookshelf;
import mod.beethoven92.betterendforge.common.tileentity.EndChiseledBookshelfTileEntity;
import net.minecraft.block.SoundType;
import net.minecraft.init.SoundEvents;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class EndChiseledBookshelfBlock extends BlockChiseledBookshelf
{
	public EndChiseledBookshelfBlock()
	{
		super(SoundType.WOOD, SoundEvents.UI_BUTTON_CLICK, SoundEvents.UI_BUTTON_CLICK, SoundEvents.ENTITY_ITEM_PICKUP, SoundEvents.ENTITY_ITEM_PICKUP);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return new EndChiseledBookshelfTileEntity();
	}
}
