package domain;

public enum Rol { //Tipos de Clientes
    CLIENTE("Cliente"),
    PROGRAMADOR("Programador");

    private String texto;

    Rol(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}