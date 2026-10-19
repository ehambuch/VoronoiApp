import gui.*;
import javax.swing.*;

/**
 * Hauptprogramm &quot;VoroBench&quot;.
 * L&auml;&szlig;t sich als Applikation und als Applet starten.
 * Ben&ouml;tigt JDK 1.2 oder h&ouml;her.
 *
 * @author Eric Hambuch
 * @version 1.0 (13.8.2000)
 */
public class VoroBench extends javax.swing.JApplet
{
    private VoroMainWindow win;

    public void init()
    {
	win = new VoroMainWindow();
	win.pack();
    }
    public void start()
    {
	win.setVisible(true);
    }
    public void stop()
    {
	win.setVisible(false);
    }
    public void destroy()
    {
	win = null;
    }

    public static void main(String argv[])
    {
        VoroMainWindow win = new VoroMainWindow();
        win.pack();
        win.setVisible(true);
    }
}
