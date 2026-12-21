package es.studium.videojuegos;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class Controlador implements ActionListener {

	private static final String PREFIJO_MODIFICAR = "MODIFICAR_";
	private static final String PREFIJO_ELIMINAR = "ELIMINAR_";

	private Vista v;
	private Modelo m;
	private VideojuegosManager manager;

	private int idEnEdicion = 0;

	public Controlador(Vista vista, Modelo modelo) {
		this.v = vista;
		this.m = modelo;
		this.manager = new VideojuegosManager(modelo.getSessionFactory());

		v.getBtnRegistrar().addActionListener(this);
		v.getBtnConsultar().addActionListener(this);
		v.getBtnGuardar().addActionListener(this);
		v.getBtnVolverRegistro().addActionListener(this);
		v.getBtnVolverConsulta().addActionListener(this);

		v.getVentana().addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				m.cerrar();
				Utilidades.registrar("INFO", Controlador.class.getSimpleName(), null,
						"Cierre de la aplicación");
			}
		});
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();
		String comando = e.getActionCommand();

		try {
			if (origen == v.getBtnRegistrar()) {
				irAlta();
			} else if (origen == v.getBtnConsultar()) {
				irConsulta();
			} else if (origen == v.getBtnGuardar()) {
				guardar();
			} else if (origen == v.getBtnVolverRegistro()) {
				volverDesdeRegistro();
			} else if (origen == v.getBtnVolverConsulta()) {
				v.mostrarPanel(Vista.HOME);
			} else if (comando != null && comando.startsWith(PREFIJO_MODIFICAR)) {
				irModificacion(extraerId(comando, PREFIJO_MODIFICAR));
			} else if (comando != null && comando.startsWith(PREFIJO_ELIMINAR)) {
				eliminar(extraerId(comando, PREFIJO_ELIMINAR));
			}
		} catch (ValidacionException ex) {
			Dialogo.mostrarError(v.getVentana(), "Datos no válidos", ex.getMessage());
		} catch (PersistenciaException ex) {
			Dialogo.mostrarError(v.getVentana(), "Error de base de datos", ex.getMessage());
		} catch (RuntimeException ex) {
			Utilidades.registrar("ERROR", Controlador.class.getSimpleName(), null,
					"Error inesperado: " + ex);
			Dialogo.mostrarError(v.getVentana(), "Error", "Se ha producido un error inesperado: " + ex.getMessage());
		}
	}

	private void irAlta() {
		idEnEdicion = 0;
		v.prepararAlta();
		v.mostrarPanel(Vista.REGISTRO);
	}

	private void irConsulta() throws PersistenciaException {
		recargarLista();
		v.mostrarPanel(Vista.CONSULTA);
	}

	private void irModificacion(int id) throws ValidacionException, PersistenciaException {
		Videojuego videojuego = manager.buscarPorId(id);
		idEnEdicion = id;
		v.prepararModificacion(videojuego);
		v.mostrarPanel(Vista.REGISTRO);
	}

	private void guardar() throws ValidacionException, PersistenciaException {
		Videojuego videojuego = new Videojuego(
				idEnEdicion,
				v.getTextoTitulo(),
				v.getTextoPlataforma(),
				VideojuegosManager.parsearPrecio(v.getTextoPrecio()));

		if (idEnEdicion == 0) {
			Videojuego creado = manager.crear(videojuego);
			Dialogo.mostrarInfo(v.getVentana(), "Videojuego registrado",
					"Se ha registrado \"" + creado.getTitulo() + "\" con id " + creado.getIdVideojuego());
		} else {
			Videojuego actualizado = manager.actualizar(videojuego);
			Dialogo.mostrarInfo(v.getVentana(), "Videojuego modificado",
					"Se ha modificado \"" + actualizado.getTitulo() + "\"");
		}

		idEnEdicion = 0;
		v.limpiarFormulario();
		irConsulta();
	}

	private void eliminar(int id) throws ValidacionException, PersistenciaException {
		Videojuego videojuego = manager.buscarPorId(id);
		boolean confirmado = Dialogo.confirmar(v.getVentana(), "Eliminar videojuego",
				"¿Seguro que desea eliminar \"" + videojuego.getTitulo() + "\" (" + videojuego.getPlataforma() + ")?");
		if (!confirmado) {
			return;
		}
		manager.eliminar(id);
		Dialogo.mostrarInfo(v.getVentana(), "Videojuego eliminado",
				"Se ha eliminado \"" + videojuego.getTitulo() + "\"");
		recargarLista();
	}

	private void volverDesdeRegistro() throws PersistenciaException {
		boolean estabaModificando = idEnEdicion != 0;
		idEnEdicion = 0;
		v.limpiarFormulario();
		if (estabaModificando) {
			irConsulta();
		} else {
			v.mostrarPanel(Vista.HOME);
		}
	}

	private void recargarLista() throws PersistenciaException {
		List<Videojuego> videojuegos = manager.listarTodos();
		v.cargarVideojuegos(videojuegos, this);
	}

	private int extraerId(String comando, String prefijo) throws ValidacionException {
		try {
			return Integer.parseInt(comando.substring(prefijo.length()));
		} catch (NumberFormatException ex) {
			throw new ValidacionException("Identificador de videojuego no válido: " + comando);
		}
	}

}
