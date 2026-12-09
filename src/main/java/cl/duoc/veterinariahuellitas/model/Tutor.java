package cl.duoc.veterinariahuellitas.model;

public class Tutor {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Tutor() {
    }

    public Tutor(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {

        if (rut == null || rut.isEmpty()) {
            throw new IllegalArgumentException(
                    "El RUT es obligatorio");
        }

        if (!rut.contains("-")) {
            throw new IllegalArgumentException(
                    "El RUT debe contener un guión (-)");
        }

        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {

        if (nombreCompleto == null ||
                nombreCompleto.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "El nombre completo es obligatorio");
        }

        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {

        if (telefono == null || telefono.isEmpty()) {
            throw new IllegalArgumentException(
                    "El teléfono es obligatorio");
        }

        if (telefono.length() != 9) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener 9 dígitos");
        }

        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombreCompleto + " - " + rut;
    }
}
