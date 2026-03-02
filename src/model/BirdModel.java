package model;

public class BirdModel {

    private String name;
    private String type;

    // 属性（0~100）
    private int mood;
    private int hunger;
    private int energy;

    public BirdModel(String name, String type) {
        this.name = name;
        this.type = type;

        // 初始状态
        this.mood = 80;
        this.hunger = 80;
        this.energy = 80;
    }

    // Getter
    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getMood() {
        return mood;
    }

    public int getHunger() {
        return hunger;
    }

    public int getEnergy() {
        return energy;
    }

    //setter

    public void setMood(int mood) {
        this.mood = mood;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    // 饲养时间相关
    private boolean achievementCheckEnabled = false;// 成就触发开关（默认不触发）
    private boolean achievementCheckInitialized = false;
    private long totalCareTimeMillis = 0; // 累计饲养时间
    private long lastCareStartTime = 0;   // 最近一次开始计时的时间点
    private int randomEventCount = 0;//随机事件
    // 开始计时
    public void startCareTimer() {
        lastCareStartTime = System.currentTimeMillis();
    }

    // 停止计时
    public void stopCareTimer() {
        if (lastCareStartTime != 0) {
            long now = System.currentTimeMillis();
            totalCareTimeMillis += (now - lastCareStartTime);
            lastCareStartTime = 0;
        }
    }

    //setters
    public void setTotalCareTimeMillis(long time) {
        this.totalCareTimeMillis = time;
    }

    public void setRandomEventCount(int count) {
        this.randomEventCount = count;
    }

    //开启成就触发
    public void enableAchievementCheck() {
        // 初始化 lastAchievementState
        if (!achievementCheckInitialized) {
            achievementCheckInitialized = true;
            achievement.AchievementManager.initLastState(this);
        }
        achievementCheckEnabled = true;
    }

    // 读取当前计时
    public long getTotalCareTimeMillis() {
        if (lastCareStartTime == 0) {
            return totalCareTimeMillis;
        }
        return totalCareTimeMillis + (System.currentTimeMillis() - lastCareStartTime);
    }
    //随机事件判定
    public void addRandomEventCount() {
        randomEventCount++;
    }
    public int getRandomEventCount() {
        return randomEventCount;
    }

    public boolean isAchievementCheckEnabled() {
        return achievementCheckEnabled;
    }

    public void feed() {
        hunger = Math.min(100, hunger + 20);
        mood = Math.min(100, mood + 5);
    }

    public void pet() {
        mood = Math.min(100, mood + 10);
    }

    // 成就
    private boolean[] achievements = new boolean[5];

    public boolean[] getAchievements() {
        return achievements;
    }

    public void setAchievements(boolean[] achievements) {
        if (achievements != null && achievements.length == this.achievements.length) {
            this.achievements = achievements;
        }
    }
    //成就判断
    public void checkAchievements() {
        achievements[0] = true;

        long minutes = getTotalCareTimeMillis() / 1000 / 60;

        if (minutes >= 1) {
            achievements[1] = true;
        }

        if (minutes >= 10) {
            achievements[2] = true;
        }

        if (minutes >= 100) {
            achievements[3] = true;
        }

        if (randomEventCount >= 3) {
            achievements[4] = true;
        }
    }

    //休息方法
    private boolean isResting = false;
    private long restEndTime = 0;
    // getter
    public boolean isResting() {
        return isResting;
    }
    // 开始休息
    public void startRest(int minutes) {
        if (isResting) return;
        isResting = true;
        restEndTime = System.currentTimeMillis() + minutes * 60_000L;
    }
    // 停止休息
    public void stopRest() {
        isResting = false;
        restEndTime = 0;
    }

    public void passTime() {
        double moodMul = manager.WeatherManager.getMoodMultiplier();
        double hungerMul = manager.WeatherManager.getHungerMultiplier();

        if (!isResting) {
            hunger = Math.max(0, hunger - (int)(2 * hungerMul));
            energy = Math.max(0, energy - 1);

            if (hunger < 30) {
                mood = Math.max(0, mood - (int)(2 * moodMul));
            }
        } else {
            // 休息中，心情和饥饿不下降，精力缓慢恢复
            energy = Math.min(100, energy + 1);
            if (System.currentTimeMillis() >= restEndTime) {
                stopRest();
            }
        }

        if (achievementCheckEnabled) {
            achievement.AchievementManager.check(this);
        }
    }
}
