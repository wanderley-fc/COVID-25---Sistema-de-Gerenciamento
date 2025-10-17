import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.animation.PauseTransition;
import Repositories.PacienteRepository;
import Repositories.SQLiteBaseRepository;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Stage splashStage = new Stage();
        ImageView splashImage = new ImageView(new Image(getClass().getResourceAsStream("/images/splashDark.png")));
        splashImage.setFitWidth(800);
        splashImage.setFitHeight(400);
        splashImage.setPreserveRatio(true);
        
        StackPane splashRoot = new StackPane(splashImage);
        Scene splashScene = new Scene(splashRoot);
        
        splashStage.initStyle(StageStyle.UNDECORATED);
        splashStage.setScene(splashScene);
        splashStage.centerOnScreen();
        splashStage.show();

        Parent root = FXMLLoader.load(getClass().getResource("/Views/FrmPrincipal.fxml"));
        Stage mainStage = new Stage();
        mainStage.setScene(new Scene(root, 800, 600));
        mainStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/main.png")));
        mainStage.setTitle("COVID-25");
        mainStage.setResizable(false);

        PauseTransition delay = new PauseTransition(Duration.seconds(5));
        delay.setOnFinished(e -> {
            splashStage.close();
            mainStage.show();
        });
        delay.play();
    }
}