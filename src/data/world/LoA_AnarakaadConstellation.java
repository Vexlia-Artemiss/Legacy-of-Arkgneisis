package data.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.procgen.*;
import com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator.StarSystemType;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import data.scripts.al_ArkgneisisModPlugin;
import java.util.Map;
import java.util.Random;
import org.apache.log4j.Logger;

/**
 * Author: SafariJohn
 */
public class LoA_AnarakaadConstellation {
    public static final Random random = StarSystemGenerator.random;

    // Possible names for the constellation
    // It is a nebula, so format will be "NAME Nebula"
    private static final WeightedRandomPicker<String> NAME_PICKER = new WeightedRandomPicker<>(random);
    static {
        NAME_PICKER.add("Colonial Constellar");
        NAME_PICKER.add("Anarakaad");
        NAME_PICKER.add("Alien Optics");
    }

    // Range of 0 to 1.4, inclusive
    public static final float CONSTELLATION_INNER_LIMIT_MULT = 1f;
    // How far + and - a star system can vary in the x and y axes
    public static final float DEFAULT_MAX_SYSTEM_JITTER = 500f;
    // Number of proc gen systems
    // One is always a nebula
    public static final int MIN_PROC_GEN_SYSTEMS = 1;
    public static final int MAX_PROC_GEN_SYSTEMS = 3;

    // Star types for proc gen systems
    private static final WeightedRandomPicker<StarSystemType> STAR_TYPE_PICKER = new WeightedRandomPicker<>(random);
    static {
        STAR_TYPE_PICKER.add(StarSystemType.SINGLE, 7);
        STAR_TYPE_PICKER.add(StarSystemType.BINARY_CLOSE, 2);
        STAR_TYPE_PICKER.add(StarSystemType.BINARY_FAR);
        STAR_TYPE_PICKER.add(StarSystemType.TRINARY_2CLOSE);
        STAR_TYPE_PICKER.add(StarSystemType.TRINARY_1CLOSE_1FAR);
        STAR_TYPE_PICKER.add(StarSystemType.TRINARY_2FAR);
        STAR_TYPE_PICKER.add(StarSystemType.NEBULA, 7);
    }

    private transient static String name;

    /**
     * The distance is from the center of the constellation.
     * Going clockwise, 0 degrees is away from the core worlds, 180 is towards
     * Jitter is pre-calculated once for each axis
     */
    public static class LoA_SystemLoc {
        private final float angle, dist, jitterX, jitterY;

        /**
         * @param angleDegrees going clockwise: 0 degrees is away from the core worlds, 180 is towards
         * @param dist from the center of the constellation.
         */
        public LoA_SystemLoc(float angleDegrees, float dist) {
            this.angle = angleDegrees;
            this.dist = dist;
            jitterX = jitter(DEFAULT_MAX_SYSTEM_JITTER);
            jitterY = jitter(DEFAULT_MAX_SYSTEM_JITTER);
        }


        /**
         * @param angleDegrees going clockwise: 0 degrees is away from the core worlds, 180 is towards
         * @param dist from the center of the constellation.
         * @param maxJitter for each axis
         */
        public LoA_SystemLoc(float angleDegrees, float dist, float maxJitter) {
            this.angle = angleDegrees;
            this.dist = dist;
            jitterX = jitter(maxJitter);
            jitterY = jitter(maxJitter);
        }

        public float getAngle() {
            return angle;
        }

        public float getDist() {
            return dist;
        }

        public float getX(int[] xy) {
            float consX = Misc.getDistance(0, 0, xy[0], xy[1]);
            consX *= Math.cos(getConstellationAngle(xy));

            double sysAngle = Math.toRadians(angle) + getConstellationAngle(xy);

            return (float) Math.cos(sysAngle) * dist + jitterX + consX;
        }

        public float getY(int[] xy) {
            float consY = Misc.getDistance(0, 0, xy[0], xy[1]);
            consY *= Math.sin(getConstellationAngle(xy));

            double sysAngle = Math.toRadians(angle) + getConstellationAngle(xy);

            return (float) Math.sin(sysAngle) * dist + jitterY + consY;
        }

        private float jitter(float max) {
            float jitter = random.nextFloat() * max;
            if (random.nextBoolean()) jitter = -jitter;

            return jitter;
        }

        public float getMaxJitter() {
            return Math.max(jitterX, jitterY);
        }
    }

    /**
     * @param sector
     * @param systems Map of hand-made systems and their approximate locations
     * @return Your procedurally placed constellation
     */
    public static Constellation generate(SectorAPI sector, Map<StarSystemAPI, LoA_SystemLoc> systems) {
        // Pick name
        name = NAME_PICKER.pick();

        // Create constellation
        Constellation constellar = new Constellation(Constellation.ConstellationType.NEBULA, StarAge.YOUNG);
        constellar.setNamePick(new ProcgenUsedNames.NamePick(new NameGenData("null", "null"), name, null));

        // Pick constellation origin location
        int xy[] = pickConstellationLocation(sector);

        float maxDist = 0;

        // Place systems
        for (StarSystemAPI s : systems.keySet()) {
            LoA_SystemLoc loc = systems.get(s);
            s.getLocation().set(loc.getX(xy), loc.getY(xy));

            s.autogenerateHyperspaceJumpPoints(true, true);

            constellar.getSystems().add(s);
            s.setConstellation(constellar);

            s.setEnteredByPlayer(false);

            cleanup(s);


            float dist = loc.getDist() + loc.getMaxJitter()
                        + s.getMaxRadiusInHyperspace() * 2;
            if (dist > maxDist) maxDist = dist;

            // Increment greek letters
            Global.getSettings().getNextGreekLetter(name);
        }


        if (MAX_PROC_GEN_SYSTEMS <= 0) return constellar; // No proc gen


        // Proc-gen systems and add to constellation
        StarSystemGenerator.CustomConstellationParams params = new StarSystemGenerator.CustomConstellationParams(constellar.getAge());
        LoA_AnarakaadProcGenerator gen = new LoA_AnarakaadProcGenerator(params);

        // Need to generate positions that are clear of hand-placed systems,
        // and clear of previously placed proc systems.
        // So we are using a slot system around the circumference
        // of a circle that is far enough out to miss all the hand-placed systems.
        float slotCount = (2f * (float) Math.PI * maxDist) / 5000f;
        slotCount = Math.max(MAX_PROC_GEN_SYSTEMS, slotCount);

        boolean procSlots[] = new boolean[(int) slotCount];

        int maxProc = random.nextInt(MAX_PROC_GEN_SYSTEMS + 1);
        maxProc = Math.max(MIN_PROC_GEN_SYSTEMS, maxProc);

        for (int i = 0; i < maxProc; i++) {
            // Pick an unused slot
            int slot = 0;
            do {
                slot = random.nextInt((int) slotCount);
            } while (procSlots[slot]);

            procSlots[slot] = true;

            // Calculate the angle
            float slotArc = 360f / slotCount;
            float angle = slot * slotArc + slotArc / 4 + random.nextFloat() * slotArc / 2;

            // Put the system at max distance
            LoA_SystemLoc loc = new LoA_SystemLoc(angle, maxDist);

            String greekLetter = Global.getSettings().getNextGreekLetter(name);

            StarSystemType type = STAR_TYPE_PICKER.pick();
            if (i == 0) type = StarSystemType.NEBULA; // Always a nebula system

            StarSystemAPI s = gen.generateStarSystem(greekLetter + " " + name,
                        greekLetter + " " + name, type);
            s.getLocation().set(loc.getX(xy), loc.getY(xy));
            s.setConstellation(constellar);
            constellar.getSystems().add(s);

            cleanup(s);
        }

        constellar.setLagrangeParentMap(gen.getLagrangeParentMap());
		constellar.setAllEntitiesAdded(gen.getAllEntitiesAdded());
		constellar.setLeavePickedNameUnused(true);
		NameAssigner namer = new NameAssigner(constellar);
        namer.setSpecialNamesProbability(0f);
		namer.setRenameSystem(false);
		namer.assignNames(name, null);

		for (SectorEntityToken entity : constellar.getAllEntitiesAdded().keySet()) {
			if (entity instanceof PlanetAPI && entity.getMarket() != null) {
				entity.getMarket().setName(entity.getName());
			}
		}

        return constellar;
    }

    private static int[] pickConstellationLocation(SectorAPI sector) {
        Logger log = Logger.getLogger(LoA_AnarakaadConstellation.class);

        String sectorSize = sector.getMemoryWithoutUpdate().getString(al_ArkgneisisModPlugin.SECTOR_SIZE_KEY);
        log.info("The sector's size is " + sectorSize);

        // Define outer limits
        int outerXMin, outerXMax, outerYMin, outerYMax;
        if (sectorSize.equals("small")) {
            outerXMin = -54000;
            outerXMax = 54000;
            outerYMin = -36000;
            outerYMax = 36000;
        } else {
            outerXMin = -72000;
            outerXMax = 72000;
            outerYMin = -42000;
            outerYMax = 42000;
        }

        // Pick a random point between those boundaries
        int[] loc = new int[2];
        do {
            loc[0] = random.nextInt(outerXMax - outerXMin) + outerXMin;
            loc[1] = random.nextInt(outerYMax - outerYMin) + outerYMin;
        } while (isInsideExclusionZone(loc, sectorSize));

        return loc;
    }

    private static boolean isInsideExclusionZone(int[] loc, String sectorSize) {
        // Define inner exclusion zone
        int innerXMin, innerXMax, innerYMin, innerYMax;
        if (sectorSize.equals("small")) {
            innerXMin = -36000;
            innerXMax = 36000;
            innerYMin = -18000;
            innerYMax = 24000;
        } else {
            innerXMin = -54000;
            innerXMax = 54000;
            innerYMin = -24000;
            innerYMax = 24000;
        }

        float mult = CONSTELLATION_INNER_LIMIT_MULT;
        if (mult > 1.4f) mult = 1.4f;
        if (mult < 0) mult = 0;

        innerXMin *= mult;
        innerXMax *= mult;
        innerYMin *= mult;
        innerYMax *= mult;

        boolean insideX = innerXMin < loc[0] && loc[0] < innerXMax;
        boolean insideY = innerYMin < loc[1] && loc[1] < innerYMax;

        return insideX && insideY;
    }

    private static double getConstellationAngle(int[] xy) {
        return Math.atan2(xy[1], xy[0]);
    }


    // Hyperspace cleanup method by Tartiflette
    private static void cleanup(StarSystemAPI system){
        HyperspaceTerrainPlugin plugin = (HyperspaceTerrainPlugin) Misc.getHyperspaceTerrain().getPlugin();
        NebulaEditor editor = new NebulaEditor(plugin);
        float minRadius = plugin.getTileSize() * 2f;

        float radius = system.getMaxRadiusInHyperspace();
        editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius * 0.5f, 0, 360f);
        editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius, 0, 360f, 0.25f);
    }
}
