package cl.duoc.veterinariahuellitas.model;

public class ConsultaMedica extends AtencionVeterinaria implements ComprobanteServicio{

    private String especialidad;
    private boolean examenes;

    public ConsultaMedica() {
    }

    public ConsultaMedica(String codigo,
                          String nombreMascota,
                          String especie,
                          String estado,
                          int edad,
                          float peso,
                          Tutor tutor,
                          String especialidad,
                          boolean examenes) {

        super(codigo, nombreMascota, especie, estado, edad, peso, tutor);

        setEspecialidad(especialidad);
        this.examenes = examenes;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {

        if (especialidad == null || especialidad.isEmpty()) {
            throw new IllegalArgumentException(
                    "La especialidad es obligatoria");
        }

        if (!especialidad.equalsIgnoreCase("General") &&
                !especialidad.equalsIgnoreCase("Dermatología") &&
                !especialidad.equalsIgnoreCase("Cardiología")) {

            throw new IllegalArgumentException(
                    "Especialidad inválida");
        }

        this.especialidad = especialidad;
    }

    public boolean isExamenes() {
        return examenes;
    }

    public void setExamenes(boolean examenes) {
        this.examenes = examenes;
    }

    @Override
    public double calcularCosto() {

        double costo = 20000;

        if (!especialidad.equalsIgnoreCase("General")) {
            costo += 8000;
        }

        if (examenes) {
            costo += 15000;
        }

        return costo;
    }

    @Override
    public String generarResumenAtencion() {

        return "===== CONSULTA MÉDICA =====\n"
                + "Código: " + getCodigo() + "\n"
                + "Mascota: " + getNombreMascota() + "\n"
                + "Tutor: " + getTutor().getNombreCompleto() + "\n"
                + "Especialidad: " + especialidad + "\n"
                + "Exámenes: " + (examenes ? "Sí" : "No") + "\n"
                + "Estado: " + getEstado() + "\n"
                + "Costo total: $" + calcularCosto();
    }
}
