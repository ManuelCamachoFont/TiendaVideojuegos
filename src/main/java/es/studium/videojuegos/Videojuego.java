package es.studium.videojuegos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "videojuegos")
public class Videojuego {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int idVideojuego;
	
	@Column(name = "titulo")
	private String titulo;
	
	@Column(name = "plataforma")
	private String plataforma;
	
	@Column(name = "precio")
	private double precio;
	
	public Videojuego() {
		this.idVideojuego = 0;
		this.titulo = "";
		this.plataforma = "";
		this.precio = 0;
	}
	
	public Videojuego(int idVideojuego, String titulo, String plataforma, double precio) {
		this.idVideojuego = idVideojuego;
		this.titulo = titulo;
		this.plataforma = plataforma;
		this.precio = precio;
	}

	public int getIdVideojuego() {
		return idVideojuego;
	}

	public void setIdVideojuego(int idVideojuego) {
		this.idVideojuego = idVideojuego;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getPlataforma() {
		return plataforma;
	}

	public void setPlataforma(String plataforma) {
		this.plataforma = plataforma;
	}

	public double getPrecio() {
		return precio;
	}

	public void setPrecio(double precio) {
		this.precio = precio;
	}
	
	@Override
	public String toString()
	{
		return "Videojuego [idVideojuego=" + idVideojuego + ", titulo=" + titulo + ", plataforma=" + plataforma
				+ ", precio=" + precio + "]";
	}
	
	
}
