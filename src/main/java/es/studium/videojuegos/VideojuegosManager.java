package es.studium.videojuegos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.JDBCConnectionException;

public class VideojuegosManager {

	public static final int MAX_TITULO = 100;
	public static final int MAX_PLATAFORMA = 45;
	public static final BigDecimal PRECIO_MINIMO = BigDecimal.ZERO;
	public static final BigDecimal PRECIO_MAXIMO = new BigDecimal("9999.99");
	public static final int DECIMALES_PRECIO = 2;

	private static final String HQL_LISTAR = "from Videojuego v order by v.idVideojuego";
	private static final String HQL_DUPLICADO = "select count(v) from Videojuego v "
			+ "where lower(v.titulo) = lower(:titulo) "
			+ "and lower(v.plataforma) = lower(:plataforma) "
			+ "and v.idVideojuego <> :id";

	private final SessionFactory sessionFactory;

	public VideojuegosManager(SessionFactory sessionFactory) {
		if (sessionFactory == null) {
			throw new IllegalArgumentException("La SessionFactory no puede ser nula");
		}
		this.sessionFactory = sessionFactory;
	}

	public Videojuego crear(Videojuego videojuego) throws ValidacionException, PersistenciaException {
		validar(videojuego);
		videojuego.setIdVideojuego(0);

		Transaction tx = null;
		try (Session session = sessionFactory.openSession()) {
			tx = session.beginTransaction();
			comprobarDuplicado(session, videojuego, 0);
			session.persist(videojuego);
			tx.commit();
		} catch (ValidacionException e) {
			deshacer(tx);
			throw e;
		} catch (RuntimeException e) {
			deshacer(tx);
			throw errorPersistencia("registrar el videojuego", videojuego, e);
		}

		Utilidades.registrar("INFO", VideojuegosManager.class.getSimpleName(), videojuego,
				"Videojuego registrado con id " + videojuego.getIdVideojuego());
		return videojuego;
	}

	public Videojuego buscarPorId(int id) throws ValidacionException, PersistenciaException {
		validarId(id);
		Videojuego videojuego;
		try (Session session = sessionFactory.openSession()) {
			videojuego = session.find(Videojuego.class, id);
		} catch (RuntimeException e) {
			throw errorPersistencia("buscar el videojuego con id " + id, null, e);
		}
		if (videojuego == null) {
			throw new ValidacionException("No existe el videojuego con id " + id);
		}
		return videojuego;
	}

	public List<Videojuego> listarTodos() throws PersistenciaException {
		try (Session session = sessionFactory.openSession()) {
			return session.createSelectionQuery(HQL_LISTAR, Videojuego.class).getResultList();
		} catch (RuntimeException e) {
			throw errorPersistencia("consultar los videojuegos", null, e);
		}
	}

	public Videojuego actualizar(Videojuego videojuego) throws ValidacionException, PersistenciaException {
		validar(videojuego);
		validarId(videojuego.getIdVideojuego());
		int id = videojuego.getIdVideojuego();

		Transaction tx = null;
		Videojuego existente;
		try (Session session = sessionFactory.openSession()) {
			tx = session.beginTransaction();
			existente = session.find(Videojuego.class, id);
			if (existente == null) {
				throw new ValidacionException("No existe el videojuego con id " + id);
			}
			comprobarDuplicado(session, videojuego, id);

			existente.setTitulo(videojuego.getTitulo());
			existente.setPlataforma(videojuego.getPlataforma());
			existente.setPrecio(videojuego.getPrecio());
			tx.commit();
		} catch (ValidacionException e) {
			deshacer(tx);
			throw e;
		} catch (RuntimeException e) {
			deshacer(tx);
			throw errorPersistencia("modificar el videojuego con id " + id, videojuego, e);
		}

		Utilidades.registrar("INFO", VideojuegosManager.class.getSimpleName(), existente,
				"Videojuego modificado con id " + id);
		return existente;
	}

	public void eliminar(int id) throws ValidacionException, PersistenciaException {
		validarId(id);

		Transaction tx = null;
		Videojuego existente = null;
		try (Session session = sessionFactory.openSession()) {
			tx = session.beginTransaction();
			existente = session.find(Videojuego.class, id);
			if (existente == null) {
				throw new ValidacionException("No existe el videojuego con id " + id);
			}
			session.remove(existente);
			tx.commit();
		} catch (ValidacionException e) {
			deshacer(tx);
			throw e;
		} catch (RuntimeException e) {
			deshacer(tx);
			throw errorPersistencia("eliminar el videojuego con id " + id, null, e);
		}

		Utilidades.registrar("INFO", VideojuegosManager.class.getSimpleName(), existente,
				"Videojuego eliminado con id " + id);
	}

	public static BigDecimal parsearPrecio(String texto) throws ValidacionException {
		if (texto == null || texto.isBlank()) {
			throw new ValidacionException("El precio es obligatorio");
		}
		String normalizado = texto.trim().replace(',', '.');
		try {
			return new BigDecimal(normalizado);
		} catch (NumberFormatException e) {
			throw new ValidacionException("El precio debe ser un número válido (por ejemplo 19.99)");
		}
	}

	private void validar(Videojuego videojuego) throws ValidacionException {
		if (videojuego == null) {
			throw new ValidacionException("No se ha indicado ningún videojuego");
		}

		String titulo = videojuego.getTitulo() == null ? "" : videojuego.getTitulo().trim();
		if (titulo.isEmpty()) {
			throw new ValidacionException("El título es obligatorio");
		}
		if (titulo.length() > MAX_TITULO) {
			throw new ValidacionException("El título no puede superar los " + MAX_TITULO + " caracteres");
		}

		String plataforma = videojuego.getPlataforma() == null ? "" : videojuego.getPlataforma().trim();
		if (plataforma.isEmpty()) {
			throw new ValidacionException("La plataforma es obligatoria");
		}
		if (plataforma.length() > MAX_PLATAFORMA) {
			throw new ValidacionException("La plataforma no puede superar los " + MAX_PLATAFORMA + " caracteres");
		}

		BigDecimal precio = videojuego.getPrecio();
		if (precio == null) {
			throw new ValidacionException("El precio es obligatorio");
		}
		if (precio.compareTo(PRECIO_MINIMO) < 0) {
			throw new ValidacionException("El precio no puede ser negativo");
		}
		if (precio.compareTo(PRECIO_MAXIMO) > 0) {
			throw new ValidacionException("El precio no puede ser mayor que " + PRECIO_MAXIMO.toPlainString());
		}
		if (precio.stripTrailingZeros().scale() > DECIMALES_PRECIO) {
			throw new ValidacionException("El precio no puede tener más de " + DECIMALES_PRECIO + " decimales");
		}

		videojuego.setTitulo(titulo);
		videojuego.setPlataforma(plataforma);
		videojuego.setPrecio(precio.setScale(DECIMALES_PRECIO, RoundingMode.UNNECESSARY));
	}

	private void validarId(int id) throws ValidacionException {
		if (id <= 0) {
			throw new ValidacionException("El id del videojuego no es válido: " + id);
		}
	}

	private void comprobarDuplicado(Session session, Videojuego videojuego, int idExcluido) throws ValidacionException {
		Long coincidencias = session.createSelectionQuery(HQL_DUPLICADO, Long.class)
				.setParameter("titulo", videojuego.getTitulo())
				.setParameter("plataforma", videojuego.getPlataforma())
				.setParameter("id", idExcluido)
				.getSingleResult();
		if (coincidencias != null && coincidencias > 0) {
			throw new ValidacionException("Ya existe el videojuego \"" + videojuego.getTitulo()
					+ "\" para la plataforma " + videojuego.getPlataforma());
		}
	}

	private void deshacer(Transaction tx) {
		if (tx == null) {
			return;
		}
		try {
			if (tx.isActive()) {
				tx.rollback();
			}
		} catch (RuntimeException e) {
			Utilidades.registrar("ERROR", VideojuegosManager.class.getSimpleName(), null,
					"No se pudo deshacer la transacción: " + e.getMessage());
		}
	}

	private PersistenciaException errorPersistencia(String accion, Videojuego videojuego, RuntimeException e) {
		String motivo;
		if (e instanceof JDBCConnectionException) {
			motivo = "no se pudo conectar con la base de datos";
		} else if (e instanceof ConstraintViolationException) {
			motivo = "los datos incumplen una restricción de la base de datos";
		} else if (e instanceof IllegalStateException) {
			motivo = "la conexión con la base de datos está cerrada";
		} else {
			motivo = "error inesperado de la base de datos";
		}
		String mensaje = "No se pudo " + accion + ": " + motivo + ".";
		Utilidades.registrar("ERROR", VideojuegosManager.class.getSimpleName(), videojuego,
				mensaje + " Detalle: " + e.getMessage());
		return new PersistenciaException(mensaje, e);
	}
}
