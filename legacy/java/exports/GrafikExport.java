package exports;

import javax.swing.*;
import java.util.*;
import java.io.*;
import java.awt.*;
import java.awt.image.*;


import geometry.*;
import exports.*;

import Acme.JPM.Encoders.*;

public class GrafikExport implements DatenExport
{
	private boolean transparenterHintergrund;

    public GrafikExport() {
		transparenterHintergrund = false;
	}
    public void parameterFenster(JFrame f)
    {
    }
    public void exportiere(FileOutputStream fout, PunktMenge punkte,
			   GeomObjektMenge segmente, int breite, int hoehe) throws IOException {
		BufferedImage image = new BufferedImage(breite,hoehe,BufferedImage.TYPE_INT_RGB);
		Graphics g = image.getGraphics();
		if(!transparenterHintergrund) {
			g.setColor(Color.white);
			g.fillRect(0,0,breite-1,hoehe-1);
		}
	    /* Segmente malen */
	    Enumeration enum = segmente.elements();
	    while(enum.hasMoreElements()) {
		    GeomObjekt s = (GeomObjekt)enum.nextElement();
		    s.zeichne(g);
		}
		/* und Punkte... */
		enum = punkte.elements();
		while(enum.hasMoreElements()) {
		    VoronoiPunkt p = (VoronoiPunkt)enum.nextElement();
		    p.zeichne(g);
		}
		/* als GIF speichern */
		GifEncoder gifenc = new GifEncoder(image,fout);
		gifenc.encode();
    }
}
