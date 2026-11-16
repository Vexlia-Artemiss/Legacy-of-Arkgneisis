package data.scripts.campaign.colonial.commercial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.population.CoreImmigrationPluginImpl;
import data.ids.LoA_Ids;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.commercial.intel.LoA_GatewayGrowth2Intel;
import data.world.anarakaad.LoA_AnarakaadProcGenerator;
import data.world.anarakaad.LoA_GatewaySystem;

/**
 * Author: SafariJohn
 */
public class LoA_GatewayGrowth2 implements LoA_ColonialDevEventScript {
    private boolean done = false;

    @Override
    public boolean isReady() {
        MarketAPI market = Global.getSector().getEconomy().getMarket(
                    LoA_GatewaySystem.GATEWAY.id + LoA_AnarakaadProcGenerator.MARKET_SUFFIX);
        if (market == null || market.isPlanetConditionMarketOnly()
                    || !market.getFactionId().equals(LoA_Ids.LoA_Factions.COLONY)) {
            done = true;
            return false;
        }

        float delay = market.getMemoryWithoutUpdate().getExpire(LoA_GatewayGrowth1.GROWTH_DELAY);

        if (delay > 0) {
            return false;
        }


        return true;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void startEvent() {
        MarketAPI market = Global.getSector().getEconomy().getMarket(
                    LoA_GatewaySystem.GATEWAY.id + LoA_AnarakaadProcGenerator.MARKET_SUFFIX);
        if (market != null) {
            CoreImmigrationPluginImpl.increaseMarketSize(market);
        }


        // Intel
        Global.getSector().getIntelManager().addIntel(new LoA_GatewayGrowth2Intel());

        done = true;
    }

}
