package data.scripts.campaign.colonial.corporate;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.ColonyPlayerHostileActListener;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.MarkovNames;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.MarketCMD;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import data.ids.LoA_Ids.LoA_Conditions;
import data.ids.LoA_Ids.LoA_Entities;
import data.scripts.al_ArkgneisisModPlugin;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;
import exerelin.campaign.SectorManager;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;

/**
 * Author: SafariJohn
 */
public abstract class LoA_FranchiseStation implements LoA_ColonialDevEventScript, ColonyPlayerHostileActListener {
    public static final String MARKET_ID_BASE = "loa_franchise_";

    private String marketId;
    private boolean done;

    public LoA_FranchiseStation() {
        done = false;
    }

    protected abstract String getCorporationId();
    protected abstract List<String> getAssociates();
    protected abstract String pickStationPostfix();

    @Override
    public boolean isReady() {
        if (LoA_ColonialDevelopmentTracker.getXenoRelations() < RepLevel.getT1()) return false;

        // Is corporation still alive?
        FactionAPI faction = Global.getSector().getFaction(getCorporationId());

        if (faction == null) return false;
        if (!faction.isShowInIntelTab()) return false;

        if (al_ArkgneisisModPlugin.isExerelin) {
            if (!SectorManager.isFactionAlive(faction.getId())) return false;
        }

        return true;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void startEvent() {
        // Pick faction that is friendliest with corporation
        FactionAPI friend = null;
        float maxRep = -1f;
        for (String id : getAssociates()) {
            FactionAPI faction = Global.getSector().getFaction(id);
            if (faction == null) continue;
            if (!faction.isShowInIntelTab()) continue;
            if (al_ArkgneisisModPlugin.isExerelin && !SectorManager.isFactionAlive(faction.getId())) continue;

            if (faction.getRelationship(getCorporationId()) > maxRep) {
                maxRep = faction.getRelationship(getCorporationId());
                friend = faction;
            }
        }

        if (friend == null) return;

        if (friend.getRelationshipLevel(getCorporationId()).isAtBest(RepLevel.INHOSPITABLE)) {
            return;
        }
        if (!friend.isShowInIntelTab()) return;

        if (al_ArkgneisisModPlugin.isExerelin) {
            if (!SectorManager.isFactionAlive(friend.getId())) return;
        }

        // Pick system
        WeightedRandomPicker<StarSystemAPI> picker = new WeightedRandomPicker<>();
        Vector2f playerLoc = Global.getSector().getPlayerFleet().getLocationInHyperspace();
        for (StarSystemAPI sys : Global.getSector().getStarSystems()) {
            if (Misc.getDistance(playerLoc, sys.getLocation()) < 3) continue;

            float weight = 0;
            for (MarketAPI market : Global.getSector().getEconomy().getMarkets(sys)) {
                if (market.isHidden()) continue;

                if (market.getFaction() == friend) {
                    weight += market.getSize();
                }
            }
            if (weight > 0) picker.add(sys, weight);
        }

        if (picker.isEmpty()) return;

        StarSystemAPI system = picker.pick();


        // Get a valid location
        BaseThemeGenerator.EntityLocation loc = BaseThemeGenerator.pickCommonLocation(null, system, 200f, false, null);

        if (loc == null) return;


        // Create franchise
        createFranchise(system, loc);

        done = true;
    }

    private void createFranchise(StarSystemAPI system, BaseThemeGenerator.EntityLocation loc) {
		MarketAPI market = Global.getFactory().createMarket(MARKET_ID_BASE + Misc.genUID(), "Franchise Station", 3);
		market.setSize(3);

		market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

		market.setFactionId(getCorporationId());

		market.addCondition(Conditions.POPULATION_3);
		market.addCondition(LoA_Conditions.ARKARAN_MAJORITY);

		market.addIndustry(Industries.POPULATION);

        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);

		market.addSubmarket(Submarkets.SUBMARKET_OPEN);
		market.addSubmarket(Submarkets.SUBMARKET_BLACK);

		market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

		BaseThemeGenerator.AddedEntity added = BaseThemeGenerator.addNonSalvageEntity(system, loc, LoA_Entities.INDUSTRY_STATION, getCorporationId());

		if (added == null || added.entity == null) {
			return;
		}


		String name = generateName();
		if (name == null) {
			return;
		}

		market.setName(name);
		added.entity.setName(name);

		BaseThemeGenerator.convertOrbitWithSpin(added.entity, -5f);

		market.setPrimaryEntity(added.entity);
		added.entity.setMarket(market);

		market.setEconGroup(null);

		market.reapplyIndustries();

        marketId = market.getId();
        Global.getSector().getListenerManager().addListener(this);

		Global.getSector().getEconomy().addMarket(market, true);
    }

	private String generateName() {
		MarkovNames.loadIfNeeded();

		MarkovNames.MarkovNameResult gen = null;
		for (int i = 0; i < 10; i++) {
			gen = MarkovNames.generate(null);
			if (gen != null) {
				String test = gen.name;
				if (test.toLowerCase().startsWith("the ")) continue;
				String p = pickStationPostfix();
				if (p != null && !p.isEmpty()) {
					test += " " + p;
				}
				if (test.length() > 22) continue;

				return test;
			}
		}
		return null;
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
