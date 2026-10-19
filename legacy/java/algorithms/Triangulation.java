package algorithms;

import geometry.*;
import java.util.*;

public class Triangulation extends AbstractGeomAlgorithmus
{
    public Triangulation()
    {
    }
    public GeomObjektMenge berechneAusPunktMenge(PunktMenge pm)
    {
		Object[] punkte = pm.toArray();
		GeomObjektMenge triag = new GeomObjektMenge();
		if(punkte.length >= 3) {
			// Triangulation der ersten drei Punkte
			triag.add(new Segment((Punkt)punkte[0],(Punkt)punkte[1]));
			triag.add(new Segment((Punkt)punkte[1],(Punkt)punkte[2]));
			triag.add(new Segment((Punkt)punkte[2],(Punkt)punkte[0]));
			/* nun fuegen wir inkrementell die restlichen Punkte ein */
			int i;
			for(i=3;i<punkte.length;i++) {
				/* von unserem p aus mit allen sichtbaren Punkte verbinden */
				Punkt p = (Punkt)punkte[i];
				PunktMenge sichtbar=sichtbarePunkte(punkte, i, triag, p);
				Enumeration enum=sichtbar.elements();
				while(enum.hasMoreElements())
				{
					triag.add(new Segment(p, (Punkt)enum.nextElement()));
				}
			}

	    }
		return triag;
    }
    /**
     * ermittelt die von einem Punkt aus sichtbaren Punkte eines Polygons
     */
    private PunktMenge sichtbarePunkte(Object[] punkte, int maxindex, GeomObjektMenge polygon, Punkt vonPunkt)
    {
		PunktMenge sichtbar=new PunktMenge();
		int i;
		for(i=0;i<maxindex;i++) {
			Segment seg = new Segment(vonPunkt, (Punkt)punkte[i]);
			Enumeration enum = polygon.elements();
			boolean schnitt=false;
			while(enum.hasMoreElements() && !schnitt)
			{
				Segment seg2 = (Segment)enum.nextElement();
				if(seg2.schnittPunkt(seg) != null) 	schnitt=true;
			}
			if(!schnitt)
			{
				sichtbar.add((Punkt)punkte[i]);
			}
		}
		return sichtbar;
	}
    public String getName()
    {
	return "Triangulation";
    }
    public String getDescription()
    {
	return "Triangulation";
    }
}

