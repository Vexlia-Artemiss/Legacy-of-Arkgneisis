package data.scripts.campaign.industries;

import com.fs.starfarer.api.impl.campaign.econ.impl.MilitaryBase;

/**
 * Author: SafariJohn
 */
public class LoA_CorewardBase_Industry extends MilitaryBase {

    @Override
    public boolean isAvailableToBuild() {
        return false;
    }

    @Override
    public boolean showWhenUnavailable() {
        return false;
    }

}
