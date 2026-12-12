package cl.duoc.embotelladora;


import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.Repositorio.RepositorioProducto;
import cl.duoc.embotelladora.Repositorio.RepositorioCliente;
import cl.duoc.embotelladora.Repositorio.RepositorioDespacho;
import cl.duoc.embotelladora.modelo.Cliente;
import cl.duoc.embotelladora.modelo.Despacho;
import cl.duoc.embotelladora.modelo.DetalleDespacho;
import cl.duoc.embotelladora.service.ProductoService;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.DatePicker;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HelloController {
    @FXML private StackPane contenido;
    @FXML private ScrollPane vistaRegistro;
    @FXML private VBox vistaListado;
    @FXML private VBox vistaProduccion;
    @FXML private ComboBox<String> tipoProducto;
    @FXML private TextField codigo;
    @FXML private TextField nombre;
    @FXML private TextField precioUnitario;
    @FXML private TextField stockInicial;
    @FXML private TextField volumenMl;
    @FXML private VBox datosCarbonatada;
    @FXML private VBox datosNatural;
    @FXML private VBox datosAgua;
    @FXML private TextField nivelGasificacion;
    @FXML private TextField sabor;
    @FXML private TextField porcentajeFruta;
    @FXML private CheckBox contieneConservantes;
    @FXML private ComboBox<String> tipoAgua;
    @FXML private TextField origen;
    @FXML private Label mensajeRegistro;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private Label mensajeTabla;
    @FXML private TableColumn<Producto, String> columnaCodigo;
    @FXML private TableColumn<Producto, String> columnaNombre;
    @FXML private TableColumn<Producto, String> columnaTipo;
    @FXML private TableColumn<Producto, Double> columnaPrecio;
    @FXML private TableColumn<Producto, Integer> columnaStock;
    @FXML private TableColumn<Producto, Integer> columnaVolumen;


    private final RepositorioProducto repositorio = new RepositorioProducto();
    private final RepositorioCliente clientes = new RepositorioCliente();
    private final RepositorioDespacho despachos = new RepositorioDespacho();
    private List<Despacho> listaDespachos = List.of();
    private final ProductoService servicio = new ProductoService(repositorio);

    @FXML
    private void initialize() {
        configurarRegistro();
        configurarListado();
        configurarOperaciones();
        ejecutar(mensajeRegistro, this::recargarDatos);
    }

    @FXML
    private void abrirRegistroProducto() {
        mostrar(vistaRegistro);
    }

    @FXML
    private void abrirListadoProductos() {
        mostrar(vistaListado);
        try {
            recargarDatos();
            mensajeTabla.setText(tablaProductos.getItems().isEmpty() ? "Aún no hay productos registrados." : "");
        } catch (SQLException error) {
            tablaProductos.getItems().clear();
            mensajeTabla.setText("No se pudieron cargar los productos. " + error.getMessage());
        }
    }

    @FXML
    private void abrirProduccion() {
        mostrar(vistaProduccion);
    }

    @FXML
    private void salir() {
        Platform.exit();
    }

    private void mostrar(Node vista) {
        for (Node panel : contenido.getChildren()) {
            panel.setVisible(panel == vista);
            panel.setManaged(panel == vista);
        }
    }

    private void configurarRegistro() {
        datosCarbonatada.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Bebida carbonatada"));
        datosNatural.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Bebida natural"));
        datosAgua.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Agua embotellada"));
        datosCarbonatada.managedProperty().bind(datosCarbonatada.visibleProperty());
        datosNatural.managedProperty().bind(datosNatural.visibleProperty());
        datosAgua.managedProperty().bind(datosAgua.visibleProperty());
    }


    private void configurarListado() {
        columnaCodigo.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getCodigo()));
        columnaNombre.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getNombre()));
        columnaTipo.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(nombreTipo(fila.getValue())));
        columnaPrecio.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getPrecioUnitario()));
        columnaStock.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getStock()));
        columnaVolumen.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getVolumenMl()));
    }

    @FXML
    private void registrar() {
        try {
            servicio.registrar(leerProducto());
            limpiarFormulario();
            mensajeRegistro.setText("Producto registrado.");
            recargarDatos();
        } catch (RuntimeException error) {
            mensajeRegistro.setText(error.getMessage());
        } catch (SQLException error) {
            mensajeRegistro.setText("No se pudo guardar el producto. " + error.getMessage());
        }
    }

    private Producto leerProducto() {
        String tipo = tipoProducto.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona un tipo de producto.");
        }
        String codigoProducto = requerido(codigo, "el código");
        String nombreProducto = requerido(nombre, "el nombre");
        double precio = decimal(precioUnitario, "el precio unitario");
        int stock = entero(stockInicial, "el stock inicial");
        int volumen = entero(volumenMl, "el volumen");
        switch (tipo) {
            case "Bebida carbonatada":
                return new BebidaCarbonatada(codigoProducto, nombreProducto, precio, stock, volumen,
                        decimal(nivelGasificacion, "el nivel de gasificación"), requerido(sabor, "el sabor"));
            case "Bebida natural":
                double fruta = decimal(porcentajeFruta, "el porcentaje de fruta");
                if (fruta < 0 || fruta > 100) {
                    throw new IllegalArgumentException("El porcentaje de fruta debe estar entre 0 y 100.");
                }
                return new BebidaNatural(codigoProducto, nombreProducto, precio, stock, volumen,
                        fruta, contieneConservantes.isSelected());
            case "Agua embotellada":
                String agua = tipoAgua.getValue();
                if (agua == null) {
                    throw new IllegalArgumentException("Selecciona un tipo de agua.");
                }
                return new AguaEmbotellada(codigoProducto, nombreProducto, precio, stock, volumen,
                        requerido(origen, "el origen"), agua);
            default:
                throw new IllegalArgumentException("Selecciona un tipo de producto válido.");
        }
    }

    private String requerido(TextField campo, String nombreCampo) {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Ingresa " + nombreCampo + ".");
        }
        return valor;
    }

    private double decimal(TextField campo, String nombreCampo) {
        try {
            double valor = Double.parseDouble(requerido(campo, nombreCampo).replace(',', '.'));
            if (Double.isFinite(valor)) {
                return valor;
            }
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ingresa un número válido para " + nombreCampo + ".");
        }
        throw new IllegalArgumentException("Ingresa un número válido para " + nombreCampo + ".");
    }

    private int entero(TextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(requerido(campo, nombreCampo));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ingresa un número entero para " + nombreCampo + ".");
        }
    }

    private void limpiarFormulario() {
        codigo.clear();
        nombre.clear();
        precioUnitario.clear();
        stockInicial.clear();
        volumenMl.clear();
        nivelGasificacion.clear();
        sabor.clear();
        porcentajeFruta.clear();
        contieneConservantes.setSelected(false);
        tipoAgua.setValue(null);
        origen.clear();
        tipoProducto.setValue(null);
        tipoProducto.requestFocus();
    }

    private String nombreTipo(Producto producto) {
        if (producto instanceof BebidaCarbonatada) {
            return "Bebida carbonatada";
        }
        if (producto instanceof BebidaNatural) {
            return "Bebida natural";
        }
        if (producto instanceof AguaEmbotellada) {
            return "Agua embotellada";
        }
        return producto.getClass().getSimpleName();
    }
    @FXML private ComboBox<String> productoProduccion;
    @FXML private TextField cantidadProduccion;
    @FXML private Label mensajeProduccion;
    @FXML private TextField codigoInventario;
    @FXML private TableView<Producto> tablaInventario;
    @FXML private TableColumn<Producto, String> colInventarioCodigo, colInventarioProducto;
    @FXML private TableColumn<Producto, Integer> colInventarioStock;
    @FXML private Label mensajeInventario;
    @FXML private ComboBox<Producto> productoEdicion;
    @FXML private TextField nombreEdicion, precioEdicion, volumenEdicion;
    @FXML private Label mensajeEdicionProducto;

    @FXML private TextField rutCliente, nombreCliente, direccionCliente, telefonoCliente;
    @FXML private Label mensajeCliente;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colClienteRut, colClienteNombre, colClienteDireccion, colClienteTelefono;

    @FXML private ComboBox<String> clienteDespacho, despachoParaAgregar, productoDespacho, despachoParaConfirmar, despachoDetalle;
    @FXML private TextField numeroDespacho, cantidadDespacho, filtroDespacho;
    @FXML private DatePicker fechaDespacho;
    @FXML private Label mensajeCrearDespacho, mensajeAgregarDespacho, mensajeConfirmarDespacho;
    @FXML private Label unidadesConfirmacion, montoConfirmacion, mensajeHistorialDespachos;
    @FXML private Label unidadesDetalle, montoDetalle, mensajeDetalle;
    @FXML private TableView<DetalleDespacho> tablaProductosDespacho, tablaConfirmarDespacho, tablaDetalleDespacho;
    @FXML private TableColumn<DetalleDespacho, String> colAgregarProducto, colConfirmarProducto, colDetalleProducto;
    @FXML private TableColumn<DetalleDespacho, Integer> colAgregarCantidad, colConfirmarCantidad, colConfirmarStock, colDetalleCantidad;
    @FXML private TableColumn<DetalleDespacho, Double> colAgregarSubtotal, colDetallePrecio, colDetalleSubtotal;
    @FXML private TableView<Despacho> tablaHistorial;
    @FXML private TableColumn<Despacho, String> colHistorialNumero, colHistorialFecha, colHistorialCliente, colHistorialEstado;
    @FXML private TableColumn<Despacho, Double> colHistorialMonto;

    private void configurarOperaciones() {
        colInventarioCodigo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCodigo()));
        colInventarioProducto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getNombre()));
        colInventarioStock.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getStock()));
        codigoInventario.textProperty().addListener((obs, antes, ahora) -> filtrarInventario());
        productoEdicion.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Producto p) { return p == null ? "" : p.getCodigo() + " - " + p.getNombre(); }
            @Override public Producto fromString(String s) { throw new UnsupportedOperationException(); }
        });
        productoEdicion.valueProperty().addListener((obs, antes, p) -> {
            if (p != null) {
                nombreEdicion.setText(p.getNombre());
                precioEdicion.setText(String.valueOf(p.getPrecioUnitario()));
                volumenEdicion.setText(String.valueOf(p.getVolumenMl()));
            }
        });
        colClienteRut.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getRut()));
        colClienteNombre.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getNombre()));
        colClienteDireccion.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getDireccion()));
        colClienteTelefono.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getTelefono()));
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antes, c) -> {
            if (c != null) {
                rutCliente.setText(c.getRut());
                nombreCliente.setText(c.getNombre());
                direccionCliente.setText(c.getDireccion());
                telefonoCliente.setText(c.getTelefono());
            }
        });
        configurarColumnasDespacho();
        fechaDespacho.setValue(LocalDate.now());
        filtroDespacho.textProperty().addListener((obs, antes, ahora) -> filtrarHistorial());
        despachoParaAgregar.valueProperty().addListener((obs, antes, ahora) -> mostrarLineas());
        despachoParaConfirmar.valueProperty().addListener((obs, antes, ahora) -> mostrarLineas());
        despachoDetalle.valueProperty().addListener((obs, antes, ahora) -> mostrarLineas());
    }

    private void configurarColumnasDespacho() {
        colAgregarProducto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getProducto().getNombre()));
        colAgregarCantidad.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCantidad()));
        colAgregarSubtotal.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularSubtotal()));
        colConfirmarProducto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getProducto().getNombre()));
        colConfirmarCantidad.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCantidad()));
        colConfirmarStock.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getProducto().getStock()));
        colHistorialNumero.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getNumeroDespacho()));
        colHistorialFecha.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getFecha().toString()));
        colHistorialCliente.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCliente().getNombre()));
        colHistorialEstado.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getEstado().name()));
        colHistorialMonto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularTotal()));
        colDetalleProducto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getProducto().getNombre()));
        colDetalleCantidad.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCantidad()));
        colDetallePrecio.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getPrecioUnitario()));
        colDetalleSubtotal.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularSubtotal()));
    }

    private void recargarDatos() throws SQLException {
        List<Producto> productos = repositorio.listarProductos();
        tablaProductos.getItems().setAll(productos);
        productoEdicion.getItems().setAll(productos);
        List<String> codigos = productos.stream().map(Producto::getCodigo).toList();
        actualizarOpciones(productoProduccion, codigos);
        actualizarOpciones(productoDespacho, codigos);
        filtrarInventario();

        List<Cliente> listaClientes = clientes.listar();
        tablaClientes.getItems().setAll(listaClientes);
        actualizarOpciones(clienteDespacho, listaClientes.stream().map(Cliente::getRut).toList());
        listaDespachos = despachos.listar();
        List<String> pendientes = listaDespachos.stream()
                .filter(d -> d.getEstado() == Despacho.EstadoDespacho.PENDIENTE)
                .map(Despacho::getNumeroDespacho).toList();
        actualizarOpciones(despachoParaAgregar, pendientes);
        actualizarOpciones(despachoParaConfirmar, pendientes);
        actualizarOpciones(despachoDetalle, listaDespachos.stream().map(Despacho::getNumeroDespacho).toList());
        filtrarHistorial();
        mostrarLineas();
    }

    private void actualizarOpciones(ComboBox<String> selector, List<String> opciones) {
        String elegido = selector.getValue();
        selector.getItems().setAll(opciones);
        selector.setValue(elegido != null && opciones.contains(elegido) ? elegido : null);
    }

    private void filtrarInventario() {
        String filtro = codigoInventario.getText().trim().toLowerCase(Locale.ROOT);
        tablaInventario.getItems().setAll(tablaProductos.getItems().stream()
                .filter(p -> p.getCodigo().toLowerCase(Locale.ROOT).contains(filtro)
                        || p.getNombre().toLowerCase(Locale.ROOT).contains(filtro)).toList());
    }

    private void filtrarHistorial() {
        String filtro = filtroDespacho.getText().trim().toLowerCase(Locale.ROOT);
        tablaHistorial.getItems().setAll(listaDespachos.stream()
                .filter(d -> d.getNumeroDespacho().toLowerCase(Locale.ROOT).contains(filtro)
                        || d.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(filtro)).toList());
    }

    private Despacho buscarDespacho(String numero) {
        for (Despacho d : listaDespachos) {
            if (d.getNumeroDespacho().equals(numero)) return d;
        }
        return null;
    }

    private void mostrarLineas() {
        Despacho agregar = buscarDespacho(despachoParaAgregar.getValue());
        Despacho confirmar = buscarDespacho(despachoParaConfirmar.getValue());
        Despacho detalle = buscarDespacho(despachoDetalle.getValue());
        tablaProductosDespacho.getItems().setAll(agregar == null ? List.of() : agregar.getDetalles());
        tablaConfirmarDespacho.getItems().setAll(confirmar == null ? List.of() : confirmar.getDetalles());
        tablaDetalleDespacho.getItems().setAll(detalle == null ? List.of() : detalle.getDetalles());
        unidadesConfirmacion.setText("Total de unidades: " + (confirmar == null ? "—" : confirmar.calcularTotalUnidades()));
        montoConfirmacion.setText("Monto total: " + (confirmar == null ? "—" : confirmar.calcularTotal()));
        unidadesDetalle.setText("Total de unidades: " + (detalle == null ? "—" : detalle.calcularTotalUnidades()));
        montoDetalle.setText("Monto total: " + (detalle == null ? "—" : detalle.calcularTotal()));
    }

    @FunctionalInterface
    private interface Operacion {
        void ejecutar() throws SQLException;
    }

    private void ejecutar(Label mensaje, Operacion accion) {
        try {
            mensaje.setText("");
            accion.ejecutar();
        } catch (SQLException | RuntimeException e) {
            mensaje.setText(e.getMessage());
        }
    }

    private String seleccionado(ComboBox<String> selector, String dato) {
        String valor = selector.getValue();
        if (valor == null) throw new IllegalArgumentException("Selecciona " + dato + ".");
        return valor;
    }

    private Producto productoEditar() {
        Producto p = productoEdicion.getValue();
        if (p == null) throw new IllegalArgumentException("Selecciona un producto.");
        return p;
    }

    private Cliente leerCliente() {
        if (rutCliente.getText().length() >= 10){
            throw new IllegalArgumentException("Rut supera el límite de caracteres");
        }else {
            return new Cliente(requerido(rutCliente, "el RUT"), requerido(nombreCliente, "el nombre"),
                    requerido(direccionCliente, "la dirección"), requerido(telefonoCliente, "el teléfono"));
        }
    }

    @FXML private void registrarProduccion() {
        ejecutar(mensajeProduccion, () -> {
            repositorio.agregarStock(seleccionado(productoProduccion, "un producto"), entero(cantidadProduccion, "la cantidad"));
            recargarDatos();
            cantidadProduccion.clear();
            mensajeProduccion.setText("Producción registrada.");
        });
    }

    @FXML private void consultarInventario() {
        ejecutar(mensajeInventario, () -> {
            String codigo = requerido(codigoInventario, "el código");
            int stock = repositorio.consultarStock(codigo);
            recargarDatos();
            mensajeInventario.setText("Stock de " + codigo + ": " + stock);
        });
    }

    @FXML private void limpiar() {
        ejecutar(mensajeInventario, () -> {
            codigoInventario.clear();
            recargarDatos();
        });
    }

    @FXML private void actualizarProducto() {
        ejecutar(mensajeEdicionProducto, () -> {
            repositorio.actualizar(productoEditar().getCodigo(), requerido(nombreEdicion, "el nombre"),
                    decimal(precioEdicion, "el precio"), entero(volumenEdicion, "el volumen"));
            recargarDatos();
            mensajeEdicionProducto.setText("Producto actualizado.");
        });
    }

    @FXML private void eliminarProducto() {
        ejecutar(mensajeEdicionProducto, () -> {
            repositorio.eliminar(productoEditar().getCodigo());
            recargarDatos();
            mensajeEdicionProducto.setText("Producto eliminado.");
        });
    }

    @FXML private void registrarCliente() {
        ejecutar(mensajeCliente, () -> {
            clientes.registrar(leerCliente());
            recargarDatos();
            limpiarCliente();
            mensajeCliente.setText("Cliente registrado.");
        });
    }

    @FXML private void actualizarCliente() {
        ejecutar(mensajeCliente, () -> {
            clientes.actualizar(leerCliente());
            recargarDatos();
            mensajeCliente.setText("Cliente actualizado.");
        });
    }

    @FXML private void eliminarCliente() {
        ejecutar(mensajeCliente, () -> {
            clientes.eliminar(requerido(rutCliente, "el RUT"));
            recargarDatos();
            limpiarCliente();
            mensajeCliente.setText("Cliente eliminado.");
        });
    }

    @FXML private void limpiarCliente() {
        tablaClientes.getSelectionModel().clearSelection();
        rutCliente.clear();
        nombreCliente.clear();
        direccionCliente.clear();
        telefonoCliente.clear();
    }

    @FXML private void crearDespacho() {
        ejecutar(mensajeCrearDespacho, () -> {
            String numero = requerido(numeroDespacho, "el número de despacho");
            despachos.crear(numero, fechaDespacho.getValue(), seleccionado(clienteDespacho, "un cliente"));
            recargarDatos();
            despachoParaAgregar.setValue(numero);
            numeroDespacho.clear();
            mensajeCrearDespacho.setText("Despacho creado como pendiente.");
        });
    }

    @FXML private void agregarProductoDespacho() {
        ejecutar(mensajeAgregarDespacho, () -> {
            despachos.agregarProducto(seleccionado(despachoParaAgregar, "un despacho"),
                    seleccionado(productoDespacho, "un producto"), entero(cantidadDespacho, "la cantidad"));
            recargarDatos();
            cantidadDespacho.clear();
            mensajeAgregarDespacho.setText("Producto agregado.");
        });
    }

    @FXML private void quitarProductoDespacho() {
        ejecutar(mensajeAgregarDespacho, () -> {
            DetalleDespacho detalle = tablaProductosDespacho.getSelectionModel().getSelectedItem();
            if (detalle == null) throw new IllegalArgumentException("Selecciona una línea del despacho.");
            despachos.quitarProducto(seleccionado(despachoParaAgregar, "un despacho"), detalle.getProducto().getCodigo());
            recargarDatos();
            mensajeAgregarDespacho.setText("Producto quitado.");
        });
    }

    @FXML private void confirmarDespacho() {
        ejecutar(mensajeConfirmarDespacho, () -> {
            String numero = seleccionado(despachoParaConfirmar, "un despacho");
            despachos.confirmar(numero);
            recargarDatos();
            despachoDetalle.setValue(numero);
            mensajeConfirmarDespacho.setText("Despacho confirmado y stock actualizado.");
        });
    }

    @FXML private void cancelarDespacho() {
        ejecutar(mensajeConfirmarDespacho, () -> {
            despachos.cancelar(seleccionado(despachoParaConfirmar, "un despacho"));
            recargarDatos();
            mensajeConfirmarDespacho.setText("Despacho cancelado.");
        });
    }

    @FXML private void buscarDespachos() {
        ejecutar(mensajeHistorialDespachos, this::recargarDatos);
    }

    @FXML private void consultarDetalle() {
        ejecutar(mensajeDetalle, () -> {
            seleccionado(despachoDetalle, "un despacho");
            recargarDatos();
            mostrarLineas();
        });
    }

    @FXML private void abrirVentanaDetalle() {
        Despacho despacho = buscarDespacho(despachoDetalle.getValue());
        if (despacho == null) despacho = tablaHistorial.getSelectionModel().getSelectedItem();
        if (despacho == null) {
            mensajeDetalle.setText("Selecciona un despacho.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(HelloController.class.getResource("detalle-despacho.fxml"));
            Scene escena = new Scene(loader.load());
            DetalleController controlador = loader.getController();
            controlador.mostrar(despacho);
            Stage ventana = new Stage();
            ventana.initOwner(tablaDetalleDespacho.getScene().getWindow());
            ventana.setTitle("Detalle de despacho");
            ventana.setScene(escena);
            ventana.show();
        } catch (IOException e) {
            mensajeDetalle.setText("No se pudo abrir el detalle: " + e.getMessage());
        }
    }
}
