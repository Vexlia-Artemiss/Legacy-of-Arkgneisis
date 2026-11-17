package loa.world.anarakaad;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.*;
import com.fs.starfarer.api.impl.campaign.terrain.StarCoronaTerrainPlugin;
import com.fs.starfarer.api.util.Misc;
import java.util.LinkedHashMap;
import java.util.List;
import org.apache.log4j.Logger;

/**
 * Author: SafariJohn
 */
public class LoA_AnarakaadProcGenerator extends StarSystemGenerator {
    public static final String BACKGROUND = "graphics/backgrounds/background5.jpg";
    public static final String MARKET_SUFFIX = "_market";

    public LoA_AnarakaadProcGenerator(CustomConstellationParams params) {
        super(params);
        sector = Global.getSector();

        constellationAge = params.age;
		constellationAgeData = (AgeGenDataSpec) Global.getSettings().getSpec(AgeGenDataSpec.class, constellationAge.name(), true);
        nebulaType = NEBULA_DEFAULT;

		lagrangeParentMap = new LinkedHashMap<SectorEntityToken, PlanetAPI>();
		allNameableEntitiesAdded = new LinkedHashMap<SectorEntityToken, List<SectorEntityToken>>();
    }

    @Override
    @Deprecated
    /**
     * returns null
     */
    public Constellation generate() {
        return null;
    }

    public StarSystemAPI generateStarSystem(String systemName,
                String starName, StarSystemType type) {
        system = sector.createStarSystem(systemName);
        system.setType(type);
        systemType = type;

        system.setBaseName(systemName);

        createSystem(starName, type == StarSystemType.NEBULA);

        return system;
    }

    private void createSystem(String starName, boolean isNebula) {
		sector = Global.getSector();
		hyper = Global.getSector().getHyperspace();

		system.setBackgroundTextureFilename(BACKGROUND);

		star = null;
		secondary = null;
		tertiary = null;
		systemCenter = null;

        system.setAge(StarAge.YOUNG);

		if (!addStars(starName)) {
            Logger.getLogger(LoA_AnarakaadProcGenerator.class).fatal("Failed to generate " + starName + "!");
            cleanup();
            return;
        }

		starAge = StarAge.YOUNG;
		starAgeData = (AgeGenDataSpec) Global.getSettings().getSpec(AgeGenDataSpec.class, starAge.name(), true);

		GenResult result = addPlanetsAndTerrain(MAX_ORBIT_RADIUS);


        if (isNebula) star.setSkipForJumpPointAutoGen(true);

		addJumpPoints(result, false);

        if (isNebula) {
            system.removeEntity(star);
            StarCoronaTerrainPlugin coronaPlugin = Misc.getCoronaFor(star);
            if (coronaPlugin != null) {
                system.removeEntity(coronaPlugin.getEntity());
            }
            system.setStar(null);
            systemCenter = system.initNonStarCenter();
            for (SectorEntityToken entity : system.getAllEntities()) {
                if (entity.getOrbitFocus() == star ||
                    entity.getOrbitFocus() == system.getCenter()) {
                    entity.setOrbit(null);
                }
            }
            system.getCenter().addTag(Tags.AMBIENT_LS);
        }

		system.autogenerateHyperspaceJumpPoints(true, false);

        if (isNebula) system.setStar(star);

		addStableLocations();

		addSystemwideNebula();
    }

}
