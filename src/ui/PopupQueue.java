package ui;

import achievement.AchievementPopup;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.util.Duration;

import java.util.LinkedList;
import java.util.Queue;

public class PopupQueue {

    private static final Queue<Runnable> queue = new LinkedList<>();
    private static boolean showing = false;

    public static void showPopup(String title, String desc) {
        queue.add(() -> AchievementPopup.show(title, desc));
        tryShowNext();
    }

    private static void tryShowNext() {
        if (showing) return;
        if (queue.isEmpty()) return;

        showing = true;
        Runnable popup = queue.poll();

        Platform.runLater(() -> {
            popup.run();

            // 等弹窗动画播完再放下一个
            PauseTransition delay = new PauseTransition(Duration.seconds(3.5));
            delay.setOnFinished(e -> {
                showing = false;
                tryShowNext();
            });
            delay.play();
        });
    }
}
