package loa.campaign.colonial.corporate;

import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import loa.ids.LoA_Ids.LoA_Factions;
import loa.campaign.colonial.LoA_IndustryUpgradeEvent;
import loa.campaign.colonial.corporate.intel.LoA_IcattaDefenseStationIntel;
import loa.world.anarakaad.LoA_AytanseggSystem;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_IcattaDefenseStationEvent extends LoA_IndustryUpgradeEvent {
    private static final String BUILD = Industries.ORBITALSTATION;

    @Override
    protected boolean isValidUpgradeTarget(MarketAPI market) {
        return market.getPrimaryEntity().getId().equals(LoA_AytanseggSystem.ICATTA.id)
                    && market.getFactionId().equals(LoA_Factions.COLONY);
    }

    @Override
    protected String getUpgradeTarget(MarketAPI market) {
        return "";
    }

    @Override
    protected boolean isDone(List<MarketAPI> markets) {
        return markets.size() > 0;
    }

    @Override
    protected void upgradeFailSafe(MarketAPI market) {
        market.getConstructionQueue().addToEnd(BUILD, 0);
    }

    @Override
    protected IntelInfoPlugin getIntel() {
        return new LoA_IcattaDefenseStationIntel();
    }

    @Override
    protected IntelInfoPlugin getIntel(MarketAPI market) {
        return null;
    }
}
