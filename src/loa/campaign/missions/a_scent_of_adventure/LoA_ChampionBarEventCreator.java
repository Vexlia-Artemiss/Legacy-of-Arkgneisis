// spawn the bar event for the Champion quest
package loa.campaign.missions.a_scent_of_adventure;

import com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarEvent;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BaseBarEventCreator;

public class LoA_ChampionBarEventCreator extends BaseBarEventCreator {

    public PortsideBarEvent createBarEvent() {
        return new LoA_ChampionBarEvent();
    }

    @Override
    public float getBarEventAcceptedTimeoutDuration() {
        return 10000000000f; // effectively infinite
    }

    @Override
    public float getBarEventFrequencyWeight() {
        return super.getBarEventFrequencyWeight();
    }

}