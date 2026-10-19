package algorithms;

import geometry.*;

/* Die Implementierung ist irgendwie ungeschickt (nicht OOP) ?!
*/
class VoronoiKante extends GeomObjekt {
	public VoronoiKante naechste;
	public Punkt punktlinks;
	public Punkt punktrechts;
	public Gerade kante;

	/**
	 * setzt die neue Farbe des Objektes.
	 *
	 * @param Farbe farbe die neue Farbe
	 */
	public void setzeFarbe(Farbe farbe) {
		this.farbe=farbe;
		if(kante != null) kante.setzeFarbe(farbe);
	}
	/**
	 * liefert die aktuelle Farbe des Objektes.
	 *
	 * @return Farbe aktuelle Farbe
	 */
	public Farbe gibFarbe() {
		if(kante != null) return kante.gibFarbe();
		return farbe;
	}
	/**
	 * zeichnet das Objekt in einer Zeichenfl&auml;che.
	 *
	 * @param java.awt.Graphics g
	 */
	public void zeichne(java.awt.Graphics g) {
		if(kante != null) kante.zeichne(g);
	}
}