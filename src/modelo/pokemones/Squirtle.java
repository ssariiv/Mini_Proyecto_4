package modelo.pokemones;

import modelo.Ataque;
import modelo.TipoElementos;
import modelo.TipoCarta;

public class Squirtle extends Pokemon {
    public Squirtle() {
        super("Squirtle", TipoCarta.POKEMON, TipoElementos.AGUA, 60, false, false, false);
        ataques.add(new Ataque("Placaje", 1, 20, TipoElementos.FUEGO, 20));
    }
}
