package de.hambuch.voronoiapp.algo;

import org.junit.Test;
import static org.junit.Assert.*;
import de.hambuch.voronoiapp.geometry.Point;
import de.hambuch.voronoiapp.geometry.Region;

public class VoronoiDiagramTest {

    @Test
    public void testRegionGeneration() throws VoronoiException {
        VoronoiDiagram vd = new VoronoiDiagram();
        Point p1 = new Point(0, 0);
        Point p2 = new Point(100, 0);
        Point p3 = new Point(0, 100);
        Point p4 = new Point(100, 100);
        
        vd.insertPoint(p1);
        vd.insertPoint(p2);
        vd.insertPoint(p3);
        vd.insertPoint(p4);
        
        Region r1 = vd.toRegion(p1);
        assertNotNull(r1);
        assertEquals(p1, r1.getKernelPoint());
        
        // For a square, the center is (50, 50). 
        // The Voronoi edges should be on the perpendicular bisectors.
        // For (0,0), it's bounded by x=50 and y=50.
        // It's an open region.
        assertTrue(r1.isOpen());
    }
}
