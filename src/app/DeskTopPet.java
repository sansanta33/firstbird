package app;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.util.Random;
import app.GameStage;

import manager.GameManager;
import manager.RandomEventManager;
import manager.SaveManager;
import manager.WeatherManager;
import model.BirdModel;

public class DeskTopPet {

    private static Timeline achievementCheckTimeline;

    private static final Random random = new Random();

    //站立时选择图片方法
    private static Image getStandImage(BirdModel birdModel) {
        if (birdModel == null) return new Image(DeskTopPet.class.getResourceAsStream("/assets/bird.png"));

        return switch (birdModel.getType()) {
            case "黄化玄凤" -> new Image(DeskTopPet.class.getResourceAsStream("/assets/cockatiel_yellow.png"));
            case "原始灰玄凤" -> new Image(DeskTopPet.class.getResourceAsStream("/assets/cockatiel_grey.png"));
            case "金头绿闪牡丹" -> new Image(DeskTopPet.class.getResourceAsStream("/assets/lovebird_green.png"));
            case "紫闪派牡丹" -> new Image(DeskTopPet.class.getResourceAsStream("/assets/lovebird_purple.png"));
            default -> new Image(DeskTopPet.class.getResourceAsStream("/assets/bird.png"));
        };
    }

    //行走时选择图片方法
    private static Image[] getWalkImages(BirdModel bird) {
        if (bird == null) {
            return new Image[]{
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/cockatiel_yellow_walk1.png")),
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/cockatiel_yellow_walk2.png"))
            };
        }

        return switch (bird.getType()) {
            case "黄化玄凤" -> new Image[]{
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/cockatiel_yellow_walk1.png")),
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/cockatiel_yellow_walk2.png"))
            };
            case "原始灰玄凤" -> new Image[]{
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/cockatiel_grey_walk1.png")),
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/cockatiel_grey_walk2.png"))
            };
            case "金头绿闪牡丹" -> new Image[]{
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/lovebird_green_walk1.png")),
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/lovebird_green_walk2.png"))
            };
            case "紫闪派牡丹" -> new Image[]{
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/lovebird_purple_walk1.png")),
                    new Image(DeskTopPet.class.getResourceAsStream
                            ("/assets/lovebird_purple_walk2.png"))
            };
            default -> new Image[]{
                    new Image(DeskTopPet.class.getResourceAsStream("/assets/cockatiel_yellow_walk1.png")),
                    new Image(DeskTopPet.class.getResourceAsStream("/assets/cockatiel_yellow_walk2.png"))
            };
        };
    }

    public static void showBirdStage(BirdModel birdModel) {
        Stage stage = new Stage();

        birdModel.startCareTimer();
        birdModel.enableAchievementCheck();
        // 成就检测（每秒检查一次，避免漏判）
        Timeline achievementChecker = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    achievement.AchievementManager.check(birdModel);
                })
        );
        achievementChecker.setCycleCount(Timeline.INDEFINITE);
        achievementChecker.play();
        //天气循环
        WeatherManager.startWeatherCycle(birdModel);
        //站立图片
        Image stand = getStandImage(birdModel);
        ImageView bird = new ImageView(stand);

        //走路动画
        Image[] walkFrames = getWalkImages(birdModel);
        Image walk1 = walkFrames[0];
        Image walk2 = walkFrames[1];

        bird.setFitWidth(100);
        bird.setFitHeight(100);
        bird.setPreserveRatio(true);

        Pane root = new Pane(bird);
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(null);

        //小键盘加号打开属性面板
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ADD -> GameStage.show(birdModel);
            }
        });
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setAlwaysOnTop(true);
        stage.setScene(scene);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double screenWidth = screen.getWidth();
        double screenHeight = screen.getHeight();

        //初始随机水平位置
        double startX = random.nextDouble() * (screenWidth - bird.getFitWidth());
        double groundY = screenHeight - bird.getFitHeight() + 15;
        stage.setX(startX);
        stage.setY(groundY);

        stage.show();
        //随机事件管理
        RandomEventManager.start(birdModel,
                // 小鸟消失
                () -> {
                    bird.setVisible(false);
                },
                // 小鸟回来
                () -> {
                    bird.setVisible(true);
                }
        );

        //属性面板提示
        Platform.runLater(() -> {
            javafx.scene.control.Alert alert =
                    new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("新伙伴");
            alert.setHeaderText(null);
            alert.setContentText("你可以按小键盘 + 查看小鸟属性哦！");
            alert.show();
        });

        //关闭时询问是否保存
        stage.setOnCloseRequest(event -> {

            event.consume(); // 阻止窗口立即关闭

            javafx.scene.control.Alert alert =
                    new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);

            alert.setTitle("退出前存档");
            alert.setHeaderText(null);
            alert.setContentText("要在退出前保存小鸟的状态吗？");

            javafx.scene.control.ButtonType saveBtn =
                    new javafx.scene.control.ButtonType("保存并退出");
            javafx.scene.control.ButtonType exitBtn =
                    new javafx.scene.control.ButtonType("不保存退出");
            javafx.scene.control.ButtonType cancelBtn =
                    new javafx.scene.control.ButtonType("还不想" +
                            "退出");

            alert.getButtonTypes().setAll(saveBtn, exitBtn, cancelBtn);

            alert.showAndWait().ifPresent(type -> {

                if (type == saveBtn) {
                    birdModel.stopCareTimer();
                    SaveManager.save(birdModel);

                    if (achievementCheckTimeline != null) {
                        achievementCheckTimeline.stop();
                    }
                    Platform.exit();

                } else if (type == exitBtn) {
                    birdModel.stopCareTimer();

                    if (achievementCheckTimeline != null) {
                        achievementCheckTimeline.stop();
                    }
                    Platform.exit();

                } else {
                    //直接return
                }
            });
        });

        enableDrag(stage, bird);
        startHorizontalMove(stage, bird, walk1, walk2,stage.getX(), screenWidth);

        startAutoSave(birdModel);
    }

    //走路动画切换
    private static Timeline createWalkAnimation(ImageView bird, Image img1, Image img2) {
        return new Timeline(
                new KeyFrame(Duration.millis(200), e -> {
                    Image current = bird.getImage();
                    bird.setImage(current == img1 ? img2 : img1);
                })
        );
    }

    //每一分钟自动存档
    private static void startAutoSave(BirdModel bird) {
        Timeline autoSave = new Timeline(
                new KeyFrame(Duration.minutes(1), e -> {
                    SaveManager.save(bird);
                })
        );
        autoSave.setCycleCount(Timeline.INDEFINITE);
        autoSave.play();
    }

    private static void enableDrag(Stage stage, ImageView bird) {
        final double[] dragOffset = new double[1];
        final boolean[] dragging = {false};

        bird.setOnMousePressed(e -> {
            dragging[0] = true;
            dragOffset[0] = e.getScreenX() - stage.getX();
        });

        bird.setOnMouseDragged(e -> stage.setX(e.getScreenX() - dragOffset[0]));

        bird.setOnMouseReleased(e -> dragging[0] = false);
    }

    private static void startHorizontalMove(Stage stage, ImageView bird, Image walk1, Image walk2,
                                            double startX, double screenWidth) {
        final Timeline[] timelineRef = new Timeline[1];
        final double speed = 1.5;
        final double[] targetX = {startX}; // 用数组包裹

        Timeline walkAnimation = createWalkAnimation(bird, walk1, walk2);
        walkAnimation.setCycleCount(Timeline.INDEFINITE);

        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            double currentX = stage.getX();

            if (Math.abs(targetX[0] - currentX) <= speed) {
                stage.setX(targetX[0]);

                walkAnimation.stop();
                bird.setImage(getStandImage(GameManager.getBird()));

                timelineRef[0].stop();
                int restMillis = 1000 + random.nextInt(2000);

                new Thread(() -> {
                    try {
                        Thread.sleep(restMillis);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }

                    double newTarget;
                    do {
                        newTarget = random.nextDouble() * (screenWidth - bird.getFitWidth());
                    } while (Math.abs(newTarget - stage.getX()) < 100);

                    final double finalNewTarget = newTarget;
                    Platform.runLater(() -> {
                        targetX[0] = finalNewTarget; // 修改数组里的值
                        timelineRef[0].play();
                    });

                }).start();

            } else {
                double direction = targetX[0] > currentX ? 1 : -1;
                bird.setScaleX(direction);

                if (walkAnimation.getStatus() != Timeline.Status.RUNNING) {
                    walkAnimation.play();
                }

                stage.setX(currentX + speed * direction);
            }
        }));

        timelineRef[0] = timeline;
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}
