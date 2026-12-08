package duoc.cl.archivoseguro.controller;

import duoc.cl.archivoseguro.exception.CampoVacioException;
import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.exception.ValidacionException;
import duoc.cl.archivoseguro.model.Escaneo;
import duoc.cl.archivoseguro.model.Microfilm;
import duoc.cl.archivoseguro.model.OrdenDigitalizacion;
import duoc.cl.archivoseguro.model.Organizacion;
import duoc.cl.archivoseguro.repository.ArchivoSeguroRepository;
import duoc.cl.archivoseguro.util.Alertas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;


public class FormularioController {

    private static final String TIPO_ESCANEO = "Escaneo";
    private static final String TIPO_MICROFILM = "Microfilm";

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtLotes;
    @FXML private ComboBox<OrdenDigitalizacion.Estado> cmbEstado;

    @FXML private ComboBox<Organizacion> cmbOrganizacion;
    @FXML private CheckBox chkNuevaOrg;
    @FXML private VBox panelNuevaOrg;
    @FXML private TextField txtOrgCodigo;
    @FXML private TextField txtOrgNombre;
    @FXML private TextField txtOrgCorreo;

    @FXML private VBox panelEscaneo;
    @FXML private TextField txtPaginas;
    @FXML private ComboBox<Escaneo.Resolucion> cmbResolucion;

    @FXML private VBox panelMicrofilm;
    @FXML private ComboBox<Microfilm.Formato> cmbFormato;
    @FXML private ComboBox<Microfilm.Indexacion> cmbIndexacion;

    @FXML private Button btnGuardar;

    private ArchivoSeguroRepository repository;
    private OrdenDigitalizacion ordenEditada; // null cuando se está registrando
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_ESCANEO, TIPO_MICROFILM));
        cmbEstado.setItems(FXCollections.observableArrayList(OrdenDigitalizacion.Estado.values()));
        cmbResolucion.setItems(FXCollections.observableArrayList(Escaneo.Resolucion.values()));
        cmbFormato.setItems(FXCollections.observableArrayList(Microfilm.Formato.values()));
        cmbIndexacion.setItems(FXCollections.observableArrayList(Microfilm.Indexacion.values()));

        // RF6: solo se habilitan los campos del tipo elegido.
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarPaneles());
        actualizarPaneles();

        // RF1: organización existente o nueva.
        panelNuevaOrg.managedProperty().bind(panelNuevaOrg.visibleProperty());
        panelNuevaOrg.setVisible(false);
        chkNuevaOrg.selectedProperty().addListener((obs, anterior, seleccionada) -> {
            panelNuevaOrg.setVisible(seleccionada);
            cmbOrganizacion.setDisable(seleccionada);
            Window ventana = chkNuevaOrg.getScene() == null ? null : chkNuevaOrg.getScene().getWindow();
            if (ventana != null) {
                ventana.sizeToScene();
            }
        });
    }


    public void configurar(ArchivoSeguroRepository repository, OrdenDigitalizacion orden) {
        this.repository = repository;
        this.ordenEditada = orden;
        cargarOrganizaciones();

        if (orden == null) {
            lblTitulo.setText("Registrar solicitud");
            cmbEstado.setValue(OrdenDigitalizacion.Estado.PENDIENTE); // toda solicitud nueva inicia Pendiente
            cmbEstado.setDisable(true);
        } else {
            precargar(orden);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }



    private void cargarOrganizaciones() {
        try {
            cmbOrganizacion.setItems(FXCollections.observableArrayList(repository.listarOrganizaciones()));
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    private void precargar(OrdenDigitalizacion orden) {
        lblTitulo.setText("Editar solicitud " + orden.getCodigo());
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(orden.getTipo());
        cmbTipo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtLotes.setText(String.valueOf(orden.getCantidadLotes()));
        cmbEstado.setValue(orden.getEstado());
        seleccionarOrganizacion(orden.getOrganizacion().getCodigo());

        if (orden instanceof Escaneo escaneo) {
            txtPaginas.setText(String.valueOf(escaneo.getPaginas()));
            cmbResolucion.setValue(escaneo.getResolucion());
        } else if (orden instanceof Microfilm microfilm) {
            cmbFormato.setValue(microfilm.getFormato());
            cmbIndexacion.setValue(microfilm.getIndexacion());
        }
    }

    private void seleccionarOrganizacion(String codigo) {
        for (Organizacion organizacion : cmbOrganizacion.getItems()) {
            if (organizacion.getCodigo().equals(codigo)) {
                cmbOrganizacion.setValue(organizacion);
                return;
            }
        }
    }

    private void actualizarPaneles() {
        String tipo = cmbTipo.getValue();
        panelEscaneo.setDisable(!TIPO_ESCANEO.equals(tipo));
        panelMicrofilm.setDisable(!TIPO_MICROFILM.equals(tipo));
    }



    @FXML
    private void onGuardar() {
        Organizacion organizacionNueva = null;
        try {
            Organizacion organizacion;
            if (chkNuevaOrg.isSelected()) {
                organizacion = new Organizacion(txtOrgCodigo.getText(), txtOrgNombre.getText(), txtOrgCorreo.getText());
                organizacionNueva = organizacion;
            } else {
                organizacion = cmbOrganizacion.getValue();
                if (organizacion == null) {
                    throw new CampoVacioException("organización");
                }
            }

            // Se valida todo (construyendo el objeto) antes de tocar la base de datos.
            OrdenDigitalizacion orden = construirOrden(organizacion);

            if (organizacionNueva != null) {
                repository.registrarOrganizacion(organizacionNueva);
            }
            if (ordenEditada == null) {
                repository.registrarOrden(orden);
            } else {
                repository.actualizarOrden(orden);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            Alertas.error("Datos no válidos", e.getMessage());
            usarOrganizacionYaRegistrada(organizacionNueva);
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
            usarOrganizacionYaRegistrada(organizacionNueva);
        }
    }

    @FXML
    private void onCancelar() {
        cerrar(); // no se modifica ningún dato
    }



    /**
     * Crea un objeto nuevo con los datos del formulario (el original no se toca, así cancelar es seguro).
     * Solo se leen los campos del tipo elegido: los deshabilitados no se procesan (RF6).
     */
    private OrdenDigitalizacion construirOrden(Organizacion organizacion) throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new CampoVacioException("tipo de solicitud");
        }
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int lotes = leerEntero(txtLotes, "cantidad de lotes");
        OrdenDigitalizacion.Estado estado = cmbEstado.getValue();

        if (TIPO_ESCANEO.equals(tipo)) {
            int paginas = leerEntero(txtPaginas, "páginas");
            return new Escaneo(codigo, descripcion, lotes, estado, organizacion, paginas, cmbResolucion.getValue());
        }
        return new Microfilm(codigo, descripcion, lotes, estado, organizacion,
                cmbFormato.getValue(), cmbIndexacion.getValue());
    }

    private int leerEntero(TextField campo, String nombreCampo) throws ValidacionException {
        String texto = campo.getText();
        if (texto == null || texto.isBlank()) {
            throw new CampoVacioException(nombreCampo);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + nombreCampo + "' debe ser un número entero.");
        }
    }


    private void usarOrganizacionYaRegistrada(Organizacion organizacion) {
        if (organizacion == null) {
            return;
        }
        try {
            if (repository.buscarOrganizacion(organizacion.getCodigo()).isPresent()) {
                cargarOrganizaciones();
                chkNuevaOrg.setSelected(false);
                seleccionarOrganizacion(organizacion.getCodigo());
            }
        } catch (PersistenciaException e) {

        }
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}
