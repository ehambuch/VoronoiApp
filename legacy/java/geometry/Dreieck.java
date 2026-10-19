package geometry;

import geometry.*;

/** stellt ein Dreieck in R<SUP>2</SUP> dar, welches durch drei Punkte gegeben ist.
 * Die Orientierung der Punkte kann beliebig sein.
 *
 * @author Eric Hambuch
 * @version 1.0 (18.8.2000)
 * @see GeomObjekt
 */
public class Dreieck extends GeomObjekt {
	private Punkt punkt1;
	private Punkt punkt2;
	private Punkt punkt3;

	public Dreieck(Punkt p1, Punkt p2, Punkt p3) {
	punkt1 = p1;
	punkt2 = p2;
	punkt3 = p3;
	}

	public void setzePunkt1(Punkt p) { punkt1 = p; }
	public Punkt gibPunkt1() { return punkt1; }
	public void setzePunkt2(Punkt p) { punkt2 = p; }
	public Punkt gibPunkt2() { return punkt2; }
	public void setzePunkt3(Punkt p) { punkt3 = p; }
	public Punkt gibPunkt3() { return punkt3; }

    public void zeichne(java.awt.Graphics g) {
		g.setColor(farbe.gibColor());
		g.drawLine((int)punkt1.gibX(),(int)punkt1.gibY(),(int)punkt2.gibX(),(int)punkt2.gibY());
		g.drawLine((int)punkt2.gibX(),(int)punkt2.gibY(),(int)punkt3.gibX(),(int)punkt3.gibY());
		g.drawLine((int)punkt3.gibX(),(int)punkt3.gibY(),(int)punkt1.gibX(),(int)punkt1.gibY());
	}
	/**
	 * pr&uuml;ft, ob ein Punkt <VAR>p</VAR> innerhalb des Dreiecks liegt.
	 *
	 * @param Punkt p
	 * @return boolean Punkt innerhalb des Dreiecks oder nicht.
	 */
	public boolean punktInDreieck(Punkt p) {
		/* ist der Punkt p innerhalb des Dreiecks ?
	       ja, wenn Punkt jedesmal links von den Seiten liegt */
		double d1=dreiecksFlaeche(punkt1,punkt2,p);
		double d2=dreiecksFlaeche(punkt2,punkt3,p);
		double d3=dreiecksFlaeche(punkt3,punkt1,p);
		if(d1 >0.0 && d2 >0.0 && d3 > 0.0) return true;
		if(d1 <0.0 && d2 <0.0 && d3 < 0.0) return true; // notwendig, weil Orientierung der Punkte nicht festgelegt!
		return false;
	}
	/**
	 * berechnet die vorzeichenbehaftete Flaeche des Dreickes (p,q,r).
	 * = 0.5*det(p1,p2,1, q1,q2,1, r1,r2,1). Hiermit l&auml;&szlig;t sich auch testen, ob
	 * der Punkt <VAR>r</VAR> links oder rechts von <VAR>p-q</VAR> liegt.
	 *
	 * @param Punkt p
	 * @param Punkt q
	 * @param Punkt r
	 * @return double vorzeichenbehaftete Fl&auml;che des Dreiecks
	 */
	public static double dreiecksFlaeche(Punkt p, Punkt q, Punkt r) {
		return ((r.gibX()-p.gibX())*(r.gibY()+p.gibY())+
				(q.gibX()-r.gibX())*(q.gibY()+r.gibY())+
				(p.gibX()-q.gibX())*(p.gibY()+q.gibY()))/2.0;
	}
	/**
	 * berechnet die vorzeichenbehaftete Fl&auml;che dieses Dreiecks.
	 *
	 * @return double Dreiecksfl&auml;che mit Vorzeichen
	 */
	public double dreiecksFlaeche() {
		return dreiecksFlaeche(punkt1,punkt2,punkt3);
	}
	public boolean equals(Object o) {
		if(o instanceof Dreieck) {
			Punkt p1 =((Dreieck)o).gibPunkt1();
			Punkt p2 =((Dreieck)o).gibPunkt2();
			Punkt p3 =((Dreieck)o).gibPunkt3();
			if(punkt1.equals(p1) && punkt2.equals(p2) && punkt3.equals(p3)) return true;
			if(punkt1.equals(p2) && punkt2.equals(p1) && punkt3.equals(p3)) return true;
			if(punkt1.equals(p2) && punkt2.equals(p3) && punkt3.equals(p1)) return true;
			if(punkt1.equals(p1) && punkt2.equals(p3) && punkt3.equals(p2)) return true;
			if(punkt1.equals(p3) && punkt2.equals(p1) && punkt3.equals(p2)) return true;
			if(punkt1.equals(p3) && punkt2.equals(p2) && punkt3.equals(p3)) return true;
		}
		return false;
	}
	public String toString() {
		return (String)"Dreieck "+punkt1+","+punkt2+","+punkt3;
	}
}