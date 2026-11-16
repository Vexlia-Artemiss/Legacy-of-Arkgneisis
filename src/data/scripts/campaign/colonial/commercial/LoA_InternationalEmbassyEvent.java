package data.scripts.campaign.colonial.commercial;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.ColonyPlayerHostileActListener;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator.EntityLocation;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.MarketCMD;
import com.fs.starfarer.api.util.Misc;
import data.ids.LoA_Ids.LoA_Entities;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;
import data.scripts.campaign.colonial.commercial.intel.LoA_InternationalEmbassyIntel;
import data.world.anarakaad.LoA_AnarsalnSystem;

/**
 * Author: SafariJohn
 */
public class LoA_InternationalEmbassyEvent implements LoA_ColonialDevEventScript, ColonyPlayerHostileActListener {
    public static final String EMBASSY_NAME = "International Anarakaad Embassy";


    private String marketId;

    @Override
    public boolean isReady() {
        return LoA_ColonialDevelopmentTracker.getXenoRelations() >= RepLevel.getT3();
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {

        StarSystemAPI system = Global.getSector().getStarSystem(LoA_AnarsalnSystem.PRIMARY.name);

        if (system == null) return;

        BaseThemeGenerator.EntityLocation loc = BaseThemeGenerator.pickCommonLocation(null, system, 200f, false, null);
        createEmbassy(system, loc);
        
        Global.getSector().getIntelManager().addIntel(new LoA_InternationalEmbassyIntel());
    }

    private void createEmbassy(StarSystemAPI system, EntityLocation loc) {
		MarketAPI market = Global.getFactory().createMarket("loa_internationalEmbassy_" + Misc.genUID(), "Embassy Station", 3);
		market.setSize(3);

		market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

		market.setFactionId(Factions.INDEPENDENT);

		market.addCondition(Conditions.POPULATION_3);

		market.addIndustry(Industries.POPULATION);

        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);

		market.addSubmarket(Submarkets.SUBMARKET_OPEN);
		market.addSubmarket(Submarkets.SUBMARKET_BLACK);

		market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

		BaseThemeGenerator.AddedEntity added = BaseThemeGenerator.addNonSalvageEntity(system, loc, LoA_Entities.INDUSTRY_STATION, Factions.INDEPENDENT);

		if (added == null || added.entity == null) {
			return;
		}

        marketId = market.getId();

		String name = EMBASSY_NAME;

		market.setName(name);
		added.entity.setName(name);

		BaseThemeGenerator.convertOrbitWithSpin(added.entity, -5f);

		market.setPrimaryEntity(added.entity);
		added.entity.setMarket(market);

		market.setEconGroup(null);

		market.reapplyIndustries();

        Global.getSector().getListenerManager().addListener(this);

		Global.getSector().getEconomy().addMarket(market, true);
    }

    @Override
    public void reportSaturationBombardmentFinished(
                InteractionDialogAPI dialog, final MarketAPI market,
                MarketCMD.TempData actionData) {
        if (marketId.equals(market.getId()) && actionData.bombardType
                    == MarketCMD.BombardType.SATURATION) {
            // Remove radio chatter and orbital junk
            Misc.removeRadioChatter(market);

            for (SectorEntityToken junk : market.getContainingLocation().getEntitiesWithTag(Tags.ORBITAL_JUNK)) {
                if (junk.getOrbitFocus() == market.getPrimaryEntity()) {
                    market.getContainingLocation().removeEntity(junk);
                }
            }

            // Remove station entity later
            Global.getSector().addTransientScript(new EveryFrameScript() {
                private boolean done = false;
                private float delay = 1f;

                @Override
                public boolean isDone() {
                    return done;
                }

                @Override
                public boolean runWhilePaused() {
                    return false;
                }

                @Override
                public void advance(float amount) {
                    delay -= amount;

                    if (delay > 0) return;

                    SectorEntityToken station = market.getPrimaryEntity();
                    station.getContainingLocation().removeEntity(station);
                    market.getConnectedEntities().remove(station);

                    done = true;
                }
            });


            // Clean up listener
            Global.getSector().getListenerManager().removeListener(this);

            // Boot player out of dialog
//            dialog.dismiss();
        }
    }

    @Override
    public void reportRaidForValuablesFinishedBeforeCargoShown(
                InteractionDialogAPI dialog, MarketAPI market,
                MarketCMD.TempData actionData, CargoAPI cargo) {}

    @Override
    public void reportRaidToDisruptFinished(
                InteractionDialogAPI dialog, MarketAPI market,
                MarketCMD.TempData actionData, Industry industry) {}

    @Override
    public void reportTacticalBombardmentFinished(
                InteractionDialogAPI dialog, MarketAPI market,
                MarketCMD.TempData actionData) {}
}
