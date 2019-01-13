package de.heimbuchner.piper;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.shape.Shape;

public class PiperValue {

	private DoubleProperty ca = new SimpleDoubleProperty();
	private DoubleProperty mg = new SimpleDoubleProperty();
	private DoubleProperty nak = new SimpleDoubleProperty();
	private DoubleProperty hco3 = new SimpleDoubleProperty();
	private DoubleProperty so4 = new SimpleDoubleProperty();
	private DoubleProperty cl = new SimpleDoubleProperty();
	private StringProperty shapeColor = new SimpleStringProperty();
	private StringProperty text = new SimpleStringProperty();
	private Shape shape;
	
	public PiperValue(double ca, double mg, double naK, double hCO3, double sO4, double cl, Shape shape, String text) {
		super();
		this.ca.set(ca);
		this.mg.set(mg);
		this.nak.set(naK);
		this.hco3.set(hCO3);
		this.so4.set(sO4);
		this.cl.set(cl);
		this.shape = shape;
		this.text.set(text);
	}

	public DoubleProperty caProperty() {
		return ca;
	}
	
	public DoubleProperty clProperty() {
		return cl;
	}
	
	public final Double getCa() {
		return ca.get();
	}
	
	public final Double getCl() {
		return cl.get();
	}

	public final Double getHco3() {
		return hco3.get();
	}

	public final Double getMg() {
		return mg.get();
	}

	public final Double getNak() {
		return nak.get();
	}

	public Shape getShape() {
		return shape;
	}

	public final String getShapeColor(){
		return shapeColor.getValue();
	}

	public final Double getSo4() {
		return so4.get();
	}

	public final String getText() {
		return text.get();
	}

	public DoubleProperty hco3Property() {
		return hco3;
	}

	public DoubleProperty mgProperty() {
		return mg;
	}

	public DoubleProperty nakProperty() {
		return nak;
	}

	public final void setCa(double ca) {
		this.ca.set(ca);
	}

	public final void setCl(double cl) {
		this.cl.set(cl);
	}

	public final void setHco3(double hCO3) {
		hco3.set(hCO3);
	}

	public final void setMg(double mg) {
		this.mg.set(mg);
	}

	public final void setNak(double naK) {
		nak.set(naK);
	}

	public void setShape(Shape shape) {
		this.shape = shape;
	}

	public final void setShapeColor(String value){
		shapeColor.set(value);
	}

	public final void setSo4(double sO4) {
		so4.set(sO4);
	}

	public final void setText(String text) {
		this.text.set(text);
	}

	public StringProperty shapeColorProperty(){
		return shapeColor;
	}

	public DoubleProperty so4Property() {
		return so4;
	}

	public StringProperty textProperty() {
		return text;
	}

	@Override
	public String toString() {
		return "PiperValue [ca=" + ca + ", mg=" + mg + ", nak=" + nak + ", hco3=" + hco3 + ", so4=" + so4 + ", cl=" + cl + ", shapeColor=" + shapeColor + ", shape=" + shape + ", text=" + text + "]";
	}


}
