package aplicativotaxi.viajes;

import aplicativotaxi.chofer.Chofer;
import aplicativotaxi.chofer.ChoferServicio;
import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.genericas.Paginador;
import aplicativotaxi.pasajero.Pasajero;
import aplicativotaxi.pasajero.PasajeroServicio;
import aplicativotaxi.records.OpcionDestino;
import aplicativotaxi.records.OpcionOrigen;
import aplicativotaxi.records.OpcionUsuario;
import aplicativotaxi.records.ResumenViajes;
import aplicativotaxi.ubicacion.Ubicacion;
import aplicativotaxi.ubicacion.UbicacionServicio;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Oliver Cavsa
 */
public class FrmViajes extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmViajes.class.getName());
    private final PasajeroServicio pasajeroServicio = new PasajeroServicio();
    private final IViajeServicio servicio
            = new ViajesServicio();

    private final Paginador<Viajes> paginador = new Paginador<>();

    public FrmViajes() {
        initComponents();
        aplicarFiltros();
        prepararPaginacion();
        configurarSeleccionViaje();
        txtBuscarOrigen.getDocument().addDocumentListener(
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
        try {
            cargarPasajeros();

        } catch (IllegalStateException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar las ubicaciones: " + ex.getMessage());
        }
    }

    private void cargarPasajeros() {
        cboPasajero.removeAllItems();

        try {
            PasajeroServicio servicio = new PasajeroServicio();
            ChoferServicio servicioC = new ChoferServicio();
            UbicacionServicio servicioU = new UbicacionServicio();

            for (Pasajero pasajero : servicio.listar()) {
                cboPasajero.addItem(new OpcionUsuario(
                        pasajero.getCodigo(),
                        pasajero.getNombres()
                ));
            }

            for (Ubicacion ubicacion : servicioU.listar()) {
                cboOrigen.addItem(new OpcionOrigen(ubicacion));
                cboDestino.addItem(new OpcionDestino(ubicacion));
            }

            cboPasajero.setSelectedIndex(-1);
            cboOrigen.setSelectedIndex(-1);
            cboDestino.setSelectedIndex(-1);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar los datos: " + ex.getMessage());
        }
    }

    private void aplicarFiltros() {
        if (txtBuscarOrigen == null || chkInvertir == null
                || tblViajes == null || cboOrdenar == null) {
            return;
        }

        String opcion = (String) cboOrdenar.getSelectedItem();
        String texto = txtBuscarOrigen.getText().trim().toLowerCase(Locale.ROOT);

        Comparator<Viajes> orden = switch (opcion == null ? "ID" : opcion) {
            case "Id" ->
                Comparator.comparingInt(Viajes::getId);
            
            case "Nombres A-Z" ->
                Comparator.comparing(
                viaje -> viaje.getPasajero().getNombres(),
                String.CASE_INSENSITIVE_ORDER);

            case "Distancia de menor a mayor" ->
                Comparator.comparingDouble(Viajes::getDistanciaKm);
            
            case "Estado del viaje" ->
                Comparator.comparing(Viajes::getEstado)
                 .thenComparingInt(Viajes::getId);

            default ->
                Comparator.comparingInt(Viajes::getId);
        };

        if (chkInvertir.isSelected()) {
            orden = orden.reversed();
        }

        List<Viajes> lista = servicio.listar().stream()
                .filter(viaje -> viaje.getPasajero().getNombres()
                        .toLowerCase(Locale.ROOT).contains(texto))
                .sorted(orden)
                .toList();

        cargarEnPaginador(lista);
    }

    private void prepararPaginacion() {
        cboFilasPagina.setSelectedItem("15");
        paginador.establecerFilasPorPagina(15);
    }

    private void cargarEnPaginador(java.util.List<Viajes> lista) {
        paginador.establecerDatos(lista);
        mostrarPagina();
    }

    private void mostrarPagina() {

        javax.swing.table.DefaultTableModel modelo
                = (javax.swing.table.DefaultTableModel) tblViajes.getModel();

        modelo.setRowCount(0);

        for (Viajes viaje : paginador.obtenerPagina()) {
            modelo.addRow(new Object[]{
                viaje.getId(),
                viaje.getPasajero().getNombres(),
                viaje.getChofer() == null
                ? "Sin asignar"
                : viaje.getChofer().getNombres(),
                viaje.getOrigen().getDireccion(),
                viaje.getDestino().getDireccion(),
                viaje.getTarifa() == null ? "—" : viaje.getTarifa(),
                viaje.getEstado(),
                viaje.getComisionApp() == null ? "—" : viaje.getComisionApp(),
                viaje.getDistanciaKm()
            });
        }

        lblPaginaActual.setText("Página "
                + paginador.getPaginaActual()
                + " de " + paginador.getTotalPaginas());

        lblTotalRegistros.setText("Total: "
                + paginador.getTotalRegistros()
                + " pasajeros");

        btnPaginaPrimera.setEnabled(
                paginador.hayAnterior());

        btnPaginaAnterior.setEnabled(
                paginador.hayAnterior());

        btnPaginaSiguiente.setEnabled(
                paginador.haySiguiente());

        btnPaginaUltima.setEnabled(
                paginador.haySiguiente());
    }

    private void mostrarResultados(List<Viajes> lista) {
        DefaultTableModel modelo = (DefaultTableModel) tblViajes.getModel();
        modelo.setRowCount(0);

        for (Viajes v : lista) {
            modelo.addRow(new Object[]{
                v.getId(),
                v.getPasajero().getNombres(),
                v.getChofer() == null ? "Sin asignar" : v.getChofer().getNombres(),
                v.getOrigen().getDireccion(),
                v.getDestino().getDireccion(),
                v.getTarifa() == null ? "—" : v.getTarifa(),
                v.getEstado(),
                v.getComisionApp() == null ? "—" : v.getComisionApp(),
                v.getDistanciaKm()
            });
        }
    }

    
    private void configurarSeleccionViaje() {
    tblViajes.getSelectionModel().addListSelectionListener(evt -> {
        if (!evt.getValueIsAdjusting()) {
            cargarViajeSeleccionado();
        }
    });
}

    private void cargarViajeSeleccionado() {
        int filaVista = tblViajes.getSelectedRow();
        if (filaVista == -1) {
            return;
        }

        int filaModelo = tblViajes.convertRowIndexToModel(filaVista);
        int id = ((Number) tblViajes.getModel()
                .getValueAt(filaModelo, 0)).intValue();

        Viajes viaje = servicio.listar().stream()
                .filter(v -> v.getId() == id)
                .findFirst()
                .orElse(null);

        if (viaje == null) {
            return;
        }

        cboPasajero.setSelectedIndex(-1);
        cboOrigen.setSelectedIndex(-1);
        cboDestino.setSelectedIndex(-1);

        for (int i = 0; i < cboPasajero.getItemCount(); i++) {
            OpcionUsuario opcion = cboPasajero.getItemAt(i);
            if (opcion.codigo().equals(viaje.getPasajero().getCodigo())) {
                cboPasajero.setSelectedIndex(i);
                break;
            }
        }

        for (int i = 0; i < cboOrigen.getItemCount(); i++) {
            OpcionOrigen opcion = cboOrigen.getItemAt(i);
            if (opcion.ubicacion().getIdUbicacion()
                    == viaje.getOrigen().getIdUbicacion()) {
                cboOrigen.setSelectedIndex(i);
                break;
            }
        }

        for (int i = 0; i < cboDestino.getItemCount(); i++) {
            OpcionDestino opcion = cboDestino.getItemAt(i);
            if (opcion.ubicacion().getIdUbicacion()
                    == viaje.getDestino().getIdUbicacion()) {
                cboDestino.setSelectedIndex(i);
                break;
            }
        }

        txtDistancia.setText(Double.toString(viaje.getDistanciaKm()));
    }
    
    private void cambiarEstadoSeleccionado(EstadoViaje destino, String accion) {
        int filaVista = tblViajes.getSelectedRow();
        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un viaje.");
            return;
        }
        int filaModelo = tblViajes.convertRowIndexToModel(filaVista);
        int id = ((Number) tblViajes.getModel().getValueAt(filaModelo, 0)).intValue();

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿" + accion + " el viaje #" + id + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            servicio.cambiarEstado(id, destino);
            JOptionPane.showMessageDialog(this, "El viaje #" + id + " pasó a " + destino + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        aplicarFiltros();
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        pnlDatos = new javax.swing.JPanel();
        txtDistancia = new javax.swing.JTextField();
        lblDatosPasajero = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        lblOrigen = new javax.swing.JLabel();
        btnLimpiar = new javax.swing.JButton();
        lblDestino = new javax.swing.JLabel();
        lblDistancia = new javax.swing.JLabel();
        lblPasajero = new javax.swing.JLabel();
        cboPasajero = new javax.swing.JComboBox<>();
        cboOrigen = new javax.swing.JComboBox<>();
        cboDestino = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblViajes = new javax.swing.JTable();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnListar = new javax.swing.JButton();
        btnIniciar = new javax.swing.JButton();
        btnFinalizar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        pnlHerramientas = new javax.swing.JPanel();
        txtBuscarOrigen = new javax.swing.JTextField();
        lblBuscarNombre = new javax.swing.JLabel();
        btnPrimero = new javax.swing.JButton();
        btnUltimo = new javax.swing.JButton();
        cboOrdenar = new javax.swing.JComboBox<>();
        lblOrdenarPor = new javax.swing.JLabel();
        btnIterator = new javax.swing.JButton();
        chkInvertir = new javax.swing.JCheckBox();
        jPanel2 = new javax.swing.JPanel();
        lblFilasPagina = new javax.swing.JLabel();
        cboFilasPagina = new javax.swing.JComboBox<>();
        btnPaginaPrimera = new javax.swing.JButton();
        btnPaginaAnterior = new javax.swing.JButton();
        btnPaginaSiguiente = new javax.swing.JButton();
        btnPaginaUltima = new javax.swing.JButton();
        lblTotalRegistros = new javax.swing.JLabel();
        lblPaginaActual = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setBackground(new java.awt.Color(0, 90, 87));
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTitulo.setText("    Viajes");
        lblTitulo.setOpaque(true);

        pnlDatos.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        txtDistancia.addActionListener(this::txtDistanciaActionPerformed);

        lblDatosPasajero.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDatosPasajero.setText("Datos del Viaje");

        btnRegistrar.setBackground(new java.awt.Color(0, 90, 87));
        btnRegistrar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        lblOrigen.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblOrigen.setText("Origen:");

        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 51, 51)));
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        lblDestino.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDestino.setText("Destino:");

        lblDistancia.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDistancia.setText("Distancia(km):");

        lblPasajero.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPasajero.setText("Pasajero:");
        lblPasajero.setToolTipText("");

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblOrigen)
                            .addComponent(lblPasajero))
                        .addGap(33, 33, 33)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cboPasajero, 0, 412, Short.MAX_VALUE)
                            .addComponent(cboOrigen, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(61, 61, 61)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDistancia)
                            .addComponent(lblDestino))
                        .addGap(33, 33, 33)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtDistancia, javax.swing.GroupLayout.PREFERRED_SIZE, 346, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 346, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblDatosPasajero))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(63, 63, 63)
                        .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(117, 117, 117)
                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(41, Short.MAX_VALUE))
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDatosPasajero)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPasajero)
                    .addComponent(cboPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDistancia)
                    .addComponent(txtDistancia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblOrigen)
                            .addComponent(cboOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cboDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDestino))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Viajes Registrados", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 24), new java.awt.Color(0, 90, 87))); // NOI18N

        tblViajes.setBackground(new java.awt.Color(255, 255, 255));
        tblViajes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        tblViajes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tblViajes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Pasajero", "Chofer", "Origen", "Destino", "Tarifa", "Estado", "Comision", "Distancia"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Object.class, java.lang.Object.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblViajes);
        if (tblViajes.getColumnModel().getColumnCount() > 0) {
            tblViajes.getColumnModel().getColumn(0).setMinWidth(50);
            tblViajes.getColumnModel().getColumn(0).setPreferredWidth(50);
            tblViajes.getColumnModel().getColumn(0).setMaxWidth(50);
        }

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnListar.setBackground(new java.awt.Color(0, 90, 87));
        btnListar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnListar.setForeground(new java.awt.Color(255, 255, 255));
        btnListar.setText("Resumen Viajes");
        btnListar.addActionListener(this::btnListarActionPerformed);

        btnIniciar.setText("Iniciar");
        btnIniciar.addActionListener(this::btnIniciarActionPerformed);

        btnFinalizar.setText("Finalizar");
        btnFinalizar.addActionListener(this::btnFinalizarActionPerformed);

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnIniciar, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37)
                        .addComponent(btnFinalizar, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(51, 51, 51)
                        .addComponent(btnListar, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 66, Short.MAX_VALUE)
                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(32, 32, 32)
                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addGap(14, 14, 14))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnIniciar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btnCancelar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnListar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnFinalizar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );

        pnlHerramientas.setBorder(javax.swing.BorderFactory.createTitledBorder("Herramientas"));

        txtBuscarOrigen.addActionListener(this::txtBuscarOrigenActionPerformed);

        lblBuscarNombre.setText("Buscar por pasajero");

        btnPrimero.setText("« Primero");
        btnPrimero.addActionListener(this::btnPrimeroActionPerformed);

        btnUltimo.setText("Último »");
        btnUltimo.addActionListener(this::btnUltimoActionPerformed);

        cboOrdenar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Id", "Nombres A-Z", "Distancia de menor a mayor", "Estado del viaje" }));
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
                    .addComponent(txtBuscarOrigen)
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
                            .addComponent(chkInvertir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                    .addComponent(txtBuscarOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboOrdenar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkInvertir))
                .addGap(18, 18, 18)
                .addGroup(pnlHerramientasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrimero)
                    .addComponent(btnUltimo)
                    .addComponent(btnIterator))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Paginación Genérica"));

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

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnPaginaPrimera, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(btnPaginaAnterior, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPaginaSiguiente, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58)
                        .addComponent(btnPaginaUltima, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblFilasPagina)
                        .addGap(18, 18, 18)
                        .addComponent(cboFilasPagina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTotalRegistros, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(27, 27, 27))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(263, 263, 263)
                .addComponent(lblPaginaActual, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilasPagina)
                    .addComponent(cboFilasPagina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotalRegistros))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPaginaPrimera)
                    .addComponent(btnPaginaAnterior)
                    .addComponent(btnPaginaSiguiente)
                    .addComponent(btnPaginaUltima))
                .addGap(18, 18, 18)
                .addComponent(lblPaginaActual)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlHerramientas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlHerramientas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(12, 12, 12))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtDistanciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDistanciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDistanciaActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        
        int filaVista = tblViajes.getSelectedRow();

        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un viaje.");
            return;
        }

        int filaModelo = tblViajes.convertRowIndexToModel(filaVista);
        int id = ((Number) tblViajes.getModel().getValueAt(filaModelo, 0)).intValue();

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar el viaje #" + id + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

       try {
            boolean eliminado = servicio.eliminarId(id);

            if (eliminado) {
                JOptionPane.showMessageDialog(this, "Viaje eliminado correctamente.");
                aplicarFiltros();
            } else {
                JOptionPane.showMessageDialog(this, "No se eliminó el viaje.");
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        aplicarFiltros();
        
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
// PASO 3: BOTON REGSITRAR
        OpcionUsuario opcionPasajero
                = (OpcionUsuario) cboPasajero.getSelectedItem();
        OpcionOrigen opcionOrigen
                = (OpcionOrigen) cboOrigen.getSelectedItem();
        OpcionDestino opcionDestino
                = (OpcionDestino) cboDestino.getSelectedItem();

        if (opcionPasajero == null || opcionOrigen == null || opcionDestino == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona el pasajero, el origen y el destino.");
            return;
        }

        Ubicacion origen = opcionOrigen.ubicacion();
        Ubicacion destino = opcionDestino.ubicacion();

        if (origen.getIdUbicacion() == destino.getIdUbicacion()) {
            JOptionPane.showMessageDialog(this,
                    "El origen y el destino deben ser distintos.");
            return;
        }
        
        try {
            double distancia = Double.parseDouble(
                    txtDistancia.getText().trim().replace(',', '.'));

            if (!Double.isFinite(distancia) || distancia <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Ingresa una distancia mayor que cero.");
                return;
            }

            Pasajero pasajero = pasajeroServicio.listar().stream()
                    .filter(p -> p.getCodigo().equals(opcionPasajero.codigo()))
                    .findFirst()
                    .orElse(null);

            if (pasajero == null) {
                JOptionPane.showMessageDialog(this,
                        "El pasajero seleccionado ya no está disponible.");
                return;
            }

            Viajes viaje = new Viajes(
                    pasajero, null, origen, destino, null, null, distancia);

            if (!servicio.registrar(viaje)) {
                JOptionPane.showMessageDialog(this, "No se pudo registrar el viaje.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingresa una distancia válida, por ejemplo 4,5.");
            return;
        } catch (IllegalStateException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ocurrió un error al registrar el viaje. Revisa la salida de NetBeans.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Viaje registrado correctamente.");
        aplicarFiltros();
    }//GEN-LAST:event_btnRegistrarActionPerformed


    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        int filaVista = tblViajes.getSelectedRow();

            if (filaVista == -1) {
                JOptionPane.showMessageDialog(this, "Selecciona un viaje en la tabla.");
                return;
            }

            int filaModelo = tblViajes.convertRowIndexToModel(filaVista);
            int id = ((Number) tblViajes.getModel()
                    .getValueAt(filaModelo, 0)).intValue();

            OpcionUsuario opcionPasajero =
                    (OpcionUsuario) cboPasajero.getSelectedItem();
            OpcionOrigen opcionOrigen =
                    (OpcionOrigen) cboOrigen.getSelectedItem();
            OpcionDestino opcionDestino =
                    (OpcionDestino) cboDestino.getSelectedItem();

            if (opcionPasajero == null || opcionOrigen == null || opcionDestino == null) {
                JOptionPane.showMessageDialog(this,
                        "Selecciona el pasajero, el origen y el destino.");
                return;
            }

            Ubicacion origen = opcionOrigen.ubicacion();
            Ubicacion destino = opcionDestino.ubicacion();

            if (origen.getIdUbicacion() == destino.getIdUbicacion()) {
                JOptionPane.showMessageDialog(this,
                        "El origen y el destino deben ser distintos.");
                return;
            }

            double distancia;
            try {
                distancia = Double.parseDouble(
                        txtDistancia.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ingresa una distancia válida, por ejemplo 4,5.");
                return;
            }

            if (!Double.isFinite(distancia) || distancia <= 0) {
                JOptionPane.showMessageDialog(this,
                        "La distancia debe ser mayor que cero.");
                return;
            }

            try {
                Pasajero pasajero = pasajeroServicio.listar().stream()
                        .filter(p -> p.getCodigo().equals(opcionPasajero.codigo()))
                        .findFirst()
                        .orElse(null);

                if (pasajero == null) {
                    JOptionPane.showMessageDialog(this,
                            "El pasajero seleccionado ya no está disponible.");
                    return;
                }

                Viajes editado = new Viajes(
                        pasajero, null, origen, destino, null, null, distancia);
                editado.setId(id);

                if (!servicio.actualizar(editado)) {
                    JOptionPane.showMessageDialog(this, "No se actualizó el viaje.");
                    return;
                }
            } catch (IllegalStateException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, ex.getMessage());
                return;
            }

            JOptionPane.showMessageDialog(this, "Viaje actualizado correctamente.");
            aplicarFiltros();

    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnPrimeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrimeroActionPerformed
        Viajes v = servicio.obtenerPrimero();
        if (v == null) {
            JOptionPane.showMessageDialog(this,
                    "No existen productos registrados.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "PRIMER VIAJE\n"
                + "Código: " + v.getId() + "\n"
                + "Pasajero: " + v.getPasajero().getNombres() + " " + v.getPasajero().getApellidos() + "\n"
                + "Origen: " + v.getDestino().getDireccion() + "\n"
                + "Destino " + v.getOrigen().getDireccion() );
    }//GEN-LAST:event_btnPrimeroActionPerformed

    private void btnUltimoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUltimoActionPerformed
        Viajes v = servicio.obtenerUltimo();
        if (v == null) {
            JOptionPane.showMessageDialog(this,
                    "No existen viajes registrados.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "ÚLTIMO PASAJERO\n"
                + "Código: " + v.getId() + "\n"
                + "Pasajero: " + v.getPasajero().getNombres() + " " + v.getPasajero().getApellidos() + "\n"
                + "Origen: " + v.getDestino().getDireccion()  + "\n"
                + "Destino " + v.getOrigen().getDireccion() );
    }//GEN-LAST:event_btnUltimoActionPerformed

    private void cboOrdenarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboOrdenarActionPerformed
        aplicarFiltros();
    }//GEN-LAST:event_cboOrdenarActionPerformed

    private void btnIteratorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIteratorActionPerformed
        // TODO add your handling code here:
        List<Viajes> lista = servicio.recorrerConIterator();
        mostrarResultados(lista);
        JOptionPane.showMessageDialog(this,
                "Recorrido con Iterator completado.\n"
                + "Total de viajes: " + lista.size());

    }//GEN-LAST:event_btnIteratorActionPerformed

    private void chkInvertirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInvertirActionPerformed
        aplicarFiltros();
    }//GEN-LAST:event_chkInvertirActionPerformed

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
        paginador.primera();
        mostrarPagina();
    }//GEN-LAST:event_btnPaginaPrimeraActionPerformed

    private void btnPaginaAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaAnteriorActionPerformed
        // TODO add your handling code here:
        paginador.anterior();
        mostrarPagina();
    }//GEN-LAST:event_btnPaginaAnteriorActionPerformed

    private void btnPaginaSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaSiguienteActionPerformed
        // TODO add your handling code here:
        paginador.siguiente();
        mostrarPagina();
    }//GEN-LAST:event_btnPaginaSiguienteActionPerformed

    private void btnPaginaUltimaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaginaUltimaActionPerformed
        // TODO add your handling code here:
        paginador.ultima();
        mostrarPagina();
    }//GEN-LAST:event_btnPaginaUltimaActionPerformed

    private void txtBuscarOrigenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarOrigenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarOrigenActionPerformed

    private void btnIniciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarActionPerformed

        cambiarEstadoSeleccionado(EstadoViaje.EN_CURSO, "Iniciar");
    }//GEN-LAST:event_btnIniciarActionPerformed

    private void btnFinalizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarActionPerformed
        cambiarEstadoSeleccionado(EstadoViaje.FINALIZADO, "Finalizar");
    }//GEN-LAST:event_btnFinalizarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        cambiarEstadoSeleccionado(EstadoViaje.CANCELADO, "Cancelar");
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListarActionPerformed
       try {
            servicio.recargar();

            List<Viajes> detalle = servicio.listar().stream()
                    .sorted(Comparator.comparingInt(Viajes::getId))
                    .toList();
            ResumenViajes resumen = servicio.resumenFinalizados();

            Path archivo = new ReporteViajesTxt().generar(
                    detalle, servicio.topPorTarifa(5), resumen, servicio.contarPorEstado());

            int abrir = JOptionPane.showConfirmDialog(this,
                    "Reporte generado:\n" + archivo.toAbsolutePath()
                    + "\n\nViajes finalizados: " + resumen.cantidad()
                    + "\nTotal pagado por pasajeros: S/ " + resumen.totalPasajeros()
                    + "\n\n¿Abrir el archivo?",
                    "Reporte de viajes", JOptionPane.YES_NO_OPTION);

            if (abrir == JOptionPane.YES_OPTION && java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(archivo.toFile());
            }
        } catch (IllegalStateException | java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo generar el reporte: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnListarActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmViajes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnFinalizar;
    private javax.swing.JButton btnIniciar;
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
    private javax.swing.JComboBox<OpcionDestino> cboDestino;
    private javax.swing.JComboBox<String> cboFilasPagina;
    private javax.swing.JComboBox<String> cboOrdenar;
    private javax.swing.JComboBox<OpcionOrigen> cboOrigen;
    private javax.swing.JComboBox<OpcionUsuario> cboPasajero;
    private javax.swing.JCheckBox chkInvertir;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBuscarNombre;
    private javax.swing.JLabel lblDatosPasajero;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblDistancia;
    private javax.swing.JLabel lblFilasPagina;
    private javax.swing.JLabel lblOrdenarPor;
    private javax.swing.JLabel lblOrigen;
    private javax.swing.JLabel lblPaginaActual;
    private javax.swing.JLabel lblPasajero;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalRegistros;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JPanel pnlHerramientas;
    private javax.swing.JTable tblViajes;
    private javax.swing.JTextField txtBuscarOrigen;
    private javax.swing.JTextField txtDistancia;
    // End of variables declaration//GEN-END:variables
}
