//AL CREAR LA CLASE PIKACHU SE PONE AUTOMÁTICAMENTE EN MINÚSCULA ASÍ SE CREE VARIAS VECES
package modelo.pokemones;
import modelo.Ataque;
import modelo.TipoElementos;
import modelo.TipoCarta;

public class PokPikachu extends Pokemon {
    public PokPikachu() {super("Pikachu", TipoCarta.POKEMON, TipoElementos.ELECTRICO, 60,  false, false, false);
    ataques.add(new Ataque("Mordisco", 1, 20, TipoElementos.AGUA, 20));}
}
