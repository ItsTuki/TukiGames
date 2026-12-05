package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import cl.itstuki.tukigames.registry.ModEntities;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Adivina el Mob: aparece un mob gigante y se va achicando.
 * <ol>
 *   <li>Al principio sólo se ve su <b>silueta</b> brillante.</li>
 *   <li>Después empieza a hacer su <b>sonido</b>.</li>
 *   <li>Al final se <b>revela</b> y gira para verlo bien.</li>
 * </ol>
 * El primero en escribir el nombre en el chat gana más puntos.
 */
public class GuessMobGame extends QuizGame {
	private record Entry(EntityType<?> type, String name, String... aliases) {
	}

	private static final float SOUND_AT = 0.3F;
	private static final float REVEAL_AT = 0.55F;

	private static final List<Entry> MOBS = List.of(
		new Entry(EntityTypes.ZOMBIE, "Zombi", "zombie"),
		new Entry(EntityTypes.CREEPER, "Creeper"),
		new Entry(EntityTypes.SKELETON, "Esqueleto", "skeleton"),
		new Entry(EntityTypes.SPIDER, "Araña", "spider"),
		new Entry(EntityTypes.CAVE_SPIDER, "Araña de cueva", "arana de cueva", "cave spider"),
		new Entry(EntityTypes.ENDERMAN, "Enderman"),
		new Entry(EntityTypes.PIG, "Cerdo", "chancho", "pig"),
		new Entry(EntityTypes.COW, "Vaca", "cow"),
		new Entry(EntityTypes.SHEEP, "Oveja", "sheep"),
		new Entry(EntityTypes.CHICKEN, "Gallina", "pollo", "chicken"),
		new Entry(EntityTypes.WOLF, "Lobo", "perro", "wolf"),
		new Entry(EntityTypes.CAT, "Gato", "cat"),
		new Entry(EntityTypes.HORSE, "Caballo", "horse"),
		new Entry(EntityTypes.DONKEY, "Burro", "donkey"),
		new Entry(EntityTypes.VILLAGER, "Aldeano", "villager", "aldeano"),
		new Entry(EntityTypes.IRON_GOLEM, "Gólem de hierro", "golem de hierro", "golem", "iron golem"),
		new Entry(EntityTypes.SNOW_GOLEM, "Gólem de nieve", "golem de nieve", "muneco de nieve", "snow golem"),
		new Entry(EntityTypes.COPPER_GOLEM, "Gólem de cobre", "golem de cobre", "copper golem"),
		new Entry(EntityTypes.BLAZE, "Blaze"),
		new Entry(EntityTypes.GHAST, "Ghast"),
		new Entry(EntityTypes.HAPPY_GHAST, "Ghast feliz", "happy ghast"),
		new Entry(EntityTypes.SLIME, "Slime"),
		new Entry(EntityTypes.MAGMA_CUBE, "Cubo de magma", "magma cube", "slime de magma"),
		new Entry(EntityTypes.WITCH, "Bruja", "witch"),
		new Entry(EntityTypes.PILLAGER, "Saqueador", "pillager"),
		new Entry(EntityTypes.RAVAGER, "Devastador", "ravager"),
		new Entry(EntityTypes.EVOKER, "Invocador", "evoker"),
		new Entry(EntityTypes.VINDICATOR, "Vindicador", "vindicator"),
		new Entry(EntityTypes.ALLAY, "Allay"),
		new Entry(EntityTypes.AXOLOTL, "Ajolote", "axolotl"),
		new Entry(EntityTypes.BEE, "Abeja", "bee"),
		new Entry(EntityTypes.FOX, "Zorro", "fox"),
		new Entry(EntityTypes.PANDA, "Panda"),
		new Entry(EntityTypes.POLAR_BEAR, "Oso polar", "polar bear", "oso"),
		new Entry(EntityTypes.PARROT, "Loro", "parrot", "papagayo"),
		new Entry(EntityTypes.TURTLE, "Tortuga", "turtle"),
		new Entry(EntityTypes.DOLPHIN, "Delfín", "delfin", "dolphin"),
		new Entry(EntityTypes.SQUID, "Calamar", "pulpo", "squid"),
		new Entry(EntityTypes.GLOW_SQUID, "Calamar luminoso", "calamar brillante", "glow squid"),
		new Entry(EntityTypes.GOAT, "Cabra", "goat"),
		new Entry(EntityTypes.FROG, "Rana", "frog"),
		new Entry(EntityTypes.CAMEL, "Camello", "camel"),
		new Entry(EntityTypes.SNIFFER, "Sniffer", "olfateador"),
		new Entry(EntityTypes.ARMADILLO, "Armadillo"),
		new Entry(EntityTypes.BREEZE, "Breeze"),
		new Entry(EntityTypes.WARDEN, "Warden"),
		new Entry(EntityTypes.PIGLIN, "Piglin"),
		new Entry(EntityTypes.PIGLIN_BRUTE, "Piglin bruto", "piglin brute"),
		new Entry(EntityTypes.ZOMBIFIED_PIGLIN, "Piglin zombificado", "piglin zombi", "zombie pigman", "zombified piglin"),
		new Entry(EntityTypes.HOGLIN, "Hoglin"),
		new Entry(EntityTypes.ZOGLIN, "Zoglin"),
		new Entry(EntityTypes.STRIDER, "Strider", "lavagante"),
		new Entry(EntityTypes.SHULKER, "Shulker"),
		new Entry(EntityTypes.ENDERMITE, "Endermite"),
		new Entry(EntityTypes.SILVERFISH, "Lepisma", "pez plateado", "silverfish"),
		new Entry(EntityTypes.PHANTOM, "Phantom", "fantasma"),
		new Entry(EntityTypes.DROWNED, "Ahogado", "zombi ahogado", "drowned"),
		new Entry(EntityTypes.HUSK, "Husk", "zombi momificado", "momia"),
		new Entry(EntityTypes.STRAY, "Stray", "esqueleto errante", "esqueleto de hielo"),
		new Entry(EntityTypes.BOGGED, "Bogged", "esqueleto pantanoso"),
		new Entry(EntityTypes.WITHER_SKELETON, "Esqueleto del Wither", "esqueleto wither", "wither skeleton"),
		new Entry(EntityTypes.MOOSHROOM, "Champiñaca", "vaca champinon", "mooshroom", "vaca hongo"),
		new Entry(EntityTypes.LLAMA, "Llama"),
		new Entry(EntityTypes.RABBIT, "Conejo", "rabbit"),
		new Entry(EntityTypes.OCELOT, "Ocelote", "ocelot"),
		new Entry(EntityTypes.CREAKING, "Creaking", "crujidor"),
		new Entry(EntityTypes.GUARDIAN, "Guardián", "guardian"),
		new Entry(EntityTypes.PUFFERFISH, "Pez globo", "pufferfish"),
		new Entry(EntityTypes.BAT, "Murciélago", "murcielago", "bat"),
		new Entry(EntityTypes.VEX, "Vex", "espiritu"),
		new Entry(EntityTypes.WANDERING_TRADER, "Vendedor ambulante", "comerciante errante", "comerciante", "wandering trader"),
		new Entry(EntityTypes.ZOMBIE_VILLAGER, "Aldeano zombi", "zombie villager", "aldeano zombie"),
		new Entry(EntityTypes.SKELETON_HORSE, "Caballo esqueleto", "skeleton horse"),
		new Entry(EntityTypes.TADPOLE, "Renacuajo", "tadpole"),
		new Entry(EntityTypes.NAUTILUS, "Nautilo", "nautilus"),
		new Entry(ModEntities.WATCHER, "El Vigía", "vigia", "el vigia", "watcher"),
		new Entry(ModEntities.GLITCH_DOUBLE, "El Duplicado", "duplicado", "glitch"),
		new Entry(ModEntities.SCREAMING_CHICKEN, "Pollo Dorado Gritón", "pollo griton", "pollo dorado", "pollo dorado griton"),
		new Entry(ModEntities.PINGUININI, "Pingüinini Tostadorini", "pinguinini tostadorini", "pinguinini", "tostadorini"),
		new Entry(ModEntities.SAPITO_SANDIATTI, "Sapito Sandiatti", "sapito", "sandiatti"),
		new Entry(ModEntities.STRETCHED_CHICKEN, "Pollo Estirado", "pollo estirado", "pollo cursed"),
		new Entry(ModEntities.GRIN_CUBE, "Cubo Sonriente", "cubo sonriente", "cubo"),
		new Entry(ModEntities.QUILTRO, "Quiltro", "perro callejero", "quiltrito"),
		new Entry(ModEntities.PUDU, "Pudú", "pudu"));

	private final List<Entry> pool = new ArrayList<>(MOBS);

	public GuessMobGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param, 10, 30);
		Collections.shuffle(pool, new java.util.Random(random.nextLong()));
	}

	@Override
	public String displayName() {
		return "Adivina el Mob";
	}

	@Override
	public String howToPlay() {
		return "Aparece un mob gigante: primero sólo su silueta, después se escucha y al final se revela. "
			+ "Escribe su nombre en el chat. Primero: 3 puntos, segundo: 2, el resto: 1.";
	}

	@Override
	protected Question nextQuestion() {
		while (!pool.isEmpty()) {
			Entry e = pool.remove(0);
			if (e.type().isEnabled(level.enabledFeatures())) {
				return new MobQuestion(e);
			}
		}
		return null;
	}

	private class MobQuestion implements Question {
		private final Entry entry;
		private final float finalScale;
		private final float startScale;
		private final float height;
		private Entity mob;
		private boolean revealed;

		MobQuestion(Entry entry) {
			this.entry = entry;
			this.height = Math.max(0.3F, entry.type().getDimensions().height());
			this.finalScale = Math.max(0.6F, Math.min(6F, 4.5F / height));
			this.startScale = Math.min(16F, finalScale * 3F);
		}

		@Override
		public String answer() {
			return entry.name();
		}

		@Override
		public List<String> accepted() {
			List<String> list = new ArrayList<>(Arrays.asList(entry.aliases()));
			list.add(entry.name());
			list.add(BuiltInRegistries.ENTITY_TYPE.getKey(entry.type()).getPath().replace('_', ' '));
			return list;
		}

		@Override
		public void show() {
			mob = entry.type().create(level, EntitySpawnReason.COMMAND);
			if (mob == null) {
				return;
			}
			if (mob instanceof Mob m) {
				m.setNoAi(true);
				m.setPersistenceRequired();
			}
			mob.setSilent(true);
			mob.setNoGravity(true);
			mob.setPermanentlyInvulnerable(true);
			// La silueta: invisible + brillo = sólo se ve el contorno. Se usa el efecto (el flag se reinicia solo).
			if (mob instanceof LivingEntity le) {
				le.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY,
					net.minecraft.world.effect.MobEffectInstance.INFINITE_DURATION, 0, false, false));
			}
			mob.setInvisible(true);
			mob.setGlowingTag(true);
			mob.setCustomNameVisible(false);
			setScale(startScale);
			place(startScale, 180F);
			level.addFreshEntity(mob);
		}

		private void setScale(float scale) {
			if (mob instanceof LivingEntity le) {
				AttributeInstance attr = le.getAttribute(Attributes.SCALE);
				if (attr != null) {
					attr.setBaseValue(scale);
				}
			}
		}

		private void place(float scale, float yaw) {
			double y = stage.y - height * scale / 2.0;
			mob.snapTo(stage.x, y, stage.z, yaw, 0F);
			mob.setYHeadRot(yaw);
			if (mob instanceof LivingEntity le) {
				le.setYBodyRot(yaw);
			}
		}

		@Override
		public void update(int elapsed, int total) {
			if (mob == null || mob.isRemoved()) {
				return;
			}
			float t = elapsed / (float) total;
			float shrink = Math.min(1F, t / 0.85F);
			float eased = 1F - (1F - shrink) * (1F - shrink);
			float scale = startScale + (finalScale - startScale) * eased;
			float yaw = 180F + (t < REVEAL_AT ? 0F : (elapsed % 360) * 2F);
			if (elapsed % 2 == 0) {
				setScale(scale);
				place(scale, yaw);
			}
			if (t >= SOUND_AT && elapsed % 50 == 0 && mob instanceof Mob m) {
				m.setSilent(false);
				m.playAmbientSound();
				m.setSilent(true);
			}
			if (!revealed && t >= REVEAL_AT) {
				revealed = true;
				if (mob instanceof LivingEntity le) {
					le.removeEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
				}
				mob.setInvisible(false);
				mob.setGlowingTag(false);
				cl.itstuki.tukigames.util.Fx.particles(level, ParticleTypes.POOF, mob.position().add(0, height * scale / 2, 0), 40, 1.0, 0.05);
				cl.itstuki.tukigames.util.Fx.sound(audience(), net.minecraft.sounds.SoundEvents.ILLUSIONER_MIRROR_MOVE, 1F, 1F);
			}
		}

		@Override
		public void hide() {
			if (mob != null) {
				mob.discard();
				mob = null;
			}
		}

		@Override
		public Component hint(int elapsed, int total) {
			float t = elapsed / (float) total;
			String phase = t < SOUND_AT ? "👁 Silueta" : t < REVEAL_AT ? "🔊 Escucha..." : "✨ ¡Revelado!";
			return Component.literal(phase + "   ").withStyle(ChatFormatting.AQUA)
				.append(Component.literal(letterHint(entry.name(), elapsed, total)).withStyle(ChatFormatting.WHITE))
				.append(Component.literal("   (" + entry.name().replace(" ", "").length() + " letras)").withStyle(ChatFormatting.GRAY));
		}
	}
}
