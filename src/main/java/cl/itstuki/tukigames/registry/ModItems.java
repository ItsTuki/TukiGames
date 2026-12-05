package cl.itstuki.tukigames.registry;

import cl.itstuki.tukigames.TukiGames;
import cl.itstuki.tukigames.item.BonkHammerItem;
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

	public static final Item WATCHER_SPAWN_EGG = spawnEgg("watcher_spawn_egg", ModEntities.WATCHER);
	public static final Item GLITCH_DOUBLE_SPAWN_EGG = spawnEgg("glitch_double_spawn_egg", ModEntities.GLITCH_DOUBLE);
	public static final Item SCREAMING_CHICKEN_SPAWN_EGG = spawnEgg("screaming_chicken_spawn_egg", ModEntities.SCREAMING_CHICKEN);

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
