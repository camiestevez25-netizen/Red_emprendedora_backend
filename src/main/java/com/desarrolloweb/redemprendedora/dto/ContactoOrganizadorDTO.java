package com.desarrolloweb.redemprendedora.dto;

// Lo único que se muestra de un/a organizador/a a otros/as usuarios/as: su nombre y el telefono.
// para el botón de WhatsApp del detalle de feria,. Sin email ni direccion
public class ContactoOrganizadorDTO {
    private Long idUsuario;
    private String nombre;
    private String telefono;

    public ContactoOrganizadorDTO(){
    }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
