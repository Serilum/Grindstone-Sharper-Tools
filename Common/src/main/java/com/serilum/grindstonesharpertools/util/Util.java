package com.serilum.grindstonesharpertools.util;

import com.natamus.collective.services.Services;
import com.serilum.grindstonesharpertools.config.ConfigHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class Util {
	public static boolean isSharpenable(ItemStack itemStack) {
		return Services.TOOLFUNCTIONS.isTool(itemStack) || Services.TOOLFUNCTIONS.isSword(itemStack) || Services.TOOLFUNCTIONS.isSpear(itemStack);
	}

	public static boolean isMeleeAttack(DamageSource damageSource) {
		return damageSource.is(DamageTypeTags.IS_PLAYER_ATTACK) && damageSource.isDirect();
	}

	public static void updateName(ItemStack itemstack, int uses) {
		if (!ConfigHandler.showUsesLeftInItemName) {
			return;
		}

		String prefix = ConfigHandler.nameUsesPrefix;
		List<Component> flatList = getUndecoratedName(itemstack).toFlatList();

		flatList.removeIf(component -> component.toString().contains(prefix));
		if (uses > 0) {
			Style last = Style.EMPTY;
			if (flatList.size() > 0) {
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
			if ((new ItemStack(itemstack.getItem()).getHoverName().getString()).equals(getUndecoratedName(itemstack).getString())) {
				itemstack.remove(DataComponents.CUSTOM_NAME);
			}
		}
	}

	public static Component getUndecoratedName(ItemStack itemStack) {
		Component customName = itemStack.get(DataComponents.CUSTOM_NAME);
		if (customName != null) {
			return customName;
		}

		Component itemName = itemStack.get(DataComponents.ITEM_NAME);
		if (itemName != null) {
			return itemName;
		}

		return itemStack.getItem().getName(itemStack);
	}
}
