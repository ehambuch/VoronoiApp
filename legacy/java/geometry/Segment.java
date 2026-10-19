package geometry;

import geometry.*;

public class Segment extends Halbgerade {
 	private Punkt endPunkt;

 	public Segment(Punkt start, Punkt ende) {
		super(start,ende);
		endPunkt=ende;
	}
	public Segment(Punkt start, Punkt ende, Farbe farbe) {
		super(start,ende,farbe);
		endPunkt=ende;
	}

	public void setzeEndpunkt(Punkt ende) {
		endPunkt=ende;
	}
	public Punkt gibEndpunkt() {
		return endPunkt;
	}
	/* diese Methoden werden hier nicht unterstuetzt */
	public void setzeSteigung(double x, double y) {
		// nicht unterstuetzt !
	}
    /* nicht sinnvoll */
	public double gibSteigungX() { return endPunkt.gibX()-startPunkt.gibX(); }
	public double gibSteigungY() { return endPunkt.gibY()-endPunkt.gibY(); }

	public void zeichne(java.awt.Graphics g) {
		g.setColor(farbe.gibColor());
		g.drawLine((int)startPunkt.gibX(),(int)startPunkt.gibY(),(int)endPunkt.gibX(),(int)endPunkt.gibY());
	}

	/**
	 * ermittelt einen (eventuellen) Schnittpunkt zweier Segmente.
	 * Es werden nur &quot;echte&quot; Schnittpunkte gefunden (also keine Enden)
	 *
	 * @param Segment mitSegment das zweite Segment
	 * @return Punkt der Schnittpunkt der beiden Segmente oder <VAR>null</VAR>
	 */
	public Punkt schnittPunkt(Segment mitSegment) {
		double x1 = startPunkt.gibX();
		double y1 = startPunkt.gibY();
		double x2 = endPunkt.gibX();
		double y2 = endPunkt.gibY();
		double x3 = mitSegment.gibStartpunkt().gibX();
		double y3 = mitSegment.gibStartpunkt().gibY();
		double x4 = mitSegment.gibEndpunkt().gibX();
		double y4 = mitSegment.gibEndpunkt().gibY();
		double s;
		/* Punkte erstmal sortieren */
		if(x2 < x1) { s=x1; x1=x2; x2=s; s=y1; y1=y2; y2=s; }
		if(x4 < x3) { s=x3; x3=x4; x4=s; s=y3; y3=y4; y4=s; }
		if(x2 < x3 || x1 > x4) return null; // Intervall ueberschneiden sich nicht
		if(y2 < y1) { s=x1; x1=x2; x2=s; s=y1; y1=y2; y2=s; }
		if(y4 < y3) { s=x3; x3=x4; x4=s; s=y3; y3=y4; y4=s; }
		if(y2 < y3 || y1 > y4) return null; // Intervall ueberschneiden sich nicht
		/* wir stellen das Segment dar als
	           (x,y) = (x1,y1) + t*(x2-x1,y2-y1)  mit t aus [0,1] !
	           und berechnen jetzt das t !*/
		double t1 = (x3-x1)*(y3-y4)-(x3-x4)*(y3-y1);
		double tdiv = (x2-x1)*(y3-y4)-(y2-y1)*(x3-x4);
		if (tdiv == 0.0) return null;  // liegen parallel
		t1 = t1/tdiv;
		if(t1 <= 0.0 || t1 >= 1.0) return null; // schneiden nicht Segment (aber die Gerade!)
		/* und die Probe mit dem anderen Segment t2 in [0,1] */
	        double t2 = (x2-x1)*(y3-y1)-(x3-x1)*(y2-y1);
		t2=t2/tdiv;
		if(t2 <=0.0 || t2 >=1.0) return null;

		return new Punkt(x1+t1*(x2-x1),y1+t1*(y2-y1));
    }
    public Punkt schnittPunkt(Halbgerade halbgerade) {
		return halbgerade.schnittPunkt(this);
	}
	public Punkt schnittPunkt(Gerade gerade) {
		return gerade.schnittPunkt(this);
	}

	 /**
	  * beschneidet das Segment in den Bereich (0,0)-(xmax,ymax)
	  * (Clipping-Algorithmus nach Cohen-Sutherland)
	  *
	  * @param double xmax
	  * @param double ymax
	  * @return Segment ein Segment innerhalb (0,0)-(xmax,ymax) oder <VAR>null</VAR>, wenn Gerade gar nicht im Fenster erscheint.
	  */
	public Segment clipping(double xmax, double ymax) {
			double x1 = startPunkt.gibX();
			double y1 = startPunkt.gibY();
			double x2 = endPunkt.gibX();
			double y2 = endPunkt.gibY();

			double coords[]=cohensutherlandclip(x1,y1,x2,y2,xmax,ymax);
			if (coords != null) {
				return new Segment(new Punkt(coords[0],coords[1]),new Punkt(coords[2],coords[3]));
			}
			return null;
	}
	public boolean equals(Object o) {
		if(o instanceof Segment) {
			Punkt ps = ((Segment)o).gibStartpunkt();
			Punkt pe = ((Segment)o).gibEndpunkt();
			if((startPunkt.equals(ps) && endPunkt.equals(pe)) ||
				(startPunkt.equals(pe) && endPunkt.equals(ps))) return true;
		}
		return false;
	}
	public String toString() {
		return (String)startPunkt.toString()+"-"+endPunkt.toString();
	}
}