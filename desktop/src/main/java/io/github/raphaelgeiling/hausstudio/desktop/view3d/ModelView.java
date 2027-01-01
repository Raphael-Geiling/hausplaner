package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import java.util.List;
import javafx.css.CssMetaData;
import javafx.css.SimpleStyleableObjectProperty;
import javafx.css.Styleable;
import javafx.css.StyleablePropertyFactory;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

/** Model view: shows the building in 3D on a ground of square metres. */
public final class ModelView extends Pane {

    private static final double VISIBLE_WIDTH = 19;
    private static final double VISIBLE_HEIGHT = 15;
    private static final double VISIBLE_DEPTH = 45;
    private static final double TARGET_HEIGHT = 3;
    private static final double FIELD_OF_VIEW = 26;
    private static final double TURN = -38;
    private static final double TILT = -28;

    private static final StyleablePropertyFactory<ModelView> STYLES =
            new StyleablePropertyFactory<>(Pane.getClassCssMetaData());
    private static final CssMetaData<ModelView, Color> GRID_COLOR =
            STYLES.createColorCssMetaData("-grid-color", view -> view.gridColor);

    private final SimpleStyleableObjectProperty<Color> gridColor =
            new SimpleStyleableObjectProperty<>(GRID_COLOR, this, "gridColor");
    private final Ground ground = new Ground();
    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private final Translate distance = new Translate();
    private final SubScene space =
            new SubScene(
                    new Group(ground, new AmbientLight(Color.WHITE)),
                    0,
                    0,
                    true,
                    SceneAntialiasing.BALANCED);

    public ModelView() {
        camera.setFieldOfView(FIELD_OF_VIEW);
        camera.getTransforms()
                .addAll(
                        new Translate(0, -TARGET_HEIGHT, 0),
                        new Rotate(TURN, Rotate.Y_AXIS),
                        new Rotate(TILT, Rotate.X_AXIS),
                        distance);
        space.setCamera(camera);
        space.setManaged(false);
        getChildren().add(space);
        connectColors();
    }

    /** Takes the colors from the style sheet, so both views always look the same. */
    private void connectColors() {
        space.fillProperty()
                .bind(backgroundProperty().map(area -> area.getFills().getFirst().getFill()));
        space.fillProperty().subscribe(this::paintGround);
        gridColor.subscribe(this::paintGround);
    }

    private void paintGround() {
        if (gridColor.get() instanceof Color line && space.getFill() instanceof Color area) {
            ground.paint(line, area);
        }
    }

    @Override
    public List<CssMetaData<? extends Styleable, ?>> getCssMetaData() {
        return STYLES.getCssMetaData();
    }

    /** Moves the camera back until the visible area fits into the view. */
    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        space.setWidth(getWidth());
        space.setHeight(getHeight());
        double visible = Math.max(VISIBLE_HEIGHT, VISIBLE_WIDTH * getHeight() / getWidth());
        double metres = visible / 2 / Math.tan(Math.toRadians(FIELD_OF_VIEW / 2));
        distance.setZ(-metres);
        camera.setFarClip(metres + VISIBLE_DEPTH);
    }
}
