package com.doruk.aotmod;

import com.doruk.aotmod.item.ModItems;
import com.doruk.aotmod.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AotMod implements ModInitializer {
    public static final String MOD_ID = "aotmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.registerModItems();
        ModNetworking.registerC2SPackets();
        LOGGER.info("AOT Mod (Cift Kanca Q/E + 9 Titans) yuklendi!");
    }
}
