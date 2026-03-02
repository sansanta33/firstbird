package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import manager.GameManager;
import manager.SaveManager;
import manager.WeatherManager;  // ⚡ 引入新类
import model.BirdModel;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        //加载存档
        BirdModel saved = SaveManager.load();
        if (saved != null) {
            GameManager.setBird(saved);
            System.out.println("✔ 启动时加载存档：" + saved.getName());
        }

        // 加载start.fxml 界面
        Parent root = FXMLLoader.load(getClass().getResource("/start.fxml"));
        stage.setTitle("Parrot Simulator");
        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
