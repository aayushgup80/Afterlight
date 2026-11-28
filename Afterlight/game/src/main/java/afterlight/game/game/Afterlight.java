package afterlight.game;

import afterlight.game.lighting.FlickeringLight;
import afterlight.game.world.Room;
import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.light.AmbientLight;
import com.jme3.light.PointLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Sphere;
import com.jme3.font.BitmapText;

/**
 * Application composition root. World construction and light sequencing
 * are delegated to their own classes instead of being implemented here.
 */
public class Afterlight extends SimpleApplication {
    private static final String ACTION_START = "startOrResume";
    private static final String ACTION_PAUSE = "pause";

    private boolean gameRunning = false;
    private FlickeringLight flickeringLight;
    private BitmapText statusText;

    @Override
    public void simpleInitApp() {
        setDisplayFps(false);
        setDisplayStatView(false);

        cam.setLocation(new Vector3f(0, 1.6f, 2.8f));
        cam.lookAt(new Vector3f(0, 1.6f, 0), Vector3f.UNIT_Y);

        // FlyCam supplies the standard WASD + mouse-look first-person controls.
        flyCam.setMoveSpeed(4f);
        flyCam.setEnabled(true);
        inputManager.setCursorVisible(false);

        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White.mult(0.12f));
        rootNode.addLight(ambient);

        new Room(assetManager).build(rootNode);
        createCeilingBulb();
        createStatusText();
        setupInput();

        showStatus("AFTERLIGHT\n\nPRESS ENTER TO START");
    }

    private void createCeilingBulb() {
        Geometry fixture = new Geometry("CeilingFixture", new Box(0.35f, 0.08f, 0.35f));
        Material fixtureMat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        fixtureMat.setColor("Color", new ColorRGBA(0.08f, 0.09f, 0.11f, 1f));
        fixture.setMaterial(fixtureMat);
        fixture.setLocalTranslation(0, 2.92f, 0);
        rootNode.attachChild(fixture);

        Geometry bulb = new Geometry("LightBulb", new Sphere(16, 16, 0.13f));
        Material bulbMat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        bulbMat.setColor("Color", ColorRGBA.White);
        bulb.setMaterial(bulbMat);
        bulb.setLocalTranslation(0, 2.72f, 0);
        rootNode.attachChild(bulb);

        PointLight pointLight = new PointLight();
        pointLight.setPosition(new Vector3f(0, 2.72f, 0));
        pointLight.setRadius(9f);
        pointLight.setColor(ColorRGBA.White.mult(1.5f));
        rootNode.addLight(pointLight);

        flickeringLight = new FlickeringLight(rootNode, pointLight, bulbMat);
    }

    private void createStatusText() {
        statusText = new BitmapText(guiFont);
        statusText.setSize(guiFont.getCharSet().getRenderedSize() * 1.25f);
        statusText.setColor(ColorRGBA.White);
        statusText.setText("");
        statusText.setLocalTranslation(24f, cam.getHeight() - 32f, 0f);
        guiNode.attachChild(statusText);
    }

    private void setupInput() {
        inputManager.addMapping(ACTION_START, new KeyTrigger(KeyInput.KEY_RETURN));
        inputManager.addMapping(ACTION_PAUSE, new KeyTrigger(KeyInput.KEY_ESCAPE));
        inputManager.addListener(actionListener, ACTION_START, ACTION_PAUSE);
    }

    private final ActionListener actionListener = (name, pressed, tpf) -> {
        if (!pressed) return;

        if (ACTION_START.equals(name)) {
            gameRunning = true;
            statusText.setText("");
            flyCam.setEnabled(true);
            inputManager.setCursorVisible(false);
        } else if (ACTION_PAUSE.equals(name)) {
            gameRunning = !gameRunning;
            if (gameRunning) {
                statusText.setText("");
                flyCam.setEnabled(true);
                inputManager.setCursorVisible(false);
            } else {
                showStatus("PAUSED\n\nENTER  RESUME\nESC  RESUME");
                flyCam.setEnabled(false);
                inputManager.setCursorVisible(true);
            }
        }
    };

    private void showStatus(String message) {
        statusText.setText(message);
        statusText.setLocalTranslation(
                (cam.getWidth() - guiFont.getLineWidth(message.split("\\n")[0])) / 2f,
                cam.getHeight() * 0.65f,
                0f
        );
    }

    @Override
    public void simpleUpdate(float tpf) {
        if (flickeringLight != null) {
            flickeringLight.update(tpf, gameRunning);
        }
    }
}
