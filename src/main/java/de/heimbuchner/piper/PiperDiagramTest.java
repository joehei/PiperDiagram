package de.heimbuchner.piper;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class PiperDiagramTest extends Application {
	
	@Override
	public void start(Stage primaryStage) throws IOException {
		primaryStage.setTitle("Piper Diagram");
		AnchorPane root = FXMLLoader.load(getClass().getResource("PiperDiagramTest.fxml"));
		Scene scene = new Scene(root); 
		primaryStage.setScene(scene);
		primaryStage.show();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
