package de.hambuch.voronoiapp.geometry;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CircleTest {

    @Test
    public void testPointInCircle() {
        Point center = new Point(0, 0);
        Circle c = new Circle(center, 5.0f);

        assertEquals(Circle.INCIRCLE, c.pointInCircle(new Point(0, 0)));
        assertEquals(Circle.INCIRCLE, c.pointInCircle(new Point(3, 3)));
        assertEquals(Circle.ONCIRCLE, c.pointInCircle(new Point(5, 0)));
        assertEquals(Circle.OUTOFCIRCLE, c.pointInCircle(new Point(6, 0)));
    }

    @Test
    public void testThreePointConstructor() {
        Point a = new Point(1, 0);
        Point b = new Point(0, 1);
        Point c = new Point(-1, 0);
        
        Circle circle = new Circle(a, b, c);
        
        assertEquals(0.0f, circle.getCenter().getX(), 0.0001f);
        assertEquals(0.0f, circle.getCenter().getY(), 0.0001f);
        assertEquals(1.0f, circle.getRadius(), 0.0001f);
    }
}
