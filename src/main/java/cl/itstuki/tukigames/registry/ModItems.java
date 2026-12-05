package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.item.AsmrItems;
import cl.itstuki.tukigames.item.BonkHammerItem;
import cl.itstuki.tukigames.item.ChileItems;
import cl.itstuki.tukigames.item.CursedItems;
import cl.itstuki.tukigames.item.GameRemoteItem;
import cl.itstuki.tukigames.item.HuasoItems;
import net.minecraft.world.item.equipment.ArmorType;
import cl.itstuki.tukigames.item.DisguiseWandItem;
import cl.itstuki.tukigames.item.FakeTotemItem;
import cl.itstuki.tukigames.item.KnockbackStickItem;
import cl.itstuki.tukigames.item.MurderKnifeItem;
import cl.itstuki.tukigames.item.RevolverItem;
import cl.itstuki.tukigames.item.SwapWandItem;
import cl.itstuki.tukigames.item.TooltipItem;
import cl.itstuki.tukigames.item.VoteItem;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
	public static final Item KNOCKBACK_STICK = register("knockback_stick", KnockbackStickItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item BONK_HAMMER = register("bonk_hammer", BonkHammerItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item SWAP_WAND = register("swap_wand", SwapWandItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item FAKE_TOTEM = register("fake_totem", FakeTotemItem::new,
		new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item MURDER_KNIFE = register("murder_knife", MurderKnifeItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
	public static final Item REVOLVER = register("revolver", RevolverItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
	public static final Item DISGUISE_WAND = register("disguise_wand", DisguiseWandItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item TUKI_COIN = register("tuki_coin", p -> new TooltipItem(p, "item.tukigames.tuki_coin.desc"),
		new Item.Properties().stacksTo(64));

	public static final Item VOTE_POOP = register("vote_poop", p -> new VoteItem(p, 1), new Item.Properties().stacksTo(1));
	public static final Item VOTE_MEH = register("vote_meh", p -> new VoteItem(p, 2), new Item.Properties().stacksTo(1));
	public static final Item VOTE_GOOD = register("vote_good", p -> new VoteItem(p, 3), new Item.Properties().stacksTo(1));
	public static final Item VOTE_EPIC = register("vote_epic", p -> new VoteItem(p, 4), new Item.Properties().stacksTo(1));
	public static final Item VOTE_LEGENDARY = register("vote_legendary", p -> new VoteItem(p, 5),
		new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	public static final Item GAME_REMOTE = register("game_remote", GameRemoteItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item FIDGET_SPINNER = register("fidget_spinner", AsmrItems.FidgetSpinner::new,
		new Item.Properties().stacksTo(1));
	public static final Item ASMR_KEYBOARD = register("asmr_keyboard", AsmrItems.AsmrKeyboard::new,
		new Item.Properties().stacksTo(1));
	public static final Item SLIME_TOY = register("slime_toy",
		p -> new AsmrItems.ClickItem(p, "item.tukigames.slime_toy.desc", ModSounds.SLIME_SQUISH, 0.7F, 0.6F, 6, true),
		new Item.Properties().stacksTo(16));
	public static final Item POP_IT = register("pop_it",
		p -> new AsmrItems.ClickItem(p, "item.tukigames.pop_it.desc", ModSounds.POP, 0.8F, 0.8F, 3, false),
		new Item.Properties().stacksTo(1));
	public static final Item BUBBLE_WRAP = register("bubble_wrap",
		p -> new AsmrItems.ClickItem(p, "item.tukigames.bubble_wrap.desc", ModSounds.BUBBLE_POP, 0.85F, 0.5F, 2, false),
		new Item.Properties().durability(40));

	public static final Item CURSED_COOKIE = register("cursed_cookie", CursedItems.CursedCookie::new,
		new Item.Properties().food(net.minecraft.world.food.Foods.COOKIE).rarity(Rarity.UNCOMMON));
	public static final Item CURSED_MIRROR = register("cursed_mirror", CursedItems.CursedMirror::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	public static final Item COMPLETO = register("completo",
		p -> new ChileItems.ChileanFood(p, ChileItems.ChileanFood.Kind.COMPLETO, "item.tukigames.completo.desc"),
		new Item.Properties().food(ChileItems.food(8, 0.8F)));
	public static final Item EMPANADA = register("empanada",
		p -> new ChileItems.ChileanFood(p, ChileItems.ChileanFood.Kind.EMPANADA, "item.tukigames.empanada.desc"),
		new Item.Properties().food(ChileItems.food(7, 0.7F)));
	public static final Item SOPAIPILLA = register("sopaipilla",
		p -> new ChileItems.ChileanFood(p, ChileItems.ChileanFood.Kind.SOPAIPILLA, "item.tukigames.sopaipilla.desc"),
		new Item.Properties().food(ChileItems.food(4, 0.5F)));
	public static final Item MOTE_CON_HUESILLO = register("mote_con_huesillo",
		p -> new ChileItems.ChileanFood(p, ChileItems.ChileanFood.Kind.MOTE, "item.tukigames.mote_con_huesillo.desc"),
		new Item.Properties().stacksTo(16).food(ChileItems.food(4, 0.4F), net.minecraft.world.item.component.Consumables.DEFAULT_DRINK));
	public static final Item VOLANTIN = register("volantin", ChileItems.Volantin::new, new Item.Properties().stacksTo(1));
	public static final Item TROMPO = register("trompo", ChileItems.Trompo::new, new Item.Properties().stacksTo(1));

	public static final Item CHUPALLA = register("chupalla", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASO, ArmorType.HELMET));
	public static final Item HUASO_MANTA = register("huaso_manta", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASO, ArmorType.CHESTPLATE));
	public static final Item HUASO_PANTALON = register("huaso_pantalon", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASO, ArmorType.LEGGINGS));
	public static final Item HUASO_BOTAS = register("huaso_botas", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASO, ArmorType.BOOTS));
	public static final Item HUASA_VESTIDO = register("huasa_vestido", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASA, ArmorType.CHESTPLATE));
	public static final Item HUASA_FALDA = register("huasa_falda", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASA, ArmorType.LEGGINGS));
	public static final Item HUASA_ZAPATOS = register("huasa_zapatos", Item::new,
		new Item.Properties().humanoidArmor(HuasoItems.HUASA, ArmorType.BOOTS));
	public static final Item PANUELO = register("panuelo", HuasoItems.Panuelo::new, new Item.Properties().stacksTo(1));

	public static final Item WATCHER_SPAWN_EGG = spawnEgg("watcher_spawn_egg", ModEntities.WATCHER);
	public static final Item GLITCH_DOUBLE_SPAWN_EGG = spawnEgg("glitch_double_spawn_egg", ModEntities.GLITCH_DOUBLE);
	public static final Item SCREAMING_CHICKEN_SPAWN_EGG = spawnEgg("screaming_chicken_spawn_egg", ModEntities.SCREAMING_CHICKEN);
	public static final Item PINGUININI_SPAWN_EGG = spawnEgg("pinguinini_spawn_egg", ModEntities.PINGUININI);
	public static final Item SAPITO_SANDIATTI_SPAWN_EGG = spawnEgg("sapito_sandiatti_spawn_egg", ModEntities.SAPITO_SANDIATTI);
	public static final Item STRETCHED_CHICKEN_SPAWN_EGG = spawnEgg("stretched_chicken_spawn_egg", ModEntities.STRETCHED_CHICKEN);
	public static final Item GRIN_CUBE_SPAWN_EGG = spawnEgg("grin_cube_spawn_egg", ModEntities.GRIN_CUBE);
	public static final Item QUILTRO_SPAWN_EGG = spawnEgg("quiltro_spawn_egg", ModEntities.QUILTRO);
	public static final Item PUDU_SPAWN_EGG = spawnEgg("pudu_spawn_egg", ModEntities.PUDU);

	public static final Item[] VOTES = {VOTE_POOP, VOTE_MEH, VOTE_GOOD, VOTE_EPIC, VOTE_LEGENDARY};

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, TukiGames.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}

	private static Item spawnEgg(String name, EntityType<?> type) {
		return register(name, SpawnEggItem::new, new Item.Properties().spawnEgg(type));
	}

	public static void init() {
	}

	private ModItems() {
	}
}
