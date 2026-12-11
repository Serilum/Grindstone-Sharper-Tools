package com.serilum.grindstonesharpertools.util;

import com.serilum.grindstonesharpertools.config.ConfigHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Util {
	public static void updateName(ItemStack itemstack, int uses) {
		if (!ConfigHandler.showUsesLeftInItemName) {
			return;
		}

		String prefix = ConfigHandler.nameUsesPrefix;
		Component hoverName = itemstack.getHoverName();
		String name = hoverName.getString();
		List<Component> flatList = getFlatList(hoverName);

		flatList.removeIf(component -> component.toString().contains(prefix));
		if (uses > 0) {
			Style last = Style.EMPTY;
			if (!flatList.isEmpty()) {
				last = flatList.getLast().getStyle();
			}

			flatList.add(Component.literal(" " + ConfigHandler.nameUsesPrefix + uses + ConfigHandler.nameUsesSuffix).withStyle(last));
		}

		MutableComponent mutableComponent = Component.empty();
		for (Component component : flatList) {
			mutableComponent.append(component);
		}

		itemstack.set(DataComponents.CUSTOM_NAME, mutableComponent);

		if (uses == 0) {
			if ((new ItemStack(itemstack.getItem()).getHoverName().getString()).equals(itemstack.getHoverName().getString())) {
				itemstack.remove(DataComponents.CUSTOM_NAME);
			}
		}
	}

	public static List<Component> getFlatList(Component component) {
		List<Component> flatList = new ArrayList<>();

		component.visitUnbounded((style, contents) -> {
			if (!contents.isEmpty()) {
				flatList.add(Component.literal(contents).withStyle(style));
			}

			return Optional.empty();
		}, Style.EMPTY);

		return flatList;
	}
}