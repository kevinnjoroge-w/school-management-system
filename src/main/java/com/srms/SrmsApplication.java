package com.srms;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import java.io.IOException;

public class SrmsApplication extends Application {
    
    private ConfigurableApplicationContext context;
    
    /**
     * Initialize Spring context before the JavaFX application starts
     */
    @Override
    public void init() throws Exception {
        SpringApplicationBuilder builder = new SpringApplicationBuilder(SrmsApplicationSpringBoot.class);
        context = builder.run();
    }
    
    /**
     * Start the JavaFX stage
     */
    @Override
    public void start(Stage stage) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
            loader.setControllerFactory(context::getBean);
            
            Scene scene = new Scene(loader.load(), 900, 700);
            stage.setTitle("Student Records Management System");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load FXML: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Stop the application and close Spring context
     */
    @Override
    public void stop() throws Exception {
        if (context != null) {
            context.close();
        }
    }
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        launch(args);
    }
}
