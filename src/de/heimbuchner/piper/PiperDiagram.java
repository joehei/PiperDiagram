package de.heimbuchner.piper;

import java.text.DecimalFormat;
import java.util.ArrayList;

import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

public class PiperDiagram {

	public Text labelMagnesium = new Text("Magnesium (Mg)");
	public Text labelSodiumPotassium = new Text("Sodium (Na) + Potassium (K)");
	public Text labelCalcium = new Text("Calcium (Ca)");
	public Text labelCarbonateBicarbonate = new Text("Carbonate (CO3) + Bicarbonate (HCO3)");
	public Text labelChloride = new Text("Chloride (Cl)");
	public Text labelSulfate = new Text("Sulfate (SO4)");
	public Text labelSulfateCloride = new Text("Sulfate (SO4) + Cloride (Cl)");
	public Text labelCalciumMagnesium = new Text("Calcium (Ca) + Magnesium (Mg)");

	private AnchorPane root;
	private double a = 0.09d;
	private double b = (1f - 3f * a) / 2d;
	private double labelOffset = 0.03;
	private double arrowOffset = .008d;

	private Point2D p01 = new Point2D(a, 1 - a);
	private Point2D p02 = new Point2D(a + b, 1 - a);
	private Point2D p03 = new Point2D(a + b / 2, 1 - a - b);

	private Point2D p04 = new Point2D(2 * a + b, 1 - a);
	private Point2D p05 = new Point2D(2 * a + 2 * b, 1 - a);
	private Point2D p06 = new Point2D(2 * a + 3f / 2f * b, 1 - a - b);

	private Point2D p07 = new Point2D(a + b + a / 2, 1 - 2 * a);
	private Point2D p08 = new Point2D(a + b / 2 + a / 2, 1 - 2 * a - b);
	private Point2D p09 = new Point2D(a + b + a / 2, 1 - 2 * a - 2 * b);
	private Point2D p10 = new Point2D(a + b + a / 2 + b / 2, 1 - 2 * a - b);

	private Boolean showAxisLables = true;
	private Boolean showCroshair = true;
	private Boolean showArrows = true;
	private Boolean showGridMinorLines = true;
	private Boolean showGridMajorLines = true;
	private Boolean showGridCornerLabels = true;
	private boolean showDiagramBorderLine = true;
	private boolean showDataLabels = true;
	private Line triangle1Axis1 = new Line();

	private Line triangle1Axis1_2 = new Line();
	private Line triangle1Axis2 = new Line();
	private Line triangle1Axis3 = new Line();
	private Line triangle2Axis1 = new Line();

	private Line triangle2Axis2 = new Line();
	private Line triangle2Axis3 = new Line();
	private Line triangle2Axis1_2 = new Line();
	private Line diamontAxis1_1 = new Line();

	private Line diamontAxis1_2 = new Line();
	private Line diamontAxis2_1 = new Line();
	private Line diamontAxis2_2 = new Line();
	private ArrayList<Line> arrowElementList = new ArrayList<>();
	private ArrayList<Line> gridMinorElements = new ArrayList<>();
	private ArrayList<Line> gridMajorElements = new ArrayList<>();
	private ArrayList<Line> diagramBorderLine = new ArrayList<>();
	private ArrayList<Text> gridCornerLabels = new ArrayList<>();

	private double gridMinorLineStrokeWidth = .5d;
	private double gridMajorLineStrokeWidth = 2;
	private double diagramBorderLineStrokeWidth = 2;

	private int gridMajorTick = 20;
	private int gridMinorTick = 5;

	private ObservableList<PiperValue> piperValues = FXCollections.observableArrayList();

	private Rectangle crosshair_1_Rectangle;
	private Text crosshair_1_Text;
	private Rectangle crosshair_2_Rectangle;
	private Text crosshair_2_Text;
	private Rectangle crosshair_3_Rectangle;
	private Text crosshair_3_Text;
	private Rectangle crosshair_4_Rectangle;
	private Text crosshair_4_Text;
	private Rectangle crosshair_5_Rectangle;
	private Text crosshair_5_Text;
	private Rectangle crosshair_6_Rectangle;
	private Text crosshair_6_Text;
	private Rectangle crosshair_7_Rectangle;
	private Text crosshair_7_Text;
	private Rectangle crosshair_8_Rectangle;
	private Text crosshair_8_Text;
	
	public PiperDiagram(final AnchorPane root) {
		this.root = root;
		rebuildDiagram();
		piperValues.addListener(new InvalidationListener() {
			@Override
			public void invalidated(Observable arg0) {
				rebuildDiagram();
			}
		});
	}
	
	public void addLabel(String text, Point2D p1, double xOffset, double yOffset, AnchorPane root) {
		Text t = new Text(text);
		t.xProperty().bind(root.widthProperty().multiply(p1.getX()).add(xOffset));
		t.yProperty().bind(root.heightProperty().multiply(p1.getY()).add(yOffset));
		root.getChildren().add(t);
		gridCornerLabels.add(t);
	}

	public Text addLabel(final Text t, final Point2D p1, final Point2D p2, final double offset, final AnchorPane root) {

		double dx = p2.getX() - p1.getX();
		double dy = p2.getY() - p1.getY();

		double x = (p1.getX() + (dx / 2)) * root.getWidth();
		double y = (p1.getY() + (dy / 2)) * root.getHeight();

		Point2D p1h = new Point2D(p1.getX() * root.getWidth(), p1.getY() * root.getHeight());
		Point2D p2h = new Point2D(p2.getX() * root.getWidth(), p2.getY() * root.getHeight());
		double angle = Math.atan((p2h.getY() - p1h.getY()) / (p2h.getX() - p1h.getX())) * 360d / 2d / Math.PI;

		double pOffset = Math.sqrt(Math.pow(root.getHeight() * offset, 2) + Math.pow(root.getWidth() * offset, 2));
		if (offset < 0)
			pOffset = -pOffset;

		t.setX(x - t.getLayoutBounds().getWidth() / 2);
		t.setY(y + t.getLayoutBounds().getHeight() / 2 - pOffset);
		t.getTransforms().clear();
		t.getTransforms().add(new Rotate(angle, x, y));

		t.textProperty().addListener(new ChangeListener<String>() {
			@Override
			public void changed(ObservableValue<? extends String> arg0, String arg1, String arg2) {
				double dx = p2.getX() - p1.getX();
				double dy = p2.getY() - p1.getY();

				double x = (p1.getX() + (dx / 2)) * root.getWidth();
				double y = (p1.getY() + (dy / 2)) * root.getHeight();

				Point2D p1h = new Point2D(p1.getX() * root.getWidth(), p1.getY() * root.getHeight());
				Point2D p2h = new Point2D(p2.getX() * root.getWidth(), p2.getY() * root.getHeight());
				double angle = Math.atan((p2h.getY() - p1h.getY()) / (p2h.getX() - p1h.getX())) * 360d / 2d / Math.PI;

				double pOffset = Math.sqrt(Math.pow(root.getHeight() * offset, 2) + Math.pow(root.getWidth() * offset, 2));
				if (offset < 0)
					pOffset = -pOffset;

				t.setX(x - t.getLayoutBounds().getWidth() / 2);
				t.setY(y + t.getLayoutBounds().getHeight() / 2 - pOffset);
				t.getTransforms().clear();
				t.getTransforms().add(new Rotate(angle, x, y));
			}
		});

		root.widthProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				double dx = p2.getX() - p1.getX();
				double dy = p2.getY() - p1.getY();

				double x = (p1.getX() + (dx / 2)) * root.getWidth();
				double y = (p1.getY() + (dy / 2)) * root.getHeight();

				Point2D p1h = new Point2D(p1.getX() * root.getWidth(), p1.getY() * root.getHeight());
				Point2D p2h = new Point2D(p2.getX() * root.getWidth(), p2.getY() * root.getHeight());
				double angle = Math.atan((p2h.getY() - p1h.getY()) / (p2h.getX() - p1h.getX())) * 360d / 2d / Math.PI;

				double pOffset = Math.sqrt(Math.pow(root.getHeight() * offset, 2) + Math.pow(root.getWidth() * offset, 2));
				if (offset < 0)
					pOffset = -pOffset;

				t.setX(x - t.getLayoutBounds().getWidth() / 2);
				t.setY(y + t.getLayoutBounds().getHeight() / 2 - pOffset);
				t.getTransforms().clear();
				t.getTransforms().add(new Rotate(angle, x, y));
			}
		});

		root.heightProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				double dx = p2.getX() - p1.getX();
				double dy = p2.getY() - p1.getY();

				double x = (p1.getX() + (dx / 2)) * root.getWidth();
				double y = (p1.getY() + (dy / 2)) * root.getHeight();

				Point2D p1h = new Point2D(p1.getX() * root.getWidth(), p1.getY() * root.getHeight());
				Point2D p2h = new Point2D(p2.getX() * root.getWidth(), p2.getY() * root.getHeight());
				double angle = Math.atan((p2h.getY() - p1h.getY()) / (p2h.getX() - p1h.getX())) * 360d / 2d / Math.PI;

				double pOffset = Math.sqrt(Math.pow(root.getHeight() * offset, 2) + Math.pow(root.getWidth() * offset, 2));
				if (offset < 0)
					pOffset = -pOffset;

				t.setX(x - t.getLayoutBounds().getWidth() / 2);
				t.setY(y + t.getLayoutBounds().getHeight() / 2 - pOffset);
				t.getTransforms().clear();
				t.getTransforms().add(new Rotate(angle, x, y));
			}
		});
		return t;

	}

	public void addPiperValue(PiperValue valueset) {
		piperValues.add(valueset);
		drawPiperValue(valueset);
	}

	private void createlabels(Point2D p1, Point2D p2, int xOffset, int yOffset, AnchorPane root) {
		for (int i = gridMajorTick; i < 100; i = i + gridMajorTick) {
			double percent = i / 100d;
			Point2D p = new Point2D(p1.getX() + (p2.getX() - p1.getX()) * percent, p1.getY() + (p2.getY() - p1.getY()) * percent);
			Text t = new Text(i + "");
			t.xProperty().bind(root.widthProperty().multiply(p.getX()).add(xOffset));
			t.yProperty().bind(root.heightProperty().multiply(p.getY()).add(yOffset));
			root.getChildren().add(t);
		}
	}

	private Line createLine(Point2D start, Point2D end, double strokeWidth, AnchorPane root) {
		Line line = new Line();
		line.startXProperty().bind(root.widthProperty().multiply(start.getX()));
		line.startYProperty().bind(root.heightProperty().multiply(start.getY()));
		line.endXProperty().bind(root.widthProperty().multiply(end.getX()));
		line.endYProperty().bind(root.heightProperty().multiply(end.getY()));
		line.setStrokeWidth(strokeWidth);
		return line;
	}

	private void createSubLines(Point2D p1, Point2D p2, Point2D p3, AnchorPane root) {
		for (int i = 0; i < 100; i = i + gridMinorTick) {
			if (i != 0 && i != 100) {
				float percent = i / 100f;
				Point2D a = new Point2D(p1.getX() + (p2.getX() - p1.getX()) * percent, p1.getY() + (p2.getY() - p1.getY()) * percent);
				Point2D b = new Point2D(p1.getX() + (p3.getX() - p1.getX()) * percent, p1.getY() + (p3.getY() - p1.getY()) * percent);
				if (i % gridMajorTick == 0) {
					Line l = createLine(a, b, gridMajorLineStrokeWidth, root);
					root.getChildren().add(l);
					gridMajorElements.add(l);

					l = createLine(a, b, gridMinorLineStrokeWidth, root);
					root.getChildren().add(l);
					gridMinorElements.add(l);
				} else {
					Line l = createLine(a, b, gridMinorLineStrokeWidth, root);
					root.getChildren().add(l);
					gridMinorElements.add(l);
				}
			}
		}
	}

	private void createSubLines(Point2D p1, Point2D p2, Point2D p3, Point2D p4, AnchorPane root) {
		for (int i = 0; i < 100; i = i + gridMinorTick) {
			if (i != 0 && i != 100) {
				float percent = i / 100f;
				Point2D a = new Point2D(p1.getX() + (p2.getX() - p1.getX()) * percent, p1.getY() + (p2.getY() - p1.getY()) * percent);
				Point2D b = new Point2D(p3.getX() + (p4.getX() - p3.getX()) * percent, p3.getY() + (p4.getY() - p3.getY()) * percent);
				if (i % gridMajorTick == 0) {
					Line l = createLine(a, b, gridMajorLineStrokeWidth, root);
					root.getChildren().add(l);
					gridMajorElements.add(l);

					l = createLine(a, b, gridMinorLineStrokeWidth, root);
					root.getChildren().add(l);
					gridMinorElements.add(l);
				} else {
					Line l = createLine(a, b, gridMinorLineStrokeWidth, root);
					root.getChildren().add(l);
					gridMinorElements.add(l);
				}
			}
		}
	}

	private void drawArrow(Point2D p1, Point2D p2, double offset, double percentLength, AnchorPane root) {

		Point2D np1 = LinearCalculation.perpendicular(p1, p2, p1, offset);
		Point2D np2 = LinearCalculation.perpendicular(p1, p2, p2, offset);

		double factorA = (1 - percentLength) / 2;
		double factorB = factorA + percentLength;
		double factorC = factorA + percentLength * 3d / 4d;

		Point2D np3 = LinearCalculation.pointOnLine(np1, np2, factorA);
		Point2D np4 = LinearCalculation.pointOnLine(np1, np2, factorB);

		Point2D np5 = LinearCalculation.pointOnLine(np1, np2, factorC);
		Point2D np6 = LinearCalculation.pointOnLine(np1, np2, factorB);

		Line l = createLine(np5, np6, 2, root);

		double angle = 0;

		if (offset < 0)
			angle = 25;
		else
			angle = -25;

		Rotate r = new Rotate(angle, np6.getX(), np6.getY());
		r.pivotXProperty().bind(root.widthProperty().multiply(np6.getX()));
		r.pivotYProperty().bind(root.heightProperty().multiply(np6.getY()));

		l.getTransforms().add(r);
		root.getChildren().add(l);
		Line l2 = createLine(np3, np4, 2, root);
		root.getChildren().add(l2);

		arrowElementList.add(l);
		arrowElementList.add(l2);
	}

	public void drawCircle(Point2D p, double r) {
		Circle c = new Circle(p.getX(), p.getY(), r);
		c.centerXProperty().bind(root.widthProperty().multiply(p.getX()));
		c.centerYProperty().bind(root.heightProperty().multiply(p.getY()));
		root.getChildren().add(c);
	}

	private void drawPiperValue(PiperValue valueset) {
		// Calculate point in triangle 1
		Point2D p1 = LinearCalculation.pointOnLine(p02, p01, valueset.getCa());
		Point2D p2 = LinearCalculation.add(LinearCalculation.unitVector(p02, p03), p1);

		Point2D p3 = LinearCalculation.pointOnLine(p01, p03, valueset.getMg());
		Point2D p4 = LinearCalculation.add(LinearCalculation.unitVector(p01, p02), p3);

		// Calculate point in triangle 2
		Point2D p5 = LinearCalculation.pointOnLine(p04, p05, valueset.getCl());
		Point2D p6 = LinearCalculation.add(LinearCalculation.unitVector(p04, p06), p5);

		Point2D p7 = LinearCalculation.pointOnLine(p05, p06, valueset.getSo4());
		Point2D p8 = LinearCalculation.add(LinearCalculation.unitVector(p04, p05), p7);

		// Calculate the intersections points
		Point2D intersect1 = LinearCalculation.intersectLines(p1, p2, p3, p4);
		Point2D intersect2 = LinearCalculation.intersectLines(p5, p6, p7, p8);
		Point2D intersect3 = LinearCalculation.intersectLines(intersect1, LinearCalculation.add(LinearCalculation.unitVector(p01, p03), intersect1), intersect2,
				LinearCalculation.add(LinearCalculation.unitVector(p06, p05), intersect2));

		Shape shapeTriangle1 = null;
		Shape shapeTriangle2 = null;
		Shape shapeDiamont = null;

		if (valueset.getShape() instanceof Circle) {
			shapeTriangle1 = shapeCloneCircle((Circle) valueset.getShape());
			shapeTriangle2 = shapeCloneCircle((Circle) valueset.getShape());
			shapeDiamont = shapeCloneCircle((Circle) valueset.getShape());
		} else if (valueset.getShape() instanceof Rectangle) {

		} else {
			shapeTriangle1 = new Circle();
			shapeTriangle2 = new Circle();
			shapeDiamont = new Circle();
		}

		Translate translate = new Translate();
		translate.xProperty().bind(root.widthProperty().multiply(intersect1.getX()));
		translate.yProperty().bind(root.heightProperty().multiply(intersect1.getY()));
		shapeTriangle1.getTransforms().add(translate);

		translate = new Translate();
		translate.xProperty().bind(root.widthProperty().multiply(intersect2.getX()));
		translate.yProperty().bind(root.heightProperty().multiply(intersect2.getY()));
		shapeTriangle2.getTransforms().add(translate);

		translate = new Translate();
		translate.xProperty().bind(root.widthProperty().multiply(intersect3.getX()));
		translate.yProperty().bind(root.heightProperty().multiply(intersect3.getY()));
		shapeDiamont.getTransforms().add(translate);

		root.getChildren().add(shapeTriangle1);
		root.getChildren().add(shapeTriangle2);
		root.getChildren().add(shapeDiamont);

		DecimalFormat df = new DecimalFormat("0.0");

		BubbleInformation b1 = new BubbleInformation(valueset.getText() + "\nCa   : " + df.format(valueset.getCa() * 100) + " %\nMg   : " + df.format(valueset.getMg() * 100) + " %\nNa+K : "
				+ df.format(valueset.getNak() * 100) + " %", 0, 0, root);
		BubbleInformation b2 = new BubbleInformation(valueset.getText() + "\nHCO3 : " + df.format(valueset.getHco3() * 100) + " %\nSO4  : " + df.format(valueset.getSo4() * 100) + " %\nCl   : "
				+ df.format(valueset.getCl() * 100) + " %", 0, 0, root);
		BubbleInformation b3 = new BubbleInformation(valueset.getText() + "\nSO4 + Cl   : " + df.format((1 - valueset.getHco3()) * 100) + " %\nCO3 + HCO3 : " + df.format(valueset.getHco3() * 100)
				+ " %\nCa + Mg    : " + df.format((1 - valueset.getNak()) * 100) + " %\nNa + K     : " + df.format(valueset.getNak() * 100) + " %", 0, 0, root);
		shapeAddBubble(shapeTriangle1, shapeTriangle2, shapeDiamont, b1, b2, b3);

	}

	public double getDiagramBorderLineStrokeWidth() {
		return diagramBorderLineStrokeWidth;
	}

	public double getGridMajorLineStrokeWidth() {
		return this.gridMajorLineStrokeWidth;
	}

	public int getGridMajorTick() {
		return gridMajorTick;
	}

	public double getGridMinorLineStrokeWidth() {
		return this.gridMinorLineStrokeWidth;
	}

	public int getGridMinorTick() {
		return gridMinorTick;
	}

	public ObservableList<PiperValue> getPiperValues() {
		return piperValues;
	}

	public Boolean getShowArrows() {
		return this.showArrows;
	}

	public Boolean getShowAxisLables() {
		return showAxisLables;
	}

	public Boolean getShowCroshair() {
		return showCroshair;
	}

	public Boolean getShowGridCornerLabels() {
		return showGridCornerLabels;
	}

	public Boolean getShowGridMajorLines() {
		return showGridMajorLines;
	}

	public Boolean getShowGridMinorLines() {
		return showGridMinorLines;
	}

	private void initCrosshair() {

		DropShadow dropShadow = new DropShadow();
		dropShadow.setRadius(5.0);
		dropShadow.setOffsetX(3.0);
		dropShadow.setOffsetY(3.0);
		dropShadow.setColor(Color.color(0.4, 0.5, 0.5));

		crosshair_1_Rectangle = initCrosshairRectangle();
		crosshair_1_Rectangle.setEffect(dropShadow);
		crosshair_1_Text = initCrosshairText();
		root.getChildren().add(crosshair_1_Rectangle);
		root.getChildren().add(crosshair_1_Text);

		crosshair_2_Rectangle = initCrosshairRectangle();
		crosshair_2_Rectangle.setEffect(dropShadow);
		crosshair_2_Text = initCrosshairText();
		root.getChildren().add(crosshair_2_Rectangle);
		root.getChildren().add(crosshair_2_Text);

		crosshair_3_Rectangle = initCrosshairRectangle();
		crosshair_3_Rectangle.setEffect(dropShadow);
		crosshair_3_Text = initCrosshairText();
		root.getChildren().add(crosshair_3_Rectangle);
		root.getChildren().add(crosshair_3_Text);

		crosshair_4_Rectangle = initCrosshairRectangle();
		crosshair_4_Rectangle.setEffect(dropShadow);
		crosshair_4_Text = initCrosshairText();
		root.getChildren().add(crosshair_4_Rectangle);
		root.getChildren().add(crosshair_4_Text);

		crosshair_5_Rectangle = initCrosshairRectangle();
		crosshair_5_Rectangle.setEffect(dropShadow);
		crosshair_5_Text = initCrosshairText();
		root.getChildren().add(crosshair_5_Rectangle);
		root.getChildren().add(crosshair_5_Text);

		crosshair_6_Rectangle = initCrosshairRectangle();
		crosshair_6_Rectangle.setEffect(dropShadow);
		crosshair_6_Text = initCrosshairText();
		root.getChildren().add(crosshair_6_Rectangle);
		root.getChildren().add(crosshair_6_Text);

		crosshair_7_Rectangle = initCrosshairRectangle();
		crosshair_7_Rectangle.setEffect(dropShadow);
		crosshair_7_Text = initCrosshairText();
		root.getChildren().add(crosshair_7_Rectangle);
		root.getChildren().add(crosshair_7_Text);

		crosshair_8_Rectangle = initCrosshairRectangle();
		crosshair_8_Rectangle.setEffect(dropShadow);
		crosshair_8_Text = initCrosshairText();
		root.getChildren().add(crosshair_8_Rectangle);
		root.getChildren().add(crosshair_8_Text);

		crosshair_1_Rectangle.setVisible(false);
		crosshair_1_Text.setVisible(false);
		crosshair_2_Rectangle.setVisible(false);
		crosshair_2_Text.setVisible(false);
		crosshair_3_Rectangle.setVisible(false);
		crosshair_3_Text.setVisible(false);
		crosshair_4_Rectangle.setVisible(false);
		crosshair_4_Text.setVisible(false);
		crosshair_5_Rectangle.setVisible(false);
		crosshair_5_Text.setVisible(false);
		crosshair_6_Rectangle.setVisible(false);
		crosshair_6_Text.setVisible(false);
		crosshair_7_Rectangle.setVisible(false);
		crosshair_7_Text.setVisible(false);
		crosshair_8_Rectangle.setVisible(false);
		crosshair_8_Text.setVisible(false);

		root.setOnMouseMoved(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent mouseEvent) {
				Point2D currentPosition = new Point2D(mouseEvent.getX() / root.getWidth(), mouseEvent.getY() / root.getHeight());

				if (LinearCalculation.isPointInTriangle(currentPosition, p01, p02, p03) && showCroshair) {
					Point2D positionVector = new Point2D(mouseEvent.getX() / root.getWidth(), mouseEvent.getY() / root.getHeight());
					Point2D directionsVector = LinearCalculation.directionVector(p01, p03);
					Point2D point2 = LinearCalculation.add(positionVector, directionsVector);

					Point2D pointOnLine_P03P02 = LinearCalculation.intersectLines(positionVector, point2, p03, p02);
					Point2D pointOnLine_P08P07 = LinearCalculation.intersectLines(positionVector, point2, p07, p08);
					Point2D pointOnLine_P10P09 = LinearCalculation.intersectLines(positionVector, point2, p10, p09);

					directionsVector = LinearCalculation.directionVector(p01, p02);
					point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P01P03 = LinearCalculation.intersectLines(positionVector, point2, p01, p03);

					directionsVector = LinearCalculation.directionVector(p03, p02);
					point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P02P01 = LinearCalculation.intersectLines(positionVector, point2, p01, p02);

					setLine(currentPosition, pointOnLine_P03P02, triangle1Axis1);
					setLine(pointOnLine_P10P09, pointOnLine_P08P07, triangle1Axis1_2);
					setLine(pointOnLine_P01P03, currentPosition, triangle1Axis2);
					setLine(currentPosition, pointOnLine_P02P01, triangle1Axis3);

					// Crosshair label
					Point2D centerLabel2 = LinearCalculation.pointOnLine(pointOnLine_P03P02, pointOnLine_P08P07, .5);
					double distance = LinearCalculation.length(pointOnLine_P03P02, centerLabel2);

					Point2D centerLabel3 = new Point2D(pointOnLine_P01P03.getX() - distance, pointOnLine_P01P03.getY());
					Point2D centerLabel1 = LinearCalculation.add(pointOnLine_P02P01,
							LinearCalculation.mulitpyFactor(LinearCalculation.directionVector(p03, p02), 1d / LinearCalculation.length(p03, p02) * distance));
					Point2D centerLabel8 = LinearCalculation.add(pointOnLine_P10P09,
							LinearCalculation.mulitpyFactor(LinearCalculation.directionVector(p01, p03), 1d / LinearCalculation.length(p03, p01) * distance));

					double percent_NaK_Ca = 1d / LinearCalculation.length(p02, p01) * LinearCalculation.length(pointOnLine_P02P01, p02);
					double percent_Mg_NaK = 1d / LinearCalculation.length(p03, p02) * LinearCalculation.length(pointOnLine_P03P02, p03);
					double percent_Ca_Mg = 1d / LinearCalculation.length(p01, p03) * LinearCalculation.length(pointOnLine_P01P03, p01);

					setValueLabel(centerLabel1, crosshair_1_Rectangle, crosshair_1_Text, percent_NaK_Ca);
					setValueLabel(centerLabel2, crosshair_2_Rectangle, crosshair_2_Text, percent_Mg_NaK);
					setValueLabel(centerLabel3, crosshair_3_Rectangle, crosshair_3_Text, percent_Ca_Mg);
					setValueLabel(centerLabel8, crosshair_8_Rectangle, crosshair_8_Text, 1 - percent_Mg_NaK);

					crosshair_1_Rectangle.setVisible(true);
					crosshair_1_Text.setVisible(true);
					crosshair_2_Rectangle.setVisible(true);
					crosshair_2_Text.setVisible(true);
					crosshair_3_Rectangle.setVisible(true);
					crosshair_3_Text.setVisible(true);
					crosshair_8_Rectangle.setVisible(true);
					crosshair_8_Text.setVisible(true);
					triangle1Axis1.setVisible(true);
					triangle1Axis2.setVisible(true);
					triangle1Axis3.setVisible(true);
					triangle1Axis1_2.setVisible(true);
					root.setCursor(Cursor.NONE);
				} else if (LinearCalculation.isPointInTriangle(currentPosition, p04, p05, p06) && showCroshair) {
					Point2D positionVector = new Point2D(mouseEvent.getX() / root.getWidth(), mouseEvent.getY() / root.getHeight());

					Point2D directionsVector = LinearCalculation.directionVector(p06, p05);
					Point2D point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P06P04 = LinearCalculation.intersectLines(positionVector, point2, p06, p04);
					Point2D pointOnLine_P10P07 = LinearCalculation.intersectLines(positionVector, point2, p07, p10);
					Point2D pointOnLine_P09P08 = LinearCalculation.intersectLines(positionVector, point2, p08, p09);
					setLine(pointOnLine_P06P04, currentPosition, triangle2Axis1);
					setLine(pointOnLine_P09P08, pointOnLine_P10P07, triangle2Axis1_2);

					directionsVector = LinearCalculation.directionVector(p04, p05);
					point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P05P06 = LinearCalculation.intersectLines(positionVector, point2, p05, p06);
					setLine(currentPosition, pointOnLine_P05P06, triangle2Axis2);

					directionsVector = LinearCalculation.directionVector(p04, p06);
					point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P04P05 = LinearCalculation.intersectLines(positionVector, point2, p04, p05);
					setLine(pointOnLine_P04P05, currentPosition, triangle2Axis3);

					double percent_HCO3CO3_Cl = 1d / LinearCalculation.length(p04, p05) * LinearCalculation.length(pointOnLine_P04P05, p04);
					double percent_Cl_SO4 = 1d / LinearCalculation.length(p03, p02) * LinearCalculation.length(pointOnLine_P05P06, p05);
					double percent_SO4_HCO3CO3 = 1d / LinearCalculation.length(p01, p03) * LinearCalculation.length(pointOnLine_P06P04, p06);

					// Crosshair label
					Point2D centerLabel6 = LinearCalculation.pointOnLine(pointOnLine_P06P04, pointOnLine_P10P07, .5);
					double distance = LinearCalculation.length(pointOnLine_P06P04, centerLabel6);

					Point2D centerLabel4 = LinearCalculation.add(pointOnLine_P04P05,
							LinearCalculation.mulitpyFactor(LinearCalculation.directionVector(p06, p04), 1d / LinearCalculation.length(p04, p06) * distance));
					Point2D centerLabel5 = new Point2D(pointOnLine_P05P06.getX() + distance, pointOnLine_P05P06.getY());
					Point2D centerLabel7 = LinearCalculation.add(pointOnLine_P09P08,
							LinearCalculation.mulitpyFactor(LinearCalculation.directionVector(p10, p09), 1d / LinearCalculation.length(p09, p10) * distance));

					setValueLabel(centerLabel4, crosshair_4_Rectangle, crosshair_4_Text, percent_HCO3CO3_Cl);
					setValueLabel(centerLabel5, crosshair_5_Rectangle, crosshair_5_Text, percent_Cl_SO4);
					setValueLabel(centerLabel6, crosshair_6_Rectangle, crosshair_6_Text, percent_SO4_HCO3CO3);
					setValueLabel(centerLabel7, crosshair_7_Rectangle, crosshair_7_Text, 1 - percent_SO4_HCO3CO3);

					crosshair_4_Rectangle.setVisible(true);
					crosshair_4_Text.setVisible(true);
					crosshair_5_Rectangle.setVisible(true);
					crosshair_5_Text.setVisible(true);
					crosshair_6_Rectangle.setVisible(true);
					crosshair_6_Text.setVisible(true);
					crosshair_7_Rectangle.setVisible(true);
					crosshair_7_Text.setVisible(true);
					triangle2Axis1.setVisible(true);
					triangle2Axis2.setVisible(true);
					triangle2Axis3.setVisible(true);
					triangle2Axis1_2.setVisible(true);
					root.setCursor(Cursor.NONE);
				} else if ((LinearCalculation.isPointInTriangle(currentPosition, p07, p08, p10) || LinearCalculation.isPointInTriangle(currentPosition, p08, p09, p10)) && showCroshair) {
					Point2D positionVector = new Point2D(mouseEvent.getX() / root.getWidth(), mouseEvent.getY() / root.getHeight());

					Point2D directionsVector = LinearCalculation.directionVector(p09, p10);
					Point2D point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P08P09 = LinearCalculation.intersectLines(positionVector, point2, p08, p09);
					Point2D pointOnLine_P07P10 = LinearCalculation.intersectLines(positionVector, point2, p10, p07);
					Point2D pointOnLine_P04P06 = LinearCalculation.intersectLines(positionVector, point2, p06, p04);

					setLine(pointOnLine_P08P09, pointOnLine_P07P10, diamontAxis1_1);
					setLine(pointOnLine_P04P06, LinearCalculation.intersectLines(positionVector, point2, p04, p05), diamontAxis1_2);

					directionsVector = LinearCalculation.directionVector(p08, p09);
					point2 = LinearCalculation.add(positionVector, directionsVector);
					Point2D pointOnLine_P10P09 = LinearCalculation.intersectLines(positionVector, point2, p10, p09);
					Point2D pointOnLine_P08P07 = LinearCalculation.intersectLines(positionVector, point2, p08, p07);
					Point2D pointOnLine_P03P02 = LinearCalculation.intersectLines(positionVector, point2, p03, p02);

					setLine(pointOnLine_P10P09, pointOnLine_P08P07, diamontAxis2_1);
					setLine(pointOnLine_P03P02, LinearCalculation.intersectLines(positionVector, point2, p01, p02), diamontAxis2_2);

					double percent_SO4_Cl = 1d / LinearCalculation.length(p08, p09) * LinearCalculation.length(pointOnLine_P08P09, p08);
					double percent_CO3_HCO3 = 1 - percent_SO4_Cl;
					double percent_Ca_Mg = 1d / LinearCalculation.length(p10, p09) * LinearCalculation.length(pointOnLine_P10P09, p10);
					double percent_Na_K = 1 - percent_Ca_Mg;

					// Crosshair label
					Point2D centerLabel2 = LinearCalculation.pointOnLine(pointOnLine_P03P02, pointOnLine_P08P07, .5);
					// double distance1 =
					// LinearCalculation.length(pointOnLine_P03P02,
					// centerLabel2);

					Point2D centerLabel6 = LinearCalculation.pointOnLine(pointOnLine_P04P06, pointOnLine_P07P10, .5);
					double distance2 = LinearCalculation.length(pointOnLine_P04P06, centerLabel6);

					Point2D centerLabel7 = LinearCalculation.add(pointOnLine_P08P09,
							LinearCalculation.mulitpyFactor(LinearCalculation.directionVector(p10, p09), 1d / LinearCalculation.length(p10, p09) * distance2));
					Point2D centerLabel8 = LinearCalculation.add(pointOnLine_P10P09,
							LinearCalculation.mulitpyFactor(LinearCalculation.directionVector(p08, p09), 1d / LinearCalculation.length(p08, p09) * distance2));

					setValueLabel(centerLabel2, crosshair_2_Rectangle, crosshair_2_Text, percent_Na_K);
					setValueLabel(centerLabel6, crosshair_6_Rectangle, crosshair_6_Text, percent_CO3_HCO3);
					setValueLabel(centerLabel7, crosshair_7_Rectangle, crosshair_7_Text, percent_SO4_Cl);
					setValueLabel(centerLabel8, crosshair_8_Rectangle, crosshair_8_Text, percent_Ca_Mg);

					crosshair_2_Rectangle.setVisible(true);
					crosshair_2_Text.setVisible(true);
					crosshair_6_Rectangle.setVisible(true);
					crosshair_6_Text.setVisible(true);
					crosshair_7_Rectangle.setVisible(true);
					crosshair_7_Text.setVisible(true);
					crosshair_8_Rectangle.setVisible(true);
					crosshair_8_Text.setVisible(true);
					diamontAxis1_1.setVisible(true);
					diamontAxis1_2.setVisible(true);
					diamontAxis2_1.setVisible(true);
					diamontAxis2_2.setVisible(true);
					root.setCursor(Cursor.NONE);
				} else {

					triangle2Axis1.setVisible(false);
					triangle2Axis2.setVisible(false);
					triangle2Axis3.setVisible(false);
					triangle2Axis1_2.setVisible(false);

					triangle1Axis1.setVisible(false);
					triangle1Axis2.setVisible(false);
					triangle1Axis3.setVisible(false);
					triangle1Axis1_2.setVisible(false);

					diamontAxis1_1.setVisible(false);
					diamontAxis1_2.setVisible(false);
					diamontAxis2_1.setVisible(false);
					diamontAxis2_2.setVisible(false);

					crosshair_1_Rectangle.setVisible(false);
					crosshair_1_Text.setVisible(false);
					crosshair_2_Rectangle.setVisible(false);
					crosshair_2_Text.setVisible(false);
					crosshair_3_Rectangle.setVisible(false);
					crosshair_3_Text.setVisible(false);
					crosshair_4_Rectangle.setVisible(false);
					crosshair_4_Text.setVisible(false);
					crosshair_5_Rectangle.setVisible(false);
					crosshair_5_Text.setVisible(false);
					crosshair_6_Rectangle.setVisible(false);
					crosshair_6_Text.setVisible(false);
					crosshair_7_Rectangle.setVisible(false);
					crosshair_7_Text.setVisible(false);
					crosshair_8_Rectangle.setVisible(false);
					crosshair_8_Text.setVisible(false);

					root.setCursor(Cursor.DEFAULT);
				}

			}
		});
	}

	private Rectangle initCrosshairRectangle() {
		Rectangle r = new Rectangle(10, 10, 34, 24);
		r.setArcHeight(10);
		r.setArcWidth(10);
		r.setFill(Color.WHITE);
		r.setStrokeWidth(1);
		r.setStroke(Color.GREY);
		return r;
	}

	private Text initCrosshairText() {
		Text t = new Text();
		t.setTextOrigin(VPos.TOP);
		t.setTextAlignment(TextAlignment.LEFT);
		return t;
	}

	private void initDiamond() {
		root.getChildren().add(diamontAxis1_1);
		root.getChildren().add(diamontAxis1_2);
		root.getChildren().add(diamontAxis2_1);
		root.getChildren().add(diamontAxis2_2);

		Line l;
		l = createLine(p07, p08, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p08, p09, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p09, p10, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p10, p07, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		createSubLines(p07, p10, p08, p09, this.root);
		createSubLines(p07, p08, p10, p09, this.root);

		createlabels(p08, p09, -20, 0, this.root);
		createlabels(p10, p09, 3, 0, this.root);
		createlabels(p10, p07, 3, 13, this.root);
		createlabels(p08, p07, -15, 15, this.root);

		addLabel(labelSulfateCloride, p08, p09, labelOffset, this.root);
		addLabel(labelCalciumMagnesium, p09, p10, labelOffset, this.root);

		drawArrow(p08, p09, -arrowOffset, .08, this.root);
		drawArrow(p10, p09, arrowOffset, .08, this.root);
		drawArrow(p10, p07, -arrowOffset, .08, this.root);
		drawArrow(p08, p07, arrowOffset, .08, this.root);

	}

	private void initTriangle1() {
		root.getChildren().add(triangle1Axis1);
		root.getChildren().add(triangle1Axis2);
		root.getChildren().add(triangle1Axis3);
		root.getChildren().add(triangle1Axis1_2);

		Line l;
		l = createLine(p01, p02, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p01, p03, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p02, p03, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		createSubLines(p01, p02, p03, this.root);
		createSubLines(p02, p01, p03, this.root);
		createSubLines(p03, p01, p02, this.root);

		createlabels(p01, p03, -20, 0, this.root);
		createlabels(p03, p02, 3, 0, this.root);
		createlabels(p02, p01, -5, 15, this.root);

		addLabel("Ca", p01, -20, 20, this.root);
		addLabel("Na+K", p02, -20, 20, this.root);
		addLabel("Mg", p03, -13, -10, this.root);

		addLabel(labelMagnesium, p01, p03, labelOffset, this.root);
		addLabel(labelSodiumPotassium, p03, p02, labelOffset, this.root);
		addLabel(labelCalcium, p01, p02, -labelOffset, this.root);

		drawArrow(p01, p03, -arrowOffset, .08, this.root);
		drawArrow(p03, p02, -arrowOffset, .08, this.root);
		drawArrow(p02, p01, -arrowOffset, .08, this.root);

	}

	private void initTriangle2() {
		root.getChildren().add(triangle2Axis1);
		root.getChildren().add(triangle2Axis2);
		root.getChildren().add(triangle2Axis3);
		root.getChildren().add(triangle2Axis1_2);

		Line l;
		l = createLine(p04, p05, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p04, p06, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		l = createLine(p05, p06, diagramBorderLineStrokeWidth, this.root);
		this.root.getChildren().add(l);
		diagramBorderLine.add(l);

		createSubLines(p04, p05, p06, this.root);
		createSubLines(p05, p04, p06, this.root);
		createSubLines(p06, p04, p05, this.root);

		createlabels(p06, p04, -20, 0, this.root);
		createlabels(p05, p06, 3, 0, this.root);
		createlabels(p04, p05, -5, 15, this.root);

		addLabel("HCO3+CO3", p04, -40, 20, this.root);
		addLabel("Cl", p05, 0, 20, this.root);
		addLabel("SO4", p06, -13, -10, this.root);

		addLabel(labelCarbonateBicarbonate, p04, p06, labelOffset, this.root);
		addLabel(labelSulfate, p06, p05, labelOffset, this.root);
		addLabel(labelChloride, p04, p05, -labelOffset, this.root);

		drawArrow(p06, p04, arrowOffset, .08, this.root);
		drawArrow(p05, p06, arrowOffset, .08, this.root);
		drawArrow(p04, p05, arrowOffset, .08, this.root);
	}

	public boolean isShowDataLabels() {
		return showDataLabels;
	}

	public boolean isShowDiagramBorderLine() {
		return showDiagramBorderLine;
	}

	public void rebuildDiagram() {
		// for (int i = 0; i < root.getChildren().size(); i++) {
		// if (root.getChildren().get(i) instanceof Line) {
		// ((Line) root.getChildren().get(i)).startXProperty().unbind();
		// ((Line) root.getChildren().get(i)).startYProperty().unbind();
		// ((Line) root.getChildren().get(i)).endXProperty().unbind();
		// ((Line) root.getChildren().get(i)).endYProperty().unbind();
		//
		// for (int j = 0; j < ((Line)
		// root.getChildren().get(i)).getTransforms().size(); j++) {
		// if (((Line) root.getChildren().get(i)).getTransforms().get(j)
		// instanceof Rotate){
		// ((Rotate)((Line)
		// root.getChildren().get(i)).getTransforms().get(j)).pivotXProperty().unbind();
		// ((Rotate)((Line)
		// root.getChildren().get(i)).getTransforms().get(j)).pivotYProperty().unbind();
		// }
		// }
		//
		// }
		//
		// if (root.getChildren().get(i) instanceof Text) {
		// ((Text) root.getChildren().get(i)).xProperty().unbind();
		// ((Text) root.getChildren().get(i)).yProperty().unbind();
		// }
		// }

		if (root != null) {

			root.getChildren().clear();
			arrowElementList.clear();
			gridMajorElements.clear();
			gridMinorElements.clear();
			gridCornerLabels.clear();
			diagramBorderLine.clear();

			b = (1f - 3f * a) / 2f;
			p01 = new Point2D(a, 1 - a);
			p02 = new Point2D(a + b, 1 - a);
			p03 = new Point2D(a + b / 2, 1 - a - b);

			p04 = new Point2D(2 * a + b, 1 - a);
			p05 = new Point2D(2 * a + 2 * b, 1 - a);
			p06 = new Point2D(2 * a + 3f / 2f * b, 1 - a - b);

			p07 = new Point2D(a + b + a / 2, 1 - 2 * a);
			p08 = new Point2D(a + b / 2 + a / 2, 1 - 2 * a - b);
			p09 = new Point2D(a + b + a / 2, 1 - 2 * a - 2 * b);
			p10 = new Point2D(a + b + a / 2 + b / 2, 1 - 2 * a - b);

			root.getChildren().add(labelSulfateCloride);
			root.getChildren().add(labelCalciumMagnesium);

			root.getChildren().add(labelMagnesium);
			root.getChildren().add(labelSodiumPotassium);
			root.getChildren().add(labelCalcium);

			root.getChildren().add(labelCarbonateBicarbonate);
			root.getChildren().add(labelSulfate);
			root.getChildren().add(labelChloride);

			initTriangle1();
			initTriangle2();
			initDiamond();
			initCrosshair();
			setShowArrows(this.showArrows);
			setShowGridMinorLines(this.showGridMinorLines);
			setShowGridMajorLines(this.showGridMajorLines);
			setShowGridCornerLabels(this.showGridCornerLabels);
			setShowDiagramBorderLine(this.showDiagramBorderLine);

			for (int i = 0; i < piperValues.size(); i++) {
				drawPiperValue(piperValues.get(i));
			}
		}
	}

	public void setBorderWidth(double value) {
		this.a = value;
		rebuildDiagram();
	}

	public void setDiagramBorderLineStrokeWidth(double diagramBorderLineStrokeWidth) {
		this.diagramBorderLineStrokeWidth = diagramBorderLineStrokeWidth;
		for (int i = 0; i < diagramBorderLine.size(); i++) {
			diagramBorderLine.get(i).setStrokeWidth(diagramBorderLineStrokeWidth);
		}
	}

	public void setGridMajorLineStrokeWidth(double value) {
		this.gridMajorLineStrokeWidth = value;
		for (int i = 0; i < gridMajorElements.size(); i++) {
			gridMajorElements.get(i).setStrokeWidth(value);
		}
	}

	public void setGridMajorTick(int gridMajorTick) {
		this.gridMajorTick = gridMajorTick;
		rebuildDiagram();
	}

	public void setGridMinorLineStrokeWidth(double value) {
		this.gridMinorLineStrokeWidth = value;
		for (int i = 0; i < gridMinorElements.size(); i++) {
			gridMinorElements.get(i).setStrokeWidth(value);
		}
	}

	public void setGridMinorTick(int gridMinorTick) {
		this.gridMinorTick = gridMinorTick;
		rebuildDiagram();
	}

	public void setLabelOffset(double value) {
		this.labelOffset = value;
		rebuildDiagram();
	}

	private void setLine(Point2D p1, Point2D p2, Line l) {
		l.setStartX(p1.getX() * root.getWidth());
		l.setStartY(p1.getY() * root.getHeight());
		l.setEndX(p2.getX() * root.getWidth());
		l.setEndY(p2.getY() * root.getHeight());
	}

	public void setPiperValues(ObservableList<PiperValue> piperValues) {
		this.piperValues = piperValues;
		rebuildDiagram();
		this.piperValues.addListener(new InvalidationListener() {
			@Override
			public void invalidated(Observable arg0) {
				rebuildDiagram();
			}
		});
	}

	public void setShowArrows(Boolean value) {
		this.showArrows = value;
		for (int i = 0; i < arrowElementList.size(); i++) {
			arrowElementList.get(i).setVisible(value);
		}
	}

	public void setShowAxisLables(Boolean showAxisLables) {
		if (showAxisLables) {
			labelMagnesium.setVisible(true);
			labelSodiumPotassium.setVisible(true);
			labelCalcium.setVisible(true);
			labelCarbonateBicarbonate.setVisible(true);
			labelChloride.setVisible(true);
			labelSulfate.setVisible(true);
			labelSulfateCloride.setVisible(true);
			labelCalciumMagnesium.setVisible(true);
		} else {
			labelMagnesium.setVisible(false);
			labelSodiumPotassium.setVisible(false);
			labelCalcium.setVisible(false);
			labelCarbonateBicarbonate.setVisible(false);
			labelChloride.setVisible(false);
			labelSulfate.setVisible(false);
			labelSulfateCloride.setVisible(false);
			labelCalciumMagnesium.setVisible(false);
		}
		this.showAxisLables = showAxisLables;
	}

	public void setShowCroshair(Boolean showCroshair) {
		this.showCroshair = showCroshair;
	}

	public void setShowDataLabels(boolean showDataLabels) {
		this.showDataLabels = showDataLabels;
	}

	public void setShowDiagramBorderLine(boolean showDiagramBorderLine) {
		this.showDiagramBorderLine = showDiagramBorderLine;
		for (int i = 0; i < diagramBorderLine.size(); i++) {
			diagramBorderLine.get(i).setVisible(showDiagramBorderLine);
		}
	}

	public void setShowGridCornerLabels(Boolean showGridCornerLabels) {
		for (int i = 0; i < gridCornerLabels.size(); i++) {
			gridCornerLabels.get(i).setVisible(showGridCornerLabels);
		}
		this.showGridCornerLabels = showGridCornerLabels;
	}

	public void setShowGridMajorLines(Boolean value) {
		for (int i = 0; i < gridMajorElements.size(); i++) {
			gridMajorElements.get(i).setVisible(value);
		}
		this.showGridMajorLines = value;
	}

	public void setShowGridMinorLines(Boolean showGridMinorLines) {
		for (int i = 0; i < gridMinorElements.size(); i++) {
			gridMinorElements.get(i).setVisible(showGridMinorLines);
		}
		this.showGridMinorLines = showGridMinorLines;
	}

	private void setValueLabel(Point2D center, Rectangle r, Text t, double value) {

		double x = (center.getX() * root.getWidth()) - r.getWidth() / 2;
		double y = (center.getY() * root.getHeight()) - r.getHeight() / 2;

		r.setX(x);
		r.setY(y);

		x = (center.getX() * root.getWidth()) - t.getLayoutBounds().getWidth() / 2;
		y = (center.getY() * root.getHeight()) - t.getLayoutBounds().getHeight() / 2;

		t.setX(x);
		t.setY(y);

		DecimalFormat df = new DecimalFormat("0.0");
		t.setText(df.format(value * 100));
	}

	private void shapeAddBubble(final Shape shape1, final Shape shape2, final Shape shape3, final BubbleInformation b1, final BubbleInformation b2, final BubbleInformation b3) {

		shape1.setOnMouseEntered(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				if (showDataLabels) {
					shapeShowBubble(b1, shape1);
					shapeShowBubble(b2, shape2);
					shapeShowBubble(b3, shape3);
				}
			}
		});

		shape1.setOnMouseExited(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				b1.setVisible(false);
				b2.setVisible(false);
				b3.setVisible(false);
			}
		});

		shape2.setOnMouseEntered(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				if (showDataLabels) {
					shapeShowBubble(b1, shape1);
					shapeShowBubble(b2, shape2);
					shapeShowBubble(b3, shape3);
				}
			}
		});

		shape2.setOnMouseExited(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				b1.setVisible(false);
				b2.setVisible(false);
				b3.setVisible(false);
			}
		});

		shape3.setOnMouseEntered(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				if (showDataLabels) {
					shapeShowBubble(b1, shape1);
					shapeShowBubble(b2, shape2);
					shapeShowBubble(b3, shape3);
				}
			}
		});

		shape3.setOnMouseExited(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				b1.setVisible(false);
				b2.setVisible(false);
				b3.setVisible(false);
			}
		});

	}

	private Circle shapeCloneCircle(Circle source) {
		Circle target = new Circle();
		target.setRadius(source.getRadius());
		target.setCenterX(source.getCenterX());
		target.setCenterY(source.getCenterY());
		target.setFill(source.getFill());
		target.setStrokeWidth(source.getStrokeWidth());
		target.setOpacity(source.getOpacity());
		return target;
	}

	private void shapeShowBubble(BubbleInformation b, Shape s) {
		b.setX(s.getTransforms().get(0).getTx());
		b.setY(s.getTransforms().get(0).getTy() - s.getLayoutBounds().getHeight() / 2 - 1);

		if (b.getPosition() == BubbleInformation.RECTANGLE_DOWN_LEFT) {
			b.setX(s.getTransforms().get(0).getTx());
			b.setY(s.getTransforms().get(0).getTy() + s.getLayoutBounds().getHeight() / 2 + 1);
			b.setVisible(true, BubbleInformation.RECTANGLE_DOWN_LEFT);
		} else if (b.getPosition() == BubbleInformation.RECTANGLE_DOWN_RIGHT) {
			b.setX(s.getTransforms().get(0).getTx());
			b.setY(s.getTransforms().get(0).getTy() + s.getLayoutBounds().getHeight() / 2 + 1);
			b.setVisible(true, BubbleInformation.RECTANGLE_DOWN_RIGHT);
		} else
			b.setVisible(true);
	}

}