import DaoPatron.Persona;
import DaoPatron.PersonaDao;
import DaoPatron.PersonaDaoImpl;


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        PersonaDao dao = new PersonaDaoImpl();
        dao.listarTodos().forEach(x-> System.out.println(x.getNombre()));
    }
}