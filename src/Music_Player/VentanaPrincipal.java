package Music_Player;

import Music_Player.Playlist;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class VentanaPrincipal extends JFrame {

    private static final int TAM_IMAGEN = 280;

    private Playlist lista;
    private final ReproductorAudio reproductor = new ReproductorAudio();
    private final DefaultListModel<Cancion> modelo = new DefaultListModel<>();
    private final JList<Cancion> listaVisual = new JList<>(modelo);

    private final JLabel lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
    private final JLabel lblNombre = new JLabel("Ninguna canción seleccionada", SwingConstants.CENTER);
    private final JLabel lblDetalle = new JLabel(" ", SwingConstants.CENTER);
    private final JProgressBar barra = new JProgressBar(0, 100);
    private final JLabel lblTiempo = new JLabel("00:00 / 00:00", SwingConstants.CENTER);

    private Cancion cancionActual;

    public VentanaPrincipal() {
        super("Reproductor de Música");
        construirInterfaz();
        cargarDatos();
        reproductor.setAlTerminar(this::reproducirSiguiente);

        new Timer(300, e -> actualizarProgreso()).start();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        listaVisual.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(listaVisual);
        scroll.setBorder(BorderFactory.createTitledBorder("Lista de reproducción"));
        scroll.setPreferredSize(new Dimension(400, 0));
        add(scroll, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        lblImagen.setPreferredSize(new Dimension(TAM_IMAGEN, TAM_IMAGEN));
        lblImagen.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        centro.add(lblImagen, BorderLayout.CENTER);

        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 16f));
        JPanel info = new JPanel(new GridLayout(5, 1, 0, 3));
        info.add(lblNombre);
        info.add(lblDetalle);
        info.add(barra);
        info.add(lblTiempo);

        JSlider sliderVolumen = new JSlider(0, 100, 100);
        sliderVolumen.addChangeListener(e -> reproductor.setVolumen(sliderVolumen.getValue()));
        JPanel filaVolumen = new JPanel(new BorderLayout(8, 0));
        filaVolumen.add(new JLabel("Volumen"), BorderLayout.WEST);
        filaVolumen.add(sliderVolumen, BorderLayout.CENTER);
        info.add(filaVolumen);
        centro.add(info, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botones.add(crearBoton("▶ Play", e -> reproducir()));
        botones.add(crearBoton("⏸ Pause", e -> pausar()));
        botones.add(crearBoton("⏹ Stop", e -> detener()));
        botones.add(crearBoton("Add", e -> agregarCancion()));
        botones.add(crearBoton("Select", e -> seleccionarCancion()));
        botones.add(crearBoton("Remove", e -> eliminarCancion()));
        add(botones, BorderLayout.SOUTH);

        listaVisual.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    seleccionarCancion();
                }
            }
        });
    }

    private JButton crearBoton(String texto, java.awt.event.ActionListener accion) {
        JButton b = new JButton(texto);
        b.addActionListener(accion);
        return b;
    }

    private void reproducir() {
        if (!reproductor.haySeleccion()) {
            if (listaVisual.getSelectedValue() != null) {
                seleccionarCancion();
            } else {
                aviso("Selecciona una canción de la lista primero.");
            }
            return;
        }
        reproductor.play();
    }

    private void pausar() {
        reproductor.pause();
    }

    private void detener() {
        reproductor.stop();
        barra.setValue(0);
        actualizarTiempo(0);
    }

    private void reproducirSiguiente() {
        int actual = modelo.indexOf(cancionActual);
        if (actual >= 0 && actual + 1 < modelo.size()) {
            listaVisual.setSelectedIndex(actual + 1);
            seleccionarCancion();
        } else {
            detener();
        }
    }

    private void seleccionarCancion() {
        Cancion c = listaVisual.getSelectedValue();
        if (c == null) {
            aviso("Selecciona una canción de la lista.");
            return;
        }
        try {
            reproductor.cargar(c);
            cancionActual = c;
            mostrarInformacion(c);
            reproductor.play();
        } catch (Exception ex) {
            error("No se pudo reproducir la canción:\n" + ex.getMessage());
        }
    }

    private void agregarCancion() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Selecciona una canción (WAV)");
        chooser.setFileFilter(new FileNameExtensionFilter("Audio WAV (*.wav)", "wav"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File audio = chooser.getSelectedFile();
        int duracion;
        try {
            duracion = ReproductorAudio.obtenerDuracion(audio);
        } catch (UnsupportedAudioFileException | IOException ex) {
            error("Archivo de audio no válido o no soportado (usa WAV).");
            return;
        }

        String nombreBase = audio.getName().replaceFirst("\\.[^.]+$", "");
        JTextField txtNombre = new JTextField(nombreBase, 20);
        JTextField txtArtista = new JTextField(20);
        JTextField txtGenero = new JTextField(20);
        JLabel lblRutaImg = new JLabel("(ninguna)");
        final String[] imagen = {""};

        JButton btnImg = new JButton("Elegir imagen...");
        btnImg.addActionListener(e -> {
            JFileChooser ic = new JFileChooser();
            ic.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "jpeg", "png", "gif"));
            if (ic.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imagen[0] = ic.getSelectedFile().getAbsolutePath();
                lblRutaImg.setText(ic.getSelectedFile().getName());
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);
        form.add(new JLabel("Artista:"));
        form.add(txtArtista);
        form.add(new JLabel("Género:"));
        form.add(txtGenero);
        form.add(btnImg);
        form.add(lblRutaImg);
        form.add(new JLabel("Duración:"));
        form.add(new JLabel(String.format("%02d:%02d", duracion / 60, duracion % 60)));

        int r = JOptionPane.showConfirmDialog(this, form, "Datos de la canción",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }

        String nombre = txtNombre.getText().trim();
        String artista = txtArtista.getText().trim();
        String genero = txtGenero.getText().trim();
        if (nombre.isEmpty() || artista.isEmpty() || genero.isEmpty()) {
            aviso("Nombre, artista y género son obligatorios.");
            return;
        }

        try {
            Cancion nueva = lista.agregar(nombre, artista, duracion, imagen[0], genero, audio.getAbsolutePath());
            modelo.addElement(nueva);
        } catch (IOException ex) {
            error("No se pudo guardar la canción: " + ex.getMessage());
        }
    }

    private void eliminarCancion() {
        int indice = listaVisual.getSelectedIndex();
        if (indice < 0) {
            aviso("Selecciona la canción que deseas eliminar.");
            return;
        }
        Cancion c;
        try {
            c = lista.eliminar(indice);
        } catch (IOException ex) {
            error("No se pudo eliminar la canción: " + ex.getMessage());
            return;
        }
        modelo.remove(indice);

        if (c == cancionActual) {
            reproductor.liberar();
            cancionActual = null;
            limpiarInformacion();
        }
    }

    private void cargarDatos() {
        try {
            lista = new Playlist();
            lista.cargar();
            for (Cancion c : lista.getCanciones()) {
                modelo.addElement(c);
            }
        } catch (IOException ex) {
            error("No se pudo abrir los archivos de datos: " + ex.getMessage());
            System.exit(1);
        }
    }

    private void mostrarInformacion(Cancion c) {
        lblNombre.setText(c.getNombre());
        lblDetalle.setText(c.getArtista() + " • " + c.getGenero());
        barra.setValue(0);
        actualizarTiempo(0);

        ImageIcon icono = null;
        if (!c.getRutaImagen().isEmpty() && new File(c.getRutaImagen()).exists()) {
            Image img = new ImageIcon(c.getRutaImagen()).getImage()
                    .getScaledInstance(TAM_IMAGEN, TAM_IMAGEN, Image.SCALE_SMOOTH);
            icono = new ImageIcon(img);
        }
        lblImagen.setIcon(icono);
        lblImagen.setText(icono == null ? "Sin imagen" : "");
    }

    private void limpiarInformacion() {
        lblNombre.setText("Ninguna canción seleccionada");
        lblDetalle.setText(" ");
        lblImagen.setIcon(null);
        lblImagen.setText("Sin imagen");
        barra.setValue(0);
        lblTiempo.setText("00:00 / 00:00");
    }

    private void actualizarProgreso() {
        if (cancionActual == null) {
            return;
        }
        barra.setValue(reproductor.getProgreso());
        actualizarTiempo(reproductor.getSegundoActual());
    }

    private void actualizarTiempo(int segundos) {
        if (cancionActual == null) {
            return;
        }
        lblTiempo.setText(String.format("%02d:%02d / %s",
                segundos / 60, segundos % 60, cancionActual.duracionFormat()));
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
