package exports;

import javax.swing.*;
import java.io.*;
import java.awt.*;
import java.util.*;

import exports.*;
import geometry.*;

/**
 * diese Klasse exportiert die Daten nach XFIG 3.2 Format.
 * Diese k&ouml;nnen dann mit dem bekannten Unix-Zeichenprogramm eingelesen
 * werden und in verschiedene Formate exportiert werden.
 *
 * @author Eric Hambuch
 * @version 1.0 (17.8.2000)
 */
public class XFigExport implements DatenExport
{
    public XFigExport()
    {
    }
    public void parameterFenster(JFrame f)
    {
    }
    public void exportiere(FileOutputStream fout, PunktMenge punkte,
			   GeomObjektMenge objekte, int breite, int hoehe) throws IOException
    {
	PrintWriter ausgabe = new PrintWriter(fout);
	ausgabe.println("#FIG 3.2");  /* Kennung */
	ausgabe.println("Landscape"); /* Orientierung */
	ausgabe.println("Center");    /* Zentrierung */
	ausgabe.println("Inches");    /* Einheiten */
	ausgabe.println("A4");        /* Papier */
	ausgabe.println("100.0");     /* Magnification */
	ausgabe.println("Single");    /* Multi-Page */
	ausgabe.println("-2");        /* transparente Farbe = keine */
        ausgabe.println("1200 2");   /* Aufloesung, Koordinatensystem */
	/* Skalierungsfaktor 1inch = 10 Einheiten oder so ...*/
        double scale = 1200/breite*10;
	Enumeration enum = objekte.elements();
	while(enum.hasMoreElements())
	    {
		GeomObjekt obj = (GeomObjekt)enum.nextElement();
		if(obj instanceof Dreieck) {
		    /* als Polygon speichern */
		    /* Farbe bisher immer schwarz */
		    ausgabe.println("2 3 0 1 0 7 100 0 -1 0.0 0 0 -1 0 0 4");
		    Punkt p1 = ((Dreieck)obj).gibPunkt1();
		    Punkt p2 = ((Dreieck)obj).gibPunkt2();
		    Punkt p3 = ((Dreieck)obj).gibPunkt3();
		    ausgabe.println((int)(p1.gibX()*scale)+" "+
				    (int)(p1.gibY()*scale)+" "+
				    (int)(p2.gibX()*scale)+" "+
				    (int)(p2.gibY()*scale)+" "+
				    (int)(p3.gibX()*scale)+" "+
				    (int)(p3.gibY()*scale)+" "+
				    (int)(p1.gibX()*scale)+" "+
				    (int)(p1.gibY()*scale));
		}
		else if(obj instanceof Gerade) {
		    /* Linie */
		    Segment seg = ((Gerade)obj).clipping(breite,hoehe);
		    if(seg != null) {
		   		 ausgabe.println("2 1 0 1 0 7 100 0 -1 0.0 0 0 -1 0 0 2");
		   		 Punkt p1 = seg.gibStartpunkt();
		   		 Punkt p2 = seg.gibEndpunkt();
		    	ausgabe.println((int)(p1.gibX()*scale)+" "+
				    (int)(p1.gibY()*scale)+" "+
				    (int)(p2.gibX()*scale)+" "+
				    (int)(p2.gibY()*scale));
			}
		}
		else if(obj instanceof Punkt) {
		    ausgabe.println("2 1 0 5 0 7 100 0 -1 0.0 0 1 -1 0 0 1");
		    ausgabe.println((int)(((Punkt)obj).gibX()*scale)+" "+
				    (int)(((Punkt)obj).gibY()*scale));
		}
	    }
	enum = punkte.elements();
	while(enum.hasMoreElements())
	    {
		Punkt p = (Punkt)enum.nextElement();
		ausgabe.println("2 1 0 5 0 7 100 0 -1 0.0 0 1 -1 0 0 1");
		ausgabe.println((int)(p.gibX()*scale)+" "+
				(int)(p.gibY()*scale));
	    }
	ausgabe.close();
    }
}
