package de.hambuch.voronoiapp.geometry;

import org.junit.Test;
import static org.junit.Assert.*;

public class TriangleTest {

    @Test
    public void testArea() {
        Point a = new Point(0, 0);
        Point b = new Point(2, 0);
        Point c = new Point(0, 2);
        Triangle t = new Triangle(a, b, c);
        
        // Signed area: ((0-0)*(0+0) + (2-0)*(0+2) + (0-2)*(2+0)) / 2 = (0 + 4 - 4) / 2 = 0? 
        // Wait, the formula in Triangle.java:
        // ((r.getX() - p.getX()) * (r.getY() + p.getY()) +
        //  (q.getX() - r.getX()) * (q.getY() + r.getY()) +
        //  (p.getX() - q.getX()) * (p.getY() + q.getY())) / 2.0;
        // p=(0,0), q=(2,0), r=(0,2)
        // ((0-0)*(2+0) + (2-0)*(0+2) + (0-2)*(0+0)) / 2 = (0 + 4 + 0) / 2 = 2.0
        assertEquals(2.0, t.area(), 0.0001);
    }

    @Test
    public void testPointInTriangle() {
        Point a = new Point(0, 0);
        Point b = new Point(4, 0);
        Point c = new Point(0, 4);
        Triangle t = new Triangle(a, b, c);

        assertEquals(Triangle.INTRIANGLE, t.pointInTriangle(new Point(1, 1)));
        assertEquals(Triangle.ONTRIANGLE, t.pointInTriangle(new Point(0, 0)));
        assertEquals(Triangle.ONTRIANGLE, t.pointInTriangle(new Point(2, 0)));
        assertEquals(Triangle.ONTRIANGLE, t.pointInTriangle(new Point(2, 2)));
        assertEquals(Triangle.OUTOFTRIANGLE, t.pointInTriangle(new Point(5, 5)));
        assertEquals(Triangle.OUTOFTRIANGLE, t.pointInTriangle(new Point(-1, -1)));
    }
    
    @Test
    public void testCounterclock() {
        Point a = new Point(0, 0);
        Point b = new Point(0, 4);
        Point c = new Point(4, 0);
        Triangle t = new Triangle(a, b, c);
        
        // This triangle is clockwise, area should be negative
        assertTrue(t.area() < 0);
        
        t.counterclock();
        
        // Now it should be counter-clockwise
        assertTrue(t.area() > 0);
    }
}
