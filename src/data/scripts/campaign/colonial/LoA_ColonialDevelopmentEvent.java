package data.scripts.campaign.colonial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import data.scripts.campaign.colonial.defaultEventScripts.LoA_CEAddModSpec;
import data.scripts.campaign.colonial.defaultEventScripts.LoA_CEAddWeaponBP;
import data.scripts.campaign.colonial.defaultEventScripts.LoA_CEAddShipBP;
import data.scripts.campaign.colonial.defaultEventScripts.LoA_CEAddFighterBP;
import java.util.Random;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialDevelopmentEvent {
    public enum EventType {
        SHIP, // ship blueprint
        WEAPON, // weapon blueprint
        HULLMOD, // modspec
        FIGHTER, // fighter blueprint
        EVENT // generic
    }

    private final String id;
    private float milDays;
    private float milVar;
    private float econDays;
    private float econVar;
    private EventType type;
    private String bp;
    private LoA_ColonialDevEventScript script;

    public LoA_ColonialDevelopmentEvent(String id, float milDays, float milVar,
                float econDays, float econVar, String type, String bp) {
        this.id = id;
        this.milDays = milDays;
        this.milVar = milVar;
        this.econDays = econDays;
        this.econVar = econVar;
        this.type = convertType(type);
        this.bp = bp;
        script = null;
    }

    private EventType convertType(String type) {
        switch (type) {
            case "SHIP": return EventType.SHIP;
            case "WEAPON": return EventType.WEAPON;
            case "HULLMOD": return EventType.HULLMOD;
            case "FIGHTER": return EventType.FIGHTER;
            default: return EventType.EVENT;
        }
    }

    public String getId() {
        return id;
    }

    public boolean isReady(float milLevelDays, float econLevelDays) {
        if (milLevelDays < getMilDays()) return false;
        if (econLevelDays < getEconDays()) return false;

        if (getScript() == null) return false;

        return getScript().isReady();
    }

    /**
     * Variance is calculated using only the input variables to
     * ensure consistent randomization.
     * @param days
     * @param var
     * @return a value between -var and var
     */
    private float getVarianceDays(float days, float var) {
        // Shift everything into positive range
        float variance = var * 2;
        // Get RNG seed
        long seed = (long) (days + var);
        seed += Global.getSector().getMemoryWithoutUpdate().getLong(MemFlags.SALVAGE_SEED);
        // Apply randomization
        variance *= new Random(seed).nextFloat();
        // Shift everything back to around 0
        variance -= var;

        return variance;
    }

    public float getMilDays() {
        return milDays + getVarianceDays(milDays, milVar);
    }

    public void setMilDays(float milDays) {
        this.milDays = milDays;
    }

    public float getMilVariance() {
        return milVar;
    }

    public void setMilVariance(float milVar) {
        this.milVar = milVar;
    }

    public float getEconDays() {
        return econDays + getVarianceDays(econDays, econVar);
    }

    public void setEconDays(float econDays) {
        this.econDays = econDays;
    }

    public float getEconVariance() {
        return econVar;
    }

    public void setEconVariance(float econVar) {
        this.econVar = econVar;
    }

    public EventType getType() {
        return type;
    }

    public void setType(String type) {
        this.type = convertType(type);
    }

    public void setType(EventType type) {
        this.type = type;
    }

    public String getBp() {
        return bp;
    }

    public void setBp(String bp) {
        this.bp = bp;
    }

    public LoA_ColonialDevEventScript getScript() {
        if (script != null) return script;

        script = LoA_ColonialDevelopmentTracker.getScriptForEvent(id);

        if (script == null && !bp.isEmpty()) {
            switch (type) {
                case SHIP: script = new LoA_CEAddShipBP(bp); break;
                case FIGHTER: script = new LoA_CEAddFighterBP(bp); break;
                case WEAPON: script = new LoA_CEAddWeaponBP(bp); break;
                case HULLMOD: script = new LoA_CEAddModSpec(bp); break;
            }
        }

        return script;
    }
}
