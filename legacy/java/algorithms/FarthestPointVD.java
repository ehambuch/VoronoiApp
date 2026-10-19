package algorithms;

import algorithms.*;
import geometry.*;
import java.util.*;

/**
 * berechnet das Farthest-point Voronoidiagramm mittels oberer konvexer H&uuml;lle in 3D
 *
 * @author Eric Hambuch
 * @version 1.0 (1.9.2000)
 * @see KonvexeHuelle3D
 */
public class FarthestPointVD extends AbstractGeomAlgorithmus {

	/* Hilfsklasse f&uuml;r 3D-Punkt mit Verbindung zu 2D-Punkt */
	private class HelpPunkt3D extends Punkt3D {
			Punkt punkt2d;
			HelpPunkt3D(Punkt p) {
				/* Projektion auf Paraboloid */
				super(p.gibX(),p.gibY(),p.gibX()*p.gibX()+p.gibY()*p.gibY());
				punkt2d = p;
			}
	}

	public FarthestPointVD() { }

	public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException {
		GeomObjektMenge segmente = new GeomObjektMenge();
		if(punkte.size() == 2) {
			/* Spezialfall... einfach ne Gerade */
			Punkt p1 = (Punkt)punkte.elementAt(0);
			Punkt p2 = (Punkt)punkte.elementAt(1);
			Punkt mittelp = new Punkt((p1.gibX()+p2.gibX())/2,(p1.gibY()+p2.gibY())/2);
			segmente.add(new Gerade(mittelp,(p2.gibY()-p1.gibY()),-(p2.gibX()-p1.gibX())));
		}
		else if(punkte.size() >=3) {
			/* erstmal die Farthest-Point-Delaunaytriangulation als Projektion der oberen konvexen Hülle konstruieren */
			GeomObjektMenge delau = farthestDelaunay(punkte);
			if(delau.size() >= 1) {
				/* nun aus dem dualen Graphen zur Delaunay-Triangulation das VD berechnen */
				Enumeration enum = delau.elements();
				while(enum.hasMoreElements()) {
					((DelauDreieck)enum.nextElement()).besucht = false;
				}
				berechneVoronoi((DelauDreieck)delau.elementAt(0),segmente);
			}
		}
		return segmente;
	}

	private GeomObjektMenge farthestDelaunay(PunktMenge punkte) throws AlgorithmusException {
		GeomObjektMenge delau = new GeomObjektMenge();

			if(punkte.size() == 3) {
				delau.add(new DelauDreieck((Punkt)punkte.elementAt(0),(Punkt)punkte.elementAt(1),(Punkt)punkte.elementAt(2)));
			} else if(punkte.size() > 3) {
				PunktMenge punkte3d = new PunktMenge();
				Enumeration enum = punkte.elements();
				while(enum.hasMoreElements()) {
					Punkt p = (Punkt)enum.nextElement();
					/* Punkte auf Paraboloid projezieren */
					Punkt3D p3d = new HelpPunkt3D(p);
					punkte3d.add(p3d);
				}

				KonvexeHuelle3D konv3d = new KonvexeHuelle3D();
				GeomObjektMenge dreiecke3d = konv3d.berechneAusPunktMenge(punkte3d);

				/* nun die Dreiecke bestimmen, die zur oberen Huelle gehören -> s. O'Rourke */
				enum = dreiecke3d.elements();
				while(enum.hasMoreElements()) {
					Dreieck3D d3d = (Dreieck3D)enum.nextElement();
					HelpPunkt3D a = (HelpPunkt3D)d3d.gibPunkt1();
					HelpPunkt3D b = (HelpPunkt3D)d3d.gibPunkt2();
					HelpPunkt3D c = (HelpPunkt3D)d3d.gibPunkt3();

					/* Richtung der z-Normalen auf das Dreieck (KonvexeHuelle3D liefert die Dreiecke schon richtig orientiert!)*/
					if(((b.gibX() - a.gibX()) * (c.gibY() - a.gibY())
						- (b.gibY() - a.gibY()) * (c.gibX() - a.gibX())) > 0) {
						/* ist sichtbar von oben */
						delau.add(new DelauDreieck(a.punkt2d,b.punkt2d,c.punkt2d));
					}
				}
				/* nun die Delaunay-Dreiecke verknüpfen, damit z.B. Voronoialgorithmus damit arbeiten kann...*/
				Object[] delaus = delau.toArray();
				int i,j;
				for(i=0;i<delaus.length;i++) {
					DelauDreieck d1 = (DelauDreieck)delaus[i];
					for(j=i+1;j<delaus.length;j++) {
						DelauDreieck d2 = (DelauDreieck)delaus[j];
						if(d1.verbinde(d2)) d2.verbinde(d1);
					}
				}
			}
		return delau;
	}
	/* aus der Klasse Voronoi - leicht abgeaendert */
	private void berechneVoronoi(DelauDreieck dreieck, GeomObjektMenge kanten) {
			if(dreieck != null) {
				dreieck.besucht = true;
				Punkt p1 = dreieck.gibPunkt1();
				Punkt p2 = dreieck.gibPunkt2();
				Punkt p3 = dreieck.gibPunkt3();
				/* Schnittpunkt der Bisektoren im Dreieck konstruieren */
				Punkt mittelp = bisektorenSchnittpunkt(dreieck);
				Gerade g1=null, g2=null, g3=null;
				DelauDreieck nachbar;
				nachbar = dreieck.nachbar12;
				if(nachbar == null) {
					/* also unbeschränkte Voronoiregion: */
					// Problem: die Richtung der Halbgerade muss bestimmt werden, diese darf nicht nach
					// "innen" laufen, sondern muss nach "aussen" gehen !
					Punkt p4 = new Punkt((p1.gibX()+p2.gibX())/2,(p1.gibY()+p2.gibY())/2);
					g1 = new Halbgerade(mittelp, p4);
					// wir muessen nochmal mit der dreiecksFlaeche multipl, weil wir in unseren Dreiecken
					// die orientierung nicht festgelegt haben !

					/* fuer farthest-point muessen wir alles umdrehen, d.h. Kanten muessen in entgegengesetze
					   Richtung laufen, da unser Delaunay-Kreis ja alle Punkte umschliesst (und nicht leer ist) */
					if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p1,p2,mittelp) > 0.0) {
						/* schneidet nicht die Kante -> Richtung umdrehen */
						g1.setzeSteigung(-g1.gibSteigungX(),-g1.gibSteigungY());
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
					if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p2,p3,mittelp) > 0.0) {
						g2.setzeSteigung(-g2.gibSteigungX(),-g2.gibSteigungY());
					}
				} else if(!nachbar.besucht) {
					Punkt mittelp2 = bisektorenSchnittpunkt(nachbar);
					g2 = new Segment(mittelp, mittelp2);
				}
				nachbar = dreieck.nachbar31;
				if(nachbar == null) {
					Punkt p4 = new Punkt((p3.gibX()+p1.gibX())/2,(p3.gibY()+p1.gibY())/2);
					g3 = new Halbgerade(mittelp, p4);
					if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p3,p1,mittelp) > 0.0) {
						g3.setzeSteigung(-g3.gibSteigungX(),-g3.gibSteigungY());
					}
				} else if(!nachbar.besucht) {
					Punkt mittelp2 = bisektorenSchnittpunkt(nachbar);
					g3 = new Segment(mittelp, mittelp2);
				}
				if(g1!=null) kanten.add(g1);
				if(g2!=null) kanten.add(g2);
				if(g3!=null) kanten.add(g3);
				/* und nun Graphen durchlaufen */
				nachbar = dreieck.nachbar12;
				if(nachbar!=null) if(!nachbar.besucht) berechneVoronoi(nachbar, kanten);
				nachbar = dreieck.nachbar23;
				if(nachbar!=null) if(!nachbar.besucht) berechneVoronoi(nachbar, kanten);
				nachbar = dreieck.nachbar31;
				if(nachbar!=null) if(!nachbar.besucht) berechneVoronoi(nachbar, kanten);
			}
		}
		/**
		 * berechnet den Schnittpunkt des Bisektoren der Dreiecksseiten (=Mittelpunkt des Umkreises)
		 */
		private Punkt bisektorenSchnittpunkt(Dreieck d) {
			return new Kreis(d.gibPunkt1(),d.gibPunkt2(),d.gibPunkt3()).gibMittelpunkt();
	}

	public String getName() { return "Farthest-point"; }
	public String getDescription() { return "Farthest-point Voronoidiagramm mittels konvexer Hülle in 3D"; }
}