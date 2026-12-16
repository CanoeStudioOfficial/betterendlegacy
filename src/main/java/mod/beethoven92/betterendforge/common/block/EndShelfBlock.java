package mod.beethoven92.betterendforge.common.block;

import com.canoestudio.retrofuturetrickytrials.shelf.BlockShelf;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfContent;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfWood;
import mod.beethoven92.betterendforge.common.tileentity.EndShelfTileEntity;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.SoundEvents;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class EndShelfBlock extends BlockShelf
{
	static
	{
		if (ShelfContent.activate == null)
		{
			ShelfContent.activate = SoundEvents.UI_BUTTON_CLICK;
			ShelfContent.deactivate = SoundEvents.UI_BUTTON_CLICK;
			ShelfContent.multiSwap = SoundEvents.ENTITY_ITEM_PICKUP;
			ShelfContent.placeItem = SoundEvents.ENTITY_ITEM_PICKUP;
			ShelfContent.singleSwap = SoundEvents.ENTITY_ITEM_PICKUP;
			ShelfContent.takeItem = SoundEvents.ENTITY_ITEM_PICKUP;
		}
	}

	public EndShelfBlock()
	{
		super(ShelfWood.OAK, SoundType.WOOD);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state)
	{
		return new EndShelfTileEntity();
	}
}
