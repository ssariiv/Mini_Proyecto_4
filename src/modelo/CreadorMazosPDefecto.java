package modelo;
import modelo.excepciones.MazoInvalidoException;
import java.util.ArrayList;
import java.util.function.Supplier;
import modelo.CartasEntrenador.*;
import modelo.pokemones.*;
import modelo.pokemones.Evo.*;



public class CreadorMazosPDefecto {
    

private static void agregar(ArrayList<Carta> mazo, Supplier<Carta> carta, int copias) {
    for (int i = 0; i < copias; i++) {
        mazo.add(carta.get());  
    }
}

public static ArrayList<Carta> mazoAgua() {
    ArrayList<Carta> mazo = new ArrayList<>();
    agregar(mazo, Squirtle::new, 2);
    agregar(mazo, Magikarp::new, 2);
    agregar(mazo, Articuno::new, 2);
    agregar(mazo, Wartortle::new, 2);
    agregar(mazo, Blastoise::new, 2);
    agregar(mazo, Gyarados::new, 2);
    agregar(mazo, Misty::new, 2);
    agregar(mazo, Pokebola::new, 2);
    agregar(mazo, Pocion::new, 2);
    agregar(mazo, TurboVelocidad::new, 2);
    return mazo;
}

public static ArrayList<Carta> mazoFuego() {
    ArrayList<Carta> mazo = new ArrayList<>();
    agregar(mazo, Charmander::new, 2);
    agregar(mazo, Moltres::new, 2);
    agregar(mazo, Jigglypuff::new, 2);
    agregar(mazo, Snorlax::new, 2);
    agregar(mazo, Charmeleon::new, 2);
    agregar(mazo, Charizard::new, 2);
    agregar(mazo, Wigglytuff::new, 2);
    agregar(mazo, Pokebola::new, 2);
    agregar(mazo, Pocion::new, 2);
    agregar(mazo, TurboVelocidad::new, 2);
    return mazo;
}

public static ArrayList<Carta> mazoRayo() {
    ArrayList<Carta> mazo = new ArrayList<>();
    agregar(mazo, PokPikachu::new, 2);
    agregar(mazo, Zapdos::new, 2);
    agregar(mazo, Mewtwo::new, 2);
    agregar(mazo, Jigglypuff::new, 2);
    agregar(mazo, Raichu::new, 2);
    agregar(mazo, Wigglytuff::new, 2);
    agregar(mazo, Pokebola::new, 2);
    agregar(mazo, Pocion::new, 2);
    agregar(mazo, TurboVelocidad::new, 2);
    agregar(mazo, InvestProfe::new, 2);
    return mazo;
}
public static String describirTodos() {
    String texto = "";
    texto += "MAZO AGUA\n";
    for (Carta c : mazoAgua()) {
        texto += c.getNombreCarta() + "\n";
    }
    texto += "\nMAZO FUEGO\n";
    for (Carta c : mazoFuego()) {
        texto += c.getNombreCarta() + "\n";
    }
    texto += "\nMAZO RAYO\n";
    for (Carta c : mazoRayo()) {
        texto += c.getNombreCarta() + "\n";
    }
    return texto;
}
public static boolean esPredefinido(String nombre) {
    return "Mazo Agua".equals(nombre) || "Mazo Fuego".equals(nombre) || "Mazo Rayo".equals(nombre);
}

public static DefinicionMazo obtenerDefinicion(String nombre) throws MazoInvalidoException {
    if (nombre == null) {
        throw new MazoInvalidoException("Debes seleccionar un mazo.");
    }
    switch (nombre) {
        case "Mazo Agua":  return new DefinicionMazo(nombre, TipoElementos.AGUA, mazoAgua());
        case "Mazo Fuego": return new DefinicionMazo(nombre, TipoElementos.FUEGO, mazoFuego());
        case "Mazo Rayo":  return new DefinicionMazo(nombre, TipoElementos.ELECTRICO, mazoRayo());
        default: throw new MazoInvalidoException("Mazo desconocido: " + nombre);
    }
}
}