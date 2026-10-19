package algorithms;
import algorithms.*;
import geometry.*;
import java.util.*;

/**
 * erzeugt den Umkreis von drei Punkten. Diese m&uuml;ssen zuvor markiert worden sein.
 *
 * @author Eric Hambuch
 * @version 1.1 (29.8.2000)
 */
public class Umkreis extends AbstractGeomAlgorithmus
{
   public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte)
   {
	   Object[] points = punkte.toArray();
	   GeomObjektMenge menge = new GeomObjektMenge();
	   Enumeration enum = punkte.elements();
	   Punkt p1=null,p2=null,p3=null;
	   while(enum.hasMoreElements()) {
		   VoronoiPunkt p = (VoronoiPunkt)enum.nextElement();
		   if(p.gibMarkierung()) {
			  p1=p2; p2=p3; p3 = p;
		   }
	   }
	   if(p1 != null && p2 != null && p3 != null) {
		   menge.add(new Kreis(p1,p2,p3));
	   }
	   return menge;
   }
   public String getName() { return "Umkreis";}
   public String getDescription() { return "Umkreis von 3 markierten Punkten"; }
}
