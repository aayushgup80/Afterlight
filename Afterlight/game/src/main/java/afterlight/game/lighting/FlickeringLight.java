package afterlight.game.lighting;

import com.jme3.light.PointLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;

/**
 * Owns the ceiling bulb's timed flicker sequence.
 * The timer advances only while gameplay is running.
 */
public final class FlickeringLight {
    private static final float[] TIMES = {
            2.5f, 2.65f, 2.85f, 3.0f, 3.2f,
            3.35f, 3.55f, 3.7f, 3.9f, 4.1f
    };
    private static final boolean[] STATES = {
            false, true, false, true, false,
            true, false, true, false, false
    };

    private final Node scene;
    private final PointLight light;
    private final Material bulbMaterial;
    private float elapsed;
    private int nextChange;
    private boolean enabled = true;

    public FlickeringLight(Node scene, PointLight light, Material bulbMaterial) {
        this.scene = scene;
        this.light = light;
        this.bulbMaterial = bulbMaterial;
    }

    public void update(float tpf, boolean gameRunning) {
        if (!enabled || !gameRunning || nextChange >= TIMES.length) {
            return;
        }

        elapsed += tpf;
        while (nextChange < TIMES.length && elapsed >= TIMES[nextChange]) {
            setBulbOn(STATES[nextChange]);
            nextChange++;
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void reset() {
        elapsed = 0f;
        nextChange = 0;
        setBulbOn(true);
    }

    private void setBulbOn(boolean on) {
        if (on) {
            if (!scene.getLocalLightList().contains(light)) {
                scene.addLight(light);
            }
            bulbMaterial.setColor("Color", ColorRGBA.White);
        } else {
            scene.removeLight(light);
            bulbMaterial.setColor("Color", new ColorRGBA(0.035f, 0.035f, 0.04f, 1f));
        }
    }
}
