package co.edu.unbosque.pokedexterity.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos del formulario de creación y edición. Las anotaciones validan del lado
 * del servidor; las reglas que cruzan campos (tipo 2 distinto del tipo 1) las
 * revisa PokemonService. La base vuelve a validar todo con sus restricciones.
 */
public class PokemonForm {

    @NotNull(message = "El número nacional es obligatorio")
    @Min(value = 1, message = "Debe ser mayor que 0")
    @Max(value = 32767, message = "Debe ser como máximo 32767")
    private Integer numeroNacional;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String nombre;

    @NotNull(message = "La altura es obligatoria")
    @DecimalMin(value = "0.1", message = "Debe ser mayor que 0")
    @DecimalMax(value = "999.9", message = "Máximo 999.9 m")
    @Digits(integer = 3, fraction = 1, message = "Use máximo un decimal")
    private BigDecimal alturaM;

    @NotNull(message = "El peso es obligatorio")
    @DecimalMin(value = "0.1", message = "Debe ser mayor que 0")
    @DecimalMax(value = "9999.9", message = "Máximo 9999.9 kg")
    @Digits(integer = 4, fraction = 1, message = "Use máximo un decimal")
    private BigDecimal pesoKg;

    @Size(max = 1000, message = "Máximo 1000 caracteres")
    private String descripcion;

    @Size(max = 255, message = "Máximo 255 caracteres")
    @Pattern(regexp = "^$|^https?://.+", message = "Debe empezar por http:// o https://")
    private String urlImagen;

    @NotNull(message = "Seleccione el género")
    private Integer idGenero;

    @NotNull(message = "Seleccione la región de origen")
    private Integer idRegionOrigen;

    @NotNull(message = "Seleccione el tipo principal")
    private Integer idTipo1;

    private Integer idTipo2;

    @NotEmpty(message = "Seleccione al menos una región")
    private List<Integer> regiones = new ArrayList<>();

    /** Texto opcional normalizado: vacío → null. */
    public static String vacioANulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    public Integer getNumeroNacional() { return numeroNacional; }
    public void setNumeroNacional(Integer numeroNacional) { this.numeroNacional = numeroNacional; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getAlturaM() { return alturaM; }
    public void setAlturaM(BigDecimal alturaM) { this.alturaM = alturaM; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }
    public Integer getIdGenero() { return idGenero; }
    public void setIdGenero(Integer idGenero) { this.idGenero = idGenero; }
    public Integer getIdRegionOrigen() { return idRegionOrigen; }
    public void setIdRegionOrigen(Integer idRegionOrigen) { this.idRegionOrigen = idRegionOrigen; }
    public Integer getIdTipo1() { return idTipo1; }
    public void setIdTipo1(Integer idTipo1) { this.idTipo1 = idTipo1; }
    public Integer getIdTipo2() { return idTipo2; }
    public void setIdTipo2(Integer idTipo2) { this.idTipo2 = idTipo2; }
    public List<Integer> getRegiones() { return regiones; }
    public void setRegiones(List<Integer> regiones) { this.regiones = regiones; }
}
