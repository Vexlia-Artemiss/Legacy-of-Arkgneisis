package loa.campaign.colonial.military;

import loa.campaign.colonial.LoA_IndustryUpgradeEvent;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import loa.ids.LoA_Ids.LoA_Factions;
import loa.world.anarakaad.LoA_AnarsalnSystem;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_AnarakaadStarFortressEvent extends LoA_IndustryUpgradeEvent {
    private static final String FAIL_SAFE = Industries.STARFORTRESS;

    @Override
    protected boolean isValidUpgradeTarget(MarketAPI market) {
        return market.getPrimaryEntity().getId().equals(LoA_AnarsalnSystem.ANARAKAAD.id)
                    && market.getFactionId().equals(LoA_Factions.COLONY);
    }

    @Override
    protected String getUpgradeTarget(MarketAPI market) {
        return getCurrentStationId(market, BATTLESTATION);
    }

    @Override
    protected boolean isDone(List<MarketAPI> markets) {
        return markets.size() > 0;
    }

    @Override
    protected void upgradeFailSafe(MarketAPI market) {
        market.getConstructionQueue().addToEnd(FAIL_SAFE, 0);
    }

    @Override
    protected IntelInfoPlugin getIntel() {
        return null;
    }

    @Override
    protected IntelInfoPlugin getIntel(MarketAPI market) {
        return null;
    }
}
