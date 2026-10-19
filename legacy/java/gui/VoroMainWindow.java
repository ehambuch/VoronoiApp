package gui;

import java.util.*;
import java.io.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

import gui.*;
import geometry.*;
import algorithms.*;
import exports.*;

/**
 * diese Klasse stellt das Hauptfenster mit den meisten Funktionen dar.
 *
 * @author Eric Hambuch
 * @version 1.0 (20.8.2000)
 */
public class VoroMainWindow extends JFrame implements ActionListener
{
    private Zeichenflaeche zeichenFlaeche;
    private JScrollPane scrollPane;
    private JPanel rechteLeiste;
    private JButton berechnenButton, loeschenButton;
    private JComboBox algoAuswahl;
    private Farbauswahl farbAuswahl;
    private PunktMenge punkte;
    private Vector algorithmenNamen;
    private JFileChooser filereq;
    /* Menuoptionen */
    boolean berechneInkrementell;
    boolean strukturenUebereinander;

	/* kleine Hilfsklasse f&uuml;r schnelle Event-Bearbeitung */
    private abstract class AbstractItemListener implements ItemListener {
		abstract public void itemStateChanged(ItemEvent e);
	}

    /** stellt die Zeichenfl&auml;che zur Darstellung der Strukturen dar.
     *
     */
    private class Zeichenflaeche extends JPanel implements MouseListener,
						   MouseMotionListener
    {
		private JTextField mausPosText;
		private GeomObjektMenge struktur;
		private int minBreite = 400, minHoehe = 200;
		public Zeichenflaeche()
		{
		    super();
		    setPreferredSize(new Dimension(400,200));
		    setMinimumSize(new Dimension(minBreite,minHoehe));
		    setBackground(Color.white);
		    mausPosText = new JTextField("000/000");
		    mausPosText.setOpaque(true);
		    add(mausPosText);
		    struktur = new GeomObjektMenge();
		}
		public void setzeStruktur(GeomObjektMenge s)
		{
		  if(strukturenUebereinander) {
			  /* anfuegen */
			  Enumeration enum = s.elements();
			  while(enum.hasMoreElements()) struktur.add(enum.nextElement());
		  }
		  else {
	  	  	struktur = s;
		  }
	  	  repaint();
		}
		public GeomObjektMenge gibStruktur()
		{
		    return struktur;
		}
		public void setzeBreiteHoehe(int breite, int hoehe)
		{
		    minBreite = breite;
		    minHoehe = hoehe;
		    setMinimumSize(new Dimension(minBreite,minHoehe));
		    setPreferredSize(new Dimension(minBreite,minHoehe));
		}
		public int gibBreite() { return minBreite; }
		public int gibHoehe() { return minHoehe; }
		// dasselbe fuer Punkte eigentlich neotig!
		public void paintComponent(Graphics g)
		{
		    super.paintComponent(g);
		    Enumeration enum = punkte.elements();
		    while(enum.hasMoreElements())
			{
			    VoronoiPunkt p = (VoronoiPunkt)enum.nextElement();
			    p.zeichne(g);
			    if(p.gibMarkierung()) {
			    	int x = (int)p.gibX(), y = (int)p.gibY();
					g.setColor(Color.red);
					g.drawOval(x-2,y-2,4,4);
				}
			}
		    enum = struktur.elements();
		    while(enum.hasMoreElements())
			{
			    GeomObjekt s = (GeomObjekt)enum.nextElement();
			    s.zeichne(g);
			}
		}
		public void mousePressed(MouseEvent e){}
		public void mouseReleased(MouseEvent e) {}
		public void mouseEntered(MouseEvent e) { /* Mauszeiger veraendern */ }
		public void mouseExited(MouseEvent e) {}
		public void mouseClicked(MouseEvent e)
		{
			int knopf = e.getModifiers();
			if((knopf & InputEvent.BUTTON1_MASK) != 0) {
				/* Punkt setzen */
		    	Farbe farb = farbAuswahl.gibAktuelleFarbe();
		    	Punkt neuerPunkt=new VoronoiPunkt(e.getX(),e.getY(),farb);
		    	punkte.add(neuerPunkt);
		    	if(berechneInkrementell) berechnen();
		    	repaint();
			} else if((knopf & InputEvent.BUTTON3_MASK) != 0) {
				/* Punkt markieren */
				if(punkte.size() >= 1) {
					Enumeration enum = punkte.elements();
					VoronoiPunkt naechster = (VoronoiPunkt)enum.nextElement();
					Punkt maus = new Punkt(e.getX(),e.getY());
					while(enum.hasMoreElements()) {
						VoronoiPunkt p = (VoronoiPunkt)enum.nextElement();
						if(p.distanz(maus) < naechster.distanz(maus)) {
							naechster = p;
						}
					}
					naechster.setzeMarkierung(!naechster.gibMarkierung());
					repaint();
				}
			}
		}
		public void mouseMoved(MouseEvent e) {
		    mausPosText.setText(e.getX()+"/"+e.getY());
		}
		public void mouseDragged(MouseEvent e) {}
    }

    public VoroMainWindow()
    {
		super("VoroBench");
		punkte = new PunktMenge();

		getContentPane().setLayout(new BorderLayout());
		zeichenFlaeche = new Zeichenflaeche();
		zeichenFlaeche.addMouseListener(zeichenFlaeche);
		zeichenFlaeche.setToolTipText("Zeichenfläche für Voronoipunkte: links=setzen; rechts=markieren");
		zeichenFlaeche.addMouseMotionListener(zeichenFlaeche);

		scrollPane = new JScrollPane(zeichenFlaeche);
		getContentPane().add(scrollPane,BorderLayout.CENTER);
		rechteLeiste = new JPanel();
		rechteLeiste.setLayout(new BoxLayout(rechteLeiste,BoxLayout.Y_AXIS));
		getContentPane().add(rechteLeiste,BorderLayout.EAST);

		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
		public void windowClosing(WindowEvent e) {
		    closedown();
		}});
		/* rechte Leiste mit "Werkzeugen" erzeugen */
		farbAuswahl = new Farbauswahl();
		farbAuswahl.setToolTipText("Farbe des Voronoipunktes");
		rechteLeiste.add(farbAuswahl);

		algorithmenNamen = ladeKonfiguration("algos.cfg");
		algoAuswahl = new JComboBox();
		Enumeration enum = algorithmenNamen.elements();
		while(enum.hasMoreElements()) {
			String classname = (String)enum.nextElement();
			try {
				Class algoclass = getClass().getClassLoader().loadClass(classname);
				GeometrischerAlgorithmus algo = (GeometrischerAlgorithmus)algoclass.newInstance();
				algoAuswahl.addItem(algo.getName());
			}
			catch(Exception ex) {
				algoAuswahl.addItem(classname);
				JOptionPane.showMessageDialog(this,"Kann zuständige Klasse nicht laden!\n"+ex,"Fehler",JOptionPane.ERROR_MESSAGE);
				ex.printStackTrace();
			}
		}
		rechteLeiste.add(algoAuswahl);

		loeschenButton = new JButton("Löschen");
		loeschenButton.addActionListener(this);
		loeschenButton.setToolTipText("Markierte Punkte löschen");
		rechteLeiste.add(loeschenButton);

		berechnenButton = new JButton("Berechnen");
		berechnenButton.addActionListener(this);
		berechnenButton.setToolTipText("Gewählte Struktur berechnen");
		rechteLeiste.add(berechnenButton);

		/* Menues */
		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		JMenu menu1 = new JMenu("Projekt");
		menuBar.add(menu1);
		JMenuItem item = new JMenuItem("Neu beginnen");
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
			    neuinitialisieren();
		}});
		menu1.add(item);
		menu1.addSeparator();
		item = new JMenuItem("Voronoipunkte laden"); // im ASCII-Format !
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
				PunktMenge p=punkteLaden();
				if(p != null) punkte=p;
					zeichenFlaeche.setzeStruktur(new GeomObjektMenge());
			}
		});
		menu1.add(item);
		item = new JMenuItem("Voronoipunkte speichern");
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
				punkteSpeichern(punkte);
			}
		});
		menu1.add(item);
		menu1.addSeparator();
		JMenu menu3 = new JMenu("Daten exportieren");
		menu1.add(menu3);
		item = new JMenuItem("Grafik (GIF)");
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
			    exportieren(0);
		}});
		menu3.add(item);
		item =new JMenuItem("XFig 3.2");
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
			    exportieren(1);
		}});
		menu3.add(item);
		item = new JMenuItem("ASCII");
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
			    exportieren(2);
		}});
		menu3.add(item);
		menu1.addSeparator();
		item = new JMenuItem("Information");
		item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
			    information();
		}});
		menu1.add(item);
		item = new JMenuItem("Beenden");
		item.addActionListener(new AbstractAction() {
		    public void actionPerformed(ActionEvent e) {
		     closedown(); }
		});
		menu1.add(item);

		JMenu menu2 = new JMenu("Optionen");
		menuBar.add(menu2);
		item=new JMenuItem("Größe einstellen");
        item.addActionListener(new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
			    einstellenGroesse();
		}});
        menu2.add(item);

        item = new JCheckBoxMenuItem("Strukturen übereinander");
		menu2.add(item);
		item.addItemListener(new AbstractItemListener() {
			public void itemStateChanged(ItemEvent e) {
				if(e.getStateChange() == ItemEvent.SELECTED)
				 	strukturenUebereinander = true;
				 else
				 	strukturenUebereinander = false;
			}});

		item = new JCheckBoxMenuItem("Automatisch neu berechnen");
		item.addItemListener(new AbstractItemListener() {
					public void itemStateChanged(ItemEvent e) {
						if(e.getStateChange() == ItemEvent.SELECTED)
						 	berechneInkrementell = true;
						 else
						 	berechneInkrementell = false;
			}});
		menu2.add(item);

		JMenu item22= new JMenu("Segmente");
		menu2.add(item22);
		ButtonGroup group = new ButtonGroup();
		JMenuItem rb= new JRadioButtonMenuItem("schwarz");
		rb.setSelected(true);
		group.add(rb);
		item22.add(rb);
		rb=new JRadioButtonMenuItem("dunkelgrau");
		group.add(rb); item22.add(rb);
		rb=new JRadioButtonMenuItem("hellgrau");
		group.add(rb); item22.add(rb);
		rb=new JRadioButtonMenuItem("rot");
		group.add(rb); item22.add(rb);

		filereq = new JFileChooser();
    }

    public void actionPerformed(ActionEvent e)
    {
		Object o = e.getSource();
		// geht besser, z.B. ueber Text o.ae.
		if(o == berechnenButton) {
			berechnen();
		}
		if(o == loeschenButton) {
			loeschen();
		}
	}
	private void berechnen() {
			GeomObjektMenge segs = new GeomObjektMenge();
			try {
				Class algoclass = getClass().getClassLoader().loadClass((String)algorithmenNamen.elementAt(algoAuswahl.getSelectedIndex()));
				GeometrischerAlgorithmus algo = (GeometrischerAlgorithmus)algoclass.newInstance();
				segs = algo.berechneAusPunktMenge(punkte);
			}
			catch(AlgorithmusException ex) {
				JOptionPane.showMessageDialog(this,"Fehler beim Algorithmus: "+ex,"Algorithmus",JOptionPane.ERROR_MESSAGE);
				ex.printStackTrace();
			}
			catch(Exception ex) {
				JOptionPane.showMessageDialog(this,"Kann zuständige Klasse nicht laden!\n"+ex,"Fehler",JOptionPane.ERROR_MESSAGE);
				ex.printStackTrace();
			}
			zeichenFlaeche.setzeStruktur(segs);
	}
	private void loeschen() {
			if(JOptionPane.showConfirmDialog(this,"Alle markierten Punkte wirklich löschen ?","Punkte löschen", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
				Enumeration enum = punkte.elements();
				int i=0;
				while(i < punkte.size()) {
					VoronoiPunkt p = (VoronoiPunkt)punkte.elementAt(i);
					if(p.gibMarkierung())
						punkte.removeElementAt(i);
					else
						i++;
				}
				if(berechneInkrementell) berechnen();
			}
			if(berechneInkrementell) berechnen();
			zeichenFlaeche.repaint();
	}
	/*

      Menueaktionen

     */
    private void neuinitialisieren() {
		if(JOptionPane.showConfirmDialog(this,"Alle Daten löschen?","Neustart", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
		    punkte.clear();
		    zeichenFlaeche.setzeStruktur(new GeomObjektMenge());
		}
    }
    private void closedown() {
		if(JOptionPane.showConfirmDialog(this,"Programm verlassen?","Programmende", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
		    System.exit(0);
    }
    private void information() {
		JOptionPane.showMessageDialog(this,	"VoroBench von Eric Hambuch (c) 2000");
    }
    private void exportieren(int typ) {
		if(filereq.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
	   		DatenExport export=null;
	    	switch(typ) {
	    		case 0: export = new GrafikExport(); break;
	    		case 1: export = new XFigExport(); break;
	    		case 2: export = new ASCIIExport(); break;
	    	}
	    	if(export != null) {
				try {
			    	File datei =filereq.getSelectedFile();
			   		boolean schreiben = true;
			    	if(datei.exists()) {
						if(JOptionPane.showConfirmDialog(this,datei+" existiert. Überschreiben ?",
											"Datei existiert bereits",JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
							schreiben = false;
					}
					if(schreiben) {
				    	FileOutputStream fout = new FileOutputStream(datei);
				    	export.parameterFenster(this);
				   		export.exportiere(fout, punkte, zeichenFlaeche.gibStruktur(), zeichenFlaeche.gibBreite(), zeichenFlaeche.gibHoehe());
				   	 	fout.close();
					}
				}
				catch(Exception ex) {
				    JOptionPane.showMessageDialog(this,ex.toString(),
								  "Fehler",
								  JOptionPane.ERROR_MESSAGE);
					ex.printStackTrace();
				}
		    }
		}
    }

    private void einstellenGroesse() {
		GroessenDialog dialog = new GroessenDialog(this,zeichenFlaeche.gibBreite(),
							   zeichenFlaeche.gibHoehe());
		dialog.setLocationRelativeTo(this);
		dialog.setVisible(true);
		// ist modal, also hier warten
		zeichenFlaeche.setzeBreiteHoehe(dialog.gibBreite(),dialog.gibHoehe());
		this.validate();
    }
    private Vector ladeKonfiguration(String name) {
		Vector konfNamen = new Vector();
		try {
			BufferedReader datei = new BufferedReader(new FileReader(name));
			while(datei.ready()) {
				String text = datei.readLine().trim();
				if(text.length() > 1) {
					konfNamen.add(text);
				}
			}
			datei.close();
		}
		catch(Exception e) {
			JOptionPane.showMessageDialog(this,"Fehler beim Lesen der Konfigurationsdatei "+name,
										"Fehler",JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
		return konfNamen;
	}
	private PunktMenge punkteLaden() {
		if(filereq.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			int zeile = 0;
			try {
				PunktMenge neuePunkte = new PunktMenge();
				FileReader file = new FileReader(filereq.getSelectedFile());
				BufferedReader reader = new BufferedReader(file);
				while(reader.ready()) {
					zeile++;
					String text = reader.readLine().trim();
					if(text.length() > 1) {
						StringTokenizer tokenizer = new StringTokenizer(text);
						int farbcode = Farbe.FARBE_SCHWARZ;
						double x,y,gewichtung = 1.0;
						/* wenigstens x,y müssen drinstehen, farbe und gewichtung sind optional ! */
						x = Double.valueOf(tokenizer.nextToken()).doubleValue();
						y = Double.valueOf(tokenizer.nextToken()).doubleValue();
						if(tokenizer.hasMoreTokens()) {
							farbcode = Integer.valueOf(tokenizer.nextToken()).intValue();
						}
						if(tokenizer.hasMoreTokens()) {
							gewichtung = Double.valueOf(tokenizer.nextToken()).doubleValue();
						}
						neuePunkte.add(new VoronoiPunkt(x,y,new Farbe(farbcode), gewichtung));
					}
				}
				file.close();
				reader.close();
				return neuePunkte;
			}
			catch(Exception ex)
			{
				JOptionPane.showMessageDialog(this,ex.toString(), "Fehler in Zeile "+zeile, JOptionPane.ERROR_MESSAGE);
				ex.printStackTrace();
			}
		}
		return null;
	}
	private void punkteSpeichern(PunktMenge punkte) {
		if(punkte != null)
		{
			if(filereq.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
				try {
					File datei =filereq.getSelectedFile();
		  			boolean schreiben = true;
				   	if(datei.exists()) {
						if(JOptionPane.showConfirmDialog(this,datei+" existiert. Überschreiben ?",
							"Datei existiert bereits",JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
						schreiben = false;
					}
					if(schreiben) {
						FileWriter file = new FileWriter(filereq.getSelectedFile());
						PrintWriter writer = new PrintWriter(file);
						Enumeration enum = punkte.elements();
						while(enum.hasMoreElements()) {
							VoronoiPunkt punkt = (VoronoiPunkt)enum.nextElement();
							writer.println(punkt.gibX()+" "+punkt.gibY()+" "+punkt.gibFarbe().gibFarbcode()+" "+punkt.gibGewichtung());
						}
						writer.close();
						file.close();
					}
				}
				catch(Exception ex)	{
					JOptionPane.showMessageDialog(this,ex.toString(), "Fehler", JOptionPane.ERROR_MESSAGE);
					ex.printStackTrace();
				}
			}
		}
	}
}
