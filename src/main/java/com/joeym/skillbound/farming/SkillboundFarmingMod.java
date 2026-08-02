package com.joeym.skillbound.farming;

import com.joeym.skillbound.gameplay.FarmingXpHandler;
import net.fabricmc.api.ModInitializer;

public final class SkillboundFarmingMod implements ModInitializer {
    @Override
    public void onInitialize() {
        FarmingXpHandler.register();
    }
}
