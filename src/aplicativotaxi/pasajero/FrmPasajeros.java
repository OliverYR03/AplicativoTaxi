package aplicativotaxi.pasajero;

import aplicativotaxi.genericas.Paginador;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jordan Arroyop
 */
public class FrmPasajeros extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmPasajeros.class.getName());

        // PASO 1:Servicio que administra el CRUD con ArrayList
    private final IPasajeroServicio servicio =
            new PasajeroServicio();
    
      // SEMANA 13
    private final Paginador<Pasajero> paginador = new Paginador<>();

    public FrmPasajeros() {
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
    private void mostrarResultados(List<Pasajero> lista) {
            DefaultTableModel modelo =
                    (DefaultTableModel) tblPasajeros.getModel();
            modelo.setRowCount(0);
            for (Pasajero p : lista) {
                modelo.addRow(new Object[]{
                     p.getCodigo(), 
          p.getNombres(), 
          p.getApellidos(),
          p.getTelefono(), 
          p.getCorreo()
              , 
                });
            }

        };
    
    // -----PASO 6----
private void configurarSeleccionPasajero() {
    tblPasajeros.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    tblPasajeros.setDefaultEditor(String.class, null);

    tblPasajeros.getSelectionModel().addListSelectionListener(evento -> {
        if (!evento.getValueIsAdjusting()) {
            cargarPasajeroSeleccionado();
        }
    });
}

private void cargarPasajeroSeleccionado() {
    int filaVista = tblPasajeros.getSelectedRow();
    txtCodigo.setEditable(filaVista < 0);

    if (filaVista < 0) {
        return;
    }

    int fila = tblPasajeros.convertRowIndexToModel(filaVista);
    var modelo = tblPasajeros.getModel();

    txtCodigo.setText((String) modelo.getValueAt(fila, 0));
    txtNombres.setText((String) modelo.getValueAt(fila, 1));
    txtApellidos.setText((String) modelo.getValueAt(fila, 2));
    txtTelefono.setText((String) modelo.getValueAt(fila, 3));
    txtCorreo.setText((String) modelo.getValueAt(fila, 4));
    txtContrasena.setText("");
}
private void aplicarFiltros() {

    // Protección durante la inicialización del formulario
    if (txtBuscarNombre == null || chkInvertir == null
            || tblPasajeros == null || cboOrdenar == null) {
        return;
    }

    String opcion = (String) cboOrdenar.getSelectedItem();

    if (opcion == null) {
        return;
    }

    // SEMANA 12: ORDENAMIENTO
    List<Pasajero> lista = new ArrayList<>(switch (opcion) {
        case "Apellidos A-Z" ->
            servicio.ordenarPorApellidos(false);

        case "Nombres A-Z" ->
            servicio.ordenarPorNombre();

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

private void cargarEnPaginador(java.util.List<Pasajero> lista) {
    paginador.establecerDatos(lista);
    mostrarPagina();
}
private void mostrarPagina() {

    javax.swing.table.DefaultTableModel modelo =
            (javax.swing.table.DefaultTableModel)
            tblPasajeros.getModel();

    modelo.setRowCount(0);

    for (Pasajero p : paginador.obtenerPagina()) {
        modelo.addRow(new Object[]{
            p.getCodigo(), 
            p.getNombres(), 
            p.getApellidos(),
            p.getTelefono(), 
            p.getCorreo()
                    , 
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

private void actualizarTabla() {

    javax.swing.table.DefaultTableModel modelo =
      (javax.swing.table.DefaultTableModel)
      tblPasajeros.getModel();

    modelo.setRowCount(0);

    for (Pasajero p : servicio.listar()) {

      modelo.addRow(new Object[]{
          p.getCodigo(), 
          p.getNombres(), 
          p.getApellidos(),
          p.getTelefono(), 
          p.getCorreo()
              , 
      });
      }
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
        pnlHerramientas = new javax.swing.JPanel();
        txtBuscarNombre = new javax.swing.JTextField();
        lblBuscarNombre = new javax.swing.JLabel();
        btnPrimero = new javax.swing.JButton();
        btnUltimo = new javax.swing.JButton();
        cboOrdenar = new javax.swing.JComboBox<>();
        lblOrdenarPor = new javax.swing.JLabel();
        btnIterator = new javax.swing.JButton();
        chkInvertir = new javax.swing.JCheckBox();
        jPanel1 = new javax.swing.JPanel();
        lblFilasPagina = new javax.swing.JLabel();
        cboFilasPagina = new javax.swing.JComboBox<>();
        btnPaginaPrimera = new javax.swing.JButton();
        btnPaginaAnterior = new javax.swing.JButton();
        btnPaginaSiguiente = new javax.swing.JButton();
        btnPaginaUltima = new javax.swing.JButton();
        lblTotalRegistros = new javax.swing.JLabel();
        lblPaginaActual = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPasajeros = new javax.swing.JTable();
        pnlDatos = new javax.swing.JPanel();
        txtCorreo = new javax.swing.JTextField();
        lblContrasena = new javax.swing.JLabel();
        btnEliminar = new javax.swing.JButton();
        txtContrasena = new javax.swing.JTextField();
        lblDatosPasajero = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        lblNombres = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        lblApellidos = new javax.swing.JLabel();
        btnActualizar = new javax.swing.JButton();
        txtNombres = new javax.swing.JTextField();
        btnLimpiar = new javax.swing.JButton();
        txtApellidos = new javax.swing.JTextField();
        btnListar = new javax.swing.JButton();
        lblTelefono = new javax.swing.JLabel();
        lblCorreo = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        setCursor(new java.awt.Cursor(java.awt.Cursor.CROSSHAIR_CURSOR));

        lblTitulo.setBackground(new java.awt.Color(0, 153, 153));
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("CRUD PASAJERO");
        lblTitulo.setOpaque(true);

        pnlHerramientas.setBorder(javax.swing.BorderFactory.createTitledBorder("Herramientas"));

        txtBuscarNombre.addActionListener(this::txtBuscarNombreActionPerformed);

        lblBuscarNombre.setText("Buscar por nombre");

        btnPrimero.setText("« Primero");
        btnPrimero.addActionListener(this::btnPrimeroActionPerformed);

        btnUltimo.setText("Último »");
        btnUltimo.addActionListener(this::btnUltimoActionPerformed);

        cboOrdenar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nombres A-Z", "Apellidos A-Z" }));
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
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnPaginaPrimera, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(btnPaginaAnterior, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 46, Short.MAX_VALUE)
                        .addComponent(btnPaginaSiguiente, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58)
                        .addComponent(btnPaginaUltima, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblFilasPagina)
                        .addGap(18, 18, 18)
                        .addComponent(cboFilasPagina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTotalRegistros, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(27, 27, 27))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(263, 263, 263)
                .addComponent(lblPaginaActual, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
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

        tblPasajeros.setBackground(new java.awt.Color(255, 255, 255));
        tblPasajeros.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        tblPasajeros.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tblPasajeros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Nombres", "Apellidos", "Telefono", "Correo"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPasajeros);
        if (tblPasajeros.getColumnModel().getColumnCount() > 0) {
            tblPasajeros.getColumnModel().getColumn(0).setMinWidth(100);
            tblPasajeros.getColumnModel().getColumn(0).setPreferredWidth(100);
            tblPasajeros.getColumnModel().getColumn(0).setMaxWidth(100);
            tblPasajeros.getColumnModel().getColumn(1).setMinWidth(130);
            tblPasajeros.getColumnModel().getColumn(1).setPreferredWidth(130);
            tblPasajeros.getColumnModel().getColumn(1).setMaxWidth(130);
            tblPasajeros.getColumnModel().getColumn(2).setMinWidth(130);
            tblPasajeros.getColumnModel().getColumn(2).setPreferredWidth(130);
            tblPasajeros.getColumnModel().getColumn(2).setMaxWidth(130);
            tblPasajeros.getColumnModel().getColumn(3).setMinWidth(100);
            tblPasajeros.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblPasajeros.getColumnModel().getColumn(3).setMaxWidth(100);
            tblPasajeros.getColumnModel().getColumn(4).setMinWidth(210);
            tblPasajeros.getColumnModel().getColumn(4).setPreferredWidth(210);
            tblPasajeros.getColumnModel().getColumn(4).setMaxWidth(210);
        }

        pnlDatos.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        txtCorreo.addActionListener(this::txtCorreoActionPerformed);

        lblContrasena.setText("Contraseña");

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        txtContrasena.addActionListener(this::txtContrasenaActionPerformed);

        lblDatosPasajero.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDatosPasajero.setText("Datos del pasajero");

        txtCodigo.addActionListener(this::txtCodigoActionPerformed);

        lblNombres.setText("Nombres");

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        lblApellidos.setText("Apellidos");

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnListar.setText("Listar");
        btnListar.addActionListener(this::btnListarActionPerformed);

        lblTelefono.setText("Telefono");

        lblCorreo.setText("Correo");

        txtTelefono.addActionListener(this::txtTelefonoActionPerformed);

        jLabel1.setText("Código");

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
                                    .addComponent(lblContrasena))
                                .addGap(22, 22, 22)
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtApellidos)
                                    .addComponent(txtContrasena)
                                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlDatosLayout.createSequentialGroup()
                                        .addComponent(lblCorreo)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(pnlDatosLayout.createSequentialGroup()
                                            .addComponent(lblNombres)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(pnlDatosLayout.createSequentialGroup()
                                            .addComponent(lblTelefono)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                            .addComponent(jLabel1)
                            .addGroup(pnlDatosLayout.createSequentialGroup()
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlDatosLayout.createSequentialGroup()
                                        .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(146, 146, 146)
                                        .addComponent(btnActualizar))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosLayout.createSequentialGroup()
                                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(108, 108, 108)))
                                .addComponent(btnListar, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(39, Short.MAX_VALUE))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnLimpiar)
                    .addComponent(btnEliminar)
                    .addComponent(btnActualizar)
                    .addComponent(btnListar))
                .addGap(47, 47, 47))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitulo, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(pnlDatos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlHerramientas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addGap(0, 4, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(pnlDatos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlHerramientas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 121, Short.MAX_VALUE))
                .addGap(6, 6, 6))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
             Pasajero p = servicio.obtenerPrimero();
        if (p == null) {
            JOptionPane.showMessageDialog(this,
                    "No existen productos registrados.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "PRIMER PASAJERO\n"
                + "Código: " + p.getCodigo() + "\n"
                + "Nombres: " + p.getNombres() + "\n"
                + "Apellidos " + p.getApellidos());

    }//GEN-LAST:event_btnPrimeroActionPerformed

    private void btnUltimoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUltimoActionPerformed
         Pasajero p = servicio.obtenerUltimo();
        if (p == null) {
            JOptionPane.showMessageDialog(this,
                    "No existen productos registrados.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "ÚLTIMO PASAJERO\n"
                + "Código: " + p.getCodigo() + "\n"
                + "Nombres: " + p.getNombres() + "\n"
                + "Apellidos " + p.getApellidos());

    }//GEN-LAST:event_btnUltimoActionPerformed

    private void btnIteratorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIteratorActionPerformed
        // TODO add your handling code here:
        List<Pasajero> lista = servicio.recorrerConIterator();
        mostrarResultados(lista);
        JOptionPane.showMessageDialog(this,
        "Recorrido con Iterator completado.\n"
        + "Total de pasajeros: " + lista.size());
        
    }//GEN-LAST:event_btnIteratorActionPerformed

    private void chkInvertirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInvertirActionPerformed
       aplicarFiltros();
    }//GEN-LAST:event_chkInvertirActionPerformed

    private void cboOrdenarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboOrdenarActionPerformed
        aplicarFiltros();
    }//GEN-LAST:event_cboOrdenarActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void btnListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListarActionPerformed
        txtBuscarNombre.setText("");
        aplicarFiltros();
    }//GEN-LAST:event_btnListarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        txtCodigo.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtCodigo.requestFocus();
        txtContrasena.setText("");
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        try {
            String codigo = txtCodigo.getText().trim();
            String correo = txtCorreo.getText().trim();
            String nombres = txtNombres.getText().trim();
            String apellidos = txtApellidos.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String contrasena = txtContrasena.getText().trim();
            if (codigo.isEmpty() || nombres.isEmpty() || correo.isEmpty()
                || apellidos.isEmpty()
                || telefono.isEmpty()) {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "Datos inválidos");
                return;
            }

            Pasajero p = new Pasajero(
                codigo, nombres, apellidos, telefono,correo, contrasena);

            if (servicio.actualizar(p)) {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Pasajero actualizado correctamente");

                actualizarTabla();
                aplicarFiltros();
            } else {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Pasajero no encontrado");
            }

        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(
                this, "Precio o stock incorrecto");
        }

    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // PASO 3: BOTON REGSITRAR

        try {
            String codigo = txtCodigo.getText().trim();
            String correo = txtCorreo.getText().trim();
            String nombres = txtNombres.getText().trim();
            String apellidos = txtApellidos.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String contrasena = txtContrasena.getText().trim();
            if (codigo.isEmpty() || nombres.isEmpty() || correo.isEmpty()
                || apellidos.isEmpty()
                || telefono.isEmpty()) {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "Verifique los datos ingresados"
                );
                return;
            }

            Pasajero pasajero = new Pasajero(
                codigo, nombres, apellidos, telefono,correo, ""
            );

            if (servicio.registrar(pasajero)) {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "Pasajero registrado correctamente"
                );

                actualizarTabla();
                aplicarFiltros();

            } else {

                javax.swing.JOptionPane.showMessageDialog(
                    this, "El pasajero ya está registrado"
                );
            }

        } catch (IllegalArgumentException ex) {

            javax.swing.JOptionPane.showMessageDialog(
                this, "Ingrese datos validos"
            );
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed

    }//GEN-LAST:event_txtCodigoActionPerformed

    private void txtContrasenaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContrasenaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContrasenaActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:

        String codigo = txtCodigo.getText().trim();
        String pasajero = txtNombres.getText().trim();

        if (codigo.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(
                this, "Ingrese el codigo a eliminar");
            return;
        }

        int respuesta = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "¿Desea eliminar al pasajero " + pasajero + "?",
            "Confirmar eliminación",
            javax.swing.JOptionPane.YES_NO_OPTION
        );

        if (respuesta == javax.swing.JOptionPane.YES_OPTION) {

            if (servicio.eliminar(codigo)) {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Pasajero eliminado correctamente");

                actualizarTabla();
                aplicarFiltros();

                txtCodigo.setText("");
                txtCorreo.setText("");
                txtNombres.setText("");
                txtApellidos.setText("");
                txtTelefono.setText("");
                txtContrasena.setText("");

            } else {
                javax.swing.JOptionPane.showMessageDialog(
                    this, "Pasajero no encontrado");
            }
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void txtCorreoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCorreoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCorreoActionPerformed

    private void txtBuscarNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarNombreActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmPasajeros().setVisible(true));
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
    private javax.swing.JComboBox<String> cboOrdenar;
    private javax.swing.JCheckBox chkInvertir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblApellidos;
    private javax.swing.JLabel lblBuscarNombre;
    private javax.swing.JLabel lblContrasena;
    private javax.swing.JLabel lblCorreo;
    private javax.swing.JLabel lblDatosPasajero;
    private javax.swing.JLabel lblFilasPagina;
    private javax.swing.JLabel lblNombres;
    private javax.swing.JLabel lblOrdenarPor;
    private javax.swing.JLabel lblPaginaActual;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalRegistros;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JPanel pnlHerramientas;
    private javax.swing.JTable tblPasajeros;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtBuscarNombre;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtContrasena;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
