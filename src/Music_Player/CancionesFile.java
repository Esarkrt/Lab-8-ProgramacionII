package Music_Player;


import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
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
public class CancionesFile {

    private final RandomAccessFile rcods, rcans;

    public CancionesFile() throws IOException {
        File mf = new File("Musica");
        mf.mkdir();
        rcods = new RandomAccessFile("Musica/codigos.mus", "rw");
        rcans = new RandomAccessFile("Musica/canciones.mus", "rw");

        initCodigo();
    }

    private void initCodigo() throws IOException {
        if (rcods.length() == 0) {
            rcods.writeInt(1);
        }
    }

    private int getCode() throws IOException {
        rcods.seek(0);
        int code = rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code + 1);

        return code;
    }

    public Cancion addCancion(String nombre, String artista, int duracion,
            String rutaImagen, String genero, String rutaArchivo) throws IOException {
        int code = getCode();
        createCancionFolder(code);
        String imagenGuardada = copiarImagen(code, rutaImagen);

        rcans.seek(rcans.length());
        rcans.writeInt(code);
        rcans.writeBoolean(true);
        rcans.writeUTF(nombre);
        rcans.writeUTF(artista);
        rcans.writeInt(duracion);
        rcans.writeUTF(imagenGuardada);
        rcans.writeUTF(genero);
        rcans.writeUTF(rutaArchivo);

        Cancion c = new Cancion(nombre, artista, duracion, imagenGuardada, genero, rutaArchivo);
        c.setCodigo(code);
        return c;
    }

    public void eliminarCancion(int code) throws IOException {
        rcans.seek(0);
        while (rcans.getFilePointer() < rcans.length()) {
            if (rcans.readInt() == code) {
                rcans.writeBoolean(false);
                borrarCarpeta(code);
                return;
            }
            saltarCampos();
        }
    }

    public List<Cancion> listarCanciones() throws IOException {
        List<Cancion> canciones = new ArrayList<>();
        rcans.seek(0);
        while (rcans.getFilePointer() < rcans.length()) {
            int code = rcans.readInt();
            boolean activa = rcans.readBoolean();
            String nombre = rcans.readUTF();
            String artista = rcans.readUTF();
            int duracion = rcans.readInt();
            String imagen = rcans.readUTF();
            String genero = rcans.readUTF();
            String archivo = rcans.readUTF();

            if (activa) {
                Cancion c = new Cancion(nombre, artista, duracion, imagen, genero, archivo);
                c.setCodigo(code);
                canciones.add(c);
            }
        }
        return canciones;
    }

    private void saltarCampos() throws IOException {
        rcans.readBoolean();
        rcans.readUTF();
        rcans.readUTF();
        rcans.readInt();
        rcans.readUTF();
        rcans.readUTF();
        rcans.readUTF();
    }

    public String cancionFolder(int code) {
        return "Musica/cancion" + code;
    }

    public void createCancionFolder(int code) throws IOException {
        File edir = new File(cancionFolder(code));
        edir.mkdir();
    }

    private String copiarImagen(int code, String rutaImagen) throws IOException {
        if (rutaImagen == null || rutaImagen.isEmpty()) {
            return "";
        }
        File origen = new File(rutaImagen);
        String nombre = origen.getName();
        int punto = nombre.lastIndexOf('.');
        String extension = punto >= 0 ? nombre.substring(punto) : "";
        File destino = new File(cancionFolder(code), "imagen" + extension);
        Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return destino.getPath();
    }

    private void borrarCarpeta(int code) {
        File dir = new File(cancionFolder(code));
        File[] archivos = dir.listFiles();
        if (archivos != null) {
            for (File f : archivos) {
                f.delete();
            }
        }
        dir.delete();
    }
}
