package cl.duoc.veterinariahuellitas.model;

public abstract class AtencionVeterinaria {

    private String codigo;
    private String nombreMascota;
    private String especie;
    private String estado;
    private int edad;
    private float peso;
    private Tutor tutor;

    public AtencionVeterinaria() {
    }

    public AtencionVeterinaria(String codigo,
                               String nombreMascota,
                               String especie,
                               String estado,
                               int edad,
                               float peso,
                               Tutor tutor) {

        setCodigo(codigo);
        setNombreMascota(nombreMascota);
        setEspecie(especie);
        setEstado(estado);
        setEdad(edad);
        setPeso(peso);
        setTutor(tutor);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {

        if (codigo == null || codigo.isEmpty()) {
            throw new IllegalArgumentException(
                    "El código es obligatorio");
        }

        if (!codigo.startsWith("VET-")) {
            throw new IllegalArgumentException(
                    "El código debe comenzar con VET-");
        }

        if (codigo.length() != 8) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato VET-0001");
        }

        this.codigo = codigo;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {

        if (nombreMascota == null ||
                nombreMascota.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "El nombre de la mascota es obligatorio");
        }

        this.nombreMascota = nombreMascota;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {

        if (!especie.equalsIgnoreCase("Perro") &&
                !especie.equalsIgnoreCase("Gato") &&
                !especie.equalsIgnoreCase("Ave") &&
                !especie.equalsIgnoreCase("Conejo") &&
                !especie.equalsIgnoreCase("Roedor") &&
                !especie.equalsIgnoreCase("Reptil") &&
                !especie.equalsIgnoreCase("Otro")) {

            throw new IllegalArgumentException(
                    "Especie inválida");
        }

        this.especie = especie;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {

        if (!estado.equalsIgnoreCase("Ingresado") &&
                !estado.equalsIgnoreCase("En atención") &&
                !estado.equalsIgnoreCase("Listo para retiro") &&
                !estado.equalsIgnoreCase("Entregado")) {

            throw new IllegalArgumentException(
                    "Estado inválido");
        }

        this.estado = estado;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {

        if (edad < 0 || edad > 30) {
            throw new IllegalArgumentException(
                    "La edad debe estar entre 0 y 30 años");
        }

        this.edad = edad;
    }

    public float getPeso() {
        return peso;
    }

    public void setPeso(float peso) {

        if (peso <= 0 || peso > 100) {
            throw new IllegalArgumentException(
                    "El peso debe ser mayor que 0 y hasta 100 kg");
        }

        this.peso = peso;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {

        if (tutor == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un tutor");
        }

        this.tutor = tutor;
    }

    public abstract double calcularCosto();
}
