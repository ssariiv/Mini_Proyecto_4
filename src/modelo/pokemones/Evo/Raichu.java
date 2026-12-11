package modelo.pokemones.Evo;

import modelo.Ataque;
import modelo.TipoElementos;
import modelo.TipoCarta;

public class Raichu extends Fase1 {
    public Raichu() {
        super("Raichu", TipoCarta.POKEMON, TipoElementos.ELECTRICO, 100, false, false, true);
        evolucionaDe = "Pikachu";
        ataques.add(new Ataque("Trueno", 2, 60));
    }
}
