package data.scripts.campaign.colonial;

import data.scripts.campaign.colonial.corporate.*;
import data.scripts.campaign.colonial.military.*;
import data.scripts.campaign.colonial.pirate.*;
import data.scripts.campaign.colonial.commercial.LoA_MeatballGrowth;
import data.scripts.campaign.colonial.commercial.LoA_ColonialMeatballSettlement;
import data.scripts.campaign.colonial.commercial.LoA_IndieCivilianLearn;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.campaign.colonial.commercial.LoA_InternationalEmbassyEvent;
import data.scripts.campaign.colonial.commercial.LoA_GatewayGrowth1;
import data.scripts.campaign.colonial.commercial.LoA_GatewayGrowth2;
import data.scripts.campaign.colonial.commercial.LoA_XenoReality;
import data.scripts.campaign.rulecmd.LoA_FirstContactCMD;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialDevelopmentTracker implements EveryFrameScript {
    public static final String CSV_LOC = "data/config/loa/colonial_developments.csv";
    public static final String EVENTS_KEY = "$loa_colonialDevelopmentEvents";
    public static final String EVENTS_ENDED_KEY = "$loa_endedColonialDevelopmentEvents";

    // INCREMENT values are relative, their total value does not matter
    public static final float BASE_INCREMENT = 10f;
    public static final float BONUS_INCREMENT = 10f; // split between mil and econ
    public static final float DEV_INTERVAL = 1f; // days between increments

    // Hardcoded list of events and their scripts
    // NOTE: Changing which script an event has will break saves!
    public static LoA_ColonialDevEventScript getScriptForEvent(String id) {
        switch (id) {
            // Commercial events
            case "event_gatewayGrowth1": return new LoA_GatewayGrowth1();
            case "event_gatewayGrowth2": return new LoA_GatewayGrowth2();
            case "event_meatballSettlement": return new LoA_ColonialMeatballSettlement();
            case "event_meatballGrowth1": return new LoA_MeatballGrowth();
            case "event_xenoReality": return new LoA_XenoReality();
            case "event_internationalEmbassy": return new LoA_InternationalEmbassyEvent();
//            case "event_fallenBrothers": return new LoA_PirateRepLockCooperativeEvent();


            // Military events
            // Mid BP Package
            case "event_gatewayBattlestation": return new LoA_GatewayBattlestationEvent();
            case "event_gatewayMilitaryBase": return new LoA_GatewayMilBaseEvent();
//            // Mid Weapon BPs
            case "event_anarakaadStarFortress": return new LoA_AnarakaadStarFortressEvent();
//            // Late BP Package
            case "event_meatballStarFortress": return new LoA_MeatballStarFortressEvent();
            case "event_icattaDefenseStation": return new LoA_IcattaDefenseStationEvent();
//            // High Weapon BPs
            case "event_anarsalnStationUpgrades": return new LoA_AnarsalnStationUpgradesEvent();
            case "event_gatewayStarFortress": return new LoA_GatewayStarFortressEvent();
            case "event_colonialCorewardBase": return new LoA_ColonialCorewardBaseEvent();
            case "event_colonialStationUpgrades": return new LoA_ColonialStationUpgradesEvent();
//            // Experimental BP Package
            case "event_anarakaadMoonFortresses": return new LoA_AnarakaadMoonFortressesEvent();
            case "event_totalWar": return new LoA_TotalWarEvent();
//            case "event_reunitedBrothers": return new LoA_PirateRepLockCooperativeEvent();

            // Corporate events
            case "event_hammerClubFirstFranchise": return new LoA_HammerClubFranchise();
            case "event_skailarFirstFranchise": return new LoA_SkailarFranchise();
            case "event_corpsLearnBaseBPs": return new LoA_CorpsLearnBaseBPs();
            case "event_hammerClubFranchiseGrowth1": return new LoA_HammerClubFranchiseGrowth1();
            case "event_skailarFranchiseGrowth1": return new LoA_SkailarFranchiseGrowth1();
            case "event_skailarIcattaSettlement": return new LoA_SkailarIcattaColonyEvent();
            case "event_corporateDefenseStations": return new LoA_BuildFranchiseDefenseStationsEvent();

            // Pirate events
            case "event_pirateRepLockFav": return new LoA_PirateRepLockFavorableEvent();
            case "event_pirateBPTrade": return new LoA_PirateBPTrade();
            case "event_pirateRepLockCoop": return new LoA_PirateRepLockCooperativeEvent();
            case "event_pirateBPShare": return new LoA_PirateBPShare();
            case "event_pirateCoreBase": return new LoA_PirateCoreBaseEvent();
            case "event_pirateModrakkaBase": return new LoA_PirateModrakkaColonyEvent();

            // Other events
            case "event_indieCivilianShips": return new LoA_IndieCivilianLearn();

        }

        return null;
    }

    private float econLevel;
    private float milLevel;

    private final IntervalUtil interval;

    private int eventIterator;

    // Track several recent averages instead of only most recent one
    private final List<Float> recentAvgReps;
    private static final int AVERAGES_MAX = 5;

    public static LoA_ColonialDevelopmentTracker getInstance() {
        LoA_ColonialDevelopmentTracker tracker = (LoA_ColonialDevelopmentTracker) Global.getSector().getMemoryWithoutUpdate().get("$loa_colDevTracker");

        if (tracker == null) {
            tracker = new LoA_ColonialDevelopmentTracker();
            Global.getSector().getMemoryWithoutUpdate().set("$loa_colDevTracker", tracker);
        }

        return tracker;
    }

    public LoA_ColonialDevelopmentTracker() {
        econLevel = 0;
        milLevel = 0;
        interval = new IntervalUtil(DEV_INTERVAL * 0.9f, DEV_INTERVAL * 1.1f);

        eventIterator = 0;

        recentAvgReps = new ArrayList<>();
    }

    @Override
    public void advance(float amount) {
        if (Global.getSector().isPaused()) return;
        if (Global.getSector().isInNewGameAdvance()) return;

        float days = Misc.getDays(amount);

        interval.advance(days);
        if (interval.intervalElapsed()) {
            // Flat increase
            milLevel += BASE_INCREMENT;
            econLevel += BASE_INCREMENT;

            // Bonus increase
            sampleDiploRelations();
            float rollingAvgRep = getRollingAverageRep();

            float power = Math.min(0, Math.abs(rollingAvgRep * 2f) - 1f);
            float mult = (float) Math.pow(2f, power);

            // Mil slant if rep avg is negative
            if (rollingAvgRep < 0) {
                milLevel += BONUS_INCREMENT * mult;
                econLevel += BONUS_INCREMENT * (1f - mult);
            } else {
                econLevel += BONUS_INCREMENT * mult;
                milLevel += BONUS_INCREMENT * (1f - mult);
            }
        }

        // Check one event per frame
        // Instead of checking all once an interval
        triggerEvent();
        eventIterator++;
    }

    private void sampleDiploRelations() {
        // Pre-gather total markets size for all factions
        // Used to weight the rep value of each faction
        Map<String, Integer> marketWeights = new HashMap<>();
        for (MarketAPI m : Global.getSector().getEconomy().getMarketsCopy()) {
            Integer weight = marketWeights.get(m.getFactionId());
            if (weight == null) weight = 0;

            marketWeights.put(m.getFactionId(), weight + m.getSize());
        }

        // Calculate average rep for all factions
        float accumulator = 0f;
        float count = 0;
        for (FactionAPI faction : Global.getSector().getAllFactions()) {
            // Ignore Colonial faction relations
            switch (faction.getId()) {
                case LoA_Factions.COLONY:
                case LoA_Factions.PIRATES:
                case LoA_Factions.SKAILAR:
                case LoA_Factions.HAMMER: continue;
            }
            if (!faction.isShowInIntelTab()) continue;
            if (!marketWeights.containsKey(faction.getId())) continue;

            float rep = faction.getRelationship(LoA_Factions.COLONY);
            float weight = marketWeights.get(faction.getId());

            accumulator += rep * weight;
            count += weight;
        }

        float average = accumulator / count;

        // Roll the averages
        recentAvgReps.add(0, average);
        if (recentAvgReps.size() > AVERAGES_MAX) recentAvgReps.remove(AVERAGES_MAX);
    }

    private float getRollingAverageRep() {
        if (recentAvgReps.isEmpty()) return 0;

        float accumulator = 0;
        for (Float avg : recentAvgReps) {
            accumulator += avg;
        }

        return accumulator / recentAvgReps.size();
    }

    private void triggerEvent() {
        List<String> endedEvents = (List) Global.getSector().getMemoryWithoutUpdate().get(EVENTS_ENDED_KEY);
        if (endedEvents == null) {
            endedEvents = new ArrayList<>();
            Global.getSector().getMemoryWithoutUpdate().set(EVENTS_ENDED_KEY, endedEvents);
        }


        Map<String, LoA_ColonialDevelopmentEvent> events = (Map) Global.getSector().getMemoryWithoutUpdate().get(EVENTS_KEY);

        if (eventIterator >= events.size()) eventIterator = 0;

        Object o = events.values().toArray()[eventIterator];
        LoA_ColonialDevelopmentEvent event = (LoA_ColonialDevelopmentEvent) o;

        if (!event.isReady(getDevDays(milLevel), getDevDays(econLevel))) return;

        LoA_ColonialDevEventScript script = event.getScript();
        if (script == null) return;
        if (!script.isReady()) return;

        script.startEvent();

        if (script.isDone()) {
            endedEvents.add(event.getId());
            events.remove(event.getId());
        }
    }

    public float getEconomicDevelopment() {
        return econLevel;
    }

    public void modifyEconomicDevelopment(float amount) {
        econLevel += amount;
    }

    public float getMilitaryDevelopment() {
        return milLevel;
    }

    public void modifyMilitaryDevelopment(float amount) {
        milLevel += amount;
    }

    public static float getDevDays(float amount) {
        return amount * DEV_INTERVAL / (BASE_INCREMENT + BONUS_INCREMENT / 2f);
    }

    public static float getDevAmount(float days) {
        return days * (BASE_INCREMENT + BONUS_INCREMENT / 2f) / DEV_INTERVAL;
    }

    public float getMult() {
        return getMult(getRollingAverageRep());
    }

    public static float getMult(float avg) {
        float power = Math.min(0, Math.abs(avg * 2f) - 1f);
        return (float) Math.pow(2f, power);
    }

    public float getDevAmountMil(float days) {
        // Mil slant if rep avg is negative
        float mult = getMult();
        if (getRollingAverageRep() < 0) {
            return days * (BASE_INCREMENT + BONUS_INCREMENT * mult) / DEV_INTERVAL;
        } else {
            return days * (BASE_INCREMENT + BONUS_INCREMENT * (1f - mult)) / DEV_INTERVAL;
        }
    }

    public float getDevAmountEcon(float days) {
        // Econ slant if rep avg is positive
        float mult = getMult();
        if (getRollingAverageRep() >= 0) {
            return days * (BASE_INCREMENT + BONUS_INCREMENT * mult) / DEV_INTERVAL;
        } else {
            return days * (BASE_INCREMENT + BONUS_INCREMENT * (1f - mult)) / DEV_INTERVAL;
        }
    }

    @Override
    public boolean isDone() { return false; }
    @Override
    public boolean runWhilePaused() { return false; }

    public static Map<String, LoA_ColonialDevelopmentEvent> loadColonialDevelopmentEvents() {
        // Get event list if exists
        Map<String, LoA_ColonialDevelopmentEvent> events = (Map) Global.getSector().getMemoryWithoutUpdate().get(EVENTS_KEY);
        if (events == null) events = new HashMap<>();

        // Get ended events list
        List<String> endedEvents = (List) Global.getSector().getMemoryWithoutUpdate().get(EVENTS_ENDED_KEY);

        JSONArray csv;
        try {
            csv = Global.getSettings().getMergedSpreadsheetDataForMod("id", CSV_LOC, LoA_FirstContactCMD.MASTER_MOD);
        } catch (IOException | JSONException ex) {
            Logger.getLogger(LoA_ColonialDevelopmentTracker.class.getName()).log(Level.SEVERE, null, ex);
            return events;
        }
        if (csv == null) {
            return events;
        }
        try {
            for (int i = 0; i < csv.length(); i++) {
                JSONObject o = csv.getJSONObject(i);
                String id = o.getString("id");

                // Skip if event has already ended
                if (endedEvents != null && endedEvents.contains(id)) continue;

                // Try to get event from list
                LoA_ColonialDevelopmentEvent event = events.containsKey(id) ? events.get(id) : null;

                double milDays = o.getDouble("milDays");
                double milVar = o.getDouble("milVariance");
                double econDays = o.getDouble("econDays");
                double econVar = o.getDouble("econVariance");
                String type = o.has("type") ? o.getString("type") : "";
                String bp = o.has("bp") ? o.getString("bp") : "";

                // If event already exists, update fields
                if (event != null) {
                    event.setMilDays((float) milDays);
                    event.setMilVariance((float) milVar);
                    event.setEconDays((float) econDays);
                    event.setEconVariance((float) econVar);
                    event.setType(type);
                    event.setBp(bp);
                } else {
                    event = new LoA_ColonialDevelopmentEvent(id,
                                (float) milDays, (float) milVar,
                                (float) econDays, (float) econVar,
                                type, bp);
                }

                events.put(id, event);
            }
        } catch (JSONException ex) {
            Logger.getLogger(LoA_ColonialDevelopmentTracker.class.getName()).log(Level.SEVERE, null, ex);
            return events;
        }
        return events;
    }

    public static float getXenoRelations() {
        return getInstance().getRollingAverageRep();
    }
}
