package controller;

import app.MainApp;
import app.Session;
import dao.BateauDAO;
import dao.PositionGPSDAO;
import model.Bateau;
import model.PositionGPS;
import service.GPSService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;

public class GPSController {

    @FXML private TextField latField, lngField;
    @FXML private ComboBox<String> bateauCombo;
    @FXML private Label msgLabel;

    private GPSService gpsService = new GPSService();
    private List<Bateau> bateaux;

    @FXML
    public void initialize() {
        bateaux = new BateauDAO()
            .listerParPecheur(Session.getIdUser());
        if (bateaux.isEmpty()) {
            msgLabel.setStyle("-fx-text-fill:#D97706;");
            msgLabel.setText(
                "Aucun bateau — ajoutez-en un depuis la page Bateaux.");
            return;
        }
        java.util.List<String> noms = new java.util.ArrayList<>();
        for (Bateau b : bateaux)
            noms.add("Bateau #" + b.getIdBateau()
                + " — " + b.getTypeBateau());
        bateauCombo.setItems(
            FXCollections.observableArrayList(noms));
        bateauCombo.getSelectionModel().selectFirst();
    }

    @FXML
    public void envoyerPosition() {
        String latStr = latField.getText().trim();
        String lngStr = lngField.getText().trim();

        if (latStr.isEmpty() || lngStr.isEmpty()) {
            msgLabel.setStyle("-fx-text-fill:#EF4444;");
            msgLabel.setText("Remplissez latitude et longitude.");
            return;
        }
        if (bateauCombo.getValue() == null) {
            msgLabel.setStyle("-fx-text-fill:#EF4444;");
            msgLabel.setText("Selectionnez un bateau.");
            return;
        }

        try {
            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lngStr);
            int idBateau = bateaux.get(
                bateauCombo.getSelectionModel()
                           .getSelectedIndex()).getIdBateau();

            boolean ok = gpsService
                .enregistrerPosition(idBateau, lat, lng);
            if (ok) {
                msgLabel.setStyle("-fx-text-fill:#059669;");
                msgLabel.setText("Position enregistree !");
            } else {
                msgLabel.setStyle("-fx-text-fill:#EF4444;");
                msgLabel.setText(
                    "Coordonnees hors du perimetre Madagascar.");
            }
        } catch (NumberFormatException e) {
            msgLabel.setStyle("-fx-text-fill:#EF4444;");
            msgLabel.setText("Coordonnees invalides.");
        }
    }

    @FXML
    public void retourDashboard() {
        try {
            if (Session.estAdmin())
                MainApp.changerScene("dashboard_admin.fxml", 1100, 700);
            else
                MainApp.changerScene(
                    "dashboard_pecheur.fxml", 1100, 700);
        } catch (Exception e) { e.printStackTrace(); }
    }
}