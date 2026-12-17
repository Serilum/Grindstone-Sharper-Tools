package com.serilum.grindstonesharpertools.util;

import com.natamus.collective.services.Services;
import com.serilum.grindstonesharpertools.config.ConfigHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class Util {
	public static boolean isSharpenable(ItemStack itemStack) {
		return Services.TOOLFUNCTIONS.isTool(itemStack) || Services.TOOLFUNCTIONS.isSword(itemStack) || Services.TOOLFUNCTIONS.isSpear(itemStack);
	}

	public static boolean isMeleeAttack(DamageSource damageSource) {
		return damageSource.is(DamageTypes.PLAYER_ATTACK) && !damageSource.isIndirect();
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
				last = flatList.get(flatList.size() - 1).getStyle();
			}

			flatList.add(Component.literal(" " + ConfigHandler.nameUsesPrefix + uses + ConfigHandler.nameUsesSuffix).withStyle(last));
		}

		MutableComponent mutableComponent = MutableComponent.create(ComponentContents.EMPTY);
		for (Component component : flatList) {
			mutableComponent.append(component);
		}

		itemstack.setHoverName(mutableComponent);

		if (uses == 0) {
			if ((new ItemStack(itemstack.getItem()).getHoverName().getString()).equals(getUndecoratedName(itemstack).getString())) {
				itemstack.resetHoverName();
			}
		}
	}

	public static Component getUndecoratedName(ItemStack itemStack) {
		if (itemStack.hasCustomHoverName()) {
			try {
				Component customName = Component.Serializer.fromJson(itemStack.getTagElement(ItemStack.TAG_DISPLAY).getString(ItemStack.TAG_DISPLAY_NAME));
				if (customName != null) {
					return customName;
				}
			}
			catch (Exception ignored) { }
		}

		return itemStack.getItem().getName(itemStack);
	}
}
