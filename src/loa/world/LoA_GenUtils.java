package loa.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.EconomyAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.procgen.DefenderDataOverride;
import com.fs.starfarer.api.impl.campaign.procgen.NebulaEditor;
import com.fs.starfarer.api.impl.campaign.procgen.PlanetConditionGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.StarAge;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.themes.SalvageSpecialAssigner;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.util.Misc;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class LoA_GenUtils {

    /**
     * @param system
     * @param id
     * @param focus
     * @param name
     * @param type
     * @param angle
     * @param radius
     * @param orbitRadius
     * @param orbitDays
     * @return A planet that should be hidden from most scripts
     */
    public static PlanetAPI addHiddenPlanet(StarSystemAPI system, String id, SectorEntityToken focus, String name, String type,
                                            float angle, float radius, float orbitRadius, float orbitDays) {
        PlanetAPI planet = system.addPlanet(id, focus, name, type, angle, radius, orbitRadius, orbitDays);

        MarketAPI market = Global.getFactory().createMarket(planet.getId() + "_fakeMarket", planet.getName(), 3);
        market.setPlanetConditionMarketOnly(false);
        market.setHidden(true);
        market.setPrimaryEntity(planet);
        market.setFactionId(Factions.NEUTRAL);

        planet.setMarket(market);

        return planet;
    }

    public static void unhidePlanetAndGenConditions(PlanetAPI planet, StarAge age) {
        PlanetConditionGenerator.generateConditionsForPlanet(planet, age);
        planet.getMarket().setHidden(false);
        planet.getMarket().setPlanetConditionMarketOnly(true);
    }

    public static final String MARKET_SUFFIX = "_market";
    //Shorthand function for adding a market
    public static MarketAPI addMarketplace(String factionID,
                                           SectorEntityToken primaryEntity,
                                           List<SectorEntityToken> connectedEntities,
                                           String name, int size,
                                           List<String> marketConditions,
                                           List<String> submarkets, List<String> industries,
                                           float tarrif, boolean freePort, boolean withJunkAndChatter) {
        EconomyAPI globalEconomy = Global.getSector().getEconomy();
        String planetID = primaryEntity.getId();
        String marketID = planetID + MARKET_SUFFIX;
        MarketAPI newMarket = Global.getFactory().createMarket(marketID, name, size);
        newMarket.setFactionId(factionID);
        newMarket.setPrimaryEntity(primaryEntity);
        newMarket.getTariff().modifyFlat("generator", tarrif);
        if (null != submarkets) {
            for (String market : submarkets) {
                newMarket.addSubmarket(market);
            }
        }
        for (String condition : marketConditions) {
            newMarket.addCondition(condition);
        }
        for (String industry : industries) {
            newMarket.addIndustry(industry);
        }
        newMarket.setFreePort(freePort);
        if (null != connectedEntities) {
            for (SectorEntityToken entity : connectedEntities) {
                newMarket.getConnectedEntities().add(entity);
            }
        }
        globalEconomy.addMarket(newMarket, withJunkAndChatter);
        primaryEntity.setMarket(newMarket);
        primaryEntity.setName(newMarket.getName());
        primaryEntity.setFaction(factionID);
        Misc.setFullySurveyed(newMarket, null, false);
        if (null != connectedEntities) {
            for (SectorEntityToken entity : connectedEntities) {
                entity.setMarket(newMarket);
                entity.setFaction(factionID);
            }
        }
        return newMarket;
    }


    public static MarketAPI addConditionOnlyMarket(SectorEntityToken entity, ArrayList<String> marketConditions)
    {
        String planetID = entity.getId();
        String marketID = planetID + "_market";

        MarketAPI newMarket = Global.getFactory().createMarket(marketID, entity.getName(), 0);
        newMarket.setPrimaryEntity(entity);
        newMarket.setPlanetConditionMarketOnly(true);
        entity.setMarket(newMarket);

        for (String condition : marketConditions)
        {
            newMarket.addCondition(condition);
        }
        return newMarket;
    }

    public static SectorEntityToken addDerelict(
            StarSystemAPI system, SectorEntityToken focus, String variantId,
            ShipRecoverySpecial.ShipCondition condition, float orbitRadius, boolean recoverable) {

        DerelictShipEntityPlugin.DerelictShipData params = new DerelictShipEntityPlugin.DerelictShipData(new ShipRecoverySpecial.PerShipData(variantId, condition), false);
        SectorEntityToken ship = BaseThemeGenerator.addSalvageEntity(system, Entities.WRECK, Factions.NEUTRAL, params);
        ship.setDiscoverable(true);

        float orbitDays = orbitRadius / (10f + (float) Math.random() * 5f);
        ship.setCircularOrbit(focus, (float) Math.random() * 360f, orbitRadius, orbitDays);

        if (recoverable) {
            SalvageSpecialAssigner.ShipRecoverySpecialCreator creator = new SalvageSpecialAssigner.ShipRecoverySpecialCreator(null, 0, 0, false, null, null);
            Misc.setSalvageSpecial(ship, creator.createSpecial(ship, null));
        }
        return ship;
    }

    //Mini-function for generating the derelicts in the system, and for generating the Champion
    public static SectorEntityToken addDerelict(StarSystemAPI system, SectorEntityToken focus, String variantId,
                                                ShipRecoverySpecial.ShipCondition condition, float orbitRadius, float daysToOrbit,
                                                float startOrbitAngle, boolean recoverable, @Nullable DefenderDataOverride defenders) {

        DerelictShipEntityPlugin.DerelictShipData params = new DerelictShipEntityPlugin.DerelictShipData(new ShipRecoverySpecial.PerShipData(variantId, condition), false);
        SectorEntityToken ship = BaseThemeGenerator.addSalvageEntity(system, Entities.WRECK, Factions.NEUTRAL, params);
        ship.setDiscoverable(true);

        ship.setCircularOrbit(focus, startOrbitAngle, orbitRadius, daysToOrbit);

        if (recoverable) {
            SalvageSpecialAssigner.ShipRecoverySpecialCreator creator = new SalvageSpecialAssigner.ShipRecoverySpecialCreator(null, 0, 0, false, null, null);
            Misc.setSalvageSpecial(ship, creator.createSpecial(ship, null));
        }
        if (defenders != null) {
            Misc.setDefenderOverride(ship, defenders);
        }
        return ship;
    }


    //Shorthand function for cleaning up hyperspace
    public static void cleanup(StarSystemAPI system){
        HyperspaceTerrainPlugin plugin = (HyperspaceTerrainPlugin) Misc.getHyperspaceTerrain().getPlugin();
        NebulaEditor editor = new NebulaEditor(plugin);
        float minRadius = plugin.getTileSize() * 2f;

        float radius = system.getMaxRadiusInHyperspace();
        editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius * 0.5f, 0f, 360f);
        editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius, 0f, 360f, 0.25f);
    }

}
