package data.scripts.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.CampaignEventListener.FleetDespawnReason;
import com.fs.starfarer.api.campaign.listeners.FleetEventListener;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.Pair;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Triggers;
import data.ids.LoA_MemFlags;
import data.scripts.campaign.rulecmd.LoA_FirstContactCMD;
import static data.scripts.campaign.rulecmd.LoA_FirstContactCMD.CSV_LOC;
import static data.scripts.campaign.rulecmd.LoA_FirstContactCMD.MASTER_MOD;
import data.world.anarakaad.LoA_AnarsalnSystem;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialFirstContactScript implements EveryFrameScript, FleetEventListener {
    // Encounter settings
    // Reputation result values - can range from -1 to 1
    public static final float POSITIVE_RESULT = 0.1f; // 10 rep
    public static final float NEUTRAL_RESULT = 0f;
    public static final float NEGATIVE_RESULT = -0.1f;
    public static final float HOSTILE_RESULT = -0.2f; // -20 rep

    // Max range from a star system at which encounter can trigger
    public static final float ENCOUNTER_RANGE = 5000f;
    public static final String SCOUT_ID = "loa_cfcScout";
    public static final boolean SCOUT_USE_FACTION_PREFIX = true;
    public static final String SCOUT_FLEET_NAME = "Scout";
    public static final String SCOUT_VARIANT = "loalt_oogik_r_support";

    // Where it returns to - Anarakaad, presumably
    public static final String SCOUT_DEST_SYSTEM = LoA_AnarsalnSystem.PRIMARY.name;
    public static final String SCOUT_DEST_ENTITY_ID = LoA_AnarsalnSystem.ANARAKAAD.id;

    // AI-triggered encounter settings
    public static final float NPC_TIMER_MIN = 700f;
    public static final float NPC_TIMER_MAX = 800f;
    // Cap what encounter result NPCs can get
    // Idea being the player is only one to get best result
    public static final float MAX_NPC_RESULT = NEUTRAL_RESULT;

    // Number of days before first contact news intel appears
    public static final float NEWS_DELAY_MIN = 1f;
    public static final float NEWS_DELAY_MAX = 2f;

    // Scout commander settings
    public static final String COM_FIRST_NAME = "fire";
    public static final String COM_LAST_NAME = "eye";
    public static final Gender COM_GENDER = Gender.ANY;
    public static final PersonImportance COM_IMPORTANCE = PersonImportance.MEDIUM;
    public static final String COM_RANK = Ranks.SPACE_CAPTAIN;
    public static final String COM_POST = Ranks.POST_FLEET_COMMANDER;
    public static final String COM_PERSONALITY = Personalities.CAUTIOUS;
    public static final String COM_PORTRAIT_CAT = "characters";
    public static final String COM_PORTRAIT = "ga_officer";
    public static final List<String> COM_SKILLS = new ArrayList<>();
    static {
        COM_SKILLS.add(Skills.ENERGY_WEAPON_MASTERY);
        COM_SKILLS.add(Skills.POINT_DEFENSE);
    }

    // If scout fleet gets destroyed by an NPC fleet,
    // and player chose neutral/positive result,
    // scout commander still spawns as a contact after a delay
    public static final float COM_DELAY_MIN = 25f;
    public static final float COM_DELAY_MAX = 40f;

    private boolean encounterBegun;
    private final List<String> starSystems;
    private final IntervalUtil interval;
    private float daysRemaining;

    public LoA_ColonialFirstContactScript(List<String> starSystems) {
        this.encounterBegun = false;
        this.starSystems = starSystems;
        this.interval = new IntervalUtil(0.2f, 0.4f);
        daysRemaining = NPC_TIMER_MIN + new Random().nextFloat() * (NPC_TIMER_MAX - NPC_TIMER_MIN);
    }

    @Override
    public void reportFleetDespawnedToListener(CampaignFleetAPI fleet,
                FleetDespawnReason reason, Object param) {
        Float result = LoA_FirstContactCMD.getDiplomacyResult();
        if (result == null) return; // Diplomacy has not been finished

        // Add bar event to meet scout commander on Anarakaad
        if (result >= 0) {
            if (reason == FleetDespawnReason.REACHED_DESTINATION) {
                SectorEntityToken colony = Global.getSector()
                            .getStarSystem(SCOUT_DEST_SYSTEM)
                            .getEntityById(SCOUT_DEST_ENTITY_ID);

                colony.getMemoryWithoutUpdate().set(LoA_MemFlags.CFC_CAN_MEET_SCOUT_COM, true);
            } else {
                // If scout fleet is destroyed, add after a delay
                Global.getSector().addScript(new LoA_DelayedScoutComContact());
            }
        }

        // Add first contact news intel after a delay
        float delay = NEWS_DELAY_MIN + new Random().nextFloat() * (NEWS_DELAY_MAX - NEWS_DELAY_MIN);
        Global.getSector().addScript(new LoA_FirstContactNewsDelayer(delay));

    }

    @Override
    public void reportBattleOccurred(CampaignFleetAPI fleet,
                CampaignFleetAPI primaryWinner, BattleAPI battle) {
        if (!battle.isPlayerInvolved()) return;
        if (battle.onPlayerSide(fleet)) return;

        MemoryAPI memory = fleet.getMemory();

        // Scripted kill effect is handled in rules
        if (!memory.getBoolean(LoA_MemFlags.CFC_POWERED_UP)) return;

        LoA_FirstContactPlugin.attackedScoutResult(fleet);
    }

    @Override
    public boolean isDone() {
        return encounterBegun;
    }

    @Override
    public void advance(float amount) {
        if (encounterBegun) return;

        float days = Misc.getDays(amount);

        daysRemaining -= days; // Days until a faction triggers the encounter

        interval.advance(days);
        if (!interval.intervalElapsed()) return;

        CampaignFleetAPI player = Global.getSector().getPlayerFleet();
        if (inEncounterRange(player)) {
            // Create scout fleet
            CampaignFleetAPI fleet = Global.getFactory()
                        .createEmptyFleet(LoA_Factions.COLONY, SCOUT_FLEET_NAME, true);

            fleet.setId(SCOUT_ID);

            fleet.setNoFactionInName(SCOUT_USE_FACTION_PREFIX);

            FleetMemberAPI scout = fleet.getFleetData().addFleetMember(SCOUT_VARIANT);
            scout.getRepairTracker().setCR(0.7f);

            fleet.addEventListener(this);

            // Get the officer who will be offered as a contact later
            fleet.setCommander(getScoutCommander());
            scout.setCaptain(getScoutCommander());
            scout.setFlagship(true);

            // Scout fleet must be on-map to avoid null pointers
            player.getContainingLocation().addEntity(fleet);
            fleet.setLocation(player.getLocation().x, player.getLocation().y);

            fleet.advance(0.1f);

            Misc.addDefeatTrigger(fleet, LoA_Triggers.DEFEAT_TRIGGER);

            // Begin the encounter - handled in rules.csv
            // and LoA_FirstContactCMD.java
            fleet.getMemoryWithoutUpdate().set(LoA_MemFlags.CFC_SCOUT, true);
            encounterBegun = Global.getSector().getCampaignUI().showInteractionDialog(fleet);

            // If failed, remove the scout
            if (!encounterBegun) {
                fleet.getContainingLocation().removeEntity(fleet);
                fleet.setContainingLocation(null);
                fleet.removeEventListener(this);

                return;
            }

            fleet.setTransponderOn(true);

            // Spawn everything
            LoA_AnarakaadGen.generate();

            Global.getSector().getMemoryWithoutUpdate().set(LoA_MemFlags.CFC_ENC_FACTION, Factions.PLAYER);

            Global.getSector().getFaction(LoA_Factions.COLONY).setShowInIntelTab(true);
            Global.getSector().getFaction(LoA_Factions.HAMMER).setShowInIntelTab(true);
            Global.getSector().getFaction(LoA_Factions.SKAILAR).setShowInIntelTab(true);
            Global.getSector().getFaction(LoA_Factions.PIRATES).setShowInIntelTab(true);

            // Send scout to Anarakaad
            SectorEntityToken colony = Global.getSector()
                        .getStarSystem(SCOUT_DEST_SYSTEM)
                        .getEntityById(SCOUT_DEST_ENTITY_ID);

            fleet.addAssignment(FleetAssignment.GO_TO_LOCATION_AND_DESPAWN,
                        colony, Short.MAX_VALUE);

        }
        // Player was too slow, a faction triggered the encounter
        else if (daysRemaining <= 0) {
            encounterBegun = true;

            // Spawn everything
            LoA_AnarakaadGen.generate();

            Pair<String, Double> faction = pickEncounterFaction(new Random().nextLong());

            if (faction == null) faction = new Pair<>(Factions.INDEPENDENT, new Double(NEGATIVE_RESULT));

            Global.getSector().getMemoryWithoutUpdate().set(LoA_MemFlags.CFC_ENC_FACTION, faction.one);
            Global.getSector().getMemoryWithoutUpdate().set(LoA_MemFlags.CFC_DIPLOMACY_RESULT, faction.two);

            // Add first contact news intel immediately
            Global.getSector().getIntelManager().queueIntel(new LoA_FirstContactNewsIntel());

//            LoA_FirstContactCMD.initAnarakaadRelations(faction.two.floatValue());

        }
    }

    @Override
    public boolean runWhilePaused() {
        return false;
    }

    public static final float EXCLUSION_RANGE = 20000f;
    private boolean inEncounterRange(CampaignFleetAPI player) {
        for (String name : starSystems) {
            StarSystemAPI system = Global.getSector().getStarSystem(name);

            if (system == null) continue;

            float dist = Misc.getDistance(system.getLocation(),
                        player.getLocationInHyperspace());

            if (dist > EXCLUSION_RANGE) return false; // Fail-fast
            if (dist < ENCOUNTER_RANGE) return true;
        }

        return false;
    }



    public static final String COMMANDER_ID = "loa_cfcScoutCom";
    public static PersonAPI getScoutCommander() {
        PersonAPI com = Global.getSector().getImportantPeople()
                    .getPerson(COMMANDER_ID);

        if (com == null) {
            com = Global.getFactory().createPerson();
            com.setId(COMMANDER_ID);
            com.setFaction(LoA_Factions.COLONY);
            com.setName(new FullName(COM_FIRST_NAME, COM_LAST_NAME, COM_GENDER));

            com.setImportance(COM_IMPORTANCE);
			com.addTag(Tags.CONTACT_MILITARY);

            com.setPostId(COM_POST);
            com.setRankId(COM_RANK);

            com.setPersonality(COM_PERSONALITY);

            com.setPortraitSprite(Global.getSettings()
                        .getSpriteName(COM_PORTRAIT_CAT, COM_PORTRAIT));

            for (String skill : COM_SKILLS) {
                com.getStats().setSkillLevel(skill, 1);
            }

            Global.getSector().getImportantPeople().addPerson(com);
        }

        return com;
    }

    private Pair<String, Double> pickEncounterFaction(long seed) {
        Map<String, Double> kickoffFaction = new HashMap<>();

        // Load master results
        // This prevents other mods from overwriting LoA's settings
        JSONArray csv;
        try {
            csv = Global.getSettings().loadCSV(CSV_LOC, MASTER_MOD);
        } catch (IOException | JSONException ex) {
            Logger.getLogger(LoA_ColonialFirstContactScript.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }

        if (csv == null) return null;

        try {
            for (int i = 0; i < csv.length(); i++) {
                JSONObject o = csv.getJSONObject(i);

                // Some factions have rep mods but won't kick off the encounter
                double result;
                try {
                    result = o.getDouble("cfcResult");
                } catch (JSONException ex) {
                    continue;
                }
                if (result > MAX_NPC_RESULT) result = MAX_NPC_RESULT;
                result /= 100f;

                String id = o.getString("faction");

                kickoffFaction.put(id, result);
            }
        } catch (JSONException ex) {
            Logger.getLogger(LoA_ColonialFirstContactScript.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }


        // Load any results set by other mods
        try {
            csv = Global.getSettings().getMergedSpreadsheetDataForMod("faction", CSV_LOC, MASTER_MOD);
        } catch (IOException | JSONException ex) {
            Logger.getLogger(LoA_ColonialFirstContactScript.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }

        if (csv != null) {
            try {
                for (int i = 0; i < csv.length(); i++) {
                    JSONObject o = csv.getJSONObject(i);

                    String id = o.getString("faction");

                    // Don't add any already set by LoA
                    if (kickoffFaction.containsKey(id)) continue;

                    // Some factions have rep mods but won't kick off the encounter
                    double result;
                    try {
                        result = o.getDouble("cfcResult");
                    } catch (JSONException ex) {
                        continue;
                    }
                    if (result > MAX_NPC_RESULT) result = MAX_NPC_RESULT;
                    result /= 100f;

                    kickoffFaction.put(id, result);
                }
            } catch (JSONException ex) {
                Logger.getLogger(LoA_ColonialFirstContactScript.class.getName()).log(Level.SEVERE, null, ex);
                return null;
            }
        }

        // Simple picker
        int random = new Random(seed).nextInt(kickoffFaction.size());
        String faction = (String) kickoffFaction.keySet().toArray()[random];

        return new Pair(faction, kickoffFaction.get(faction));
    }
}
