package manager;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.util.Duration;
import model.BirdModel;
import ui.PopupQueue;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RandomEventManager {

    private static final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r);
                t.setDaemon(true);
                return t;
            });

    private static final Random random = new Random();

    // 启动随机事件系统
    public static void start(BirdModel bird, Runnable hideBird, Runnable showBird) {

        scheduler.scheduleAtFixedRate(() -> {

            // 30%概率
            if (random.nextDouble() > 0.3) return;

            Platform.runLater(() -> {

                // 记录事件次数
                bird.addRandomEventCount();

                hideBird.run();
                PopupQueue.showPopup(
                        "小鸟不见了",
                        "小鸟发生了一些事情，可能一会儿回来……"
                );

                PauseTransition back = new PauseTransition(Duration.minutes(1));
                back.setOnFinished(e -> {

                    showBird.run();

                    String event;
                    int moodChange;
                    int energyChange;

                    switch (random.nextInt(3)) {
                        case 0 -> {
                            event = "小鸟出去散步了，亲近了大自然。";
                            moodChange = +10;
                            energyChange = -5;
                        }
                        case 1 -> {
                            event = "小鸟在窝里打了个盹……";
                            moodChange = +5;
                            energyChange = +15;
                        }
                        default -> {
                            event = "小鸟在外游玩被吓了一跳！";
                            moodChange = -10;
                            energyChange = -10;
                        }
                    }

                    bird.setMood(clamp(bird.getMood() + moodChange));
                    bird.setEnergy(clamp(bird.getEnergy() + energyChange));

                    PopupQueue.showPopup(
                            "小鸟回来了",
                            event + "\n属性发生变化，建议查看"
                    );
                });

                back.play();
            });

        }, 10, 10, TimeUnit.MINUTES);
    }
    public static void shutdown() {
        scheduler.shutdownNow();
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }
}