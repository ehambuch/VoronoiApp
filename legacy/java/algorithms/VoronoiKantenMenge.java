package algorithms;

import geometry.*;
import algorithms.*;
import java.util.*;

/** berechnet das Voronoi-Diagramm mittels dualer Delaunay-Triangulation.
 * Es d&uuml;rfen nicht mehr als 3 Punkte kolinear sein!
 * Es wird jedoch eine Menge von VoronoiRegionen mit VoronoiKanten zurueckgegeben!
 * (notwendig, z.B. fuer farthest-color-Berechnung)
 *
 * @author Eric Hambuch
 * @version 1.0 (2.10.2000)
 * @see Delaunay
 * @see VoronoiKante
 */
public class VoronoiKantenMenge extends AbstractGeomAlgorithmus
{
	/**
	 * berechnet aus einer gegebenen PunktMenge ein Voronoidiagramm mittels Delaunay-Triangulation
	 *
	 * @param PunktMenge punkte
	 * @return GeomObjektMenge Menge aus VoronoiKanten
	 *
	 * @see Delaunay
	 */
    public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException
    {
		GeomObjektMenge delaunay = new Delaunay2().berechneAusPunktMenge(punkte);
		GeomObjektMenge segmente = new GeomObjektMenge();
		if(punkte.size() == 2) {
			/* Spezialfall... einfach ne Gerade */
			Punkt p1 = (Punkt)punkte.elementAt(0);
			Punkt p2 = (Punkt)punkte.elementAt(1);
			Punkt mittelp = new Punkt((p1.gibX()+p2.gibX())/2,(p1.gibY()+p2.gibY())/2);
			Gerade g=new Gerade(mittelp,(p2.gibY()-p1.gibY()),-(p2.gibX()-p1.gibX()));
			VoronoiKante vk = new VoronoiKante();
			vk.punktlinks = p1;
			vk.punktrechts = p2; // so richtig rum ??
			vk.kante = g;
			segmente.add(vk);
		}
		else if(punkte.size() >=3) {
			/* nun aus dem dualen Graphen zur Delaunay-Triangulation das VD berechnen */
			Enumeration enum = delaunay.elements();
			while(enum.hasMoreElements()) {
				((DelauDreieck)enum.nextElement()).besucht = false;
			}
			berechneVoronoi((DelauDreieck)delaunay.elementAt(0),segmente);
			System.out.println("Voronoi fertig"+segmente.size());
		}
	    return segmente;
    }

	/**
	 * berechnet aus einer verkn&uuml;pften Menge von <VAR>DelauDreiecken</VAR> alle Segmente/Halbgeraden des
	 * dazugeh&ouml;rigen Voronoidiagramms. Das Flag <VAR>besucht</VAR> mu&szlig; zuvor in allen DelauDreiecken
	 * zur&uuml;ckgesetzt werden!
	 *
	 * @param DelauDreieck dreieck das erste Dreieck, alle andere sind dar&uuml;ber verkn&uuml;pft
	 * @param GeomObjektMenge kanten neu initialisierte Menge, in die die Segmente oder Halbgeraden gespeichert werden
	 *
	 * @see DelauDreieck
	 * @see Delaunay
	 */
    void berechneVoronoi(DelauDreieck dreieck, GeomObjektMenge kanten) {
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
				if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p1,p2,mittelp) < 0.0) {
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
				if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p2,p3,mittelp) < 0.0) {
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
				if(dreieck.dreiecksFlaeche()*Dreieck.dreiecksFlaeche(p3,p1,mittelp) < 0.0) {
					g3.setzeSteigung(-g3.gibSteigungX(),-g3.gibSteigungY());
				}
			} else if(!nachbar.besucht) {
				Punkt mittelp2 = bisektorenSchnittpunkt(nachbar);
				g3 = new Segment(mittelp, mittelp2);
			}
			if(g1!=null) {
				VoronoiKante vk = new VoronoiKante();
				vk.kante=g1;
				vk.punktlinks=p1;
				vk.punktrechts=p2;  // richtig orientiert ?
				kanten.add(vk);
			}
			if(g2!=null) {
				VoronoiKante vk = new VoronoiKante();
				vk.kante=g2;
				vk.punktlinks=p1;
				vk.punktrechts=p2;
				kanten.add(vk);
			}
			if(g3!=null) {
				VoronoiKante vk = new VoronoiKante();
				vk.kante=g3;
				vk.punktlinks=p1;
				vk.punktrechts=p2;
				kanten.add(vk);
			}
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
    public String getName()
    {
	return "Voronoi";
    }
    public String getDescription()
    {
	return "Voronoidiagramm mittels dualer Delaunay-Triangulation";
    }
}
