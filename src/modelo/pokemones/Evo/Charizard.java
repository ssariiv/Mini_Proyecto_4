package modelo.pokemones.Evo;

import modelo.Ataque;
import modelo.TipoCarta;
import modelo.TipoElementos;

public class Charizard extends Fase2 {
    public Charizard() {
        super("Charizard", TipoCarta.POKEMON, TipoElementos.FUEGO, 150, false, false, true);
        evolucionaDe = "Charmeleon";
        costoRetirada = 2;
        ataques.add(new Ataque("Giro Fuego", 4, 120));
    }
}
