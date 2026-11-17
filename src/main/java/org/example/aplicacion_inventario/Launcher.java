package org.example.aplicacion_inventario;

import javafx.application.Application;

public class Launcher {
    public static void main(String[] args) {
        // Fuerza el renderizado por software para evitar que la ventana quede
        // en blanco en equipos donde el pipeline gráfico por hardware falla.
        System.setProperty("prism.order", "sw");

        Application.launch(AppG1.class, args);
    }
}