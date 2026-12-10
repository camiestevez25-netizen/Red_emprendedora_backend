package com.desarrolloweb.redemprendedora.dto;

import java.time.LocalDateTime;

// Lo que devuelve el back por cada foto
public class FotoResponseDTO {

    private Integer idFoto;
    private String url;
    private LocalDateTime fechaSubida;
    private Integer idEvento;
    private Long idUsuario; // quién la subió (el front lo usa para mostrar el botón de borrar)
    private String nombreUsuario;

    public FotoResponseDTO() {}

    public FotoResponseDTO(Integer idFoto, String url, LocalDateTime fechaSubida,
                           Integer idEvento, Long idUsuario, String nombreUsuario) {
        this.idFoto = idFoto;
        this.url = url;
        this.fechaSubida = fechaSubida;
        this.idEvento = idEvento;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
    }

    public Integer getIdFoto() { return idFoto; }
    public void setIdFoto(Integer idFoto) { this.idFoto = idFoto; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public LocalDateTime getFechaSubida() { return fechaSubida; }
    public void setFechaSubida(LocalDateTime fechaSubida) { this.fechaSubida = fechaSubida; }

    public Integer getIdEvento() { return idEvento; }
    public void setIdEvento(Integer idEvento) { this.idEvento = idEvento; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
}
