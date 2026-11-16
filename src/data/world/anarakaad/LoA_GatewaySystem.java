package data.world.anarakaad;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.JumpPointAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.StarTypes;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.impl.campaign.ids.Terrain;
import com.fs.starfarer.api.impl.campaign.procgen.StarAge;
import data.ids.LoA_Ids.IdName;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Submarkets;
import static data.world.anarakaad.LoA_AnarakaadProcGenerator.addMarketplace;
import java.util.Arrays;

/**
 * Author: SafariJohn
 */
public class LoA_GatewaySystem {
    public static final IdName PRIMARY = new IdName("Gateway", "Gateway"); // Orange Star

    // Planets
    public static final IdName PLANET1 = new IdName("loa_gate_01", "Salsar"); // Barren-Bombarded
    public static final IdName PLANET2 = new IdName("loa_gate_02", "Threshold"); // Gas Giant
        public static final IdName PLANET21 = new IdName("loa_gate_21", "Tak"); // Lava Minor
        public static final IdName GATEWAY = new IdName("loa_gate_22", "Gateway"); // Arid
        public static final IdName PLANET23 = new IdName("loa_gate_23", "Hermit"); // Barren
    public static final IdName PLANET3 = new IdName("loa_gate_03", "Swenyon"); // Ice Giant
        public static final IdName SWANP = new IdName("loa_gate_31", "Swanp"); // Toxic
        public static final IdName PLANET32 = new IdName("loa_gate_32", "Sadid"); // Cryovolcanic
    public static final IdName HMNYIN = new IdName("loa_gate_04", "Hmnyin"); // Frozen

    // Stable points
    public static final IdName SP1 = new IdName("loa_gateway_stable_1", null);
    public static final IdName SP2 = new IdName("loa_gateway_stable_2", null);

    // Jump points
    public static final IdName JP1 = new IdName(PLANET2.id + "_jumpoint", PLANET2.name + " Jump Point");
    public static final IdName JP2 = new IdName(PLANET2.id + "_jumpoint", PLANET2.name + " Jump Point");
    public static final IdName JP3 = new IdName(PLANET2.id + "_jumpoint", PLANET2.name + " Jump Point");

    public static StarSystemAPI generate(SectorAPI sector) {
        StarSystemAPI system = sector.createStarSystem(PRIMARY.name);

        PlanetAPI gateway_star = system.initStar(PRIMARY.id,
                     StarTypes.ORANGE, // id in planets.json
                     600f,		// radius (in pixels at default zoom)
                     300); // corona radius, from star edge

        // Stable points
        SectorEntityToken stableLoc1 = system.addCustomEntity(SP1.id, SP1.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc1.setCircularOrbit(gateway_star, 300, 1550, 100);

        SectorEntityToken stableLoc2 = system.addCustomEntity(SP2.id, SP2.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc2.setCircularOrbit(gateway_star, 100, 3750, 250);

        //Planet 1
         PlanetAPI loa_gate_01 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET1.id,
                    gateway_star,
                    PLANET1.name,
                    "barren-bombarded",
                    360f*(float)Math.random(),
                    80,
                    1250,
                    75);

        //Young Hazard
        system.addAsteroidBelt(gateway_star, 100, 1250, 500, 35, 100, Terrain.ASTEROID_BELT, "Young Hazard");

        //Planet 2
         PlanetAPI loa_gate_02 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET2.id,
                    gateway_star,
                    PLANET2.name,
                    "gas_giant",
                    360f*(float)Math.random(),
                    350,
                    6000,
                    310);

       //Planet 21
         PlanetAPI loa_gate_21 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET21.id,
                    loa_gate_02,
                    PLANET21.name,
                    "lava_minor",
                    360f*(float)Math.random(),
                    60,
                    700,
                    40);

        //Planet 22
         PlanetAPI loa_gate_22 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    GATEWAY.id,
                    loa_gate_02,
                    GATEWAY.name,
                    "arid",
                    360f*(float)Math.random(),
                    100,
                    1500,
                    180);



        //Planet 23
         PlanetAPI loa_gate_23 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET23.id,
                    loa_gate_02,
                    PLANET23.name,
                    "barren_castiron",
                    360f*(float)Math.random(),
                    40,
                    2100,
                    500);

        //Jump point for Threshold
        JumpPointAPI jumpPoint2 = Global.getFactory().createJumpPoint(JP2.id, JP2.name);
        jumpPoint2.setCircularOrbit(loa_gate_02, 100, 1900, 250);
        jumpPoint2.setRelatedPlanet(loa_gate_02);
        system.addEntity(jumpPoint2);

        //Planet 3
         PlanetAPI loa_gate_03 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET3.id,
                    gateway_star,
                    PLANET3.name,
                    "ice_giant",
                    360f*(float)Math.random(),
                    275,
                    10000,
                    800);

        //Planet 31
         PlanetAPI loa_gate_31 = LoA_AnarakaadProcGenerator.addHiddenPlanet(system,
                    SWANP.id,
                    loa_gate_03,
                    SWANP.name,
                    "toxic",
                    360f*(float)Math.random(),
                    70,
                    600,
                    40);



        //Planet 32
         PlanetAPI loa_gate_32 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET32.id,
                    loa_gate_03,
                    PLANET32.name,
                    "cryovolcanic",
                    360f*(float)Math.random(),
                    45,
                    1000,
                    100);

        //Jump point for Swenyon
        JumpPointAPI jumpPoint3 = Global.getFactory().createJumpPoint(JP3.id, JP3.name);
        jumpPoint3.setCircularOrbit(loa_gate_03, 125, 1250, 125);
        jumpPoint3.setRelatedPlanet(loa_gate_03);
        system.addEntity(jumpPoint3);

        //Planet 4
         PlanetAPI loa_gate_04 = LoA_AnarakaadProcGenerator.addHiddenPlanet(system,
                    HMNYIN.id,
                    gateway_star,
                    HMNYIN.name,
                    "frozen",
                    360f*(float)Math.random(),
                    110,
                    20000,
                    2000);

        return system;
    }

    public static void addInitialMarkets(SectorAPI sector) {
        StarSystemAPI system = sector.getStarSystem(PRIMARY.name);
        system.setEnteredByPlayer(true);

        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET1.id), StarAge.YOUNG);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET2.id), StarAge.YOUNG);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET21.id), StarAge.YOUNG);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET23.id), StarAge.YOUNG);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET3.id), StarAge.YOUNG);
        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET32.id), StarAge.YOUNG);

         MarketAPI loa_gate_22_market = addMarketplace(
                    LoA_Factions.COLONY,
                    system.getEntityById(GATEWAY.id),
                    null,
                    GATEWAY.name, 4,
                    Arrays.asList(
                            Conditions.POPULATION_4,
                            Conditions.FRONTIER,
                            Conditions.ORE_MODERATE,
                            Conditions.RARE_ORE_SPARSE,
                            Conditions.ORGANICS_TRACE,
                            Conditions.FARMLAND_POOR,
                            Conditions.HABITABLE,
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
                            Industries.FARMING,
                            Industries.WAYSTATION,
                            Industries.PATROLHQ,
                            Industries.ORBITALSTATION
                    ),
                    0.3f,
                    false,
                    true);

         MarketAPI loa_gate_31_market = addMarketplace(
                    LoA_Factions.SKAILAR,
                    system.getEntityById(SWANP.id),
                    null,
                    SWANP.name, 3,
                    Arrays.asList(
                            Conditions.POPULATION_3,
                            Conditions.OUTPOST,
                            Conditions.ORE_MODERATE,
                            Conditions.RARE_ORE_SPARSE,
                            Conditions.ORGANICS_PLENTIFUL,
                            Conditions.VOLATILES_ABUNDANT,
                            Conditions.COLD,
                            Conditions.TOXIC_ATMOSPHERE,
                            Conditions.TECTONIC_ACTIVITY,
                            Conditions.DENSE_ATMOSPHERE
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
                            Industries.PATROLHQ
                    ),
                    0.3f,
                    false,
                    true);

        MarketAPI loa_gate_4_market = addMarketplace(
                    LoA_Factions.PIRATES,
                    system.getEntityById(HMNYIN.id), null,
                "Hmnyin", 3,
                Arrays.asList(
                        Conditions.POPULATION_3,
                        Conditions.ORE_SPARSE,
                        Conditions.VOLATILES_PLENTIFUL,
                        Conditions.THIN_ATMOSPHERE,
                        Conditions.VERY_COLD,
                        Conditions.DARK,
                        Conditions.LOW_GRAVITY,
                        Conditions.FREE_PORT,
                        Conditions.ORGANIZED_CRIME,
                        Conditions.FRONTIER,
                        Conditions.VICE_DEMAND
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
                        Industries.ORBITALSTATION
                ),
                0.3f,
                false,
                true);
    }

}
