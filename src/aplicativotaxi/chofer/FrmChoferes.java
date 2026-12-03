package aplicativotaxi.chofer;

import aplicativotaxi.enums.RolUsuarios;
import aplicativotaxi.enums.TipoVehiculo;
import aplicativotaxi.genericas.Paginador;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Oliver Cavsa
 */
public class FrmChoferes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmChoferes.class.getName());

    private final IChoferServicio servicio = new ChoferServicio();
    
        private final Paginador<Chofer> paginador = new Paginador<>();

    public FrmChoferes() {
        initComponents();
        prepararPaginacion();
        aplicarFiltros();
        configurarSeleccionPasajero();
        
        txtBuscarNombre.getDocument().addDocumentListener(
        new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                aplicarFiltros();
            }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                aplicarFiltros();
            }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                aplicarFiltros();
            }
        }
    );
    
    }

    private void mostrarResultados(List<Chofer> lista) {
        DefaultTableModel modelo = (DefaultTableModel) tblChoferes.getModel();
        modelo.setRowCount(0);

        for (Chofer chofer : lista) {
            Vehiculo vehiculo = chofer.getVehiculo();

        modelo.addRow(new Object[]{
            chofer.getCodigo(),
            chofer.getNombres() + " " + chofer.getApellidos(),
            chofer.getTelefono(),
            chofer.isDisponible(),      
            chofer.getCalificacion(),
            vehiculo == null ? "—" : vehiculo.getPlaca(),
            vehiculo == null ? "Sin vehículo"
                    : vehiculo.getMarca() + " " + vehiculo.getModelo()
        });
        }
    }
    // -----PASO 6----
private void configurarSeleccionPasajero() {
    tblChoferes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    tblChoferes.setDefaultEditor(String.class, null);

    tblChoferes.getSelectionModel().addListSelectionListener(evento -> {
        if (!evento.getValueIsAdjusting()) {
            cargarPasajeroSeleccionado();
        }
    });
}

private void cargarPasajeroSeleccionado() {
    int filaVista = tblChoferes.getSelectedRow();
    txtCodigo.setEditable(filaVista < 0);

    if (filaVista < 0) {
        return;
    }

    int fila = tblChoferes.convertRowIndexToModel(filaVista);
    var modelo = tblChoferes.getModel();

   String codigo = (String) tblChoferes.getModel().getValueAt(fila, 0);
    Chofer chofer = servicio.buscar(codigo);
    if (chofer == null) {
        return;
    }

    txtCodigo.setText(chofer.getCodigo());
    txtNombres.setText(chofer.getNombres());
    txtApellidos.setText(chofer.getApellidos());
    txtTelefono.setText(chofer.getTelefono());
    txtCorreo.setText(chofer.getCorreo());
    txtContrasena.setText("");
    cboIsDisponible.setSelectedItem(chofer.isDisponible() ? "SI" : "No");
    txtCalificacion.setText(chofer.getCalificacion() == null
            ? "" : chofer.getCalificacion().toString());

    Vehiculo vehiculo = chofer.getVehiculo();
    txtPlaca.setText(vehiculo == null ? "" : vehiculo.getPlaca());
    txtMarca.setText(vehiculo == null ? "" : vehiculo.getMarca());
    txtModelo.setText(vehiculo == null ? "" : vehiculo.getModelo());
    txtColor.setText(vehiculo == null ? "" : vehiculo.getColor());
    txtTipo.setText(vehiculo == null ? "" : vehiculo.getTipo().name());
}
private void aplicarFiltros() {

    // Protección durante la inicialización del formulario
    if (txtBuscarNombre == null || chkInvertir == null
            || tblChoferes == null || cboOrdenar == null) {
        return;
    }

    String opcion = (String) cboOrdenar.getSelectedItem();

    if (opcion == null) {
        return;
    }

    // SEMANA 12: ORDENAMIENTO
    List<Chofer> lista = new ArrayList<>(switch (opcion) {
        case "Apellidos A-Z" ->
            servicio.ordenarPorApellidos(false);

        case "Nombres A-Z" ->
            servicio.ordenarPorNombre();
        case "Estado disponible" ->
            servicio.ordenarPorEstado(true);
        case "Estado no disponible" ->
            servicio.ordenarPorEstado(false);
        default ->
            servicio.ordenarPorApellidos(false);
    });

    // SEMANA 12: BÚSQUEDA POR NOMBRE
    String texto = txtBuscarNombre.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

    lista.removeIf(p ->
            !p.getNombres().toLowerCase(Locale.ROOT).contains(texto));

    // SEMANA 12: INVERTIR LISTA
    if (chkInvertir.isSelected()) {
        lista = new ArrayList<>(lista.reversed());
    }

    // SEMANA 13: PAGINACIÓN GENÉRICA
    cargarEnPaginador(lista);
}

private void prepararPaginacion() {
    cboFilasPagina.setSelectedItem("15");
    paginador.establecerFilasPorPagina(15);
}

private void cargarEnPaginador(java.util.List<Chofer> lista) {
    paginador.establecerDatos(lista);
    mostrarPagina();
}
private void mostrarPagina() {
    mostrarResultados(paginador.obtenerPagina());

    lblPaginaActual.setText("Página " + paginador.getPaginaActual()
            + " de " + paginador.getTotalPaginas());

    lblTotalRegistros.setText("Total: "
            + paginador.getTotalRegistros() + " choferes");

    btnPaginaPrimera.setEnabled(paginador.hayAnterior());
    btnPaginaAnterior.setEnabled(paginador.hayAnterior());
    btnPaginaSiguiente.setEnabled(paginador.haySiguiente());
    btnPaginaUltima.setEnabled(paginador.haySiguiente());
}

private void actualizarTabla() {
    aplicarFiltros();
}

private Vehiculo leerVehiculo(String codigoChofer) {
    String placa = txtPlaca.getText().strip().toUpperCase(Locale.ROOT);
    String marca = txtMarca.getText().strip();
    String modelo = txtModelo.getText().strip();
    String color = txtColor.getText().strip();
    String textoTipo = txtTipo.getText().strip().toUpperCase(Locale.ROOT);

    if (placa.isEmpty() || marca.isEmpty() || modelo.isEmpty()
            || color.isEmpty() || textoTipo.isEmpty()) {
        throw new IllegalArgumentException("Completa los datos del vehículo.");
    }

    TipoVehiculo tipo;
    try {
        tipo = TipoVehiculo.valueOf(textoTipo);
    } catch (IllegalArgumentException ex) {
        throw new IllegalArgumentException("Ingresa AUTO, MOTO o CAMIONETA.");
    }

    return new Vehiculo(placa, codigoChofer, marca, modelo, color, tipo);
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlDatos = new javax.swing.JPanel();
        txtCorreo = new javax.swing.JTextField();
        lblContrasena = new javax.swing.JLabel();
        txtContrasena = new javax.swing.JTextField();
        lblDatosPasajero = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        lblNombres = new javax.swing.JLabel();
        lblApellidos = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        txtApellidos = new javax.swing.JTextField();
        lblTelefono = new javax.swing.JLabel();
        lblCorreo = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        lblCalificacion = new javax.swing.JLabel();
        txtCalificacion = new javax.swing.JTextField();
        lblIsDisponible = new javax.swing.JLabel();
        cboIsDisponible = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        lblFilasPagina = new javax.swing.JLabel();
        cboFilasPagina = new javax.swing.JComboBox<>();
        btnPaginaPrimera = new javax.swing.JButton();
        btnPaginaAnterior = new javax.swing.JButton();
        btnPaginaSiguiente = new javax.swing.JButton();
        btnPaginaUltima = new javax.swing.JButton();
        lblTotalRegistros = new javax.swing.JLabel();
        lblPaginaActual = new javax.swing.JLabel();
        pnlHerramientas = new javax.swing.JPanel();
        txtBuscarNombre = new javax.swing.JTextField();
        lblBuscarNombre = new javax.swing.JLabel();
        btnPrimero = new javax.swing.JButton();
        btnUltimo = new javax.swing.JButton();
        cboOrdenar = new javax.swing.JComboBox<>();
        lblOrdenarPor = new javax.swing.JLabel();
        btnIterator = new javax.swing.JButton();
        chkInvertir = new javax.swing.JCheckBox();
        lblTitulo = new javax.swing.JLabel();
        pnlDatos1 = new javax.swing.JPanel();
        lblColor = new javax.swing.JLabel();
        txtColor = new javax.swing.JTextField();
        lblDatosVehiculo = new javax.swing.JLabel();
        txtPlaca = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        lblMarca = new javax.swing.JLabel();
        txtTipo = new javax.swing.JTextField();
        txtMarca = new javax.swing.JTextField();
        lblModelo = new javax.swing.JLabel();
        txtModelo = new javax.swing.JTextField();
        lblPlaca = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnListar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnRegistrar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChoferes = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlDatos.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        txtCorreo.addActionListener(this::txtCorreoActionPerformed);

        lblContrasena.setText("Contraseña");

        txtContrasena.addActionListener(this::txtContrasenaActionPerformed);

        lblDatosPasajero.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDatosPasajero.setText("Datos del chofer");

        txtCodigo.addActionListener(this::txtCodigoActionPerformed);

        lblNombres.setText("Nombres");

        lblApellidos.setText("Apellidos");

        lblTelefono.setText("Telefono");

        lblCorreo.setText("Correo");

        txtTelefono.addActionListener(this::txtTelefonoActionPerformed);

        jLabel1.setText("Código");

        lblCalificacion.setText("Calificacion");

        txtCalificacion.addActionListener(this::txtCalificacionActionPerformed);

        lblIsDisponible.setText("Disponible");

        cboIsDisponible.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SI", "No" }));

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblDatosPasajero))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlDatosLayout.createSequentialGroup()
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblApellidos)
                                    .addComponent(lblContrasena)
                                    .addComponent(lblCalificacion))
                                .addGap(22, 22, 22)
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtApellidos)
                                    .addComponent(txtContrasena)
                                    .addComponent(txtCodigo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                                    .addComponent(txtCalificacion))
                                .addGap(14, 14, 14)
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosLayout.createSequentialGroup()
                                            .addComponent(lblNombres)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlDatosLayout.createSequentialGroup()
                                                .addComponent(lblIsDisponible)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(cboIsDisponible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlDatosLayout.createSequentialGroup()
                                                .addComponent(lblCorreo)
                                                .addGap(18, 18, 18)
                                                .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                    .addGroup(pnlDatosLayout.createSequentialGroup()
                                        .addComponent(lblTelefono)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addComponent(jLabel1))))
                .addContainerGap(43, Short.MAX_VALUE))
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDatosPasajero)
                .addGap(18, 18, 18)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombres)
                    .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addGap(21, 21, 21)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblApellidos)
                    .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtApellidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblTelefono)
                        .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblContrasena)
                    .addComponent(txtContrasena, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCorreo)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCalificacion)
                    .addComponent(txtCalificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblIsDisponible)
                    .addComponent(cboIsDisponible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Paginación Genérica"));

        lblFilasPagina.setText("Filas por página");

        cboFilasPagina.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "15", "20", "5" }));
        cboFilasPagina.addActionListener(this::cboFilasPaginaActionPerformed);

        btnPaginaPrimera.setText("|< Primera");
        btnPaginaPrimera.addActionListener(this::btnPaginaPrimeraActionPerformed);

        btnPaginaAnterior.setText("< Anterior");
        btnPaginaAnterior.addActionListener(this::btnPaginaAnteriorActionPerformed);

        btnPaginaSiguiente.setText("Siguiente >");
        btnPaginaSiguiente.addActionListener(this::btnPaginaSiguienteActionPerformed);

        btnPaginaUltima.setText("Última >|");
        btnPaginaUltima.addActionListener(this::btnPaginaUltimaActionPerformed);

        lblTotalRegistros.setText("Total: 0 pasajeros");

        lblPaginaActual.setText("Página 0 de 0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnPaginaPrimera, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnPaginaAnterior, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnPaginaSiguiente, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblFilasPagina)
                                .addGap(18, 18, 18)
                                .addComponent(cboFilasPagina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTotalRegistros, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPaginaUltima, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(263, 263, 263)
                        .addComponent(lblPaginaActual, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(27, 43, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilasPagina)
                    .addComponent(cboFilasPagina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotalRegistros))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPaginaPrimera)
                    .addComponent(btnPaginaAnterior)
                    .addComponent(btnPaginaSiguiente)
                    .addComponent(btnPaginaUltima))
                .addGap(18, 18, 18)
                .addComponent(lblPaginaActual)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlHerramientas.setBorder(javax.swing.BorderFactory.createTitledBorder("Herramientas"));

        lblBuscarNombre.setText("Buscar por nombre");

        btnPrimero.setText("« Primero");
        btnPrimero.addActionListener(this::btnPrimeroActionPerformed);

        btnUltimo.setText("Último »");
        btnUltimo.addActionListener(this::btnUltimoActionPerformed);

        cboOrdenar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nombres A-Z", "Apellidos A-Z", "Estado Disponible", "Estado no disponible" }));
        cboOrdenar.addActionListener(this::cboOrdenarActionPerformed);

        lblOrdenarPor.setText("Ordenar por");

        btnIterator.setText("Iterator");
        btnIterator.addActionListener(this::btnIteratorActionPerformed);

        chkInvertir.setText("Invertir lista");
        chkInvertir.addActionListener(this::chkInvertirActionPerformed);

        javax.swing.GroupLayout pnlHerramientasLayout = new javax.swing.GroupLayout(pnlHerramientas);
        pnlHerramientas.setLayout(pnlHerramientasLayout);
        pnlHerramientasLayout.setHorizontalGroup(
            pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHerramientasLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblBuscarNombre)
                    .addComponent(txtBuscarNombre)
                    .addComponent(btnPrimero, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE))
                .addGap(8, 8, 8)
                .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHerramientasLayout.createSequentialGroup()
                        .addComponent(lblOrdenarPor)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlHerramientasLayout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cboOrdenar, 0, 169, Short.MAX_VALUE)
                            .addComponent(btnUltimo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(34, 34, 34)
                        .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnIterator, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(chkInvertir, javax.swing.GroupLayout.DEFAULT_SIZE, 86, Short.MAX_VALUE))
                        .addGap(31, 31, 31))))
        );
        pnlHerramientasLayout.setVerticalGroup(
            pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHerramientasLayout.createSequentialGroup()
                .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscarNombre)
                    .addComponent(lblOrdenarPor))
                .addGap(4, 4, 4)
                .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboOrdenar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkInvertir))
                .addGap(18, 18, 18)
                .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrimero)
                    .addComponent(btnUltimo)
                    .addComponent(btnIterator))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        lblTitulo.setBackground(new java.awt.Color(0, 153, 153));
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("Chofer y vehículo");
        lblTitulo.setOpaque(true);

        pnlDatos1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        lblColor.setText("Color");

        txtColor.addActionListener(this::txtColorActionPerformed);

        lblDatosVehiculo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDatosVehiculo.setText("Datos del vehiculo");

        txtPlaca.addActionListener(this::txtPlacaActionPerformed);

        lblTipo.setText("Tipo");

        lblMarca.setText("Marca");

        lblModelo.setText("Modelo");

        txtModelo.addActionListener(this::txtModeloActionPerformed);

        lblPlaca.setText("Placa");

        javax.swing.GroupLayout pnlDatos1Layout = new javax.swing.GroupLayout(pnlDatos1);
        pnlDatos1.setLayout(pnlDatos1Layout);
        pnlDatos1Layout.setHorizontalGroup(
            pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatos1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatos1Layout.createSequentialGroup()
                        .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMarca)
                            .addComponent(lblColor))
                        .addGap(51, 51, 51)
                        .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtMarca)
                            .addComponent(txtColor)
                            .addComponent(txtPlaca, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)))
                    .addComponent(lblPlaca))
                .addGap(18, 18, 18)
                .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblModelo)
                    .addComponent(lblTipo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(24, Short.MAX_VALUE))
            .addGroup(pnlDatos1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDatosVehiculo)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlDatos1Layout.setVerticalGroup(
            pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatos1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDatosVehiculo)
                .addGap(18, 18, 18)
                .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTipo)
                    .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPlaca))
                .addGap(21, 21, 21)
                .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMarca)
                    .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtMarca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblModelo)
                        .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(pnlDatos1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblColor)
                    .addComponent(txtColor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnListar.setText("Listar");
        btnListar.addActionListener(this::btnListarActionPerformed);

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(146, 146, 146)
                        .addComponent(btnActualizar))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(108, 108, 108)))
                .addComponent(btnListar, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(41, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnLimpiar)
                    .addComponent(btnEliminar)
                    .addComponent(btnActualizar)
                    .addComponent(btnListar))
                .addContainerGap(7, Short.MAX_VALUE))
        );

        tblChoferes.setBackground(new java.awt.Color(255, 255, 255));
        tblChoferes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        tblChoferes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tblChoferes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Chofer", "Telefono", "Disponible", "Calificación", "Placa", "Vehiculo"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Boolean.class, java.lang.Double.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblChoferes);
        if (tblChoferes.getColumnModel().getColumnCount() > 0) {
            tblChoferes.getColumnModel().getColumn(3).setMinWidth(100);
            tblChoferes.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblChoferes.getColumnModel().getColumn(3).setMaxWidth(100);
            tblChoferes.getColumnModel().getColumn(4).setMinWidth(100);
            tblChoferes.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblChoferes.getColumnModel().getColumn(4).setMaxWidth(100);
        }

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(283, 283, 283)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlHerramientas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlDatos1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(113, 113, 113)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 984, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlDatos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlDatos1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(pnlHerramientas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtCorreoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCorreoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCorreoActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:

        String codigo = txtCodigo.getText().trim();
        String chofer = txtNombres.getText().trim();

        if (codigo.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(
                this, "Ingrese el codigo a eliminar");
            return;
        }

        int respuesta = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "¿Desea eliminar al chofer " + chofer + "?",
            "Confirmar eliminación",
            javax.swing.JOptionPane.YES_NO_OPTION
        );

        if (respuesta == javax.swing.JOptionPane.YES_OPTION) {

            if (servicio.eliminar(codigo)) {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Chofer eliminado correctamente");

                actualizarTabla();
                aplicarFiltros();

                txtCodigo.setText("");
                txtCorreo.setText("");
                txtNombres.setText("");
                txtApellidos.setText("");
                txtTelefono.setText("");
                txtContrasena.setText("");
                txtCalificacion.setText("");

            } else {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Chofer no encontrado");
            }
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void txtContrasenaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContrasenaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContrasenaActionPerformed

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed

    }//GEN-LAST:event_txtCodigoActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // PASO 3: BOTON REGSITRAR

        try {
            String codigo = txtCodigo.getText().trim();
            String correo = txtCorreo.getText().trim();
            String nombres = txtNombres.getText().trim();
            String apellidos = txtApellidos.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String contrasena = txtContrasena.getText().trim();
            String textoCalificacion = txtCalificacion.getText().trim();
            Double calificacion = textoCalificacion.isEmpty()
                    ? null
                    : Double.valueOf(textoCalificacion);
            boolean disponible = "SI".equals(cboIsDisponible.getSelectedItem());
            if (codigo.isEmpty() || nombres.isEmpty() || correo.isEmpty()
                || apellidos.isEmpty()
                || telefono.isEmpty()) {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "Verifique los datos ingresados"
                );
                return;
            }

            Chofer chofer = new Chofer(
                codigo, nombres, apellidos, telefono,correo, "", disponible, calificacion);
            chofer.setVehiculo(leerVehiculo(codigo));
            
            if (servicio.registrar(chofer)) {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "Chofer registrado correctamente"
                );

                actualizarTabla();
                aplicarFiltros();

            } else {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "El chofer ya está registrado"
                );
            }

        } catch (IllegalArgumentException ex) {

            javax.swing.JOptionPane.showMessageDialog(
                this, "Ingrese datos validos"
            );
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        try {
            String codigo = txtCodigo.getText().trim();
            String correo = txtCorreo.getText().trim();
            String nombres = txtNombres.getText().trim();
            String apellidos = txtApellidos.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String contrasena = txtContrasena.getText().trim();
            String textoCalificacion = txtCalificacion.getText().trim();
            Double calificacion = textoCalificacion.isEmpty()
                    ? null
                    : Double.valueOf(textoCalificacion);
            boolean disponible = "SI".equals(cboIsDisponible.getSelectedItem());
            if (codigo.isEmpty() || nombres.isEmpty() || correo.isEmpty()
                || apellidos.isEmpty()
                || telefono.isEmpty()) {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "Datos inválidos");
                return;
            }

            Chofer p = new Chofer(
                codigo, nombres, apellidos, telefono,correo, contrasena, disponible, calificacion);

            if (servicio.actualizar(p)) {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Chofer actualizado correctamente");

                actualizarTabla();
                aplicarFiltros();
            } else {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Chofer no encontrado");
            }

        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(
                this, "Precio o stock incorrecto");
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        txtCodigo.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtCodigo.requestFocus();
        txtContrasena.setText("");
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListarActionPerformed
        txtBuscarNombre.setText("");
        aplicarFiltros();
    }//GEN-LAST:event_btnListarActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void cboFilasPaginaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboFilasPaginaActionPerformed
        // TODO add your handling code here:
        //CODIGO
        if (paginador == null) {
            return;
        }

        Object seleccion = cboFilasPagina.getSelectedItem();

        if (seleccion == null) {
            return;
        }

        int filas = Integer.parseInt(seleccion.toString());

        paginador.establecerFilasPorPagina(filas);
        mostrarPagina();
    }//GEN-LAST:event_cboFilasPaginaActionPerformed

    private void btnPaginaPrimeraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaPrimeraActionPerformed
        // TODO add your handling code here:
        paginador.primera(); mostrarPagina();
    }//GEN-LAST:event_btnPaginaPrimeraActionPerformed

    private void btnPaginaAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaAnteriorActionPerformed
        // TODO add your handling code here:
        paginador.anterior(); mostrarPagina();
    }//GEN-LAST:event_btnPaginaAnteriorActionPerformed

    private void btnPaginaSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaSiguienteActionPerformed
        // TODO add your handling code here:
        paginador.siguiente();
        mostrarPagina();
    }//GEN-LAST:event_btnPaginaSiguienteActionPerformed

    private void btnPaginaUltimaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaUltimaActionPerformed
        // TODO add your handling code here:
        paginador.ultima(); mostrarPagina();
    }//GEN-LAST:event_btnPaginaUltimaActionPerformed

    private void btnPrimeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrimeroActionPerformed
        Chofer p = servicio.obtenerPrimero();
        if (p == null) {
            JOptionPane.showMessageDialog(this,
                "No existen productos registrados.");
            return;
        }
        JOptionPane.showMessageDialog(this,
            "PRIMER CHOFER\n"
            + "Código: " + p.getCodigo() + "\n"
            + "Nombres: " + p.getNombres() + "\n"
            + "Apellidos " + p.getApellidos());
    }//GEN-LAST:event_btnPrimeroActionPerformed

    private void btnUltimoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUltimoActionPerformed
        Chofer p = servicio.obtenerUltimo();
        if (p == null) {
            JOptionPane.showMessageDialog(this,
                "No existen productos registrados.");
            return;
        }
        JOptionPane.showMessageDialog(this,
            "ÚLTIMO CHOFER\n"
            + "Código: " + p.getCodigo() + "\n"
            + "Nombres: " + p.getNombres() + "\n"
            + "Apellidos " + p.getApellidos());
    }//GEN-LAST:event_btnUltimoActionPerformed

    private void cboOrdenarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboOrdenarActionPerformed
        aplicarFiltros();
    }//GEN-LAST:event_cboOrdenarActionPerformed

    private void btnIteratorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIteratorActionPerformed
        // TODO add your handling code here:
        List<Chofer> lista = servicio.recorrerConIterator();
        mostrarResultados(lista);
        JOptionPane.showMessageDialog(this,
            "Recorrido con Iterator completado.\n"
            + "Total de choferes: " + lista.size());

    }//GEN-LAST:event_btnIteratorActionPerformed

    private void chkInvertirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInvertirActionPerformed
        aplicarFiltros();
    }//GEN-LAST:event_chkInvertirActionPerformed

    private void txtCalificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCalificacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCalificacionActionPerformed

    private void txtColorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtColorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtColorActionPerformed

    private void txtPlacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPlacaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPlacaActionPerformed

    private void txtModeloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtModeloActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtModeloActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmChoferes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnIterator;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnListar;
    private javax.swing.JButton btnPaginaAnterior;
    private javax.swing.JButton btnPaginaPrimera;
    private javax.swing.JButton btnPaginaSiguiente;
    private javax.swing.JButton btnPaginaUltima;
    private javax.swing.JButton btnPrimero;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnUltimo;
    private javax.swing.JComboBox<String> cboFilasPagina;
    private javax.swing.JComboBox<String> cboIsDisponible;
    private javax.swing.JComboBox<String> cboOrdenar;
    private javax.swing.JCheckBox chkInvertir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblApellidos;
    private javax.swing.JLabel lblBuscarNombre;
    private javax.swing.JLabel lblCalificacion;
    private javax.swing.JLabel lblColor;
    private javax.swing.JLabel lblContrasena;
    private javax.swing.JLabel lblCorreo;
    private javax.swing.JLabel lblDatosPasajero;
    private javax.swing.JLabel lblDatosVehiculo;
    private javax.swing.JLabel lblFilasPagina;
    private javax.swing.JLabel lblIsDisponible;
    private javax.swing.JLabel lblMarca;
    private javax.swing.JLabel lblModelo;
    private javax.swing.JLabel lblNombres;
    private javax.swing.JLabel lblOrdenarPor;
    private javax.swing.JLabel lblPaginaActual;
    private javax.swing.JLabel lblPlaca;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalRegistros;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JPanel pnlDatos1;
    private javax.swing.JPanel pnlHerramientas;
    private javax.swing.JTable tblChoferes;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtBuscarNombre;
    private javax.swing.JTextField txtCalificacion;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtColor;
    private javax.swing.JTextField txtContrasena;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtModelo;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtPlaca;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTipo;
    // End of variables declaration//GEN-END:variables
}
