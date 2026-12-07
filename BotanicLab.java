import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class BotanicLab extends JFrame {
    private final int MAX_TAMANO = 5;
    private int tamanoActual = 3;

    private Planta[][] matrizPlantas = new Planta[MAX_TAMANO][MAX_TAMANO];
    private JButton[][] botonesMatriz = new JButton[MAX_TAMANO][MAX_TAMANO];

    private int aguaDisponible = 80;
    private int monedas = 60;
    private int turnoActual = 1;

    private String climaActual = "Templado";
    private int penalizacionSequiaExtra = 0;

    private boolean tieneAspersores = false;
    private boolean tieneAbonoOrganico = false;
    private double multiplicadorMercado = 1.0;

    private int cosechasTotales = 0;
    private int plagasCuradas = 0;
    private int misionesCompletadas = 0;
    private boolean mision1Completada = false;
    private boolean mision2Completada = false;
    private boolean mision3Completada = false;
    private boolean mision4Completada = false;
    private boolean mision5Completada = false;
    private Set<String> casillasConPlaga = new HashSet<>();

    private List<String> inventarioSemillas = new ArrayList<>();
    private List<String> inventarioCosechas = new ArrayList<>();
    private Set<String> plantasDesbloqueadas = new HashSet<>();

    private JPanel panelMatriz;
    private JLabel lblEstado;
    private JTextArea areaConsola;

    public BotanicLab() {
        plantasDesbloqueadas.add("Maíz");
        plantasDesbloqueadas.add("Papa");

        setTitle("BotanicLab - Gestión de Laboratorio Botánico");
        setSize(960, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = new JPanel(new GridLayout(1, 1));
        lblEstado = new JLabel("", JLabel.CENTER);
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 12));
        actualizarMarcadores();
        panelSuperior.add(lblEstado);
        add(panelSuperior, BorderLayout.NORTH);

        panelMatriz = new JPanel();
        panelMatriz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        reconstruirMatrizGrafica();
        add(panelMatriz, BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        panelDerecho.setPreferredSize(new Dimension(350, 0));

        areaConsola = new JTextArea();
        areaConsola.setEditable(false);
        areaConsola.setText("¡Bienvenido a BotanicLab!\n");
        JScrollPane scroll = new JScrollPane(areaConsola);
        panelDerecho.add(scroll, BorderLayout.CENTER);

        JPanel panelBotonesAccion = new JPanel(new GridLayout(8, 1, 5, 5));

        JButton btnInventario = new JButton("🎒 Inventario (Semillas y Cultivos)");
        btnInventario.setBackground(new Color(220, 235, 255));
        btnInventario.addActionListener(e -> abrirInventario());
        panelBotonesAccion.add(btnInventario);

        JButton btnMercado = new JButton("🛒 Mercado (Semillas / Cosechas)");
        btnMercado.setBackground(new Color(255, 240, 200));
        btnMercado.addActionListener(e -> abrirMercado());
        panelBotonesAccion.add(btnMercado);

        JButton btnDesbloquear = new JButton("🔓 Desbloquear Plantas");
        btnDesbloquear.setBackground(new Color(225, 225, 250));
        btnDesbloquear.addActionListener(e -> abrirMenuDesbloqueo());
        panelBotonesAccion.add(btnDesbloquear);

        JButton btnMejorarJardin = new JButton("📐 Mejorar Tamaño del Jardín");
        btnMejorarJardin.setBackground(new Color(255, 225, 210));
        btnMejorarJardin.addActionListener(e -> mejorarJardin());
        panelBotonesAccion.add(btnMejorarJardin);

        JButton btnMejorasLab = new JButton("🧪 Mejoras Lab (Riego / Abono)");
        btnMejorasLab.setBackground(new Color(210, 240, 245));
        btnMejorasLab.addActionListener(e -> abrirMejorasLaboratorio());
        panelBotonesAccion.add(btnMejorasLab);

        JButton btnMisiones = new JButton("🎯 Misiones y Estadísticas");
        btnMisiones.setBackground(new Color(245, 235, 210));
        btnMisiones.addActionListener(e -> abrirMenuMisiones());
        panelBotonesAccion.add(btnMisiones);

        JButton btnArchivo = new JButton("💾 Guardar / Cargar Partida");
        btnArchivo.setBackground(new Color(235, 235, 235));
        btnArchivo.addActionListener(e -> abrirMenuArchivo());
        panelBotonesAccion.add(btnArchivo);

        JButton btnAvanzarTurno = new JButton("⌛ Pasar de Turno");
        btnAvanzarTurno.setBackground(new Color(220, 240, 220));
        btnAvanzarTurno.addActionListener(e -> avanzarTurno());
        panelBotonesAccion.add(btnAvanzarTurno);

        panelDerecho.add(panelBotonesAccion, BorderLayout.SOUTH);
        add(panelDerecho, BorderLayout.EAST);
    }

    private void abrirInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SEMILLAS COMPRADAS ===\n");
        if (inventarioSemillas.isEmpty()) {
            sb.append("- Ninguna semilla\n");
        } else {
            String[] especies = {"Maíz", "Papa", "Tomate", "Zanahoria", "Orquídea"};
            for (String esp : especies) {
                int cant = 0;
                for (String s : inventarioSemillas) {
                    if (esp.equals(s)) cant++;
                }
                if (cant > 0) {
                    sb.append("- ").append(esp).append(": ").append(cant).append("\n");
                }
            }
        }

        sb.append("\n=== CULTIVOS COSECHADOS ===\n");
        if (inventarioCosechas.isEmpty()) {
            sb.append("- Ningún cultivo cosechado\n");
        } else {
            for (String reg : inventarioCosechas) {
                String[] partes = reg.split("\\|");
                String esp = partes[0];
                String cal = partes.length > 1 ? partes[1] : "Estándar";
                Planta modelo = crearPlantaPorNombre(esp);
                int valorEstimado = modelo != null ? modelo.calcularPrecioVenta(cal, multiplicadorMercado) : 20;
                sb.append("- ").append(esp).append(" [").append(cal).append("] (~").append(valorEstimado).append(" 🪙)\n");
            }
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "Inventario del Laboratorio", JOptionPane.INFORMATION_MESSAGE);
    }

    private int obtenerCostoMejoraJardin() {
        if (tamanoActual == 3) return 50;
        if (tamanoActual == 4) return 90;
        return -1;
    }

    private void mejorarJardin() {
        if (tamanoActual >= MAX_TAMANO) {
            JOptionPane.showMessageDialog(this, "El jardín ya alcanzó su tamaño máximo (" + MAX_TAMANO + "x" + MAX_TAMANO + ").");
            return;
        }

        int costo = obtenerCostoMejoraJardin();
        int nuevoTamano = tamanoActual + 1;
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Expandir jardín de " + tamanoActual + "x" + tamanoActual + " a " + nuevoTamano + "x" + nuevoTamano + " por " + costo + " 🪙?",
                "Mejorar Jardín",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion == JOptionPane.YES_OPTION) {
            if (monedas >= costo) {
                monedas -= costo;
                tamanoActual = nuevoTamano;
                reconstruirMatrizGrafica();
                verificarMisiones();
                actualizarMarcadores();
                areaConsola.append("📐 ¡Jardín expandido a " + tamanoActual + "x" + tamanoActual + "! (-" + costo + " 🪙).\n");
            } else {
                JOptionPane.showMessageDialog(this, "No tienes suficientes monedas.");
            }
        }
    }

    private void abrirMenuDesbloqueo() {
        List<String> opcionesBloqueadas = new ArrayList<>();
        List<String> especiesBloqueadas = new ArrayList<>();
        String[] candidatas = {"Tomate", "Zanahoria", "Orquídea"};

        for (String esp : candidatas) {
            if (!plantasDesbloqueadas.contains(esp)) {
                Planta m = crearPlantaPorNombre(esp);
                opcionesBloqueadas.add(esp + " (Coste: " + m.getCostoDesbloqueo() + " 🪙 | Madura en: " + m.getTurnosParaCosechar() + " turnos | Venta base: " + m.getPrecioVentaBase() + " 🪙)");
                especiesBloqueadas.add(esp);
            }
        }

        if (opcionesBloqueadas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "¡Ya desbloqueaste todas las especies disponibles!");
            return;
        }

        String[] arr = opcionesBloqueadas.toArray(new String[0]);
        int idx = JOptionPane.showOptionDialog(
                this,
                "Monedas: " + monedas + " 🪙\nElige una especie para desbloquear:",
                "Desbloquear Plantas",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                arr,
                arr[0]
        );

        if (idx >= 0 && idx < especiesBloqueadas.size()) {
            String especie = especiesBloqueadas.get(idx);
            Planta m = crearPlantaPorNombre(especie);
            procesarDesbloqueo(especie, m.getCostoDesbloqueo());
        }
    }

    private void procesarDesbloqueo(String especie, int costo) {
        if (monedas >= costo) {
            monedas -= costo;
            plantasDesbloqueadas.add(especie);
            actualizarMarcadores();
            areaConsola.append("🔓 Desbloqueaste la especie " + especie + " (-" + costo + " 🪙).\n");
        } else {
            JOptionPane.showMessageDialog(this, "No tienes suficientes monedas para desbloquear " + especie + ".");
        }
    }

    private void abrirMejorasLaboratorio() {
        List<String> opciones = new ArrayList<>();
        if (!tieneAspersores) opciones.add("Sistema de aspersores (Coste: 45 🪙)");
        if (!tieneAbonoOrganico) opciones.add("Abono orgánico (Coste: 50 🪙)");

        if (opciones.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ya adquiriste todas las mejoras del laboratorio.");
            return;
        }

        String[] arr = opciones.toArray(new String[0]);
        String seleccion = (String) JOptionPane.showInputDialog(
                this,
                "Monedas: " + monedas + " 🪙\nElige una mejora para el laboratorio:",
                "Mejoras del Laboratorio",
                JOptionPane.QUESTION_MESSAGE,
                null,
                arr,
                arr[0]
        );

        if (seleccion != null) {
            if (seleccion.startsWith("Sistema de aspersores") && monedas >= 45) {
                monedas -= 45;
                tieneAspersores = true;
                verificarMisiones();
                areaConsola.append("🚿 Activaste el Sistema de aspersores (-45 🪙).\n");
            } else if (seleccion.startsWith("Abono orgánico") && monedas >= 50) {
                monedas -= 50;
                tieneAbonoOrganico = true;
                verificarMisiones();
                areaConsola.append("🌿 Activaste el Abono orgánico (-50 🪙).\n");
            } else {
                JOptionPane.showMessageDialog(this, "No tienes suficientes monedas.");
            }
            actualizarMarcadores();
        }
    }

    private void notificarMisionCompletada(String tituloMision, String recompensaTexto) {
        misionesCompletadas++;
        areaConsola.append("🏆 ¡Misión completada: " + tituloMision + "! (" + recompensaTexto + ").\n");
        JOptionPane.showMessageDialog(
                this,
                "¡Misión completada!\n\n" + tituloMision + "\nRecompensa: " + recompensaTexto,
                "Notificación de Misión",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void verificarMisiones() {
        if (!mision1Completada && cosechasTotales >= 3) {
            mision1Completada = true;
            monedas += 30;
            notificarMisionCompletada("Cosecha 3 cultivos", "+30 🪙");
        }
        if (!mision2Completada && tamanoActual >= 4) {
            mision2Completada = true;
            aguaDisponible += 25;
            notificarMisionCompletada("Expande el jardín a 4x4", "+25 💧");
        }
        if (!mision3Completada && plagasCuradas >= 2) {
            mision3Completada = true;
            monedas += 25;
            notificarMisionCompletada("Cura 2 plagas", "+25 🪙");
        }
        if (!mision4Completada && (tieneAspersores || tieneAbonoOrganico)) {
            mision4Completada = true;
            aguaDisponible += 20;
            notificarMisionCompletada("Adquiere una mejora del laboratorio", "+20 💧");
        }
        if (!mision5Completada && tamanoActual >= 5) {
            mision5Completada = true;
            monedas += 60;
            notificarMisionCompletada("Alcanza el jardín máximo 5x5", "+60 🪙");
        }
    }

    private void abrirMenuMisiones() {
        String estado1 = mision1Completada ? "[Completada]" : "[En progreso: " + cosechasTotales + "/3]";
        String estado2 = mision2Completada ? "[Completada]" : "[Jardín: " + tamanoActual + "x" + tamanoActual + "/4x4]";
        String estado3 = mision3Completada ? "[Completada]" : "[En progreso: " + plagasCuradas + "/2]";
        boolean tieneMejora = tieneAspersores || tieneAbonoOrganico;
        String estado4 = mision4Completada ? "[Completada]" : (tieneMejora ? "[Lista]" : "[Pendiente]");
        String estado5 = mision5Completada ? "[Completada]" : "[Jardín: " + tamanoActual + "x" + tamanoActual + "/5x5]";

        String msg = "Misiones del Laboratorio:\n"
                + "1. Cosechar 3 cultivos -> +30 🪙 " + estado1 + "\n"
                + "2. Expandir jardín a 4x4 -> +25 💧 " + estado2 + "\n"
                + "3. Curar 2 plagas -> +25 🪙 " + estado3 + "\n"
                + "4. Comprar 1 mejora de lab -> +20 💧 " + estado4 + "\n"
                + "5. Expandir jardín a 5x5 -> +60 🪙 " + estado5 + "\n\n"
                + "Estadísticas actuales:\n"
                + "- Cosechas totales: " + cosechasTotales + "\n"
                + "- Plagas curadas: " + plagasCuradas + "\n"
                + "- Misiones completadas: " + misionesCompletadas + "/5";
        JOptionPane.showMessageDialog(this, msg, "Misiones y Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }

    private void abrirMercado() {
        List<String> opciones = new ArrayList<>();
        List<String> claves = new ArrayList<>();

        String[] ordenEspecies = {"Maíz", "Papa", "Tomate", "Zanahoria", "Orquídea"};
        for (String esp : ordenEspecies) {
            if (plantasDesbloqueadas.contains(esp)) {
                Planta modelo = crearPlantaPorNombre(esp);
                int costo = modelo != null ? modelo.getPrecioSemilla() : 10;
                opciones.add("Semilla " + esp + " (Coste: " + costo + " 🪙)");
                claves.add(esp);
            }
        }

        opciones.add("Vender 1 Cultivo 🌾");
        claves.add("VENDER_UNO");

        opciones.add("Vender Todo (" + inventarioCosechas.size() + ") 💰");
        claves.add("VENDER_TODO");

        String[] opcionesMercado = opciones.toArray(new String[0]);
        int seleccion = JOptionPane.showOptionDialog(
                this,
                "Mercado - Monedas: " + monedas + " 🪙 | Factor venta: " + String.format("%.1fx", multiplicadorMercado),
                "Mercado",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesMercado,
                opcionesMercado[0]
        );

        if (seleccion >= 0 && seleccion < claves.size()) {
            String clave = claves.get(seleccion);
            if ("VENDER_UNO".equals(clave)) {
                venderCultivo();
            } else if ("VENDER_TODO".equals(clave)) {
                venderTodo();
            } else {
                Planta modelo = crearPlantaPorNombre(clave);
                int costoUnitario = modelo != null ? modelo.getPrecioSemilla() : 10;
                comprarSemilla(clave, costoUnitario);
            }
        }
        actualizarMarcadores();
    }

    private void comprarSemilla(String nombre, int costoUnitario) {
        String entrada = JOptionPane.showInputDialog(
                this,
                "Semilla de " + nombre + " (" + costoUnitario + " 🪙 c/u) | Monedas: " + monedas + " 🪙\n¿Cuántas deseas comprar?",
                "1"
        );

        if (entrada == null) {
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(entrada.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un número válido.");
            return;
        }

        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0.");
            return;
        }

        int costoTotal = costoUnitario * cantidad;
        if (monedas >= costoTotal) {
            monedas -= costoTotal;
            for (int i = 0; i < cantidad; i++) {
                inventarioSemillas.add(nombre);
            }
            areaConsola.append("🛒 Compraste " + cantidad + " semilla(s) de " + nombre + " (-" + costoTotal + " 🪙).\n");
        } else {
            JOptionPane.showMessageDialog(this, "Sin fondos. Necesitas " + costoTotal + " 🪙 para " + cantidad + " semilla(s).");
        }
    }

    private void venderCultivo() {
        if (inventarioCosechas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay cosechas para vender.");
            return;
        }

        String[] etiquetas = new String[inventarioCosechas.size()];
        for (int i = 0; i < inventarioCosechas.size(); i++) {
            String[] partes = inventarioCosechas.get(i).split("\\|");
            String especie = partes[0];
            String calidad = partes.length > 1 ? partes[1] : "Estándar";
            Planta modelo = crearPlantaPorNombre(especie);
            int precio = modelo != null ? modelo.calcularPrecioVenta(calidad, multiplicadorMercado) : 20;
            etiquetas[i] = especie + " [" + calidad + "] -> " + precio + " 🪙";
        }

        int indice = JOptionPane.showOptionDialog(
                this,
                "Elige cultivo a vender:",
                "Vender",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                etiquetas,
                etiquetas[0]
        );

        if (indice >= 0 && indice < inventarioCosechas.size()) {
            String registro = inventarioCosechas.remove(indice);
            String[] partes = registro.split("\\|");
            String especie = partes[0];
            String calidad = partes.length > 1 ? partes[1] : "Estándar";

            Planta modelo = crearPlantaPorNombre(especie);
            int ganancia = modelo != null ? modelo.calcularPrecioVenta(calidad, multiplicadorMercado) : 20;

            monedas += ganancia;
            areaConsola.append("💰 Vendiste " + especie + " [" + calidad + "] por +" + ganancia + " 🪙.\n");
        }
    }

    private void venderTodo() {
        if (inventarioCosechas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay cosechas para vender.");
            return;
        }

        int totalGanancia = 0;
        int cantidadVendida = inventarioCosechas.size();

        for (String registro : inventarioCosechas) {
            String[] partes = registro.split("\\|");
            String especie = partes[0];
            String calidad = partes.length > 1 ? partes[1] : "Estándar";
            Planta modelo = crearPlantaPorNombre(especie);
            int gananciaItem = modelo != null ? modelo.calcularPrecioVenta(calidad, multiplicadorMercado) : 20;
            totalGanancia += gananciaItem;
        }

        inventarioCosechas.clear();
        monedas += totalGanancia;
        areaConsola.append("💰 Vendiste TODO (" + cantidadVendida + " cultivos) por +" + totalGanancia + " 🪙.\n");
    }

    private void interactuarConCasilla(int f, int c) {
        Planta planta = matrizPlantas[f][c];
        String claveCasilla = f + "," + c;

        if (planta != null && planta.getSalud() > 0 && casillasConPlaga.contains(claveCasilla)) {
            int resp = JOptionPane.showConfirmDialog(
                    this,
                    "La planta en [" + f + "][" + c + "] tiene plaga. ¿Curarla por 10 🪙?",
                    "Control de Plagas",
                    JOptionPane.YES_NO_OPTION
            );
            if (resp == JOptionPane.YES_OPTION) {
                if (monedas >= 10) {
                    monedas -= 10;
                    planta.salud = Math.min(100, planta.salud + 15);
                    casillasConPlaga.remove(claveCasilla);
                    plagasCuradas++;
                    verificarMisiones();
                    areaConsola.append("🧴 Curaste la plaga en [" + f + "][" + c + "] (-10 🪙).\n");
                } else {
                    JOptionPane.showMessageDialog(this, "No tienes suficientes monedas para curar la plaga.");
                }
            }
            actualizarMarcadores();
            actualizarMatrizGrafica();
            return;
        }

        if (planta == null) {
            casillasConPlaga.remove(claveCasilla);
            if (inventarioSemillas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Inventario de semillas vacío.");
                return;
            }
            String[] semillas = inventarioSemillas.toArray(new String[0]);
            String elegida = (String) JOptionPane.showInputDialog(this, "Plantar en [" + f + "][" + c + "]:", "Sembrar", JOptionPane.QUESTION_MESSAGE, null, semillas, semillas[0]);

            if (elegida != null) {
                Planta nueva = crearPlantaPorNombre(elegida);
                if (nueva != null) {
                    matrizPlantas[f][c] = nueva;
                    inventarioSemillas.remove(elegida);
                    areaConsola.append("🌱 Sembraste " + elegida + " en [" + f + "][" + c + "].\n");
                }
            }
        } else {
            if (planta.getSalud() <= 0) {
                casillasConPlaga.remove(claveCasilla);
                matrizPlantas[f][c] = null;
                areaConsola.append("🧹 Limpiaste planta muerta.\n");
            } else if (planta.isListaParaCosechar()) {
                String calidad = planta.getSalud() >= 80 ? "Óptima" : "Estándar";
                inventarioCosechas.add(planta.getNombre() + "|" + calidad);
                matrizPlantas[f][c] = null;
                cosechasTotales++;
                verificarMisiones();
                areaConsola.append("🌾 Cosechaste " + planta.getNombre() + " (Calidad: " + calidad + ").\n");
            } else {
                if (aguaDisponible >= 10) {
                    aguaDisponible -= 10;
                    planta.regar();
                    areaConsola.append("💧 Regaste " + planta.getNombre() + ".\n");
                } else {
                    JOptionPane.showMessageDialog(this, "No hay agua disponible.");
                }
            }
        }
        actualizarMarcadores();
        actualizarMatrizGrafica();
    }

    private void sortearEventoPlaga() {
        casillasConPlaga.clear();
        if (Math.random() < 0.35) {
            List<int[]> vivas = new ArrayList<>();
            for (int i = 0; i < tamanoActual; i++) {
                for (int j = 0; j < tamanoActual; j++) {
                    Planta p = matrizPlantas[i][j];
                    if (p != null && p.getSalud() > 0) {
                        vivas.add(new int[]{i, j});
                    }
                }
            }
            if (!vivas.isEmpty()) {
                int[] elegida = vivas.get((int) (Math.random() * vivas.size()));
                int f = elegida[0];
                int c = elegida[1];
                Planta p = matrizPlantas[f][c];
                p.salud = Math.max(0, p.salud - 15);
                casillasConPlaga.add(f + "," + c);
                areaConsola.append("🐛 ¡Plaga en [" + f + "][" + c + "] (" + p.getNombre() + ")! (-15 Salud, haz clic para curar).\n");
            }
        }
    }

    private void sortearClimaTurno() {
        int evento = (int) (Math.random() * 4);
        penalizacionSequiaExtra = 0;

        switch (evento) {
            case 0:
                climaActual = "Lluvia";
                aguaDisponible += 15;
                areaConsola.append("🌧️ Clima: Lluvia (+15 💧 y riego automático a plantas vivas).\n");
                for (int i = 0; i < tamanoActual; i++) {
                    for (int j = 0; j < tamanoActual; j++) {
                        Planta p = matrizPlantas[i][j];
                        if (p != null && p.getSalud() > 0) {
                            p.regar();
                        }
                    }
                }
                break;
            case 1:
                climaActual = "Ola de calor";
                penalizacionSequiaExtra = 10;
                areaConsola.append("🔥 Clima: Ola de calor (+10 de daño extra si no riegas).\n");
                break;
            default:
                climaActual = "Templado";
                areaConsola.append("🌤️ Clima: Templado.\n");
                break;
        }
    }

    private void actualizarPreciosDinamicos() {
        if (turnoActual % 3 == 0) {
            int estado = (int) (Math.random() * 3);
            if (estado == 0) {
                multiplicadorMercado = 0.8;
                areaConsola.append("📉 Mercado: Baja demanda (precios de venta al 80%).\n");
            } else if (estado == 2) {
                multiplicadorMercado = 1.2;
                areaConsola.append("📈 Mercado: Alta demanda (precios de venta al 120%).\n");
            } else {
                multiplicadorMercado = 1.0;
                areaConsola.append("⚖️ Mercado: Demanda estable (precios normales).\n");
            }
        }
    }

    private void avanzarTurno() {
        areaConsola.append("\n--- TURNO " + turnoActual + " ---\n");
        sortearClimaTurno();

        if (tieneAspersores) {
            for (int i = 0; i < tamanoActual; i++) {
                for (int j = 0; j < tamanoActual; j++) {
                    Planta p = matrizPlantas[i][j];
                    if (p != null && p.getSalud() > 0) {
                        p.regar();
                    }
                }
            }
            areaConsola.append("🚿 Aspersores regaron automáticamente las plantas vivas.\n");
        }

        for (int i = 0; i < tamanoActual; i++) {
            for (int j = 0; j < tamanoActual; j++) {
                Planta p = matrizPlantas[i][j];
                if (p != null && p.getSalud() > 0) {
                    if (!p.regadaEnEsteTurno && penalizacionSequiaExtra > 0) {
                        p.salud = Math.max(0, p.salud - penalizacionSequiaExtra);
                        areaConsola.append("🔥 " + p.getNombre() + " sufrió -" + penalizacionSequiaExtra + " salud extra por ola de calor.\n");
                    }
                    if (p.getSalud() > 0) {
                        areaConsola.append(p.procesarTurno());
                        if (p.getSalud() > 0 && tieneAbonoOrganico) {
                            p.avanzarCrecimientoExtra();
                        }
                    }
                }
            }
        }

        sortearEventoPlaga();
        verificarMisiones();
        turnoActual++;
        aguaDisponible += 20;
        actualizarPreciosDinamicos();
        actualizarMarcadores();
        actualizarMatrizGrafica();
    }

    private void abrirMenuArchivo() {
        String[] opciones = { "Guardar partida (.txt)", "Cargar partida (.txt)" };
        int op = JOptionPane.showOptionDialog(
                this,
                "Gestión de partida en archivo de texto:",
                "Guardar / Cargar",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (op == 0) {
            guardarPartidaTexto();
        } else if (op == 1) {
            cargarPartidaTexto();
        }
    }

    private void guardarPartidaTexto() {
        try (PrintWriter out = new PrintWriter(new File("botaniclab_save.txt"))) {
            out.println(turnoActual);
            out.println(aguaDisponible);
            out.println(monedas);
            out.println(tamanoActual);
            out.println(climaActual);
            out.println(tieneAspersores);
            out.println(tieneAbonoOrganico);
            out.println(multiplicadorMercado);
            out.println(String.join(",", inventarioSemillas));
            out.println(String.join(";", inventarioCosechas));
            out.println(String.join(",", plantasDesbloqueadas));
            out.println("STATS," + cosechasTotales + "," + plagasCuradas + "," + misionesCompletadas
                    + "," + mision1Completada + "," + mision2Completada + "," + mision3Completada
                    + "," + mision4Completada + "," + mision5Completada);

            for (int i = 0; i < tamanoActual; i++) {
                for (int j = 0; j < tamanoActual; j++) {
                    Planta p = matrizPlantas[i][j];
                    if (p == null) {
                        out.println(i + "," + j + ",VACIO");
                    } else {
                        out.println(i + "," + j + "," + p.getNombre() + "," + p.getSalud() + "," + p.turnosCrecimiento + "," + p.regadaEnEsteTurno + "," + p.isListaParaCosechar());
                    }
                }
            }
            areaConsola.append("💾 Partida guardada en botaniclab_save.txt.\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar la partida.");
        }
    }

    private void cargarPartidaTexto() {
        File archivo = new File("botaniclab_save.txt");
        if (!archivo.exists()) {
            JOptionPane.showMessageDialog(this, "No existe el archivo botaniclab_save.txt.");
            return;
        }

        try (Scanner sc = new Scanner(archivo)) {
            turnoActual = Integer.parseInt(sc.nextLine().trim());
            aguaDisponible = Integer.parseInt(sc.nextLine().trim());
            monedas = Integer.parseInt(sc.nextLine().trim());
            tamanoActual = Integer.parseInt(sc.nextLine().trim());
            climaActual = sc.nextLine().trim();
            tieneAspersores = Boolean.parseBoolean(sc.nextLine().trim());
            tieneAbonoOrganico = Boolean.parseBoolean(sc.nextLine().trim());
            multiplicadorMercado = Double.parseDouble(sc.nextLine().trim());

            inventarioSemillas.clear();
            String lineaSemillas = sc.nextLine().trim();
            if (!lineaSemillas.isEmpty()) {
                for (String s : lineaSemillas.split(",")) inventarioSemillas.add(s);
            }

            inventarioCosechas.clear();
            String lineaCosechas = sc.nextLine().trim();
            if (!lineaCosechas.isEmpty()) {
                for (String c : lineaCosechas.split(";")) inventarioCosechas.add(c);
            }

            plantasDesbloqueadas.clear();
            String lineaDesbloqueadas = sc.nextLine().trim();
            if (!lineaDesbloqueadas.isEmpty()) {
                for (String d : lineaDesbloqueadas.split(",")) plantasDesbloqueadas.add(d);
            }

            casillasConPlaga.clear();
            for (int i = 0; i < MAX_TAMANO; i++) {
                for (int j = 0; j < MAX_TAMANO; j++) {
                    matrizPlantas[i][j] = null;
                }
            }

            while (sc.hasNextLine()) {
                String fila = sc.nextLine().trim();
                if (fila.isEmpty()) continue;
                if (fila.startsWith("STATS,")) {
                    String[] st = fila.split(",");
                    if (st.length >= 6) {
                        cosechasTotales = Integer.parseInt(st[1]);
                        plagasCuradas = Integer.parseInt(st[2]);
                        misionesCompletadas = Integer.parseInt(st[3]);
                        mision1Completada = Boolean.parseBoolean(st[4]);
                        mision2Completada = Boolean.parseBoolean(st[5]);
                        if (st.length >= 9) {
                            mision3Completada = Boolean.parseBoolean(st[6]);
                            mision4Completada = Boolean.parseBoolean(st[7]);
                            mision5Completada = Boolean.parseBoolean(st[8]);
                        }
                    }
                    continue;
                }
                String[] partes = fila.split(",");
                if (partes.length >= 3) {
                    int f = Integer.parseInt(partes[0]);
                    int c = Integer.parseInt(partes[1]);
                    if (!"VACIO".equals(partes[2])) {
                        Planta p = crearPlantaPorNombre(partes[2]);
                        if (p != null && partes.length >= 7) {
                            p.salud = Integer.parseInt(partes[3]);
                            p.turnosCrecimiento = Integer.parseInt(partes[4]);
                            p.regadaEnEsteTurno = Boolean.parseBoolean(partes[5]);
                            p.listaParaCosechar = Boolean.parseBoolean(partes[6]);
                            matrizPlantas[f][c] = p;
                        }
                    }
                }
            }

            reconstruirMatrizGrafica();
            actualizarMarcadores();
            areaConsola.append("📂 Partida cargada desde botaniclab_save.txt.\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al leer el archivo de partida.");
        }
    }

    private Planta crearPlantaPorNombre(String nombre) {
        switch (nombre) {
            case "Orquídea": return new Orquidea();
            case "Maíz": return new Maiz();
            case "Tomate": return new Tomate();
            case "Papa": return new Papa();
            case "Zanahoria": return new Zanahoria();
            default: return null;
        }
    }

    private void reconstruirMatrizGrafica() {
        panelMatriz.removeAll();
        panelMatriz.setLayout(new GridLayout(tamanoActual, tamanoActual, 8, 8));

        for (int i = 0; i < tamanoActual; i++) {
            for (int j = 0; j < tamanoActual; j++) {
                final int f = i;
                final int c = j;
                if (botonesMatriz[i][j] == null) {
                    botonesMatriz[i][j] = new JButton("Vacío");
                    botonesMatriz[i][j].setFont(new Font("SansSerif", Font.PLAIN, 11));
                    botonesMatriz[i][j].addActionListener(e -> interactuarConCasilla(f, c));
                }
                panelMatriz.add(botonesMatriz[i][j]);
            }
        }

        actualizarMatrizGrafica();
        panelMatriz.revalidate();
        panelMatriz.repaint();
    }

    private void actualizarMatrizGrafica() {
        for (int i = 0; i < tamanoActual; i++) {
            for (int j = 0; j < tamanoActual; j++) {
                Planta p = matrizPlantas[i][j];
                String clave = i + "," + j;
                if (p == null) {
                    botonesMatriz[i][j].setText("Vacío");
                    botonesMatriz[i][j].setBackground(new Color(230, 220, 200));
                } else if (p.getSalud() <= 0) {
                    botonesMatriz[i][j].setText("Muerta");
                    botonesMatriz[i][j].setBackground(new Color(200, 180, 180));
                } else if (casillasConPlaga.contains(clave)) {
                    botonesMatriz[i][j].setText("🐛 Plaga: " + p.getNombre() + " (" + p.getSalud() + "%)");
                    botonesMatriz[i][j].setBackground(new Color(255, 195, 195));
                } else if (p.isListaParaCosechar()) {
                    botonesMatriz[i][j].setText("¡Cosechar!");
                    botonesMatriz[i][j].setBackground(new Color(255, 230, 150));
                } else {
                    botonesMatriz[i][j].setText(p.getNombre() + " (" + p.getSalud() + "% | " + p.getTurnosCrecimiento() + "/" + p.getTurnosParaCosechar() + "t)");
                    botonesMatriz[i][j].setBackground(new Color(180, 230, 180));
                }
            }
        }
    }

    private void actualizarMarcadores() {
        lblEstado.setText("Turno: " + turnoActual + " | Clima: " + climaActual + " | Jardín: " + tamanoActual + "x" + tamanoActual + " | 💧: " + aguaDisponible + " | 🪙: " + monedas + " | 🎒 Semillas: " + inventarioSemillas.size() + " | 📦 Cosechas: " + inventarioCosechas.size());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BotanicLab().setVisible(true));
    }
}
