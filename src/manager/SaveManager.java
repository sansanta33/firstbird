package manager;

import model.BirdModel;

import java.io.*;

public class SaveManager {

    private static final String SAVE_FILE = "bird.save";

    //存档
    public static void save(BirdModel bird) {
        if (bird == null) return;

        try (PrintWriter out = new PrintWriter(new FileWriter(SAVE_FILE))) {

            // 存档内容
            out.println(bird.getName());
            out.println(bird.getType());
            out.println(bird.getMood());
            out.println(bird.getHunger());
            out.println(bird.getEnergy());
            out.println(bird.getTotalCareTimeMillis());
            out.println(bird.getRandomEventCount());

            boolean[] ach = bird.getAchievements();
            for (boolean b : ach) {
                out.println(b);
            }

            System.out.println("✔ 存档成功");

        } catch (IOException e) {
            System.out.println("✘ 存档失败");
            e.printStackTrace();
        }
    }

    //读取存档（含损坏检测）
    public static BirdModel load() {
        File file = new File(SAVE_FILE);

        if (!file.exists()) {
            System.out.println("⚠ 没有存档文件");
            return null;
        }

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {

            String name = in.readLine();
            String type = in.readLine();
            int mood = Integer.parseInt(in.readLine());
            int hunger = Integer.parseInt(in.readLine());
            int energy = Integer.parseInt(in.readLine());

            long totalCareTimeMillis = Long.parseLong(in.readLine());
            int randomEventCount = Integer.parseInt(in.readLine());

            boolean[] achievements = new boolean[5];
            for (int i = 0; i < achievements.length; i++) {
                achievements[i] = Boolean.parseBoolean(in.readLine());
            }

            BirdModel bird = new BirdModel(name, type);
            bird.setMood(mood);
            bird.setHunger(hunger);
            bird.setEnergy(energy);

            bird.setTotalCareTimeMillis(totalCareTimeMillis);
            bird.setRandomEventCount(randomEventCount);
            bird.setAchievements(achievements);

            bird.checkAchievements();
            System.out.println("✔ 读档成功");
            return bird;
        }
        catch (Exception e) {
            // 读取失败
            System.out.println("✘ 存档损坏，无法读取");
            return null;
        }
    }
    //是否存在存档
    public static boolean hasSave() {
        return new File(SAVE_FILE).exists();
    }
}
