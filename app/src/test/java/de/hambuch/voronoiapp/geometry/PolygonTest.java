package de.hambuch.voronoiapp.geometry;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Vector;

public class PolygonTest {

    @Test
    public void testPointInPolygon() {
        SimplePolygon poly = new SimplePolygon();
        poly.addPoint(new Point(0, 0));
        poly.addPoint(new Point(10, 0));
        poly.addPoint(new Point(10, 10));
        poly.addPoint(new Point(0, 10));

        assertTrue(poly.pointInPolygon(new Point(5, 4))); // Use (5,4) to avoid hitting (10,10) with ray (1,1)
        assertFalse(poly.pointInPolygon(new Point(15, 5)));
        // Note: SimplePolygon implementation uses Ray intersection which might not handle points ON border well
    }

    @Test
    public void testClipTo() {
        SimplePolygon poly = new SimplePolygon();
        poly.addPoint(new Point(-5, -5));
        poly.addPoint(new Point(15, -5));
        poly.addPoint(new Point(15, 15));
        poly.addPoint(new Point(-5, 15));

        Polygon clipped = poly.clipTo(0, 0, 10, 10);
        assertNotNull(clipped);
        assertEquals(4, clipped.size());
        
        Point[] points = clipped.toPoints();
        for(Point p : points) {
            assertTrue(p.getX() >= 0 && p.getX() <= 10);
            assertTrue(p.getY() >= 0 && p.getY() <= 10);
        }
    }
}
