package algorithms;

import algorithms.*;
import geometry.*;
import java.util.*;

public class FarthestColorVD extends AbstractGeomAlgorithmus
{
	private class DreierMenge {
		private Punkt punkt1;
		private Punkt punkt2;
		private Punkt punkt3;

		private Kreis umkreis;

		public DreierMenge(Punkt p1, Punkt p2, Punkt p3) {
			punkt1 = p1;
			punkt2 = p2;
			punkt3 = p3;
			/* wir sortieren die Punkt aufsteigend nach Farbcodes, dies erleichert spaeter das Vergleichen */
			Punkt swap;
			if(punkt1.gibFarbe().gibFarbcode() > punkt2.gibFarbe().gibFarbcode()) {
				swap=punkt1; punkt1=punkt2; punkt2=swap;
			}
			if(punkt2.gibFarbe().gibFarbcode() > punkt3.gibFarbe().gibFarbcode()) {
				swap=punkt2; punkt2=punkt3; punkt3=swap;
			}
			if(punkt1.gibFarbe().gibFarbcode() > punkt2.gibFarbe().gibFarbcode()) {
				swap=punkt1; punkt1=punkt2; punkt2=swap;
			}
			umkreis = new Kreis(punkt1, punkt2, punkt3);
		}

	}

	public FarthestColorVD() {
	}
	public GeomObjektMenge berechneAusPunktMenge(PunktMenge pm) {
		GeomObjektMenge fcvd = new GeomObjektMenge();
		Object[] punkte = pm.toArray();
		int[] farben = new int[Farbe.FARBE_MAX+1];
		if(punkte.length >=3) {
			/* wir erstellen zuerst alle 3-er-Teilmengen von Punkte */
			Vector dreierMengen = new Vector();
			int i,j,k;
			for(i=0;i<punkte.length;i++) {
				Punkt p1 = (Punkt)punkte[i];
				for(j=i+1;j<punkte.length;j++) {
					Punkt p2= (Punkt)punkte[j];
					for(k=j+1;k<punkte.length;k++) {
						Punkt p3 = (Punkt)punkte[k];
						if(p1.gibFarbe().equals(p2.gibFarbe()) || p1.gibFarbe().equals(p3.gibFarbe()) || p2.gibFarbe().equals(p3.gibFarbe())) {
							// d.h. zwei gleiche Farben -> kein Knoten ?
						}
						else {
						 DreierMenge dm = new DreierMenge(p1,p2,p3);
						 dreierMengen.add(dm);
					 	}
					}
				}
				/* Anzahl der Punkte in jeweiliger Farbe bestimmen */
				farben[((Punkt)punkte[i]).gibFarbe().gibFarbcode()]++;
			}
			Enumeration enum = dreierMengen.elements();
			Vector knoten = new Vector();
			while(enum.hasMoreElements()) {
				DreierMenge dm = (DreierMenge)enum.nextElement();
				if(istknoten(dm,punkte,farben)) {
				  fcvd.add(dm.umkreis.gibMittelpunkt());
				  knoten.add(dm);
			    }
			}
			/* nun die Kanten bestimmen.  Kanten zwischen p1 und p2 ist, wenn auf den beiden Umkreisen
			   jeweils 2 dieselben Punkte vorkommen (d.h. Kanten=Menge aller Punkte, die von p1,p2 dengleichen
			   Abstand haben) */
			/* wenn kein zweiter Kreis mit gleichen Punkten, dann gibt es eben Halbgerade "nach aussen weg" */
			   // keine unendlichen Kanten impl.!
			Object[] dm = dreierMengen.toArray();
			for(i=0;i<dm.length;i++) {
				DreierMenge dm1 = (DreierMenge)dm[i];
				boolean istmoeglicherknoten = istknoten(dm1, punkte, farben);
				boolean isthalbgerade = true;
				if(istmoeglicherknoten) {
					for(j=i+1;j<dm.length;j++) {
						DreierMenge dm2 = (DreierMenge)dm[j];
						if(istknoten(dm2, punkte, farben)) {
						/* falls mind. zwei Farben gleich sind */
						if(farbengleich(dm1.punkt1, dm1.punkt2, dm2) ||
							farbengleich(dm1.punkt1, dm1.punkt3, dm2) ||
							farbengleich(dm1.punkt2, dm1.punkt3, dm2)) {
								Segment seg = new Segment(dm1.umkreis.gibMittelpunkt(),dm2.umkreis.gibMittelpunkt());
								seg.setzeFarbe(dm1.punkt1.gibFarbe());
								fcvd.add(seg);
								isthalbgerade = false;
						}}
						/* Halbgerade dann, wenn keinen zweiten passenden knoten gefunden */
					}
					if(isthalbgerade) {
						/* wir gehen davon aus, daß nur drei punkte auf Kreis */

					}
				}
			}

		}
		return fcvd;
	}
	/* gibt true, wenn mind. zwei Punkte! aus punkt1, punkt2 in DreierMenge enthalten sind */
	private boolean farbengleich(Punkt p1, Punkt p2, DreierMenge dm) {
		if(p1 == dm.punkt1) {
			if(p2 == dm.punkt2 || p2 == dm.punkt3) return true;
		}
		if(p1 == dm.punkt2) {
			if(p2 == dm.punkt1 || p2 == dm.punkt3) return true;
		}
		if(p1 == dm.punkt3) {
			if(p2 == dm.punkt1 || p2 == dm.punkt2) return true;
		}
		return false;
	}
	private boolean istknoten(DreierMenge dm, Object[] punkte, int farben[]) {
		/* nun pruefen wir fuer jeden Punkt, ob alle Farben enthalten sind -> nur dann Knoten ! */
		int[] farbinkreis = new int[Farbe.FARBE_MAX+1];
		int i;
		for(i=0;i<punkte.length;i++) {
			Punkt p = (Punkt)punkte[i];
			if(dm.umkreis.punktInKreis(p)) {
				farbinkreis[p.gibFarbe().gibFarbcode()]++;
			} else {
			/* Farben auf Kreis muessen auch drin sein !*/
				if(dm.punkt1 == p) farbinkreis[p.gibFarbe().gibFarbcode()]++;
				if(dm.punkt2 == p) farbinkreis[p.gibFarbe().gibFarbcode()]++;
				if(dm.punkt3 == p) farbinkreis[p.gibFarbe().gibFarbcode()]++;
			}
		}
		boolean istknoten = true;
		for(i=0;i<=Farbe.FARBE_MAX;i++) {
			if(farben[i] > 0 && farbinkreis[i] == 0) {
				istknoten = false;
				break;
			}
		}
		/* Achtung: Farben auf Rand dürfen nicht nochmal im Kreis sein ! ->minimalitaet*/

		// stimmt nicht immer: siehe Bild
		//if(farbinkreis[dm.punkt1.gibFarbe().gibFarbcode()] > 1) istknoten = false;
		//if(farbinkreis[dm.punkt2.gibFarbe().gibFarbcode()] > 1) istknoten = false;
		//if(farbinkreis[dm.punkt3.gibFarbe().gibFarbcode()] > 1) istknoten = false;
		return istknoten;
	}

	public String getName() { return "Farthest-color"; }
	public String getDescription() { return "FDVD-Berechnung in naiver Weise"; }
}