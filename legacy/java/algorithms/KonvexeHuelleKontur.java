package algorithms;

import java.util.*;
import geometry.*;

/**
 * Berechnung der konvexen H&uuml;lle einer Punktmenge
 * mittels Konturpolygon
 *
 * @author Eric Hambuch
 * @version 1.2 (4.9.2000)
 */
public class KonvexeHuelleKontur extends AbstractGeomAlgorithmus
{
    public KonvexeHuelleKontur()
    {
    }
    public GeomObjektMenge berechneAusPunktMenge(PunktMenge pm)
    {
	    PunktMenge obereKontur1 = new PunktMenge(), untereKontur1 = new PunktMenge();
	    PunktMenge obereKontur2 = new PunktMenge(), untereKontur2 = new PunktMenge();
            GeomObjektMenge segmente = new GeomObjektMenge();
	    Object[] punkte = pm.toArray();
	    if(punkte.length >= 3) {
	    	sortierenX(punkte);
	    	Punkt p1 = (Punkt)punkte[0];
	    	double MinY = p1.gibY();
			double MaxY = MinY;
	    	int i;
	    	/* obere/untere Kontur von links */
	    	obereKontur1.add(p1);
	    	untereKontur1.add(p1);
			for(i=1;i<punkte.length;i++) {
				Punkt q = (Punkt)punkte[i];
				if(q.gibY() <= MinY) {
					MinY = q.gibY();
					obereKontur1.add(q);
				}
				if(q.gibY() >= MaxY) {
				   MaxY = q.gibY();
				   untereKontur1.add(q);
			   }
			}
			/* und gleich glattziehen */
			i=0;
			while(i < obereKontur1.size()-2) {
				p1 = (Punkt)obereKontur1.elementAt(i);
				Punkt p2 = (Punkt)obereKontur1.elementAt(i+1);
				Punkt q = (Punkt)obereKontur1.elementAt(i+2);
				/* liegt q innerhalb von p1-p2 (dann loeschen) oder ausserhalb ? */
				if(Dreieck.dreiecksFlaeche(p1,p2,q) < 0.0) {
					obereKontur1.remove(i+1); if(i>0) i--;  /* evtl.auch vorherigen Punkt erneut!! glattziehen !*/
				} else i=i+1;
			}
			i=0;
			while(i < untereKontur1.size()-2) {
				p1 = (Punkt)untereKontur1.elementAt(i);
				Punkt p2 = (Punkt)untereKontur1.elementAt(i+1);
				Punkt q = (Punkt)untereKontur1.elementAt(i+2);
				/* liegt q innerhalb von p1-p2 (dann loeschen) oder ausserhalb ? */
				if(Dreieck.dreiecksFlaeche(p1,p2,q) > 0.0) {
					untereKontur1.remove(i+1); if(i>0) i--; /* evtl. auch vorherigen Punkt erneut!! glattziehen */
				} else i=i+1;
			}

			/* nun dasselbe mit Kontur von rechts */
			p1 = (Punkt)punkte[punkte.length-1];
			MinY = p1.gibY();
			MaxY = MinY;
			obereKontur2.add(p1);
			untereKontur2.add(p1);
			for(i=punkte.length-2;i>=0;i--) {
				Punkt q = (Punkt)punkte[i];
				if(q.gibY() <= MinY) {
					MinY = q.gibY();
					obereKontur2.add(q);
				}
				if(q.gibY() >= MaxY) {
				   MaxY = q.gibY();
				   untereKontur2.add(q);
			   }
			}
			/* und gleich glattziehen */
			i=0;
			while(i < obereKontur2.size()-2) {
				p1 = (Punkt)obereKontur2.elementAt(i);
				Punkt p2 = (Punkt)obereKontur2.elementAt(i+1);
				Punkt q = (Punkt)obereKontur2.elementAt(i+2);
				/* liegt q innerhalb von p1-p2 (dann loeschen) oder ausserhalb ? */
				if(Dreieck.dreiecksFlaeche(p1,p2,q) > 0.0) {
					obereKontur2.remove(i+1); if(i>0) i--;
				} else i=i+1;
			}
			i=0;
			while(i < untereKontur2.size()-2) {
				p1 = (Punkt)untereKontur2.elementAt(i);
				Punkt p2 = (Punkt)untereKontur2.elementAt(i+1);
				Punkt q = (Punkt)untereKontur2.elementAt(i+2);
				/* liegt q innerhalb von p1-p2 (dann loeschen) oder ausserhalb ? */
				if(Dreieck.dreiecksFlaeche(p1,p2,q) < 0.0) {
					untereKontur2.remove(i+1); if(i>0) i--;
				} else i=i+1;
			}

			/* aus den Konturpunkten werden nun die Segmente konstruiert (im Uhrzeigersinn) */
			Enumeration enum = obereKontur1.elements();
			p1 = (Punkt)enum.nextElement();
			while(enum.hasMoreElements())
			{
				Punkt p2 = (Punkt)enum.nextElement();
				if(p1 != p2) segmente.add(new Segment(p1,p2));
				p1=p2;
			}
			for(i=obereKontur2.size()-2;i>=0;i--) // da wir von rechts nach links ermittelt haben !
			{
				Punkt p2 = (Punkt)obereKontur2.elementAt(i);
				if(p1 != p2) segmente.add(new Segment(p1,p2));
				p1=p2;
			}
			enum = untereKontur2.elements();
			enum.nextElement();
			while(enum.hasMoreElements()) {
				Punkt p2 =(Punkt)enum.nextElement();
				if(p1 != p2) segmente.add(new Segment(p1,p2));
				p1=p2;
			}
			for(i=untereKontur1.size()-2;i>=0;i--)
			{
				Punkt p2=(Punkt)untereKontur1.elementAt(i);
				if(p1 != p2) segmente.add(new Segment(p1,p2));
				p1=p2;
			}

		}
		return segmente;
    }
    private void sortierenX(Object[] punkte)
    {
		// einfacher Bubblesort ;-))
		boolean fertig = false;
		while(!fertig)
		{
			fertig=true;
			int i;
			for(i=0;i<punkte.length-1;i++)
			{
				Punkt p1 = (Punkt)punkte[i];
				Punkt p2 = (Punkt)punkte[i+1];
				if(p1.gibX() > p2.gibX())
				{
					punkte[i+1]=p1;
					punkte[i]=p2;
					fertig=false;
				}
			}
		}
	}
    public String getName()
    {
	return "Konvexe Hülle";
    }
    public String getDescription()
    {
	return "Berechnung der konvexen Hülle mittels Konturpolygon";
    }
}
