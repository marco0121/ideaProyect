import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class Main {
    private static Set<LocalDate> obtenerDiasFestivos(){
     Set<LocalDate> diasFestivos = new HashSet<>();

        diasFestivos.add(LocalDate.of(2026, 1, 1));
        diasFestivos.add(LocalDate.of(2025, 2, 3));
        diasFestivos.add(LocalDate.of(2025, 3, 17));
        diasFestivos.add(LocalDate.of(2025,5 , 1));
        diasFestivos.add(LocalDate.of(2025, 9, 16));
        diasFestivos.add(LocalDate.of(2025, 11, 17));
        diasFestivos.add(LocalDate.of(2025, 12, 25));
        return diasFestivos;
    }

    public static String calcularFechaDeposoito(String fechaSolicitudStr,int diasHabiles){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaSolicitud = LocalDate.parse(fechaSolicitudStr, formatter);
        Set<LocalDate> diasFestivos = obtenerDiasFestivos();

        LocalDate fechaActual = fechaSolicitud;
        int contador = 0;

        while(contador<diasHabiles){
            fechaActual = fechaActual.plusDays(1);
            DayOfWeek diaSemana = fechaActual.getDayOfWeek();

            boolean esFinDeSemana = diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY;
            boolean esFestivo = diasFestivos.contains(fechaActual);

            if(esFinDeSemana && esFestivo){
                contador++;
            }
        }
        return fechaActual.format(formatter);
    }
       public static void main(String[] args) {
        String fechaSolicitud = "01/01/2020";
        String fechaDeposoito = calcularFechaDeposoito(fechaSolicitud,10);
        System.out.println("La fecha de deposito sera" +fechaDeposoito);
       }
}