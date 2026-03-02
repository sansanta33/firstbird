package controller;

import achievement.AchievementManager;
import app.DeskTopPet;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import manager.SaveManager;
import model.BirdModel;
import achievement.AchievementStage;
import manager.GameManager;

public class StartController {

    @FXML
    public void onNewGame() {
        try {
            Stage stage = getStage();
            Parent root = FXMLLoader.load(
                    getClass().getResource("/adopt.fxml")
            );
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onLoadGame() {
        BirdModel bird = SaveManager.load();

        if (bird == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("加载失败");
            alert.setHeaderText(null);
            alert.setContentText("没有可用的存档，或存档已损坏。");
            alert.show();
            return;
        }
        //关闭开始界面
        Stage stage = getStage();
        stage.close();

        //弹出桌面小鸟
        Platform.runLater(() -> DeskTopPet.showBirdStage(bird));
    }

    @FXML
    public void onAchievements() {
        BirdModel bird = SaveManager.load();
        if(bird == null){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("加载失败");
            alert.setHeaderText(null);
            alert.setContentText("没有可用的存档，或存档已损坏。");
            alert.show();
            return;
        }
        if (bird != null) {
            AchievementStage.show(bird);
        }
    }

    private Stage getStage() {
        return (Stage) javafx.stage.Window.getWindows()
                .stream()
                .filter(w -> w.isShowing())
                .findFirst()
                .get();
    }
}
