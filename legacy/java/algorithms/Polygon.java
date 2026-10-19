/* Testklasse fuer Polygon aus Segmente!*/

package algorithms;

import java.awt.*;
import geometry.*;
import java.util.*;

class Polygon extends GeomObjekt {
	private GeomObjektMenge segmente; /* Segmente des Polygons */

	public Polygon() {
		segmente = new GeomObjektMenge();
	}
	public Polygon(GeomObjektMenge punkte) {
		segmente = new GeomObjektMenge();
		if(punkte.size() > 1) {
			Enumeration enum = punkte.elements();
			Punkt p1 = (Punkt)enum.nextElement();
			Punkt perster = p1;
			while(enum.hasMoreElements()) {
				Punkt p2 = (Punkt)enum.nextElement();
				segmente.add(new Segment(p1,p2));
				p1=p2;
			}
			segmente.add(new Segment(p1,perster));
		}
	}

	public void setzeSegmente(GeomObjektMenge p) {
		segmente=p;
	}
	public GeomObjektMenge gibSegmente() {
		return segmente;
	}

	public boolean punktInPolygon(Punkt p) {
		Halbgerade h = new Halbgerade(p, new Punkt(100000.0,0)); /* Halbgerade bis +infinity ziehen */
		// Schnitte testen -> hier sogar fuer beliebige Polygone impl.!
		Enumeration enum = segmente.elements();
		int schnitte =0;
		while(enum.hasMoreElements()) {
			Segment seg = (Segment)enum.nextElement();
			if(seg.schnittPunkt(h) != null) schnitte++;
		}
		if((schnitte % 2) == 1) return true;
		return false;
	}
	public boolean schnittPolygon(Segment s) {
		return false;
	}


	/* berechne Vereinigung der Polygone */

	public Polygon union(Polygon mitpoly) {
		return null;
	}

	/* Berechnet Polygon(1) \ mitpoly(2), also mengendifferenz

	   Implementierung nur fuer konvexe Polygone!*/
	public Polygon minus(Polygon mitpoly) {
		GeomObjektMenge segs2 = mitpoly.gibSegmente();
		GeomObjektMenge diffpoly = new GeomObjektMenge();
		/* ersteinmal nehmen wir alle Kanten aus Polygon1 in unser neues Polygon auf !*/
		Enumeration enum1 = segmente.elements();
		while(enum1.hasMoreElements()) {
			Segment seg1 = (Segment)enum1.nextElement();
			/* nun löschen wir alle Kanten von Poly1 heraus, die sich vollständig in Poly2 befinden */
			if(mitpoly.punktInPolygon(seg1.gibStartpunkt()) && mitpoly.punktInPolygon(seg1.gibEndpunkt())) {
			}
			else
			{
				diffpoly.add(seg1);
			}
	 	}
	 	/* dann nehmen wir alle Kanten aus Poly2 auf, die vollständig in Poly1 liegen */
	 	Enumeration enum2 = segs2.elements();
	 	while(enum2.hasMoreElements()) {
			Segment seg2 = (Segment)enum2.nextElement();
			if(punktInPolygon(seg2.gibStartpunkt()) && punktInPolygon(seg2.gibEndpunkt())) {
				diffpoly.add(seg2);
			}
		}
		/* nun testen wir auf Schnittpunkte */
		// unvollendet....


		// das ist alt hier...
		/* Wir testen jetzt einfach jede Kante gegen jede !*/
		enum1 = diffpoly.elements();
		while(enum1.hasMoreElements()) {
			Segment seg1 = (Segment)enum1.nextElement();
			Enumeration enum2 = segs2.elements();
			while(enum2.hasMoreElements()) {
				Segment seg2 = (Segment)enum2.nextElement();
				Punkt schnitt = seg1.schnittPunkt(seg2);
				Punkt p1 = seg2.gibStartpunkt();
				Punkt p2 = seg2.gibEndpunkt();
				boolean drin1 = punktInPolygon(p1);
				boolean drin2 = punktInPolygon(p2);
				/* 1. Fall: kein Schnitt */
				if(schnitt == null) {
					/* 1a) Segment 2 liegt vollständig in Polygon1 -> aufnehmen */
					if(drin1 && drin2) {
						diffpoly.add(seg2);
					} else if(!drin1 && !drin2) {
						/* liegt ganz ausserhalb -> interessiert hier nicht */
					} else {
						System.err.println("Schnittfehler: "+seg1+seg2);
					}
				} else {
				/* 2. Fall: Schnitt existiert */
					if(!drin1 && drin2) diffpoly.add(new Segment(schnitt,p2));
					if(drin1 && !drin2) diffpoly.add(new Segment(p1,schnitt));
					if(drin1 && drin2) System.err.println("Schnittfehler2: "+seg1+seg2);
					if(!drin1 && !drin2) {
						/* dann gibt es 2 schnittPunkte ... */
						System.err.println("Sonderfall");
					}
				}
			}
		}
		Polygon neupoly = new Polygon();
		neupoly.setzeSegmente(diffpoly);
		return neupoly;
	}


	private void sortierenX(Object[] punkte)
	    {
			// einfacher Bubblesort ;-))
			boolean fertig = false;
			while(!fertig)
			{
				fertig=true;
				int i;
				for(i=0;i<punkte.length-1;i++)
				{
					Punkt p1 = (Punkt)punkte[i];
					Punkt p2 = (Punkt)punkte[i+1];
					if(p1.gibX() > p2.gibX())
					{
						punkte[i+1]=p1;
						punkte[i]=p2;
						fertig=false;
					}
				}
			}
	}
	public void zeichne(Graphics g) {
		// Farbe setzen ...
		Enumeration enum = segmente.elements();
		while(enum.hasMoreElements()) {
			GeomObjekt o = (GeomObjekt)enum.nextElement();
			o.zeichne(g);
		}
	}
}