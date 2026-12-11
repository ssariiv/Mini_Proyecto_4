package modelo.pokemones;
import modelo.Ataque;
import modelo.pokemones.Pokemon;
import modelo.TipoElementos;
import modelo.TipoCarta;

public class Snorlax extends Pokemon {
    public Snorlax () {
       
        super("Snorlax", TipoCarta.POKEMON, 
      TipoElementos.INCOLORO, 150,  false, false, false);
        ataques.add(new Ataque("Golpe Cuerpo", 3, 100));
    }
}

