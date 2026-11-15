package data.scripts.campaign.colonial.corporate;

import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import data.ids.LoA_Ids;
import data.scripts.campaign.colonial.LoA_IndustryUpgradeEvent;
import data.scripts.campaign.colonial.corporate.intel.LoA_FranchiseDefenseStationsIntel;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_BuildFranchiseDefenseStationsEvent extends LoA_IndustryUpgradeEvent {
    private static final String BUILD = Industries.ORBITALSTATION;

    private boolean hDone;
    private boolean sDone;

    public LoA_BuildFranchiseDefenseStationsEvent() {
        hDone = false;
        sDone = false;
    }

    @Override
    protected boolean isValidUpgradeTarget(MarketAPI market) {
        if (market.getId().startsWith(LoA_FranchiseStation.MARKET_ID_BASE)) {
            if (!hDone && market.getFactionId().equals(LoA_Ids.LoA_Factions.HAMMER)) {
                hDone = true;
                return true;
            }
            if (!sDone && market.getFactionId().equals(LoA_Ids.LoA_Factions.SKAILAR)) {
                sDone = true;
                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean isDone(List<MarketAPI> markets) {
        return markets.size() == 2 || (markets.size() == 1
                    && (hDone || sDone));
    }

    @Override
    protected void upgradeFailSafe(MarketAPI market) {
        market.getConstructionQueue().addToEnd(BUILD, 0);
    }

    @Override
    protected IntelInfoPlugin getIntel() {
        return new LoA_FranchiseDefenseStationsIntel();
    }

    @Override
    protected IntelInfoPlugin getIntel(MarketAPI market) {
        return null;
    }

    @Override
    protected String getUpgradeTarget(MarketAPI market) {
        return "";
    }
}
