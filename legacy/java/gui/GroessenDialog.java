package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class GroessenDialog extends JDialog implements ActionListener
    {
  JSlider slider1;
  
  JSlider slider2;
	JButton okayButton;
	public GroessenDialog(JFrame frame, int startbreite, int starthoehe)
	{
	    super(frame,"Größe einstellen...",true);
	    Container contentPane = getContentPane();
	    contentPane.setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
	    JLabel label = new JLabel("Breite",JLabel.CENTER);
	    label.setAlignmentX(Component.CENTER_ALIGNMENT);
	    contentPane.add(label);
	    slider1 = new JSlider(100,1000,startbreite);
	    slider1.setPaintLabels(true);
	    slider1.setMajorTickSpacing(900);
	    slider1.setMinorTickSpacing(50);
	    slider1.setPaintTicks(true);
	    slider1.setSnapToTicks(true);
	    contentPane.add(slider1);
	    label = new JLabel("Höhe",JLabel.CENTER);
	    label.setAlignmentX(Component.CENTER_ALIGNMENT);
	    contentPane.add(label);
	    slider2 = new  JSlider(100,1000,starthoehe);
	    slider2.setPaintLabels(true);
	    slider2.setMajorTickSpacing(900);
	    slider2.setMinorTickSpacing(50);
	    slider2.setPaintTicks(true);
	    slider2.setSnapToTicks(true);
	    contentPane.add(slider2);
	    okayButton = new JButton("Okay");
	    okayButton.setAlignmentX(Component.CENTER_ALIGNMENT);
	    okayButton.addActionListener(this);
	    contentPane.add(okayButton);
	    pack();
	}

	public void actionPerformed(ActionEvent e)
	{
	    setVisible(false); // Okay-Button 
	}
	public int gibBreite() { return slider1.getValue(); }
	public int gibHoehe() { return slider2.getValue(); }
    }
