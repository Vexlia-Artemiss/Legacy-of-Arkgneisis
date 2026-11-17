package loa.campaign.colonial.commercial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import loa.ids.LoA_Ids.LoA_Conditions;
import loa.campaign.colonial.LoA_ColonialDevEventScript;
import loa.campaign.colonial.commercial.intel.LoA_XenoRealityIntel;

/**
 * Author: SafariJohn
 */
public class LoA_XenoReality implements LoA_ColonialDevEventScript {

    @Override
    public boolean isReady() {
        return true;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            if (market.hasCondition(LoA_Conditions.ARKARAN_REACTION)
                        || market.hasCondition(LoA_Conditions.ARKARAN_MAJORITY)) {
                market.addTag(LoA_Conditions.TAG_REALITY);
            }
        }

        Global.getSector().getIntelManager().addIntel(new LoA_XenoRealityIntel());
    }

}
