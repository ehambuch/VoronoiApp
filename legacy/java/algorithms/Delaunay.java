package algorithms;

import algorithms.*;
import geometry.*;
import java.util.Enumeration;


// NOCH FEHLERHAFT, EINIGE EDGE-FLIPS loeschen wohl die Verbindungen zu nachbarn...

/** diese Klasse berechnet die Delaunay-Triangulation einer PunktMenge mittels inkrementeller Konstruktion
 *  einer Dreieckstriangulation und entsprechenden <EM>edgeflips</EM>.
 *  Die Klasse kann auch als Grundlage f&uuml;r z.B. Voronoidiagramme dienen. Die Berechnung liefert eine
 *  Menge von <TT>DelauDreiecken</TT>, die innerhalb des Pakets weiterverwendet werden k&ouml;nnen.
 *  Nicht unterst&uuml;tzt wird der Sonderfall, da&szlig; mehr als drei Punkte kolinear, d.h. auf einem
 *  Kreis liegen!!!
 *
 *  @author Eric Hambuch
 *  @version 1.2 (30.8.2000)
 *  @see DelauDreieck
 */
public class Delaunay extends AbstractGeomAlgorithmus {

 	public Delaunay() { }

	public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException {
		/* Menge der Delaunay-Dreiecke */
		GeomObjektMenge delau = new GeomObjektMenge();
		/* Menge der Segmente der konv.Huelldreiecke (und evtl. innerer Dreiecke, die mal Huelle waren) */
		GeomObjektMenge huellSegmente = new GeomObjektMenge();
		if(punkte.size() >= 3) {
			Enumeration penum = punkte.elements();
			Punkt p1 = (Punkt)penum.nextElement();
			Punkt p2 = (Punkt)penum.nextElement();
			Punkt p3 = (Punkt)penum.nextElement();
			/* zuerst ein Dreieck aus drei Punkten */
			DelauDreieck dreieck = new DelauDreieck(p1,p2,p3);
			delau.add(dreieck);
			huellSegmente.add(new Segment(p1,p2));
			huellSegmente.add(new Segment(p2,p3));
			huellSegmente.add(new Segment(p3,p1));
			/* nun inkrementell Punkte hinzufuegen */
			while(penum.hasMoreElements()) {
				p1 = (Punkt)penum.nextElement();
				/* nun erstmal testen, in welchem Dreieck der Punkt liegt
				   (effizienter wäre es, einen DAG einzusetzen, der die Entwicklungsgeschichte
				   und alte Dreiecke speichert!) */
				boolean innerhalbKonvHuelle = false;
				Enumeration denum = delau.elements();
				while(denum.hasMoreElements()) {
					dreieck = (DelauDreieck)denum.nextElement();
					if(dreieck.punktInDreieck(p1)) {
						innerhalbKonvHuelle = true;
						break;
					}
				}
				if(innerhalbKonvHuelle) {
					/* in einem Dreieck enthalten, also draus 3 Dreiecke machen ! */
					DelauDreieck dneu1 = new DelauDreieck(dreieck.gibPunkt1(), dreieck.gibPunkt2(), p1);
					DelauDreieck dneu2 = new DelauDreieck(dreieck.gibPunkt2(), dreieck.gibPunkt3(), p1);
					DelauDreieck dneu3 = new DelauDreieck(dreieck.gibPunkt3(), dreieck.gibPunkt1(), p1);
					/* Nachbarn verknuepfen - auch Rückwärtsverknüpfungen */
					dneu1.nachbar12 = dreieck.nachbar12;
					if(dreieck.nachbar12 != null) {
						if(dreieck.nachbar12.nachbar12 == dreieck) dreieck.nachbar12.nachbar12 = dneu1;
						if(dreieck.nachbar12.nachbar23 == dreieck) dreieck.nachbar12.nachbar23 = dneu1;
						if(dreieck.nachbar12.nachbar31 == dreieck) dreieck.nachbar12.nachbar31 = dneu1;
					}
					dneu1.nachbar23 = dneu2;
					dneu2.nachbar31 = dneu1;
					dneu1.nachbar31 = dneu3;
					dneu3.nachbar23 = dneu1;

					dneu2.nachbar12 = dreieck.nachbar23;
					if(dreieck.nachbar23 != null) {
						if(dreieck.nachbar23.nachbar12 == dreieck) dreieck.nachbar23.nachbar12 = dneu2;
						if(dreieck.nachbar23.nachbar23 == dreieck) dreieck.nachbar23.nachbar23 = dneu2;
						if(dreieck.nachbar23.nachbar31 == dreieck) dreieck.nachbar23.nachbar31 = dneu2;
					}
					dneu2.nachbar23 = dneu3;
					dneu3.nachbar31 = dneu2;

					dneu3.nachbar12 = dreieck.nachbar31;
					if(dreieck.nachbar31 != null) {
						if(dreieck.nachbar31.nachbar12 == dreieck) dreieck.nachbar31.nachbar12 = dneu3;
						if(dreieck.nachbar31.nachbar23 == dreieck) dreieck.nachbar31.nachbar23 = dneu3;
						if(dreieck.nachbar31.nachbar31 == dreieck) dreieck.nachbar31.nachbar31 = dneu3;
					}

					delau.remove(dreieck);
					delau.add(dneu1);
					delau.add(dneu2);
					delau.add(dneu3);

					edgeflip(delau, dneu1, dneu1.nachbar12);
					edgeflip(delau, dneu2, dneu2.nachbar12);
					edgeflip(delau, dneu3, dneu3.nachbar12);
				}
				else
				{
					/* ausserhalb ch(S) -> Dreiecke aussen anfuegen */
					GeomObjektMenge neueHuellDreiecke = new GeomObjektMenge();
					denum = delau.elements();
					while(denum.hasMoreElements()) {
						dreieck = (DelauDreieck)denum.nextElement();
						boolean sichtbar1 = istSichtbar(p1, dreieck.gibPunkt1(), huellSegmente);
						boolean sichtbar2 = istSichtbar(p1, dreieck.gibPunkt2(), huellSegmente);
						boolean sichtbar3 = istSichtbar(p1, dreieck.gibPunkt3(), huellSegmente);
						if(dreieck.nachbar12 == null && sichtbar1 && sichtbar2) {
							DelauDreieck dneu = new DelauDreieck(dreieck.gibPunkt1(), dreieck.gibPunkt2(), p1);
							dreieck.nachbar12 = dneu;
							dneu.nachbar12 = dreieck;
							neueHuellDreiecke.add(dneu);
							/* Menge der Huellsegmente aktualisieren */
							huellSegmente.add(new Segment(dneu.gibPunkt1(), dneu.gibPunkt2()));
							huellSegmente.add(new Segment(dneu.gibPunkt2(), dneu.gibPunkt3()));
							huellSegmente.add(new Segment(dneu.gibPunkt3(), dneu.gibPunkt1()));
						}
						if(dreieck.nachbar23 == null && sichtbar2 && sichtbar3) {
							DelauDreieck dneu = new DelauDreieck(dreieck.gibPunkt2(), dreieck.gibPunkt3(), p1);
							dreieck.nachbar23 = dneu;
							dneu.nachbar12 = dreieck;
							neueHuellDreiecke.add(dneu);
							/* Menge der Huellsegmente aktualisieren */
							huellSegmente.add(new Segment(dneu.gibPunkt1(), dneu.gibPunkt2()));
							huellSegmente.add(new Segment(dneu.gibPunkt2(), dneu.gibPunkt3()));
							huellSegmente.add(new Segment(dneu.gibPunkt3(), dneu.gibPunkt1()));
						}
						if(dreieck.nachbar31 == null && sichtbar3 && sichtbar1) {
							DelauDreieck dneu = new DelauDreieck(dreieck.gibPunkt3(), dreieck.gibPunkt1(), p1);
							dreieck.nachbar31 = dneu;
							dneu.nachbar12 = dreieck;
							neueHuellDreiecke.add(dneu);
							/* Menge der Huellsegmente aktualisieren */
							huellSegmente.add(new Segment(dneu.gibPunkt1(), dneu.gibPunkt2()));
							huellSegmente.add(new Segment(dneu.gibPunkt2(), dneu.gibPunkt3()));
							huellSegmente.add(new Segment(dneu.gibPunkt3(), dneu.gibPunkt1()));
						}
					}
					/* Verknüpfungen vervollständigen */
					Object huelle[] = neueHuellDreiecke.toArray();
					int i,j;
					for(i=0;i<huelle.length;i++) {
						DelauDreieck d1 = (DelauDreieck)huelle[i];
						for(j=i+1;j<huelle.length;j++) {
						 	DelauDreieck d2 = (DelauDreieck)huelle[j];
						 	/* wir suchen die gleichen Kanten und verbinden dann
						 		Punkt 3 der Dreiecke ist immer gleich !*/
							if(d1.gibPunkt2() == d2.gibPunkt1()) {
								d1.nachbar23 = d2;
								d2.nachbar31 = d1;
							}
							if(d1.gibPunkt2() == d2.gibPunkt2()) {
								d1.nachbar23 = d2;
								d2.nachbar23 = d1;
							}
							if(d1.gibPunkt1() == d2.gibPunkt1()) {
								d1.nachbar31 = d2;
								d2.nachbar31 = d1;
							}
							if(d1.gibPunkt1() == d2.gibPunkt2()) {
								d1.nachbar31 = d2;
								d2.nachbar23 = d1;
							}
						}
						delau.add(d1);
					}
					for(i=0;i<huelle.length;i++) {
						edgeflip(delau, (DelauDreieck)huelle[i], ((DelauDreieck)huelle[i]).nachbar12);
					}
				}
			}
		}
		return delau;
	}

	/**
	 * pr&uuml;ft, ob ein Punkt <VAR>bis</VAR> von <VAR>von</VAR> durch eine Menge <VAR>segmente</VAR>
	 * aus sichtbar ist.
	 *
	 * @param Punkt von Sichtpunktstart
	 * @param Punkt bis Sichtpunktziel
	 * @param GeomObjektMenge segmente Menge der Segmente, die evtl. Sicht verdecken
	 * @return boolean <VAR>bis</VAR> ist von <VAR>von</VAR> aus sichtbar
	 */
	private boolean istSichtbar(Punkt von, Punkt bis, GeomObjektMenge segmente) {
		Enumeration enum = segmente.elements();
		boolean sichtbar = true;
		Segment sichtLinie = new Segment(von,bis);
		while(enum.hasMoreElements()) {
			Segment seg = (Segment)enum.nextElement();
			if(seg.schnittPunkt(sichtLinie) != null) {
				sichtbar = false;
				break;
			}
		}
		return sichtbar;
	}
	/**
	 * wir f&uuml;hren ausgehend von <VAR>dreieck</VAR> mit allen Nachbarn Edgeflips aus, falls
	 * notwendig.
	 *
	 * @param GeomObjektMenge delau Menge der Delaunay-Dreiecke (wird ver&auml;ndert)
	 * @param DelauDreieck dreieck Startdreieck
	 */
	private void edgeflip(GeomObjektMenge delau, DelauDreieck dreieck, DelauDreieck nachbar) {
		if(dreieck != null && nachbar != null) {
			boolean flip = false;
			Kreis umkreis = new Kreis(dreieck.gibPunkt1(), dreieck.gibPunkt2(), dreieck.gibPunkt3());;
			/* Nachbarschaftsverhältnisse bestimmen */
			// laesst sich sicher optimieren !!

			if(dreieck.nachbar12 == nachbar) {
				if(nachbar.nachbar12 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt3())) {
					System.out.println("flip 1");
					if(dreieck.gibPunkt1() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt2(nachbar.gibPunkt3());
						nachbar.setzePunkt1(dreieck.gibPunkt3());
					} else if(dreieck.gibPunkt2() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt1(nachbar.gibPunkt3());
						nachbar.setzePunkt1(dreieck.gibPunkt3());
					} else if(dreieck.gibPunkt1() == nachbar.gibPunkt2()) {
						dreieck.setzePunkt2(nachbar.gibPunkt3());
						nachbar.setzePunkt2(dreieck.gibPunkt3()); //unnoetig, da symm.
					} else System.err.println("Flip err1");
					flip=true;
					// fall okay!
				} else if(nachbar.nachbar23 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt1()))  {
					// ab hier ungetestet
					System.out.println("flip 2");
					if(dreieck.gibPunkt1() == nachbar.gibPunkt2()) {
						dreieck.setzePunkt2(nachbar.gibPunkt1());
						nachbar.setzePunkt2(dreieck.gibPunkt3());
					} else if(dreieck.gibPunkt2() == nachbar.gibPunkt2()) {
						dreieck.setzePunkt1(nachbar.gibPunkt1());
						nachbar.setzePunkt2(dreieck.gibPunkt3());
					} else System.err.println("flip err2");
					flip=true;
				} else if(nachbar.nachbar31 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt2())) {
					System.out.println("flip 3");
					if(dreieck.gibPunkt1() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt2(nachbar.gibPunkt2());
						nachbar.setzePunkt1(dreieck.gibPunkt3());
					} else if(dreieck.gibPunkt1() == nachbar.gibPunkt3()){
						dreieck.setzePunkt2(nachbar.gibPunkt2());
						nachbar.setzePunkt3(dreieck.gibPunkt3());
					} else System.err.println("flip err3");
					flip=true;
				}
			}
			else if(dreieck.nachbar23 == nachbar) {
				if(nachbar.nachbar12 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt3())) {
					System.out.println("flip 4");
					if(dreieck.gibPunkt2() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt3(nachbar.gibPunkt3());
						nachbar.setzePunkt1(dreieck.gibPunkt1());
					} else {
						dreieck.setzePunkt3(nachbar.gibPunkt3());
						nachbar.setzePunkt2(dreieck.gibPunkt1());
					}
					flip=true;
				} else if(nachbar.nachbar23 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt1())) {
					System.out.println("flip 5");
					if(dreieck.gibPunkt2() == nachbar.gibPunkt2()) {
						dreieck.setzePunkt3(nachbar.gibPunkt1());
						nachbar.setzePunkt2(dreieck.gibPunkt1());
					} else {
						dreieck.setzePunkt3(nachbar.gibPunkt1());
						nachbar.setzePunkt3(dreieck.gibPunkt1());
					}
					flip=true;
				} else if(nachbar.nachbar31 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt2())) {
					System.out.println("flip 6");
					if(dreieck.gibPunkt2() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt3(nachbar.gibPunkt2());
						nachbar.setzePunkt1(dreieck.gibPunkt1());
					} else {
						dreieck.setzePunkt3(nachbar.gibPunkt2());
						nachbar.setzePunkt3(dreieck.gibPunkt1());
					}
					flip=true;
				}
			}
			else if(dreieck.nachbar31 == nachbar) {
				if(nachbar.nachbar12 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt3())) {
					System.out.println("flip 7");
					if(dreieck.gibPunkt3() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt1(nachbar.gibPunkt3());
						nachbar.setzePunkt1(dreieck.gibPunkt2());
					} else {
						dreieck.setzePunkt1(nachbar.gibPunkt3());
						nachbar.setzePunkt2(dreieck.gibPunkt2());
					}
					flip=true;
				} else if(nachbar.nachbar23 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt1())) {
					System.out.println("flip 8");
					if(dreieck.gibPunkt3() == nachbar.gibPunkt3()) {
						dreieck.setzePunkt1(nachbar.gibPunkt1());
						nachbar.setzePunkt3(dreieck.gibPunkt2());
					} else {
						dreieck.setzePunkt1(nachbar.gibPunkt1());
						nachbar.setzePunkt2(dreieck.gibPunkt2());
					}
					flip=true;
				} else if(nachbar.nachbar31 == dreieck && umkreis.punktInKreis(nachbar.gibPunkt2())) {
					System.out.println("flip 9");
					if(dreieck.gibPunkt1() == nachbar.gibPunkt1()) {
						dreieck.setzePunkt1(nachbar.gibPunkt2());
						nachbar.setzePunkt3(dreieck.gibPunkt2());
					} else {
						dreieck.setzePunkt1(nachbar.gibPunkt2());
						nachbar.setzePunkt1(dreieck.gibPunkt2());
					}
					flip=true;
				}
			}
			if(flip) {
				/* erstmal die Verknüpfungen korrigieren */
				DelauDreieck nachbarn[] = new DelauDreieck[6];
				nachbarn[0] = dreieck.nachbar12;
				nachbarn[1] = dreieck.nachbar23;
				nachbarn[2] = dreieck.nachbar31;
				nachbarn[3] = nachbar.nachbar12;
				nachbarn[4] = nachbar.nachbar23;
				nachbarn[5] = nachbar.nachbar31;
				/* wir setzen alle Nachbarn auf NULL, damit auch die Dreiecke auf der Konv.Huelle
				   richtig gekennzeichnet sind (wir koennen hier nicht feststellen, welches der
				   neuen Dreiecke jetzt wieder zu ch(S) gehoert!), aber irgendwas bleibt dann ungesetzt! */
				dreieck.nachbar12 = null;
				dreieck.nachbar23 = null;
				dreieck.nachbar31 = null;
				nachbar.nachbar12 = null;
				nachbar.nachbar23 = null;
				nachbar.nachbar31 = null;
				int j;
				for(j=0;j<6;j++) {
					if(dreieck.verbinde(nachbarn[j])) nachbarn[j].verbinde(dreieck);
					if(nachbar.verbinde(nachbarn[j])) nachbarn[j].verbinde(nachbar);
				}
				if(!dreieck.verbinde(nachbar)) System.err.println("Verbinde fehler");
				if(!nachbar.verbinde(dreieck)) System.err.println("verbinde fehler");
				/* rekursiv alle Nachbarn bearbeiten */
				if(nachbar.nachbar12 != dreieck) edgeflip(delau, nachbar, nachbar.nachbar12);
				if(nachbar.nachbar23 != dreieck) edgeflip(delau, nachbar, nachbar.nachbar23);
				if(nachbar.nachbar31 != dreieck) edgeflip(delau, nachbar, nachbar.nachbar31);
			}
		}
	}
	/** ersetzt im "dreieck" den Nachbarn "alter" durch "neuer"
	*/
	private void ersetzeNachbarn(DelauDreieck dreieck, DelauDreieck alter, DelauDreieck neuer) {
		if(dreieck != null) {
			if(dreieck.nachbar12 == alter) {
				dreieck.nachbar12 = neuer;
			}
			else if(dreieck.nachbar23 == alter) {
				dreieck.nachbar23 = neuer;
			} else if(dreieck.nachbar31 == alter) {
				dreieck.nachbar31 = neuer;
			} else System.err.println("ersetzeNachbarn-Err"+dreieck+alter+neuer);
		}
	}

	public String getName() { return "Delaunay"; }
	public String getDescription() { return "Inkrementelle Delaunay-Triangulation"; }
}