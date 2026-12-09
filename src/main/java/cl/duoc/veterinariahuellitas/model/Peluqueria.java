package cl.duoc.veterinariahuellitas.model;

public class Peluqueria extends AtencionVeterinaria implements ComprobanteServicio{

    private String servicio;
    private String tamano;

    public Peluqueria() {
    }

    public Peluqueria(String codigo,
                      String nombreMascota,
                      String especie,
                      String estado,
                      int edad,
                      float peso,
                      Tutor tutor,
                      String servicio,
                      String tamano) {

        super(codigo, nombreMascota, especie, estado, edad, peso, tutor);

        setServicio(servicio);
        setTamano(tamano);
    }

    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {

        if (servicio == null || servicio.isEmpty()) {
            throw new IllegalArgumentException(
                    "El servicio es obligatorio");
        }

        if (!servicio.equalsIgnoreCase("Baño sanitario") &&
                !servicio.equalsIgnoreCase("Corte higiénico") &&
                !servicio.equalsIgnoreCase("Corte completo")) {

            throw new IllegalArgumentException(
                    "Servicio inválido");
        }

        this.servicio = servicio;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {

        if (tamano == null || tamano.isEmpty()) {
            throw new IllegalArgumentException(
                    "El tamaño es obligatorio");
        }

        if (!tamano.equalsIgnoreCase("Pequeño") &&
                !tamano.equalsIgnoreCase("Mediano") &&
                !tamano.equalsIgnoreCase("Grande")) {

            throw new IllegalArgumentException(
                    "Tamaño inválido");
        }

        this.tamano = tamano;
    }

    @Override
    public double calcularCosto() {

        double costo = 0;

        // Costo según servicio
        if (servicio.equalsIgnoreCase("Baño sanitario")) {
            costo = 14000;
        } else if (servicio.equalsIgnoreCase("Corte higiénico")) {
            costo = 20000;
        } else if (servicio.equalsIgnoreCase("Corte completo")) {
            costo = 28000;
        }

        // Recargo según tamaño
        if (tamano.equalsIgnoreCase("Mediano")) {
            costo += 3000;
        } else if (tamano.equalsIgnoreCase("Grande")) {
            costo += 6000;
        }

        return costo;
    }

    @Override
    public String generarResumenAtencion() {

        return "===== PELUQUERÍA =====\n"
                + "Código: " + getCodigo() + "\n"
                + "Mascota: " + getNombreMascota() + "\n"
                + "Tutor: " + getTutor().getNombreCompleto() + "\n"
                + "Servicio: " + servicio + "\n"
                + "Tamaño: " + tamano + "\n"
                + "Estado: " + getEstado() + "\n"
                + "Costo total: $" + calcularCosto();
    }
}
