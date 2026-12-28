
package loa;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.MissileAIPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager;
import com.fs.starfarer.api.impl.campaign.procgen.Constellation;
import com.fs.starfarer.api.impl.campaign.procgen.StarAge;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
import loa.campaign.LoA_MarketReveal_Handler;
import loa.campaign.missions.the_mysterious_lancer.LoA_ChampBlueprint_Script;
import loa.ids.LoA_Ids;
import loa.ids.LoA_Ids.LoA_Entities;
import loa.ids.LoA_LunaSettings;
import loa.ids.LoA_MemFlags;
import loa.ids.LoA_People;
import loa.weapons.missile_ai.LoA_SiegeMissile_AI;
import loa.weapons.missile_ai.LoA_CanMissile_AI_AI;
import loa.weapons.missile_ai.LoA_PDMissile_AI_AI;
import loa.weapons.missile_ai.LoA_RodMissile_AI_AI;
import loa.weapons.missile_ai.LoA_AOE_Torpedo_AI;
import loa.weapons.missile_ai.LoA_Asteroid_AI;
import loa.weapons.missile_ai.LoA_ConeMissile_AI;
import loa.campaign.*;
import loa.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript;
import loa.campaign.colonial.LoA_ColonialXenoDerelict;
import loa.campaign.colonial.LoA_ColonialDevelopmentTracker;
import loa.campaign.colonial.LoA_ColonialXenoFleet;
import loa.campaign.econ.conditions.LoA_RaidEconomy;
import loa.campaign.missions.a_scent_of_adventure.LoA_ChampionBarEventCreator;
import loa.campaign.intel.bar.events.LoA_RevealMarketBarEventCreator;
import loa.campaign.listeners.LoA_PersistentUnlocker_Listener;
import loa.campaign.managers.LoA_CloseAirSupport_Manager;
import loa.world.anarakaad.LoA_AnarakaadConstellation;
import loa.world.anarakaad.LoA_AnarakaadConstellation.LoA_SystemLoc;
import loa.world.anarakaad.LoA_AnarsalnSystem;
import loa.world.anarakaad.LoA_AytanseggSystem;
import loa.world.anarakaad.LoA_GatewaySystem;
import loa.world.anarakaad.LoA_ModrakkaSystem;
import loa.world.anarakaad.LoA_AnarakaadFactionsRelations;
import loa.world.LoA_Anargaia;
import loa.world.procgen.LoA_GenerateJunkTeaser_Script;
import loa.campaign.managers.LoA_ARS_RandomMarkets_Manager;
import lunalib.lunaSettings.LunaSettings;
import org.dark.shaders.light.LightData;
import org.dark.shaders.util.ShaderLib;
import org.dark.shaders.util.TextureData;
import exerelin.campaign.SectorManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.magiclib.campaign.MagicDeferredDHullRestore;

public class LoA_ModPlugin extends BaseModPlugin {
    public static final String SECTOR_AGE_KEY = "$LoA_sectorAge";
    public static final String SECTOR_SIZE_KEY = "$LoA_sectorSize";

    private transient static StarAge SECTOR_AGE = StarAge.AVERAGE;
    private transient static String SECTOR_SIZE = "small"; // Assume anything other than "small" is normal-sized


    //Custom Missile AIs
    public static final String SIEGE_MISSILE = "al_nuclear_cannon";
    public static final String ASTEROID_MISSILE = "loa_asteroid";
    public static final String ROD_MISSILE = "al_rod_mrm";
    public static final String CAN_MISSILE = "al_cone_missile";
    public static final String CAN_CAN = "loa_can_can";
    public static final String NEEDLE_MISSILE = "loa_needle_missile";
    public static final String MOSAIC_TORPEDO = "loa_mosaic_torpedo";

    //Set up change throught boolean for future posible testing

    public static boolean isLunaLib = false;

    //Loads in if we have Nexerelin or not; this is important for some later script checking
    public static transient boolean isExerelin;

    @Override
    public void onApplicationLoad() {
        isExerelin = Global.getSettings().getModManager().isModEnabled("nexerelin");
        isLunaLib = Global.getSettings().getModManager().isModEnabled("lunalib");

        //Anarakaad only available with Lunalib
        if(LoA_ModPlugin.isLunaLib && LunaSettings.getBoolean(LoA_Ids.MOD_ID, LoA_LunaSettings.ENABLE_ANARAKAAD).booleanValue()) {
            var hull_specs = Global.getSettings().getAllShipHullSpecs();
            for (ShipHullSpecAPI spec : hull_specs) {
                if (spec.getHullId().startsWith("loalt")) {
                    spec.getHints().add(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }

                if (spec.getHullId().equals("loa_mt_lyons_ps")) {
                    spec.getHints().add(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }
            }
        }

        //todo Probably redundant? Remove at some point
        boolean hasLazyLib = Global.getSettings().getModManager().isModEnabled("lw_lazylib");
        if (!hasLazyLib) {
            throw new RuntimeException("Legacy of Arkgneisis requires LazyLib!"
                    + "\nGet it at http://fractalsoftworks.com/forum/index.php?topic=5444");
        }

        boolean hasMagicLib = Global.getSettings().getModManager().isModEnabled("MagicLib");
        if (!hasMagicLib) {
            throw new RuntimeException("Legacy of Arkgneisis requires MagicLib!"
                    + "\nGet it at http://fractalsoftworks.com/forum/index.php?topic=13718.0");
        }

        try { // Remind user to update MagicLib as this feature only exists in MagicLib 1.6.2. The try/catch can be removed later when MagicLib is expected to be updated by most users.
            MagicDeferredDHullRestore.enableForMod(LoA_Ids.MOD_ID); // Replace MOD_ID with the id of your mod
        } catch (Exception e) {
            throw new RuntimeException("Need to update MagicLib", e);
        }

        boolean hasShaderLib = Global.getSettings().getModManager().isModEnabled("shaderLib");
        if (!hasShaderLib) {
            throw new RuntimeException("Legacy of Arkgneisis requires GraphicsLib!"
                    + "\nGet it at http://fractalsoftworks.com/forum/index.php?topic=10982");
        } else {
            ShaderLib.init();
            LightData.readLightDataCSV("data/lights/al_light_data.csv");
            TextureData.readTextureDataCSV("data/lights/al_texture_data.csv");
        }

        try {
            LoA_RaidEconomy.setupBlackAndWhitelist();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onNewGame() {
        SharedData.getData().getPersonBountyEventData().addParticipatingFaction(LoA_Ids.LoA_Factions.ARS); // Posts bounties
        initAnarakis();

        SectorAPI sector = Global.getSector();

        // Sector age and size are gotten using a rule command silently inserted into new game creation
        sector.getMemoryWithoutUpdate().set(SECTOR_AGE_KEY, SECTOR_AGE);
        sector.getMemoryWithoutUpdate().set(SECTOR_SIZE_KEY, SECTOR_SIZE);


        //Change the value to false for Constellation testing

        //Anarakaad only available with Lunalib
        if(LoA_ModPlugin.isLunaLib && LunaSettings.getBoolean(LoA_Ids.MOD_ID, LoA_LunaSettings.ENABLE_ANARAKAAD).booleanValue()) {
            Global.getSector().getMemoryWithoutUpdate().set(LoA_MemFlags.ANARAKAAD_ENABLED, true);

            // Place hand-made systems into a map to pass to the constellation generator
            Map<StarSystemAPI, LoA_SystemLoc> anarakaadSystems = new HashMap<>();

            StarSystemAPI s = LoA_AnarsalnSystem.generate(sector);
            LoA_SystemLoc loc = new LoA_SystemLoc(180f, 500f); // angle, distance
            anarakaadSystems.put(s, loc);

            s = LoA_AytanseggSystem.generate(sector);
            loc = new LoA_SystemLoc(0f, 3000f);
            anarakaadSystems.put(s, loc);

            s = LoA_GatewaySystem.generate(sector);
            loc = new LoA_SystemLoc(70f, 1750f);
            anarakaadSystems.put(s, loc);

            s = LoA_ModrakkaSystem.generate(sector);
            loc = new LoA_SystemLoc(220f, 4250f);
            anarakaadSystems.put(s, loc);

            Constellation constellar = LoA_AnarakaadConstellation.generate(sector, anarakaadSystems);

            // Add the script that creates the first contact encounter
            List<String> systemIds = new ArrayList<>();
            for (StarSystemAPI system : constellar.getSystems()) systemIds.add(system.getId());
            sector.addScript(new LoA_ColonialFirstContactScript(systemIds));

            sector.getMemoryWithoutUpdate().set(LoA_Entities.ARKARAN_CONSTELLATION, constellar);
        }
    }

    //We want to do this slightly after normal new game, to be sure all systems have had time to update their tags and such
    @Override
    public void onNewGameAfterTimePass() {
        LoA_GenerateJunkTeaser_Script.spawnJunkTeasers(Global.getSector());
    }

    //To give Anargaia the correct administrator, it has to be added after economy startup, it seems
    @Override
    public void onNewGameAfterEconomyLoad() {
        LoA_People.create();
    }

    public void onGameLoad(boolean newGame) {
        SectorAPI sector = Global.getSector();

        sector.addTransientListener(new LoA_PersistentUnlocker_Listener());
        addBarEvents();

        //On game load, we also remove all orbital junk in Anargaia: kessler syndrome begone!
        StarSystemAPI anargaia = sector.getStarSystem("Anargaia");
        if (anargaia != null) {
            for (SectorEntityToken junk : anargaia.getEntitiesWithTag(Tags.ORBITAL_JUNK)) {
                junk.getContainingLocation().removeEntity(junk);
            }
        }

        //Also, add a transient script to handle our Close Air Support fighters
        sector.addTransientScript(new LoA_CloseAirSupport_Manager());

        //Anarakaad only available with Lunalib
        if(LoA_ModPlugin.isLunaLib && LunaSettings.getBoolean(LoA_Ids.MOD_ID, LoA_LunaSettings.ENABLE_ANARAKAAD).booleanValue()) {
            var hull_specs = Global.getSettings().getAllShipHullSpecs();
            for (ShipHullSpecAPI spec : hull_specs) {
                if (spec.getHullId().startsWith("loalt")) {
                    spec.getHints().add(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }

                if (spec.getHullId().equals("loa_mt_lyons_ps")) {
                    spec.getHints().add(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }
            }
        }


        //Memory set onNewGame and read after.
        if(Global.getSector().getMemoryWithoutUpdate().getBoolean(LoA_MemFlags.ANARAKAAD_ENABLED)) {
            //Unhide them from codex if loading in Anarakaad save
            var hull_specs = Global.getSettings().getAllShipHullSpecs();
            for (ShipHullSpecAPI spec : hull_specs) {
                if (spec.getHullId().startsWith("loalt")) {
                    spec.getHints().remove(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }

                if (spec.getHullId().equals("loa_mt_lyons_ps")) {
                    spec.getHints().remove(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }
            }

            // For Xeno Work Environment hullmod
            sector.addTransientScript(new LoA_ColonialXenoFleet());
            sector.addTransientListener(new LoA_ColonialXenoDerelict());

            sector.registerPlugin(new LoA_CampaignPlugin());

            Map events = LoA_ColonialDevelopmentTracker.loadColonialDevelopmentEvents();
            sector.getMemoryWithoutUpdate().set(LoA_ColonialDevelopmentTracker.EVENTS_KEY, events);
        }
        else{
            //Hide them from codex if loading not in Anarakaad save
            var hull_specs = Global.getSettings().getAllShipHullSpecs();
            for (ShipHullSpecAPI spec : hull_specs) {
                if (spec.getHullId().startsWith("loalt")) {
                    spec.getHints().add(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }

                if (spec.getHullId().equals("loa_mt_lyons_ps")) {
                    spec.getHints().add(ShipHullSpecAPI.ShipTypeHints.HIDE_IN_CODEX);
                }
            }
        }
    }

    protected void addBarEvents() {
        BarEventManager bar = BarEventManager.getInstance();
        //Leads into quest
        if (!bar.hasEventCreator(LoA_ChampionBarEventCreator.class)) {
            bar.addEventCreator(new LoA_ChampionBarEventCreator());
        }
        //Just adds outpost intel
        if (!bar.hasEventCreator(LoA_RevealMarketBarEventCreator.class)) {
            bar.addEventCreator(new LoA_RevealMarketBarEventCreator());
        }
    }

    @Override
    public PluginPick<MissileAIPlugin> pickMissileAI(MissileAPI missile, ShipAPI launchingShip) {
        switch (missile.getProjectileSpecId()) {
            case SIEGE_MISSILE:
                return new PluginPick<MissileAIPlugin>(new LoA_SiegeMissile_AI(missile, launchingShip), CampaignPlugin.PickPriority.MOD_SET);
            case ROD_MISSILE:
                return new PluginPick<MissileAIPlugin>(new LoA_RodMissile_AI_AI(missile, launchingShip), CampaignPlugin.PickPriority.MOD_SET);
            case ASTEROID_MISSILE:
                return new PluginPick<MissileAIPlugin>(new LoA_Asteroid_AI(missile), CampaignPlugin.PickPriority.MOD_SET);
            case CAN_MISSILE:
                return new PluginPick<MissileAIPlugin>(new LoA_ConeMissile_AI(missile, launchingShip), CampaignPlugin.PickPriority.MOD_SET);
            case CAN_CAN:
                return new PluginPick<MissileAIPlugin>(new LoA_CanMissile_AI_AI(missile, launchingShip), CampaignPlugin.PickPriority.MOD_SET);
            case NEEDLE_MISSILE:
                return new PluginPick<MissileAIPlugin>(new LoA_PDMissile_AI_AI(missile, launchingShip), CampaignPlugin.PickPriority.MOD_SET);
            case MOSAIC_TORPEDO:
                return new PluginPick<MissileAIPlugin>(new LoA_AOE_Torpedo_AI(missile, launchingShip), CampaignPlugin.PickPriority.MOD_SET);
            default:
                return null;
        }
    }

    //For all stuff connected to ARS
    private static void initAnarakis() {
        //Always add in our scripts
        Global.getSector().addScript(new LoA_ChampBlueprint_Script()); //probably can be added on acquiring the ship and not here
        Global.getSector().addScript(new LoA_ARS_Campaign_Relations_Script());
        Global.getSector().addScript(new LoA_Adjust_Markets_Script());

        // Is this a standard game, or Nexerelin *not* Corvus mode?
        boolean hasNexerelin = Global.getSettings().getModManager().isModEnabled("nexerelin");
        if (hasNexerelin && !SectorManager.getManager().isCorvusMode()) {
            return;
        }

        //Ok, then place our stations in vanilla star systems!
//        new al_magec().generate(Global.getSector());
//        new al_mayasura().generate(Global.getSector());
//        new al_yma().generate(Global.getSector());
        new LoA_AnarakaadFactionsRelations().generate(Global.getSector());


        //Also add in our special station generation and the Capitol
        MarketAPI Anargaia = new LoA_Anargaia().generate(Global.getSector());
        Global.getSector().addScript(new LoA_ARS_RandomMarkets_Manager(Anargaia));
        Global.getSector().addScript(new LoA_MarketReveal_Handler());
    }

    public static void setSectorAge(StarAge sectorAge) {
        SECTOR_AGE = sectorAge;
    }

    public static void setSectorSize(String sectorSize) {
        SECTOR_SIZE = sectorSize;
    }

}