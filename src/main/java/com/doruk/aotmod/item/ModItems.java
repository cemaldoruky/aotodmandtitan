package com.doruk.aotmod.item;

import com.doruk.aotmod.AotMod;
import com.doruk.aotmod.titan.TitanType;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item ODM_GEAR = registerItem("odm_gear",
            new OdmGearItem(new FabricItemSettings().maxCount(1).maxDamage(500)));
    public static final Item ULTRAHARD_BLADE = registerItem("ultrahard_blade",
            new UltrahardBladeItem(new FabricItemSettings().maxDamage(120)));
    public static final Item GAS_CANISTER = registerItem("gas_canister",
            new GasCanisterItem(new FabricItemSettings().maxCount(16)));
    public static final Item WAR_HAMMER_WEAPON = registerItem("war_hammer_weapon",
            new SwordItem(ToolMaterials.NETHERITE, 10, -2.4F, new FabricItemSettings().maxDamage(250)));

    public static final Item SERUM_ATTACK = registerItem("serum_attack",
            new TitanSerumItem(TitanType.ATTACK, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_COLOSSAL = registerItem("serum_colossal",
            new TitanSerumItem(TitanType.COLOSSAL, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_ARMORED = registerItem("serum_armored",
            new TitanSerumItem(TitanType.ARMORED, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_FEMALE = registerItem("serum_female",
            new TitanSerumItem(TitanType.FEMALE, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_WAR_HAMMER = registerItem("serum_war_hammer",
            new TitanSerumItem(TitanType.WAR_HAMMER, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_BEAST = registerItem("serum_beast",
            new TitanSerumItem(TitanType.BEAST, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_JAW = registerItem("serum_jaw",
            new TitanSerumItem(TitanType.JAW, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_CART = registerItem("serum_cart",
            new TitanSerumItem(TitanType.CART, new FabricItemSettings().maxCount(1)));
    public static final Item SERUM_FOUNDING = registerItem("serum_founding",
            new TitanSerumItem(TitanType.FOUNDING, new FabricItemSettings().maxCount(1)));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(AotMod.MOD_ID, name), item);
    }

    public static void registerModItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(ODM_GEAR);
            entries.add(ULTRAHARD_BLADE);
            entries.add(GAS_CANISTER);
            entries.add(WAR_HAMMER_WEAPON);
            entries.add(SERUM_ATTACK);
            entries.add(SERUM_COLOSSAL);
            entries.add(SERUM_ARMORED);
            entries.add(SERUM_FEMALE);
            entries.add(SERUM_WAR_HAMMER);
            entries.add(SERUM_BEAST);
            entries.add(SERUM_JAW);
            entries.add(SERUM_CART);
            entries.add(SERUM_FOUNDING);
        });
    }
}
