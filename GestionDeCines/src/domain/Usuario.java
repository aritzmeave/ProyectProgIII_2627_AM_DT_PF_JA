package domain;

//Usuario que ha iniciado sesión: su nombre y si es cliente o programador
public class Usuario {

 private String nombre;
 private Rol rol;

 public Usuario(String nombre, Rol rol) {
     this.nombre = nombre;
     this.rol = rol;
 }

 public String getNombre() {
     return nombre;
 }

 public Rol getRol() {
     return rol;
 }

 // Atajo para saber si puede editar películas
 public boolean isProgramador() {
     return rol == Rol.PROGRAMADOR;
 }

 @Override
 public String toString() {
     return nombre + " (" + rol + ")";
 }
}