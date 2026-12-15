package es.studium.videojuegos;

import java.util.Properties;

import javax.swing.UIManager;

import com.jtattoo.plaf.mint.MintLookAndFeel;

public class Principal {

	void main() {
		try {
			Properties props = new Properties();

            props.put("logoString", "");

            props.put("windowDecoration", "on"); 
            props.put("macStyleWindowDecoration", "on");
            props.put("centerWindowTitle", "on");

            props.put("macStyleScrollBar", "on");
            props.put("textAntiAliasing", "on");

            props.put("controlTextFont", "Segoe UI PLAIN 13");
            props.put("systemTextFont", "Segoe UI PLAIN 13");
            props.put("userTextFont", "Segoe UI PLAIN 13");
            props.put("menuTextFont", "Segoe UI PLAIN 13");
            props.put("windowTitleFont", "Segoe UI BOLD 14");

            MintLookAndFeel.setCurrentTheme(props);
			UIManager.setLookAndFeel("com.jtattoo.plaf.mint.MintLookAndFeel");
			
			Vista vista = new Vista();
			Modelo modelo = new Modelo();
			new Controlador(vista, modelo);
			Utilidades.guardarLog("INFO", Utilidades.formatearTexto(
					"INFO",
					Principal.class.getSimpleName(),
					null,
					"Inicio de la aplicación"
					));
		}
		catch(Exception e) {
			Utilidades.guardarLog("ERROR", Utilidades.formatearTexto(
					"ERROR",
					Principal.class.getSimpleName(),
					null,
					"Fallo al iniciar la aplicación: " + e.getMessage()
					));
			Dialogo.mostrarError(null, "Error", "No se pudo iniciar la aplicación: " + e.getMessage());
		}
	}
}
