package geometry;

import geometry.*;
import java.awt.Graphics;

/**
 * enth&auuml;lt einen Punkt in der Ebene
 *
 * @author Eric Hambuch
 * @version 1.0 (10.8.2000)
 */
public class Punkt extends GeomObjekt
{
    protected double x;
    protected double y;

    public Punkt()
    {
	x=0.0; y=0.0;
    }
    public Punkt(double x, double y)
    {
	this.x=x;
	this.y=y;
    }
    public Punkt(double x, double y, Farbe f) {
		this.x=x;
		this.y=y;
		setzeFarbe(f);
	}
    public double gibX() { return x; }
    public double gibY() { return y; }
    public void setzeX(double x) { this.x=x; }
    public void setzeY(double y) { this.y=y; }
    /**
     * berechnet die euklidsche Distanz zu einem anderen Punkt
     *
     * @param Punkt p der zweite Punkt
     * @return double die Distanz der beiden Punkte
     */
    public double distanz(Punkt p)
    {
	double dx = p.gibX() - x;
	double dy = p.gibY() - y;
	return Math.sqrt(dx*dx+dy*dy);
    }
    public void zeichne(java.awt.Graphics g)
    {
		g.setColor(farbe.gibColor());
		g.fillOval((int)x-1,(int)y-1,3,3);
	}
	public boolean equals(Object o) {
		if(o instanceof Punkt) {
			return ((((Punkt)o).gibX() == x) & (((Punkt)o).gibY() == y));
		} else return false;
	}
    public String toString()
    {
	return (String)"("+x+","+y+")";
    }
}
