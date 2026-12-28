package loa.utils;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import org.apache.log4j.Logger;

import java.util.Set;

public class LoA_Utils {
    private static final Logger log = Logger.getLogger(LoA_Utils.class);



    //Adds "Incompatible with hullmod_name." at point of call for list of BLOCKED_HULLMODS
    //To be used with addPostDescriptionSection() in hullmod calls
    //todo refactor to use strings from strings.json for possible ease of localisation
    public static void AddIncompatibleHullmodsDesc(TooltipMakerAPI tooltip, Set<String> BLOCKED_HULLMODS){

        if(tooltip == null || BLOCKED_HULLMODS.isEmpty()){
            log.info("Failed to create 'Incompatible with' list in description");
            return;
        }

        for(String blocked_hmod : BLOCKED_HULLMODS) {
            HullModSpecAPI blocked = Global.getSettings().getHullModSpec(blocked_hmod);
            if(blocked != null) {
                LabelAPI label2 = tooltip.addPara("Incompatible with "+ blocked.getDisplayName() + ".", 5);
                label2.setHighlight("Incompatible", blocked.getDisplayName());
                label2.setHighlightColors(Misc.getNegativeHighlightColor(), Misc.getHighlightColor());
            }
        }
    }
}
