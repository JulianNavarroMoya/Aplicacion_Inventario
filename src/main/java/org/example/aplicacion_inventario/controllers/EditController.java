package org.example.aplicacion_inventario.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.example.aplicacion_inventario.data.DataSourceFactory;
import org.example.aplicacion_inventario.data.EquipoJdbcDAO;
import org.example.aplicacion_inventario.models.Equipo;
import org.example.aplicacion_inventario.sceneManager.SceneManager;

import java.net.URL;
import java.util.ResourceBundle;

public class EditController implements Initializable {

    @FXML private TextField txtId;
    @FXML private TextField txtName;
    @FXML private ChoiceBox<String> choiceCategory;
    @FXML private CheckBox chkAvailable;

    /** Equipo seleccionado en la tabla; se asigna antes de abrir esta vista. */
    private static Equipo equipo;

    private EquipoJdbcDAO dao;

    /**
     * Guarda el equipo que se va a modificar o eliminar.
     *
     * @param e equipo seleccionado en la tabla
     */
    public static void setEquipo(Equipo e) {
        equipo = e;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Si se entra sin selección previa, no hay nada que mostrar.
        if (equipo == null) {
            return;
        }

        txtId.setText(String.valueOf(equipo.getId()));
        txtName.setText(equipo.getNombre());

        // Si la categoría guardada no está en la lista, se añade para mostrarla.
        String categoria = equipo.getCategoria();
        if (categoria != null && !choiceCategory.getItems().contains(categoria)) {
            choiceCategory.getItems().add(categoria);
        }
        choiceCategory.setValue(categoria);

        chkAvailable.setSelected(Boolean.TRUE.equals(equipo.getDisponible()));
    }

    @FXML
    public void save(ActionEvent actionEvent) {
        if (equipo == null) {
            SceneManager.goTo("min");
            return;
        }

        String nombre = txtName.getText() == null ? "" : txtName.getText().trim();
        if (nombre.isBlank()) {
            showError(Alert.AlertType.WARNING, "Datos incompletos", "El nombre no puede estar vacío.");
            return;
        }

        String categoria = choiceCategory.getValue();
        if (categoria == null) {
            showError(Alert.AlertType.WARNING, "Datos incompletos", "Debes seleccionar una categoría.");
            return;
        }

        try {
            // El identificador no se modifica: se conserva el del equipo seleccionado.
            equipo.setNombre(nombre);
            equipo.setCategoria(categoria);
            equipo.setDisponible(chkAvailable.isSelected());

            dao().update(equipo);

            SceneManager.goTo("min");
        } catch (RuntimeException e) {
            showError(Alert.AlertType.ERROR, "No se ha podido modificar el equipo",
                    SceneManager.rootMessage(e));
        }
    }

    @FXML
    public void delete(ActionEvent actionEvent) {
        if (equipo == null) {
            SceneManager.goTo("min");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Inventario");
        confirm.setHeaderText("Eliminar equipo");
        confirm.setContentText("¿Seguro que quieres eliminar \"" + equipo.getNombre() + "\"?");
        confirm.showAndWait();

        if (confirm.getResult() != ButtonType.OK) {
            return;
        }

        try {
            dao().deleteById(equipo.getId());

            SceneManager.goTo("min");
        } catch (RuntimeException e) {
            showError(Alert.AlertType.ERROR, "No se ha podido eliminar el equipo",
                    SceneManager.rootMessage(e));
        }
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        SceneManager.goTo("min");
    }

    /**
     * Devuelve el DAO creándolo de forma perezosa, para que un fallo de conexión
     * se pueda mostrar como un mensaje y no rompa la carga de la vista.
     *
     * @return el DAO de equipos
     */
    private EquipoJdbcDAO dao() {
        if (dao == null) {
            dao = new EquipoJdbcDAO(DataSourceFactory.getDataSource());
        }
        return dao;
    }

    /**
     * Muestra un diálogo de aviso o error.
     *
     * @param type    tipo de diálogo
     * @param header  texto de cabecera
     * @param content texto del mensaje
     */
    private void showError(Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle("Inventario");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
