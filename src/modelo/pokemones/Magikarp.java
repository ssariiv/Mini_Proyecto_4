package modelo.pokemones;

import modelo.Ataque;
import modelo.TipoElementos;
import modelo.TipoCarta;

public class Magikarp extends Pokemon {
    public Magikarp () {
        super("Magikarp", TipoCarta.POKEMON, 
        TipoElementos.AGUA, 30, false, false, false);
        ataques.add(new Ataque("Golpe", 2, 10, TipoElementos.FUEGO, 20));
    }
}
