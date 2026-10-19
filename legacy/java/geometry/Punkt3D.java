package geometry;

import geometry.Punkt;

/**
 * enth&auml;lt einen dreidimensionalen Punkt
 *
 * @author Eric Hambuch
 * @version 1.0 (10.8.2000
 */
public class Punkt3D extends Punkt
{
    protected double z;
    public Punkt3D()
    {
	super();
	z=0.0;
    }
    public Punkt3D(double x, double y, double z)
    {
	super(x,y);
	this.z=z;
    }
    public double gibZ() { return z; }
    public void setzeZ(double z) { this.z=z; }
    /**
     * berechnet die euklidsche Distanz zu einem anderen Punkt in R<SUP>3</SUP>
     *
     * @param Punkt3D p der weitere Punkt
     * @return double die Distanz
     */
    public double distanz(Punkt3D p)
    {
	double dx = p.gibX()-x;
	double dy = p.gibY()-y;
	double dz = p.gibZ()-z;
	return Math.sqrt(dx*dx+dy*dy+dz*dz);
    }
    public String toString()
    {
	return (String)"("+x+","+y+","+z+")";
    }
}
