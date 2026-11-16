package data.scripts.campaign.econ.conditions;

import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import data.ids.LoA_Ids.LoA_Commodities;

/**
 * Author: SafariJohn
 */
public class LoA_ArkaranContraband extends BaseMarketConditionPlugin {
	public void apply(String id) {
        LoA_ArkaranMajority.supply(id, market, Industries.POPULATION,
                    LoA_Commodities.HUMAN_MEAT, Commodities.ORGANS, 0);
        LoA_ArkaranMajority.supply(id, market, Industries.CRYOSANCTUM,
                    LoA_Commodities.HUMAN_MEAT, Commodities.ORGANS, 0);
	}

    @Override
    public void unapply(String id) {
        Industry ind = market.getIndustry(Industries.POPULATION);
        if (ind != null) {
            ind.supply(id, LoA_Commodities.HUMAN_MEAT, -10, "");
            ind.getSupply(LoA_Commodities.HUMAN_MEAT).getQuantity().unmodify();
        }

        ind = market.getIndustry(Industries.CRYOSANCTUM);
        if (ind != null) {
            ind.supply(id, LoA_Commodities.HUMAN_MEAT, -10, "");
            ind.getSupply(LoA_Commodities.HUMAN_MEAT).getQuantity().unmodify();
        }
    }
}
