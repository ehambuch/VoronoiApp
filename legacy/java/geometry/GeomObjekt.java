package geometry;

import geometry.*;

/**
 * Superklasse f&uuml;r alle geometrischen Objekte.
 *
 * @author Eric Hambuch
 * @version 1.0 (20.8.2000)
 */
public abstract class GeomObjekt implements java.io.Serializable {
	protected Farbe farbe=new Farbe(Farbe.FARBE_SCHWARZ);

	/**
	 * setzt die neue Farbe des Objektes.
	 *
	 * @param Farbe farbe die neue Farbe
	 */
	public void setzeFarbe(Farbe farbe) { this.farbe=farbe; }
	/**
	 * liefert die aktuelle Farbe des Objektes.
	 *
	 * @return Farbe aktuelle Farbe
	 */
	public Farbe gibFarbe() { return farbe; }
	/**
	 * zeichnet das Objekt in einer Zeichenfl&auml;che.
	 * Diese Methode mu&szlig; von den einzelnen Objekten implementiert werden.
	 *
	 * @param java.awt.Graphics g
	 */
	public abstract void zeichne(java.awt.Graphics g);
}