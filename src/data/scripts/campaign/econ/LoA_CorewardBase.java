package data.scripts.campaign.econ;

import com.fs.starfarer.api.impl.campaign.econ.impl.MilitaryBase;

/**
 * Author: SafariJohn
 */
public class LoA_CorewardBase extends MilitaryBase {

    @Override
    public boolean isAvailableToBuild() {
        return false;
    }

    @Override
    public boolean showWhenUnavailable() {
        return false;
    }

}
