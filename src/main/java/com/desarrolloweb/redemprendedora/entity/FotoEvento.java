package com.desarrolloweb.redemprendedora.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Foto de una feria. La imagen está guardada en Cloudinary: acá solo guardamos su link
// y el idPublico, que es el código que pide Cloudinary para borrarla.
@Entity
@Table(name = "foto_evento")
public class FotoEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_foto")
    private Integer idFoto;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "id_publico", nullable = false, length = 255)
    private String idPublico;

    // Mismo valor inicial que el DEFAULT NOW() de la base (Hibernate no usa el DEFAULT)
    @Column(name = "fecha_subida", nullable = false)
    private LocalDateTime fechaSubida = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    // Quién la subió (organizadora o emprendedora con stand en la feria)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    public Integer getIdFoto() { return idFoto; }
    public void setIdFoto(Integer idFoto) { this.idFoto = idFoto; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getIdPublico() { return idPublico; }
    public void setIdPublico(String idPublico) { this.idPublico = idPublico; }

    public LocalDateTime getFechaSubida() { return fechaSubida; }
    public void setFechaSubida(LocalDateTime fechaSubida) { this.fechaSubida = fechaSubida; }

    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
