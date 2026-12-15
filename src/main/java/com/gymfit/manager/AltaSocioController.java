package com.gymfit.manager;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class AltaSocioController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ---------- Formulario ----------
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido1;
    @FXML private TextField txtApellido2;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private ToggleGroup grupoSexo;
    @FXML private ComboBox<String> cbProvincia;
    @FXML private ToggleGroup grupoCuota;
    @FXML private ComboBox<String> cbClase;
    @FXML private TextField txtIban;
    @FXML private HBox cajaError;
    @FXML private Label lblError;

    // ---------- Tabla y resto ----------
    @FXML private TextField txtBuscar;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private Label lblTotalSocios;
    @FXML private Label lblEstado;
    @FXML private ToolBar barraHerramientas;
    @FXML private CheckMenuItem checkBarraHerramientas;

    private final ObservableList<Socio> socios = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Provincias con su nombre (antes había que poner el código INE)
        cbProvincia.getItems().addAll(
                "A Coruña", "Álava", "Albacete", "Alicante", "Almería", "Asturias", "Ávila", "Badajoz",
                "Barcelona", "Burgos", "Cáceres", "Cádiz", "Cantabria", "Castellón", "Ceuta", "Ciudad Real",
                "Córdoba", "Cuenca", "Girona", "Granada", "Guadalajara", "Gipuzkoa", "Huelva", "Huesca",
                "Illes Balears", "Jaén", "La Rioja", "Las Palmas", "León", "Lleida", "Lugo", "Madrid",
                "Málaga", "Melilla", "Murcia", "Navarra", "Ourense", "Palencia", "Pontevedra", "Salamanca",
                "Santa Cruz de Tenerife", "Segovia", "Sevilla", "Soria", "Tarragona", "Teruel", "Toledo",
                "Valencia", "Valladolid", "Bizkaia", "Zamora", "Zaragoza");
        cbProvincia.getItems().sort(String::compareTo);
        cbProvincia.setVisibleRowCount(10);

        // Clases ordenadas alfabéticamente (antes eran 34 sin orden)
        cbClase.getItems().addAll(
                "Aquagym", "Body Pump", "Boxeo", "Crossfit", "Pilates", "Spinning", "Yoga",
                "Zumba", "GAP", "HIIT", "Body Combat", "Estiramientos", "Funcional", "TRX");
        cbClase.getItems().sort(String::compareTo);
        cbClase.setVisibleRowCount(10);

        // Fecha siempre en formato dd/mm/aaaa
        dpFechaNacimiento.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(FORMATO_FECHA);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), FORMATO_FECHA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });

        // Datos de ejemplo (los mismos socios de la versión antigua, pero con fechas en un solo formato)
        socios.addAll(
                new Socio("Ana", "López Martín", LocalDate.of(1999, 3, 12), "Básica", "Sevilla"),
                new Socio("Luis", "Pérez Romero", LocalDate.of(2001, 7, 21), "Plus", "Cádiz"),
                new Socio("Marta", "Sánchez Gil", LocalDate.of(1988, 11, 30), "Premium", "Sevilla"),
                new Socio("José", "Navarro Ruiz", LocalDate.of(2005, 2, 2), "Joven", "Huelva"));

        // Buscador encima de la tabla
        FilteredList<Socio> filtrados = new FilteredList<>(socios, s -> true);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            String busqueda = nuevo == null ? "" : nuevo.toLowerCase().trim();
            filtrados.setPredicate(s -> busqueda.isEmpty()
                    || s.getNombre().toLowerCase().contains(busqueda)
                    || s.getApellidos().toLowerCase().contains(busqueda));
        });
        tablaSocios.setItems(filtrados);

        // El mensaje de error se ve en Scene Builder como ejemplo, pero al arrancar se oculta
        ocultarError();
        actualizarTotal();
    }

    // ===================== ACCIONES PRINCIPALES =====================

    @FXML
    private void onGuardar() {
        quitarMarcasError();

        String nombre = txtNombre.getText().trim();
        String apellido1 = txtApellido1.getText().trim();
        String apellido2 = txtApellido2.getText().trim();

        // Si el usuario ha escrito la fecha a mano, la intentamos leer
        LocalDate fecha = dpFechaNacimiento.getConverter().fromString(dpFechaNacimiento.getEditor().getText());

        // Validaciones: cada mensaje dice qué ha pasado y cómo solucionarlo
        if (nombre.isEmpty()) {
            mostrarError(txtNombre, "Falta el nombre del socio. Escríbelo en el campo \"Nombre\".");
            return;
        }
        if (apellido1.isEmpty()) {
            mostrarError(txtApellido1, "Falta el primer apellido. Escríbelo en el campo \"Primer apellido\".");
            return;
        }
        if (fecha == null) {
            mostrarError(dpFechaNacimiento, "No se ha podido guardar el socio: la fecha de nacimiento no es válida. "
                    + "Elígela en el calendario (por ejemplo, 14/05/2003).");
            return;
        }
        if (fecha.isAfter(LocalDate.now())) {
            mostrarError(dpFechaNacimiento, "La fecha de nacimiento no puede ser posterior a hoy. Revisa el año.");
            return;
        }
        if (cbProvincia.getValue() == null) {
            mostrarError(cbProvincia, "Falta la provincia. Elígela en el desplegable \"Provincia\".");
            return;
        }
        if (grupoCuota.getSelectedToggle() == null) {
            mostrarError(null, "Falta el tipo de cuota. Marca una opción: Básica, Plus, Premium, Joven o Senior.");
            return;
        }
        String iban = txtIban.getText().replace(" ", "").toUpperCase();
        if (!iban.isEmpty() && !iban.matches("ES\\d{22}")) {
            mostrarError(txtIban, "El IBAN no tiene el formato correcto. Debe empezar por ES y tener 24 caracteres "
                    + "(por ejemplo, ES91 2100 0418 4502 0005 1332).");
            return;
        }

        String cuota = ((RadioButton) grupoCuota.getSelectedToggle()).getText();
        String apellidos = apellido2.isEmpty() ? apellido1 : apellido1 + " " + apellido2;

        Socio nuevo = new Socio(nombre, apellidos, fecha, cuota, cbProvincia.getValue());
        socios.add(nuevo);
        tablaSocios.getSelectionModel().select(nuevo);

        ocultarError();
        limpiarCampos();
        actualizarTotal();
        lblEstado.setText("Socio guardado: " + nombre + " " + apellidos);
    }

    @FXML
    private void onNuevo() {
        limpiarCampos();
        ocultarError();
        txtNombre.requestFocus();
        lblEstado.setText("Nuevo socio");
    }

    @FXML
    private void onCancelar() {
        onNuevo();
        lblEstado.setText("Alta cancelada");
    }

    /** Acción destructiva: siempre pide confirmación. */
    @FXML
    private void onLimpiar() {
        if (confirmar("Limpiar formulario",
                "¿Seguro que quieres borrar todo lo escrito en el formulario?",
                "Los socios ya guardados no se borran.")) {
            limpiarCampos();
            ocultarError();
            lblEstado.setText("Formulario limpiado");
        }
    }

    @FXML
    private void onSalir() {
        if (confirmar("Salir", "¿Quieres cerrar GymFit Manager?", "Lo que no hayas guardado se perderá.")) {
            Platform.exit();
        }
    }

    // ===================== ACCIONES SOBRE LA TABLA =====================

    @FXML
    private void onBuscar() {
        txtBuscar.requestFocus();
    }

    @FXML
    private void onVerFicha() {
        Socio s = socioSeleccionado();
        if (s != null) {
            informar("Ficha del socio", s.getNombre() + " " + s.getApellidos(),
                    "Fecha de nacimiento: " + s.getFechaNacimiento()
                            + "\nCuota: " + s.getCuota()
                            + "\nProvincia: " + s.getProvincia());
        }
    }

    @FXML
    private void onEditar() {
        Socio s = socioSeleccionado();
        if (s != null) {
            lblEstado.setText("Editar socio: función pendiente en este prototipo");
        }
    }

    @FXML
    private void onDuplicar() {
        Socio s = socioSeleccionado();
        if (s != null) {
            txtNombre.setText(s.getNombre());
            txtApellido1.setText(s.getApellidos());
            lblEstado.setText("Datos copiados al formulario. Revisa y pulsa Guardar socio.");
        }
    }

    @FXML
    private void onRenovar() {
        Socio s = socioSeleccionado();
        if (s != null) {
            lblEstado.setText("Cuota renovada para " + s.getNombre());
        }
    }

    @FXML
    private void onCopiarDatos() {
        Socio s = socioSeleccionado();
        if (s != null) {
            ClipboardContent contenido = new ClipboardContent();
            contenido.putString(s.toString());
            Clipboard.getSystemClipboard().setContent(contenido);
            lblEstado.setText("Datos copiados al portapapeles");
        }
    }

    /** Acción destructiva: separada en el menú y con confirmación. */
    @FXML
    private void onDarDeBaja() {
        Socio s = socioSeleccionado();
        if (s != null && confirmar("Dar de baja",
                "¿Dar de baja a " + s.getNombre() + " " + s.getApellidos() + "?",
                "El socio dejará de aparecer en la lista.")) {
            socios.remove(s);
            actualizarTotal();
            lblEstado.setText("Socio dado de baja");
        }
    }

    // ===================== MENÚ VER / AYUDA =====================

    @FXML
    private void onMostrarBarra() {
        boolean visible = checkBarraHerramientas.isSelected();
        barraHerramientas.setVisible(visible);
        barraHerramientas.setManaged(visible);
    }

    @FXML
    private void onAyuda() {
        informar("Manual de uso", "Cómo dar de alta un socio",
                "1. Rellena los campos con * (son obligatorios).\n"
                        + "2. Elige la fecha en el calendario.\n"
                        + "3. Marca el tipo de cuota y, si quieres, una clase.\n"
                        + "4. Pulsa \"Guardar socio\" o Ctrl+S.\n\n"
                        + "Clic derecho sobre un socio de la tabla para ver más opciones.");
    }

    @FXML
    private void onAcercaDe() {
        informar("Acerca de", "GymFit Manager 3.0", "Rediseño de la pantalla de alta de socios.\nPráctica de Diseño de Interfaces.");
    }

    @FXML
    private void onNoDisponible() {
        lblEstado.setText("Opción no disponible en este prototipo");
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private Socio socioSeleccionado() {
        Socio s = tablaSocios.getSelectionModel().getSelectedItem();
        if (s == null) {
            informar("Ningún socio seleccionado", "Primero selecciona un socio",
                    "Haz clic en un socio de la tabla y vuelve a intentarlo.");
        }
        return s;
    }

    private void mostrarError(Control campo, String mensaje) {
        lblError.setText(mensaje);
        cajaError.setVisible(true);
        cajaError.setManaged(true);
        if (campo != null) {
            campo.getStyleClass().add("campo-error");
            campo.requestFocus();
        }
        lblEstado.setText("Revisa el formulario");
    }

    private void ocultarError() {
        cajaError.setVisible(false);
        cajaError.setManaged(false);
        quitarMarcasError();
    }

    private void quitarMarcasError() {
        txtNombre.getStyleClass().remove("campo-error");
        txtApellido1.getStyleClass().remove("campo-error");
        dpFechaNacimiento.getStyleClass().remove("campo-error");
        cbProvincia.getStyleClass().remove("campo-error");
        txtIban.getStyleClass().remove("campo-error");
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtApellido1.clear();
        txtApellido2.clear();
        dpFechaNacimiento.setValue(null);
        dpFechaNacimiento.getEditor().clear();
        grupoSexo.selectToggle(null);
        cbProvincia.setValue(null);
        grupoCuota.selectToggle(null);
        cbClase.setValue(null);
        txtIban.clear();
    }

    private void actualizarTotal() {
        int total = socios.size();
        lblTotalSocios.setText(total == 1 ? "1 socio" : total + " socios");
    }

    private boolean confirmar(String titulo, String cabecera, String texto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(texto);
        ButtonType si = new ButtonType("Sí", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alerta.getButtonTypes().setAll(no, si);
        // Por defecto el foco está en "No" para no borrar nada sin querer
        ((Button) alerta.getDialogPane().lookupButton(si)).setDefaultButton(false);
        ((Button) alerta.getDialogPane().lookupButton(no)).setDefaultButton(true);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == si;
    }

    private void informar(String titulo, String cabecera, String texto) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
}
