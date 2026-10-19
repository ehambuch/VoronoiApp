package geometry;

import java.awt.Color;

/**
 * diese Klasse speichert die &quot;Farbe&quot; eines geometrischen Objektes.
 * Es stehen eine feste Anzahl von vorgegebenen Farben zur Verf&uuml;gung.
 *
 * @author Eric Hambuch
 * @version 1.0 (8.8.2000)
 * @see GeomObjekt
 */

public class Farbe implements java.io.Serializable
{
    public static final int FARBE_SCHWARZ = 0;
    public static final int FARBE_WEISS = 1;
    public static final int FARBE_ROT = 2;
    public static final int FARBE_GRUEN = 3;
    public static final int FARBE_BLAU = 4;
    public static final int FARBE_GELB = 5;
    public static final int FARBE_ORANGE = 6;
	public static final int FARBE_PINK = 7;
	public static final int FARBE_CYAN = 8;
	public static final int FARBE_MAGENTA = 9;

    public static final int FARBE_MAX = FARBE_MAGENTA;

    private static final java.awt.Color colors[] =
    { Color.black, Color.white, Color.red, Color.green, Color.blue,
      Color.yellow, Color.orange, Color.pink, Color.cyan, Color.magenta };

    private int farbcode;

    public Farbe(int farbe)
    {
		setzeFarbcode(farbe);
    }
    /**
     * setzt den neuen Farbwert anhand des Farbcodes.
     *
     * @param farbe die neue Farbe
     */
    public void setzeFarbcode(int farbe)
    {
		if(farbe > FARBE_MAX)
		    farbcode = farbe % FARBE_MAX;
		else
		    farbcode = farbe;
    }
    public int gibFarbcode()
    {
		return farbcode;
    }
    /**
     * liefert eine Repr&auml;sentation der gespeicherten Farbe
     * als java.awt.Color-Klasse
     *
     * @return java.awt.Color die Farbe
     * @see java.awt.Color
     */
    public java.awt.Color gibColor()
    {
	return colors[farbcode];
    }
    public boolean equals(Object o) {
		if(o instanceof Farbe) {
			return (farbcode == ((Farbe)o).gibFarbcode());
		} else return false;
	}
    public String toString()
    {
	return (String)"Farbe "+farbcode;
    }
}
