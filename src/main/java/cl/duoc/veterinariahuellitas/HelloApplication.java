package cl.duoc.veterinariahuellitas;

import cl.duoc.veterinariahuellitas.conexion.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException, SQLException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("huellitas.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 800);
        stage.setTitle("Veterinaria Huellitas");
        stage.setScene(scene);
        stage.show();
        ConexionBD.getConexion();
    }
}
