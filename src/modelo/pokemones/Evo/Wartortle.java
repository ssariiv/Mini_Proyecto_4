package modelo.pokemones.Evo;

import modelo.Ataque;
import modelo.TipoCarta;
import modelo.TipoElementos;

public class Wartortle extends Fase1 {
    public Wartortle() {
        super("Wartortle", TipoCarta.POKEMON, TipoElementos.AGUA, 80, false, false, true);
        evolucionaDe = "Squirtle";
        ataques.add(new Ataque("Salpicadura", 2, 40));
    }
}
