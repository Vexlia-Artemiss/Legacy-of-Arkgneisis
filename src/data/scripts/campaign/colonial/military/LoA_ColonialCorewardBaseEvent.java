package data.scripts.campaign.colonial.military;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.econ.impl.ConstructionQueue;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.deciv.DecivTracker;
import com.fs.starfarer.api.impl.campaign.procgen.MarkovNames;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import data.ids.LoA_Ids;
import data.ids.LoA_Ids.LoA_Entities;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Industries;
import data.scripts.al_ArkgneisisModPlugin;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;
import static data.scripts.campaign.colonial.corporate.LoA_FranchiseStation.MARKET_ID_BASE;
import data.world.LoA_AytanseggSystem;
import exerelin.campaign.SectorManager;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialCorewardBaseEvent implements LoA_ColonialDevEventScript {
    public static final float EXCLUSION_RADIUS_CORE = 5000;
    public static final float EXCLUSION_RADIUS_COLONIAL = 10000;


    public LoA_ColonialCorewardBaseEvent() {
    }

    @Override
    public boolean isReady() {
        if (LoA_ColonialDevelopmentTracker.getXenoRelations() > -RepLevel.getT2()) return false;

        // Are Colonials still alive?
        FactionAPI faction = Global.getSector().getFaction(LoA_Factions.COLONY);

        if (faction == null) return false;
        if (!faction.isShowInIntelTab()) return false;

        if (al_ArkgneisisModPlugin.isExerelin) {
            if (!SectorManager.isFactionAlive(faction.getId())) return false;
        }

        // Make sure player is not wandering where they might see the spawn-in
        if (Global.getSector().getPlayerFleet().isInHyperspace()) return false;

        return true;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        // Get systems in box between core and Anarsaln
        List<StarSystemAPI> systems = collectSystems(true, false);

        // If none found, ignore core exclusion
        boolean excludeCore = true;
        if (systems.isEmpty()) {
            excludeCore = false;
            systems = collectSystems(false, false);
        }

        // If still none found, get systems from anywhere outside exclusion radii
        boolean any = false;
        if (systems.isEmpty()) {
            any = true;
            systems = collectSystems(false, true);
        }

        // If continued failure, error out
        if (systems.isEmpty()) {
            return;
        }

        // Pick one at random
        BaseThemeGenerator.EntityLocation loc = null;
        StarSystemAPI system = null;
        while (loc == null) {
            if (systems.isEmpty()) {
                if (excludeCore) {
                    excludeCore = false;
                    systems = collectSystems(false, false);
                    if (systems.isEmpty()) continue;
                } else if (!any) {
                    any = true;
                    systems = collectSystems(false, true);
                    if (systems.isEmpty()) return; // Failed to find a valid location
                } else {
                    return; // Failed to find a valid location
                }
            }

            int i = new Random().nextInt(systems.size());
            system = systems.get(i);
            systems.remove(i);

            // Get a valid location
            loc = BaseThemeGenerator.pickCommonLocation(null, system, 200f, false, null);
        }

        assert (system != null && loc != null);

        system.getCenter().getMemoryWithoutUpdate().set("$core_recentlyUsedForBase", true);

        // Create station and market
        MarketAPI base = createBase(system, loc);
        if (base == null) return;

        base.setHidden(true);

		base.getPrimaryEntity().setSensorProfile(1f);
		base.getPrimaryEntity().setDiscoverable(true);
		base.getPrimaryEntity().getDetectedRangeMod().modifyFlat("gen", 5000f);

        base.reapplyIndustries();

        // Queue everything up
        ConstructionQueue queue = base.getConstructionQueue();
        queue.addToEnd(Industries.ORBITALSTATION, 0);
        queue.addToEnd(Industries.GROUNDDEFENSES, 0);
        queue.addToEnd(Industries.PATROLHQ, 0);


        // Spawn defense fleets from special version of Mil Base
        for (int i = 100; i > 0; i--) {
            float amount = Global.getSector().getClock().convertToSeconds(1f);
            base.getIndustry(LoA_Industries.COLONIAL_CORE_BASE).advance(amount);

            try {
                advanceRoutes(base.getId() + "_military", amount);
            } catch (ConcurrentModificationException ex) {}
        }
    }

    private Vector2f calculateCoreCenter() {
        float x = 0;
        float y = 0;
        int count = 0;

        for (LocationAPI loc : Global.getSector().getEconomy().getLocationsWithMarkets()) {
            if (loc instanceof StarSystemAPI) {
                StarSystemAPI system = (StarSystemAPI) loc;

                if (system.isProcgen()) continue;

                count++;
                x += loc.getLocation().x;
                y += loc.getLocation().y;
            }
        }

        if (count > 0) {
            x /= count;
            y /= count;
        }

        return new Vector2f(x, y);
    }

    private List<StarSystemAPI> collectSystems(boolean excludeCore, boolean pickAny) {
        Vector2f coreCenter = calculateCoreCenter();
        Vector2f anarsalnLoc = Global.getSector()
                    .getStarSystem(LoA_AytanseggSystem.PRIMARY.name)
                    .getLocation();

        List<StarSystemAPI> systems = new ArrayList<>();
        for (StarSystemAPI system : Global.getSector().getStarSystems()) {
            if (!system.isProcgen()) continue;
            if (system.hasBlackHole()) continue;
            if (system.hasPulsar()) continue;

            if (system.hasTag(Tags.SYSTEM_CUT_OFF_FROM_HYPER)) continue;
            if (system.hasTag(Tags.THEME_UNSAFE)) continue;
            if (system.hasTag(Tags.THEME_HIDDEN)) continue;
            if (system.hasTag(Tags.THEME_CORE)) continue;
            if (system.hasTag(Tags.THEME_CORE_POPULATED)) continue;
            if (excludeCore && system.hasTag(Tags.THEME_CORE_UNPOPULATED)) continue;
            if (system.hasTag(Tags.THEME_DERELICT_CRYOSLEEPER)) continue;
            if (system.hasTag(Tags.THEME_REMNANT)) continue;

			if (system.getCenter().getMemoryWithoutUpdate().contains("$core_recentlyUsedForBase")) continue;


            Vector2f loc = system.getLocation();

            if (!pickAny) {
                if (loc.x < coreCenter.x && loc.x < anarsalnLoc.x) continue;
                if (loc.x > coreCenter.x && loc.x > anarsalnLoc.x) continue;
                if (loc.y < coreCenter.y && loc.y < anarsalnLoc.y) continue;
                if (loc.y > coreCenter.y && loc.y > anarsalnLoc.y) continue;
            }

            float coreDist = Misc.getDistance(coreCenter, loc);
            if (excludeCore && coreDist < EXCLUSION_RADIUS_CORE) continue;

            float anarsalnDist = Misc.getDistance(anarsalnLoc, loc);
            if (anarsalnDist < EXCLUSION_RADIUS_COLONIAL) continue;

            // Avoid player
            if (Global.getSector().getPlayerFleet().isInOrNearSystem(system)) continue;

            systems.add(system);
        }

        return systems;
    }

    private MarketAPI createBase(StarSystemAPI system, BaseThemeGenerator.EntityLocation loc) {
		MarketAPI market = Global.getFactory().createMarket(MARKET_ID_BASE + Misc.genUID(), "Orbital Station", 3);
		market.setSize(3);

		market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

		market.setFactionId(LoA_Factions.COLONY);

		market.addCondition(Conditions.POPULATION_3);
		market.addCondition(LoA_Ids.LoA_Conditions.ARKARAN_MAJORITY);

		market.addIndustry(Industries.POPULATION);
        market.addIndustry(LoA_Industries.COLONIAL_CORE_BASE);

        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);

		market.addSubmarket(Submarkets.SUBMARKET_OPEN);
		market.addSubmarket(Submarkets.SUBMARKET_BLACK);

		market.getMemoryWithoutUpdate().set(DecivTracker.NO_DECIV_KEY, true);

		market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

		BaseThemeGenerator.AddedEntity added = BaseThemeGenerator
                    .addNonSalvageEntity(system, loc,
                                LoA_Entities.INDUSTRY_STATION,
                                LoA_Factions.COLONY);

		if (added == null || added.entity == null) {
			return null;
		}


		String name = generateName();
		if (name == null) {
			return null;
		}

		market.setName(name);
		added.entity.setName(name);

		BaseThemeGenerator.convertOrbitWithSpin(added.entity, -5f);

		market.setPrimaryEntity(added.entity);
		added.entity.setMarket(market);

		market.setEconGroup(null);

		market.reapplyIndustries();

//        marketId = market.getId();
        Global.getSector().getListenerManager().addListener(this);

		Global.getSector().getEconomy().addMarket(market, true);

        return market;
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


    private static void advanceRoutes(String source, float days) throws ConcurrentModificationException {
        RouteManager man = RouteManager.getInstance();
        List<RouteManager.RouteData> routes = man.getRoutesForSource(source);

		Iterator<RouteManager.RouteData> iter = routes.iterator();
		while (iter.hasNext()) {
            RouteManager.RouteData route = iter.next();

            //if (route.isSuspended()) continue;
            boolean delay = route.getDelay() > 0;
            if (delay) {
                route.setDelay(route.getDelay() - days);
                if (route.getDelay() < 0) route.setDelay(0);
                if (route.getDelay() > 0) continue;

                if (route.getSpawner().shouldCancelRouteAfterDelayCheck(route)) {
                    iter.remove();
                    man.removeFromMap(route);
                    continue;
                }

                route.setTimestamp(Global.getSector().getClock().getTimestamp());
            }

            if (route.getCurrent() == null && route.getSegments().isEmpty()) {
                iter.remove();
                man.removeFromMap(route);
                continue;
            }

            if (route.getCurrent() == null) route.setCurrent(route.getSegments().get(0));

            route.getCurrent().elapsed += days;
    //			route.daysSinceSeenByPlayer += days;

            if (route.getActiveFleet() != null) continue;

            //if (route.isSuspended()) continue;

            if (route.getCurrent().elapsed >= route.getCurrent().daysMax) {
                int index = route.getSegments().indexOf(route.getCurrent());
                if (index < route.getSegments().size() - 1) {
                    route.setCurrent(route.getSegments().get(index + 1));
                } else {
                    if (route.getSpawner().shouldRepeat(route)) {
                        route.setCurrent(null);
                        for (RouteManager.RouteSegment segment : route.getSegments()) {
                            segment.elapsed = 0f;
                        }
                    } else {
                        iter.remove();
                        man.removeFromMap(route);
                    }
                }
            }
		}
    }
}
