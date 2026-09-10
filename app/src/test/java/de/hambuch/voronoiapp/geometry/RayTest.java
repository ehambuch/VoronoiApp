package de.hambuch.voronoiapp.geometry;

import org.junit.Test;
import static org.junit.Assert.*;

public class RayTest {

    @Test
    public void testPointTest() {
        Point start = new Point(0, 0);
        Ray r = new Ray(start, 10.0f, 0.0f); // Horizontal ray to the right

        assertEquals(Edge.POINT_ONEDGE, r.pointTest(new Point(5, 0)));
        assertEquals(Edge.POINT_ONEDGE, r.pointTest(new Point(100, 0)));
        assertEquals(Edge.POINT_BEFORE, r.pointTest(new Point(-5, 0)));
        // Ray pointTest uses area calculation, sign might depend on coordinate system
    }

    @Test
    public void testPointOnRay() {
        Point start = new Point(0, 0);
        Ray r = new Ray(start, 1.0f, 1.0f);
        
        Point p = r.pointOnRay((float)Math.sqrt(2));
        assertEquals(1.0f, p.getX(), 0.0001f);
        assertEquals(1.0f, p.getY(), 0.0001f);
    }

    @Test
    public void testIntersection() {
        Ray r1 = new Ray(new Point(0, 0), 1.0f, 0.0f);
        Ray r2 = new Ray(new Point(5, 5), 0.0f, -1.0f);
        
        Point p = r1.intersect(r2);
        assertNotNull(p);
        assertEquals(5.0f, p.getX(), 0.0001f);
        assertEquals(0.0f, p.getY(), 0.0001f);

        Ray r3 = new Ray(new Point(0, 0), -1.0f, 0.0f);
        assertNull(r3.intersect(r2)); // Pointing away
    }
}
