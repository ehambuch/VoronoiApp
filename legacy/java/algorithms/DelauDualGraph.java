package algorithms;

import algorithms.*;
import geometry.*;

// ARGH: geht besser: statt Verweise zerstoeren einfach die Variable "besucht" verwenden!
public class DelauDualGraph extends AbstractGeomAlgorithmus {
	public DelauDualGraph() {
	}

	public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException {
		Delaunay delaunay = new Delaunay();
		GeomObjektMenge graph = delaunay.berechneAusPunktMenge(punkte);
		if(graph.size() > 1)
		{
			dualerGraph((DelauDreieck)graph.elementAt(0), graph);
		}
		return graph;
	}
	/** erzeugt aus Menge von DelauDreiecken den dualen Graph
	 * mittels Graphendurchlauf. Zuvor mu&szlig: das Flag <VAR>besucht</VAR> aller DelauDreiecke zur&uuml;ckgesetzt werden!
	 *
	 * @param DelauDreieck dreieck Startdreieck
	 * @param GeomObjektMenge graph Menge f&uuml;r Graphen (mu&szlig; zuvor initialisiert werden!)
	 */
	void dualerGraph(DelauDreieck dreieck, GeomObjektMenge graph) {
		if(!dreieck.besucht) {
			/*Punkt mittelp = new Punkt((dreieck.gibPunkt1().gibX()+dreieck.gibPunkt2().gibX()+dreieck.gibPunkt3().gibX())/3,
										(dreieck.gibPunkt1().gibY()+dreieck.gibPunkt2().gibY()+dreieck.gibPunkt3().gibY())/3);
			*/
			Punkt mittelp = new Kreis(dreieck.gibPunkt1(), dreieck.gibPunkt2(), dreieck.gibPunkt3()).gibMittelpunkt();
			if(dreieck.nachbar12!=null) {
				DelauDreieck dreieck2 = dreieck.nachbar12;
				if(!dreieck2.besucht) {
					/*Punkt mittelp2= new Punkt((dreieck2.gibPunkt1().gibX()+dreieck2.gibPunkt2().gibX()+dreieck2.gibPunkt3().gibX())/3,
										(dreieck2.gibPunkt1().gibY()+dreieck2.gibPunkt2().gibY()+dreieck2.gibPunkt3().gibY())/3);*/
					Punkt mittelp2 = new Kreis(dreieck2.gibPunkt1(), dreieck2.gibPunkt2(), dreieck2.gibPunkt3()).gibMittelpunkt();
					graph.add(new Segment(mittelp, mittelp2, new Farbe(2)));
				}
			}
			if(dreieck.nachbar23!=null) {
				DelauDreieck dreieck2 = dreieck.nachbar23;
				if(!dreieck2.besucht) {
					/*Punkt mittelp2= new Punkt((dreieck2.gibPunkt1().gibX()+dreieck2.gibPunkt2().gibX()+dreieck2.gibPunkt3().gibX())/3,
										(dreieck2.gibPunkt1().gibY()+dreieck2.gibPunkt2().gibY()+dreieck2.gibPunkt3().gibY())/3);*/
					Punkt mittelp2 = new Kreis(dreieck2.gibPunkt1(), dreieck2.gibPunkt2(), dreieck2.gibPunkt3()).gibMittelpunkt();
					graph.add(new Segment(mittelp, mittelp2, new Farbe(2)));
				}
			}
			if(dreieck.nachbar31!=null) {
				DelauDreieck dreieck2 = dreieck.nachbar31;
				if(!dreieck2.besucht) {
					/*Punkt mittelp2= new Punkt((dreieck2.gibPunkt1().gibX()+dreieck2.gibPunkt2().gibX()+dreieck2.gibPunkt3().gibX())/3,
										(dreieck2.gibPunkt1().gibY()+dreieck2.gibPunkt2().gibY()+dreieck2.gibPunkt3().gibY())/3);*/
					Punkt mittelp2 = new Kreis(dreieck2.gibPunkt1(), dreieck2.gibPunkt2(), dreieck2.gibPunkt3()).gibMittelpunkt();
					graph.add(new Segment(mittelp, mittelp2, new Farbe(2)));
				}
			}
			dreieck.besucht = true;
			if(dreieck.nachbar12 != null) dualerGraph(dreieck.nachbar12, graph);
			if(dreieck.nachbar23 != null) dualerGraph(dreieck.nachbar23, graph);
			if(dreieck.nachbar31 != null) dualerGraph(dreieck.nachbar31, graph);
		}
	}

	public String getName() { return "DelauDualGraph"; }
	public String getDescription() { return "Delaunaytriangulation mit dualem Graph"; }
}