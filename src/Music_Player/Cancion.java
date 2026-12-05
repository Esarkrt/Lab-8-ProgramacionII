package Music_Player;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Garrett-PC
 */
public class Cancion {

    private final String nombre;
    private final String artista;
    private final int duracionSegundos;
    private final String rutaImagen;
    private final String genero;
    private final String rutaArchivo;
    private int codigo = -1;

    public Cancion(String nombre, String artista, int duracionSegundos,
            String rutaImagen, String genero, String rutaArchivo) {
        this.nombre = nombre;
        this.artista = artista;
        this.duracionSegundos = duracionSegundos;
        this.rutaImagen = rutaImagen;
        this.genero = genero;
        this.rutaArchivo = rutaArchivo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getArtista() {
        return artista;
    }

    public int getDuracionSegundos() {
        return duracionSegundos;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public String getGenero() {
        return genero;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String duracionFormat() {
        return String.format("%02d:%02d", duracionSegundos / 60, duracionSegundos % 60);
    }

    @Override
    public String toString() {
        return nombre + " - " + artista + "  (" + duracionFormat() + ")  [" + genero + "]";
    }
}
