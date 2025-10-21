import Logica.Alumno;

public class Main {
    public static void main(String[] args) {


        Alumno alu1 = new Alumno();
        Alumno alu2 = new Alumno(5,"Marco","Olazagasti");

        System.out.println("La id del alumno 2 es: " + alu2.getId());
        System.out.println("El nombre  del alumno 2 es: " + alu2.getNombre());
        System.out.println("El apellido del alumno 3 es: " + alu2.getApellido());

        alu1.setId(8);
        alu1.setNombre("jeny");
        alu1.setApellido("corral");

        System.out.println("----------------------------------------------");
        System.out.println("La id del alumno 1 es: " + alu1.getId());
        System.out.println("El nombre  del alumno 1 es: " + alu1.getNombre());
        System.out.println("El apellido del alumno 1 es: " + alu1.getApellido());
        System.out.println("----------------------------------------------");

        alu2.setId(35);//seteo cambio de valor
        System.out.println("----------------------------------------------");
        System.out.println("La id del alumno 2 es: " + alu2.getId());
        System.out.println("El nombre  del alumno 2 es: " + alu2.getNombre());
        System.out.println("El apellido del alumno 3 es: " + alu2.getApellido());
    }
}