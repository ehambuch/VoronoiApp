package geometry;
import geometry.*;

/**
 * enth&auml;lt einen Datenpunkt f&uuml;r ein Voronoidiagramm.
 * Zu den Koordinaten k&ouml;nnen noch Eigenschaften wie <EM>Farbe</EM>
 * und <EM>Gewichtung</EM> gespeichert werden. Au&szlig;erdem kann ein Punkt (z.B. f&uuml;r bestimmte Algorithmen)
 * markiert werden.
 *
 * @author Eric Hambuch
 * @version 1.1 (23.8.2000)
 */
public class VoronoiPunkt extends Punkt
{
    protected double gewichtung;
    protected boolean markiert;

    public VoronoiPunkt(double x, double y)
    {
		super(x,y);
		this.farbe=new Farbe(0);
		gewichtung=1.0;
		markiert=false;
    }
    public VoronoiPunkt(double x, double y, Farbe farbe)
    {
		super(x,y);
		this.farbe=farbe;
		gewichtung=1.0;
		markiert=false;
    }
    public VoronoiPunkt(double x, double y, Farbe farbe, double gewichtung)
    {
		super(x,y);
		this.farbe=farbe;
		this.gewichtung=gewichtung;
		markiert=false;
    }

    public double gibGewichtung() { return gewichtung; }
    public void setzeGewichtung(double gewichtung) { this.gewichtung=gewichtung; }

    public void setzeMarkierung(boolean markierung) { this.markiert = markierung; }
    public boolean gibMarkierung() { return markiert; }

    public String toString()
    {
		return (String)super.toString()+": "+farbe.toString()+";"+gewichtung+";"+markiert;
    }
}
