package controller;

import achievement.AchievementManager;
import app.DeskTopPet;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import manager.GameManager;
import model.BirdModel;

public class AdoptController {

    @FXML
    private Label selectedLabel;

    @FXML
    private TextField nameField;

    //当前选择的小鸟类型
    private String selectedBird = null;

    //选择小鸟
    @FXML
    public void ChooseYellowCockatiel() {
        selectBird("黄化玄凤");
    }

    @FXML
    public void ChooseGreyCockatiel() {
        selectBird("原始灰玄凤");
    }

    @FXML
    public void ChooseGreenLovebird() {
        selectBird("金头绿闪牡丹");
    }

    @FXML
    public void ChoosePurpleLovebird() {
        selectBird("紫闪派牡丹");
    }

    //选择小鸟
    private void selectBird(String type) {
        selectedBird = type;
        selectedLabel.setText("已选：" + selectedBird);
    }

    //确认领养
    @FXML
    public void onAdopt() {
        if (selectedBird == null) {
            return;
        }

        String name = nameField.getText();
        if (name == null || name.isBlank()) {
            name = "小鸟"; //默认名字
        }

        BirdModel bird = new BirdModel(name, selectedBird);
        //领养成就
        AchievementManager.check(bird);
        //GameManager
        GameManager.setBird(bird);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认领养");
        alert.setHeaderText(null);
        alert.setContentText(
                "你确定选择了 " + selectedBird + "\n并命名为 " + name + " 吗？"
        );

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                //关闭当前窗口
                Stage stage = (Stage) selectedLabel.getScene().getWindow();
                stage.close();
                //弹出桌面小鸟
                Platform.runLater(() -> DeskTopPet.showBirdStage(bird));
            }
        });
    }

    //返回首页
    @FXML
    public void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/start.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) selectedLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.show();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
