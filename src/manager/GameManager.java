package manager;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import model.BirdModel;

public class GameManager {

    private static BirdModel bird;
    private static Timeline careTimeline;
    // 设置当前小鸟（启动/读档时用）
    public static void setBird(BirdModel b) {
        bird = b;
        startCareTimeline();
    }

    // 获取当前小鸟
    public static BirdModel getBird() {
        return bird;
    }

    private static void startCareTimeline() {
        if (careTimeline != null) return; // 防止重复启动

        careTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> {
                    if (bird != null) {
                        bird.passTime();
                    }
                })
        );
        careTimeline.setCycleCount(Timeline.INDEFINITE);
        careTimeline.play();
    }

    // 程序退出时调用
    public static void stopCareTimeline() {
        if (careTimeline != null) {
            careTimeline.stop();
        }
    }
}
