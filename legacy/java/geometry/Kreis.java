package geometry;

import geometry.*;
import java.awt.*;

public class Kreis extends GeomObjekt
{
	private Punkt mittelpunkt;
	private double radius;

	/**
	 * erzeugt einen neuen Kreis mit gegebenem Mittelpunkt und Radius.
	 *
	 * @param Punkt mittelpunkt der Mittelpunkt des Kreises
	 * @param double radius der Radius
	 */
	public Kreis(Punkt mittelpunkt, double radius)
	{
		this.mittelpunkt=mittelpunkt;
		this.radius=radius;
	}
	/**
	 * erzeugt einen neuen Kreis, der durch drei Punkte eindeutig bestimmt ist
	 * (diese duerfen nicht kolinear sein!)
	 *
	 * @param Punkt a, b, c
	 */
	public Kreis(Punkt a, Punkt b, Punkt c)
	{
		double u = ((a.gibX()-b.gibX())*(a.gibX()+b.gibX()) + (a.gibY()-b.gibY())*(a.gibY()+b.gibY())) / 2.0;
		double v = ((b.gibX()-c.gibX())*(b.gibX()+c.gibX()) + (b.gibY()-c.gibY())*(b.gibY()+c.gibY())) / 2.0;
		double den = (a.gibX()-b.gibX())*(b.gibY()-c.gibY()) - (b.gibX()-c.gibX())*(a.gibY()-b.gibY());
		if ( den==0.0 ) { // oops, degenerate case
			mittelpunkt = a;
			radius =Double.POSITIVE_INFINITY;
		} else {
		    mittelpunkt =  new Punkt((u*(b.gibY()-c.gibY()) - v*(a.gibY()-b.gibY())) / den,
		                                 (v*(a.gibX()-b.gibX()) - u*(b.gibX()-c.gibX())) / den);
		    radius = mittelpunkt.distanz(a);
		}
	}

	public void setzeMittelpunkt(Punkt mittelpunkt) {
		this.mittelpunkt = mittelpunkt;
	}
	public void setzeRadius(double radius) {
		this.radius=radius;
	}
	public Punkt gibMittelpunkt() { return mittelpunkt; }
	public double gibRadius() { return radius; }

	public void zeichne(Graphics g)
	{
		g.setColor(farbe.gibColor());
		g.drawOval((int)(mittelpunkt.gibX()-radius),(int)(mittelpunkt.gibY()-radius),(int)(radius*2),(int)(radius*2));
	}

	public boolean punktInKreis(Punkt p) {
		if(mittelpunkt.distanz(p) < radius) return true;
		return false;
	}
}