package algorithms;

import geometry.*;
import algorithms.*;
import java.util.Enumeration;

/**
 * berechnung der konvexen Huelle in 3D (eigentlich nur Hilfsklasse!)
 * zur Berechnung der Delaunay-Triangulation mittels Projektion
 *
 * Anregungen aus O'Rourke: Computational Geometry in C, Cambridge Press
 *
 * @author Eric Hambuch
 * @version 1.0 (3.9.2000)
 */
class KonvexeHuelle3D extends AbstractGeomAlgorithmus {

	public KonvexeHuelle3D() { }

	/**
	 * berechnet die konvexe H&uuml;lle einer PunktMenge aus Punkt3D-Punten
	 *
	 * @param PunktMenge punkte Menge aus mind. 4 Punkten in R<SUP>3</SUP> (Punkt3D)
	 * @return GeomObjektMenge Menge von Dreiecken in R<SUP>3</SUP> (Dreieck3D) - schon gegen den Uhrzeigersinn orientiert!
	 *
	 * @see geometry.Punkt3D
	 * @see Dreieck3D
	 */
	public GeomObjektMenge berechneAusPunktMenge(PunktMenge pm) throws AlgorithmusException {
		PunktMenge punkte = (PunktMenge)pm.clone(); // weil wir die Menge veraendern!
		/* Menge der Dreiecke3D, die zur konv.Huelle gehoeren */
		GeomObjektMenge huelle = new GeomObjektMenge();

		int anzahl = punkte.size();
		if(anzahl >= 4) {
			/* wir suchen erstmal drei nachfolgende nicht kollineare Punkte */
			int i=0;
			while(collinear((Punkt3D)punkte.elementAt(i),(Punkt3D)punkte.elementAt((i+1) % anzahl),(Punkt3D)punkte.elementAt((i+2) % anzahl))) {
				i=(i+1) % anzahl;
				if(i == 0) throw new AlgorithmusException("Punkte sind kollinear");
			}
			Punkt3D p1 = (Punkt3D)punkte.elementAt(i);
			Punkt3D p2 = (Punkt3D)punkte.elementAt((i+1)%anzahl);
			Punkt3D p3 = (Punkt3D)punkte.elementAt((i+2)%anzahl);
			punkte.remove(p1);
			punkte.remove(p2);
			punkte.remove(p3);
			anzahl-=3;
			/* erstes Dreieck: wir erstellen dieses 2x- einmal mit umgekehrter Orientierung. Eines der Dreiecke
			  wird dann garantiert beim ersten Tetraeder verworfen. Dafuer haben wir uns die richtige Orientierung
			  gesichert (s. ORourke) */
			Dreieck3D d1 = new Dreieck3D(p1,p2,p3);
			Dreieck3D d2 = new Dreieck3D(p3,p2,p1); // und ein umgekehrt orientiertes
			d1.nachbar12 = d2; d1.nachbar23 = d2; d1.nachbar31 = d2;
			d2.nachbar12 = d1; d2.nachbar23 = d1; d2.nachbar31 = d1;

			huelle.add(d1);
			huelle.add(d2);
			/* nun bestimmen wir einen 4. Punkt, der NICHT koplanar sein darf, damit ein echter Tetraeder entsteht */
			i=-1;
			do {
				i++;
				if(i >= anzahl) throw new AlgorithmusException("Punkte sind koplanar");
				p1 = (Punkt3D)punkte.elementAt(i);
			} while(volumeSign(d1,p1)==0);
			punkte.remove(p1);
			punkte.insertElementAt(p1,0);  // am Anfang einfuegen -> damit anfangen

			/* nun inkrementell Punkte hinzufuegen */
			Enumeration penum = punkte.elements();
			while(penum.hasMoreElements()) {
				p1 = (Punkt3D)penum.nextElement();
				//System.out.println("Füge an:"+p1);
				boolean punktSichtbar = false;
				/* alle Hülldreiecke auf sichtbarkeit überprüfen */
				Enumeration fenum = huelle.elements();
				GeomObjektMenge sichtbar = new GeomObjektMenge();
				while(fenum.hasMoreElements()) {
					Dreieck3D flaeche = (Dreieck3D)fenum.nextElement();
					if(volumeSign(flaeche,p1) < 0) {
						//System.out.println("  sieht "+flaeche);
						sichtbar.add(flaeche);
						punktSichtbar = true;
					}
				}
				if(punktSichtbar) {
					/* p1 liegt ausserhalb der Huelle, also neue konstruierte Dreiecke und einfuegen */
					fenum = sichtbar.elements();
					GeomObjektMenge neueFlaechen = new GeomObjektMenge();
					while(fenum.hasMoreElements()) {
						Dreieck3D flaeche = (Dreieck3D)fenum.nextElement();
						/* wir fuegen nur die kanten des "sichtbaren" Randes an, d.h. an Dreieckskanten, die
						   NICHT mit sichtbaren Dreiecken verbunden sind */
						if(!sichtbar.contains(flaeche.nachbar12)) {
							Dreieck3D neu = new Dreieck3D(flaeche.gibPunkt1(), flaeche.gibPunkt2(), p1);
							/* neue Verbindung zwischen Nachbarn flaeche.nachbar12 und neuem Dreieck herstellen */
							verbinde(flaeche.nachbar12, neu);
							neu.nachbar12 = flaeche.nachbar12;
							neueFlaechen.add(neu);
						}
						if(!sichtbar.contains(flaeche.nachbar23)) {
							Dreieck3D neu = new Dreieck3D(flaeche.gibPunkt2(), flaeche.gibPunkt3(), p1);
							verbinde(flaeche.nachbar23, neu);
							neu.nachbar12 = flaeche.nachbar23;
							neueFlaechen.add(neu);
						}
						if(!sichtbar.contains(flaeche.nachbar31)) {
							Dreieck3D neu = new Dreieck3D(flaeche.gibPunkt3(), flaeche.gibPunkt1(), p1);
							verbinde(flaeche.nachbar31, neu);
							neu.nachbar12 = flaeche.nachbar31;
							neueFlaechen.add(neu);
						}
					}
					/* nun die neuen Flaechen an den Raendern noch verknuepfen !*/
					Object[] flaechen = neueFlaechen.toArray();
					int j;
					for(i=0;i<flaechen.length;i++) {
						d1 = (Dreieck3D)flaechen[i];
						for(j=i+1;j<flaechen.length;j++) {
							/* wir haben unsere neuen Dreiecke ja so orientiert, dass Punkt3 immer der neue Punkt ist*/
							d2 = (Dreieck3D)flaechen[j];
							if(d1.gibPunkt1() == d2.gibPunkt2()) {
								d1.nachbar31 = d2;
								d2.nachbar23 = d1;
							}
							// unnötige Fälle, wg. Symmetrie ???
							if(d1.gibPunkt2() == d2.gibPunkt1()) {
								d1.nachbar23 = d2;
								d2.nachbar31 = d1;
							}
							if(d1.gibPunkt1() == d2.gibPunkt1()) {
								d1.nachbar31 = d2;
								d2.nachbar31 = d1;
							}
							if(d1.gibPunkt2() == d2.gibPunkt2()) {
								d1.nachbar23 = d2;
								d2.nachbar23 = d1;
							}
						}
						/* und als neue Flaechen anfuegen */
						huelle.add(flaechen[i]);
						//System.out.println("  neu: "+flaechen[i]);
					}
					/* alle vorher sichtbaren Dreiecke nun entfernen */
					fenum = sichtbar.elements();
					while(fenum.hasMoreElements()) {
						d1 = (Dreieck3D)fenum.nextElement();
						huelle.remove(d1);
						//System.out.println("  entfernt: "+d1);
					}
				} else { /* andernfalls liegt p1 in der konv.Huelle! */
					//System.out.println("innerhalb "+p1);
				}
			}
		}
		// CHECKPOINT - es duerften keine unverknuepften Dreiecke vorhanden sein!!
		Enumeration enum = huelle.elements();
		while(enum.hasMoreElements()) {
			Dreieck3D d = (Dreieck3D)enum.nextElement();
			if(d.nachbar12 == null || d.nachbar23 == null || d.nachbar31 == null) System.out.println("Unverknüpft: "+d);
		}


		return huelle;
	}

	private void debugausgabe(GeomObjektMenge menge) {
		Enumeration enum = menge.elements();
		System.out.println("Struktur:");
		while(enum.hasMoreElements()) {
			Dreieck3D d = (Dreieck3D)enum.nextElement();
			try {
				System.out.println(d.id+": "+d+" nachbarn: "+d.nachbar12.id+","+d.nachbar23.id+","+d.nachbar31.id);
			}
			catch(Exception e) { System.out.println(d.id+": "+d+" fehler !"); }
		}
	}

    /**
     * entscheidet anhand des Volumens des aus Dreieck und Punkt gebildeten Tetraeders, ob
     * p links oder rechts von der Flaeche f liegt (1 bzw. -1) oder auf der Flaeche (0).
     *
     * @param Dreieck3D f Dreiecksfl&auml;che
     * @param Punkt3D p Punkt
     * @return int Vorzeichen (1, -1, 0)
     */
    private int volumeSign(Dreieck3D f, Punkt3D p) {
		Punkt3D a = f.gibPunkt1();
		Punkt3D b = f.gibPunkt2();
		Punkt3D c = f.gibPunkt3();

		double px = p.gibX();
		double py = p.gibY();
		double pz = p.gibZ();
		double ax = a.gibX()-px;
		double ay = a.gibY()-py;
		double az = a.gibZ()-pz;
		double bx = b.gibX()-px;
		double by = b.gibY()-py;
		double bz = b.gibZ()-pz;
		double cx = c.gibX()-px;
		double cy = c.gibY()-py;
		double cz = c.gibZ()-pz;
		/* Statt das Voluemn des Tetraeders (Determinante!) zu berechnen, verwenden wir
		   eine "stabilere" Form: */
		double vol = ax * (by*cz - bz*cy)
					+ay * (bz*cx - bx*cz)
					+az * (bx*cy - by*cx);
		if(vol > 0.5) return 1;
		else if (vol < -0.5) return (-1);
		return 0;
	}

	/**
	 * pr&uuml;ft, ob drei Punkte kollinear sind
	 *
	 * @param Punkt3D a,b,c  die drei Punkte in R<SUP>3</SUP>
	 * @return boolean kollinear oder nicht
	 */
	private boolean collinear(Punkt3D a, Punkt3D b, Punkt3D c) {
		double ax = a.gibX();
		double ay = a.gibY();
		double az = a.gibZ();
		double bx = b.gibX();
		double by = b.gibY();
		double bz = b.gibZ();
		double cx = c.gibX();
		double cy = c.gibY();
		double cz = c.gibZ();
		return( ((cz-az)*(by-ay)-(bz-az)*(cy-ay)==0) &&
				((bz-az)*(cx-ax)-(bx-ax)*(cz-az)==0) &&
				((bx-ax)*(cy-ay)-(by-ay)*(cx-ax)==0));
	}
	/** verbindet ein Dreieck mit dem Nachbardreieck, falls zwei EckPunkte gemeinsam sind.
	 *  liefert <VAR>true</VAR>, falls dem so ist, sonst <VAR>false</VAR> wenn beide Dreiecke
	 *  nur einen oder keinen Punkt gemeinsam haben und nicht verbunden werden koennen.
	 *  Es wird nur die Verbindung vom ersten Dreieck zum Nachbarn gesetzt, <EM>nicht</EM>
	 *  die Verbindung vom Nachbarn zu ersten Dreieck; daf&uml;r ist ein umgedrehter Aufruf
	 *  <CODE>verbinde(nachbar,dreieck);</CODE> notwendig!!
	 *
	 * @param Dreieck3D dreieck
	 * @param Dreieck3D nachbar
	 * @return boolean wurden verbunden oder nicht
	 */
	private boolean verbinde(Dreieck3D dreieck, Dreieck3D nachbar) {
			if(nachbar != null && nachbar != dreieck) {
				Punkt3D p1 = dreieck.gibPunkt1();
				Punkt3D p2 = dreieck.gibPunkt2();
				Punkt3D p3 = dreieck.gibPunkt3();
				/* an Kante 12 */
				if(p1 == nachbar.gibPunkt1() && p2 == nachbar.gibPunkt2()) {
					dreieck.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt2() && p2 == nachbar.gibPunkt1()) {
					dreieck.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt3() && p2 == nachbar.gibPunkt2()) {
					dreieck.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt2() && p2 == nachbar.gibPunkt3()) {
					dreieck.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt1() && p2 == nachbar.gibPunkt3()) {
					dreieck.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt3() && p2 == nachbar.gibPunkt1()) {
					dreieck.nachbar12 = nachbar;
					return true;
				}

				/* an Kante 23 */
				if(p2 == nachbar.gibPunkt1() && p3 == nachbar.gibPunkt2()) {
					dreieck.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt2() && p3 == nachbar.gibPunkt1()) {
					dreieck.nachbar23 = nachbar;
					return true;
				}

				else if(p2 == nachbar.gibPunkt3() && p3 == nachbar.gibPunkt2()) {
					dreieck.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt2() && p3 == nachbar.gibPunkt3()) {
					dreieck.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt1() && p3 == nachbar.gibPunkt3()) {
					dreieck.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt3() && p3 == nachbar.gibPunkt1()) {
					dreieck.nachbar23 = nachbar;
					return true;
				}
				/* an Kante 31 */
				if(p3 == nachbar.gibPunkt1() && p1 == nachbar.gibPunkt2()) {
					dreieck.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt2() && p1 == nachbar.gibPunkt1()) {
					dreieck.nachbar31 = nachbar;
					return true;
				}

				else if(p3 == nachbar.gibPunkt3() && p1 == nachbar.gibPunkt2()) {
					dreieck.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt2() && p1 == nachbar.gibPunkt3()) {
					dreieck.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt1() && p1 == nachbar.gibPunkt3()) {
					dreieck.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt3() && p1 == nachbar.gibPunkt1()) {
					dreieck.nachbar31 = nachbar;
					return true;
				}
			}
			return false;
		}

	public String getName() { return "Konvexe Hülle in 3D"; }
	public String getDescription() { return "Inkrementelle Konstruktion der Konvexen Hülle in 3D"; }
}