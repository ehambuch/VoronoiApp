package geometry;

import geometry.Gerade;


/**
 * diese Klasse stellt eine Halbgerade in der Ebene dar
 */
public class Halbgerade extends Gerade {

	public Halbgerade(Punkt startPunkt, Punkt p2) {
		super(startPunkt,p2);
	}
	public Halbgerade(Punkt startPunkt, Punkt p2, Farbe farbe) {
		super(startPunkt,p2,farbe);
	}
	public Halbgerade(Punkt startPunkt, double steigungx, double steigungy) {
		super(startPunkt,steigungx, steigungy);
	}

	public void zeichne(java.awt.Graphics g) {
		/* Punkte in normales Koordinatensystem transformieren,
		   ACHTUNG: bei Steigung ist zu beachten, daß (1,1) != (-1,-1) da ja auch Richtung wichtig !! */
		int x1,x2,y1,y2;
		if(steigungx == 0.0) {
			// senkrechte (parallel zu Y-Achse)
			x1=(int)startPunkt.gibX();
			x2=x1;
			y1=(int)startPunkt.gibY();
			if(steigungy >= 0.0) y2=+5000; else y2=-5000;
		}
		else {
			x1=(int)startPunkt.gibX();
			y1=(int)startPunkt.gibY();
			if(steigungx > 0.0) x2=+5000; else x2=-5000;
			double t = (x2-startPunkt.gibX())/steigungx;
			y2 = (int)(startPunkt.gibY()+t*steigungy);
		}
		g.setColor(farbe.gibColor());
		g.drawLine(x1,y1,x2,y2);
	}

	public Punkt schnittPunkt(Gerade gerade) {
		return gerade.schnittPunkt(this);
	}
	public Punkt schnittPunkt(Halbgerade halbgerade) {
		double x1 = startPunkt.gibX();
		double y1 = startPunkt.gibY();
		double x2 = halbgerade.gibStartpunkt().gibX();
		double y2 = halbgerade.gibStartpunkt().gibY();
		double x2s = halbgerade.gibSteigungX();
		double y2s = halbgerade.gibSteigungY();

		double t1 = -(x2-x1)*y2s+(y2-y1)*x2s;
		double tdiv = -(steigungx*y2s)+(steigungy*x2s);
		if (tdiv == 0.0) return null;  // liegen parallel
		t1 = t1/tdiv;
		if(t1 <= 0.0) return null; // nur t>0.0 erlaubt bei Halbebenen
		double t2 = steigungx*(y2-y1)-steigungy*(x2-x1);
		t2=t2/tdiv;
		if(t2 <= 0.0) return null;
		return new Punkt(x1+t1*steigungx,y1+t1*steigungy);
	}
    public Punkt schnittPunkt(Segment mitSegment) {
		double x1 = startPunkt.gibX();
		double y1 = startPunkt.gibY();
		double x2 = mitSegment.gibStartpunkt().gibX();
		double y2 = mitSegment.gibStartpunkt().gibY();
		double x2s = mitSegment.gibEndpunkt().gibX();
		double y2s = mitSegment.gibEndpunkt().gibY();

		double t1 = -(x2-x1)*y2s+(y2-y1)*x2s;
		double tdiv = -(steigungx*y2s)+(steigungy*x2s);
		if (tdiv == 0.0) return null;  // liegen parallel
		t1 = t1/tdiv;
		if(t1 <= 0.0) return null;
		/* und die Probe mit dem anderen Segment t2 in [0,1] , prueft, ob wirklich das Segment
			getroffen wird */
		double t2 = steigungx*(y2-y1)-steigungy*(x2-x1);
		t2=t2/tdiv;
		if(t2 <= 0.0 || t2 >= 1.0) return null;
		return new Punkt(x1+t1*steigungx,y1+t1*steigungy);
	}

    /**
	 * beschneidet die Halbgerade in den Bereich (0,0)-(xmax,ymax)
	 * (Clipping-Algorithmus nach Cohen-Sutherland)
	 *
	 * @param double xmax
	 * @param double ymax
	 * @return Segment ein Segment innerhalb (0,0)-(xmax,ymax) oder <VAR>null</VAR>, wenn Gerade gar nicht im Fenster erscheint.
	 */
	public Segment clipping(double xmax, double ymax) {
		double x1 = startPunkt.gibX();
		double y1 = startPunkt.gibY();
		double x2 = startPunkt.gibX()+10000*steigungx; // nicht ganz koscher!
		double y2 = startPunkt.gibY()+10000*steigungy;

		double coords[]=cohensutherlandclip(x1,y1,x2,y2,xmax,ymax);
		if (coords != null) {
			return new Segment(new Punkt(coords[0],coords[1]),new Punkt(coords[2],coords[3]));
		}
		return null;
	}
 	public String toString() {
		return (String)"Halbgerade "+startPunkt.toString()+"+[0,+inf]*("+steigungx+","+steigungy+")";
    }
}