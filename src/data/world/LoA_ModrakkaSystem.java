package data.world;

import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.MarketConditionAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.intel.deciv.DecivTracker;
import com.fs.starfarer.api.impl.campaign.procgen.PlanetConditionGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.StarAge;
import data.ids.LoA_Ids.*;
import java.util.Arrays;

/**
 * Author: SafariJohn
 */
public class LoA_ModrakkaSystem {
    public static final IdName PRIMARY = new IdName("Modrakka", "Modrakka"); // White Dwarf

    public static final IdName PLANET1 = new IdName("loa_modr_01", "Modrakka 1"); // Barren
    public static final IdName PLANET2 = new IdName("loa_modr_02", "Modrakka 2"); // Barren

    public static StarSystemAPI generate(SectorAPI sector) {
        StarSystemAPI system = sector.createStarSystem(PRIMARY.name);

        PlanetAPI modrakka_star = system.initStar(PRIMARY.id,
                     StarTypes.WHITE_DWARF, // id in planets.json
                     200f,		// radius (in pixels at default zoom)
                     100); // corona radius, from star edge

         //Planet 1
         PlanetAPI loa_modr_01 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,PLANET1.id,
                    modrakka_star,
                    PLANET1.name,
                    "barren_castiron",
                    360f*(float)Math.random(),
                    100,
                    1750,
                    175);

        //Modrakka's First Belt
        system.addAsteroidBelt(modrakka_star, 100, 1750, 500, 150, 200, Terrain.ASTEROID_BELT, "Modrakka's First Belt");

        //Modrakka's Second Belt
        system.addAsteroidBelt(modrakka_star, 50, 5000, 100, 275, 325, Terrain.ASTEROID_BELT, "Modrakka's Second Belt");

        //Planet 2
         PlanetAPI loa_modr_02 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,PLANET2.id,
                    modrakka_star,
                    PLANET2.name,
                    "barren_castiron",
                    360f*(float)Math.random(),
                    30,
                    5000,
                    300);

        return system;
    }

    public static void addInitialMarkets(SectorAPI sector) {
        StarSystemAPI system = sector.getStarSystem(PRIMARY.name);
        system.setEnteredByPlayer(true);

        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET1.id), StarAge.OLD);

        MarketAPI loa_modr_02_market = LoA_AnarakaadProcGenerator.addMarketplace(
                    Factions.TRITACHYON,
                    system.getEntityById(PLANET2.id),
                    null,
                    PLANET2.name, 3,
                    Arrays.asList(
                            Conditions.POPULATION_3,
                            Conditions.OUTPOST,
                            Conditions.ORE_SPARSE,
                            Conditions.RARE_ORE_SPARSE,
                            Conditions.NO_ATMOSPHERE,
                            Conditions.LOW_GRAVITY,
                            Conditions.VERY_COLD
                    ),
                    Arrays.asList(
                            Submarkets.SUBMARKET_OPEN,
                            Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),
                    Arrays.asList(
                            Industries.POPULATION,
                            Industries.SPACEPORT,
                            Industries.HEAVYBATTERIES
                    ),
                    0.3f,
                    false,
                    true);

        loa_modr_02_market.setEconGroup(loa_modr_02_market.getId());
        loa_modr_02_market.setHidden(true);
        loa_modr_02_market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);
//        loa_modr_02.setSensorProfile(1f);
//        loa_modr_02.setDiscoverable(true);
//        loa_modr_02.setDiscoveryXP(1000f);
//        loa_modr_02.getDetectedRangeMod().modifyFlat("gen", 1000f);
        loa_modr_02_market.getMemoryWithoutUpdate().set(DecivTracker.NO_DECIV_KEY, true);
        for (MarketConditionAPI mc : loa_modr_02_market.getConditions()) {
            //if (mc.requiresSurveying()) {
            mc.setSurveyed(true);
            //}
        }
    }

}
