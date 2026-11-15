package data.scripts.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.campaign.BattleAPI;
import com.fs.starfarer.api.campaign.CampaignEventListener.FleetDespawnReason;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.listeners.FleetEventListener;
import com.fs.starfarer.api.impl.campaign.econ.ShippingDisruption;
import com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetAssignmentAI;
import com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetAssignmentAI.EconomyRouteData;
import com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.ROUTE_DST_LOAD;
import static com.fs.starfarer.api.impl.campaign.fleets.EconomyFleetRouteManager.createTradeRouteFleet;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager.RouteData;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager.RouteFleetSpawner;
import java.util.Random;

/**
 * Author: SafariJohn
 */
public class LoA_GenTradeFleetListener implements FleetEventListener, RouteFleetSpawner {

	public void reportBattleOccurred(CampaignFleetAPI fleet, CampaignFleetAPI primaryWinner, BattleAPI battle) {
		// already reduced by losses taken
		//System.out.println("Cargo: " + fleet.getCargo().getMaxCapacity());

		RouteData route = RouteManager.getInstance().getRoute(LoA_AnarakaadGen.TRADE_FLEET_SPAWNER, fleet);
		if (route == null || !(route.getCustom() instanceof EconomyFleetAssignmentAI.EconomyRouteData)) return;

		if (route.isExpired()) return;

		EconomyFleetAssignmentAI.EconomyRouteData data = (EconomyFleetAssignmentAI.EconomyRouteData) route.getCustom();

		float cargoCap = fleet.getCargo().getMaxCapacity();
		float fuelCap = fleet.getCargo().getMaxFuel();
		float personnelCap = fleet.getCargo().getMaxPersonnel();

		float lossFraction = 0.34f;

		//boolean returning = route.getCurrentIndex() >= 3;
		boolean returning = false;
		if (route.getCurrent() != null && route.getCurrentSegmentId() >= ROUTE_DST_LOAD) {
			returning = true;
		}

		// whether it lost enough carrying capacity to count as an economic loss
		// of that commodity at destination markets
		boolean lostCargo = data.cargoCap * lossFraction > cargoCap;
		boolean lostFuel = data.fuelCap * lossFraction > fuelCap;
		boolean lostPersonnel = data.personnelCap * lossFraction > personnelCap;

		// set to 0f so that the loss doesn't happen multiple times for a commodity
		if (lostCargo) data.cargoCap = 0f;
		if (lostFuel) data.fuelCap = 0f;
		if (lostPersonnel) data.personnelCap = 0f;

		EconomyFleetRouteManager.applyLostShipping(data, returning, lostCargo, lostFuel, lostPersonnel);

		// if it's lost all 3 capacities, also trigger a general shipping capacity loss at market
		boolean allThreeLost = true;
		allThreeLost &= data.cargoCap <= 0f || lostCargo;
		allThreeLost &= data.fuelCap <= 0f || lostFuel;
		allThreeLost &= data.personnelCap <= 0f || lostPersonnel;
//		if (fullyLost) {

		boolean applyAccessLoss = allThreeLost;
		if (applyAccessLoss) {
			ShippingDisruption.getDisruption(data.from).addShippingLost(data.size);
			ShippingDisruption.getDisruption(data.from).notifyDisrupted(ShippingDisruption.ACCESS_LOSS_DURATION);
		}

	}

    @Override
	public void reportFleetDespawnedToListener(CampaignFleetAPI fleet,
                FleetDespawnReason reason, Object param) {}

    @Override
    public CampaignFleetAPI spawnFleet(RouteData route) {
		Random random = new Random();
		if (route.getSeed() != null) {
			random = new Random(route.getSeed());
		}

		CampaignFleetAPI fleet = createTradeRouteFleet(route, random);
		if (fleet == null) return null;

		//fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_TRADE_FLEET, true);

		fleet.addEventListener(this);

		fleet.addScript(new EconomyFleetAssignmentAI(fleet, route));
		return fleet;
    }

    @Override
    public boolean shouldCancelRouteAfterDelayCheck(RouteData route) {
		String factionId = route.getFactionId();

		boolean smuggling = false;
		if (route.getCustom() instanceof EconomyFleetAssignmentAI.EconomyRouteData) {
			smuggling = ((EconomyRouteData) route.getCustom()).smuggling;
		}

		if (factionId != null && route.getMarket() != null && !smuggling &&
				route.getMarket().getFaction().isHostileTo(factionId)) {
			return true;
		}
		return false;
    }

    @Override
    public boolean shouldRepeat(RouteData route) { return false; }
    @Override
    public void reportAboutToBeDespawnedByRouteManager(RouteData route) { }

}
