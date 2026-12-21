package es.studium.videojuegos;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Utilidades {

	public static void registrar(String nivel, String clase, Videojuego videojuego, String texto) {
		guardarLog(nivel, formatearTexto(nivel, clase, videojuego, texto));
	}

	private static String formatearTexto(String nivel, String clase, Videojuego videojuego, String texto) {
		LocalDateTime timestamp = LocalDateTime.now();
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		String usuario = System.getProperty("user.name");
		String titulo = "-";
		if (videojuego != null) {
			titulo = videojuego.getTitulo();
		}
		return "[" + timestamp.format(formato) + "] [" + usuario + "] [" + nivel + "] [" + clase + "] [" + titulo + "] " + texto;
	}

	private static void guardarLog(String nivel, String textoFormateado) {
		try {
			LocalDateTime timestamp = LocalDateTime.now();
			DateTimeFormatter formatoMes = DateTimeFormatter.ofPattern("MMMM", Locale.forLanguageTag("es"));
			DateTimeFormatter formatoFichero = DateTimeFormatter.ofPattern("dd_MM_yyyy");

			String mesMinuscula = timestamp.format(formatoMes);
			String nombreDirectorio = mesMinuscula.substring(0, 1).toUpperCase() + mesMinuscula.substring(1);
			String nombreFichero = timestamp.format(formatoFichero).concat(".txt");

			String nombreTipo = "Historico";
			if (nivel.equals("ERROR")) {
				nombreTipo = "Errores";
			}

			File carpetaLog = new File("Logs");
			File carpetaTipo = new File(carpetaLog, nombreTipo);
			File carpetaMes = new File(carpetaTipo, nombreDirectorio);

			if (!carpetaMes.exists()) {
				carpetaMes.mkdirs();
			}

			File archivoTxt = new File(carpetaMes, nombreFichero);

			try (
				FileWriter fw = new FileWriter(archivoTxt, StandardCharsets.UTF_8, true);
				BufferedWriter bw = new BufferedWriter(fw);
				PrintWriter salida = new PrintWriter(bw)
			) {
				salida.println(textoFormateado);
			}
		} catch (IOException ioe) {
			System.err.println("Error de archivo: " + ioe.getMessage());
		}
	}
}