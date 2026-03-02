package controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import manager.GameManager;
import model.BirdModel;
import manager.RandomEventManager;
import ui.PopupQueue;

public class GameController {

    @FXML
    private ImageView birdImage;

    @FXML
    private Label nameLabel;

    @FXML
    private ProgressBar moodBar;

    @FXML
    private ProgressBar hungerBar;

    @FXML
    private ProgressBar energyBar;

    @FXML
    private javafx.scene.control.Button feedButton;

    @FXML
    private javafx.scene.control.Button petButton;

    @FXML
    private javafx.scene.control.Button restButton;

    private BirdModel bird;

    private boolean lowStatusAlertShown = false;

    private Timeline statusTimeline;
    @FXML
    public void initialize() {
        bird = GameManager.getBird();

        if (bird == null) {
            System.err.println("❌ GameController: BirdModel is null");
            return;
        }

        nameLabel.setText(bird.getName() + "（" + bird.getType() + "）");
        updateBars();

        // 随机事件
        RandomEventManager.start(
                bird,
                () -> birdImage.setVisible(false),
                () -> birdImage.setVisible(true)
        );

        //状态变化
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> {
                    bird.passTime();
                    updateBars();

                    //弹窗
                    if (!lowStatusAlertShown &&
                            (bird.getMood() <= 20 || bird.getHunger() <= 20 || bird.getEnergy() <= 20)) {

                        lowStatusAlertShown = true; //只弹一次
                        String message = "注意：";
                        if (bird.getMood() <= 20) message += " 心情过低;";
                        if (bird.getHunger() <= 20) message += " 饥饿过高;";
                        if (bird.getEnergy() <= 20) message += " 精力过低;";

                        PopupQueue.showPopup("小鸟状态警告", message);
                    }

                    // 安全后允许再次弹窗
                    if (lowStatusAlertShown &&
                            bird.getMood() > 25 && bird.getHunger() > 25 && bird.getEnergy() > 25) {
                        lowStatusAlertShown = false;
                    }
                })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public void setBird(BirdModel bird) {
        this.bird = bird;
        updateUI();
    }

    private void updateUI() {
        if (bird != null && nameLabel != null) {
            nameLabel.setText(bird.getName() + "（" + bird.getType() + "）");
            updateBars();
        }
    }

    private void updateBars() {
        moodBar.setProgress(bird.getMood() / 100.0);
        hungerBar.setProgress(bird.getHunger() / 100.0);
        energyBar.setProgress(bird.getEnergy() / 100.0);

        if (bird.isResting()) {
            nameLabel.setText(bird.getName() + "（休息中）");
        } else {
            nameLabel.setText(bird.getName() + "（" + bird.getType() + "）");
        }
    }

    @FXML
    public void onFeed() {
        if (!bird.isResting()) {
            bird.feed();
            updateBars();
        }
    }

    @FXML
    public void onPet() {
        if (!bird.isResting()) {
            bird.pet();
            updateBars();
        }
    }

    @FXML
    public void onBack(javafx.event.ActionEvent event) {
        if(statusTimeline != null){
            statusTimeline.stop();
        }
        GameManager.stopCareTimeline();
        RandomEventManager.shutdown();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    public void onRest() {
        if (bird.isResting()) return;

        bird.startRest(5); // 5分钟休息
        updateBars();

        feedButton.setDisable(true);
        petButton.setDisable(true);
        restButton.setDisable(true);

        // 弹窗提示休息开始
        PopupQueue.showPopup(
                "小鸟休息中",
                "小鸟正在休息，5分钟内不能互动。"
        );

        // 检查休息结束
        Timeline restTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    updateBars();
                    if (!bird.isResting()) {
                        feedButton.setDisable(false);
                        petButton.setDisable(false);
                        restButton.setDisable(false);

                        // 只弹一次休息结束提示
                        PopupQueue.showPopup(
                                "小鸟休息结束",
                                "小鸟休息完毕，精力有所恢复！"
                        );

                        ((Timeline)e.getSource()).stop();
                    }
                })
        );
        restTimeline.setCycleCount(Timeline.INDEFINITE);
        restTimeline.play();
    }
}
