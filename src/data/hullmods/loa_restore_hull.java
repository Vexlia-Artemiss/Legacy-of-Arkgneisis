package data.hullmods;


import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;

import java.util.Collection;

//@author Vexlia - based on Mayasure system changer
//Hullmod to "restore" ship when it has no dmods
//Created to fix 0.98.5 changes to dmods which essentially removed restore functionality
public class loa_restore_hull extends BaseHullMod {

    //Aaaaaaalex, why ship updates while you planning on removing dmods?? :persea_real~1:
    @Override
    public void applyEffectsBeforeShipCreation(ShipAPI.HullSize hullSize, MutableShipStatsAPI stats, String id) {
        super.applyEffectsBeforeShipCreation(hullSize, stats, id);
        /*
        boolean no_dmods = true;

        if (stats.getVariant() != null) {
            Collection<String> allHullmods = stats.getVariant().getHullMods();

            for(String hullmod : allHullmods){
                if(Global.getSettings().getHullModSpec(hullmod).hasTag(Tags.HULLMOD_DMOD)){
                    no_dmods = false;
                }
            }

            if(no_dmods){
                handleBaseHullSwapping(stats);

                if (stats.getVariant().getHullMods().contains(spec.getId())) {
                    stats.getVariant().getHullMods().remove(spec.getId());
                    Global.getLogger(this.getClass()).info("Removed vanilla Automated hullmod from Threat ship in afterShipCreation: " + stats.getVariant().getHullSpec().getHullName());
                }
                if (stats.getVariant().getPermaMods() != null && stats.getVariant().getPermaMods().contains(spec.getId())) {
                    stats.getVariant().getPermaMods().remove(spec.getId());
                    Global.getLogger(this.getClass()).info("Removed built-in vanilla Automated hullmod from Threat ship in afterShipCreation: " + stats.getVariant().getHullSpec().getHullName());
                }

                Global.getLogger(this.getClass()).info("\"Restored\"" + stats.getVariant().getHullSpec().getHullName() + " and removed itself");
            }
        }

         */
    }



    @Override
    public void applyEffectsAfterShipCreation2ndPass(ShipAPI ship, String id) {
        super.applyEffectsAfterShipCreation2ndPass(ship, id);

        /*
        boolean no_dmods = true;
        MutableShipStatsAPI stats = ship.getMutableStats();
        if (stats.getVariant() != null) {
            Collection<String> allHullmods = stats.getVariant().getHullMods();

            for(String hullmod : allHullmods){
                if(Global.getSettings().getHullModSpec(hullmod).hasTag(Tags.HULLMOD_DMOD)){
                    no_dmods = false;
                }
            }

            if(no_dmods){
                handleBaseHullSwapping(stats);

                if (stats.getVariant().getHullMods().contains(spec.getId())) {
                    stats.getVariant().getHullMods().remove(spec.getId());
                    Global.getLogger(this.getClass()).info("Removed vanilla Automated hullmod from Threat ship in afterShipCreation: " + stats.getVariant().getHullSpec().getHullName());
                }
                if (stats.getVariant().getPermaMods() != null && stats.getVariant().getPermaMods().contains(spec.getId())) {
                    stats.getVariant().getPermaMods().remove(spec.getId());
                    Global.getLogger(this.getClass()).info("Removed built-in vanilla Automated hullmod from Threat ship in afterShipCreation: " + stats.getVariant().getHullSpec().getHullName());
                }

                Global.getLogger(this.getClass()).info("\"Restored\"" + stats.getVariant().getHullSpec().getHullName() + " and removed itself");
            }
        }

         */
    }

    @Override
    public void advanceInCampaign(FleetMemberAPI member, float amount) {
        super.advanceInCampaign(member, amount);

        boolean no_dmods = true;
        MutableShipStatsAPI stats = member.getStats();
        if (stats.getVariant() != null) {
            Collection<String> allHullmods = stats.getVariant().getHullMods();

            for(String hullmod : allHullmods){
                if(Global.getSettings().getHullModSpec(hullmod).hasTag(Tags.HULLMOD_DMOD)){
                    no_dmods = false;
                }
            }

            if(no_dmods){
                handleBaseHullSwapping(member);

                if (stats.getVariant().getHullMods().contains(spec.getId())) {
                    stats.getVariant().getHullMods().remove(spec.getId());
                    //Global.getLogger(this.getClass()).info("Removed vanilla Automated hullmod from Threat ship in afterShipCreation: " + stats.getVariant().getHullSpec().getHullName());
                }
                if (stats.getVariant().getPermaMods() != null && stats.getVariant().getPermaMods().contains(spec.getId())) {
                    stats.getVariant().getPermaMods().remove(spec.getId());
                    //Global.getLogger(this.getClass()).info("Removed built-in vanilla Automated hullmod from Threat ship in afterShipCreation: " + stats.getVariant().getHullSpec().getHullName());
                }

                Global.getLogger(this.getClass()).info("\"Restored\"" + stats.getVariant().getHullSpec().getHullName() + " and removed itself");
            }
        }
    }

    /**
     * Handle system swapping logic
     */
    private void handleBaseHullSwapping(FleetMemberAPI stats) {
        // Only proceed if we have a valid ship entity
//        if (stats.getEntity() == null || !(stats.getEntity() instanceof ShipAPI)) {
//            return;
//        }

        //ShipAPI ship = (ShipAPI) stats.getEntity();
        FleetMemberAPI ship = stats;
        if (ship.getHullSpec() == null) {
            return;
        }

        // Determine which hull to switch to
        String currentHullId = ship.getHullSpec().getHullId();
        String baseHullId = ship.getHullSpec().getBaseHullId();

        if (baseHullId == null) {
            Global.getLogger(this.getClass()).warn("BaseHull ID not found in system configurations: " + currentHullId);
            return;
        }

        // Perform the system switch
        performBaseHullSwitch(ship, baseHullId);
    }

    /**
     * Perform the actual Basehull switch
     */
    private void performBaseHullSwitch(FleetMemberAPI ship, String baseHullId) {
        try {
            // Get the hull spec to switch to
            ShipHullSpecAPI newHullSpec = Global.getSettings().getHullSpec(baseHullId);

            if (newHullSpec == null) {
                Global.getLogger(this.getClass()).error("Hull spec not found: " + baseHullId);
                return;
            }

            // Set the hull spec of the ship's variant to the new one
            ship.getVariant().setHullSpecAPI(newHullSpec);
            // Set the hull spec of the mutable ship stats to the new one
            ship.getStats().getVariant().setHullSpecAPI(newHullSpec);

        } catch (Exception e) {
            Global.getLogger(this.getClass()).error("Error switching system to " + baseHullId, e);
        }
    }
}
