package data.scripts.campaign.colonial.military;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.procgen.Constellation;
import data.ids.LoA_Ids.LoA_Entities;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;
import data.scripts.campaign.colonial.LoA_IndustryUpgradeEvent;

import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialStationUpgradesEvent extends LoA_IndustryUpgradeEvent {
    private static final String FAIL_SAFE = Industries.ORBITALSTATION;

    private transient Constellation constellar;

    public LoA_ColonialStationUpgradesEvent() {
        constellar = (Constellation) Global.getSector().getMemoryWithoutUpdate()
                    .get(LoA_Entities.ARKARAN_CONSTELLATION);
    }

    @Override
    public boolean isReady() {
        if (LoA_ColonialDevelopmentTracker.getXenoRelations() > -RepLevel.getT3()) return false;

        return super.isReady();
    }

    @Override
    protected boolean isValidUpgradeTarget(MarketAPI market) {
        if (!market.getContainingLocation().isInConstellation()) return false;
        if (market.getContainingLocation().getConstellation() != constellar) return false;

        if (!getCurrentStationId(market, STAR_FORTRESS).isEmpty()) return false;

        String factionId = market.getFactionId();
        return factionId.equals(LoA_Factions.COLONY)
                    || factionId.equals(LoA_Factions.HAMMER)
                    || factionId.equals(LoA_Factions.SKAILAR);
    }

    @Override
    protected String getUpgradeTarget(MarketAPI market) {
        return getCurrentStationId(market, null);
    }

    @Override
    protected void upgradeFailSafe(MarketAPI market) {
        market.getConstructionQueue().addToEnd(FAIL_SAFE, 0);
    }

    @Override
    protected boolean isDone(List<MarketAPI> markets) {
        constellar = null;
        return true;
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
