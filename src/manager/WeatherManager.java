package manager;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import model.BirdModel;
import achievement.AchievementPopup;

import java.util.Random;

public class WeatherManager {

    private static String currentWeather = "晴天";
    private static final Random random = new Random();
    private static Timeline weatherTimeline;

    // 启动天气自动切换（每10分钟）
    public static void startWeatherCycle(BirdModel bird) {
        changeWeather(bird); // 启动时立刻切换一次，显示初始天气

        weatherTimeline = new Timeline(new KeyFrame(Duration.minutes(10), e -> {
            changeWeather(bird);
        }));
        weatherTimeline.setCycleCount(Timeline.INDEFINITE);
        weatherTimeline.play();
    }

    private static void changeWeather(BirdModel bird) {
        // 随机选择天气
        String[] weathers = {"晴天", "雨天", "阴天"};
        currentWeather = weathers[random.nextInt(weathers.length)];

        // 属性变化
        switch (currentWeather) {
            case "晴天":
                bird.setMood(Math.min(100, bird.getMood() + 5));
                break;
            case "雨天":
                bird.setMood(Math.max(0, bird.getMood() - 5));
                break;
            case "阴天":
                // 不影响心情
                break;
        }

        // 弹窗提醒
        AchievementPopup.show("天气变化", "现在的天气是 " + currentWeather);
    }

    // 获取当前天气
    public static String getWeather() {
        return currentWeather;
    }

    // 心情/饥饿倍率
    public static double getMoodMultiplier() {
        if ("晴天".equals(currentWeather)) return 0.8; // 心情下降慢
        if ("雨天".equals(currentWeather)) return 1.2; // 心情下降快
        return 1.0;
    }

    public static double getHungerMultiplier() {
        if ("晴天".equals(currentWeather)) return 1.0;
        if ("雨天".equals(currentWeather)) return 1.1;
        return 1.0;
    }
}
