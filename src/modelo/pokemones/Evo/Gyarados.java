package modelo.pokemones.Evo;

import modelo.Ataque;
import modelo.TipoCarta;
import modelo.TipoElementos;

public class Gyarados extends Fase1 {
    public Gyarados() {
        super("Gyarados", TipoCarta.POKEMON, TipoElementos.AGUA, 150, false, false, true);
        evolucionaDe = "Magikarp";
        costoRetirada = 4;
        ataques.add(new Ataque("Hiperrayo", 4, 100));
    }
}
