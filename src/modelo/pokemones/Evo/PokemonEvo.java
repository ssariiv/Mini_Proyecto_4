package modelo.pokemones.Evo;
import modelo.TipoCarta;
import modelo.TipoElementos;
import modelo.pokemones.*;

public abstract class PokemonEvo extends Pokemon {

    PokemonEvo(String nombre, TipoCarta tipoCarta, TipoElementos tipo, int ps, boolean isEX, boolean isActive, boolean isEvo)
    {super(nombre, tipoCarta, tipo, ps, isEX, isActive, isEvo);{

    }}
    protected String evolucionaDe;
    public boolean validarEvo(Pokemon objetivo) {
    return objetivo != null && objetivo.getNombreCarta().equals(evolucionaDe);
}
public abstract boolean puedeEvolucionarSobre(Pokemon objetivo);
public String getEvolucionaDe(){
    return evolucionaDe;

}

// Al evolucionar conserva energía y daño del Pokémon base; los PS pasan a ser
// los de la evolución menos el daño recibido (p. ej. 20/60 -> 50/90).
public void heredarEstadoDe(Pokemon base) {
    int danio = base.getDanioAcumulado();
    setPs(getPs() - danio);
    setDanioAcumulado(danio);
    setEnergiaAcumulada(base.getEnergiaAcumulada());
    setTurboVelocidadUsada(base.isTurboVelocidadUsada());
    setEvolucionBloqueada(true); // no puede volver a evolucionar este turno
}



    
}
