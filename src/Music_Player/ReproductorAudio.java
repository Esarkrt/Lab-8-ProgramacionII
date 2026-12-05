/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Music_Player;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.SwingUtilities;

public class ReproductorAudio {

    private volatile Clip clip;
    private int volumen = 100;
    private volatile boolean reproduciendo = false;
    private Runnable alTerminar;

    public static int obtenerDuracion(File file) throws UnsupportedAudioFileException, IOException {
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(file)) {
            AudioFormat format = ais.getFormat();
            return (int) Math.round(ais.getFrameLength() / format.getFrameRate());
        }
    }

    public void cargar(Cancion cancion) throws Exception {
        liberar();
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(new File(cancion.getRutaArchivo()))) {
            clip = AudioSystem.getClip();
            clip.open(ais);
        }
        aplicarVolumen();

        final Clip actual = clip;
        actual.addLineListener(evento -> {
            if (evento.getType() == LineEvent.Type.STOP && reproduciendo && actual == clip) {
                reproduciendo = false;
                if (alTerminar != null) {
                    SwingUtilities.invokeLater(alTerminar);
                }
            }
        });
    }

    public void setAlTerminar(Runnable accion) {
        this.alTerminar = accion;
    }

    public void setVolumen(int porcentaje) {
        volumen = Math.max(0, Math.min(100, porcentaje));
        aplicarVolumen();
    }

    private void aplicarVolumen() {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db = (volumen == 0)
                ? control.getMinimum()
                : (float) (20.0 * Math.log10(volumen / 100.0));
        control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), db)));
    }

    public void play() {
        if (clip == null) {
            return;
        }
        if (clip.getFramePosition() >= clip.getFrameLength()) {
            clip.setFramePosition(0);
        }
        reproduciendo = true;
        clip.start();
    }

    public void pause() {
        if (clip != null && clip.isRunning()) {
            reproduciendo = false;
            clip.stop();
        }
    }

    public void stop() {
        if (clip == null) {
            return;
        }
        reproduciendo = false;
        clip.stop();
        clip.setFramePosition(0);
    }

    public void liberar() {
        if (clip != null) {
            reproduciendo = false;
            clip.stop();
            clip.close();
            clip = null;
        }
    }

    public boolean haySeleccion() {
        return clip != null;
    }

    public int getProgreso() {
        if (clip == null || clip.getFrameLength() == 0) {
            return 0;
        }
        return (int) (100L * clip.getFramePosition() / clip.getFrameLength());
    }

    public int getSegundoActual() {
        return clip == null ? 0 : (int) (clip.getMicrosecondPosition() / 1_000_000);
    }
}
