package loa.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.CommodityOnMarketAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.command.WarSimScript;
import com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetAssignmentAI;
import com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.DANGER_LOSS_PROB;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_DST_LOAD;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_DST_UNLOAD;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_SRC_LOAD;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_SRC_UNLOAD;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_TRAVEL_DST;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_TRAVEL_SRC;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager.RouteData;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import loa.ids.LoA_Ids.LoA_Conditions;
import loa.ids.LoA_Ids.LoA_Factions;
import loa.ids.LoA_Ids.LoA_Settings;
import loa.campaign.colonial.LoA_ColonialDevelopmentTracker;
import data.scripts.util.MagicSettings;

import java.util.*;

import loa.world.anarakaad.*;
import org.apache.log4j.Logger;

/**
 * Author: SafariJohn
 */
public class LoA_AnarakaadGen {
    public static final String TRADE_FLEET_SPAWNER = "loa_tempEcon";
    public static final int NUM_TRADE_ROUTES = 5;

    public static final float ADVANCE_DAYS = 700f;
    public static final float ADVANCE_INTERVAL = 1f;
	public static Logger LOGGER = Global.getLogger(LoA_AnarakaadGen.class);

    public static final List<String> ADVANCE_MARKETS = new ArrayList<>();
    static {
        String suffix = LoA_AnarakaadProcGenerator.MARKET_SUFFIX;
        ADVANCE_MARKETS.add(LoA_AnarsalnSystem.DOPE.id + suffix);
        ADVANCE_MARKETS.add(LoA_AnarsalnSystem.ANARAKAAD.id + suffix);
        ADVANCE_MARKETS.add(LoA_AnarsalnSystem.COMMN.id + suffix);
        ADVANCE_MARKETS.add(LoA_AnarsalnSystem.HOLNYN.id + suffix);
        ADVANCE_MARKETS.add(LoA_AnarsalnSystem.VAPOR.id + suffix);
        ADVANCE_MARKETS.add(LoA_AytanseggSystem.MEATBALL.id + suffix);
        ADVANCE_MARKETS.add(LoA_AytanseggSystem.ICATTA.id + suffix);
        ADVANCE_MARKETS.add(LoA_GatewaySystem.GATEWAY.id + suffix);
        ADVANCE_MARKETS.add(LoA_GatewaySystem.HMNYIN.id + suffix);
        ADVANCE_MARKETS.add(LoA_GatewaySystem.SWANP.id + suffix);
        ADVANCE_MARKETS.add(LoA_ModrakkaSystem.PLANET2.id + suffix);
    }

    public static final List<String> ADVANCE_INDUSTRIES = new ArrayList<>();
    static {
        ADVANCE_INDUSTRIES.add(Industries.PATROLHQ);
        ADVANCE_INDUSTRIES.add(Industries.MILITARYBASE);
        ADVANCE_INDUSTRIES.add(Industries.HIGHCOMMAND);
    }

    public static void generate() {
        SectorAPI sector = Global.getSector();

        // Add development tracker
        sector.addScript(LoA_ColonialDevelopmentTracker.getInstance());

        // Initialize markets
        LoA_AnarsalnSystem.addInitialMarkets(sector);
        LoA_AytanseggSystem.addInitialMarkets(sector);
        LoA_GatewaySystem.addInitialMarkets(sector);
        LoA_ModrakkaSystem.addInitialMarkets(sector);

        // Set planets surveyed
        surveySystem(LoA_AnarsalnSystem.PRIMARY.name);
        surveySystem(LoA_AytanseggSystem.PRIMARY.name);
        surveySystem(LoA_GatewaySystem.PRIMARY.name);
        surveySystem(LoA_ModrakkaSystem.PRIMARY.name);

        // Update economy
        Global.getSector().getEconomy().tripleStep();

        // Advance patrol fleet spawners at markets
        for (String id : ADVANCE_MARKETS) {
            MarketAPI market = Global.getSector().getEconomy().getMarket(id);
            if (market == null) continue;

            float advance = ADVANCE_DAYS;
            float amount = Global.getSector().getClock().convertToSeconds(ADVANCE_INTERVAL);
            while (advance > 0) {
                advance -= ADVANCE_INTERVAL;
                advanceIndustries(market, amount);
            }
        }

        // Add trade fleet routes and advance them
        int numTradeRoutes = 0;
        while (numTradeRoutes < NUM_TRADE_ROUTES) {
            RouteData route = addTradeRoute();
            if (route == null) continue;
            if (route.isExpired()) continue;

            numTradeRoutes++;


            float advance = new Random().nextFloat() * 30;
            float amount = Global.getSector().getClock().convertToSeconds(ADVANCE_INTERVAL);
            while (advance > 0) {
                advance -= ADVANCE_INTERVAL;
                boolean removed = advanceRoute(route, amount);

                if (removed) {
                    numTradeRoutes--;
                    break;
                }
            }
        }


        // Add starting conditions to core markets
        List<String> maniaMarkets = MagicSettings.getList(LoA_Settings.MAGIC_ID, LoA_Settings.MANIA_MARKETS);
        List<String> phobiaMarkets = MagicSettings.getList(LoA_Settings.MAGIC_ID, LoA_Settings.PHOBIA_MARKETS);
        List<String> meatMarkets = MagicSettings.getList(LoA_Settings.MAGIC_ID, LoA_Settings.MEAT_MARKETS);

        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            if (maniaMarkets.contains(market.getPrimaryEntity().getId())) {
                market.addCondition(LoA_Conditions.ARKARAN_REACTION);
                market.addTag(LoA_Conditions.TAG_MANIA);
            } else if (phobiaMarkets.contains(market.getPrimaryEntity().getId())) {
                market.addCondition(LoA_Conditions.ARKARAN_REACTION);
                market.addTag(LoA_Conditions.TAG_PHOBIA);
            }

            // TODO: Re-implementation of ARKARAN_CONTRABAND
//            if (meatMarkets.contains(market.getPrimaryEntity().getId())) {
//                market.addCondition(LoA_Conditions.ARKARAN_CONTRABAND);
//            }
        }

        // Update economy again
        Global.getSector().getEconomy().tripleStep();
    }

    private static void surveySystem(String name) {
        StarSystemAPI system = Global.getSector().getStarSystem(name);

        for (PlanetAPI p : system.getPlanets()) {
            if (p.getMarket() == null) {
                Misc.initConditionMarket(p);
            }

            p.getMarket().setSurveyLevel(MarketAPI.SurveyLevel.FULL);
        }
    }

    private static void advanceIndustries(MarketAPI market, float amount) {
        for (String id : ADVANCE_INDUSTRIES) {
            if (market.hasIndustry(id)) {
                market.getIndustry(id).advance(amount);

                // Can't afford random crashes here.
                try {
                    advanceRoutes(market.getId() + "_military", ADVANCE_INTERVAL);
                } catch (ConcurrentModificationException ex) {}
            }
        }
    }

    private static RouteData addTradeRoute() {

		MarketAPI from = pickSourceMarket();
		MarketAPI to = pickDestMarket(from);
		if (from != null && to != null) {

			EconomyFleetAssignmentAI.EconomyRouteData data = EconomyFleetRouteManager.createData(from, to);
			if (data == null) return null;

			LOGGER.info("Added trade fleet route from " + from.getName() + " to " + to.getName());

			Long seed = Misc.genRandomSeed();

			RouteManager.OptionalFleetData extra = new RouteManager.OptionalFleetData(from);
			float tier = data.size;
			float stability = from.getStabilityValue();
			String factionId = from.getFactionId();
			if (!from.getFaction().isHostileTo(Factions.INDEPENDENT) &&
					!to.getFaction().isHostileTo(Factions.INDEPENDENT)) {
				if ((float) Math.random() * 10f > stability + tier) {
					factionId = Factions.INDEPENDENT;
				}
			}
			if (data.smuggling) {
				factionId = Factions.INDEPENDENT;
			}
			extra.factionId = factionId;

			RouteManager.RouteData route = RouteManager.getInstance().addRoute(TRADE_FLEET_SPAWNER, from, seed, extra, new LoA_GenTradeFleetListener());
			route.setCustom(data);

			float pLoss = DANGER_LOSS_PROB.get(WarSimScript.LocationDanger.NONE);
			if (data.smuggling) pLoss *= 0.5;
			if ((float) Math.random() < pLoss) {
				boolean returning = (float) Math.random() < 0.5f;
				EconomyFleetRouteManager.applyLostShipping(data, returning, true, true, true);
				RouteManager.getInstance().removeRote(route);
				return null;
			}

			float orbitDays = data.size * (0.75f + (float) Math.random() * 0.5f);

            route.addSegment(new RouteManager.RouteSegment(ROUTE_SRC_LOAD, orbitDays, from.getPrimaryEntity()));
            route.addSegment(new RouteManager.RouteSegment(ROUTE_TRAVEL_DST, from.getPrimaryEntity(), to.getPrimaryEntity()));
            route.addSegment(new RouteManager.RouteSegment(ROUTE_DST_UNLOAD, orbitDays * 0.5f, to.getPrimaryEntity()));
            route.addSegment(new RouteManager.RouteSegment(ROUTE_DST_LOAD, orbitDays * 0.5f, to.getPrimaryEntity()));
            route.addSegment(new RouteManager.RouteSegment(ROUTE_TRAVEL_SRC, to.getPrimaryEntity(), from.getPrimaryEntity()));
            route.addSegment(new RouteManager.RouteSegment(ROUTE_SRC_UNLOAD, orbitDays, from.getPrimaryEntity()));

            return route;
        }

        return null;
    }

	private static MarketAPI pickSourceMarket() {
		WeightedRandomPicker<MarketAPI> markets = new WeightedRandomPicker<MarketAPI>();
		for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            // Only allowing Colonial markets
            switch (market.getFactionId()) {
                case LoA_Factions.COLONY:
                case LoA_Factions.PIRATES:
                case LoA_Factions.SKAILAR:
                case LoA_Factions.HAMMER: break;
                default: continue;
            }


			if (market.isHidden()) continue;
			if (!market.hasSpaceport()) continue; // markets w/o spaceports don't launch fleets
			if (SharedData.getData().getMarketsWithoutTradeFleetSpawn().contains(market.getId())) continue;


			markets.add(market, market.getSize());
		}
		return markets.pick();
	}

	private static MarketAPI pickDestMarket(MarketAPI from) {
		//return Global.getSector().getEconomy().getMarket("asharu");
		//return Global.getSector().getEconomy().getMarket("chicomoztoc");
		//if (true) return Global.getSector().getEconomy().getMarket("sindria");
		if (from == null) return null;

		WeightedRandomPicker<MarketAPI> markets = new WeightedRandomPicker<MarketAPI>();

//		com.getCommodityMarketData().getMarkets()
//		for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
//			if ((from.getEconGroup() == null && market.getEconGroup() != null) ||
//					(from.getEconGroup() != null && !from.getEconGroup().equals(market.getEconGroup()))) {
//				continue;
//			}
//		}

		List<CommodityOnMarketAPI> relevant = new ArrayList<CommodityOnMarketAPI>();
		for (CommodityOnMarketAPI com : from.getAllCommodities()) {
			if (com.isNonEcon()) continue;

			int exported = Math.min(com.getAvailable(), com.getMaxSupply());
			int imported = Math.max(0, com.getMaxDemand() - exported);
			if (imported > 0 || exported > 0) {
				relevant.add(com);
			}
		}

		for (MarketAPI market : Global.getSector().getEconomy().getMarketsInGroup(from.getEconGroup())) {
            // Only allowing Colonial markets
            switch (market.getFactionId()) {
                case LoA_Factions.COLONY:
                case LoA_Factions.PIRATES:
                case LoA_Factions.SKAILAR:
                case LoA_Factions.HAMMER: break;
                default: continue;
            }

			if (market.isHidden()) continue;
			if (!market.hasSpaceport()) continue; // markets w/o spaceports don't launch fleets
			if (SharedData.getData().getMarketsWithoutTradeFleetSpawn().contains(market.getId())) continue;
			if (market == from) continue;

			int shipping = Misc.getShippingCapacity(market, market.getFaction() == from.getFaction());
			if (shipping <= 0) continue;

			float w = 0f;
			for (CommodityOnMarketAPI com : relevant) {
				int exported = Math.min(com.getAvailable(), com.getMaxSupply());
				exported = Math.min(exported, shipping);
				int imported = Math.max(0, com.getMaxDemand() - exported);
				imported = Math.min(imported, shipping);

				CommodityOnMarketAPI other = market.getCommodityData(com.getId());
				exported = Math.min(exported, other.getMaxDemand() - other.getMaxSupply());
				if (exported < 0) exported = 0;
				imported = Math.min(imported, Math.min(other.getAvailable(), other.getMaxSupply()));

				w += imported;
				w += exported;
			}

			if (from.getFaction().isHostileTo(market.getFaction())) {
				w *= 0.25f;
			}
			markets.add(market, w);
		}

		return markets.pick();

//		for (CommodityOnMarketAPI com : from.getCommoditiesCopy()) {
//
//			SupplierData sd = com.getSupplier();
//			if (sd != null) {
//				if (sd.getMarket() == from) continue;
//				if (SharedData.getData().getMarketsWithoutTradeFleetSpawn().contains(sd.getMarket().getId())) continue;
//				markets.add(sd.getMarket(), sd.getQuantity());
//			}
//			for (SupplierData curr : com.getExports()) {
//				if (curr.getMarket() == from) continue;
//				if (SharedData.getData().getMarketsWithoutTradeFleetSpawn().contains(sd.getMarket().getId())) continue;
//				markets.add(curr.getMarket(), curr.getQuantity());
//			}
//		}
//		return markets.pick();

	}

    private static void advanceRoutes(String source, float days) throws ConcurrentModificationException {
        RouteManager man = RouteManager.getInstance();
        List<RouteData> routes = man.getRoutesForSource(source);

		Iterator<RouteData> iter = routes.iterator();
		while (iter.hasNext()) {
            RouteData route = iter.next();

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

    /**
     *
     * @param route
     * @param days
     * @return whether the route was removed
     */
    private static boolean advanceRoute(RouteData route, float days) {
        RouteManager man = RouteManager.getInstance();

        //if (route.isSuspended()) continue;
        boolean delay = route.getDelay() > 0;
        if (delay) {
            route.setDelay(route.getDelay() - days);
            if (route.getDelay() < 0) route.setDelay(0);
            if (route.getDelay() > 0) return false;

            if (route.getSpawner().shouldCancelRouteAfterDelayCheck(route)) {
                man.removeFromMap(route);
                return true;
            }

            route.setTimestamp(Global.getSector().getClock().getTimestamp());
        }

        if (route.getCurrent() == null && route.getSegments().isEmpty()) {
            man.removeFromMap(route);
            return true;
        }

        if (route.getCurrent() == null) route.setCurrent(route.getSegments().get(0));

        route.getCurrent().elapsed += days;
//			route.daysSinceSeenByPlayer += days;

        if (route.getActiveFleet() != null) return false;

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
                    man.removeFromMap(route);
                    return true;
                }
            }
        }

        return false;
    }
}
