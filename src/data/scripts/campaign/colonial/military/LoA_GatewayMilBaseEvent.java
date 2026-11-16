package data.scripts.campaign.colonial.military;

import data.scripts.campaign.colonial.LoA_IndustryUpgradeEvent;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import data.ids.LoA_Ids;
import data.world.anarakaad.LoA_GatewaySystem;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_GatewayMilBaseEvent extends LoA_IndustryUpgradeEvent {
    private static final String UPGRADE_TARGET = Industries.PATROLHQ;
    private static final String FAIL_SAFE = Industries.MILITARYBASE;

    @Override
    protected boolean isValidUpgradeTarget(MarketAPI market) {
        return market.getPrimaryEntity().getId().equals(LoA_GatewaySystem.GATEWAY.id)
                    && market.getFactionId().equals(LoA_Ids.LoA_Factions.COLONY);
    }

    @Override
    protected String getUpgradeTarget(MarketAPI market) {
        return UPGRADE_TARGET;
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
