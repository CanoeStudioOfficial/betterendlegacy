package mod.beethoven92.betterendforge.common.world.structure.piece;

import net.minecraft.util.math.BlockPos;

/**
 * 对应 26.3 的 EndBridgeGeometry：仅依赖两个端点即可确定整座桥的桥面/栏杆/拱高几何。
 */
final class EndBridgeGeometry
{
	static final int LANDING_LEN = 4;
	static final double DECK_HALF_WIDTH = 1.5;
	static final double LANDING_HALF_WIDTH = 2.5;

	private final double ax, az, ay, by, dx, dz, lenSq, len, rise;

	EndBridgeGeometry(BlockPos start, BlockPos end)
	{
		this.ax = start.getX() + 0.5;
		this.az = start.getZ() + 0.5;
		this.ay = start.getY();
		this.by = end.getY();
		this.dx = (end.getX() + 0.5) - ax;
		this.dz = (end.getZ() + 0.5) - az;
		this.lenSq = dx * dx + dz * dz;
		this.len = Math.sqrt(lenSq);
		this.rise = clamp(len / 20.0, 2.0, 5.0);
	}

	double lengthSq()
	{
		return lenSq;
	}

	double t(int x, int z)
	{
		return clamp(((x + 0.5 - ax) * dx + (z + 0.5 - az) * dz) / lenSq, 0.0, 1.0);
	}

	double perp(int x, int z, double t)
	{
		final double px = x + 0.5 - (ax + t * dx);
		final double pz = z + 0.5 - (az + t * dz);
		return Math.sqrt(px * px + pz * pz);
	}

	double along(double t)
	{
		return t * len;
	}

	boolean isLanding(double t)
	{
		final double along = along(t);
		return Math.min(along, len - along) < LANDING_LEN;
	}

	double halfWidth(double t)
	{
		return isLanding(t) ? LANDING_HALF_WIDTH : DECK_HALF_WIDTH;
	}

	boolean isDeck(int x, int z)
	{
		final double t = t(x, z);
		return perp(x, z, t) <= halfWidth(t) + 0.5;
	}

	boolean isEdge(int x, int z)
	{
		return !isDeck(x - 1, z)
				|| !isDeck(x + 1, z)
				|| !isDeck(x, z - 1)
				|| !isDeck(x, z + 1);
	}

	int deckY(double t)
	{
		return (int) Math.floor(ay + t * (by - ay) + rise * 4.0 * t * (1.0 - t) + 0.5);
	}

	private static double clamp(double value, double min, double max)
	{
		return value < min ? min : (value > max ? max : value);
	}
}
