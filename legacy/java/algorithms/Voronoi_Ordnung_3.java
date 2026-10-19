package algorithms;

import algorithms.*;
import geometry.*;
import java.util.*;

/**
 * berechnet Voronoidiagramme der Ordnung drei mittels konvexer H&uuml;lle in 3D.
 * Einfache Implementierung: Laufzeit O(n<SUP>4</SUP>)
 *
 * @author Eric Hambuch
 * @version 1.0 (5.9.2000)
 */

 // PROBLEM: es gibt bei k>=2 sowohl far, als auch near-Kanten. Diese muessen bei Aufbau des Voronoidiagramms
 // besonders beachtet werden !!
public class Voronoi_Ordnung_3 extends AbstractGeomAlgorithmus
{
	private class HelpPunkt3D extends Punkt3D {
		private Punkt punkt2d;

		private HelpPunkt3D(double x, double y, double z) {
			super(x,y,z);
			punkt2d = new Punkt(x,y);
		}

		public boolean equals(Object o) {
			if(o != null && o instanceof HelpPunkt3D) {
				Punkt p2 = ((HelpPunkt3D)o).punkt2d;
				return punkt2d.equals(p2);
			}
			return false;
		}
	}

	public Voronoi_Ordnung_3() { }

	public GeomObjektMenge berechneAusPunktMenge(PunktMenge pm) throws AlgorithmusException {
		PunktMenge punkte3d = new PunktMenge();
		Object[] punkte = pm.toArray();
		int i,j,k;
		double xsum,ysum,zsum,xsum2,ysum2,zsum2,x,y;
		/* 3er- Teilmengen der Punkte bilden */
		for(i=0;i<punkte.length;i++) {
			x = ((Punkt)punkte[i]).gibX();
			y = ((Punkt)punkte[i]).gibY();
			zsum = x*x+y*y;
			xsum = x; ysum=y;
			for(j=i+1;j<punkte.length;j++) {
				x = ((Punkt)punkte[j]).gibX();
				y = ((Punkt)punkte[j]).gibY();
				xsum2 = xsum + x;
				ysum2 = ysum + y;
				zsum2 = zsum * x*x+y*y;
				for(k=j+1;k<punkte.length;k++) {
					/* und Punkt berechnen (Durchschnitt der Punkte auf Paraboloid projezieren */
					HelpPunkt3D hp = new HelpPunkt3D((xsum2+x)/3,(ysum2+y)/3,(zsum2+x*x+y*y)/3);
					if(!punkte3d.contains(hp)) punkte3d.add(hp);
				}
			}
		}
		/* Konvexe Huelle der Punkte berechnen */
		KonvexeHuelle3D hull3d = new KonvexeHuelle3D();
		GeomObjektMenge dreiecke3d = hull3d.berechneAusPunktMenge(punkte3d);
		GeomObjektMenge delaunay = new GeomObjektMenge();
		/* nun die Dreiecke bestimmen, die zur unteren Huelle gehören -> s. O'Rourke */
		Enumeration enum = dreiecke3d.elements();
		while(enum.hasMoreElements()) {
			Dreieck3D d3d = (Dreieck3D)enum.nextElement();
			HelpPunkt3D a = (HelpPunkt3D)d3d.gibPunkt1();
			HelpPunkt3D b = (HelpPunkt3D)d3d.gibPunkt2();
			HelpPunkt3D c = (HelpPunkt3D)d3d.gibPunkt3();
			/* Richtung der z-Normalen auf das Dreieck (KonvexeHuelle3D liefert die Dreiecke schon richtig orientiert!)*/
			if(((b.gibX() - a.gibX()) * (c.gibY() - a.gibY())
				- (b.gibY() - a.gibY()) * (c.gibX() - a.gibX())) < 0) {
				/* ist sichtbar von unten */
				delaunay.add(new DelauDreieck(a.punkt2d,b.punkt2d,c.punkt2d));
			}
		}
		/* nun die Delaunay-Dreiecke verknüpfen, damit z.B. Voronoialgorithmus damit arbeiten kann...*/
		Object[] delaus = delaunay.toArray();
		for(i=0;i<delaus.length;i++) {
			DelauDreieck d1 = (DelauDreieck)delaus[i];
			for(j=i+1;j<delaus.length;j++) {
				DelauDreieck d2 = (DelauDreieck)delaus[j];
				if(d1.verbinde(d2)) d2.verbinde(d1);
			}
		}
		/* nun aus dem dualen Graphen zur Delaunay-Triangulation das VD berechnen */

	    /* Problem: es gibt near und far-Kanten ...jenachdem, ob k-2 oder k-1 Punkte im Umkreis enthalten sind !! */
		 enum = delaunay.elements();
		while(enum.hasMoreElements()) {
				((DelauDreieck)enum.nextElement()).besucht = false;
		}
		GeomObjektMenge segmente = new GeomObjektMenge();

		if(delaunay.size() > 0) new Voronoi().berechneVoronoi((DelauDreieck)delaunay.elementAt(0),segmente);
		//segmente=delaunay;
		//new DelauDualGraph().dualerGraph((DelauDreieck)delaunay.elementAt(0), segmente);

		return segmente;
	}

	public String getName() { return "3-Voronoi"; }

	public String getDescription() { return "Voronoi Ordnung 3 mittels Projektion auf konvexer Hülle in 3D"; }
}