package modelo.pokemones;

import modelo.Ataque;
import modelo.TipoElementos;
import modelo.TipoCarta;

public class Articuno extends Pokemon {
    public Articuno() {
        super("Articuno", TipoCarta.POKEMON,
                TipoElementos.AGUA, 130, true, false, false);
        ataques.add(new Ataque("Viento Helado", 1, 30, TipoElementos.FUEGO, 20));
        ataques.add(new Ataque("Ventisca", 3, 100, TipoElementos.FUEGO, 20));
    }
}
