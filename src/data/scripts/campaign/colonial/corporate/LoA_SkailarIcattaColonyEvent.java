package data.scripts.campaign.colonial.corporate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.corporate.intel.LoA_SkailarIcattaColonyIntel;
import data.world.anarakaad.LoA_AytanseggSystem;

/**
 * Author: SafariJohn
 */
public class LoA_SkailarIcattaColonyEvent implements LoA_ColonialDevEventScript {

    public LoA_SkailarIcattaColonyEvent() {
    }

    @Override
    public boolean isReady() {
        StarSystemAPI system = Global.getSector().getStarSystem(LoA_AytanseggSystem.PRIMARY.name);

        if (system == null) return false;

        PlanetAPI icatta = null;
        for (SectorEntityToken entity : system.getAllEntities()) {
            // No pirate presence in system
            if (entity.getFaction().getId().equals(LoA_Factions.PIRATES)) return false;

            if (entity.getId().equals(LoA_AytanseggSystem.ICATTA.id)) {
                icatta = (PlanetAPI) entity;
            }
        }

        if (icatta == null) return false;

        if (!icatta.getMarket().isPlanetConditionMarketOnly()) return false;

        return true;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        StarSystemAPI system = Global.getSector().getStarSystem(LoA_AytanseggSystem.PRIMARY.name);
        PlanetAPI icatta = (PlanetAPI) system.getEntityById(LoA_AytanseggSystem.ICATTA.id);

        // Create market, etc
		MarketAPI market = Global.getFactory().createMarket(LoA_AytanseggSystem.ICATTA.id + "_market", LoA_AytanseggSystem.ICATTA.name, 3);
		market.setSize(3);

		market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

		market.setFactionId(LoA_Factions.SKAILAR);

		market.addCondition(Conditions.POPULATION_3);

		market.addIndustry(Industries.POPULATION);

        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);

		market.addSubmarket(Submarkets.SUBMARKET_OPEN);
		market.addSubmarket(Submarkets.SUBMARKET_BLACK);

		market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

        market.setPrimaryEntity(icatta);
        icatta.setMarket(market);

		Global.getSector().getEconomy().addMarket(market, true);

		market.setEconGroup(null);

		market.reapplyIndustries();

        Global.getSector().getIntelManager().addIntel(new LoA_SkailarIcattaColonyIntel());
    }

}
