package de.hambuch.voronoiapp.algo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import androidx.annotation.NonNull;

import org.junit.Test;

import de.hambuch.voronoiapp.geometry.Point;

public class DelaunayTriangulationTest {

    @Test
    public void testInsertPoints() throws VoronoiException {
        DelaunayTriangulation dt = new DelaunayTriangulation();
        dt.insertPoint(new Point(0, 0));
        dt.insertPoint(new Point(100, 0));
        dt.insertPoint(new Point(0, 100));
        
        assertEquals(3, dt.size());
        assertFalse(dt.areCollinear());
    }

    @Test
    public void testTriangulationProperties() throws VoronoiException {
        DelaunayTriangulation dt = new DelaunayTriangulation();
        dt.insertPoint(new Point(0, 0));
        dt.insertPoint(new Point(100, 0));
        dt.insertPoint(new Point(0, 100));
        dt.insertPoint(new Point(100, 100)); // Forming a square
        
        assertEquals(4, dt.size());
        
        // Count real triangles (not halfplanes)
        final int[] triangleCount = {0};
        dt.visitTriangles(new DelaunayTriangulation.Visitor() {
            @Override
            public void visit(@NonNull DelauTriangle triangle) {
                if (!triangle.isHalfplane()) {
                    triangleCount[0]++;
                }
            }
        });
        
        // A square (4 points) should have 2 triangles
        assertEquals(2, triangleCount[0]);
    }
}
