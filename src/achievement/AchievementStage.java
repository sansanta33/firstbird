package achievement;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.BirdModel;

public class AchievementStage {

    public static void show(BirdModel bird) {

        Stage stage = new Stage();

        // 顶部时间
        Label timeLabel = new Label();
        timeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Timeline timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    //原成就检查位置AchievementManager.check(bird);
                    timeLabel.setText("已饲养时间："
                            + formatTime(bird.getTotalCareTimeMillis()));
                })
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        VBox list = new VBox(10);
        boolean[] status = bird.getAchievements();
        int i = 0;
        for (Achievement a : AchievementManager.getAchievements()) {
            boolean unlocked = (i < status.length) && status[i];
            Label row = new Label(
                    a.getName() + " —— " +
                            a.getDescription() + " [" +
                            (unlocked ? "✔" : "未完成") + "]"
            );
            list.getChildren().add(row);
            i++;
        }

        VBox root = new VBox(15, timeLabel, list);
        root.setPadding(new javafx.geometry.Insets(20));

        stage.setScene(new Scene(root, 400, 300));
        stage.setTitle("成就");
        stage.show();

        stage.setOnCloseRequest(e -> {
            timer.stop();
            bird.stopCareTimer();
        });
    }

    private static String formatTime(long millis) {
        long s = millis / 1000;
        long m = s / 60;
        long h = m / 60;
        return String.format("%02d:%02d:%02d", h, m % 60, s % 60);
    }
}
