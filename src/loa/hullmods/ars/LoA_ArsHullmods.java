package loa.hullmods.ars;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import loa.ids.LoA_Ids;

import java.awt.*;

//Master class to set up unique unified qualities for ARS modular hullmods
public class LoA_ArsHullmods extends BaseHullMod implements HullModEffect {

    @Override
    public boolean isApplicableToShip(ShipAPI ship) {
        // Allows any ship with a loa_mt_ hull id...
        // and no export or pirate marks
        if(ship.getHullSpec().getHullId().startsWith("loa_mt_")
                && !ship.getHullSpec().getHullId().endsWith("_g")
                && !ship.getHullSpec().getHullId().endsWith("_p")) {
            return true;
        }
        return false;
    }

    @Override
    public String getUnapplicableReason(ShipAPI ship) {
        if(!ship.getHullSpec().getHullId().startsWith("loa_mt_")) {
            return "Only compatible with Exodus Initiative hulls.";
        }
        return "";
    }

    @Override
    public Color getBorderColor() {
        return Global.getSettings().getFactionSpec(LoA_Ids.LoA_Factions.ARS).getBaseUIColor();
    }

    @Override
    public void addPostDescriptionSection(TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec) {
        super.addPostDescriptionSection(tooltip, hullSize, ship, width, isForModSpec);

        tooltip.addPara("Can only be installed on %s hulls.", 10, LoA_Ids.ARS_COLOR, "Exodus Initiative");
    }

    @Override
    public Color getNameColor() {
        return null;
    }

}
