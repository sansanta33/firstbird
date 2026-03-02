package achievement;

import javafx.fxml.FXML;
import model.BirdModel;
import java.util.ArrayList;
import java.util.List;


public class AchievementManager {

    private static boolean[] lastAchievementState = null;

    private static final List<Achievement> achievements = new ArrayList<>();

    static {
        achievements.add(new Achievement(
                "ADOPT", "新的伙伴", "领养一只小鸟"
        ));
        achievements.add(new Achievement(
                "CARE_1", "初次照料", "饲养小鸟 1 分钟"
        ));
        achievements.add(new Achievement(
                "CARE_10", "渐入佳境", "饲养小鸟 10 分钟"
        ));
        achievements.add(new Achievement(
                "CARE_100", "老朋友", "饲养小鸟 100 分钟"
        ));
        achievements.add(new Achievement(
                "RANDOM_3", "惊喜不断", "触发 3 次随机事件"
        ));
    }

    public static List<Achievement> getAchievements() {
        return achievements;
    }

    public static void check(BirdModel bird) {
        if (bird == null) return;

        if(!bird.isAchievementCheckEnabled()) return;

        //更新成就状态
        bird.checkAchievements();
        boolean[] current = bird.getAchievements();

        //对比前后状态
        for (int i = 0; i < current.length; i++) {
            if (!lastAchievementState[i] && current[i]) {
                System.out.println("成就完成：" + achievements.get(i).getName());
                // 弹窗提示
                final int idx = i;
                javafx.application.Platform.runLater(() ->
                        AchievementPopup.show(
                                achievements.get(idx).getName(),
                                achievements.get(idx).getDescription()
                        )
                );
            }
        }
        // 保存当前状态，防止重复触发
        lastAchievementState = current.clone();
    }

    public static void initLastState(BirdModel bird) {
        if (bird == null) return;
        lastAchievementState = bird.getAchievements().clone();
    }
}