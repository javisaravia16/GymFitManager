package com.gymfit.manager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Clase sencilla para guardar los datos de un socio y mostrarlos en la tabla.
 */
public class Socio {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String nombre;
    private final String apellidos;
    private final LocalDate fechaNacimiento;
    private final String cuota;
    private final String provincia;

    public Socio(String nombre, String apellidos, LocalDate fechaNacimiento, String cuota, String provincia) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.cuota = cuota;
        this.provincia = provincia;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    // Siempre el mismo formato (dd/mm/aaaa) para que no pase como en la versión antigua
    public String getFechaNacimiento() {
        return fechaNacimiento.format(FORMATO);
    }

    public String getCuota() {
        return cuota;
    }

    public String getProvincia() {
        return provincia;
    }

    @Override
    public String toString() {
        return nombre + " " + apellidos + " (" + getFechaNacimiento() + ") - " + cuota + " - " + provincia;
    }
}
