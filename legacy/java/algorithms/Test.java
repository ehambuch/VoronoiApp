package algorithms;
import geometry.*;
import algorithms.*;

import java.util.*;

/**
 * Testklasse, um verschiedene andere Klassen auszutesten
 */
public class Test extends AbstractGeomAlgorithmus
{
	public Test() { }
	public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException {
	  	GeomObjektMenge geos = new GeomObjektMenge();
	  	GeomObjektMenge p1 = new GeomObjektMenge();
	  	p1.add(new Punkt(25,25));
	  	p1.add(new Punkt(50,25));
	  	p1.add(new Punkt(50,100));
	  	p1.add(new Punkt(25,100));
	  	Polygon poly1 = new Polygon(p1);

	  	GeomObjektMenge p2 = new GeomObjektMenge();
	  	p2.add(new Punkt(40,50));
	  	p2.add(new Punkt(80,50));
	  	p2.add(new Punkt(80,60));
	  	p2.add(new Punkt(40,60));

	  	Polygon poly2 = new Polygon(p2);

	  	geos.add(poly1);
	  	geos.add(poly2);

	  	geos.add(poly1.minus(poly2));
	  	return geos;
	}
	public String getName() {
	   return "Test";
	}
}