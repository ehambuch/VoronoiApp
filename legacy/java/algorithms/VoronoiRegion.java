package algorithms;

import geometry.*;
import algorithms.*;

class VoronoiRegion {
	public Punkt voronoiPunkt;
	public VoronoiKante ersteKante;

	public VoronoiRegion(Punkt voronoiPunkt, VoronoiKante ersteKante) {
		this.voronoiPunkt = voronoiPunkt;
		this.ersteKante = ersteKante;
	}

}