package modelo.pokemones.Evo;

import modelo.Ataque;
import modelo.TipoCarta;
import modelo.TipoElementos;

public class Wigglytuff extends Fase1 {
    public Wigglytuff() {
        super("Wigglytuff", TipoCarta.POKEMON, TipoElementos.INCOLORO, 110, false, false, true);
        evolucionaDe = "Jigglypuff";
        costoRetirada = 2;
        ataques.add(new Ataque("Bofetón", 2, 50));
    }
}
