package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import io.github.raphaelgeiling.hausstudio.core.geometry.SpacePoint;
import io.github.raphaelgeiling.hausstudio.core.shape.Solid;
import java.util.List;
import javafx.geometry.Point3D;
import javafx.scene.paint.Color;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

/** Shows solids in fixed colors that depend on the direction of each face, not on a light. */
final class SolidView extends MeshView {

    private static final float TOP_ROW = 0.25f;
    private static final float SIDE_ROW = 0.75f;

    private final Texture texture = new Texture();

    SolidView() {
        setMaterial(texture.material());
    }

    void show(List<Solid> solids) {
        TriangleMesh mesh = new TriangleMesh();
        solids.stream().flatMap(solid -> solid.faces().stream()).forEach(face -> add(face, mesh));
        setMesh(mesh);
    }

    /** Paints the top color above a soft change between front and side, both ends stay exact. */
    void paint(Color top, Color front, Color side) {
        texture.paint((x, y) -> y < 0.5 ? top : front.interpolate(side, 2.1 * x - 0.55));
    }

    /** Splits the face into triangles around its first corner. */
    private static void add(List<SpacePoint> face, TriangleMesh mesh) {
        List<Point3D> corners = face.stream().map(SolidView::toScene).toList();
        int first = mesh.getPoints().size() / mesh.getPointElementSize();
        int color = mesh.getTexCoords().size() / mesh.getTexCoordElementSize();
        for (Point3D corner : corners) {
            mesh.getPoints()
                    .addAll((float) corner.getX(), (float) corner.getY(), (float) corner.getZ());
        }
        addColor(corners, mesh);
        for (int i = 1; i < corners.size() - 1; i++) {
            mesh.getFaces().addAll(first, color, first + i, color, first + i + 1, color);
        }
    }

    /** Picks the place in the texture that fits the direction of the face. */
    private static void addColor(List<Point3D> corners, TriangleMesh mesh) {
        Point3D start = corners.get(0);
        Point3D direction =
                corners.get(1)
                        .subtract(start)
                        .crossProduct(corners.get(2).subtract(start))
                        .normalize();
        double sideways = direction.getX() * direction.getX();
        float row = Math.abs(direction.getY()) > 0.5 ? TOP_ROW : SIDE_ROW;
        mesh.getTexCoords().addAll((float) (0.25 + sideways / 2), row);
    }

    /** In JavaFX y grows downwards and z away from the viewer. */
    private static Point3D toScene(SpacePoint point) {
        return new Point3D(point.x(), -point.height(), -point.y());
    }
}
