package de.hambuch.voronoiapp.geometry;

import org.junit.Test;
import static org.junit.Assert.*;

public class SegmentTest {

    @Test
    public void testPointTest() {
        Point start = new Point(0, 0);
        Point end = new Point(10, 0);
        Segment s = new Segment(start, end);

        assertEquals(Edge.POINT_LEFT, s.pointTest(new Point(5, 5)));
        assertEquals(Edge.POINT_RIGHT, s.pointTest(new Point(5, -5)));
        assertEquals(Edge.POINT_ONEDGE, s.pointTest(new Point(5, 0)));
        assertEquals(Edge.POINT_BEFORE, s.pointTest(new Point(-1, 0)));
        assertEquals(Edge.POINT_BEHIND, s.pointTest(new Point(11, 0)));
    }

    @Test
    public void testIntersection() {
        Segment s1 = new Segment(0, 0, 10, 10);
        Segment s2 = new Segment(0, 10, 10, 0);
        
        Point intersection = s1.intersect(s2);
        assertNotNull(intersection);
        assertEquals(5.0f, intersection.getX(), 0.0001f);
        assertEquals(5.0f, intersection.getY(), 0.0001f);

        Segment s3 = new Segment(0, 0, 1, 1);
        Segment s4 = new Segment(2, 2, 3, 3);
        assertNull(s3.intersect(s4)); // Parallel and not overlapping
    }

    @Test
    public void testGradient() {
        Segment s1 = new Segment(0, 0, 1, 0); // 0 degrees
        assertEquals(0.0f, s1.gradient(), 0.0001f);

        Segment s2 = new Segment(0, 0, 0, 1); // 90 degrees = pi/2
        assertEquals((float)Math.PI / 2.0f, s2.gradient(), 0.0001f);
    }

    @Test
    public void testClipping() {
        // Segment from (-5, 5) to (15, 5) clipped to (0, 0) to (10, 10)
        float[] result = Segment.clipping(-5, 5, 15, 5, 0, 0, 10, 10);
        assertNotNull(result);
        assertEquals(0, result[0], 0.0001f);
        assertEquals(5, result[1], 0.0001f);
        assertEquals(10, result[2], 0.0001f);
        assertEquals(5, result[3], 0.0001f);
    }
}
