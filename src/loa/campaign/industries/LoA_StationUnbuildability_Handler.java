package loa.campaign.industries;

import com.fs.starfarer.api.impl.campaign.econ.impl.OrbitalStation;


/**
 * Prevents this orbital station industry from being built normally by the player
 */
//Used to override default station availability
public class LoA_StationUnbuildability_Handler extends OrbitalStation {

    @Override
    public boolean isAvailableToBuild() {
        return false;
    }

    @Override
    public String getUnavailableReason() {
        return "Station type unavailable.";
    }

    @Override
    public boolean showWhenUnavailable() {
        return false;
    }
}
