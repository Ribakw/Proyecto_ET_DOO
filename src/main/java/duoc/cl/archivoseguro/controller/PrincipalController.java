package duoc.cl.archivoseguro.controller;

import duoc.cl.archivoseguro.exception.PersistenciaException;
import duoc.cl.archivoseguro.model.OrdenDigitalizacion;
import duoc.cl.archivoseguro.repository.ArchivoSeguroRepository;
import duoc.cl.archivoseguro.util.Alertas;
import duoc.cl.archivoseguro.util.Formato;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


public class PrincipalController {

    @FXML private TextField txtBusqueda;
    @FXML private TableView<OrdenDigitalizacion> tablaOrdenes;
    @FXML private TableColumn<OrdenDigitalizacion, String> colCodigo;
    @FXML private TableColumn<OrdenDigitalizacion, String> colTipo;
    @FXML private TableColumn<OrdenDigitalizacion, String> colEntidad;
    @FXML private TableColumn<OrdenDigitalizacion, String> colEstado;
    @FXML private TableColumn<OrdenDigitalizacion, Integer> colValor;
    @FXML private Label lblEstado;

    private ArchivoSeguroRepository repository;


    private Map<String, Integer> conteos = new HashMap<>();

    private final ObservableList<OrdenDigitalizacion> ordenes = FXCollections.observableArrayList();
    private FilteredList<OrdenDigitalizacion> filtradas;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEntidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrganizacion().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getTexto()));

        colValor.setCellValueFactory(c -> new SimpleObjectProperty<Integer>(valorFinal(c.getValue())));
        colValor.setStyle("-fx-alignment: CENTER-RIGHT;");
        colValor.setCellFactory(col -> new TableCell<OrdenDigitalizacion, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setText(null);
                    return;
                }
                OrdenDigitalizacion orden = getTableRow() == null ? null : getTableRow().getItem();
                boolean conDescuento = orden != null && conteos.getOrDefault(orden.getOrganizacion().getCodigo(), 0)
                        >= OrdenDigitalizacion.MIN_SOLICITUDES_PARA_DESCUENTO;
                setText(Formato.pesos(valor) + (conDescuento ? "  (-10%)" : ""));
            }
        });

        // Búsqueda en tiempo real: FilteredList sobre la ObservableList, sin botón de confirmación.
        filtradas = new FilteredList<>(ordenes, o -> true);
        SortedList<OrdenDigitalizacion> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tablaOrdenes.comparatorProperty());
        tablaOrdenes.setItems(ordenadas);
        tablaOrdenes.setPlaceholder(new Label("No hay solicitudes para mostrar."));

        txtBusqueda.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro(nuevo));
    }


    public void setRepository(ArchivoSeguroRepository repository) {
        this.repository = repository;
        cargarDatos();
    }

    // ------------------------------------------------------------ Datos

    private int valorFinal(OrdenDigitalizacion orden) {
        return repository == null ? orden.calcularValor() : repository.calcularValorFinal(orden, conteos);
    }


    private void cargarDatos() {
        try {
            conteos = repository.contarSolicitudesPorOrganizacion();
            ordenes.setAll(repository.listarOrdenes());
            tablaOrdenes.refresh();
            actualizarContador();
        } catch (PersistenciaException e) {
            ordenes.clear();
            lblEstado.setText("Sin conexión con la base de datos");
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtradas.setPredicate(orden -> criterio.isEmpty()
                || orden.getCodigo().toLowerCase().contains(criterio)
                || orden.getOrganizacion().getNombre().toLowerCase().contains(criterio));
        actualizarContador();
    }

    private void actualizarContador() {
        lblEstado.setText("Mostrando " + filtradas.size() + " de " + ordenes.size() + " solicitud(es)");
    }

    // ---------------------------------------------------------- Eventos

    @FXML
    private void onLimpiar() {
        txtBusqueda.clear();
    }

    @FXML
    private void onActualizar() {
        cargarDatos();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenDigitalizacion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.info("Editar solicitud", "Seleccione una solicitud de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenDigitalizacion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.info("Eliminar solicitud", "Seleccione una solicitud de la tabla para eliminarla.");
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar solicitud",
                "¿Desea eliminar la solicitud " + seleccionada.getCodigo() + " de "
                        + seleccionada.getOrganizacion().getNombre() + "?\nEsta acción no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            repository.eliminarOrden(seleccionada.getCodigo());
            cargarDatos(); // la tabla se actualiza solo después de confirmar la persistencia
            Alertas.info("Solicitud eliminada", "La solicitud " + seleccionada.getCodigo() + " fue eliminada.");
        } catch (PersistenciaException e) {
            Alertas.error("No se pudo eliminar", e.getMessage());
        }
    }


    private void abrirFormulario(OrdenDigitalizacion orden) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/duoc/cl/archivoseguro/view/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.configurar(repository, orden); // transferencia de datos entre controladores

            Stage ventana = new Stage();
            ventana.initOwner(tablaOrdenes.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(orden == null ? "Registrar solicitud" : "Editar solicitud " + orden.getCodigo());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                cargarDatos();
            }
        } catch (IOException e) {
            Alertas.error("Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}
