package loa.campaign.colonial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.loading.IndustrySpecAPI;

import java.util.ArrayList;
import java.util.List;

/**
 * Author: SafariJohn
 */
public abstract class LoA_IndustryUpgradeEvent implements LoA_ColonialDevEventScript {
    public static final String ORBITAL_STATION = "sub_item";
    public static final String BATTLESTATION = "battlestation";
    public static final String STAR_FORTRESS = "starfortress";


    private List<MarketAPI> markets;

    protected abstract boolean isValidUpgradeTarget(MarketAPI market);
    protected abstract String getUpgradeTarget(MarketAPI market);
    protected abstract void upgradeFailSafe(MarketAPI market);
    protected abstract boolean isDone(List<MarketAPI> markets);
    protected abstract IntelInfoPlugin getIntel();
    protected abstract IntelInfoPlugin getIntel(MarketAPI market);


    @Override
    public boolean isReady() {
        markets = new ArrayList<>();

        for (MarketAPI m : Global.getSector().getEconomy().getMarketsCopy()) {
            if (isValidUpgradeTarget(m)) {
                markets.add(m);

                if (isDone(markets)) return true;
            }
        }

        return false;
    }

    @Override
    public boolean isDone() {
        boolean done = isDone(markets);

        markets.clear(); // release markets

        return done;
    }

    @Override
    public void startEvent() {
        for (MarketAPI market : markets) {
            Industry ind = market.getIndustry(getUpgradeTarget(market));

            if (ind == null) upgradeFailSafe(market);
            else {
                // Histidine's fix
                IndustrySpecAPI spec = ind.getSpec();
                String upgradesTo = spec.getUpgrade();
                // industry spec contains no upgrade ID, probably AotD VoK's doing
                // for now, let's just build the destination industry directly... actually scratch that, we don't want
                // to deal with stuff like having two battlestations at once, just nope out of here
                // the proper fix is to set the failsafe industry as the upgrade ID, start upgrade, then clear the upgrade ID
                if (upgradesTo == null) {
                    //upgradeFailSafe(market);
                    continue;
                }
                else {
                    ind.startUpgrading();
                }
            }

            IntelInfoPlugin intel = getIntel(market);
            if (intel != null) Global.getSector().getIntelManager().queueIntel(intel);
        }

        IntelInfoPlugin intel = getIntel();
        if (intel != null) Global.getSector().getIntelManager().queueIntel(intel);
    }

    public String getCurrentStationId(MarketAPI market, String tierTag) {
        for (Industry ind : market.getIndustries()) {
            if (ind.getSpec().hasTag(Tags.STATION) && (tierTag == null
                        || ind.getSpec().hasTag(tierTag))) {
                return ind.getId();
            }
        }

        return "";
    }
}
