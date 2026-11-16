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
import java.awt.Color;
import java.util.Arrays;

/**
 * Author: SafariJohn
 */
public class LoA_AytanseggSystem {
    public static final IdName PRIMARY = new IdName("Aytan's Egg", "Aytan's Egg"); // Brown Dwarf

        // Planets
    public static final IdName PLANET1 = new IdName("loa_egg_01", "Tor"); // Lava
    public static final IdName MEATBALL = new IdName("loa_egg_02", "Meatball"); // Lava Minor
    public static final IdName ICATTA = new IdName("loa_egg_03", "Iccata"); // Rocky Ice

        // Stable points
    public static final IdName SP1 = new IdName("loa_egg_stable_1", null);
    public static final IdName SP2 = new IdName("loa_egg_stable_2", null);
    public static final IdName SP3 = new IdName("loa_egg_stable_3", null);

             // Jump points
    public static final IdName JP1 = new IdName(MEATBALL.id + "_jumpoint", MEATBALL.name + " Jump Point");

    public static StarSystemAPI generate(SectorAPI sector) {
        StarSystemAPI system = sector.createStarSystem(PRIMARY.name);

        PlanetAPI aytan_star = system.initStar(PRIMARY.id,
                     StarTypes.BROWN_DWARF, // id in planets.json
                     350f,		// radius (in pixels at default zoom)
                     150); // corona radius, from star edge

            // Stable points
        SectorEntityToken stableLoc1 = system.addCustomEntity(SP1.id, SP1.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc1.setCircularOrbit(aytan_star, 300, 1550, 100);

        SectorEntityToken stableLoc2 = system.addCustomEntity(SP2.id, SP2.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc2.setCircularOrbit(aytan_star, 100, 3750, 250);

        SectorEntityToken stableLoc3 = system.addCustomEntity(SP3.id, SP3.name, Entities.STABLE_LOCATION, Factions.NEUTRAL);
        stableLoc3.setCircularOrbit(aytan_star, 225, 9500, 1500);

            //Planet 1
         PlanetAPI loa_egg_01 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    PLANET1.id,
                    aytan_star,
                    PLANET1.name,
                    "lava",
                    360f*(float)Math.random(),
                    50,
                    1000,
                    35);

        //The Broil
        system.addAsteroidBelt(aytan_star, 150, 2000, 2500, 200, 300, Terrain.ASTEROID_BELT, "The Broil");

            system.addRingBand(aytan_star, "misc", "rings_dust0", 256f, 1, Color.white, 512f, 500, 50f);
            system.addRingBand(aytan_star, "misc", "rings_dust0", 256f, 1, Color.white, 1024f, 1000, 100f);
            system.addRingBand(aytan_star, "misc", "rings_dust0", 256f, 1, Color.white, 1024f, 1500, 150f);
            system.addRingBand(aytan_star, "misc", "rings_dust0", 256f, 1, Color.white, 2048f, 2750, 225f);


            //Planet 2
         PlanetAPI loa_egg_02 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    MEATBALL.id,
                    aytan_star,
                    MEATBALL.name,
                    "lava_minor",
                    290,
                    150,
                    3750,
                    250);

        //Jump point for Meatball
        JumpPointAPI jumpPoint1 = Global.getFactory().createJumpPoint(JP1.id, JP1.name);
        jumpPoint1.setCircularOrbit(aytan_star, 210, 3750, 250);
        jumpPoint1.setRelatedPlanet(loa_egg_02);
        system.addEntity(jumpPoint1);

                //The Steep
        system.addAsteroidBelt(aytan_star, 400, 6500, 4000, 200, 300, Terrain.ASTEROID_BELT, "The Steep");

            system.addRingBand(aytan_star, "misc", "rings_ice0", 256f, 1, Color.white, 2048f, 5250, 750f);
            system.addRingBand(aytan_star, "misc", "rings_ice0", 256f, 1, Color.white, 2048f, 6500, 1000f);
            system.addRingBand(aytan_star, "misc", "rings_ice0", 256f, 1, Color.white, 2048f, 7500, 1500f);

            //Planet 2
         PlanetAPI loa_egg_03 = LoA_AnarakaadProcGenerator.addHiddenPlanet(
                    system,
                    ICATTA.id,
                    aytan_star,
                    ICATTA.name,
                    "rocky_ice",
                    360f*(float)Math.random(),
                    75,
                    8000,
                    1000);

        return system;
    }

    public static void addInitialMarkets(SectorAPI sector) {
        StarSystemAPI system = sector.getStarSystem(PRIMARY.name);
        system.setEnteredByPlayer(true);

        LoA_AnarakaadProcGenerator.unhidePlanetAndGenConditions((PlanetAPI) system.getEntityById(PLANET1.id), StarAge.YOUNG);

        MarketAPI loa_egg_02_market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.PIRATES,
                    system.getEntityById(MEATBALL.id),
                    null,
                    MEATBALL.name, 4,
                    Arrays.asList(
                            Conditions.POPULATION_4,
                            Conditions.HOT,
                            Conditions.POOR_LIGHT,
                            Conditions.METEOR_IMPACTS,
                            Conditions.ORE_RICH,
                            Conditions.RARE_ORE_ABUNDANT,
                            Conditions.FRONTIER,
                            Conditions.VICE_DEMAND,
                            Conditions.ORGANIZED_CRIME
                    ),
                    Arrays.asList(
                            LoA_Submarkets.SUBMARKET_OPEN,
                            LoA_Submarkets.COLONIAL_MILITARY,
                            LoA_Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),
                    Arrays.asList(
                            Industries.POPULATION,
                            Industries.SPACEPORT,
                            Industries.HEAVYINDUSTRY,
                            Industries.WAYSTATION,
                            Industries.MILITARYBASE,
                            Industries.STARFORTRESS
                    ),
                    0.3f,
                    false,
                    true);

        MarketAPI loa_egg_03_market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.PIRATES,
                    system.getEntityById(ICATTA.id),
                    null,
                    ICATTA.name, 3,
                    Arrays.asList(
                            Conditions.POPULATION_3,
                            Conditions.VERY_COLD,
                            Conditions.METEOR_IMPACTS,
                            Conditions.DARK,
                            Conditions.ORE_SPARSE,
                            Conditions.VOLATILES_PLENTIFUL,
                            Conditions.FRONTIER,
                            Conditions.ORGANIZED_CRIME,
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
                            Industries.PATROLHQ
                    ),
                    0.3f,
                    false,
                    true);
    }

}
