package cl.itstuki.tukigames.game;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * Registra cada bloque que el minijuego cambia y lo deja todo como estaba al terminar.
 * Así las arenas se pueden generar en cualquier mundo sin romper nada.
 */
public class Arena {
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private final ServerLevel level;
	private final Map<BlockPos, BlockState> originals = new LinkedHashMap<>();
	private AABB bounds;

	public Arena(ServerLevel level) {
		this.level = level;
	}

	public ServerLevel level() {
		return level;
	}

	private void remember(BlockPos pos) {
		BlockPos key = pos.immutable();
		if (!originals.containsKey(key)) {
			originals.put(key, level.getBlockState(key));
			AABB box = new AABB(key);
			bounds = bounds == null ? box : bounds.minmax(box);
		}
	}

	public void set(BlockPos pos, BlockState state) {
		remember(pos);
		level.setBlock(pos, state, FLAGS);
	}

	public void set(int x, int y, int z, BlockState state) {
		set(new BlockPos(x, y, z), state);
	}

	public void fill(BlockPos a, BlockPos b, BlockState state) {
		for (BlockPos p : BlockPos.betweenClosed(a, b)) {
			set(p, state);
		}
	}

	/** Guarda una caja completa (para zonas donde los jugadores construyen). */
	public void snapshot(BoundingBox box) {
		for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			remember(p);
		}
	}

	/** Deja en aire todo lo que haya en la caja, recordando lo anterior. */
	public void clear(BoundingBox box) {
		for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (!level.getBlockState(p).isAir() || !originals.containsKey(p)) {
				set(p, Blocks.AIR.defaultBlockState());
			}
		}
	}

	public void restore() {
		if (bounds != null) {
			for (Entity e : level.getEntities((Entity) null, bounds.inflate(2), e -> !(e instanceof Player))) {
				e.discard();
			}
		}
		for (Map.Entry<BlockPos, BlockState> e : originals.entrySet()) {
			level.setBlock(e.getKey(), e.getValue(), FLAGS);
		}
		originals.clear();
		bounds = null;
	}
}
