package es.studium.videojuegos;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class Modelo {

	private SessionFactory sessionFactory;

	public Modelo() throws PersistenciaException {
		try {
			sessionFactory = new Configuration().configure().buildSessionFactory();
		} catch (RuntimeException e) {
			Utilidades.registrar("ERROR", Modelo.class.getSimpleName(), null,
					"No se pudo crear la SessionFactory: " + e.getMessage());
			throw new PersistenciaException(
					"No se pudo conectar con la base de datos. Compruebe que MySQL está arrancado "
					+ "y que la base de datos tienda_videojuegos existe.", e);
		}
	}

	public SessionFactory getSessionFactory() {
		return sessionFactory;
	}

	public void cerrar() {
		if (sessionFactory != null && sessionFactory.isOpen()) {
			try {
				sessionFactory.close();
			} catch (RuntimeException e) {
				Utilidades.registrar("ERROR", Modelo.class.getSimpleName(), null,
						"Error al cerrar la SessionFactory: " + e.getMessage());
			}
		}
	}
}
