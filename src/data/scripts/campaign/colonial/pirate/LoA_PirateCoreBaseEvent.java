package data.scripts.campaign.colonial.pirate;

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
import data.ids.LoA_Ids;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Settings;
import data.scripts.al_ArkgneisisModPlugin;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.util.MagicSettings;
import exerelin.campaign.SectorManager;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;

/**
 * Author: SafariJohn
 */
public class LoA_PirateCoreBaseEvent implements LoA_ColonialDevEventScript, ColonyPlayerHostileActListener {
    public static final String MARKET_ID_BASE = "loa_franchise_";

    private String marketId;
    private boolean done;

    public LoA_PirateCoreBaseEvent() {
        done = false;
    }

    protected List<String> getAssociates() {
        return MagicSettings.getList(LoA_Settings.MAGIC_ID,
                    LoA_Settings.PIRATE_ASSOCIATES);
    }

	protected String pickStationPostfix() {
		WeightedRandomPicker<String> post = new WeightedRandomPicker<String>();
		post.add("Asylum");
		post.add("Astrome");
		post.add("Barrage");
		post.add("Briganderie");
		post.add("Camp");
		post.add("Cover");
		post.add("Citadel");
		post.add("Den");
		post.add("Donjon");
		post.add("Depot");
		post.add("Fort");
		post.add("Freehold");
		post.add("Freeport");
		post.add("Freehaven");
		post.add("Free Orbit");
		post.add("Galastat");
		post.add("Garrison");
		post.add("Harbor");
		post.add("Haven");
		post.add("Headquarters");
		post.add("Hideout");
		post.add("Hideaway");
		post.add("Hold");
		post.add("Lair");
		post.add("Locus");
		post.add("Main");
		post.add("Mine Depot");
		post.add("Nexus");
		post.add("Orbit");
		post.add("Port");
		post.add("Post");
		post.add("Presidio");
		post.add("Prison");
		post.add("Platform");
		post.add("Corsairie");
		post.add("Refuge");
		post.add("Retreat");
		post.add("Refinery");
		post.add("Shadow");
		post.add("Safehold");
		post.add("Starhold");
		post.add("Starport");
		post.add("Stardock");
		post.add("Sanctuary");
		post.add("Station");
		post.add("Spacedock");
		post.add("Tertiary");
		post.add("Terminus");
		post.add("Terminal");
		post.add("Tortuga");
		post.add("Ward");
		post.add("Warsat");
		return post.pick();
	}

    @Override
    public boolean isReady() {
        // Is corporation still alive?
        FactionAPI faction = Global.getSector().getFaction(LoA_Factions.PIRATES);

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
        // Pick faction that is friendliest with colonial pirates
        FactionAPI friend = null;
        float maxRep = -1f;
        for (String id : getAssociates()) {
            FactionAPI faction = Global.getSector().getFaction(id);
            if (faction == null) continue;
            if (!faction.isShowInIntelTab()) continue;
            if (al_ArkgneisisModPlugin.isExerelin && !SectorManager.isFactionAlive(faction.getId())) continue;

            if (faction.getRelationship(LoA_Factions.PIRATES) > maxRep) {
                maxRep = faction.getRelationship(LoA_Factions.PIRATES);
                friend = faction;
            }
        }

        if (friend == null) return;

        if (friend.getRelationshipLevel(LoA_Factions.PIRATES).isAtBest(RepLevel.INHOSPITABLE)) {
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
            if (!sys.hasTag(Tags.THEME_CORE_POPULATED)) continue;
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
		MarketAPI market = Global.getFactory().createMarket(MARKET_ID_BASE + Misc.genUID(), "Orbital Station", 3);
		market.setSize(3);

		market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

		market.setFactionId(LoA_Factions.PIRATES);

		market.addCondition(Conditions.POPULATION_3);
		market.addCondition(LoA_Ids.LoA_Conditions.ARKARAN_MAJORITY);

		market.addIndustry(Industries.POPULATION);

        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);

		market.addSubmarket(Submarkets.SUBMARKET_OPEN);
		market.addSubmarket(Submarkets.SUBMARKET_BLACK);

		market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

		BaseThemeGenerator.AddedEntity added = BaseThemeGenerator.addNonSalvageEntity(system, loc, LoA_Ids.LoA_Entities.INDUSTRY_STATION, LoA_Factions.PIRATES);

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
