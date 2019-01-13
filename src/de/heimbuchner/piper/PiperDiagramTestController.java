package de.heimbuchner.piper;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;

public class PiperDiagramTestController implements Initializable {

	// @formatter:off
	
	@FXML AnchorPane piperAnchorPane;
	@FXML TextField labelMagnesium;
	@FXML TextField labelSodiumPotassium;
	@FXML TextField labelCalcium;
	@FXML TextField labelCarbonateBicarbonate;
	@FXML TextField labelChloride;
	@FXML TextField labelSulfate;
	@FXML TextField labelSulfateCloride;
	@FXML TextField labelCalciumMagnesium;
	@FXML CheckBox showAxisLabel;
	@FXML CheckBox showCrosshair;
	@FXML CheckBox showArrows;
	@FXML Button saveSnapshot;
	@FXML Slider borderValue;
	@FXML Slider labelOffset;
	@FXML CheckBox showGridMinoarLines;
	@FXML Slider gridMinorLineWidth;
	@FXML CheckBox showGridMajorLines;
	@FXML Slider gridMajorLineWidth;
	@FXML TextField gridMajorTick;
	@FXML TextField gridMinorTick;
	@FXML CheckBox showCornerLabels;
	@FXML CheckBox showDiagramBorderLine;
	@FXML Slider diagramBorderLineWidth;
	@FXML CheckBox showDataLabels;
	@FXML TableColumn<PiperValue, Double> col_Ca;
	@FXML TableColumn<PiperValue, Double> col_Mg;
	@FXML TableColumn<PiperValue, Double> col_NaK;
	@FXML TableColumn<PiperValue, Double> col_HCO3;
	@FXML TableColumn<PiperValue, Double> col_SO4;
	@FXML TableColumn<PiperValue, Double> col_Cl;
	@FXML TableColumn<PiperValue, String> col_text;
	@FXML TableView<PiperValue> dataTable;
	
	@FXML TextField field_Ca;
	@FXML TextField field_Mg;
	@FXML TextField field_NaK;
	@FXML TextField field_HCO3;
	@FXML TextField field_SO4;
	@FXML TextField field_Cl;
	@FXML TextField field_text;
	
	@FXML Button newRow;
	@FXML Button randomData;
	@FXML Button newRandomData;
	@FXML ColorPicker dataColorPicker;
	
	@FXML StackPane sep_DiagramBorder;
	@FXML StackPane sep_Crosshair;
	@FXML StackPane sep_Data;
	@FXML StackPane sep_Grid;
	@FXML StackPane sep_Snapshot;
	
	// @formatter:on

	private boolean ignoreTextFieldChange = false;
	private ObservableList<PiperValue> piperValueList = FXCollections.observableArrayList();

	private void generateRandomValues(Shape s, String text) {

		double rn1 = Math.round(Math.random() * 100d) / 100d;
		double rn2 = Math.round(Math.random() * 100d) / 100d;

		double v1 = Math.round(Math.random() * 100d) / 100d;
		double v2 = (1 - v1) * rn1;
		double v3 = (1 - v1) * (1 - rn1);

		double v4 = Math.round(Math.random() * 100d) / 100d;
		double v5 = (1 - v4) * rn2;
		double v6 = (1 - v4) * (1 - rn2);

		PiperValue piper = new PiperValue(v1, v2, v3, v4, v5, v6, s, text);
		piperValueList.add(piper);
	}

	private boolean checkFields(PiperValue selectedRow) {
		try {
			Double ca = Double.parseDouble(field_Ca.getText());
			Double mg = Double.parseDouble(field_Mg.getText());
			Double nak = Double.parseDouble(field_NaK.getText());

			if (ca + mg + nak != 1)
				throw new NumberFormatException();

			field_Ca.setStyle("");
			field_Mg.setStyle("");
			field_NaK.setStyle("");

			selectedRow.setCa(ca);
			selectedRow.setMg(mg);
			selectedRow.setNak(nak);

		} catch (Exception e) {
			field_Ca.setStyle("-fx-background-color:red;-fx-text-fill:white;");
			field_Mg.setStyle("-fx-background-color:red;-fx-text-fill:white;");
			field_NaK.setStyle("-fx-background-color:red;-fx-text-fill:white;");
			return false;
		}

		try {
			Double hco3 = Double.parseDouble(field_HCO3.getText());
			Double so4 = Double.parseDouble(field_SO4.getText());
			Double cl = Double.parseDouble(field_Cl.getText());

			if (hco3 + so4 + cl != 1)
				throw new NumberFormatException();

			field_HCO3.setStyle("");
			field_SO4.setStyle("");
			field_Cl.setStyle("");

			selectedRow.setHco3(hco3);
			selectedRow.setSo4(so4);
			selectedRow.setCl(cl);

		} catch (Exception e) {
			field_HCO3.setStyle("-fx-background-color:red;-fx-text-fill:white;");
			field_SO4.setStyle("-fx-background-color:red;-fx-text-fill:white;");
			field_Cl.setStyle("-fx-background-color:red;-fx-text-fill:white;");
			return false;
		}
		return true;
	}

	private void bindTextfieldToTable(TextField tf, final String valueType, final String Value, final PiperDiagram piper) {
		tf.textProperty().addListener(new ChangeListener<String>() {
			@Override
			public void changed(ObservableValue<? extends String> arg0, String arg1, String arg2) {
				PiperValue selectedRow = dataTable.getSelectionModel().getSelectedItem();

				if (selectedRow != null && !ignoreTextFieldChange) {
					checkFields(selectedRow);
					selectedRow.setText(field_text.getText());
					piper.rebuildDiagram();
				}
			}
		});
	}

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {

		final PiperDiagram piper = new PiperDiagram(piperAnchorPane);

//		sep_DiagramBorder.getChildren().add(new LabelSeparator("Diagram Broder"));
//		sep_Crosshair.getChildren().add(new LabelSeparator("Crosshair"));
//		sep_Data.getChildren().add(new LabelSeparator("Data"));
//		sep_Grid.getChildren().add(new LabelSeparator("Grid"));
//		sep_Snapshot.getChildren().add(new LabelSeparator("Snapshot"));
		
		dataColorPicker.setValue(Color.GREEN);
//		dataColorPicker.getStyleClass().add("split-button");
		
		newRow.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent arg0) {
				Circle c = new Circle(2);
				c.setFill(Color.GREEN);
				c.setOpacity(.8);
				piperValueList.add(new PiperValue(0.33, 0.33, 0.34, 0.33, 0.33, 0.34, c, "Comment"));
			}
		});
		
		newRandomData.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent arg0) {
				Circle c = new Circle(5);
				c.setFill(Color.GREEN);
				c.setOpacity(.8);
				generateRandomValues(c, "Comment");
			}
		});
		
		bindTextfieldToTable(field_Ca, "Double", "Ca", piper);
		bindTextfieldToTable(field_Mg, "Double", "Mg", piper);
		bindTextfieldToTable(field_NaK, "Double", "NaK", piper);
		bindTextfieldToTable(field_HCO3, "Double", "HCO3", piper);
		bindTextfieldToTable(field_SO4, "Double", "SO4", piper);
		bindTextfieldToTable(field_Cl, "Double", "Cl", piper);
		bindTextfieldToTable(field_text, "String", "", piper);

		showDataLabels.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowDataLabels(arg2);
			}
		});

		diagramBorderLineWidth.valueProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				piper.setDiagramBorderLineStrokeWidth(arg2.doubleValue());
			}
		});

		showDiagramBorderLine.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowDiagramBorderLine(arg2);
			}
		});

		gridMajorTick.setTooltip(new Tooltip("1 .. 100"));
		gridMajorTick.textProperty().addListener(new ChangeListener<String>() {
			@Override
			public void changed(ObservableValue<? extends String> arg0, String arg1, String arg2) {
				if (!arg2.equals("")) {
					Integer newValue = piper.getGridMajorTick();
					try {
						newValue = Integer.parseInt(arg2);
						if (newValue <= 0 || newValue > 100) {
							gridMajorTick.setStyle("-fx-background-color:red;-fx-text-fill:white;");
							return;
						}

					} catch (NumberFormatException e) {
						gridMajorTick.setStyle("-fx-background-color:red;-fx-text-fill:white;");
						return;
					}
					gridMajorTick.setStyle("");
					piper.setGridMajorTick(newValue);
				}
			}
		});

		gridMinorTick.setTooltip(new Tooltip("1 .. 100"));
		gridMinorTick.textProperty().addListener(new ChangeListener<String>() {
			@Override
			public void changed(ObservableValue<? extends String> arg0, String arg1, String arg2) {
				if (!arg2.equals("")) {
					Integer newValue = 0;
					try {
						newValue = Integer.parseInt(arg2);
						if (newValue <= 0 || newValue > 100) {
							gridMinorTick.setStyle("-fx-background-color:red;-fx-text-fill:white;");
							return;
						}
					} catch (NumberFormatException e) {
						gridMinorTick.setStyle("-fx-background-color:red;-fx-text-fill:white;");
						return;
					}
					gridMinorTick.setStyle("");
					piper.setGridMinorTick(newValue);
				}
			}
		});

		showAxisLabel.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowAxisLables(arg2);
			}
		});

		showCornerLabels.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowGridCornerLabels(arg2);
			}
		});

		showGridMajorLines.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowGridMajorLines(arg2);
			}
		});

		showCrosshair.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowCroshair(arg2);
			}
		});

		showArrows.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowArrows(arg2);
			}
		});

		showGridMinoarLines.selectedProperty().addListener(new ChangeListener<Boolean>() {
			@Override
			public void changed(ObservableValue<? extends Boolean> arg0, Boolean arg1, Boolean arg2) {
				piper.setShowGridMinorLines(arg2);
			}
		});

		saveSnapshot.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent arg0) {
				WritableImage image = new WritableImage((int) piperAnchorPane.getWidth(), (int) piperAnchorPane.getHeight());
				piperAnchorPane.snapshot(null, image);

				FileChooser fileChooser = new FileChooser();

				// Set extension filter
				FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("PNG files (*.png)", "*.png");
				fileChooser.getExtensionFilters().add(extFilter);

				// Show save file dialog
				File outFile = fileChooser.showSaveDialog(null);

				if (outFile != null) {
					// Write snapshot to file system as a .png image
					try {
						ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", outFile);
					} catch (IOException ex) {
						System.out.println(ex.getMessage());
					}

				}
			}
		});

		gridMinorLineWidth.valueProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				piper.setGridMinorLineStrokeWidth(arg2.doubleValue());
			}
		});

		gridMajorLineWidth.valueProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				piper.setGridMajorLineStrokeWidth(arg2.doubleValue());
			}
		});

		borderValue.valueProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				piper.setBorderWidth(arg2.doubleValue());
			}
		});

		labelOffset.valueProperty().addListener(new ChangeListener<Number>() {
			@Override
			public void changed(ObservableValue<? extends Number> arg0, Number arg1, Number arg2) {
				piper.setLabelOffset(arg2.doubleValue());
			}
		});

		labelMagnesium.textProperty().bindBidirectional(piper.labelMagnesium.textProperty());
		labelSodiumPotassium.textProperty().bindBidirectional(piper.labelSodiumPotassium.textProperty());
		labelCalcium.textProperty().bindBidirectional(piper.labelCalcium.textProperty());
		labelCarbonateBicarbonate.textProperty().bindBidirectional(piper.labelCarbonateBicarbonate.textProperty());
		labelChloride.textProperty().bindBidirectional(piper.labelChloride.textProperty());
		labelSulfate.textProperty().bindBidirectional(piper.labelSulfate.textProperty());
		labelSulfateCloride.textProperty().bindBidirectional(piper.labelSulfateCloride.textProperty());
		labelCalciumMagnesium.textProperty().bindBidirectional(piper.labelCalciumMagnesium.textProperty());

		piper.setPiperValues(piperValueList);
	
		col_Ca.setCellValueFactory(new PropertyValueFactory<PiperValue, Double>("ca"));
		col_Mg.setCellValueFactory(new PropertyValueFactory<PiperValue, Double>("mg"));
		col_NaK.setCellValueFactory(new PropertyValueFactory<PiperValue, Double>("nak"));
		col_HCO3.setCellValueFactory(new PropertyValueFactory<PiperValue, Double>("hco3"));
		col_SO4.setCellValueFactory(new PropertyValueFactory<PiperValue, Double>("so4"));
		col_Cl.setCellValueFactory(new PropertyValueFactory<PiperValue, Double>("cl"));
		col_text.setCellValueFactory(new PropertyValueFactory<PiperValue, String>("text"));
		dataTable.setItems(piperValueList);

		dataColorPicker.valueProperty().addListener(new ChangeListener<Color>() {
			@Override
			public void changed(ObservableValue<? extends Color> arg0, Color arg1, Color arg2) {
				PiperValue pv = dataTable.getSelectionModel().getSelectedItem();
				if (pv!=null) {
					pv.getShape().setFill(arg2);
					pv.setShapeColor(arg2.toString());
					piper.rebuildDiagram();
				}
			}
		});
		
		dataTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<PiperValue>() {
			@Override
			public void changed(ObservableValue<? extends PiperValue> arg0, PiperValue arg1, PiperValue arg2) {
				ignoreTextFieldChange=true;
				field_Ca.setText(arg2.getCa() + "");
				field_Mg.setText(arg2.getMg() + "");
				field_NaK.setText(arg2.getNak() + "");
				field_HCO3.setText(arg2.getHco3() + "");
				field_SO4.setText(arg2.getSo4() + "");
				field_Cl.setText(arg2.getCl() + "");
				field_text.setText(arg2.getText() + "");
				dataColorPicker.setValue(Color.web(arg2.getShape().getFill().toString()));
				dataColorPicker.fireEvent(new ActionEvent());
				ignoreTextFieldChange=false;
			}
		});

	}

}
