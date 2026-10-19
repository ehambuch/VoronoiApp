package algorithms;

import algorithms.*;
import geometry.*;
import java.util.*;

/**
 * berechnet Voronoidiagramme der Ordnung zwei mittels konvexer H&uuml;lle in 3D.
 * Einfache Implementierung: Laufzeit O(n<SUP>3</SUP>)
 *
 * @author Eric Hambuch
 * @version 1.0 (5.9.2000)
 */

 // PROBLEM: es gibt bei k>=2 sowohl far, als auch near-Kanten. Diese muessen bei Aufbau des Voronoidiagramms
 // besonders beachtet werden !!
public class Voronoi_Ordnung_2 extends AbstractGeomAlgorithmus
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

	public Voronoi_Ordnung_2() { }

	public GeomObjektMenge berechneAusPunktMenge(PunktMenge pm) throws AlgorithmusException {
		PunktMenge punkte3d = new PunktMenge();
		Object[] punkte = pm.toArray();
		int i,j;
		double xsum,ysum,zsum,x,y;
		for(i=0;i<punkte.length;i++) {
			x = ((Punkt)punkte[i]).gibX();
			y = ((Punkt)punkte[i]).gibY();
			zsum = x*x+y*y;
			xsum = x; ysum=y;
			for(j=i+1;j<punkte.length;j++) {
				x = ((Punkt)punkte[j]).gibX();
				y = ((Punkt)punkte[j]).gibY();
				/* und Punkt berechnen (Durchschnitt der Punkte auf Paraboloid projezieren */
				HelpPunkt3D hp = new HelpPunkt3D((xsum+x)/2,(ysum+y)/2,(zsum+x*x+y*y)/2);
				if(!punkte3d.contains(hp)) punkte3d.add(hp); //?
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

		if(delaunay.size() > 0) berechneVoronoi((DelauDreieck)delaunay.elementAt(0),segmente, pm);
		/*
		enum = delaunay.elements();
		while(enum.hasMoreElements()) {
			DelauDreieck del = (DelauDreieck)enum.nextElement();
			del.besucht = false;
			segmente.add(del);
			del.setzeFarbe(new Farbe(Farbe.FARBE_BLAU));
		}
		new DelauDualGraph().dualerGraph((DelauDreieck)delaunay.elementAt(0), segmente);
*/
		return segmente;
	}

	/* aus der Klasse Voronoi - leicht abgeaendert */
	private void berechneVoronoi(DelauDreieck dreieck, GeomObjektMenge kanten, PunktMenge punkte) {
		if(dreieck != null) {
			dreieck.besucht = true;
			Punkt p1 = dreieck.gibPunkt1();
			Punkt p2 = dreieck.gibPunkt2();
			Punkt p3 = dreieck.gibPunkt3();
			/* Schnittpunkt der Bisektoren im Dreieck konstruieren */
			Punkt mittelp = bisektorenSchnittpunkt(dreieck);
			/* Punkte innerhalb des Kreises zwecks Unterscheidung: far/near-Kante ermitteln:
			   entweder k-1 oder k-2 */
			int punktedrin = punkteinkreis(p1,p2,p3, punkte);
			System.out.println(punktedrin);


			Gerade g1=null, g2=null, g3=null;
			DelauDreieck nachbar;
			nachbar = dreieck.nachbar12;
			if(nachbar == null) {
				/* also unbeschränkte Voronoiregion: */
				/* Problem: die Richtung der Halbgerade muss bestimmt werden, diese darf nicht nach
				 "innen" laufen, sondern muss nach "aussen" gehen ! */
				Punkt p4 = new Punkt((p1.gibX()+p2.gibX())/2,(p1.gibY()+p2.gibY())/2);
				g1 = new Halbgerade(mittelp, p4);
				/* wir muessen nochmal mit der dreiecksFlaeche multipl, weil wir in unseren Dreiecken
				   die Orientierung nicht festgelegt haben ! */
				if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p1,p2,mittelp) > 0.0) {
					/* schneidet nicht die Kante -> Richtung umdrehen */
					//g1.setzeSteigung(-g1.gibSteigungX(),-g1.gibSteigungY());
				}
			} else if(!nachbar.besucht) {
				/* Segment zu Nachbarn einfuegen */
				Punkt mittelp2 = bisektorenSchnittpunkt(nachbar);
				g1 = new Segment(mittelp, mittelp2);
			}
			nachbar = dreieck.nachbar23;
			if(nachbar == null) {
				Punkt p4 = new Punkt((p2.gibX()+p3.gibX())/2,(p2.gibY()+p3.gibY())/2);
				g2 = new Halbgerade(mittelp, p4);
				if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p1,p2,mittelp) > 0.0) {
					//g2.setzeSteigung(-g2.gibSteigungX(),-g2.gibSteigungY());
				}
			} else if(!nachbar.besucht) {
				Punkt mittelp2 = bisektorenSchnittpunkt(nachbar);
				g2 = new Segment(mittelp, mittelp2);
			}
			nachbar = dreieck.nachbar31;
			if(nachbar == null) {
				Punkt p4 = new Punkt((p3.gibX()+p1.gibX())/2,(p3.gibY()+p1.gibY())/2);
				g3 = new Halbgerade(mittelp, p4);
				if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p1,p2,mittelp) > 0.0) {
					//g3.setzeSteigung(-g3.gibSteigungX(),-g3.gibSteigungY());
				}
			} else if(!nachbar.besucht) {
				Punkt mittelp2 = bisektorenSchnittpunkt(nachbar);
				g3 = new Segment(mittelp, mittelp2);
			}
			/* nun pruefen, ob far oder near-Kante */
			if(punktedrin == 1) {
				/* alle Richtungen nochmal umdrehen */
				// STIMMT NOCH NICHT FUER SEGMENTE !!
				if(g1!=null) g1.setzeSteigung(-g1.gibSteigungX(),-g1.gibSteigungY());
				if(g2!=null) g2.setzeSteigung(-g2.gibSteigungX(),-g2.gibSteigungY());
				if(g3!=null) g3.setzeSteigung(-g3.gibSteigungX(),-g3.gibSteigungY());
			}
			if(punktedrin > 1) {
				g1=null; g2=null; g3=null;
			} // ????? scheint irgendwie doch vorzukommen? Warum?
			if(g1!=null) kanten.add(g1);
			if(g2!=null) kanten.add(g2);
			if(g3!=null) kanten.add(g3);

			/* und nun Graphen durchlaufen */
			nachbar = dreieck.nachbar12;
			if(nachbar!=null) if(!nachbar.besucht) berechneVoronoi(nachbar, kanten, punkte);
			nachbar = dreieck.nachbar23;
			if(nachbar!=null) if(!nachbar.besucht) berechneVoronoi(nachbar, kanten, punkte);
			nachbar = dreieck.nachbar31;
			if(nachbar!=null) if(!nachbar.besucht) berechneVoronoi(nachbar, kanten, punkte);
		}
	}
	/**
	 * berechnet den Schnittpunkt des Bisektoren der Dreiecksseiten (=Mittelpunkt des Umkreises)
	 *
	 * @param Dreieck d
	 * @return Punkt Schnittpunkt der Bisektoren
	 */
	private Punkt bisektorenSchnittpunkt(Dreieck d) {
		return new Kreis(d.gibPunkt1(),d.gibPunkt2(),d.gibPunkt3()).gibMittelpunkt();
	}
	/**
	 * ermittelt die Anzahl der Punkt innerhalb eines Kreises
	 *
	 * @param Punkt p1,p2,p3 diese drei Punkte definieren den Kreis
	 * @param PunktMenge punkte
	 * @return int Anzahl der Punkte innerhalb des Kreises
	 *
	 * @see Kreis.punktInKreis
	 */
	private int punkteinkreis(Punkt p1, Punkt p2, Punkt p3, PunktMenge punkte) {
		Kreis kreis = new Kreis(p1,p2,p3);
		int anzahl = 0;
		Enumeration enum = punkte.elements();
		while(enum.hasMoreElements()) {
			Punkt p = (Punkt)enum.nextElement();
			/* wir verhindern mit dieser Abfrage Rechenungenauigkeiten, z.B. dass die Punkte als
			   innerhalb K(p1,p2,p3) identifiziert werden */
			if(p != p1 && p != p2 && p != p3)
				if(kreis.punktInKreis(p)) anzahl++;
		}
		return anzahl;
	}

	public String getName() { return "2-Voronoi"; }

	public String getDescription() { return "Voronoi Ordnung 2 mittels Projektion auf konvexer Hülle in 3D"; }
}