package aplicativotaxi.oferta;

import aplicativotaxi.enums.EstadoOferta;
import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.records.OpcionUsuario;
import aplicativotaxi.records.OpcionViajes;
import aplicativotaxi.viajes.ViajesServicio;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Oliver Cavsa
 */
public class FrmHistorialOferta extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmHistorialOferta.class.getName());

    private final ViajesServicio viajesServicio = new ViajesServicio();
    private final OfertaServicio ofertaServicio = new OfertaServicio();
    private final Consumer<OpcionViajes> abrirViaje;

    public FrmHistorialOferta() {
        this(null);
    }

    public FrmHistorialOferta(Consumer<OpcionViajes> abrirViaje) {
        this.abrirViaje = abrirViaje;
        initComponents();

        tblOfertas1.setDefaultEditor(Object.class, null);
        cboFiltrarEstado.addItem("Todos");
        for (EstadoOferta estado : EstadoOferta.values()) {
            cboFiltrarEstado.addItem(estado.name());
        }
        cboFiltrarEstado.addActionListener(evt -> cargarOfertas());

        cargarViajes();
        pack();
    }

    private void cargarViajes() {
        try {
            viajesServicio.recargar();
            var modelo = new javax.swing.DefaultComboBoxModel<OpcionViajes>();
            for (var viaje : viajesServicio.listar()) {
                if (viaje.getEstado() != EstadoViaje.PENDIENTE ) {
                    modelo.addElement(new OpcionViajes(viaje.getId(),
                            viaje.getOrigen(), viaje.getDestino(), viaje.getEstado()));
                }
            }
            modelo.setSelectedItem(null);
            cboViajes.setModel(modelo);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        cargarOfertas();
    }

    private void cargarOfertas() {
        DefaultTableModel modelo = (DefaultTableModel) tblOfertas1.getModel();
        modelo.setRowCount(0);
        OpcionViajes viaje = (OpcionViajes) cboViajes.getSelectedItem();
        if (viaje == null) {
            return;
        }

        String filtro = (String) cboFiltrarEstado.getSelectedItem();
        try {
            ofertaServicio.listarPorViaje(viaje.id()).stream()
                    .filter(oferta -> "Todos".equals(filtro)
                            || oferta.getEstado().name().equals(filtro))
                    .forEach(oferta -> modelo.addRow(new Object[]{
                oferta.getId(), oferta.getChofer().getNombres(),
                oferta.getMonto(), oferta.getEstado(), oferta.getFecha()
            }));
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblOfertas = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        cboViajes = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cboFiltrarEstado = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblOfertas1 = new javax.swing.JTable();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblOfertas.setBackground(new java.awt.Color(0, 51, 51));
        lblOfertas.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblOfertas.setForeground(new java.awt.Color(255, 255, 255));
        lblOfertas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOfertas.setText("  Historial de ofertas");
        lblOfertas.setOpaque(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder(null, "Nueva oferta", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 24)))); // NOI18N

        cboViajes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cboViajes.addActionListener(this::cboViajesActionPerformed);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setText("Viaje");

        cboFiltrarEstado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Estado de oferta");

        tblOfertas1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Chofer", "Monto (S/ )", "Estado", "Fecha"
            }
        ));
        jScrollPane2.setViewportView(tblOfertas1);
        if (tblOfertas1.getColumnModel().getColumnCount() > 0) {
            tblOfertas1.getColumnModel().getColumn(0).setMinWidth(60);
            tblOfertas1.getColumnModel().getColumn(0).setPreferredWidth(60);
            tblOfertas1.getColumnModel().getColumn(0).setMaxWidth(60);
        }

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(cboViajes, 0, 536, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addGap(40, 40, 40)
                .addComponent(cboFiltrarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cboViajes, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(cboFiltrarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 265, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnCerrar.setBackground(new java.awt.Color(0, 51, 51));
        btnCerrar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnCerrar.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(lblOfertas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(lblOfertas)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboViajesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboViajesActionPerformed
        if (!"Todos".equals(cboFiltrarEstado.getSelectedItem())) {
            cboFiltrarEstado.setSelectedItem("Todos");
        } else {
            cargarOfertas();
        }
    }//GEN-LAST:event_cboViajesActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_btnCerrarActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmHistorialOferta().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JComboBox<String> cboFiltrarEstado;
    private javax.swing.JComboBox<OpcionViajes> cboViajes;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblOfertas;
    private javax.swing.JTable tblOfertas1;
    // End of variables declaration//GEN-END:variables
}
