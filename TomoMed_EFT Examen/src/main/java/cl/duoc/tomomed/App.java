package cl.duoc.tomomed;

import cl.duoc.tomomed.dao.MuestraDAOImp;
import cl.duoc.tomomed.servicio.MuestraRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Contexto.iniciar(new MuestraRepository(new MuestraDAOImp()));
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 620);
        stage.setTitle("Tomo Med — Muestras clínicas");
        stage.setScene(scene);
        stage.show();
    }
}
