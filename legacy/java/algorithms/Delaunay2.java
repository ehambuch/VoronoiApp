package algorithms;

import algorithms.*;
import geometry.*;
import java.util.*;


/**
 * berechnet Delaunay-Triangulation in R2 mittels konvexer Huelle in R3
 *
 * @version 1.0 (31.8.2000)
 */
public class Delaunay2 extends AbstractGeomAlgorithmus {

	/* Hilfsklasse f&uuml;r 3D-Punkt mit Verbindung zu 2D-Punkt */
	private class HelpPunkt3D extends Punkt3D {
		private Punkt punkt2d;
		private HelpPunkt3D(Punkt p) {
			/* Projektion auf Paraboloid */
			super(p.gibX(),p.gibY(),p.gibX()*p.gibX()+p.gibY()*p.gibY());
			punkt2d = p;
		}
	}

	public Delaunay2() { }
	public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException {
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

			/* nun die Dreiecke bestimmen, die zur unteren Huelle gehören -> s. O'Rourke */
			enum = dreiecke3d.elements();
			while(enum.hasMoreElements()) {
				Dreieck3D d3d = (Dreieck3D)enum.nextElement();
				HelpPunkt3D a = (HelpPunkt3D)d3d.gibPunkt1();
				HelpPunkt3D b = (HelpPunkt3D)d3d.gibPunkt2();
				HelpPunkt3D c = (HelpPunkt3D)d3d.gibPunkt3();

				/* Richtung der z-Normalen auf das Dreieck (KonvexeHuelle3D liefert die Dreiecke schon richtig orientiert!)*/
				if(((b.gibX() - a.gibX()) * (c.gibY() - a.gibY())
					- (b.gibY() - a.gibY()) * (c.gibX() - a.gibX())) < 0) {
					/* ist sichtbar von unten */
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
	public String getName() { return "Delaunay2"; }
	public String getDescription() { return "Delaunay mittels Konv.Hülle in 3D"; }
}