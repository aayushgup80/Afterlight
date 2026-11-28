
package afterlight.game;

import com.jme3.scene.Spatial;
import com.jme3.app.SimpleApplication;
import com.jme3.light.AmbientLight;
import com.jme3.light.PointLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Sphere;

public class Afterlight extends SimpleApplication {

    private boolean gameRunning = false;

    private PointLight bulbLight;
    private Geometry bulb;
    private Material bulbMaterial;

    private float elapsedTime = 0f;
    private int flickerIndex = 0;

    // Times at which the bulb changes state
    private final float[] flickerTimes = {
            2.5f, 2.65f, 2.85f, 3.0f,
            3.2f, 3.35f, 3.55f, 3.7f,
            3.9f, 4.1f
    };

    // true = ON, false = OFF
    private final boolean[] flickerStates = {
            false, true, false, true,
            false, true, false, true,
            false, false
    };

    @Override
    public void simpleInitApp() {

        setDisplayFps(false);
        setDisplayStatView(false);

        // FIRST-PERSON CAMERA
        cam.setLocation(new Vector3f(0, 1.6f, 2.8f));
        cam.lookAt(new Vector3f(0, 2.3f, 0), Vector3f.UNIT_Y);

        flyCam.setMoveSpeed(3f);

        // DIM AMBIENT LIGHT
        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White.mult(0.12f));
        rootNode.addLight(ambient);

        // ROOM FLOOR
        createBox("Floor",
                new Vector3f(0, -0.15f, 0),
                new Vector3f(4, 0.15f, 4),
                new ColorRGBA(0.25f, 0.27f, 0.30f, 1));

        // ROOM CEILING
        createBox("Ceiling",
                new Vector3f(0, 3.15f, 0),
                new Vector3f(4, 0.15f, 4),
                new ColorRGBA(0.30f, 0.31f, 0.33f, 1));

        // LEFT AND RIGHT WALLS
        createBox("LeftWall",
                new Vector3f(-4, 1.5f, 0),
                new Vector3f(0.15f, 1.5f, 4),
                new ColorRGBA(0.22f, 0.24f, 0.27f, 1));

        createBox("RightWall",
                new Vector3f(4, 1.5f, 0),
                new Vector3f(0.15f, 1.5f, 4),
                new ColorRGBA(0.22f, 0.24f, 0.27f, 1));

        // FRONT AND BACK WALLS
        createBox("BackWall",
                new Vector3f(0, 1.5f, -4),
                new Vector3f(4, 1.5f, 0.15f),
                new ColorRGBA(0.22f, 0.24f, 0.27f, 1));

        createBox("FrontWall",
                new Vector3f(0, 1.5f, 4),
                new Vector3f(4, 1.5f, 0.15f),
                new ColorRGBA(0.22f, 0.24f, 0.27f, 1));

        // CEILING LIGHT FIXTURE
        createBox("LightFixture",
                new Vector3f(0, 2.92f, 0),
                new Vector3f(0.35f, 0.08f, 0.35f),
                new ColorRGBA(0.12f, 0.13f, 0.15f, 1));

        // VISIBLE LIGHT BULB
        Sphere bulbShape = new Sphere(16, 16, 0.13f);
        bulb = new Geometry("LightBulb", bulbShape);

        bulbMaterial = new Material(
                assetManager,
                "Common/MatDefs/Misc/Unshaded.j3md"
        );

        bulbMaterial.setColor("Color", ColorRGBA.White);
        bulb.setMaterial(bulbMaterial);
        bulb.setLocalTranslation(0, 2.72f, 0);

        rootNode.attachChild(bulb);

        // LIGHT THAT ILLUMINATES THE ROOM
        bulbLight = new PointLight();
        bulbLight.setPosition(new Vector3f(0, 2.72f, 0));
        bulbLight.setRadius(9f);
        bulbLight.setColor(ColorRGBA.White.mult(1.5f));

        rootNode.addLight(bulbLight);

        // Load the floor tile
        Spatial floorTile = assetManager.loadModel(
                "Floors/cobblestone_floor.glb"
        );

// Attach it to the scene
        rootNode.attachChild(floorTile);
    }

    // Creates a box with a lit material
    private void createBox(
            String name,
            Vector3f position,
            Vector3f size,
            ColorRGBA color) {

        Box shape = new Box(size.x, size.y, size.z);
        Geometry geometry = new Geometry(name, shape);

        Material material = new Material(
                assetManager,
                "Common/MatDefs/Light/Lighting.j3md"
        );

        material.setBoolean("UseMaterialColors", true);
        material.setColor("Diffuse", color);
        material.setColor("Ambient", color.mult(0.2f));
        material.setColor("Specular", ColorRGBA.White);
        material.setFloat("Shininess", 8f);

        geometry.setMaterial(material);
        geometry.setLocalTranslation(position);

        rootNode.attachChild(geometry);
    }

    @Override
    public void simpleUpdate(float tpf) {

        elapsedTime += tpf;

        // Play the flickering sequence
        if (flickerIndex < flickerTimes.length
                && elapsedTime >= flickerTimes[flickerIndex]) {

            boolean lightOn = flickerStates[flickerIndex];

            if (lightOn) {
                rootNode.addLight(bulbLight);
                bulbMaterial.setColor("Color", ColorRGBA.White);
            } else {
                rootNode.removeLight(bulbLight);
                bulbMaterial.setColor(
                        "Color",
                        new ColorRGBA(0.12f, 0.12f, 0.12f, 1)
                );
            }

            flickerIndex++;
        }
    }
}
