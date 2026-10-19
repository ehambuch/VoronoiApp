package algorithms;
import algorithms.*;
import geometry.*;

/** abstrakte Superklasse f&uuml;r alle geometrischen Algorithmen.
 *
 * @author Eric Hambuch
 * @version 1.0 (17.8.2000)
 * @see GeometrischerAlgorithmus
 */
abstract public class AbstractGeomAlgorithmus implements GeometrischerAlgorithmus
{
   public abstract GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException;
   public GeomObjektMenge berechneInkrementell(PunktMenge punkte, GeomObjektMenge segmente, Punkt neuerPunkt) throws AlgorithmusException
   {
     /* falls Algorithmus keine inkrementelle Konstruktion unterstützt */
     PunktMenge neuePunkte = (PunktMenge)punkte.clone();
     neuePunkte.add(neuerPunkt);
     return berechneAusPunktMenge(neuePunkte);
   }
   public abstract String getName();
   public String getDescription() { return ""; }
}
