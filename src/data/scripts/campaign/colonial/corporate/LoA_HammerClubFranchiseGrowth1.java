package data.scripts.campaign.colonial.corporate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.population.CoreImmigrationPluginImpl;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.corporate.intel.LoA_HammerClubFranchiseGrowthIntel;

/**
 * Author: SafariJohn
 */
public class LoA_HammerClubFranchiseGrowth1 implements LoA_ColonialDevEventScript {
    private MarketAPI franchise;

    public LoA_HammerClubFranchiseGrowth1() {
        franchise = null;
    }

    @Override
    public boolean isReady() {
        for (MarketAPI m : Global.getSector().getEconomy().getMarketsCopy()) {
            if (m.getId().startsWith(LoA_FranchiseStation.MARKET_ID_BASE)
                        && m.getFactionId().equals(LoA_Factions.HAMMER)) {
                franchise = m;
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        CoreImmigrationPluginImpl.increaseMarketSize(franchise);

        // Intel?
        Global.getSector().getIntelManager().addIntel(new LoA_HammerClubFranchiseGrowthIntel());
    }
}
