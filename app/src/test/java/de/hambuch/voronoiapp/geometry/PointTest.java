package de.hambuch.voronoiapp.geometry;

import org.junit.Test;
import static org.junit.Assert.*;

public class PointTest {

    @Test
    public void testDistance() {
        Point p1 = new Point(0, 0);
        Point p2 = new Point(3, 4);
        assertEquals(5.0f, p1.distance(p2), 0.0001f);
        assertEquals(5.0f, p2.distance(p1), 0.0001f);
    }

    @Test
    public void testEquals() {
        Point p1 = new Point(1.0f, 2.0f);
        Point p2 = new Point(1.0f, 2.0f);
        Point p3 = new Point(1.0000001f, 2.0f);
        Point p4 = new Point(2.0f, 1.0f);

        assertTrue(p1.equals(p2));
        assertTrue(p1.equals(p3));
        assertFalse(p1.equals(p4));
        assertFalse(p1.equals(null));
    }

    @Test
    public void testCompare() {
        Point p1 = new Point(1, 1);
        Point p2 = new Point(1, 2);
        Point p3 = new Point(2, 1);

        assertEquals(0, p1.compare(new Point(1, 1)));
        assertEquals(-1, p1.compare(p2));
        assertEquals(-1, p1.compare(p3));
        assertEquals(1, p2.compare(p1));
        assertEquals(1, p3.compare(p1));
    }

    @Test
    public void testInfinityPoint() {
        Point inf = Point.getInfinityPoint();
        assertTrue(inf.isInfinityPoint());
        assertTrue(inf.equals(Point.getInfinityPoint()));
        
        Point p = new Point(0, 0);
        assertFalse(p.isInfinityPoint());
    }
}
