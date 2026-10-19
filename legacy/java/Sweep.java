import geometry.*;
import java.util.*;


/* Sweep von Liniensegmenten

   Eric Hambuch, 6.10.2000

   angelehnt an FeU 1840/KE 2

*/
/**
 * Klasse f&uuml;r ein Sweep-Ereignis mit Liniensegmenten
 *
 * @author Eric Hambuch
 * @version 1.0 (7.10.2000)
 */
class Ereignis {
	public static final int LINKES_ENDE = 0;
	public static final int RECHTES_ENDE = 1;
	public static final int SCHNITTPUNKT = 2;

	private int typ;
	private double zeitX;
	/* Referenz auf zugehoeriges Segment */
	private Segment segment;
	private Segment unteresSegment;
	private Punkt schnittpunkt;

	/**
	 * erzeugt ein Ereignis f&uuml;r rechten oder linken Punkt eines Segments
	 *
	 * @param double zeit Zeitpunkt (X-Koordinate)
	 * @param Segment s das Segment
	 * @param int t der Typ des Ereignisses (LINKES_ENDE oder RECHTES_ENDE)
	 */
	public Ereignis(double zeit, Segment s, int t) {
		zeitX = zeit;
		segment = s;
		typ = t;
	}
	/**
	 * erzeugt ein Ereignis f&uuml;r einen Schnittpunkt
	 *
	 * @param double zeit (X-Koordiante des Schnittpunktes)
	 * @param Segment oberes oberes Segment, welches am Schnitt beteiligt ist
	 * @param Segment unteres unteres Segment
	 * @param Punkt schnitt der Schnittpunkt der Segmente
	 */
	public Ereignis(double zeit, Segment oberes, Segment unteres, Punkt schnitt) {
		segment = oberes;
		unteresSegment = unteres;
		zeitX = zeit;
		schnittpunkt = schnitt;
		typ = SCHNITTPUNKT;
	}

	/**
	 * liefert die Zeit (X-Koordiante) des Ereignisses
	 *
	 * @return double die Zeit
	 */
	public double gibZeit() { return zeitX; }
	/**
	 * liefert den Typ des Ereignisses (LINKES_ENDE, RECHTES_ENDE, SCHNITTPUNKT)
	 *
	 * @return int Typ
	 */
	public int gibTyp() { return typ; }
	/**
	 * liefert bei Schnittpunkt-Ereignissen den Schnittpunkt sonst <VAR>null</VAR>
	 *
	 * @return Punkt der Schnittpunkt oder <VAR>null</VAR>
	 */
	public Punkt gibSchnittpunkt() { return schnittpunkt; }

	/**
	 * liefert das Segment des Ereignisses, falls der Typ LINKES oder RECHTES ENDE ist
	 *
	 * @return Segment das Segment
	 */
	public Segment gibSegment() { return segment; }
	/**
	 * liefert das obere Segment des Schnittes (falls Typ = SCHNITTPUNKT)
	 *
	 * @return Segment oberes Segment
	 */
	public Segment gibOberesSegment() { return segment; }
	/**
	 * liefert das untere Segment des Schnittes
	 *
	 * @return Segment unteres Segment
	 */
	public Segment gibUnteresSegment() { return unteresSegment; }
	/**
	 * wandelt Ereignis in String um.
	 *
	 * @return String eine Zeichenkette mit dem Ereignis in lesbarer Form
	 */
	public String toString() {
		if(typ == SCHNITTPUNKT) {
			return zeitX+": Schnitt von  "+segment+"+"+unteresSegment;
		} else if(typ == LINKES_ENDE) {
			return zeitX+": linkes Ende  "+segment;
		} else {
			return zeitX+": rechtes Ende "+segment;
		}
	}
}

/**
 * Klasse f&uuml;r Sweep-Ereignisstruktur mit Liniensegmenten
 *
 * @author Eric Hambuch
 * @version 1.0 (7.10.2000)
 */
class EreignisStruktur {
	/* sinnvoller: andere Struktur ?: Priority Queue */
	Vector ereignisse;

	public EreignisStruktur() {
		ereignisse=new Vector();
	}

	/**
	 * f&uuml;gt ein Ereignis gem&auml;&szlig; seiner Zeitkoordinate in die Ereignisstruktur ein
	 *
	 * @param Ereignis neu das neue Ereignis
	 * @return boolean Ereignis wurde erfolgreich eingef&uuml;gt oder nicht (z.B. weil schon vorhanden!)
	 */
	public boolean fuegeEin(Ereignis neu) {
		int i=0;
		while(i < ereignisse.size()) {
			Ereignis e = (Ereignis)ereignisse.elementAt(i);
			/* gleiche Schnittpunkte nicht nochmal einfügen */
			if(e.gibTyp() == Ereignis.SCHNITTPUNKT && neu.gibTyp() == Ereignis.SCHNITTPUNKT) {
				if ((e.gibUnteresSegment() == neu.gibUnteresSegment() && e.gibOberesSegment() == neu.gibOberesSegment())
				|| (e.gibUnteresSegment() == neu.gibOberesSegment() && e.gibOberesSegment() == neu.gibUnteresSegment()))
							return false;
			}
			if(e.gibZeit() > neu.gibZeit()) {
				ereignisse.insertElementAt(neu,i);
				return true;
			}
			i++;
		}
		ereignisse.addElement(neu);
		return true;
	}
	/**
	 * pr&uuml;ft, ob Ereignisstruktur leer ist
	 *
	 * @return boolean Ereignisstruktur leer (<VAR>true</VAR>) oder nicht
	 */
	public boolean istLeer() {
		return ereignisse.isEmpty();
	}
	/**
	 * entnimmt der erste Ereignis in der Ereignisstruktur
	 *
	 * @return Ereignis das n&auml;chste Ereignis
	 */
	public Ereignis entnimmErstes() {
		if(istLeer()) {
			return null;
		} else {
			Ereignis ereignis = (Ereignis)ereignisse.firstElement();
			ereignisse.removeElementAt(0);
			return ereignis;
		}
	}

	/**
	 * druckt Ereignisstruktur aus
	 */
	public void print() {
		System.out.println("Ereignisstruktur:");
		Enumeration enum = ereignisse.elements();
		while(enum.hasMoreElements()) {
			Ereignis e =(Ereignis)enum.nextElement();
			System.out.println(e.toString());
		}
	}
}

/**
 * Klasse f&uuml;r Sweep-Status-Struktur (SSS) bei Liniensegmenten
 *
 * @author Eric Hambuch
 * @version 1.0 (7.10.2000)
 */
class SweepStatusStruktur {

	private class sssEintrag {
		/* Sortierung nach y-Wert */
		public double ywert;
		public Segment segment;

		public sssEintrag(double y, Segment s) {
			ywert=y; segment=s;
		}
	}


	/* implementierung muss in AVL-Baum oder so */
	private Vector sss;

	public SweepStatusStruktur() {
		sss=new Vector();
	}

	/**
	 * f&uuml;gt Segment zu gegebenem Zeitpunkt in SSS ein
	 *
	 * @param double zeitx der Zeitpunkt (X-Koordinate)
	 * @param Segment seg das neue Segment
	 */
	public void insert(double zeitx, Segment seg) {
		int i=0;
		/* nun erstmal den Y-Wert auf dem Segment zum Zeitpunkt "zeitx" berechnen */
		double ywert;
		if(seg.gibSteigungX() == 0.0) {
			ywert = seg.gibStartpunkt().gibY(); /* senkrechte */
		} else {
			ywert = seg.gibStartpunkt().gibY()+(zeitx-seg.gibStartpunkt().gibX())*seg.gibSteigungY()/seg.gibSteigungX();
		}
		while(i < sss.size()) {
			sssEintrag e = (sssEintrag)sss.elementAt(i);
			if(e.ywert > ywert) {
				sss.insertElementAt(new sssEintrag(ywert,seg),i);
				return;
			}
			i++;
		}
		sss.addElement(new sssEintrag(ywert,seg));
	}
	/**
	 * entfernt Segment zu gegebenem Zeitpunkt aus der SSS
	 *
	 * @param double zeitx Zeitpunkt
	 * @param Segment seg das Segment
	 */
	public void remove(double zeitx, Segment seg) {
		int i=findSegment(seg);
		if(i != -1) sss.removeElementAt(i);
	}

	// FRAGE: ist bei succ/pred überhaupt "zeitx" wichtig ??
	public Segment succ(double zeitx, Segment seg) {
		int i =findSegment(seg);
		if(i >= 0 && i<sss.size()-1) {
			sssEintrag s = (sssEintrag)sss.elementAt(i+1);
			return s.segment;
		}
		return null;
	}
	public Segment pred(double zeitx, Segment seg) {
		int i=findSegment(seg);
		if(i >= 1) {
			sssEintrag s = (sssEintrag)sss.elementAt(i-1);
			return s.segment;
		}
		return null;
	}
	public void swap(double zeitx, Segment seg1, Segment seg2) {
		int i = findSegment(seg1);
		int j = findSegment(seg2);
		if(i >= 0 && j>=0) {
			sssEintrag o1 = (sssEintrag)sss.elementAt(i);
			sssEintrag o2 = (sssEintrag)sss.elementAt(j);
			/* und y-werte ein "bischen" weiter rechts berechnen */
			zeitx +=0.05;
			double ywert;
			if(seg1.gibSteigungX() == 0.0) {
				ywert = seg1.gibStartpunkt().gibY(); /* senkrechte */
			} else {
				ywert = seg1.gibStartpunkt().gibY()+(zeitx-seg1.gibStartpunkt().gibX())*seg1.gibSteigungY()/seg1.gibSteigungX();
			}
			o1.ywert = ywert;
			if(seg2.gibSteigungX() == 0.0) {
				ywert = seg2.gibStartpunkt().gibY(); /* senkrechte */
			} else {
				ywert = seg2.gibStartpunkt().gibY()+(zeitx-seg2.gibStartpunkt().gibX())*seg2.gibSteigungY()/seg2.gibSteigungX();
			}
			o2.ywert = ywert;
			sss.setElementAt(o1,j);
			sss.setElementAt(o2,i);
		}
	}

	/* wir suchen in unsere Impl. das Segment immer direkt ... */
	private int findSegment(Segment seg) {
		int i=0;
		while(i < sss.size() && ((sssEintrag)sss.elementAt(i)).segment != seg) i++;
		if(i==sss.size()) return -1; else return i;
	}

	public void print() {
		Enumeration enum = sss.elements();
		System.out.println("Sweep-Statusstruktur");
		while(enum.hasMoreElements()) {
			sssEintrag s= (sssEintrag)enum.nextElement();
			System.out.println(s.ywert+": "+s.segment);
		}
	}
}

public class Sweep {

	public Sweep() {
	}

	public void schnittpunkte(GeomObjektMenge segmente1, GeomObjektMenge segmente2) {

		/* Ereignisstruktur aufbauen */
		EreignisStruktur ereignisse = new EreignisStruktur();
		Enumeration enum = segmente1.elements();
		while(enum.hasMoreElements()) {
		 	Segment seg = (Segment)enum.nextElement();
		 	Punkt p1 = seg.gibStartpunkt();
		 	Punkt p2 = seg.gibEndpunkt();
		 	// wir behandeln noch keine gleichen x-Werte !!!
		 	if(p1.gibX() < p2.gibX()) {
		 		ereignisse.fuegeEin(new Ereignis(p1.gibX(),seg, Ereignis.LINKES_ENDE));
		 		ereignisse.fuegeEin(new Ereignis(p2.gibX(),seg, Ereignis.RECHTES_ENDE));
			} else {
				ereignisse.fuegeEin(new Ereignis(p1.gibX(),seg, Ereignis.RECHTES_ENDE));
		 		ereignisse.fuegeEin(new Ereignis(p2.gibX(),seg, Ereignis.LINKES_ENDE));
			}
		}
		enum = segmente2.elements();
		while(enum.hasMoreElements()) {
		 	Segment seg = (Segment)enum.nextElement();
		 	Punkt p1 = seg.gibStartpunkt();
		 	Punkt p2 = seg.gibEndpunkt();
		 	// wir behandeln noch keine gleichen x-Werte !!!
		 	if(p1.gibX() < p2.gibX()) {
		 		ereignisse.fuegeEin(new Ereignis(p1.gibX(),seg, Ereignis.LINKES_ENDE));
		 		ereignisse.fuegeEin(new Ereignis(p2.gibX(),seg, Ereignis.RECHTES_ENDE));
			} else {
				ereignisse.fuegeEin(new Ereignis(p1.gibX(),seg, Ereignis.RECHTES_ENDE));
		 		ereignisse.fuegeEin(new Ereignis(p2.gibX(),seg, Ereignis.LINKES_ENDE));
			}
		}


		SweepStatusStruktur sweepSS = new SweepStatusStruktur();
		/* Sweepen */
		while(!ereignisse.istLeer()) {
			//ereignisse.print();
			//sweepSS.print();

			Ereignis aktuellesEreignis = ereignisse.entnimmErstes();

			int typ = aktuellesEreignis.gibTyp();
			double zeit = aktuellesEreignis.gibZeit();
			Segment seg = aktuellesEreignis.gibSegment();

			if(typ == Ereignis.LINKES_ENDE) {
				sweepSS.insert(zeit,seg);
				Segment vorg = sweepSS.pred(zeit,seg);
				/* wir testen hier nicht mehr mehrere mögliche Schnitte !!! (z.B. vertikale Segmente) */
				if(vorg != null) {
					Punkt schnitt = vorg.schnittPunkt(seg);
					if(schnitt != null) {
						/* nur einfuegen, wenn noch vor uns liegt ! */
						if(schnitt.gibX() >= zeit)
							ereignisse.fuegeEin(new Ereignis(schnitt.gibX(),vorg, seg, schnitt));
					}
				}
				Segment nachf = sweepSS.succ(zeit,seg);
				if(nachf != null) {
					Punkt schnitt = nachf.schnittPunkt(seg);
					if(schnitt != null) {
						if(schnitt.gibX() >= zeit)
						 	ereignisse.fuegeEin(new Ereignis(schnitt.gibX(),seg, nachf, schnitt));
					}
				}
			} else if(typ == Ereignis.RECHTES_ENDE) {
				/* kein Test auf mehrere !*/
				Segment vorg = sweepSS.pred(zeit,seg);
				Segment nachf = sweepSS.succ(zeit,seg);
				sweepSS.remove(zeit, seg);
				if(vorg != null && nachf != null) {
					Punkt schnitt = vorg.schnittPunkt(nachf);
					if(schnitt != null) {
						if(schnitt.gibX() >= zeit)
							ereignisse.fuegeEin(new Ereignis(schnitt.gibX(),vorg, nachf, schnitt));
					}
				}
			} else { /* Ereignis.SCHNITTPUNKT */
				Segment oberes = aktuellesEreignis.gibOberesSegment();
				Segment unteres = aktuellesEreignis.gibUnteresSegment();

				System.out.println("Schnitt von "+oberes+" mit "+unteres+"="+aktuellesEreignis.gibSchnittpunkt());
				sweepSS.swap(zeit, oberes, unteres);

				Segment vorg = sweepSS.pred(zeit, unteres);
				if(vorg != null) {
					Punkt schnitt = vorg.schnittPunkt(unteres);
					if(schnitt != null) {
						if(schnitt.gibX() >= zeit)
							ereignisse.fuegeEin(new Ereignis(schnitt.gibX(), vorg,unteres, schnitt));
					}
				}
				Segment nachf = sweepSS.succ(zeit, oberes);
				if(nachf != null) {
					Punkt schnitt = nachf.schnittPunkt(oberes);
					if(schnitt != null) {
						if(schnitt.gibX() >= zeit)
							ereignisse.fuegeEin(new Ereignis(schnitt.gibX(), oberes, nachf, schnitt));
					}
				}

			}
		}
	}


	private static Segment makeseg(double x1, double y1, double x2, double y2) {
		Punkt p1 =new Punkt(x1,y1);
		Punkt p2=new Punkt(x2,y2);
		return new Segment(p1,p2);
	}
	public static void main(String argv[]) {
		GeomObjektMenge segs1 = new GeomObjektMenge();
		GeomObjektMenge segs2 = new GeomObjektMenge();

		/* Start/endpunkte mussen alle verschieden sein !*/
		segs1.add(makeseg(45,25,25,45));
		segs1.add(makeseg(10,20,35,46));
		segs1.add(makeseg(11,25,46,40));
		segs1.add(makeseg(20,50,60,80));
		segs1.add(makeseg(55,47,70,60));
		segs1.add(makeseg(65,45,50,60));

		Sweep sw = new Sweep();
		sw.schnittpunkte(segs1,segs2);
		System.exit(0);
	}
}