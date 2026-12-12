package modelo;

import java.util.ArrayList;

public record DefinicionMazo(String nombre, TipoElementos tipoEnergia, ArrayList<Carta> cartas) {
}