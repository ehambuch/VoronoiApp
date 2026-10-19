package exports;

import javax.swing.*;
import java.io.*;
import java.util.*;
import java.awt.*;

import exports.*;
import geometry.*;

public class ASCIIExport implements DatenExport
{
    public ASCIIExport()
    {
    }
    public void parameterFenster(JFrame frame)
    {
    }
    public void exportiere(FileOutputStream fout, PunktMenge punkte, GeomObjektMenge segmente, int breite, int hoehe) throws IOException
    {
	PrintStream ausgabe = new PrintStream(fout);
	ausgabe.println("; Breite, Hoehe");
	ausgabe.println(breite+","+hoehe);
	ausgabe.println("; Datenpunkte von VoroBench");
	ausgabe.println("; x, y, farbcode, gewichtung");
	Enumeration enum = punkte.elements();
	while(enum.hasMoreElements())
	    {
		VoronoiPunkt p = (VoronoiPunkt)enum.nextElement();
		ausgabe.println(p.gibX()+","+p.gibY()+","+p.gibFarbe().gibFarbcode()+","+p.gibGewichtung());
	    }
	ausgabe.println("");
	ausgabe.println("; sonstige Daten (P=Punkt,G=Gerade, H=Halbgerade, S=Segment, K=Kreis");
	ausgabe.println("; ID,startx,starty,endx,endy,(oder Steigung bei Geraden),farbcode");
	enum = segmente.elements();
	while(enum.hasMoreElements()) {
		GeomObjekt o = (GeomObjekt)enum.nextElement();
		if(o instanceof Punkt) {
			Punkt p = (Punkt)o;
			ausgabe.println("P,"+p.gibX()+","+p.gibY()+","+p.gibFarbe().gibFarbcode());
		} else if(o instanceof Segment) {
			Segment s =(Segment)o;
			ausgabe.println("S,"+s.gibStartpunkt().gibX()+","+
				s.gibStartpunkt().gibY()+","+
				s.gibEndpunkt().gibX()+","+
				s.gibEndpunkt().gibY()+","+
				s.gibFarbe().gibFarbcode());
	    } else if(o instanceof Halbgerade) {
			Halbgerade h = (Halbgerade)o;
			ausgabe.println("H,"+h.gibStartpunkt().gibX()+","+h.gibStartpunkt().gibY()+","+
						h.gibSteigungX()+","+h.gibSteigungY()+","+h.gibFarbe().gibFarbcode());
		} else if(o instanceof Gerade) {
			Gerade g = (Gerade)o;
			ausgabe.println("G,"+g.gibStartpunkt().gibX()+","+g.gibStartpunkt().gibY()+","+
			g.gibSteigungX()+","+g.gibSteigungY()+","+g.gibFarbe().gibFarbcode());
		} else if(o instanceof Kreis) {
			Kreis k = (Kreis)o;
			ausgabe.println("K,"+k.gibMittelpunkt().gibX()+","+k.gibMittelpunkt().gibY()+","+k.gibRadius()+
			","+k.gibFarbe().gibFarbcode());
		}
	}
	ausgabe.close();
    }
}
