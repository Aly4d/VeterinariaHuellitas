package cl.duoc.veterinariahuellitas.controller;

import cl.duoc.veterinariahuellitas.dao.AtencionVeterinariaDAO;
import cl.duoc.veterinariahuellitas.dao.PersistenciaException;
import cl.duoc.veterinariahuellitas.dao.AtencionVeterinariaDAOImpl;
import cl.duoc.veterinariahuellitas.model.AtencionVeterinaria;
import cl.duoc.veterinariahuellitas.model.ComprobanteServicio;
import cl.duoc.veterinariahuellitas.model.ConsultaMedica;
import cl.duoc.veterinariahuellitas.model.Peluqueria;
import cl.duoc.veterinariahuellitas.model.Tutor;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class HuellitasController {

    private final AtencionVeterinariaDAO dao = new AtencionVeterinariaDAOImpl();

    @FXML
    private ComboBox<String> cbTipoAtencion;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombreMascota;

    @FXML
    private ComboBox<String> cbEspecie;

    @FXML
    private TextField txtEdad;

    @FXML
    private TextField txtPeso;

    @FXML
    private ComboBox<String> cbEstado;

    @FXML
    private ComboBox<Tutor> cbTutor;

    @FXML
    private TextField txtRutTutor;

    @FXML
    private TextField txtNombreTutor;

    @FXML
    private TextField txtTelefonoTutor;

    @FXML
    private VBox panelConsulta;

    @FXML
    private ComboBox<String> cbEspecialidad;

    @FXML
    private CheckBox chkExamenes;

    @FXML
    private VBox panelPeluqueria;

    @FXML
    private ComboBox<String> cbServicio;

    @FXML
    private ComboBox<String> cbTamano;

    @FXML
    private TableView<AtencionVeterinaria> tablaAtenciones;

    @FXML
    private TableColumn<AtencionVeterinaria, String> colCodigo;

    @FXML
    private TableColumn<AtencionVeterinaria, String> colTipo;

    @FXML
    private TableColumn<AtencionVeterinaria, String> colMascota;

    @FXML
    private TableColumn<AtencionVeterinaria, String> colTutor;

    @FXML
    private TableColumn<AtencionVeterinaria, String> colEstado;

    @FXML
    private TableColumn<AtencionVeterinaria, String> colCosto;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cbFiltroTipo;

    @FXML
    private Label lblCostoCalculado;

    @FXML
    private Label lblTotalAtenciones;

    @FXML
    private Label lblConsultasActivas;

    @FXML
    private Label lblPeluqueriasActivas;

    @FXML
    private Label lblValorTotal;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnGuardarCambios;

    private final ObservableList<AtencionVeterinaria> listaAtenciones =
            FXCollections.observableArrayList();

    private final ObservableList<Tutor> listaTutores =
            FXCollections.observableArrayList();

    private FilteredList<AtencionVeterinaria> listaFiltrada;

    private AtencionVeterinaria atencionEnEdicion;

    private int siguienteCodigo = 1;

    @FXML
    public void initialize() {

        cargarComboBox();
        configurarTabla();
        configurarBusqueda();
        configurarCamposDinamicos();
        configurarCosto();
        configurarTutor();

        cbTutor.setItems(listaTutores);

        cbEstado.setValue("Ingresado");
        cbEstado.setDisable(true);

        txtCodigo.setEditable(false);

        btnGuardarCambios.setDisable(true);

        actualizarCodigo();
        cambiarTipoAtencion();
        actualizarCosto();
        cargarTabla();
    }

    private void cargarComboBox() {

        cbTipoAtencion.getItems().addAll(
                "Consulta Médica",
                "Peluquería"
        );

        cbEspecie.getItems().addAll(
                "Perro",
                "Gato",
                "Ave",
                "Conejo",
                "Roedor",
                "Reptil",
                "Otro"
        );

        cbEstado.getItems().addAll(
                "Ingresado",
                "En atención",
                "Listo para retiro",
                "Entregado"
        );

        cbEspecialidad.getItems().addAll(
                "General",
                "Dermatología",
                "Cardiología"
        );

        cbServicio.getItems().addAll(
                "Baño sanitario",
                "Corte higiénico",
                "Corte completo"
        );

        cbTamano.getItems().addAll(
                "Pequeño",
                "Mediano",
                "Grande"
        );

        cbFiltroTipo.getItems().addAll(
                "Todos",
                "Consulta Médica",
                "Peluquería"
        );

        cbFiltroTipo.setValue("Todos");
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getCodigo()
                )
        );

        colTipo.setCellValueFactory(datos -> {

            AtencionVeterinaria atencion = datos.getValue();

            String tipo = atencion instanceof ConsultaMedica
                    ? "Consulta Médica"
                    : "Peluquería";

            return new SimpleStringProperty(tipo);
        });

        colMascota.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getNombreMascota()
                )
        );

        colTutor.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getTutor().getNombreCompleto()
                )
        );

        colEstado.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getEstado()
                )
        );

        colCosto.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        String.format(
                                "$%,.0f",
                                datos.getValue().calcularCosto()
                        )
                )
        );

        tablaAtenciones.setItems(listaAtenciones);
    }

    @FXML
    private void cargarTabla() {
        try {
            listaAtenciones.setAll(dao.obtenerTodos());
            tablaAtenciones.refresh();
            actualizarIndicadores();
            aplicarFiltros();

        } catch (PersistenciaException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    e.getMessage()
            );
        }

    }

    private void configurarBusqueda() {

        listaFiltrada = new FilteredList<>(
                listaAtenciones,
                atencion -> true
        );

        tablaAtenciones.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );

        cbFiltroTipo.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );
    }

    private void aplicarFiltros() {

        String texto = txtBuscar.getText().toLowerCase().trim();

        String tipo = cbFiltroTipo.getValue();

        listaFiltrada.setPredicate(atencion -> {

            boolean coincideTexto =
                    atencion.getCodigo().toLowerCase().contains(texto)
                            ||
                            atencion.getNombreMascota().toLowerCase().contains(texto)
                            ||
                            atencion.getTutor().getNombreCompleto()
                                    .toLowerCase().contains(texto)
                            ||
                            atencion.getTutor().getRut()
                                    .toLowerCase().contains(texto);

            boolean coincideTipo = true;

            if ("Consulta Médica".equals(tipo)) {
                coincideTipo = atencion instanceof ConsultaMedica;
            }

            if ("Peluquería".equals(tipo)) {
                coincideTipo = atencion instanceof Peluqueria;
            }

            return coincideTexto && coincideTipo;
        });
    }

    private void configurarCamposDinamicos() {

        cbTipoAtencion.valueProperty().addListener(
                (observable, anterior, nuevo) -> cambiarTipoAtencion()
        );
    }

    private void cambiarTipoAtencion() {

        String tipo = cbTipoAtencion.getValue();

        boolean consulta = "Consulta Médica".equals(tipo);
        boolean peluqueria = "Peluquería".equals(tipo);

        panelConsulta.setVisible(consulta);
        panelConsulta.setManaged(consulta);

        panelPeluqueria.setVisible(peluqueria);
        panelPeluqueria.setManaged(peluqueria);
    }

    private void configurarCosto() {

        cbTipoAtencion.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCosto()
        );

        cbEspecialidad.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCosto()
        );

        chkExamenes.selectedProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCosto()
        );

        cbServicio.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCosto()
        );

        cbTamano.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarCosto()
        );
    }

    private void actualizarCosto() {

        double costo = 0;

        String tipo = cbTipoAtencion.getValue();

        if ("Consulta Médica".equals(tipo)
                && cbEspecialidad.getValue() != null) {

            costo = 20000;

            if (!cbEspecialidad.getValue().equalsIgnoreCase("General")) {
                costo += 8000;
            }

            if (chkExamenes.isSelected()) {
                costo += 15000;
            }

        } else if ("Peluquería".equals(tipo)
                && cbServicio.getValue() != null
                && cbTamano.getValue() != null) {

            String servicio = cbServicio.getValue();
            String tamano = cbTamano.getValue();

            if (servicio.equalsIgnoreCase("Baño sanitario")) {
                costo = 14000;

            } else if (servicio.equalsIgnoreCase("Corte higiénico")) {
                costo = 20000;

            } else if (servicio.equalsIgnoreCase("Corte completo")) {
                costo = 28000;
            }

            if (tamano.equalsIgnoreCase("Mediano")) {
                costo += 3000;

            } else if (tamano.equalsIgnoreCase("Grande")) {
                costo += 6000;
            }
        }

        lblCostoCalculado.setText(
                String.format("Costo estimado: $%,.0f", costo)
        );
    }

    private void configurarTutor() {

        cbTutor.valueProperty().addListener(
                (observable, anterior, nuevo) -> {

                    if (nuevo != null) {

                        txtRutTutor.setText(nuevo.getRut());
                        txtNombreTutor.setText(nuevo.getNombreCompleto());
                        txtTelefonoTutor.setText(nuevo.getTelefono());

                    } else {

                        txtRutTutor.clear();
                        txtNombreTutor.clear();
                        txtTelefonoTutor.clear();
                    }

                    boolean editable = nuevo == null;

                    txtRutTutor.setEditable(editable);
                    txtNombreTutor.setEditable(editable);
                    txtTelefonoTutor.setEditable(editable);
                }
        );
    }

    private Tutor obtenerTutorFormulario() {

        Tutor tutor = cbTutor.getValue();

        if (tutor != null) {
            return tutor;
        }

        return new Tutor(
                txtRutTutor.getText().trim(),
                txtNombreTutor.getText().trim(),
                txtTelefonoTutor.getText().trim()
        );
    }

    private AtencionVeterinaria crearAtencion(String codigo) {

        String tipo = cbTipoAtencion.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de atención."
            );
        }

        if (txtNombreMascota.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el nombre de la mascota."
            );
        }

        if (cbEspecie.getValue() == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una especie."
            );
        }

        if (txtEdad.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar la edad."
            );
        }

        if (txtPeso.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el peso."
            );
        }

        int edad = Integer.parseInt(
                txtEdad.getText().trim()
        );

        float peso = Float.parseFloat(
                txtPeso.getText().trim().replace(",", ".")
        );

        if (!Float.isFinite(peso)) {
            throw new IllegalArgumentException(
                    "El peso debe ser un número válido."
            );
        }

        Tutor tutor = obtenerTutorFormulario();

        if ("Consulta Médica".equals(tipo)) {

            return new ConsultaMedica(
                    codigo,
                    txtNombreMascota.getText().trim(),
                    cbEspecie.getValue(),
                    cbEstado.getValue(),
                    edad,
                    peso,
                    tutor,
                    cbEspecialidad.getValue(),
                    chkExamenes.isSelected()
            );
        }

        if ("Peluquería".equals(tipo)) {

            return new Peluqueria(
                    codigo,
                    txtNombreMascota.getText().trim(),
                    cbEspecie.getValue(),
                    cbEstado.getValue(),
                    edad,
                    peso,
                    tutor,
                    cbServicio.getValue(),
                    cbTamano.getValue()
            );
        }

        throw new IllegalArgumentException(
                "Tipo de atención inválido."
        );
    }

    private String generarCodigo() {

        if (siguienteCodigo > 9999) {
            throw new IllegalStateException(
                    "Se alcanzó el límite de códigos."
            );
        }

        return String.format("VET-%04d", siguienteCodigo);
    }

    private void actualizarCodigo() {

        if (atencionEnEdicion == null) {
            txtCodigo.setText(generarCodigo());
        }
    }

    @FXML
    private void registrar() {
        try {
            listaAtenciones.setAll(dao.obtenerTodos());

            int mayor = 0;

            for (AtencionVeterinaria a : listaAtenciones) {
                String codigo = a.getCodigo();

                if (codigo != null && codigo.startsWith("VET-")) {
                    int numero = Integer.parseInt(codigo.substring(4));
                    mayor = Math.max(mayor, numero);
                }
            }

            siguienteCodigo = mayor + 1;

            String codigo = generarCodigo();

            AtencionVeterinaria atencion = crearAtencion(codigo);

            validarLimites(atencion);

            dao.insertar(atencion);

            cargarTabla();
            limpiarFormulario();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Registro exitoso",
                    "Atención registrada correctamente."
            );

        } catch (NumberFormatException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Datos incorrectos",
                    "Revise la edad y el peso."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Validación",
                    e.getMessage()
            );

        } catch (PersistenciaException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    e.getMessage()
            );
        }
    }

    private void validarLimites(AtencionVeterinaria nueva) {

        long atencionesTutor = listaAtenciones.stream()
                .filter(a -> a.getTutor().getRut()
                        .equalsIgnoreCase(nueva.getTutor().getRut()))
                .count();

        if (atencionesTutor >= 3) {
            throw new IllegalArgumentException(
                    "El tutor ya tiene 3 atenciones registradas."
            );
        }

        long consultasActivas = listaAtenciones.stream()
                .filter(a -> a instanceof ConsultaMedica)
                .filter(a -> !a.getEstado().equalsIgnoreCase("Entregado"))
                .count();

        long peluqueriasActivas = listaAtenciones.stream()
                .filter(a -> a instanceof Peluqueria)
                .filter(a -> !a.getEstado().equalsIgnoreCase("Entregado"))
                .count();

        if (nueva instanceof ConsultaMedica && consultasActivas >= 8) {
            throw new IllegalArgumentException(
                    "Se alcanzó el máximo de 8 consultas médicas activas."
            );
        }

        if (nueva instanceof Peluqueria && peluqueriasActivas >= 5) {
            throw new IllegalArgumentException(
                    "Se alcanzó el máximo de 5 peluquerías activas."
            );
        }
    }

    @FXML
    private void editar() {

        AtencionVeterinaria seleccionada =
                tablaAtenciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atención no seleccionada",
                    "Seleccione una atención para editar."
            );

            return;
        }

        atencionEnEdicion = seleccionada;

        txtCodigo.setText(seleccionada.getCodigo());

        cbTipoAtencion.setValue(
                seleccionada instanceof ConsultaMedica
                        ? "Consulta Médica"
                        : "Peluquería"
        );

        cbTipoAtencion.setDisable(true);

        txtNombreMascota.setText(
                seleccionada.getNombreMascota()
        );

        cbEspecie.setValue(seleccionada.getEspecie());

        txtEdad.setText(
                String.valueOf(seleccionada.getEdad())
        );

        txtPeso.setText(
                String.valueOf(seleccionada.getPeso())
        );

        cbEstado.setValue(seleccionada.getEstado());
        cbEstado.setDisable(false);

        Tutor tutor = seleccionada.getTutor();

        cbTutor.setValue(tutor);

        if (seleccionada instanceof ConsultaMedica cm) {

            cbEspecialidad.setValue(cm.getEspecialidad());
            chkExamenes.setSelected(cm.isExamenes());

        } else if (seleccionada instanceof Peluqueria pel) {

            cbServicio.setValue(pel.getServicio());
            cbTamano.setValue(pel.getTamano());
        }

        btnGuardarCambios.setDisable(false);
        btnRegistrar.setDisable(true);
    }

    @FXML
    private void guardarCambios() throws PersistenciaException {

        if (atencionEnEdicion == null) {
            return;
        }

        try {

            AtencionVeterinaria modificada =
                    crearAtencion(atencionEnEdicion.getCodigo());

            validarCambioEstado(
                    atencionEnEdicion.getEstado(),
                    modificada.getEstado()
            );

            dao.actualizar(modificada);
            cargarTabla();

            limpiarFormulario();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Actualización exitosa",
                    "Atención modificada correctamente."
            );

        } catch (NumberFormatException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Datos incorrectos",
                    "Revise los valores de edad y peso."
            );

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Validación",
                    e.getMessage()
            );
        }
    }

    private void validarCambioEstado(String anterior, String nuevo) {

        String[] estados = {
                "Ingresado",
                "En atención",
                "Listo para retiro",
                "Entregado"
        };

        int posicionAnterior = -1;
        int posicionNueva = -1;

        for (int i = 0; i < estados.length; i++) {

            if (estados[i].equalsIgnoreCase(anterior)) {
                posicionAnterior = i;
            }

            if (estados[i].equalsIgnoreCase(nuevo)) {
                posicionNueva = i;
            }
        }

        if (posicionAnterior == -1 || posicionNueva == -1) {
            throw new IllegalArgumentException(
                    "Estado de atención inválido."
            );
        }

        if (posicionNueva != posicionAnterior
                && posicionNueva != posicionAnterior + 1) {

            throw new IllegalArgumentException(
                    "El estado solo puede mantenerse o avanzar al siguiente."
            );
        }
    }

    @FXML
    private void eliminar() throws PersistenciaException {

        AtencionVeterinaria seleccionada =
                tablaAtenciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atención no seleccionada",
                    "Seleccione una atención para eliminar."
            );

            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar eliminación");

        confirmacion.setHeaderText(
                "Eliminar atención " + seleccionada.getCodigo()
        );

        confirmacion.setContentText(
                "¿Está seguro de eliminar esta atención?"
        );

        Optional<ButtonType> respuesta =
                confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            dao.eliminar(seleccionada.getCodigo());
            cargarTabla();
            limpiarFormulario();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Eliminación exitosa",
                    "Atención eliminada correctamente."
            );
        }
    }

    @FXML
    private void verComprobante() {

        AtencionVeterinaria seleccionada =
                tablaAtenciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Atención no seleccionada",
                    "Seleccione una atención."
            );

            return;
        }

        if (seleccionada instanceof ComprobanteServicio comprobante) {

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Comprobante de atención",
                    comprobante.generarResumenAtencion()
            );
        }
    }

    @FXML
    private void guardarTutor() {

        try {

            Tutor tutor = new Tutor(
                    txtRutTutor.getText().trim(),
                    txtNombreTutor.getText().trim(),
                    txtTelefonoTutor.getText().trim()
            );

            for (Tutor existente : listaTutores) {

                if (existente.getRut().equalsIgnoreCase(tutor.getRut())) {
                    throw new IllegalArgumentException(
                            "Ya existe un tutor con ese RUT."
                    );
                }
            }

            listaTutores.add(tutor);
            cbTutor.setValue(tutor);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Tutor registrado",
                    "Tutor registrado correctamente."
            );

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Validación",
                    e.getMessage()
            );
        }
    }

    private void actualizarIndicadores() {

        int total = listaAtenciones.size();

        long consultas = listaAtenciones.stream()
                .filter(a -> a instanceof ConsultaMedica)
                .filter(a -> !a.getEstado().equalsIgnoreCase("Entregado"))
                .count();

        long peluquerias = listaAtenciones.stream()
                .filter(a -> a instanceof Peluqueria)
                .filter(a -> !a.getEstado().equalsIgnoreCase("Entregado"))
                .count();

        double valorTotal = listaAtenciones.stream()
                .mapToDouble(AtencionVeterinaria::calcularCosto)
                .sum();

        lblTotalAtenciones.setText(
                "Total: " + total
        );

        lblConsultasActivas.setText(
                "Consultas: " + consultas + "/8"
        );

        lblPeluqueriasActivas.setText(
                "Peluquerías: " + peluquerias + "/5"
        );

        lblValorTotal.setText(
                String.format("Valor total: $%,.0f", valorTotal)
        );
    }

    @FXML
    private void limpiarFormulario() {

        atencionEnEdicion = null;

        txtNombreMascota.clear();
        txtEdad.clear();
        txtPeso.clear();

        cbTutor.setValue(null);

        txtRutTutor.clear();
        txtNombreTutor.clear();
        txtTelefonoTutor.clear();

        cbTipoAtencion.setValue(null);
        cbTipoAtencion.setDisable(false);

        cbEspecie.setValue(null);

        cbEstado.setValue("Ingresado");
        cbEstado.setDisable(true);

        cbEspecialidad.setValue(null);
        cbServicio.setValue(null);
        cbTamano.setValue(null);

        chkExamenes.setSelected(false);

        btnGuardarCambios.setDisable(true);
        btnRegistrar.setDisable(false);

        actualizarCodigo();
        cambiarTipoAtencion();
        actualizarCosto();
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}