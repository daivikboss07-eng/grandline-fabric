package com.grandline.item;

import com.grandline.GrandLineMod;
import com.grandline.system.DevilFruit;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

public class ModItems {
    private static final FoodProperties FRUIT_FOOD = new FoodProperties.Builder()
        .nutrition(4)
        .saturationModifier(0.3f)
        .alwaysEdible()
        .build();

    public static Item FLAME_FRUIT;
    public static Item RUBBER_FRUIT;
    public static Item QUAKE_FRUIT;
    public static Item ICE_FRUIT;
    public static Item SEASTONE_ELIXIR;
    public static Item SEA_KING_CUTLASS;
    public static Item ADMIRALS_SABER;
    public static Item BELLY_COIN;

    public static CreativeModeTab GRANDLINE_TAB;

    private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, GrandLineMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void register() {
        FLAME_FRUIT = registerItem("flame_fruit", p -> new DevilFruitItem(DevilFruit.FLAME, p),
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).food(FRUIT_FOOD));
        RUBBER_FRUIT = registerItem("rubber_fruit", p -> new DevilFruitItem(DevilFruit.RUBBER, p),
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).food(FRUIT_FOOD));
        QUAKE_FRUIT = registerItem("quake_fruit", p -> new DevilFruitItem(DevilFruit.QUAKE, p),
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).food(FRUIT_FOOD));
        ICE_FRUIT = registerItem("ice_fruit", p -> new DevilFruitItem(DevilFruit.ICE, p),
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).food(FRUIT_FOOD));

        SEASTONE_ELIXIR = registerItem("seastone_elixir", SeastoneElixirItem::new,
            new Item.Properties().stacksTo(16).rarity(Rarity.RARE).food(FRUIT_FOOD));

        SEA_KING_CUTLASS = registerItem("sea_king_cutlass",
            p -> new SignatureBladeItem(8.0f, 6.0, 20, p),
            new Item.Properties().sword(ToolMaterial.DIAMOND, 3.0f, -2.2f).rarity(Rarity.RARE));

        ADMIRALS_SABER = registerItem("admirals_saber",
            p -> new SignatureBladeItem(11.0f, 8.0, 28, p),
            new Item.Properties().sword(ToolMaterial.NETHERITE, 4.0f, -2.5f).rarity(Rarity.EPIC));

        BELLY_COIN = registerItem("belly_coin", BellyCoinItem::new,
            new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON));

        ResourceKey<CreativeModeTab> tabKey = ResourceKey.create(Registries.CREATIVE_MODE_TAB, GrandLineMod.id("main"));
        GRANDLINE_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            tabKey,
            FabricItemGroup.builder()
                .icon(() -> new ItemStack(FLAME_FRUIT))
                .title(Component.translatable("itemGroup.grandline.main"))
                .displayItems((params, output) -> {
                    output.accept(FLAME_FRUIT);
                    output.accept(RUBBER_FRUIT);
                    output.accept(QUAKE_FRUIT);
                    output.accept(ICE_FRUIT);
                    output.accept(SEASTONE_ELIXIR);
                    output.accept(SEA_KING_CUTLASS);
                    output.accept(ADMIRALS_SABER);
                    output.accept(BELLY_COIN);
                })
                .build()
        );
    }
}
