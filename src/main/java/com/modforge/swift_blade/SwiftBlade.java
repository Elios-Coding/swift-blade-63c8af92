package com.modforge.swift_blade;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SwiftBlade implements ModInitializer {

    public static final String MOD_ID = "swift_blade";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static class SwiftBladeToolMaterial implements ToolMaterial {
        public static final SwiftBladeToolMaterial INSTANCE = new SwiftBladeToolMaterial();

        @Override
        public int getDurability() {
            return 500;
        }

        @Override
        public float getMiningSpeedMultiplier() {
            return 1.5f; // Standard for swords
        }

        @Override
        public float getAttackDamage() {
            return 2.5f; // Base attack damage for the material
        }

        @Override
        public int getMiningLevel() {
            return 2; // Iron level
        }

        @Override
        public int getEnchantability() {
            return 15;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.ofItems(Items.FEATHER, Items.IRON_INGOT);
        }
    }

    private static class SwiftBladeItem extends SwordItem {
        public SwiftBladeItem(ToolMaterial toolMaterial, Settings settings) {
            super(toolMaterial, settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1)); // 5 seconds of Speed II

            ItemStack itemStack = user.getStackInHand(hand);
            itemStack.damage(1, user, LivingEntity.getSlotForHand(hand));

            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST, SoundCategory.PLAYERS, 1.0F, 1.0F);

            return TypedActionResult.success(itemStack);
        }
    }

    public static final Item SWIFT_BLADE = new SwiftBladeItem(SwiftBladeToolMaterial.INSTANCE,
            new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(SwiftBladeToolMaterial.INSTANCE, 3, -2.4f)));

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "swift_blade"), SWIFT_BLADE);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(content -> {
            content.add(SWIFT_BLADE);
        });
    }
}
