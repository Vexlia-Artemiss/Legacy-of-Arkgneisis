package loa.hullmods;

import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.BaseHullMod;

//todo Can be removed in favor of Patchlib powered magiclib feature - see LoA_SpatialLensing for example of use
public class LoA_ErrorMod extends BaseHullMod {
    
    @Override
    public String getDescriptionParam(int index, ShipAPI.HullSize hullSize) {
        if (index == 0) return "WARNING";
        
        return null;
    }
}
