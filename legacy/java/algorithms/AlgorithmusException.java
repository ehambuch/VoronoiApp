package algorithms;

/**
 * diese Exception wird von einem Algorithmus ausgeworfen, wenn ein
 * schwerer Fehler bei der Berechnung auftrat (z.B. ung&uuml;ltige Eingabewerte),
 * interner Verarbeitungsfehler etc.
 *
 * @author Eric Hambuch
 * @version 1.0 (18.8.2000)
 * @see GeometrischerAlgorithmus
 * @see java.lang.Exception
 */
public class AlgorithmusException extends Exception {
	public AlgorithmusException() {
		super();
	}
	public AlgorithmusException(String s) {
		super(s);
	}
}