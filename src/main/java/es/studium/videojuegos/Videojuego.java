package es.studium.videojuegos;

import java.math.BigDecimal;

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
	@Column(name = "idVideojuego")
	private int idVideojuego;

	@Column(name = "titulo", length = 100, nullable = false)
	private String titulo;

	@Column(name = "plataforma", length = 45, nullable = false)
	private String plataforma;

	@Column(name = "precio", precision = 6, scale = 2, nullable = false)
	private BigDecimal precio;

	public Videojuego() {
		this.idVideojuego = 0;
		this.titulo = "";
		this.plataforma = "";
		this.precio = BigDecimal.ZERO;
	}

	public Videojuego(int idVideojuego, String titulo, String plataforma, BigDecimal precio) {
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

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	@Override
	public String toString()
	{
		return "Videojuego [idVideojuego=" + idVideojuego + ", titulo=" + titulo + ", plataforma=" + plataforma
				+ ", precio=" + (precio == null ? "null" : precio.toPlainString()) + "]";
	}
}
