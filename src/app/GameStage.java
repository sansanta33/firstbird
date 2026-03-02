package app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.BirdModel;
import controller.GameController;

public class GameStage {

    private static Stage stage; // 保证只开一个

    public static void show(BirdModel bird) {
        try {
            if (stage != null && stage.isShowing()) {
                stage.toFront();
                return;
            }

            FXMLLoader loader = new FXMLLoader(GameStage.class.getResource("/game.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);

            GameController controller = loader.getController();
            controller.setBird(bird);

            stage = new Stage();
            stage.setTitle("小鸟状态");
            stage.setScene(scene);
            stage.initStyle(StageStyle.DECORATED);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
