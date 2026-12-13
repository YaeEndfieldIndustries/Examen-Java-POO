package cl.duoc.tomomed;
import cl.duoc.tomomed.servicio.MuestraRepository;
public final class Contexto {
    private static MuestraRepository repo;
    private Contexto() { }
    public static void iniciar(MuestraRepository r) { repo = r; }
    public static MuestraRepository getRepo() { return repo; }
}
