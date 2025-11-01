import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Comparator;
import java.util.stream.Collectors;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.category.DefaultCategoryDataset;

import datechooser.beans.DateChooserCombo;
import entidades.CambioTemperatura;
import servicios.CambioTemperaturaServicio;

public class FrmCambiosTemperatura extends JFrame {

    private JComboBox cmbCiudad;
    private DateChooserCombo dccDesde, dccHasta;
    private JTabbedPane tpCambiosCiudad;
    private JPanel pnlGrafica;
    private JPanel pnlEstadisticas;
    private JPanel pnlGraficaPromedios;
    private JPanel pnlFrioCalor; 

    private List<CambioTemperatura> cambios;

    public FrmCambiosTemperatura() {

        setTitle("Registro de Cambios de Temperatura de 1 Enero 2024 al 31 Diciembre 2024");
        setSize(700, 400);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tb = new JToolBar();

        JButton btnGraficar = new JButton();
        btnGraficar.setIcon(new ImageIcon(getClass().getResource("/iconos/Grafica.png")));
        btnGraficar.setToolTipText("Grafica Temperatura vs Fecha");
        btnGraficar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnGraficarClick();
            }
        });
        tb.add(btnGraficar);

        JButton btnCalcularEstadisticas = new JButton();
        btnCalcularEstadisticas.setIcon(new ImageIcon(getClass().getResource("/iconos/Datos.png")));
        btnCalcularEstadisticas.setToolTipText("Estadísticas de la ciudad seleccionada");
        btnCalcularEstadisticas.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnCalcularEstadisticasClick();
            }
        });
        tb.add(btnCalcularEstadisticas);

        // Contenedor con BoxLayout (vertical)
        JPanel pnlCambios = new JPanel();
        pnlCambios.setLayout(new BoxLayout(pnlCambios, BoxLayout.Y_AXIS));

        JPanel pnlDatosProceso = new JPanel();
        pnlDatosProceso.setPreferredSize(new Dimension(pnlDatosProceso.getWidth(), 50)); // Altura fija de 100px
        pnlDatosProceso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlDatosProceso.setLayout(null);

        JLabel lblCiudad = new JLabel("Ciudad solo 2024");
        lblCiudad.setBounds(10, 10, 100, 25);
        pnlDatosProceso.add(lblCiudad);

        cmbCiudad = new JComboBox();
        cmbCiudad.setBounds(110, 10, 100, 25);
        pnlDatosProceso.add(cmbCiudad);

        dccDesde = new DateChooserCombo();
        dccDesde.setBounds(220, 10, 100, 25);
        pnlDatosProceso.add(dccDesde);

        dccHasta = new DateChooserCombo();
        dccHasta.setBounds(330, 10, 100, 25);
        pnlDatosProceso.add(dccHasta);

        pnlGrafica = new JPanel();
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        pnlEstadisticas = new JPanel();

       
        pnlGraficaPromedios = new JPanel();
        JScrollPane spGraficaPromedios = new JScrollPane(pnlGraficaPromedios);

       
        pnlFrioCalor = new JPanel();
        JScrollPane spFrioCalor = new JScrollPane(pnlFrioCalor);

        tpCambiosCiudad = new JTabbedPane();
        tpCambiosCiudad.addTab("Gráfica Temp. Por Ciudad  ", spGrafica);
        tpCambiosCiudad.addTab("Estadísticas Por Ciudad", pnlEstadisticas);
        tpCambiosCiudad.addTab("Frio Vs Calor", spFrioCalor);
        tpCambiosCiudad.addTab("Grafica de Temp. Prom. Todas las Ciudades", spGraficaPromedios);
        
        
        
        
        pnlCambios.add(pnlDatosProceso);
        pnlCambios.add(tpCambiosCiudad);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlCambios, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String nombreArchivo = System.getProperty("user.dir") + "/src/datos/Temperaturas.csv";
        cambios = CambioTemperaturaServicio.getDatos(nombreArchivo);
        var ciudades = CambioTemperaturaServicio.getCiudades(cambios);

        DefaultComboBoxModel modelo = new DefaultComboBoxModel(ciudades.toArray());
        cmbCiudad.setModel(modelo);
    }

    private void btnGraficarClick() {
        if (cmbCiudad.getSelectedIndex() >= 0) {

            String ciudad = (String) cmbCiudad.getSelectedItem();
            LocalDate desde = dccDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate hasta = dccHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (ciudad.isEmpty() && desde.isAfter(hasta)) {
                JOptionPane.showMessageDialog(null, "Datos no válidos");
                return;
            }

            var datosGrafica = CambioTemperaturaServicio
                    .extraerDatosGrafica(CambioTemperaturaServicio.filtrar(cambios, ciudad, desde, hasta));

            TimeSeries serie = new TimeSeries("Cambio de Temperatura en °C de " + ciudad);
            for (var item : datosGrafica.entrySet()) {
                var fecha = item.getKey();
                serie.addOrUpdate(new Day(fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear()),
                        item.getValue());
            }

            TimeSeriesCollection series = new TimeSeriesCollection();
            series.addSeries(serie);

            JFreeChart graficador = ChartFactory.createTimeSeriesChart(
                    "Gráfica de Temperatura en °C de " + ciudad + " vs Fecha",
                    "Fecha",
                    "Temperatura en °C",
                    series);

            ChartPanel pnlGraficador = new ChartPanel(graficador);
            pnlGraficador.setPreferredSize(new Dimension(600, 400));

            pnlGrafica.removeAll();
            pnlGrafica.setLayout(new BorderLayout());
            pnlGrafica.add(pnlGraficador, BorderLayout.CENTER);
            pnlGrafica.revalidate();

          
            generarGraficaPromedios(desde, hasta);
            generarFrioVsCalor(desde, hasta);

            tpCambiosCiudad.setSelectedIndex(0);
        }
    }

    private void generarGraficaPromedios(LocalDate desde, LocalDate hasta) {
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        var ciudades = CambioTemperaturaServicio.getCiudades(cambios);
        for (String ciudad : ciudades) {
            var filtrados = CambioTemperaturaServicio.filtrar(cambios, ciudad, desde, hasta);
            var temperaturas = filtrados.stream().map(CambioTemperatura::getTemperatura).toList();
            double promedio = CambioTemperaturaServicio.getPromedio(temperaturas);
            dataset.addValue(promedio, "Promedio °C", ciudad);
        }

        JFreeChart barra = ChartFactory.createBarChart(
                "Promedio de Temperatura por Ciudad en el rango de fechas seleccionado",
                "Ciudad",
                "Promedio °C",
                dataset);

        ChartPanel panelBarra = new ChartPanel(barra);
        panelBarra.setPreferredSize(new Dimension(600, 400));

        pnlGraficaPromedios.removeAll();
        pnlGraficaPromedios.setLayout(new BorderLayout());
        pnlGraficaPromedios.add(panelBarra, BorderLayout.CENTER);
        pnlGraficaPromedios.revalidate();
    }

    private void generarFrioVsCalor(LocalDate desde, LocalDate hasta) {
        
        Map<String, List<Double>> porCiudad = cambios.stream()
                .filter(c -> !c.getFecha().isBefore(desde) && !c.getFecha().isAfter(hasta))
                .collect(Collectors.groupingBy(
                        CambioTemperatura::getCiudad,
                        Collectors.mapping(CambioTemperatura::getTemperatura, Collectors.toList())
                ));

        
        Optional<Map.Entry<String, Double>> ciudadMinOpt = porCiudad.entrySet().stream()
                .map(e -> Map.entry(e.getKey(),
                        e.getValue().stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN)))
                .filter(e -> !Double.isNaN(e.getValue()))
                .min(Comparator.comparingDouble(Map.Entry::getValue));

        Optional<Map.Entry<String, Double>> ciudadMaxOpt = porCiudad.entrySet().stream()
                .map(e -> Map.entry(e.getKey(),
                        e.getValue().stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN)))
                .filter(e -> !Double.isNaN(e.getValue()))
                .max(Comparator.comparingDouble(Map.Entry::getValue));

        
        pnlFrioCalor.removeAll();
        pnlFrioCalor.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;

        if (ciudadMinOpt.isEmpty() || ciudadMaxOpt.isEmpty()) {
            pnlFrioCalor.add(new JLabel("No hay datos en el rango seleccionado."), gbc);
        } else {
            var minEntry = ciudadMinOpt.get();
            var maxEntry = ciudadMaxOpt.get();

            pnlFrioCalor.add(new JLabel("Ciudad con temperatura más baja: "), gbc);
            gbc.gridx = 1;
            pnlFrioCalor.add(new JLabel(minEntry.getKey() + " (" + String.format("%.2f °C", minEntry.getValue()) + ")"), gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            pnlFrioCalor.add(new JLabel("Ciudad con temperatura más alta: "), gbc);
            gbc.gridx = 1;
            pnlFrioCalor.add(new JLabel(maxEntry.getKey() + " (" + String.format("%.2f °C", maxEntry.getValue()) + ")"), gbc);
        }

        pnlFrioCalor.revalidate();
        pnlFrioCalor.repaint();
    }

    private void btnCalcularEstadisticasClick() {
        if (cmbCiudad.getSelectedIndex() >= 0) {

            String ciudad = (String) cmbCiudad.getSelectedItem();
            LocalDate desde = dccDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate hasta = dccHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (ciudad.isEmpty() && desde.isAfter(hasta)) {
                JOptionPane.showMessageDialog(null, "Datos no válidos");
                return;
            }

            pnlEstadisticas.setLayout(new GridBagLayout());
            pnlEstadisticas.removeAll();

            int fila = 0;
            var estadisticas = CambioTemperaturaServicio.getEstadisticas(cambios, ciudad, desde, hasta);
            for (var estadistica : estadisticas.entrySet()) {
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.gridx = 0;
                gbc.gridy = fila;
                pnlEstadisticas.add(new JLabel(estadistica.getKey()), gbc);
                gbc.gridx = 1;
                pnlEstadisticas.add(new JLabel(String.format("%.2f", estadistica.getValue())), gbc);
                fila++;
            }

            generarFrioVsCalor(desde, hasta);

            tpCambiosCiudad.setSelectedIndex(1);

        }
    }

}
