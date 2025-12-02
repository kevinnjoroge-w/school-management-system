package com.srms.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import org.springframework.stereotype.Component;
import java.net.URL;
import java.util.ResourceBundle;

@Component
public class MainController implements Initializable {
    
    @FXML
    private Label statusBar;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        updateStatus("Application ready");
    }
    
    /**
     * Update status bar message
     */
    private void updateStatus(String message) {
        if (statusBar != null) {
            statusBar.setText(message);
        }
    }
}
