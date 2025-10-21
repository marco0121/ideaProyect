package DaoPatron;

import java.util.List;

public interface PersonaDao {

    List<Persona> listarTodos();
    Persona leerPorId(Integer id);
    void registrar(Persona persona);
    void actualizar(Persona persona);
    void eliminar(int id);
}
