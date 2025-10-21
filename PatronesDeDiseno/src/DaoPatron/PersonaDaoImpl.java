package DaoPatron;

import java.util.ArrayList;
import java.util.List;

public class PersonaDaoImpl implements PersonaDao {

    @Override
    public List<Persona> listarTodos(){
        List<Persona> personas = new ArrayList<>();
        Persona per = new Persona();
        per.setId(1);
        per.setNombre("Marco");

        personas.add(per);
        per = new Persona();
        per.setId(2);
        per.setNombre("Marco");

        personas.add(per);
        return personas;
    }

    @Override
    public Persona leerPorId(Integer id) {
        return null;
    }

    @Override
    public void registrar(Persona persona) {
        System.out.printf("Persona" + persona.getNombre()+"registrada");
    }

    @Override
    public void actualizar(Persona persona) {
        System.out.println("Persona" + persona.getNombre()+"actualizado");
    }

    @Override
    public void eliminar(int id) {
        System.out.printf("Persona" + id + "eliminado" );
    }

}
