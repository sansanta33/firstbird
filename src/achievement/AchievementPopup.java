package achievement;

import javafx.stage.Screen;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.*;
import javafx.util.Duration;
import javafx.application.Platform;

public class AchievementPopup {

    public static void show(String title, String description) {
        Platform.runLater(() -> {
            Stage popupStage = new Stage(StageStyle.TRANSPARENT);
            popupStage.initModality(Modality.NONE); // 不阻塞主窗口
            popupStage.setAlwaysOnTop(true);

            // 主容器
            VBox root = new VBox(8);
            root.setAlignment(Pos.CENTER_LEFT);
            root.setPadding(new javafx.geometry.Insets(15));
            root.setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 240, 0.95),
                    new CornerRadii(10), null)));
            root.setEffect(new DropShadow(10, Color.GRAY));

            // 标题
            Text titleText = new Text(title);
            titleText.setFont(Font.font("Arial", 18));
            titleText.setFill(Color.DARKBLUE);
            titleText.setEffect(new DropShadow(2, Color.LIGHTBLUE));
            titleText.setWrappingWidth(260);

            // 描述
            Text descText = new Text(description);
            descText.setFont(Font.font("Arial", 14));
            descText.setFill(Color.DARKGREEN);
            descText.setWrappingWidth(260);

            root.getChildren().addAll(titleText, descText);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            popupStage.setScene(scene);

            // 出现位置：屏幕右下角
            Rectangle2D screen = Screen.getPrimary().getVisualBounds();
            popupStage.setX(screen.getWidth() - 300 - 20);
            popupStage.setY(screen.getHeight() - 100 - 20);

            popupStage.show();

            // 动画：淡入
            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            // 停留时间
            PauseTransition stay = new PauseTransition(Duration.seconds(2));

            // 淡出动画
            FadeTransition fadeOut = new FadeTransition(Duration.millis(800), root);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);

            SequentialTransition seq = new SequentialTransition(fadeIn, stay, fadeOut);
            seq.setOnFinished(e -> popupStage.close());
            seq.play();
        });
    }
}
