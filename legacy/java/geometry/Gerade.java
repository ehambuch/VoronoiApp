package geometry;

import geometry.*;

/**
 * diese Klasse implementiert eine Gerade in R<SUP>2</SUP>.
 *
 * @author Eric Hambuch
 * @version 1.0 (2.9.2000)
 */
public class Gerade extends GeomObjekt
{
    /* die Gerade wird dargestellt als (x,y) = (x0,y0) + t*(stx,sty) */
	protected Punkt startPunkt;
	protected double steigungx;
	protected double steigungy;


    /* Konstanten fuer Geraden-Clipping */
    private final static int LEFT =1;
    private final static int RIGHT=2;
    private final static int TOP=4;
    private final static int BOTTOM=8;

	/**
	 * erzeugt eine neue Gerade, die durch zwei Punkte gegeben ist.
	 *
	 * @param Punkt p1 erster Punkt
	 * @param Punkt p2 zweiter Punkt (zwecks Steigung)
	 */
	public Gerade(Punkt p1, Punkt p2) {
		startPunkt = p1;
		steigungx = p2.gibX()-p1.gibX();
		steigungy = p2.gibY()-p1.gibY();
	}
	/**
	 * erzeugt eine neue Gerade, die durch zwei Punkte gegeben ist.
	 *
	 * @param Punkt p1 erster Punkt
	 * @param Punkt p2 zweiter Punkt (zwecks Steigung)
	 * @param Farbe farbe Farbe der Gerade
	 */
	public Gerade(Punkt p1, Punkt p2, Farbe farbe) {
		startPunkt = p1;
		steigungx = p2.gibX()-p1.gibX();
		steigungy = p2.gibY()-p1.gibY();
		this.farbe=farbe;
	}
	/**
	 * erzeugt eine neue Gerade, gegeben durch einen Punkt und Steigungswerten definiert ist.
	 *
	 * @param Punkt p1 ein Punkt auf der Gerade
	 * @param double steigungx Steigung in X-Richtung
	 * @param double steigungy Steigung in Y-Richtung
	 */
	public Gerade(Punkt p1, double steigungx, double steigungy) {
		startPunkt = p1;
		this.steigungx= steigungx;
		this.steigungy=steigungy;
	}

    public void setzeStartpunkt(Punkt startPunkt) {
		this.startPunkt=startPunkt;
	}
	public Punkt gibStartpunkt() {
		return startPunkt;
	}
	public void setzeSteigung(double steigungx, double steigungy) {
		this.steigungx=steigungx;
		this.steigungy=steigungy;
	}
	public double gibSteigungX() {
		return steigungx;
	}
	public double gibSteigungY() {
		return steigungy;
	}

	/**
	 * ermittelt einen (eventuellen) Schnittpunkt zweier Geraden
	 *
	 * @param Gerade mitGerade die zweite Gerade
	 * @return Punkt der Schnittpunkt der beiden Gerade oder <VAR>null</VAR>
	 */
	public Punkt schnittPunkt(Gerade mitGerade) {
		double x1 = startPunkt.gibX();
		double y1 = startPunkt.gibY();
		double x2 = mitGerade.gibStartpunkt().gibX();
		double y2 = mitGerade.gibStartpunkt().gibY();
		double x2s = mitGerade.gibSteigungX();
		double y2s = mitGerade.gibSteigungY();

		double t1 = -(x2-x1)*y2s+(y2-y1)*x2s;
		double tdiv = -(steigungx*y2s)+(steigungy*x2s);
		if (tdiv == 0.0) return null;  // liegen parallel
		t1 = t1/tdiv;
		return new Punkt(x1+t1*steigungx,y1+t1*steigungy);
	 }

    /**
     * ermittelt einen Schnittpunkt mit einer Halbgeraden
     *
     * @param Halbgerade mitHalbgerade
     * @return Punkt der Schnittpunkt oder <VAR>null</VAR>
     */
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
		double t2 = steigungx*(y2-y1)-steigungy*(x2-x1);
		t2=t2/tdiv;
		if(t2 <= 0.0) return null;
		return new Punkt(x1+t1*steigungx,y1+t1*steigungy);
   }

	/**
	 * ermittelt einen Schnittpunkt zwischen dieser Gerade und einem Segment
	 *
	 * @param Segment mitSegment
	 * @return Punkt der Schnittpunkt oder <VAR>null</VAR>
	 */
    public Punkt schnittPunkt(Segment mitSegment) {   // FEHLERHAFT DEBUG!
		double x1 = startPunkt.gibX();
		double y1 = startPunkt.gibY();
		double x2 = mitSegment.gibStartpunkt().gibX();
		double y2 = mitSegment.gibStartpunkt().gibY();
		double x3 = mitSegment.gibEndpunkt().gibX();
		double y3 = mitSegment.gibEndpunkt().gibY();

		double t1 = -(x2-x1)*(y3-y2)+(y2-y1)*(x3-x2);
		double tdiv = -(steigungx*(y3-y2))+(steigungy*(x3-x2));
		if (tdiv == 0.0) return null;  // liegen parallel
		t1 = t1/tdiv;
		/* und die Probe mit dem anderen Segment t2 in [0,1] , prueft, ob wirklich das Segment
		   getroffen wird */
		double t2 = steigungx*(y2-y1)-steigungy*(x2-x1);
		t2=t2/tdiv;
		if(t2 <= 0.0 || t2 >= 1.0) return null;
		return new Punkt(x1+t1*steigungx,y1+t1*steigungy);
	}
	/**
	 * zeichnet die Gerade
	 *
	 * @param Graphics g
	 */
	public void zeichne(java.awt.Graphics g) {
		// Punkte in normales Koordinatensystem...
		int x1,x2,y1,y2;
		if(steigungx == 0.0) {
			// senkrechte (parallel zu Y-Achse
			x1=(int)startPunkt.gibX();
			x2=x1;
			y1=0;
			y2=+5000;
		}
		else {
			double t = -startPunkt.gibX()/steigungx; // t-Faktor für Y-Achsenabschnitt (0,y)
			x1=0;
			y1=(int)(startPunkt.gibY()+t*steigungy);
			t = (5000-startPunkt.gibX())/steigungx;
			x2 = 5000;
			y2 = (int)(startPunkt.gibY()+t*steigungy);
		}
		g.setColor(farbe.gibColor());
		g.drawLine(x1,y1,x2,y2);
	}
	/**
	 * beschneidet die Gerade in den Bereich (0,0)-(xmax,ymax)
	 * (Clipping-Algorithmus nach Cohen-Sutherland)
	 *
	 * @param double xmax
	 * @param double ymax
	 * @return Segment ein Segment innerhalb (0,0)-(xmax,ymax) oder <VAR>null</VAR>, wenn Gerade gar nicht im Fenster erscheint.
	 */
	public Segment clipping(double xmax, double ymax) {
		double x1 = startPunkt.gibX()+10000*steigungx; // nicht ganz koscher, wir hoffen einfach, dass "weit draussen"
		double y1 = startPunkt.gibY()+10000*steigungy;
		double x2 = startPunkt.gibX()-10000*steigungx;
		double y2 = startPunkt.gibY()-10000*steigungy;


		double coords[]=cohensutherlandclip(x1,y1,x2,y2,xmax,ymax);
		if (coords != null) {
			return new Segment(new Punkt(coords[0],coords[1]),new Punkt(coords[2],coords[3]));
		}
		return null;
	}
	/**
	 * interne Methode f&uuml;r Cohen-Sutherland-Clipping.
	 * (siehe M.Berger, Computergrafik mit Pascal, Adisson-Wesley)
	 *
	 * @param double x1,y1,x2,y2  Koordinaten der Linie
	 * @param double xmax, ymax   rechter bzw. oberer Rand
	 * @return double[4] neue Koordinaten oder <VAR>null</VAR> falls vollst&auml;ndig ausserhalb des Bereiches
	 */
	protected double[] cohensutherlandclip(double x1, double y1, double x2, double y2, double xmax, double ymax) {
		int dir1=0, dir2=0;  /* Richtungen bestimmen */
		if (x1 < 0)
			dir1 = Gerade.LEFT;
		else if (x1 > xmax)
			dir1 = Gerade.RIGHT;
		if (y1 < 0)
			dir1 += BOTTOM;
		else if (y1 > ymax)
			dir1 += Gerade.TOP;
		if (x2 < 0)
			dir2 = Gerade.LEFT;
		else if (x2 > xmax)
			dir2 = Gerade.RIGHT;
		if (y2 < 0)
			dir2 += Gerade.BOTTOM;
		else if (y2 > ymax)
			dir2 += Gerade.TOP;
		double m=0, minverse=0; /* Steigungen berechnen */
		if(x1 != x2) m = (y2-y1)/(x2-x1);
		if(y1 != y2) minverse = (x2-x1)/(y2-y1);

		double x,y;
		int dir;

		/* beide Punkte liegen in gleichen Bereichen -> ganz aus dem Bild! */
		if((dir1 & dir2) != 0) return null;

		while(dir1 != 0 || dir2 != 0) {
			if(dir1 == 0) {
				dir = dir2;
				x = x2;
				y = y2;
			}
			else {
				dir = dir1;
				x = x1;
				y = y1;
			}
			if((dir & Gerade.LEFT) != 0) {
				/* Clip_Left */
				y = m*(0-x1)+y1;
				x=0;
			} else if((dir & Gerade.RIGHT) != 0) {
				/* Clip_Right */
				y = m*(xmax-x1)+y1;
				x = xmax;
			} else if((dir & Gerade.BOTTOM) != 0) {
				/* Clip_Buttom*/
				x = minverse*(0-y1)+x1;
				y=0;
			} else if((dir & Gerade.TOP) != 0) {
				/* Clip_Top */
				x=minverse*(ymax-y1)+x1;
				y=ymax;
			}
			if(dir == dir1) {
				x1 = x;
				y1 = y;
				dir1 = 0;
				if (x1 < 0)
					dir1 = Gerade.LEFT;
				else if (x1 > xmax)
					dir1 = Gerade.RIGHT;
				if (y1 < 0)
					dir1 += Gerade.BOTTOM;
				else if (y1 > ymax)
					dir1 += Gerade.TOP;
			} else {
				x2 = x;
				y2 = y;
				dir2 = 0;
				if (x2 < 0)
					dir2 = Gerade.LEFT;
				else if (x2 > xmax)
					dir2 = Gerade.RIGHT;
				if (y2 < 0)
					dir2 += Gerade.BOTTOM;
				else if (y2 > ymax)
					dir2 += Gerade.TOP;
			}
		}
		double koords[] = new double[4];
		koords[0]=x1;
		koords[1]=y1;
		koords[2]=x2;
		koords[3]=y2;
		return koords;
	}

	public String toString() {
		return (String)"Gerade "+startPunkt.toString()+"+t*("+steigungx+","+steigungy+")";
    }

}