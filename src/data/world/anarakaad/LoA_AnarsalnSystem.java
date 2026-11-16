package data.world.anarakaad;

import java.awt.Color;

import com.fs.starfarer.api.impl.campaign.CoreLifecyclePluginImpl;
import com.fs.starfarer.api.impl.campaign.procgen.StarAge;
import org.lazywizard.lazylib.MathUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.JumpPointAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import data.ids.LoA_Ids.IdName;
import data.ids.LoA_Ids.LoA_Conditions;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Submarkets;
import java.util.Arrays;
import java.util.Random;

/**
 * Author: SafariJohn
 */
public class LoA_AnarsalnSystem {
    // Star
    public static final IdName PRIMARY = new IdName("Anarsaln", "Anarsaln"); // Yellow star

    // Planets

    public static final IdName PLANET1 = new IdName("loa_anarsaln_01", "Letanor"); // Lava Minor
    public static final IdName DOPE = new IdName("loa_anarsaln_02", "Dope"); // Barren Desert
    public static final IdName ANARAKAAD = new IdName("loa_anarsaln_03", "Anarakaad"); // Tundra
        public static final IdName COMMN = new IdName("loa_anarsaln_31","Commn"); // Barren
        public static final IdName HOLNYN = new IdName("loa_anarsaln_32","Holnyn"); // Barren
    public static final IdName VAPOR = new IdName("loa_anarsaln_04", "Vapor"); // Gas Giant
        public static final IdName PLANET41 = new IdName("loa_anarsaln_41","Talash"); // Lava Minor
        public static final IdName PLANET42 = new IdName("loa_anarsaln_31","Plain"); // Cryovolcanic
    public static final IdName PLANET5 = new IdName("loa_anarsaln_05", "Arko"); // Rocky Ice

    // Stable points
    public static final IdName SP1 = new IdName("loa_anarsaln_stable_1", null);
    public static final IdName SP2 = new IdName("loa_anarsaln_stable_2", null);
    public static final IdName SP3 = new IdName("loa_anarsaln_stable_3", null);

    // Jump points
    public static final IdName JP1 = new IdName(ANARAKAAD.id + "_jumpoint", ANARAKAAD.name + " Jump Point");
    public static final IdName JP2 = new IdName(VAPOR.id + "_jumpoint", VAPOR.name + " Jump Point");

    public static StarSystemAPI generate(SectorAPI sector) {
        StarSystemAPI system = sector.createStarSystem(PRIMARY.name);

        PlanetAPI anarsaln_star = system.initStar(PRIMARY.id,
                     StarTypes.YELLOW, // id in planets.json
                     800f,		// radius (in pixels at default zoom)
                     400); // corona radius, from star edge


        system.setLightColor(new Color(255,255,255));

            // Stable Locations
        SectorEntityToken stableLoc1 = system.addCustomEntity(SP1.id, SP1.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc1.setCircularOrbit(anarsaln_star, MathUtils.getRandomNumberInRange(0f,360f),4000, 290);

        SectorEntityToken stableLoc2 = system.addCustomEntity(SP2.id, SP2.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc2.setCircularOrbit(anarsaln_star, MathUtils.getRandomNumberInRange(0f,360f),6000, 380);

        SectorEntityToken stableLoc3 = system.addCustomEntity(SP3.id, SP3.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc3.setCircularOrbit(anarsaln_star, MathUtils.getRandomNumberInRange(0f,360f),10000, 650);

            // Sets the background image
//        system.setBackgroundTextureFilename("graphics/tahlan/backgrounds/tahlan_lethia.jpg");


        PlanetAPI anarsaln_1 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system, PLANET1.id,
                anarsaln_star,
                PLANET1.name,
                "barren3",
                360f*(float)Math.random(),
                50,
                2000,
                130);

            //Inner Belt
        system.addAsteroidBelt(anarsaln_star, 125, 2750, 500, 200, 300, Terrain.ASTEROID_BELT, "Inner Belt");

        PlanetAPI anarsaln_2 = LoA_AnarakaadProcGenerator.addHiddenPlanet(system, DOPE.id,
                anarsaln_star,
                DOPE.name,
                "barren-desert",
                360f*(float)Math.random(),
                125,
                3500,
                250);

        PlanetAPI anarsaln_3 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system, ANARAKAAD.id,
                anarsaln_star,
                ANARAKAAD.name,
                "tundra",
                360f*(float)Math.random(),
                180,
                8000,
                455);

//        lethia_5.setCustomDescriptionId("tahlan_planet_kassadar");
//        lethia_5.setInteractionImage("illustrations","tahlan_kassadar_illus");
        system.addRingBand(anarsaln_3, "misc", "rings_dust0", 256f, 1, Color.gray, 256f, 360, 400f);
        //SectorEntityToken lethia_5_station = system.addCustomEntity("tahlan_lethia_station", "Skyward Station", "tahlan_station_skyward", "independent");
        //lethia_5_station.setCircularOrbitPointingDown(lethia_5, 360*(float)Math.random(), 200, 50);

        //lethia_5_market.addIndustry(Industries.ORBITALWORKS,new ArrayList<String>(Arrays.asList(Items.CORRUPTED_NANOFORGE)));

        PlanetAPI anarsaln_31 = LoA_AnarakaadProcGenerator.addHiddenPlanet(system, COMMN.id,
                anarsaln_3,
                COMMN.name,
                "barren",
                360f*(float)Math.random(),
                40,
                500,
                30);

        PlanetAPI anarsaln_32 = LoA_AnarakaadProcGenerator.addHiddenPlanet(system, HOLNYN.id,
                    anarsaln_3,
                    HOLNYN.name,
                "barren",
                360f*(float)Math.random(),
                20,
                1000,
                200);

        //Jump point for Anarakaad
        JumpPointAPI jumpPoint1 = Global.getFactory().createJumpPoint(JP1.id, JP1.name);
        jumpPoint1.setCircularOrbit(anarsaln_3, 290, 1400, 120);
        jumpPoint1.setRelatedPlanet(anarsaln_3);
        system.addEntity(jumpPoint1);

        //Outer
        system.addAsteroidBelt(anarsaln_star, 350, 11000, 1250, 200, 300, Terrain.ASTEROID_BELT, "Outer Belt");

        PlanetAPI anarsaln_4 = LoA_AnarakaadProcGenerator.addHiddenPlanet(system, VAPOR.id,
                anarsaln_star,
                VAPOR.name,
                "gas_giant",
                360f*(float)Math.random(),
                420,
                13500,
                920);

        PlanetAPI anarsaln_41 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system, PLANET41.id,
                anarsaln_4,
                PLANET41.name,
                "barren_venuslike",
                360f*(float)Math.random(),
                60,
                750,
                45);

        PlanetAPI anarsaln_42 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system, PLANET42.id,
                anarsaln_4,
                PLANET42.name,
                "cryovolcanic",
                360f*(float)Math.random(),
                45,
                1250,
                125);

        //Jump point for Vapor
        JumpPointAPI jumpPoint2 = Global.getFactory().createJumpPoint(JP2.id, JP2.name);
        jumpPoint2.setCircularOrbit(anarsaln_4, 100, 1750, 200);
        jumpPoint2.setRelatedPlanet(anarsaln_4);
        system.addEntity(jumpPoint2);

        PlanetAPI anarsaln_5 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system, PLANET5.id,
                anarsaln_star,
                PLANET5.name,
                "rocky_ice",
                360f*(float)Math.random(),
                75,
                20000,
                2500);

        return system;
    }

    public static void addInitialMarkets(SectorAPI sector) {
        StarSystemAPI system = sector.getStarSystem(PRIMARY.name);

        system.setEnteredByPlayer(true);


        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET1.id), StarAge.AVERAGE);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET41.id), StarAge.AVERAGE);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET42.id), StarAge.AVERAGE);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET5.id), StarAge.AVERAGE);


         MarketAPI anarsaln_2_market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.HAMMER,
                    system.getEntityById(LoA_AnarsalnSystem.DOPE.id),
                    null,
                    DOPE.name, 5,
                    Arrays.asList(
                            Conditions.POPULATION_5,
                            Conditions.ORE_ABUNDANT,
                            Conditions.RARE_ORE_ABUNDANT,
                            Conditions.THIN_ATMOSPHERE,
                            Conditions.HOT
                    ),

                    Arrays.asList(
                            LoA_Submarkets.SUBMARKET_OPEN,
                            LoA_Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),

                    Arrays.asList(
                            Industries.POPULATION,
                            Industries.SPACEPORT,
                            Industries.MINING,
                            Industries.WAYSTATION,
                            Industries.PATROLHQ,
                            Industries.HEAVYINDUSTRY,
                            Industries.REFINING,
                            Industries.ORBITALSTATION
                    ),
                    0.3f,
                    false,
                    true);

        MarketAPI anarakaad = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.COLONY,
                    system.getEntityById(LoA_AnarsalnSystem.ANARAKAAD.id),
                    null,
                    LoA_AnarsalnSystem.ANARAKAAD.name,
                    8,
                    Arrays.asList(
                            Conditions.POPULATION_8,
                            Conditions.HABITABLE,
                            Conditions.FARMLAND_POOR,
                            Conditions.ORE_MODERATE,
                            Conditions.RARE_ORE_SPARSE,
                            Conditions.ORGANICS_TRACE,
                            Conditions.COLD,
                            LoA_Conditions.ARKARAN_MAJORITY
                    ),

                    Arrays.asList(
                            LoA_Submarkets.SUBMARKET_OPEN,
                            LoA_Submarkets.COLONIAL_MILITARY,
                            LoA_Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),

                    Arrays.asList(
                            Industries.POPULATION,
                            Industries.MEGAPORT,
                            Industries.LIGHTINDUSTRY,
                            Industries.FARMING,
                            Industries.WAYSTATION,
                            Industries.STARFORTRESS,
                            Industries.HEAVYBATTERIES,
                            Industries.MILITARYBASE,
                            Industries.ORBITALWORKS
                    ),
                    0.3f,
                    false,
                    true);

        MarketAPI anarsaln_31_market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.SKAILAR,
                    system.getEntityById(COMMN.id),
                    null,
                    "Skailar HQ",
                    5,
                            Arrays.asList(
                                    Conditions.POPULATION_5,
                                    Conditions.ORE_MODERATE,
                                    Conditions.RARE_ORE_SPARSE,
                                    Conditions.NO_ATMOSPHERE,
                                    Conditions.LOW_GRAVITY,
                                    Conditions.COLD,
                                    LoA_Conditions.ARKARAN_MAJORITY
                    ),

                            Arrays.asList(
                                    LoA_Submarkets.SUBMARKET_OPEN,
                                    LoA_Submarkets.SUBMARKET_BLACK,
                                    Submarkets.SUBMARKET_STORAGE
                    ),

                            Arrays.asList(
                                    Industries.POPULATION,
                                    Industries.SPACEPORT,
                                    Industries.LIGHTINDUSTRY,
                                    Industries.PATROLHQ,
                                    Industries.MINING,
                                    Industries.HEAVYINDUSTRY
                            ),
                    0.3f,
                    false,
                    true);

        MarketAPI anarsaln_32_market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.HAMMER,
                    system.getEntityById(LoA_AnarsalnSystem.HOLNYN.id),
                    null,
                    "Sunrise Franchise",
                    3,
                    Arrays.asList(
                            Conditions.POPULATION_3,
                            Conditions.ORE_SPARSE,
                            Conditions.RARE_ORE_MODERATE,
                            Conditions.NO_ATMOSPHERE,
                            Conditions.LOW_GRAVITY,
                            Conditions.COLD,
                            LoA_Conditions.ARKARAN_MAJORITY
                    ),

                    Arrays.asList(
                            LoA_Submarkets.SUBMARKET_OPEN,
                            LoA_Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),

                    Arrays.asList(
                            Industries.POPULATION,
                            Industries.SPACEPORT,
                            Industries.REFINING,
                            Industries.WAYSTATION,
                            Industries.PATROLHQ
                    ),
                    0.3f,
                    false,
                    true);

        MarketAPI anarsaln_4_market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.PIRATES,
                    system.getEntityById(VAPOR.id),
                    null,
                    VAPOR.name, 4,
                    Arrays.asList(
                            Conditions.POPULATION_4,
                            Conditions.FRONTIER,
                            Conditions.ORGANIZED_CRIME,
                            Conditions.VICE_DEMAND,
                            Conditions.COLD,
                            Conditions.HIGH_GRAVITY,
                            Conditions.POOR_LIGHT,
                            Conditions.DENSE_ATMOSPHERE,
                            Conditions.VOLATILES_PLENTIFUL,
                            LoA_Conditions.ARKARAN_MAJORITY
                    ),

                    Arrays.asList(
                            LoA_Submarkets.SUBMARKET_OPEN,
                            LoA_Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),

                    Arrays.asList(
                            Industries.POPULATION,
                            Industries.SPACEPORT,
                            Industries.MINING,
                            Industries.WAYSTATION,
                            Industries.HEAVYBATTERIES,
                            Industries.MILITARYBASE
                    ),
                    0.3f,
                    false,
                    true);

        CoreLifecyclePluginImpl.createInitialPeople(anarsaln_2_market, new Random());
        CoreLifecyclePluginImpl.createInitialPeople(anarakaad, new Random());
        CoreLifecyclePluginImpl.createInitialPeople(anarsaln_31_market, new Random());
        CoreLifecyclePluginImpl.createInitialPeople(anarsaln_32_market, new Random());
        CoreLifecyclePluginImpl.createInitialPeople(anarsaln_4_market, new Random());
        CoreLifecyclePluginImpl.addMissingPeople();
    }
}
