package tp.progra2.logistica.persistencia;

import java.util.List;

import tp.progra2.logistica.modelo.Deposito;

// Esta clase agrupa los datos leidos desde el archivo de depositos y rutas.
public class DatosRedLogistica {

    // Esta lista contiene los depositos cargados.
    private final List<Deposito> depositos;

    // Esta lista contiene las rutas entre depositos.
    private final List<ConexionRuta> rutas;

    // Este constructor crea una estructura inmutable de red logistica.
    public DatosRedLogistica(List<Deposito> depositos, List<ConexionRuta> rutas) {
        // Se copia la lista de depositos para proteger el estado interno.
        this.depositos = List.copyOf(depositos);

        // Se copia la lista de rutas para proteger el estado interno.
        this.rutas = List.copyOf(rutas);
    }

    // Este getter devuelve los depositos cargados.
    public List<Deposito> getDepositos() {
        return depositos;
    }

    // Este getter devuelve las rutas cargadas.
    public List<ConexionRuta> getRutas() {
        return rutas;
    }
}
