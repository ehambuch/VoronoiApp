package algorithms;
import geometry.*;

/** diese Hilfsklasse dient zur Speicherung der Delaunay-Dreiecke,
 *  diese werden in einem ungerichteten Graphen miteinander verkettet
 *
 *  Diese Klasse steht innerhalb des Pakets auch anderen Algorithmen (z.B: Voronoidiagramm)
 *  zur Verf&uuml;gung.
 *
 *  @author Eric Hambuch
 *  @version 1.1 (23.8.2000)
 *  @see Delaunay
 */
class DelauDreieck extends Dreieck {
		/* die Dreiecke werden in einem ungerichteten Graphen "verknotet" */
		DelauDreieck nachbar12; /* an Kanten p1-p2 angrenzendes Dreieck */
		DelauDreieck nachbar23;
		DelauDreieck nachbar31;
		// weitere Moeglichkeit: konvexe Huelle zusaetzlich zyklisch verketten

		/* Flag, um Graphendurchlauf zu realisieren */
		boolean besucht;

		DelauDreieck(Punkt p1, Punkt p2, Punkt p3) {
			super(p1,p2,p3);
			nachbar12=null;
			nachbar23=null;
			nachbar31=null;
			besucht = false;
		}
		void setzeNachbarn(DelauDreieck n12, DelauDreieck n23, DelauDreieck n31) {
			nachbar12=n12;
			nachbar23=n23;
			nachbar31=n31;
		}

		/** verbindet dieses Dreieck mit dem Nachbardreieck, falls zwei EckPunkte gemeinsam sind.
		 *  liefert <VAR>true</VAR>, falls dem so ist, sonst <VAR>false</VAR> wenn beide Dreiecke
		 *  nur einen oder keinen Punkt gemeinsam haben und nicht verbunden werden koennen.
		 *  Es wird nur die Verbindung von <EM>diesem</EM> Dreieck zum Nachbarn gesetzt, <EM>nicht</EM>
		 *  die Verbindung vom Nachbarn zu diesem Dreieck; daf&uml;r ist ein umgedrehter Aufruf
		 *  <CODE>nachbar.verbinde(this);</CODE> notwendig!!
		 *
		 * @param DelauDreieck nachbar
		 * @return boolean wurden verbunden oder nicht
		 */
		boolean verbinde(DelauDreieck nachbar) {
			if(nachbar != null && nachbar != this) {
				Punkt p1 = gibPunkt1();
				Punkt p2 = gibPunkt2();
				Punkt p3 = gibPunkt3();
				/* an Kante 12 */
				if(p1 == nachbar.gibPunkt1() && p2 == nachbar.gibPunkt2()) {
					this.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt2() && p2 == nachbar.gibPunkt1()) {
					this.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt3() && p2 == nachbar.gibPunkt2()) {
					this.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt2() && p2 == nachbar.gibPunkt3()) {
					this.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt1() && p2 == nachbar.gibPunkt3()) {
					this.nachbar12 = nachbar;
					return true;
				}
				else if(p1 == nachbar.gibPunkt3() && p2 == nachbar.gibPunkt1()) {
					this.nachbar12 = nachbar;
					return true;
				}

				/* an Kante 23 */
				if(p2 == nachbar.gibPunkt1() && p3 == nachbar.gibPunkt2()) {
					this.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt2() && p3 == nachbar.gibPunkt1()) {
					this.nachbar23 = nachbar;
					return true;
				}

				else if(p2 == nachbar.gibPunkt3() && p3 == nachbar.gibPunkt2()) {
					this.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt2() && p3 == nachbar.gibPunkt3()) {
					this.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt1() && p3 == nachbar.gibPunkt3()) {
					this.nachbar23 = nachbar;
					return true;
				}
				else if(p2 == nachbar.gibPunkt3() && p3 == nachbar.gibPunkt1()) {
					this.nachbar23 = nachbar;
					return true;
				}
				/* an Kante 31 */
				if(p3 == nachbar.gibPunkt1() && p1 == nachbar.gibPunkt2()) {
					this.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt2() && p1 == nachbar.gibPunkt1()) {
					this.nachbar31 = nachbar;
					return true;
				}

				else if(p3 == nachbar.gibPunkt3() && p1 == nachbar.gibPunkt2()) {
					this.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt2() && p1 == nachbar.gibPunkt3()) {
					this.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt1() && p1 == nachbar.gibPunkt3()) {
					this.nachbar31 = nachbar;
					return true;
				}
				else if(p3 == nachbar.gibPunkt3() && p1 == nachbar.gibPunkt1()) {
					this.nachbar31 = nachbar;
					return true;
				}
			}
			return false;
		}
}