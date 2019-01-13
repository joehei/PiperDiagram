package de.heimbuchner.piper;

import javafx.geometry.Point2D;
import javafx.scene.shape.Line;

public class LinearCalculation {

	/**
	 * Adds the coordinates of both vectors.
	 * 
	 * @param p1 - Vector 1
	 * @param p2 - Vector 2
	 * @return sum of both vector
	 */
	public static Point2D add(Point2D p1, Point2D p2) {
		return new Point2D(p1.getX() + p2.getX(), p1.getY() + p2.getY());
	}

	public static double angleToXAxis(Point2D p){
		return Math.atan(p.getY()/p.getX());
	}
	
	public static Point2D directionVector(Point2D p1, Point2D p2){
		return new Point2D(p2.getX()-p1.getX(), p2.getY()-p1.getY());
	}

	public static Point2D intersectLines(Line l, Line m) throws IllegalArgumentException {
		/*
		 * source : http://en.wikipedia.org/wiki/Line-line_intersection
		 */

		/*
		 * To make the source code better readable
		 */
		double x1 = l.getStartX();
		double x2 = l.getEndX();
		double x3 = m.getStartX();
		double x4 = m.getEndX();
		double y1 = l.getStartY();
		double y2 = l.getEndY();
		double y3 = m.getStartY();
		double y4 = m.getEndY();

		/*
		 * counter
		 */
		double zx = (x1 * y2 - y1 * x2) * (x3 - x4) - (x1 - x2) * (x3 * y4 - y3 * x4);
		double zy = (x1 * y2 - y1 * x2) * (y3 - y4) - (y1 - y2) * (x3 * y4 - y3 * x4);

		/*
		 * denominator
		 */
		double n = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);

		/*
		 * Exception handling
		 */
		if (n==0) {
			throw new IllegalArgumentException("Lines are identical or parallel.");
		}
		
		/*
		 * Coordinates of the intersection
		 */
		double x = zx / n;
		double y = zy / n;

		return new Point2D(x, y);
	}

	public static Point2D intersectLines(Point2D line1p1, Point2D line1p2, Point2D line2p1, Point2D line2p2) throws IllegalArgumentException {
		return intersectLines(new Line(line1p1.getX(), line1p1.getY(), line1p2.getX(), line1p2.getY()), new Line(line2p1.getX(), line2p1.getY(), line2p2.getX(), line2p2.getY()));
	}

	public static boolean isPointInTriangle(Point2D pt, Point2D v1, Point2D v2, Point2D v3)
	{
	  boolean b1=false, b2=false, b3=false;

	  if (sign(pt, v1, v2) < 0.0d) b1 = true;
	  if (sign(pt, v2, v3) < 0.0d) b2 = true;
	  if (sign(pt, v3, v1) < 0.0d) b3 = true;

	  return ((b1 == b2) && (b2 == b3));
	}

	public static double length(Point2D p) {
		return Math.sqrt(p.getX() * p.getX() + p.getY() * p.getY());
	}

	public static double length(Point2D p1, Point2D p2) {
		return Math.sqrt((p2.getX() - p1.getX()) * (p2.getX() - p1.getX()) + (p2.getY() - p1.getY()) * (p2.getY() - p1.getY()));
	}

	public static Point2D midpointBetweenTwoPoints(Point2D p1, Point2D p2) {
		double dx = p2.getX() - p1.getX();
		double dy = p2.getY() - p1.getY();

		return new Point2D((p1.getX() + (dx / 2)), (p1.getY() + (dy / 2)));
	}

	public static Point2D mulitpyFactor(Point2D p, double factor) {
		return new Point2D(p.getX() * factor, p.getY() * factor);
	}
	
	/**
	 * 
	 * Calculates a perpendicular of a line with a given offset and a point (p3) on the line.
	 * 
	 * @param p1 - Point 1 of the line 
	 * @param p2 - Point 2 of the line
	 * @param p3 - Point on the line for which the perpendicular should be calculated.
	 * @param offset - length of the perpendicular
	 * @return point of the perpendicular which is defined by p3 and this result.
	 */
	
	public static Point2D perpendicular(Point2D p1, Point2D p2, Point2D p3, double offset) {
		Point2D unitVector = LinearCalculation.unitVector(p1, p2);
		unitVector = LinearCalculation.mulitpyFactor(unitVector, offset);

		Point2D helpPoint = LinearCalculation.add(p3, unitVector);
		helpPoint = LinearCalculation.rotate(p3, helpPoint, Math.PI / 2d);
		return helpPoint;
	}
	
	/**
	 * 
	 * Mittelsenkrechte
	 * 
	 * @param p1 - Punkt 1 auf der Linie
	 * @param p2 - Punkt 2 auf der Linie
	 * @param offset - Abstand zur Linie
	 * @return
	 */
	public static Point2D perpendicularBisector(Point2D p1, Point2D p2, double offset) {
		Point2D middelpoint = LinearCalculation.midpointBetweenTwoPoints(p1, p2);

		Point2D unitVector = LinearCalculation.unitVector(p1, p2);
		unitVector = LinearCalculation.mulitpyFactor(unitVector, offset);

		Point2D helpPoint = LinearCalculation.add(middelpoint, unitVector);
		helpPoint = LinearCalculation.rotate(middelpoint, helpPoint, Math.PI / 2d);
		return helpPoint;
	}
	
	public static Point2D pointOnLine(Point2D p1, Point2D p2, double factor) {
		Point2D direktionVector = directionVector(p1, p2);
		direktionVector = mulitpyFactor(direktionVector, factor);
		return add(p1, direktionVector);
	}

	public static Point2D rotate(Point2D center, Point2D p, double angel) {

		double x = center.getX() + (p.getX() - center.getX()) * Math.cos(angel) - (p.getY() - center.getY()) * Math.sin(angel);
		double y = center.getY() + (p.getX() - center.getX()) * Math.sin(angel) + (p.getY() - center.getY()) * Math.cos(angel);

		return new Point2D(x, y);
	}
	
	public static double scalarProduct(Point2D p1, Point2D p2){
		return (p1.getX()*p2.getX()+p1.getY()+p2.getY());
	}

	public static double sign(Point2D p1, Point2D p2, Point2D p3)
	{
	  return (p1.getX() - p3.getX()) * (p2.getY() - p3.getY()) - (p2.getX() - p3.getX()) * (p1.getY() - p3.getY());
	}

	public static Point2D unitVector(Point2D p1, Point2D p2) {
		double lenght = length(p1, p2);
		return new Point2D((p2.getX() - p1.getX()) / lenght, (p2.getY() - p1.getY()) / lenght);
	}
	
}
