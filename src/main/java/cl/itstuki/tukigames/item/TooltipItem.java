package cl.itstuki.tukigames.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Ítem con una línea de descripción bajo el nombre. */
public class TooltipItem extends Item {
	private final String descKey;

	public TooltipItem(Properties properties, String descKey) {
		super(properties);
		this.descKey = descKey;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		builder.accept(Component.translatable(descKey).withStyle(ChatFormatting.GRAY));
	}
}
