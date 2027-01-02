package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import io.github.raphaelgeiling.hausstudio.core.element.Catalogue;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import io.github.raphaelgeiling.hausstudio.desktop.control.WheelZoom;
import java.util.List;
import javafx.css.CssMetaData;
import javafx.css.SimpleStyleableObjectProperty;
import javafx.css.Styleable;
import javafx.css.StyleablePropertyFactory;
import javafx.geometry.Point2D;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/** Model view: shows the building in 3D on a ground of square metres. */
public final class ModelView extends Pane {

    private static final StyleablePropertyFactory<ModelView> STYLES =
            new StyleablePropertyFactory<>(Pane.getClassCssMetaData());
    private static final CssMetaData<ModelView, Color> GRID_COLOR =
            STYLES.createColorCssMetaData("-grid-color", view -> view.gridColor);
    private static final CssMetaData<ModelView, Color> WALL_TOP_COLOR =
            STYLES.createColorCssMetaData("-wall-top-color", view -> view.wallTopColor);
    private static final CssMetaData<ModelView, Color> WALL_FRONT_COLOR =
            STYLES.createColorCssMetaData("-wall-front-color", view -> view.wallFrontColor);
    private static final CssMetaData<ModelView, Color> WALL_SIDE_COLOR =
            STYLES.createColorCssMetaData("-wall-side-color", view -> view.wallSideColor);

    private final SimpleStyleableObjectProperty<Color> gridColor =
            new SimpleStyleableObjectProperty<>(GRID_COLOR, this, "gridColor");
    private final SimpleStyleableObjectProperty<Color> wallTopColor =
            new SimpleStyleableObjectProperty<>(WALL_TOP_COLOR, this, "wallTopColor");
    private final SimpleStyleableObjectProperty<Color> wallFrontColor =
            new SimpleStyleableObjectProperty<>(WALL_FRONT_COLOR, this, "wallFrontColor");
    private final SimpleStyleableObjectProperty<Color> wallSideColor =
            new SimpleStyleableObjectProperty<>(WALL_SIDE_COLOR, this, "wallSideColor");
    private final Ground ground = new Ground();
    private final SolidView walls = new SolidView();
    private final OrbitCamera camera = new OrbitCamera();
    private final SubScene space =
            new SubScene(
                    new Group(ground, walls, new AmbientLight(Color.WHITE)),
                    0,
                    0,
                    true,
                    SceneAntialiasing.BALANCED);
    private Point2D lastMouse = Point2D.ZERO;

    public ModelView() {
        space.setCamera(camera);
        space.setManaged(false);
        getChildren().add(space);
        connectColors();
        setOnMousePressed(event -> lastMouse = new Point2D(event.getX(), event.getY()));
        setOnMouseDragged(this::drag);
        new WheelZoom(this, (x, y, factor) -> camera.zoom(factor));
    }

    public void show(Storey storey) {
        walls.show(Catalogue.wallSolids(storey));
    }

    /** Takes the colors from the style sheet, so both views always look the same. */
    private void connectColors() {
        space.fillProperty()
                .bind(backgroundProperty().map(area -> area.getFills().getFirst().getFill()));
        space.fillProperty().subscribe(this::paintGround);
        gridColor.subscribe(this::paintGround);
        wallTopColor.subscribe(this::paintWalls);
        wallFrontColor.subscribe(this::paintWalls);
        wallSideColor.subscribe(this::paintWalls);
    }

    private void paintGround() {
        if (gridColor.get() instanceof Color line && space.getFill() instanceof Color area) {
            ground.paint(line, area);
        }
    }

    private void paintWalls() {
        if (wallTopColor.get() instanceof Color top
                && wallFrontColor.get() instanceof Color front
                && wallSideColor.get() instanceof Color side) {
            walls.paint(top, front, side);
        }
    }

    @Override
    public List<CssMetaData<? extends Styleable, ?>> getCssMetaData() {
        return STYLES.getCssMetaData();
    }

    private void drag(MouseEvent event) {
        Point2D mouse = new Point2D(event.getX(), event.getY());
        Point2D way = mouse.subtract(lastMouse);
        lastMouse = mouse;
        if (event.isPrimaryButtonDown()) {
            camera.orbit(way.getX(), way.getY());
        }
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        space.setWidth(getWidth());
        space.setHeight(getHeight());
        camera.fit(getWidth(), getHeight());
    }
}
