package algorithms;

import algorithms.*;
import geometry.*;

/**
 * dieses Interface beschreibt einen geometrischen Algorithmus
 * der implementiert werden kann.
 *
 * @author Eric Hambuch
 * @version 1.0 (10.8.2000)
 */
public interface GeometrischerAlgorithmus
{
    /**
     * der Algorithmus berechnet aus einer gegebenen Punktmenge
     * eine Menge mit Segmenten, die die berechnete Struktur
     * repr&auml;sentieren (z.B. Voronoidiagramm).
     *
     * @param PunktMenge punkt die Menge der Datenpunkte
     * @return GeomObjektMenge die berechneten Liniensegmente und Punkte
     */
    public GeomObjektMenge berechneAusPunktMenge(PunktMenge punkte) throws AlgorithmusException;
    /**
     * berechnet eine Struktur inkrementell neu, wenn zu der Menge <EM>punkte</EM> ein neuer Punkt
     * hinzugef&uuml;gt wird (dieser darf in <EM>punkte</EM> NOCH nicht enthalten sein!).
     *
     * @param PunktMenge punkte die Menge der Datenpunkte ohne <VAR>neuerPunkt</VAR>
     * @param GeomObjektMenge segmente die Menge der bisherigen Segmente von <EM>berechneAusPunktMenge</EM>
     * @param Punkt neuerPunkt ein neu hinzugef&uuml;gter Punkt
     * @return GeomObjektMenge die Menge der neuen Segmente
     * @see berechneAusPunktMenge
     */

     // DAS IST ALLES NOCH NICHT DURCHDACHT, Z.B. WEGEN INTERNE ZUSTAENDE DES OBJECTS ETC
    public GeomObjektMenge berechneInkrementell(PunktMenge punkte, GeomObjektMenge segmente, Punkt neuerPunkt) throws AlgorithmusException;
    /**
     * liefert eine kurze Bezeichnung des Algorithmus
     *
     * @return String der Name
     */
    public String getName();
    /**
     * liefert eine l&auml;ngere Beschreibung des Algorithmus
     *
     * @return String Beschreibung
     */
    public String getDescription();
}
