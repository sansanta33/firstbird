package model;

public class SaveData {

    public String birdName;
    public String birdType;

    public int mood;
    public int hunger;
    public int energy;

    public long timestamp; // 存档时间

    public SaveData(BirdModel bird) {
        this.birdName = bird.getName();
        this.birdType = bird.getType();
        this.mood = bird.getMood();
        this.hunger = bird.getHunger();
        this.energy = bird.getEnergy();
        this.timestamp = System.currentTimeMillis();
    }
}
