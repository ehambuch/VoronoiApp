package de.hambuch.voronoiapp.geometry;

import org.junit.Test;
import static org.junit.Assert.*;

public class LineTest {

    @Test
    public void testPointTest() {
        Point start = new Point(0, 0);
        Line l = new Line(start, 1.0f, 1.0f);

        assertEquals(Edge.POINT_ONEDGE, l.pointTest(new Point(5, 5)));
        assertEquals(Edge.POINT_ONEDGE, l.pointTest(new Point(-5, -5)));
        // Left/Right depend on the cross product sign
    }

    @Test
    public void testIntersection() {
        Line l1 = new Line(new Point(0, 0), 1.0f, 0.0f);
        Line l2 = new Line(new Point(0, 0), 0.0f, 1.0f);
        
        Point p = l1.intersect(l2);
        assertNotNull(p);
        assertEquals(0.0f, p.getX(), 0.0001f);
        assertEquals(0.0f, p.getY(), 0.0001f);

        Line l3 = new Line(new Point(0, 5), 1.0f, 0.0f);
        Point p2 = l2.intersect(l3);
        assertNotNull(p2);
        assertEquals(0.0f, p2.getX(), 0.0001f);
        assertEquals(5.0f, p2.getY(), 0.0001f);
    }

    @Test
    public void testGradient() {
        Line l1 = new Line(new Point(0, 0), 1.0f, 0.0f);
        assertEquals(0.0f, l1.gradient(), 0.0001f);
    }
}
