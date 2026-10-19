package exports;
import geometry.*;

public interface DatenExport
{
    public void parameterFenster(javax.swing.JFrame fenster);
    public void exportiere(java.io.FileOutputStream fout, PunktMenge p, GeomObjektMenge s, int breite, int hoehe) throws java.io.IOException;
}
