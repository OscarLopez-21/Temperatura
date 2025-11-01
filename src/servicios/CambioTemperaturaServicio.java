package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import entidades.CambioTemperatura;

public class CambioTemperaturaServicio {

    public static List<CambioTemperatura> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("d/M/yyyy");
        try {
            Stream<String> lineas = Files.lines(Paths.get(nombreArchivo));

            return lineas.skip(1)
                    .map(linea -> linea.split(","))
                    .map(textos -> new CambioTemperatura(textos[0],
                            LocalDate.parse(textos[1], formatoFecha),
                            Double.parseDouble(textos[2])))
                    .collect(Collectors.toList());

        } catch (Exception ex) {
            System.out.println(ex);
            return Collections.emptyList();
        }
    }

    public static List<String> getCiudades(List<CambioTemperatura> cambios) {
        return cambios.stream()
                .map(CambioTemperatura::getCiudad) // .map(cambio -> cambio.getCiudad())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public static List<CambioTemperatura> filtrar(List<CambioTemperatura> cambios,
            String ciudad, LocalDate desde, LocalDate hasta) {
        return cambios.stream()
                .filter(item -> item.getCiudad().equals(ciudad) &&
                        !(item.getFecha().isAfter(hasta) || item.getFecha().isBefore(desde)))
                .collect(Collectors.toList());
    }

    public static Map<LocalDate, Double> extraerDatosGrafica(List<CambioTemperatura> cambios) {
        return cambios.stream()
                .collect(Collectors.toMap(CambioTemperatura::getFecha, CambioTemperatura::getTemperatura));
    }

    public static double getPromedio(List<Double> datos) {
        return datos.isEmpty() ? 0 : datos.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    public static double getMaximo(List<Double> datos) {
        return datos.isEmpty() ? 0 : datos.stream().mapToDouble(Double::doubleValue).max().orElse(0);
    }

    public static double getMinimo(List<Double> datos) {
        return datos.isEmpty() ? 0 : datos.stream().mapToDouble(Double::doubleValue).min().orElse(0);
    }

    public static Map<String, Double> getEstadisticas(List<CambioTemperatura> cambiosCiudades,
            String ciudad, LocalDate desde, LocalDate hasta) {
                var datosFiltrados=filtrar(cambiosCiudades, ciudad, desde, hasta);
                var cambios=datosFiltrados.stream().map(CambioTemperatura::getTemperatura).collect(Collectors.toList());

        Map<String, Double> estadisticas = new LinkedHashMap<>();
        estadisticas.put("Promedio de la Temperatura  °C ", getPromedio(cambios));
        estadisticas.put("Temperatura máxima registrada en °C ", getMaximo(cambios));
        estadisticas.put("Temperatura mínima registrada en °C ", getMinimo(cambios));

        return estadisticas;
    }
}
