package data.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.EconomyAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.*;
import com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator.GenResult;
import static com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator.MAX_ORBIT_RADIUS;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.impl.campaign.terrain.StarCoronaTerrainPlugin;
import com.fs.starfarer.api.util.Misc;
import java.util.LinkedHashMap;
import java.util.List;
import org.apache.log4j.Logger;

/**
 * Author: SafariJohn
 */
public class LoA_AnarakaadProcGenerator extends StarSystemGenerator {
    public static final String BACKGROUND = "graphics/backgrounds/background5.jpg";
    public static final String MARKET_SUFFIX = "_market";

    public LoA_AnarakaadProcGenerator(CustomConstellationParams params) {
        super(params);
        sector = Global.getSector();

        constellationAge = params.age;
		constellationAgeData = (AgeGenDataSpec) Global.getSettings().getSpec(AgeGenDataSpec.class, constellationAge.name(), true);
        nebulaType = NEBULA_DEFAULT;

		lagrangeParentMap = new LinkedHashMap<SectorEntityToken, PlanetAPI>();
		allNameableEntitiesAdded = new LinkedHashMap<SectorEntityToken, List<SectorEntityToken>>();
    }

    @Override
    @Deprecated
    /**
     * returns null
     */
    public Constellation generate() {
        return null;
    }

    public StarSystemAPI generateStarSystem(String systemName,
                String starName, StarSystemType type) {
        system = sector.createStarSystem(systemName);
        system.setType(type);
        systemType = type;

        system.setBaseName(systemName);

        createSystem(starName, type == StarSystemType.NEBULA);

        return system;
    }

    private void createSystem(String starName, boolean isNebula) {
		sector = Global.getSector();
		hyper = Global.getSector().getHyperspace();

		system.setBackgroundTextureFilename(BACKGROUND);

		star = null;
		secondary = null;
		tertiary = null;
		systemCenter = null;

        system.setAge(StarAge.YOUNG);

		if (!addStars(starName)) {
            Logger.getLogger(LoA_AnarakaadProcGenerator.class).fatal("Failed to generate " + starName + "!");
            cleanup();
            return;
        }

		starAge = StarAge.YOUNG;
		starAgeData = (AgeGenDataSpec) Global.getSettings().getSpec(AgeGenDataSpec.class, starAge.name(), true);

		GenResult result = addPlanetsAndTerrain(MAX_ORBIT_RADIUS);


        if (isNebula) star.setSkipForJumpPointAutoGen(true);

		addJumpPoints(result, false);

        if (isNebula) {
            system.removeEntity(star);
            StarCoronaTerrainPlugin coronaPlugin = Misc.getCoronaFor(star);
            if (coronaPlugin != null) {
                system.removeEntity(coronaPlugin.getEntity());
            }
            system.setStar(null);
            systemCenter = system.initNonStarCenter();
            for (SectorEntityToken entity : system.getAllEntities()) {
                if (entity.getOrbitFocus() == star ||
                    entity.getOrbitFocus() == system.getCenter()) {
                    entity.setOrbit(null);
                }
            }
            system.getCenter().addTag(Tags.AMBIENT_LS);
        }

		system.autogenerateHyperspaceJumpPoints(true, false);

        if (isNebula) system.setStar(star);

		addStableLocations();

		addSystemwideNebula();
    }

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

    //Shorthand function for cleaning up hyperspace
    public static void cleanup(StarSystemAPI system){
        HyperspaceTerrainPlugin plugin = (HyperspaceTerrainPlugin) Misc.getHyperspaceTerrain().getPlugin();
        NebulaEditor editor = new NebulaEditor(plugin);
        float minRadius = plugin.getTileSize() * 2f;

        float radius = system.getMaxRadiusInHyperspace();
        editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius * 0.5f, 0f, 360f);
        editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius, 0f, 360f, 0.25f);
    }

    //    //Shorthand for adding derelicts, thanks Tart
    //    protected void addDerelict(StarSystemAPI system, SectorEntityToken focus, String variantId,
    //                               ShipRecoverySpecial.ShipCondition condition, float orbitRadius, boolean recoverable) {
    //        DerelictShipEntityPlugin.DerelictShipData params = new DerelictShipEntityPlugin.DerelictShipData(new ShipRecoverySpecial.PerShipData(variantId, condition), false);
    //        SectorEntityToken ship = BaseThemeGenerator.addSalvageEntity(system, Entities.WRECK, Factions.NEUTRAL, params);
    //        ship.setDiscoverable(true);
    //
    //        float orbitDays = orbitRadius / (10f + (float) Math.random() * 5f);
    //        ship.setCircularOrbit(focus, (float) Math.random() * 360f, orbitRadius, orbitDays);
    //
    //        if (recoverable) {
    //            SalvageSpecialAssigner.ShipRecoverySpecialCreator creator = new SalvageSpecialAssigner.ShipRecoverySpecialCreator(null, 0, 0, false, null, null);
    //            Misc.setSalvageSpecial(ship, creator.createSpecial(ship, null));
    //        }
    //    }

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
}
