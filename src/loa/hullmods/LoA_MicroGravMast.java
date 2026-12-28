package loa.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import java.util.HashSet;
import java.util.Set;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import loa.utils.LoA_Utils;
import org.magiclib.util.MagicIncompatibleHullmods;

public class LoA_MicroGravMast extends BaseHullMod {

    public static final float RANGE_BONUS = 40f;
    public static final float TURRET_SPEED_BONUS = 50f;
    public static float PD_MINUS = 20f;

    private static final Set<String> BLOCKED_HULLMODS = new HashSet<>();
    static { //These hullmods will automatically be blocked from being added
        BLOCKED_HULLMODS.add(HullMods.DEDICATED_TARGETING_CORE);
        BLOCKED_HULLMODS.add(HullMods.INTEGRATED_TARGETING_UNIT);
        BLOCKED_HULLMODS.add(HullMods.ADVANCED_TARGETING_CORE);
        BLOCKED_HULLMODS.add(HullMods.TURRETGYROS);
    }

    @Override
    public void init(HullModSpecAPI spec) {
        super.init(spec);

        for(String blocked_hmod : BLOCKED_HULLMODS) {
            HullModSpecAPI blocked = Global.getSettings().getHullModSpec(blocked_hmod);
            if(blocked != null) {
                MagicIncompatibleHullmods.addIncompatibility(spec.getId(), blocked.getId(), "Incompatible with " + blocked.getDisplayName());
                MagicIncompatibleHullmods.addIncompatibility(blocked.getId(), spec.getId(), "Incompatible with " + spec.getDisplayName());
            }
        }
    }

    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) return "" + (int) RANGE_BONUS + "%";
        if (index == 1) return "Half";
        return null;
    }

    @Override
    public void addPostDescriptionSection(TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec) {
        super.addPostDescriptionSection(tooltip, hullSize, ship, width, isForModSpec);

        //tooltip.addSpacer(10);
        LoA_Utils.AddIncompatibleHullmodsDesc(tooltip, BLOCKED_HULLMODS);
    }

    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getBallisticWeaponRangeBonus().modifyPercent(id, RANGE_BONUS);
        stats.getEnergyWeaponRangeBonus().modifyPercent(id, RANGE_BONUS);
        stats.getWeaponTurnRateBonus().modifyPercent(id, -TURRET_SPEED_BONUS);
        stats.getBeamWeaponTurnRateBonus().modifyPercent(id, -TURRET_SPEED_BONUS);
        stats.getNonBeamPDWeaponRangeBonus().modifyPercent(id, -PD_MINUS);
        stats.getBeamPDWeaponRangeBonus().modifyPercent(id, -PD_MINUS);
    }

}
