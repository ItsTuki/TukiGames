package cl.itstuki.tukigames.game.games;

import cl.itstuki.tukigames.game.GameManager;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Adivina el Mod.
 * <ul>
 *   <li>Si el servidor tiene otros mods instalados, muestra un ítem al azar de uno de ellos girando en grande:
 *       hay que adivinar de qué mod es.</li>
 *   <li>Además (o si no hay mods), preguntas de trivia con 3 pistas sobre mods famosos.</li>
 * </ul>
 */
public class GuessModGame extends QuizGame {
	private record Trivia(String mod, List<String> aliases, String... clues) {
	}

	private static final List<Trivia> TRIVIA = List.of(
		new Trivia("Create", List.of("create mod"),
			"Todo funciona con rotación: ejes, engranajes y correas.", "Las máquinas consumen 'estrés' (SU).", "Su material base es la aleación de andesita."),
		new Trivia("Sodium", List.of("sodio"),
			"Su objetivo es subir muchísimo los FPS.", "Reescribe el motor de renderizado del juego.", "Se suele instalar junto a Iris para usar shaders."),
		new Trivia("Iris", List.of("iris shaders"),
			"Sirve para cargar shaders.", "Funciona en Fabric y suele ir junto a Sodium.", "Acepta packs de shaders hechos para OptiFine."),
		new Trivia("OptiFine", List.of("optifine hd", "optifain"),
			"Famoso por el zoom con la tecla C.", "Añade shaders, texturas conectadas y más opciones gráficas.", "Tiene su propio instalador y sus capas son muy conocidas."),
		new Trivia("Just Enough Items", List.of("jei"),
			"Muestra una lista de todos los ítems al lado del inventario.", "Con un clic ves cómo se fabrica cualquier cosa.", "Se le conoce por tres letras."),
		new Trivia("Twilight Forest", List.of("el bosque crepuscular", "bosque crepuscular"),
			"Para entrar, tiras un diamante a un estanque rodeado de flores.", "Es una dimensión de bosque eterno en penumbra.", "Jefes: la Naga, el Liche y la Hidra."),
		new Trivia("Applied Energistics 2", List.of("ae2", "applied energistics"),
			"Guarda miles de ítems como si fueran datos digitales.", "Usa cuarzo certus y discos de almacenamiento.", "Su red se llama ME."),
		new Trivia("Thaumcraft", List.of("taumcraft"),
			"Magia basada en aspectos e investigación.", "Tu libro guía es el Thaumonomicon.", "Usa varitas y vis para lanzar hechizos."),
		new Trivia("Tinkers' Construct", List.of("tinkers construct", "tinkers", "tinker construct"),
			"Armas y herramientas armadas pieza por pieza.", "Funde metales en una fundición (smeltery).", "Agrega islas flotantes de slime."),
		new Trivia("Botania", List.of(),
			"Magia natural basada en flores.", "Las flores generan maná que se guarda en una piscina.", "Su guía es el Lexica Botania."),
		new Trivia("IndustrialCraft 2", List.of("industrialcraft", "ic2", "industrial craft"),
			"Uno de los mods técnicos más antiguos.", "Su energía se mide en EU.", "Puedes construir un reactor nuclear (y que explote)."),
		new Trivia("BuildCraft", List.of("build craft"),
			"Famoso por sus tuberías que transportan ítems.", "Tiene motores y una cantera (quarry) que excava sola.", "Es de los mods técnicos clásicos de la vieja escuela."),
		new Trivia("Pixelmon", List.of(),
			"Agrega criaturas que capturas con bolas especiales.", "Puedes tener un equipo de hasta 6 y pelear por turnos.", "Está inspirado en una saga de monstruos de bolsillo muy famosa."),
		new Trivia("Mekanism", List.of("mekanismo"),
			"Procesa los minerales para multiplicar lo que obtienes.", "Tiene un minero digital y una mochila propulsora (jetpack).", "Incluye un reactor de fusión."),
		new Trivia("Galacticraft", List.of("galactic craft"),
			"Construyes cohetes para viajar al espacio.", "Necesitas oxígeno para sobrevivir fuera de la Tierra.", "El primer destino es la Luna."),
		new Trivia("Origins", List.of("origenes"),
			"Al entrar al mundo eliges una raza con habilidades y debilidades.", "Algunas opciones: Avian, Elytrian o Merling.", "Cambia por completo cómo juegas supervivencia."),
		new Trivia("Waystones", List.of("waystone"),
			"Piedras especiales que activas en tus viajes.", "Te permiten teletransportarte entre ellas.", "Ideal para mundos grandes sin caminar tanto."),
		new Trivia("Alex's Mobs", List.of("alexs mobs", "alex mobs"),
			"Agrega decenas de animales y criaturas nuevas.", "Hay gorilas, cocodrilos, elefantes y más.", "Cada mob tiene comportamientos y drops propios."),
		new Trivia("Ice and Fire", List.of("ice and fire dragons", "hielo y fuego"),
			"Dragones de fuego, hielo y rayo que puedes criar.", "También trae serpientes marinas y cíclopes.", "Puedes montar a tu dragón."),
		new Trivia("Farmer's Delight", List.of("farmers delight", "farmer delight"),
			"Expande la cocina y la agricultura.", "Tiene una olla de cocina y una tabla de cortar.", "Agrega cuchillos y muchas comidas nuevas."),
		new Trivia("The Aether", List.of("aether", "el aether"),
			"Una dimensión de islas flotantes en el cielo.", "El portal se hace con piedra luminosa y se activa con agua.", "Hay aves llamadas Moa que puedes montar."),
		new Trivia("JourneyMap", List.of("journey map"),
			"Te dibuja un mapa mientras exploras.", "Puedes marcar puntos de referencia (waypoints).", "Muestra un minimapa en una esquina de la pantalla."),
		new Trivia("Lucky Block", List.of("lucky blocks", "bloque de la suerte"),
			"Un bloque amarillo con un signo de interrogación.", "Al romperlo puede pasar algo increíble o terrible.", "Clásico de los videos de minijuegos y carreras."),
		new Trivia("Biomes O' Plenty", List.of("biomes o plenty", "biomes oplenty", "bop"),
			"Agrega decenas de biomas nuevos.", "Trae árboles, flores y plantas nuevas.", "Su nombre lleva un apóstrofe."),
		new Trivia("Ender IO", List.of("enderio", "ender i o"),
			"Sus conductos llevan energía, ítems y fluidos en un solo bloque.", "Usa aleaciones como el acero oscuro.", "Usa frascos de almas (soul vials) para atrapar mobs."));

	private static final Set<String> SKIP_NAMESPACES = Set.of("minecraft", "tukigames", "c", "fabric", "brigadier", "java");
	private final List<Question> questions = new ArrayList<>();

	public GuessModGame(GameManager gm, ServerLevel level, BlockPos origin, List<UUID> players, int param) {
		super(gm, level, origin, players, param, 8, 35);
		Map<String, List<Item>> byMod = new HashMap<>();
		for (Item item : BuiltInRegistries.ITEM) {
			Identifier id = BuiltInRegistries.ITEM.getKey(item);
			String ns = id.getNamespace();
			if (!SKIP_NAMESPACES.contains(ns) && !ns.startsWith("fabric")) {
				byMod.computeIfAbsent(ns, k -> new ArrayList<>()).add(item);
			}
		}
		List<Trivia> trivia = new ArrayList<>(TRIVIA);
		Collections.shuffle(trivia, new java.util.Random(random.nextLong()));
		List<String> mods = new ArrayList<>(byMod.keySet());
		Collections.shuffle(mods, new java.util.Random(random.nextLong()));
		int modIdx = 0;
		for (int i = 0; i < rounds; i++) {
			boolean useMod = !mods.isEmpty() && (i % 2 == 0 || trivia.isEmpty());
			if (useMod) {
				String ns = mods.get(modIdx++ % mods.size());
				List<Item> items = byMod.get(ns);
				questions.add(new ItemQuestion(ns, items.get(random.nextInt(items.size()))));
			} else if (!trivia.isEmpty()) {
				questions.add(new TriviaQuestion(trivia.remove(0)));
			}
		}
	}

	@Override
	public String displayName() {
		return "Adivina el Mod";
	}

	@Override
	public String howToPlay() {
		return "Aparece un ítem de un mod instalado o pistas sobre un mod famoso. Escribe el nombre del mod en el chat.";
	}

	@Override
	protected Question nextQuestion() {
		return questions.isEmpty() ? null : questions.remove(0);
	}

	private static String modName(String ns) {
		return FabricLoader.getInstance().getModContainer(ns).map(c -> c.getMetadata().getName()).orElse(ns);
	}

	private Display.TextDisplay spawnText(Component text, double yOffset, float scale) {
		Display.TextDisplay d = EntityTypes.TEXT_DISPLAY.create(level, EntitySpawnReason.COMMAND);
		if (d == null) {
			return null;
		}
		d.snapTo(stage.x, stage.y + yOffset, stage.z + 6);
		d.setText(text);
		d.setLineWidth(260);
		d.setBackgroundColor(0xC0101018);
		d.setBillboardConstraints(Display.BillboardConstraints.CENTER);
		d.setTransformation(new Transformation(null, null, new Vector3f(scale, scale, scale), null));
		d.setViewRange(4F);
		level.addFreshEntity(d);
		return d;
	}

	private class ItemQuestion implements Question {
		private final String ns;
		private final Item item;
		private Display.ItemDisplay display;
		private Display.TextDisplay label;

		ItemQuestion(String ns, Item item) {
			this.ns = ns;
			this.item = item;
		}

		@Override
		public String answer() {
			return modName(ns);
		}

		@Override
		public List<String> accepted() {
			return List.of(modName(ns), ns, ns.replace('_', ' '));
		}

		@Override
		public void show() {
			display = EntityTypes.ITEM_DISPLAY.create(level, EntitySpawnReason.COMMAND);
			if (display != null) {
				display.snapTo(stage.x, stage.y, stage.z + 6);
				display.setItemStack(new ItemStack(item));
				display.setItemTransform(ItemDisplayContext.FIXED);
				display.setViewRange(4F);
				display.setTransformation(new Transformation(null, null, new Vector3f(5F, 5F, 5F), null));
				level.addFreshEntity(display);
			}
			label = spawnText(Component.literal("¿De qué mod es este ítem?").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), 3.2, 1.6F);
		}

		@Override
		public void update(int elapsed, int total) {
			if (display != null && elapsed % 20 == 0) {
				float angle = (float) Math.toRadians(elapsed * 4.5F);
				display.setTransformationInterpolationDelay(0);
				display.setTransformationInterpolationDuration(20);
				display.setTransformation(new Transformation(null, new Quaternionf().rotateY(angle), new Vector3f(5F, 5F, 5F), null));
			}
			if (label != null && elapsed == total / 2) {
				label.setText(Component.literal("¿De qué mod es?\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
					.append(Component.literal("Ítem: ").withStyle(ChatFormatting.GRAY))
					.append(item.getName(new ItemStack(item)).copy().withStyle(ChatFormatting.WHITE)));
			}
		}

		@Override
		public void hide() {
			if (display != null) {
				display.discard();
			}
			if (label != null) {
				label.discard();
			}
		}

		@Override
		public Component hint(int elapsed, int total) {
			return Component.literal(letterHint(answer(), elapsed, total)).withStyle(ChatFormatting.WHITE);
		}
	}

	private class TriviaQuestion implements Question {
		private final Trivia trivia;
		private Display.TextDisplay text;
		private int shownClues;

		TriviaQuestion(Trivia trivia) {
			this.trivia = trivia;
		}

		@Override
		public String answer() {
			return trivia.mod();
		}

		@Override
		public List<String> accepted() {
			List<String> list = new ArrayList<>(trivia.aliases());
			list.add(trivia.mod());
			return list;
		}

		private Component render() {
			var c = Component.literal("¿Qué mod es?\n\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
			for (int i = 0; i < shownClues; i++) {
				c.append(Component.literal((i + 1) + ". " + trivia.clues()[i] + "\n").withStyle(ChatFormatting.WHITE));
			}
			return c;
		}

		@Override
		public void show() {
			shownClues = 1;
			text = spawnText(render(), 0, 2.2F);
		}

		@Override
		public void update(int elapsed, int total) {
			int want = 1 + Math.min(trivia.clues().length - 1, elapsed / (total / 3));
			if (want != shownClues && text != null) {
				shownClues = want;
				text.setText(render());
				cl.itstuki.tukigames.util.Fx.sound(audience(), net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME.value(), 0.8F, 1.3F);
			}
		}

		@Override
		public void hide() {
			if (text != null) {
				text.discard();
			}
		}

		@Override
		public Component hint(int elapsed, int total) {
			return Component.literal("Pista " + shownClues + "/" + trivia.clues().length + "   " + letterHint(trivia.mod(), elapsed, total))
				.withStyle(ChatFormatting.WHITE);
		}
	}

	@SuppressWarnings("unused")
	private static List<String> list(String... s) {
		return Arrays.asList(s);
	}
}
