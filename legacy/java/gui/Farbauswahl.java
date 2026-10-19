package gui;
import geometry.*;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

class FarbauswahlModell extends AbstractTableModel
    {
	final Farbe[][] farben;
	private int cols,rows;

	public FarbauswahlModell()
	{
	    super();
	    int i,j;
	    cols = 2;
	    rows = (Farbe.FARBE_MAX+2)/cols;
	    farben = new Farbe[cols][rows];
	    for(i=0;i<rows;i++) {
		for(j=0;j<cols;j++) {
		    farben[j][i] = new Farbe(i*cols+j);
		}
	    }
	}

	public int getColumnCount() { return cols; }
	public int getRowCount() { return rows; }
	public Object getValueAt(int row, int col)
	{
	    return farben[col][row];
	}
	public Class getColumnClass(int c)
	{
	    return Farbe.class;
	}
    }

public class Farbauswahl extends JTable
{
    class FarbauswahlRenderer extends JLabel implements TableCellRenderer
    {
	private Border selectedBorder, unselectedBorder;
	public FarbauswahlRenderer()
	{
	    super();
	    setOpaque(true);
	}
	public Component getTableCellRendererComponent(JTable table,
						       Object value,
						       boolean isSelected,
						       boolean hasFocus, 
						       int row, int col)
	{
	    Color c = ((Farbe)value).gibColor();
	    setBackground(c);
	    if(isSelected) {
		if(selectedBorder == null) {
		    //selectedBorder = BorderFactory.createMatteBorder(2,2,2,2,table.getSelectionBackground());
		    selectedBorder = BorderFactory.createEtchedBorder();
		}
		setBorder(selectedBorder);
	    } else {
		if(unselectedBorder == null) {
		    unselectedBorder = BorderFactory.createBevelBorder(BevelBorder.LOWERED);
		}
		setBorder(unselectedBorder);
	    }
	    return this;
	}
	public Dimension getPreferredSize()
	{
	    return new Dimension(10,10);
	}
	public Dimension getSize()
	{
	    return new Dimension(10,10);
	}
	public Dimension getMaximumSize()
	{
	    return new Dimension(10,10);
	}
    }

    public Farbauswahl()
    {
	super(new FarbauswahlModell());
	setDefaultRenderer(Farbe.class, new FarbauswahlRenderer());
	setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	setCellSelectionEnabled(true);
    }
    public Farbe gibAktuelleFarbe()
    {
	int col = getSelectedColumn();
	int row = getSelectedRow();
	if(col >= 0 && row >= 0)
	    {
		return (Farbe)getValueAt(row,col);
	    }
	else
	    return new Farbe(Farbe.FARBE_SCHWARZ);
    }

}
