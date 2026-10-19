package algorithms;

import geometry.*;

/**
 *  Hilfsklasse f&uuml;r Algorithmen in R<SUP>3</SUP>
 */

class Dreieck3D extends GeomObjekt
{
	private Punkt3D punkt1;
	private Punkt3D punkt2;
	private Punkt3D punkt3;


    // NUR ZU DEBUG-ZWECKEN
    private static int nrcounter=0;
    public int id;

	/* und Dreiecke verknuepfen */
    Dreieck3D nachbar12, nachbar23, nachbar31;

	Dreieck3D(Punkt3D p1, Punkt3D p2, Punkt3D p3) {
		punkt1 = p1;
		punkt2 = p2;
		punkt3 = p3;

		// DEBUG
	 	Dreieck3D.nrcounter++;
	 	id = nrcounter;
	}

	Punkt3D gibPunkt1() { return punkt1; }
	Punkt3D gibPunkt2() { return punkt2; }
	Punkt3D gibPunkt3() { return punkt3; }

	void setzePunkt1(Punkt3D p) { punkt1=p; }
	void setzePunkt2(Punkt3D p) { punkt2=p; }
	void setzePunkt3(Punkt3D p) { punkt3=p; }

	public void zeichne(java.awt.Graphics g) {
		/* primitive 3D-Projektion */
		double cosa = 0.8660254; // bei 30 Grad
		double sina = 0.5;
		g.setColor(farbe.gibColor());
		int x1,y1,x2,y2,x3,y3;
		x1 = (int)(punkt1.gibX()-punkt1.gibZ()*cosa);
		y1 = (int)(punkt1.gibY()-punkt1.gibZ()*sina);
		x2 = (int)(punkt2.gibX()-punkt2.gibZ()*cosa);
		y2 = (int)(punkt2.gibY()-punkt2.gibZ()*sina);
		x3 = (int)(punkt3.gibX()-punkt3.gibZ()*cosa);
		y3 = (int)(punkt3.gibY()-punkt3.gibZ()*sina);
		g.drawLine(x1,y1,x2,y2);
		g.drawLine(x2,y2,x3,y3);
		g.drawLine(x3,y3,x1,y1);
	}
	double dreiecksFlaeche() {
		double ax = punkt1.gibX();
		double ay = punkt1.gibY();
		double az = punkt1.gibZ();
		double bx = punkt2.gibX();
		double by = punkt2.gibY();
		double bz = punkt2.gibZ();
		double cx = punkt3.gibX();
		double cy = punkt3.gibY();
		double cz = punkt3.gibZ();

		/* Determinante berechnen */
		double fl=ax*by*cz+bx*cy*az+cx*ay*bz-cx*by*az-ax*cy*bz-bx*ay*cz;
		if(fl == 0) {
			/* Dreieck liegt in R2, also det=0! */
			/* prüfen Dreieck in z-Flaeche */
			fl = Dreieck.dreiecksFlaeche(new Punkt(ax,ay), new Punkt(bx,by), new Punkt(cx,cy));
			if(fl == 0) {
				// nein, also x-Flaeche
				fl = Dreieck.dreiecksFlaeche(new Punkt(ay,az), new Punkt(by,bz), new Punkt(cy,cz));
				if(fl == 0) {
					fl = Dreieck.dreiecksFlaeche(new Punkt(ax,az), new Punkt(bx,bz), new Punkt(cx,cz));
				}
			}
		}
		return fl;
	}

	public String toString() {
		return (String)punkt1.toString()+"-"+punkt2.toString()+"-"+punkt3.toString();
	}
}