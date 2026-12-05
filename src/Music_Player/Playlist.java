package Music_Player;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author Garrett-PC
 */
public class Playlist {

    private final List<Cancion> canciones = new ArrayList<>();
    private final CancionesFile manager;

    public Playlist() throws IOException {
        manager = new CancionesFile();
    }

    public Cancion agregar(String nombre, String artista, int duracion,
            String rutaImagen, String genero, String rutaArchivo) throws IOException {
        Cancion c = manager.addCancion(nombre, artista, duracion, rutaImagen, genero, rutaArchivo);
        canciones.add(c);
        return c;
    }

    public Cancion eliminar(int indice) throws IOException {
        Cancion c = canciones.get(indice);
        manager.eliminarCancion(c.getCodigo());
        return canciones.remove(indice);
    }

    public Cancion obtener(int indice) {
        return canciones.get(indice);
    }

    public List<Cancion> getCanciones() {
        return canciones;
    }

    public void cargar() throws IOException {
        canciones.clear();
        canciones.addAll(manager.listarCanciones());
    }
}
