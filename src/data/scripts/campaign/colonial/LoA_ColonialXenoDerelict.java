package data.scripts.campaign.colonial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;
import com.fs.starfarer.api.util.Misc;
import static data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Hullmods;
import data.ids.LoA_Ids.LoA_Tags;
import java.util.HashSet;
import java.util.Set;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialXenoDerelict extends BaseCampaignEventListener {

    public LoA_ColonialXenoDerelict() {
        super(false);
    }

    @Override
    public void reportBattleOccurred(CampaignFleetAPI primaryWinner, BattleAPI battle) {


        // Find losses from Colonial fleets
        Set<FleetMemberAPI> losses = new HashSet<>();

		for (CampaignFleetAPI fleet : battle.getSnapshotSideOne()) {
            if (fleet.isPlayerFleet()) continue;
            if (!LoA_Factions.ARKARANS.contains(fleet.getFaction().getId())) continue;

			for (FleetMemberAPI loss : Misc.getSnapshotMembersLost(fleet)) {
				if (!loss.getVariant().hasTag(Tags.SHIP_RECOVERABLE)) { // was not recoverable by player
					if (!loss.isStation() && !fleet.getMemoryWithoutUpdate().getBoolean(MemFlags.MEMORY_KEY_NO_SHIP_RECOVERY)) {
						losses.add(loss);
					}
				}
			}
		}

		for (CampaignFleetAPI fleet : battle.getSnapshotSideTwo()) {
            if (fleet.isPlayerFleet()) continue;
            if (!LoA_Factions.ARKARANS.contains(fleet.getFaction().getId())) continue;

			for (FleetMemberAPI loss : Misc.getSnapshotMembersLost(fleet)) {
				if (!loss.getVariant().hasTag(Tags.SHIP_RECOVERABLE)) { // was not recoverable by player
					if (!loss.isStation() && !fleet.getMemoryWithoutUpdate().getBoolean(MemFlags.MEMORY_KEY_NO_SHIP_RECOVERY)) {
						losses.add(loss);
					}
				}
			}
		}


        // Find unmarked battle derelicts in battle's location
        LocationAPI loc = primaryWinner.getContainingLocation();

        if (loc == null) return;

        for (SectorEntityToken t : loc.getAllEntities()) {
            if (t instanceof CustomCampaignEntityAPI) {
                CustomCampaignEntityAPI entity = (CustomCampaignEntityAPI) t;

                if (!entity.hasTag(Tags.EXPIRES)) continue;
                if (entity.hasTag(LoA_Tags.XENO_MARKED)) continue;

                entity.addTag(LoA_Tags.XENO_MARKED);

                if (!(entity.getCustomPlugin() instanceof DerelictShipEntityPlugin)) continue;

                DerelictShipEntityPlugin plugin = (DerelictShipEntityPlugin) entity.getCustomPlugin();

                ShipRecoverySpecial.PerShipData shipData = plugin.getData().ship;

                // Instantiate variant
                ShipVariantAPI variant = shipData.variant;
                if (variant == null && shipData.variantId != null) {
                    variant = Global.getSettings().getVariant(shipData.variantId);
                }
                if (variant == null) continue;

                // Compare losses with derelicts
                FleetMemberAPI match = null;
                for (FleetMemberAPI loss : losses) {
                    String id = loss.getVariant().getHullVariantId();
                    if (!loss.getVariant().isStockVariant()) id = loss.getVariant().getOriginalVariant();
                    if (id == null) continue;

                    if (id.equals(shipData.variantId)) {
                        match = loss;
                        break;
                    }

                }

                // Add Xeno Work Environment hullmod
                if (match != null) {
                    losses.remove(match);
                    DModManager.setDHull(variant);
                    variant.addPermaMod(LoA_Hullmods.XENO_ENVIROMENT, false);
                    shipData.variant = variant;
                }
            }
        }
    }

}
