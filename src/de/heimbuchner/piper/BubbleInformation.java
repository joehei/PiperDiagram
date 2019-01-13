package de.heimbuchner.piper;

import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class BubbleInformation {

	private double x;
	private double y;
	private boolean visible;
	private double rectanglePadding = 10;
	private double rectangleArcWidthHeight = 15;
	private double triangleWidth = 7;

	private Text displayText = new Text();
	private Rectangle rectangle = new Rectangle();
	private Polygon polygon = new Polygon();
	private Shape shape;

	private Point2D p01;
	private Point2D p02;
	private Point2D p03;
	private Point2D p04;
	private Pane pane;
	private String text;
	private double opacity = 1;

	public static final int RECTANGLE_UP_RIGHT = 1;
	public static final int RECTANGLE_UP_LEFT = 2;
	public static final int RECTANGLE_DOWN_RIGHT = 3;
	public static final int RECTANGLE_DOWN_LEFT = 4;

	private int position = 0;

	public BubbleInformation(String text, double x, double y, Pane pane) {
		super();
		this.x = x;
		this.y = y;
		this.pane = pane;
		this.text = text;
		displayText.setText(text);
	}

	public double getOpacity() {
		return opacity;
	}

	public double getPadding() {
		return rectanglePadding;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	public boolean isVisible() {
		return visible;
	}

	public void setOpacity(double opacity) {
		this.opacity = opacity;
	}

	public void setPadding(double padding) {
		this.rectanglePadding = padding;
	}

	private void calculatePosition() {
		// Where should the rectangle be placed?

		if (y - triangleWidth - displayText.getLayoutBounds().getHeight() - 2 * rectanglePadding > 0) {
			// The rectangle will be placed above the triangle

			p01 = new Point2D(x - triangleWidth, y - triangleWidth - 1);
			p02 = new Point2D(x + triangleWidth, y - triangleWidth - 1);

			// Where should the triangle be placed? Left or right?
			if (x - triangleWidth / 2 + rectanglePadding + displayText.getLayoutBounds().getWidth() < pane.getWidth()) {
				position = BubbleInformation.RECTANGLE_UP_RIGHT;
				p03 = new Point2D(x - triangleWidth, y - triangleWidth - rectanglePadding - displayText.getLayoutBounds().getHeight());
			} else {
				position = BubbleInformation.RECTANGLE_UP_LEFT;
				p03 = new Point2D(x + triangleWidth - displayText.getLayoutBounds().getWidth(), y - triangleWidth - rectanglePadding - displayText.getLayoutBounds().getHeight());
			}

			p04 = new Point2D(p03.getX() - rectanglePadding, p03.getY() - rectanglePadding);

		} else {
			// The rectangle will be placed below the triangle
			p01 = new Point2D(x - triangleWidth, y + triangleWidth + 1);
			p02 = new Point2D(x + triangleWidth, y + triangleWidth + 1);

			// Where should the triangle be placed? Left or right?
			if (x - triangleWidth / 2 + rectanglePadding + displayText.getLayoutBounds().getWidth() < pane.getWidth()) {
				position = BubbleInformation.RECTANGLE_DOWN_RIGHT;
				p03 = new Point2D(p01.getX(), p01.getY() + rectanglePadding);
			} else {
				position = BubbleInformation.RECTANGLE_DOWN_LEFT;
				p03 = new Point2D(x + triangleWidth - displayText.getLayoutBounds().getWidth(), p01.getY() + rectanglePadding);
			}

			p04 = new Point2D(p03.getX() - rectanglePadding, p03.getY() - rectanglePadding);
		}
	}

	private void calculateElements() {

		displayText.setText(text);
		displayText.setTextOrigin(VPos.TOP);
		displayText.setTextAlignment(TextAlignment.LEFT);
		displayText.setFont(Font.font("Monospaced", 14));
		displayText.setX(p03.getX());
		displayText.setY(p03.getY());

		rectangle = new Rectangle();
		rectangle.setX(p04.getX());
		rectangle.setY(p04.getY());
		rectangle.setWidth(displayText.getLayoutBounds().getWidth() + 2 * rectanglePadding);
		rectangle.setHeight(displayText.getLayoutBounds().getHeight() + 2 * rectanglePadding);
		rectangle.setArcHeight(rectangleArcWidthHeight);
		rectangle.setArcWidth(rectangleArcWidthHeight);

		polygon = new Polygon();
		Double[] pointList = new Double[] { x, y, p01.getX(), p01.getY(), p02.getX(), p02.getY() };
		polygon.getPoints().addAll(pointList);

		DropShadow dropShadow = new DropShadow();
		dropShadow.setRadius(5.0);
		dropShadow.setOffsetX(3.0);
		dropShadow.setOffsetY(3.0);
		dropShadow.setColor(Color.color(0.4, 0.5, 0.5));

		shape = Shape.union(rectangle, polygon);
		shape.setFill(Color.WHITE);
		shape.setStroke(Color.BLACK);
		shape.setEffect(dropShadow);
		shape.setStrokeWidth(.5);
		shape.setOpacity(this.opacity);

	}

	public void setVisible(boolean visible) {
		if (this.visible == visible)
			return;

		this.visible = visible;

		if (visible) {
			calculatePosition();
			calculateElements();
			pane.getChildren().add(shape);
			pane.getChildren().add(displayText);
		} else {
			pane.getChildren().remove(shape);
			pane.getChildren().remove(displayText);
		}

	}

	public void setVisible(boolean visible, int position) {
		if (this.visible == visible)
			return;

		this.visible = visible;

		if (visible) {
			switch (position) {
			case BubbleInformation.RECTANGLE_UP_RIGHT:
				p01 = new Point2D(x - triangleWidth, y - triangleWidth - 1);
				p02 = new Point2D(x + triangleWidth, y - triangleWidth - 1);
				p03 = new Point2D(x - triangleWidth, y - triangleWidth - rectanglePadding - displayText.getLayoutBounds().getHeight());
				p04 = new Point2D(p03.getX() - rectanglePadding, p03.getY() - rectanglePadding);
				break;
				
			case BubbleInformation.RECTANGLE_UP_LEFT:
				p01 = new Point2D(x - triangleWidth, y - triangleWidth - 1);
				p02 = new Point2D(x + triangleWidth, y - triangleWidth - 1);
				p03 = new Point2D(x + triangleWidth - displayText.getLayoutBounds().getWidth(), y - triangleWidth - rectanglePadding - displayText.getLayoutBounds().getHeight());
				p04 = new Point2D(p03.getX() - rectanglePadding, p03.getY() - rectanglePadding);
				break;
				
			case BubbleInformation.RECTANGLE_DOWN_RIGHT:
				p01 = new Point2D(x - triangleWidth, y + triangleWidth + 1);
				p02 = new Point2D(x + triangleWidth, y + triangleWidth + 1);
				p03 = new Point2D(p01.getX(), p01.getY() + rectanglePadding);
				p04 = new Point2D(p03.getX() - rectanglePadding, p03.getY() - rectanglePadding);
				break;
				
			case BubbleInformation.RECTANGLE_DOWN_LEFT:
				p01 = new Point2D(x - triangleWidth, y + triangleWidth + 1);
				p02 = new Point2D(x + triangleWidth, y + triangleWidth + 1);
				p03 = new Point2D(x + triangleWidth - displayText.getLayoutBounds().getWidth(), p01.getY() + rectanglePadding);
				p04 = new Point2D(p03.getX() - rectanglePadding, p03.getY() - rectanglePadding);
				break;
				
			default:
				calculatePosition();
				break;
			}

			calculateElements();
			pane.getChildren().add(shape);
			pane.getChildren().add(displayText);
		} else {
			pane.getChildren().remove(shape);
			pane.getChildren().remove(displayText);
		}
	}

	public void setX(double x) {
		this.x = x;
	}

	public void setY(double y) {
		this.y = y;
	}

	public int getPosition() {
		calculatePosition();
		return position;
	}
}
