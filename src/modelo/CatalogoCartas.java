package modelo;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Supplier;
import modelo.CartasEntrenador.InvestProfe;
import modelo.CartasEntrenador.Misty;
import modelo.CartasEntrenador.Pocion;
import modelo.CartasEntrenador.Pokebola;
import modelo.CartasEntrenador.TurboVelocidad;
import modelo.excepciones.CartaDesconocidaException;
import modelo.pokemones.Articuno;
import modelo.pokemones.Charmander;
import modelo.pokemones.Evo.Blastoise;
import modelo.pokemones.Evo.Charizard;
import modelo.pokemones.Evo.Charmeleon;
import modelo.pokemones.Evo.Gyarados;
import modelo.pokemones.Evo.Raichu;
import modelo.pokemones.Evo.Wartortle;
import modelo.pokemones.Evo.Wigglytuff;
import modelo.pokemones.Jigglypuff;
import modelo.pokemones.Magikarp;
import modelo.pokemones.Mewtwo;
import modelo.pokemones.Moltres;
import modelo.pokemones.PokPikachu;
import modelo.pokemones.Snorlax;
import modelo.pokemones.Squirtle;
import modelo.pokemones.Zapdos;

public class CatalogoCartas {

    private static final Map<String, Supplier<Carta>> CATALOGO = new HashMap<>();

    static {
        registrar(Squirtle::new);
        registrar(Magikarp::new);
        registrar(Articuno::new);
        registrar(Wartortle::new);
        registrar(Blastoise::new);
        registrar(Gyarados::new);
        registrar(Charmander::new);
        registrar(Moltres::new);
        registrar(Jigglypuff::new);
        registrar(Snorlax::new);
        registrar(Charmeleon::new);
        registrar(Charizard::new);
        registrar(Wigglytuff::new);
        registrar(PokPikachu::new);
        registrar(Zapdos::new);
        registrar(Mewtwo::new);
        registrar(Raichu::new);
        registrar(Misty::new);
        registrar(Pokebola::new);
        registrar(Pocion::new);
        registrar(TurboVelocidad::new);
        registrar(InvestProfe::new);
    }

    private CatalogoCartas() {
    }

    // La clave es el nombre que ya tiene la carta (Pikachu, Pocion, ...), no hay que escribirlo a mano.
    private static void registrar(Supplier<Carta> fabrica) {
        CATALOGO.put(fabrica.get().getNombreCarta(), fabrica);
    }

    public static Carta crear(String nombre) throws CartaDesconocidaException {
        Supplier<Carta> fabrica = CATALOGO.get(nombre);
        if (fabrica == null) {
            throw new CartaDesconocidaException("La carta \"" + nombre + "\" no existe en el catálogo.");
        }
        return fabrica.get();
    }
    public static TreeSet<String> nombresDisponibles() {
        return new TreeSet<>(CATALOGO.keySet());
    }
}