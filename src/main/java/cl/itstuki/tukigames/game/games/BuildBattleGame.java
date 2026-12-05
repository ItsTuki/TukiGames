package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.game.Minigame;
import cl.itstuki.tukigames.registry.ModBlocks;
import cl.itstuki.tukigames.registry.ModItems;
import cl.itstuki.tukigames.util.Fx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Build Battle: todos construyen el mismo tema en su parcela y después votan las construcciones. */
public class BuildBattleGame extends Minigame {
	private static final int HALF = 9;
	private static final int HEIGHT = 24;
	private static final int SPACING = 26;
	private static final int VOTE_TICKS = 20 * 20;
	private static final String[] TIER_NAMES = {"", "💩 Caca", "😐 Meh", "👍 Bueno", "🔥 Épico", "👑 Legendario"};
	private final int buildTicks;
	private final String theme;
	private final List<UUID> owners = new ArrayList<>();
	private final Map<UUID, BoundingBox> plots = new HashMap<>();
	private final Map<UUID, BlockPos> centers = new HashMap<>();
	private final Map<UUID, Map<UUID, Integer>> votes = new HashMap<>();
	private int voteIndex = -1;
	private int voteStart;

	public BuildBattleGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param);
		this.buildTicks = 20 * 60 * (param <= 0 ? 5 : Math.max(1, Math.min(30, param)));
		this.theme = WordLists.BUILD_THEMES.get(random.nextInt(WordLists.BUILD_THEMES.size()));
		this.timeLimit = 0;
		for (UUID id : players) {
			if (owners.size() < 12) {
				owners.add(id);
			}
		}
	}

	@Override
	public String displayName() {
		return "Build Battle";
	}

	@Override
	public String howToPlay() {
		return "Tema: \"" + theme + "\". Tienes " + (buildTicks / 1200) + " minutos para construir en tu parcela (modo creativo). "
			+ "Después todos votan con los ítems de votación.";
	}

	@Override
	public void setup() {
		int n = owners.size();
		int startX = origin.getX() - (n - 1) * SPACING / 2;
		BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
		BlockState border = ModBlocks.ARENA_BLOCK.defaultBlockState();
		for (int i = 0; i < n; i++) {
			UUID owner = owners.get(i);
			BlockPos c = new BlockPos(startX + i * SPACING, origin.getY(), origin.getZ());
			centers.put(owner, c);
			BoundingBox box = new BoundingBox(c.getX() - HALF, c.getY(), c.getZ() - HALF, c.getX() + HALF, c.getY() + HEIGHT, c.getZ() + HALF);
			plots.put(owner, box);
			arena.snapshot(new BoundingBox(box.minX() - 1, box.minY() - 1, box.minZ() - 1, box.maxX() + 1, box.maxY(), box.maxZ() + 1));
			for (int dx = -HALF - 1; dx <= HALF + 1; dx++) {
				for (int dz = -HALF - 1; dz <= HALF + 1; dz++) {
					boolean edge = Math.abs(dx) == HALF + 1 || Math.abs(dz) == HALF + 1;
					arena.set(c.getX() + dx, c.getY() - 1, c.getZ() + dz, edge ? border : Blocks.DIRT.defaultBlockState());
					arena.set(c.getX() + dx, c.getY(), c.getZ() + dz, edge ? border : grass);
				}
			}
			votes.put(owner, new HashMap<>());
		}
		for (ServerPlayer p : players()) {
			BlockPos c = centers.get(p.getUUID());
			if (c != null) {
				teleport(p, Vec3.atBottomCenterOf(c.above()), 0);
			} else {
				teleport(p, Vec3.atBottomCenterOf(origin.above(3)), 0);
				p.setGameMode(GameType.SPECTATOR);
			}
		}
	}

	@Override
	public void onStart() {
		for (ServerPlayer p : players()) {
			if (plots.containsKey(p.getUUID())) {
				p.setGameMode(GameType.CREATIVE);
			}
			Fx.title(p, Fx.text(theme, ChatFormatting.GOLD, ChatFormatting.BOLD), Fx.text("¡A construir!", ChatFormatting.GRAY), 5, 70, 10);
		}
	}

	private boolean building() {
		return voteIndex < 0;
	}

	@Override
	public void tick() {
		if (building()) {
			for (ServerPlayer p : players()) {
				BoundingBox box = plots.get(p.getUUID());
				if (box == null) {
					continue;
				}
				if (p.getX() < box.minX() - 0.5 || p.getX() > box.maxX() + 1.5 || p.getZ() < box.minZ() - 0.5 || p.getZ() > box.maxZ() + 1.5
					|| p.getY() < box.minY() - 2 || p.getY() > box.maxY() + 3) {
					teleport(p, Vec3.atBottomCenterOf(centers.get(p.getUUID()).above()), p.getYRot());
					Fx.actionbar(p, Fx.text("⚠ Quédate en tu parcela", ChatFormatting.RED));
				}
			}
			int left = buildTicks - ticks;
			if (left == 20 * 60 || left == 20 * 30 || left == 20 * 10) {
				Fx.msg(audience(), "¡Quedan " + (left / 20) + " segundos para construir!", ChatFormatting.RED);
				Fx.sound(audience(), SoundEvents.NOTE_BLOCK_PLING.value(), 1F, 0.8F);
			}
			if (ticks >= buildTicks) {
				nextVote();
			}
			return;
		}
		if (ticks - voteStart >= VOTE_TICKS) {
			nextVote();
		}
	}

	private void nextVote() {
		if (voteIndex >= 0 && voteIndex < owners.size()) {
			UUID prev = owners.get(voteIndex);
			int total = votes.get(prev).values().stream().mapToInt(Integer::intValue).sum();
			scores.put(prev, total);
			Fx.msg(audience(), Component.literal("Esa parcela era de ").withStyle(ChatFormatting.GRAY)
				.append(Component.literal(nameOf(prev)).withStyle(ChatFormatting.YELLOW))
				.append(Component.literal(" → " + total + " puntos").withStyle(ChatFormatting.GOLD)));
		}
		voteIndex++;
		if (voteIndex >= owners.size()) {
			UUID best = rankingByScore().get(0);
			BlockPos c = centers.get(best);
			for (ServerPlayer p : players()) {
				p.setGameMode(GameType.ADVENTURE);
				p.getInventory().clearContent();
				if (c != null) {
					teleport(p, new Vec3(c.getX() + 0.5, c.getY() + 1, c.getZ() - HALF + 1.5), 0);
				}
			}
			if (c != null) {
				Fx.particles(level, ParticleTypes.TOTEM_OF_UNDYING, Vec3.atCenterOf(c.above(3)), 120, 4, 0.4);
			}
			finish(rankingByScore(), "Mejor construcción de \"" + theme + "\"");
			return;
		}
		voteStart = ticks;
		UUID owner = owners.get(voteIndex);
		BlockPos c = centers.get(owner);
		for (ServerPlayer p : players()) {
			p.setGameMode(GameType.ADVENTURE);
			p.getInventory().clearContent();
			for (int i = 0; i < ModItems.VOTES.length; i++) {
				p.getInventory().setItem(i, new ItemStack(ModItems.VOTES[i]));
			}
			p.getInventory().setSelectedSlot(2);
			p.connection.send(new ClientboundSetHeldSlotPacket(2));
			p.inventoryMenu.broadcastChanges();
			teleport(p, new Vec3(c.getX() + 0.5 + random.nextInt(5) - 2, c.getY() + 1, c.getZ() - HALF + 1.5), 0);
			Fx.title(p, Fx.text("Parcela " + (voteIndex + 1) + "/" + owners.size(), ChatFormatting.AQUA, ChatFormatting.BOLD),
				Fx.text(p.getUUID().equals(owner) ? "¡Es la tuya! No puedes votarte" : "Vota con clic derecho", ChatFormatting.GRAY), 5, 50, 10);
		}
		Fx.sound(audience(), SoundEvents.EXPERIENCE_ORB_PICKUP, 1F, 0.7F);
	}

	/** Lo llaman los ítems de votación. */
	public void vote(ServerPlayer voter, int tier) {
		if (building() || voteIndex >= owners.size()) {
			Fx.msg(voter, "Todavía no es momento de votar.", ChatFormatting.GRAY);
			return;
		}
		UUID owner = owners.get(voteIndex);
		if (owner.equals(voter.getUUID())) {
			Fx.actionbar(voter, Fx.text("No puedes votar tu propia construcción 😅", ChatFormatting.RED));
			return;
		}
		votes.get(owner).put(voter.getUUID(), tier);
		Fx.actionbar(voter, Fx.text("Votaste: " + TIER_NAMES[tier], ChatFormatting.GREEN));
		Fx.sound(voter, SoundEvents.NOTE_BLOCK_BELL.value(), 1F, 0.6F + tier * 0.2F);
	}

	private UUID plotOwnerAt(BlockPos pos) {
		for (Map.Entry<UUID, BoundingBox> e : plots.entrySet()) {
			if (e.getValue().isInside(pos)) {
				return e.getKey();
			}
		}
		return null;
	}

	@Override
	public InteractionResult onUseBlock(ServerPlayer player, BlockHitResult hit, ItemStack held) {
		if (!building()) {
			Item item = held.getItem();
			for (Item v : ModItems.VOTES) {
				if (item == v) {
					return InteractionResult.PASS;
				}
			}
			return InteractionResult.FAIL;
		}
		UUID mine = player.getUUID();
		BlockPos place = hit.getBlockPos().relative(hit.getDirection());
		boolean ok = mine.equals(plotOwnerAt(place)) || mine.equals(plotOwnerAt(hit.getBlockPos()));
		return ok ? InteractionResult.PASS : InteractionResult.FAIL;
	}

	@Override
	public boolean allowBreak(ServerPlayer player, BlockPos pos, BlockState state) {
		return building() && player.getUUID().equals(plotOwnerAt(pos)) && pos.getY() > origin.getY() - 1;
	}

	@Override
	public Component bossbarText() {
		if (building()) {
			return Component.literal("Tema: " + theme + "  ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
				.append(Component.literal("⏱ " + Fx.time(buildTicks - ticks)).withStyle(ChatFormatting.WHITE));
		}
		return Component.literal("Votación " + (voteIndex + 1) + "/" + owners.size() + "  ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
			.append(Component.literal("\"" + theme + "\" · ⏱ " + Fx.time(VOTE_TICKS - (ticks - voteStart))).withStyle(ChatFormatting.WHITE));
	}

	@Override
	public float bossbarProgress() {
		return building() ? 1F - ticks / (float) buildTicks : 1F - (ticks - voteStart) / (float) VOTE_TICKS;
	}
}
