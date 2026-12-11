package modelo.pokemones.Evo;
import modelo.Ataque;
import modelo.TipoCarta;
import modelo.TipoElementos;

public class Charmeleon extends Fase1 {
    public Charmeleon() {
        super("Charmeleon", TipoCarta.POKEMON, TipoElementos.FUEGO, 90, false, false, true);
        evolucionaDe = "Charmander";
        costoRetirada = 2;
        ataques.add(new Ataque("Garra Ígnea", 2, 50));
    }
}
