package es.studium.videojuegos;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Vista {

	public static final String HOME = "HOME";
	public static final String REGISTRO = "REGISTRO";
	public static final String CONSULTA = "CONSULTA";

	private static final Color AZUL_OSCURO = new Color(9, 20, 44);
	private static final Color AZUL_CLARO = new Color(32, 58, 104);
	private static final Color DORADO = new Color(212, 175, 55);
	private static final Color BLANCO = Color.WHITE;
	private static final Color TEXTO_SUAVE = new Color(185, 205, 240);
	private static final Color FONDO_TARJETA = new Color(9, 20, 44, 205);
	private static final Color BORDE_TARJETA = new Color(212, 175, 55, 130);
	private static final Color FONDO_CAMPO = new Color(245, 246, 250);

	private static final Map<String, BufferedImage> CACHE_IMAGENES = new HashMap<>();
	private static final Map<String, ImageIcon> CACHE_ICONOS = new HashMap<>();
	private static final Set<String> IMAGENES_AVISADAS = new HashSet<>();

	private JFrame ventana = new JFrame("GameZone - Administración");
	private CardLayout paneles = new CardLayout();
	private JPanel panelPrincipal = new JPanel(paneles);

	private JButton btnRegistrar = crearBoton("Registrar Videojuego", "registrar.png");
	private JButton btnConsultar = crearBoton("Consultar Videojuegos", "consultar.png");

	private JLabel lblTituloRegistro = crearTitulo("Registrar Videojuego", 24);
	private JLabel lblModificando = new JLabel();
	private JTextField txtTitulo = crearCampo();
	private JTextField txtPlataforma = crearCampo();
	private JTextField txtPrecio = crearCampo();
	private JButton btnGuardar = crearBoton("Registrar", "guardar.png");
	private JButton btnVolverRegistro = crearBoton("Volver", "volver.png");

	private JPanel panelLista = panelTransparente();
	private JButton btnVolverConsulta = crearBoton("Volver", "volver.png");

	public Vista() {
		panelPrincipal.setBackground(AZUL_OSCURO);
		panelPrincipal.add(crearPanelHome(), HOME);
		panelPrincipal.add(crearPanelRegistro(), REGISTRO);
		panelPrincipal.add(crearPanelConsulta(), CONSULTA);

		ventana.add(panelPrincipal);
		ventana.setSize(900, 550);
		ventana.setResizable(false);
		ventana.setLocationRelativeTo(null);
		ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		ImageIcon icono = cargarIcono("logo.png", 64);
		if (icono != null) {
			ventana.setIconImage(icono.getImage());
		}

		mostrarPanel(HOME);
		ventana.setVisible(true);
	}

	private JPanel crearPanelHome() {
		PanelFondo panel = new PanelFondo("fondo.jpg", 150);
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		panel.add(Box.createVerticalGlue());

		ImageIcon logo = cargarIcono("logo.png", 130);
		if (logo != null) {
			JLabel lblLogo = new JLabel(logo);
			lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
			panel.add(lblLogo);
			panel.add(Box.createVerticalStrut(20));
		}

		panel.add(crearFilaCentrada(crearPanelBienvenida()));
		panel.add(Box.createVerticalStrut(35));
		panel.add(crearFilaCentrada(panelBotones(30, btnRegistrar, btnConsultar)));
		panel.add(Box.createVerticalGlue());
		return panel;
	}

	private JPanel crearPanelBienvenida() {
		PanelTarjeta tarjeta = crearTarjeta(null, 20);
		tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
		tarjeta.setBorder(BorderFactory.createEmptyBorder(22, 32, 22, 32));

		JLabel lblBienvenida = crearTitulo("Bienvenido al panel de administración de GameZone", 28);
		lblBienvenida.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel lblInstrucciones = crearLabel(
				"Seleccione una de las opciones para comenzar a trabajar con la base de datos",
				new Font("SansSerif", Font.PLAIN, 16), BLANCO, SwingConstants.CENTER);
		lblInstrucciones.setAlignmentX(Component.CENTER_ALIGNMENT);

		tarjeta.add(lblBienvenida);
		tarjeta.add(Box.createVerticalStrut(12));
		tarjeta.add(lblInstrucciones);
		return tarjeta;
	}

	private JPanel crearPanelRegistro() {
		JPanel contenido = panelTransparente(new BorderLayout(0, 18));
		contenido.setBorder(BorderFactory.createEmptyBorder(20, 45, 20, 45));

		PanelTarjeta cabecera = crearTarjeta(null, 18);
		cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
		cabecera.setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
		lblTituloRegistro.setAlignmentX(Component.CENTER_ALIGNMENT);
		lblModificando.setFont(new Font("SansSerif", Font.ITALIC, 14));
		lblModificando.setForeground(TEXTO_SUAVE);
		lblModificando.setOpaque(false);
		lblModificando.setAlignmentX(Component.CENTER_ALIGNMENT);
		cabecera.add(lblTituloRegistro);
		cabecera.add(Box.createVerticalStrut(6));
		cabecera.add(lblModificando);

		JPanel formulario = panelTransparente(new GridLayout(3, 2, 18, 18));
		formulario.add(crearEtiqueta("Título:"));
		formulario.add(txtTitulo);
		formulario.add(crearEtiqueta("Plataforma:"));
		formulario.add(txtPlataforma);
		formulario.add(crearEtiqueta("Precio:"));
		formulario.add(txtPrecio);

		PanelTarjeta tarjeta = crearTarjeta(new GridBagLayout(), 18);
		tarjeta.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
		tarjeta.add(formulario);

		JPanel centro = panelTransparente(new GridBagLayout());
		centro.add(tarjeta);

		JPanel botones = panelBotones(30, btnGuardar, btnVolverRegistro);

		contenido.add(crearFilaCentrada(cabecera), BorderLayout.NORTH);
		contenido.add(centro, BorderLayout.CENTER);
		contenido.add(botones, BorderLayout.SOUTH);
		return ponerCabecera(contenido);
	}

	private JPanel crearPanelConsulta() {
		JPanel contenido = panelTransparente(new BorderLayout(0, 16));
		contenido.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));

		panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));

		JScrollPane scroll = new JScrollPane(panelLista);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		contenido.add(crearFilaCentrada(crearTarjetaTitulo("Videojuegos registrados", 22)),
				BorderLayout.NORTH);
		contenido.add(scroll, BorderLayout.CENTER);
		contenido.add(panelBotones(0, btnVolverConsulta), BorderLayout.SOUTH);
		return ponerCabecera(contenido);
	}

	private JPanel ponerCabecera(JPanel contenido) {
		PanelTarjeta cabecera = new PanelTarjeta(new FlowLayout(FlowLayout.LEFT, 12, 8),
				new Color(9, 20, 44, 215), null, 0);
		cabecera.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, DORADO));

		ImageIcon logo = cargarIcono("logo.png", 40);
		if (logo != null) {
			cabecera.add(new JLabel(logo));
		}

		cabecera.add(crearLabel("GameZone", new Font("Serif", Font.BOLD, 22), DORADO, SwingConstants.LEFT));
		cabecera.add(crearLabel("|  Panel de administración", new Font("SansSerif", Font.PLAIN, 14),
				BLANCO, SwingConstants.LEFT));

		PanelFondo panel = new PanelFondo("fondo2.jpg", 150);
		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(contenido, BorderLayout.CENTER);
		return panel;
	}

	public void cargarVideojuegos(List<Videojuego> videojuegos, ActionListener listener) {
		panelLista.removeAll();

		if (videojuegos.isEmpty()) {
			PanelTarjeta tarjetaVacia = crearTarjeta(new GridBagLayout(), 16);
			tarjetaVacia.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
			tarjetaVacia.add(crearLabel("No hay videojuegos registrados",
					new Font("SansSerif", Font.ITALIC, 15), TEXTO_SUAVE, SwingConstants.CENTER));
			panelLista.add(crearFilaCentrada(tarjetaVacia));
		}

		for (Videojuego videojuego : videojuegos) {
			panelLista.add(crearFila(videojuego, listener));
			panelLista.add(Box.createVerticalStrut(10));
		}

		panelLista.revalidate();
		panelLista.repaint();
	}

	private JPanel crearFila(Videojuego videojuego, ActionListener listener) {
		PanelTarjeta fila = crearTarjeta(new BorderLayout(12, 0), 14);
		fila.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
		fila.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel datos = panelTransparente();
		datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));

		JLabel lblTitulo = crearLabel(videojuego.getIdVideojuego() + " · " + videojuego.getTitulo(),
				new Font("SansSerif", Font.BOLD, 16), BLANCO, SwingConstants.LEFT);
		lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblDetalle = crearLabel(videojuego.getPlataforma() + "   ·   "
				+ formatearPrecio(videojuego.getPrecio()),
				new Font("SansSerif", Font.PLAIN, 13), DORADO, SwingConstants.LEFT);
		lblDetalle.setAlignmentX(Component.LEFT_ALIGNMENT);

		datos.add(lblTitulo);
		datos.add(Box.createVerticalStrut(4));
		datos.add(lblDetalle);

		JPanel acciones = panelTransparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		acciones.add(crearBotonAccion("Modificar", "modificar.png",
				"MODIFICAR_" + videojuego.getIdVideojuego(), listener));
		acciones.add(crearBotonAccion("Eliminar", "desinstalar.png",
				"ELIMINAR_" + videojuego.getIdVideojuego(), listener));

		fila.add(datos, BorderLayout.CENTER);
		fila.add(acciones, BorderLayout.EAST);
		fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
		return fila;
	}

	public void prepararAlta() {
		lblTituloRegistro.setText("Registrar videojuego");
		lblModificando.setVisible(false);
		btnGuardar.setText("Registrar");
		limpiarFormulario();
	}

	public void prepararModificacion(Videojuego videojuego) {
		lblTituloRegistro.setText("Modificar videojuego");
		lblModificando.setText("Modificando videojuego: " + videojuego.getIdVideojuego() + " - "
				+ videojuego.getTitulo() + " " + videojuego.getPlataforma());
		lblModificando.setVisible(true);
		btnGuardar.setText("Guardar cambios");
		txtTitulo.setText(videojuego.getTitulo());
		txtPlataforma.setText(videojuego.getPlataforma());
		txtPrecio.setText(videojuego.getPrecio() == null ? "" : videojuego.getPrecio().toPlainString());
	}

	public void limpiarFormulario() {
		txtTitulo.setText("");
		txtPlataforma.setText("");
		txtPrecio.setText("");
	}

	public String getTextoTitulo() {
		return txtTitulo.getText();
	}

	public String getTextoPlataforma() {
		return txtPlataforma.getText();
	}

	public String getTextoPrecio() {
		return txtPrecio.getText();
	}

	public void mostrarPanel(String nombre) {
		paneles.show(panelPrincipal, nombre);
	}

	private String formatearPrecio(BigDecimal precio) {
		if (precio == null) {
			return "-";
		}
		return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES")).format(precio);
	}

	private JLabel crearTitulo(String texto, int tamano) {
		return crearLabel(texto, new Font("Serif", Font.BOLD, tamano), DORADO, SwingConstants.CENTER);
	}

	private JLabel crearEtiqueta(String texto) {
		return crearLabel(texto, new Font("SansSerif", Font.BOLD, 15), BLANCO, SwingConstants.RIGHT);
	}

	private static JLabel crearLabel(String texto, Font fuente, Color color, int alineacion) {
		JLabel label = new JLabel(texto, alineacion);
		label.setFont(fuente);
		label.setForeground(color);
		label.setOpaque(false);
		return label;
	}

	private JTextField crearCampo() {
		JTextField campo = new JTextField(20);
		campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
		campo.setForeground(AZUL_OSCURO);
		campo.setBackground(FONDO_CAMPO);
		campo.setCaretColor(AZUL_OSCURO);
		campo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(212, 175, 55, 160)),
				BorderFactory.createEmptyBorder(6, 8, 6, 8)));
		return campo;
	}

	private JButton crearBoton(String texto, String icono) {
		JButton boton = new JButton(texto);
		ImageIcon imagen = cargarIcono(icono, 24);
		if (imagen != null) {
			boton.setIcon(imagen);
			boton.setIconTextGap(10);
		}
		boton.setBackground(DORADO);
		boton.setForeground(AZUL_OSCURO);
		boton.setFont(new Font("SansSerif", Font.BOLD, 14));
		boton.setFocusPainted(false);
		boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return boton;
	}

	private JButton crearBotonAccion(String texto, String icono, String comando, ActionListener listener) {
		JButton boton = crearBoton(texto, icono);
		boton.setActionCommand(comando);
		boton.addActionListener(listener);
		return boton;
	}

	private static JPanel panelTransparente() {
		JPanel panel = new JPanel();
		panel.setOpaque(false);
		return panel;
	}

	private static JPanel panelTransparente(LayoutManager layout) {
		JPanel panel = new JPanel(layout);
		panel.setOpaque(false);
		return panel;
	}

	private static JPanel panelBotones(int separacion, JButton... botones) {
		JPanel panel = panelTransparente(new FlowLayout(FlowLayout.CENTER, separacion, 0));
		for (JButton boton : botones) {
			panel.add(boton);
		}
		return panel;
	}

	private static JPanel crearFilaCentrada(JPanel componente) {
		JPanel fila = panelTransparente(new FlowLayout(FlowLayout.CENTER, 0, 0));
		fila.add(componente);
		fila.setAlignmentX(Component.CENTER_ALIGNMENT);
		fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
		return fila;
	}

	private static PanelTarjeta crearTarjeta(LayoutManager layout, int radio) {
		return new PanelTarjeta(layout, FONDO_TARJETA, BORDE_TARJETA, radio);
	}

	private JPanel crearTarjetaTitulo(String texto, int tamano) {
		PanelTarjeta tarjeta = crearTarjeta(new GridBagLayout(), 18);
		tarjeta.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
		tarjeta.add(crearTitulo(texto, tamano));
		return tarjeta;
	}

	private static ImageIcon cargarIcono(String nombre, int lado) {
		String clave = nombre + "@" + lado;
		if (CACHE_ICONOS.containsKey(clave)) {
			return CACHE_ICONOS.get(clave);
		}
		ImageIcon icono = null;
		BufferedImage original = cargarImagenBase(nombre);
		if (original != null) {
			icono = new ImageIcon(escalar(original, lado, lado));
		}
		CACHE_ICONOS.put(clave, icono);
		return icono;
	}

	private static BufferedImage cargarImagenBase(String nombre) {
		if (CACHE_IMAGENES.containsKey(nombre)) {
			return CACHE_IMAGENES.get(nombre);
		}
		BufferedImage imagen = null;
		URL ruta = Vista.class.getClassLoader().getResource("imagenes/" + nombre);
		if (ruta == null) {
			avisarImagen(nombre, "No se encontró la imagen");
		} else {
			try {
				imagen = ImageIO.read(ruta);
			} catch (IOException e) {
				avisarImagen(nombre, "Error leyendo la imagen: " + e.getMessage());
			}
		}
		CACHE_IMAGENES.put(nombre, imagen);
		return imagen;
	}
	
	private static void avisarImagen(String nombre, String motivo) {
		if (IMAGENES_AVISADAS.add(nombre)) {
			Utilidades.registrar("ERROR", Vista.class.getSimpleName(), null, motivo + ": " + nombre);
		}
	}

	private static BufferedImage escalar(BufferedImage original, int ancho, int alto) {
		BufferedImage actual = original;
		int w = original.getWidth();
		int h = original.getHeight();
		while (w / 2 >= ancho && h / 2 >= alto) {
			w /= 2;
			h /= 2;
			actual = escalarUnaVez(actual, w, h);
		}
		return escalarUnaVez(actual, ancho, alto);
	}

	private static BufferedImage escalarUnaVez(BufferedImage origen, int ancho, int alto) {
		BufferedImage destino = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = destino.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,
				RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
		g2.drawImage(origen, 0, 0, ancho, alto, null);
		g2.dispose();
		return destino;
	}

	private static final class PanelFondo extends JPanel {

		private final BufferedImage fondo;
		private final int opacidad;

		PanelFondo(String imagen, int opacidad) {
			this.fondo = cargarImagenBase(imagen);
			this.opacidad = opacidad;
			setOpaque(true);
			setBackground(AZUL_OSCURO);
			setLayout(new BorderLayout());
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (fondo == null || getWidth() <= 0 || getHeight() <= 0) {
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			double escala = Math.max((double) getWidth() / fondo.getWidth(),
					(double) getHeight() / fondo.getHeight());
			int ancho = (int) Math.ceil(fondo.getWidth() * escala);
			int alto = (int) Math.ceil(fondo.getHeight() * escala);
			int x = (getWidth() - ancho) / 2;
			int y = (getHeight() - alto) / 2;
			g2.drawImage(fondo, x, y, ancho, alto, null);
			if (opacidad > 0) {
				g2.setColor(new Color(9, 20, 44, opacidad));
				g2.fillRect(0, 0, getWidth(), getHeight());
			}
			g2.dispose();
		}
	}

	private static final class PanelTarjeta extends JPanel {

		private final Color fondo;
		private final Color borde;
		private final int radio;

		PanelTarjeta(LayoutManager layout, Color fondo, Color borde, int radio) {
			super(layout);
			this.fondo = fondo;
			this.borde = borde;
			this.radio = radio;
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int ancho = getWidth() - 1;
			int alto = getHeight() - 1;
			if (radio > 0) {
				g2.setColor(fondo);
				g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
				if (borde != null) {
					g2.setColor(borde);
					g2.setStroke(new BasicStroke(1.5f));
					g2.drawRoundRect(0, 0, ancho, alto, radio, radio);
				}
			} else {
				g2.setColor(fondo);
				g2.fillRect(0, 0, getWidth(), getHeight());
			}
			g2.dispose();
		}
	}

	public JFrame getVentana() {
		return ventana;
	}

	public JButton getBtnRegistrar() {
		return btnRegistrar;
	}

	public JButton getBtnConsultar() {
		return btnConsultar;
	}

	public JButton getBtnGuardar() {
		return btnGuardar;
	}

	public JButton getBtnVolverRegistro() {
		return btnVolverRegistro;
	}

	public JButton getBtnVolverConsulta() {
		return btnVolverConsulta;
	}
}
