package elytraplate;

import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;

import it.unimi.dsi.fastutil.objects.Object2IntMap;

@EventBusSubscriber
public class Events {
	@SubscribeEvent
	public static void anvil(AnvilUpdateEvent event) {
		ItemStack left = event.getLeft();
		ItemStack right = event.getRight();
		ItemStack output = event.getOutput();
		if (!output.isEmpty() || left.isEmpty() || right.isEmpty())
			return;
		boolean isChestArmor = left.get(DataComponents.EQUIPPABLE) instanceof Equippable equippable && equippable.slot() == EquipmentSlot.CHEST;
		if (!isChestArmor || !right.has(DataComponents.GLIDER) || left.has(DataComponents.GLIDER))
			return;
		ItemStack result = left.copy();
		combineStackData(result, left, right);
		event.setOutput(result);
		event.setMaterialCost(1);
		event.setXpCost(5);
	}

	public static void combineStackData(ItemStack target, ItemStack sourceA, ItemStack sourceB) {
		target.set(DataComponents.GLIDER, sourceB.get(DataComponents.GLIDER));
		ItemEnchantments enchantments = combineEnchantments(sourceA, sourceB);
		if (!enchantments.isEmpty())
			target.set(DataComponents.ENCHANTMENTS, enchantments);
		int durabilityA = sourceA.get(DataComponents.MAX_DAMAGE);
		int durabilityB = sourceB.get(DataComponents.MAX_DAMAGE);
		int remainingA = durabilityA - sourceA.get(DataComponents.DAMAGE);
		int remainingB = durabilityB - sourceB.get(DataComponents.DAMAGE);
		int durability = durabilityA + durabilityB;
		int remaining = remainingA + remainingB;
		target.set(DataComponents.MAX_DAMAGE, durability);
		target.set(DataComponents.DAMAGE, durability - remaining);
	}

	public static ItemEnchantments combineEnchantments(ItemStack stackA, ItemStack stackB) {
		return mergeEnchantments(stackA.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY), stackB.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
	}

	public static ItemEnchantments mergeEnchantments(ItemEnchantments enchantsA, ItemEnchantments enchantsB) {
		if (enchantsA.isEmpty() || enchantsB.isEmpty())
			return enchantsA.isEmpty() ? enchantsB : enchantsA;
		ItemEnchantments.Mutable enchants = new ItemEnchantments.Mutable(enchantsA);
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantsB.entrySet()) {
			Holder<Enchantment> enchantment = entry.getKey();
			if (enchants.getLevel(enchantment) < entry.getValue())
				enchants.set(enchantment, entry.getValue());
		}
		return enchants.toImmutable();
	}
}