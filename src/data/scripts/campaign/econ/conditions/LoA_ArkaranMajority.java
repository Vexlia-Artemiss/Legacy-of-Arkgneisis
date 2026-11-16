package data.scripts.campaign.econ.conditions;

import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.MutableStat;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.econ.impl.BaseIndustry;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import data.ids.LoA_Ids.LoA_Commodities;
import data.ids.LoA_Ids.LoA_Conditions;

/**
 * Author: SafariJohn
 */
public class LoA_ArkaranMajority extends BaseMarketConditionPlugin {
    public static final int DELI_MEAT_MOD = -3;
    public static final int ABDUCTEES_MOD = -5;
    public static final int PERSEAN_MEDIA_MOD = -1;
    public static final int HUMAN_MEAT_MOD = -2;

	public void apply(String id) {
        supply(id, market, Industries.POPULATION, LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
        supply(id, market, Industries.SPACEPORT, LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
        supply(id, market, Industries.MEGAPORT, LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
        supply(id, market, Industries.MILITARYBASE, LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
        supply(id, market, Industries.HIGHCOMMAND, LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);

        supply(id, market, Industries.FARMING, LoA_Commodities.ARKARAN_DELI, Commodities.FOOD, DELI_MEAT_MOD);
        supply(id, market, Industries.AQUACULTURE, LoA_Commodities.ARKARAN_DELI, Commodities.FOOD, DELI_MEAT_MOD);

        demand(id, market, Industries.POPULATION, LoA_Commodities.ARKARAN_DELI, Commodities.CREW, DELI_MEAT_MOD);

        if (!market.hasTag(LoA_Conditions.TAG_REALITY)) {
            demand(id, market, Industries.POPULATION, LoA_Commodities.PERSEAN_MEDIA, Commodities.DOMESTIC_GOODS, PERSEAN_MEDIA_MOD);
            demand(id, market, Industries.POPULATION, LoA_Commodities.HUMAN_MEAT, Commodities.ORGANS, HUMAN_MEAT_MOD);
        }
	}

    @Override
    public void unapply(String id) {
        unsupply(id, market, Industries.POPULATION, LoA_Commodities.ARKARAN_ABDUCTEES);
        unsupply(id, market, Industries.SPACEPORT, LoA_Commodities.ARKARAN_ABDUCTEES);
        unsupply(id, market, Industries.MEGAPORT, LoA_Commodities.ARKARAN_ABDUCTEES);
        unsupply(id, market, Industries.MILITARYBASE, LoA_Commodities.ARKARAN_ABDUCTEES);
        unsupply(id, market, Industries.HIGHCOMMAND, LoA_Commodities.ARKARAN_ABDUCTEES);

        unsupply(id, market, Industries.FARMING, LoA_Commodities.ARKARAN_DELI);
        unsupply(id, market, Industries.AQUACULTURE, LoA_Commodities.ARKARAN_DELI);

        undemand(id, market, Industries.POPULATION, LoA_Commodities.ARKARAN_DELI);
        undemand(id, market, Industries.POPULATION, LoA_Commodities.PERSEAN_MEDIA);
        undemand(id, market, Industries.POPULATION, LoA_Commodities.HUMAN_MEAT);
    }

    public static void supply(String id, MarketAPI market, String industry,
                String commodity, String sourceCom, int modifier) {
        BaseIndustry ind = (BaseIndustry) market.getIndustry(industry);

        if (ind == null) return;

        MutableStat source = ind.getSupply(sourceCom).getQuantity();
        ind.supply(id, commodity, 0, "");

        MutableStat supply = ind.getSupply(commodity).getQuantity();
        for (MutableStat.StatMod mod : source.getFlatMods().values()) {
            if (mod.desc != null && mod.desc.contains("Base value")) {
                supply.modifyFlat(id + mod.source, mod.value + modifier, mod.desc);
                continue;
            }

            supply.modifyFlat(id + mod.source, mod.value, mod.desc);
        }
        for (MutableStat.StatMod mod : source.getPercentMods().values()) {
            supply.modifyFlat(id + mod.source, mod.value, mod.desc);
        }
        for (MutableStat.StatMod mod : source.getMultMods().values()) {
            supply.modifyFlat(id + mod.source, mod.value, mod.desc);
        }
    }

    public static void unsupply(String id, MarketAPI market, String industry, String commodity) {
        BaseIndustry ind = (BaseIndustry) market.getIndustry(industry);

        if (ind == null) return;

        ind.supply(id, commodity, -10, "");
        ind.getSupply(commodity).getQuantity().unmodify();
    }

    public static void demand(String id, MarketAPI market, String industry,
                String commodity, String sourceCom, int modifier) {
        BaseIndustry ind = (BaseIndustry) market.getIndustry(industry);

        if (ind == null) return;

        MutableStat source = ind.getSupply(sourceCom).getQuantity();

        ind.demand(id, commodity, 0, "");

        MutableStat demand = ind.getDemand(commodity).getQuantity();
        for (MutableStat.StatMod mod : source.getFlatMods().values()) {
            if (mod.desc != null && mod.desc.contains("Base value")) {
                demand.modifyFlat(id + mod.source, mod.value + modifier, mod.desc);
                continue;
            }

            demand.modifyFlat(id + mod.source, mod.value, mod.desc);
        }
        for (MutableStat.StatMod mod : source.getPercentMods().values()) {
            demand.modifyFlat(id + mod.source, mod.value, mod.desc);
        }
        for (MutableStat.StatMod mod : source.getMultMods().values()) {
            demand.modifyFlat(id + mod.source, mod.value, mod.desc);
        }
    }

    public static void undemand(String id, MarketAPI market, String industry, String commodity) {
        BaseIndustry ind = (BaseIndustry) market.getIndustry(industry);

        if (ind == null) return;

        ind.demand(id, commodity, -10, "");
        ind.getDemand(commodity).getQuantity().unmodify();
    }
}
