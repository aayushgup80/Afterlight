package afterlight.game.world;

import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.asset.AssetManager;

/**
 * Builds the small starting room from simple low-cost primitives.
 * Dimensions are intentionally centralized so collision shapes can match them.
 */
public final class Room {
    public static final float HALF_WIDTH = 4f;
    public static final float HALF_DEPTH = 4f;
    public static final float HEIGHT = 3f;

    private final AssetManager assets;

    public Room(AssetManager assets) {
        this.assets = assets;
    }

    public void build(Node parent) {
        Node room = new Node("SpawnRoom");
        parent.attachChild(room);

        addBox(room, "Floor", new Vector3f(0, -0.15f, 0),
                new Vector3f(HALF_WIDTH, 0.15f, HALF_DEPTH),
                new ColorRGBA(0.19f, 0.21f, 0.24f, 1f));
        addBox(room, "Ceiling", new Vector3f(0, HEIGHT + 0.15f, 0),
                new Vector3f(HALF_WIDTH, 0.15f, HALF_DEPTH),
                new ColorRGBA(0.25f, 0.26f, 0.28f, 1f));
        addBox(room, "LeftWall", new Vector3f(-HALF_WIDTH, HEIGHT / 2f, 0),
                new Vector3f(0.15f, HEIGHT / 2f, HALF_DEPTH),
                new ColorRGBA(0.16f, 0.18f, 0.21f, 1f));
        addBox(room, "RightWall", new Vector3f(HALF_WIDTH, HEIGHT / 2f, 0),
                new Vector3f(0.15f, HEIGHT / 2f, HALF_DEPTH),
                new ColorRGBA(0.16f, 0.18f, 0.21f, 1f));
        addBox(room, "BackWall", new Vector3f(0, HEIGHT / 2f, -HALF_DEPTH),
                new Vector3f(HALF_WIDTH, HEIGHT / 2f, 0.15f),
                new ColorRGBA(0.16f, 0.18f, 0.21f, 1f));
        // Front wall is split around the doorway opening.
        addBox(room, "FrontWallLeft", new Vector3f(-2.7f, HEIGHT / 2f, HALF_DEPTH),
                new Vector3f(1.3f, HEIGHT / 2f, 0.15f),
                new ColorRGBA(0.16f, 0.18f, 0.21f, 1f));
        addBox(room, "FrontWallRight", new Vector3f(2.7f, HEIGHT / 2f, HALF_DEPTH),
                new Vector3f(1.3f, HEIGHT / 2f, 0.15f),
                new ColorRGBA(0.16f, 0.18f, 0.21f, 1f));
        addBox(room, "DoorHeader", new Vector3f(0, 2.55f, HALF_DEPTH),
                new Vector3f(1.4f, 0.45f, 0.15f),
                new ColorRGBA(0.16f, 0.18f, 0.21f, 1f));
    }

    private void addBox(Node parent, String name, Vector3f position,
                        Vector3f extents, ColorRGBA color) {
        Geometry geometry = new Geometry(name, new Box(extents.x, extents.y, extents.z));
        Material material = new Material(assets, "Common/MatDefs/Light/Lighting.j3md");
        material.setBoolean("UseMaterialColors", true);
        material.setColor("Diffuse", color);
        material.setColor("Ambient", color.mult(0.25f));
        material.setColor("Specular", ColorRGBA.Black);
        geometry.setMaterial(material);
        geometry.setLocalTranslation(position);
        parent.attachChild(geometry);
    }
}
