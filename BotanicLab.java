import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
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

    private int nivelActual = 1;
    private int experiencia = 0;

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
    private boolean mision6Completada = false;
    private boolean mision7Completada = false;
    private boolean mision8Completada = false;
    private boolean mision9Completada = false;
    private boolean mision10Completada = false;
    private Map<String, Integer> turnosPlagaRestantes = new HashMap<>();

    private List<String> inventarioSemillas = new ArrayList<>();
    private List<String> inventarioCosechas = new ArrayList<>();
    private Set<String> plantasDesbloqueadas = new HashSet<>();

    private JPanel panelMatriz;
    private JLabel lblEstado;
    private JTextArea areaConsola;

    private static final String[] TODAS_LAS_ESPECIES = {
            "Maíz", "Papa", "Rábano", "Tomate", "Zanahoria",
            "Camote", "Pimiento", "Orquídea", "Calabaza", "Melón", "Carambola", "Pitahaya"
    };

    public BotanicLab() {
        plantasDesbloqueadas.add("Maíz");
        plantasDesbloqueadas.add("Papa");

        setTitle("BotanicLab - Gestión de Laboratorio Botánico");
        setSize(980, 780);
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
        panelDerecho.setPreferredSize(new Dimension(360, 0));

        areaConsola = new JTextArea();
        areaConsola.setEditable(false);
        areaConsola.setText("¡Bienvenido a BotanicLab!\n");
        JScrollPane scroll = new JScrollPane(areaConsola);
        panelDerecho.add(scroll, BorderLayout.CENTER);

        JPanel panelBotonesAccion = new JPanel(new GridLayout(9, 1, 5, 5));

        JButton btnCultivoRapido = new JButton("⚡ Cultivo Rápido (Sembrar Masivo)");
        btnCultivoRapido.setBackground(new Color(205, 245, 215));
        btnCultivoRapido.addActionListener(e -> cultivoRapido());
        panelBotonesAccion.add(btnCultivoRapido);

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

    private int xpParaSiguienteNivel() {
        return 100 + (nivelActual - 1) * 75;
    }

    private void ganarExperiencia(int cantidad) {
        experiencia += cantidad;
        while (experiencia >= xpParaSiguienteNivel()) {
            experiencia -= xpParaSiguienteNivel();
            nivelActual++;
            monedas += 8;
            areaConsola.append("🌟 ¡Subiste al Nivel " + nivelActual + "! (+8 🪙 de bonificación).\n");
            JOptionPane.showMessageDialog(
                    this,
                    "¡Felicidades! Alcanzaste el Nivel " + nivelActual + ".\nRevisa 'Desbloquear Plantas' para ver nuevas especies disponibles.",
                    "¡Subida de Nivel!",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        verificarMisiones();
        actualizarMarcadores();
    }

    private void cultivoRapido() {
        if (inventarioSemillas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tienes semillas en el inventario para cultivo rápido.");
            return;
        }

        List<int[]> casillasVacias = new ArrayList<>();
        for (int i = 0; i < tamanoActual; i++) {
            for (int j = 0; j < tamanoActual; j++) {
                if (matrizPlantas[i][j] == null) {
                    casillasVacias.add(new int[]{i, j});
                }
            }
        }

        if (casillasVacias.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay casillas vacías en el jardín.");
            return;
        }

        List<String> disponibles = new ArrayList<>();
        for (String esp : TODAS_LAS_ESPECIES) {
            if (inventarioSemillas.contains(esp)) {
                disponibles.add(esp);
            }
        }

        String[] arr = disponibles.toArray(new String[0]);
        String elegida = (String) JOptionPane.showInputDialog(
                this,
                "Casillas vacías: " + casillasVacias.size() + "\nElige semilla para cultivo rápido:",
                "Cultivo Rápido",
                JOptionPane.QUESTION_MESSAGE,
                null,
                arr,
                arr[0]
        );

        if (elegida == null) return;

        int sembradas = 0;
        for (int[] pos : casillasVacias) {
            if (!inventarioSemillas.contains(elegida)) break;
            int f = pos[0];
            int c = pos[1];
            Planta nueva = crearPlantaPorNombre(elegida);
            if (nueva != null) {
                turnosPlagaRestantes.remove(f + "," + c);
                matrizPlantas[f][c] = nueva;
                inventarioSemillas.remove(elegida);
                sembradas++;
            }
        }

        areaConsola.append("⚡ Cultivo rápido: sembraste " + sembradas + " " + elegida + "(s).\n");
        actualizarMarcadores();
        actualizarMatrizGrafica();
    }

    private void abrirInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SEMILLAS COMPRADAS ===\n");
        if (inventarioSemillas.isEmpty()) {
            sb.append("- Ninguna semilla\n");
        } else {
            for (String esp : TODAS_LAS_ESPECIES) {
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
        List<String> opcionesDisponibles = new ArrayList<>();
        List<String> especiesDisponibles = new ArrayList<>();
        StringBuilder bloqueadasPorNivel = new StringBuilder();

        for (String esp : TODAS_LAS_ESPECIES) {
            if (!plantasDesbloqueadas.contains(esp)) {
                Planta m = crearPlantaPorNombre(esp);
                if (m != null) {
                    if (nivelActual >= m.getNivelRequerido()) {
                        opcionesDisponibles.add(esp + " [Nv." + m.getNivelRequerido() + "] (Coste: " + m.getCostoDesbloqueo() + " 🪙 | Madura: " + m.getTurnosParaCosechar() + "t | Venta: " + m.getPrecioVentaBase() + " 🪙)");
                        especiesDisponibles.add(esp);
                    } else {
                        bloqueadasPorNivel.append("- ").append(esp).append(" (Requiere Nivel ").append(m.getNivelRequerido()).append(")\n");
                    }
                }
            }
        }

        if (opcionesDisponibles.isEmpty()) {
            String msg = bloqueadasPorNivel.length() > 0
                    ? "No hay especies desbloqueables en tu Nivel " + nivelActual + " actual.\n\nPróximas especies:\n" + bloqueadasPorNivel
                    : "¡Ya desbloqueaste todas las especies disponibles!";
            JOptionPane.showMessageDialog(this, msg, "Desbloquear Plantas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] arr = opcionesDisponibles.toArray(new String[0]);
        int idx = JOptionPane.showOptionDialog(
                this,
                "Nivel actual: " + nivelActual + " | Monedas: " + monedas + " 🪙\nElige una especie para desbloquear:",
                "Desbloquear Plantas",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                arr,
                arr[0]
        );

        if (idx >= 0 && idx < especiesDisponibles.size()) {
            String especie = especiesDisponibles.get(idx);
            Planta m = crearPlantaPorNombre(especie);
            procesarDesbloqueo(especie, m.getCostoDesbloqueo());
        }
    }

    private void procesarDesbloqueo(String especie, int costo) {
        if (monedas >= costo) {
            monedas -= costo;
            plantasDesbloqueadas.add(especie);
            verificarMisiones();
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

    private void notificarMisionCompletada(String tituloMision, String recompensaExtra, int xpGanada) {
        misionesCompletadas++;
        areaConsola.append("🏆 ¡Misión completada: " + tituloMision + "! (" + recompensaExtra + " y +" + xpGanada + " XP).\n");
        JOptionPane.showMessageDialog(
                this,
                "¡Misión completada!\n\n" + tituloMision + "\nRecompensa: " + recompensaExtra + " y +" + xpGanada + " XP",
                "Notificación de Misión",
                JOptionPane.INFORMATION_MESSAGE
        );
        ganarExperiencia(xpGanada);
    }

    private void verificarMisiones() {
        if (!mision1Completada && cosechasTotales >= 3) {
            mision1Completada = true;
            monedas += 12;
            notificarMisionCompletada("Cosecha 3 cultivos", "+12 🪙", 20);
        }
        if (!mision2Completada && tamanoActual >= 4) {
            mision2Completada = true;
            aguaDisponible += 20;
            notificarMisionCompletada("Expande el jardín a 4x4", "+20 💧", 25);
        }
        if (!mision3Completada && plagasCuradas >= 2) {
            mision3Completada = true;
            monedas += 10;
            notificarMisionCompletada("Cura 2 plagas", "+10 🪙", 25);
        }
        if (!mision4Completada && (tieneAspersores || tieneAbonoOrganico)) {
            mision4Completada = true;
            aguaDisponible += 15;
            notificarMisionCompletada("Adquiere una mejora del laboratorio", "+15 💧", 30);
        }
        if (!mision5Completada && tamanoActual >= 5) {
            mision5Completada = true;
            monedas += 25;
            notificarMisionCompletada("Alcanza el jardín máximo 5x5", "+25 🪙", 45);
        }
        if (!mision6Completada && cosechasTotales >= 10) {
            mision6Completada = true;
            monedas += 18;
            notificarMisionCompletada("Cosecha 10 cultivos", "+18 🪙", 40);
        }
        if (!mision7Completada && nivelActual >= 3) {
            mision7Completada = true;
            aguaDisponible += 25;
            notificarMisionCompletada("Alcanza el Nivel 3", "+25 💧", 35);
        }
        if (!mision8Completada && plantasDesbloqueadas.size() >= 5) {
            mision8Completada = true;
            monedas += 20;
            notificarMisionCompletada("Desbloquea 5 especies", "+20 🪙", 45);
        }
        if (!mision9Completada && monedas >= 150) {
            mision9Completada = true;
            aguaDisponible += 30;
            notificarMisionCompletada("Acumula 150 monedas o más", "+30 💧", 50);
        }
        if (!mision10Completada && cosechasTotales >= 20) {
            mision10Completada = true;
            monedas += 40;
            notificarMisionCompletada("Cosecha 20 cultivos", "+40 🪙", 75);
        }
    }

    private void abrirMenuMisiones() {
        boolean tieneMejora = tieneAspersores || tieneAbonoOrganico;
        String msg = "Misiones del Laboratorio:\n"
                + "1. Cosechar 3 cultivos -> +12 🪙, +20 XP " + (mision1Completada ? "[Completada]" : "[" + cosechasTotales + "/3]") + "\n"
                + "2. Expandir jardín a 4x4 -> +20 💧, +25 XP " + (mision2Completada ? "[Completada]" : "[" + tamanoActual + "x" + tamanoActual + "/4x4]") + "\n"
                + "3. Curar 2 plagas -> +10 🪙, +25 XP " + (mision3Completada ? "[Completada]" : "[" + plagasCuradas + "/2]") + "\n"
                + "4. Comprar 1 mejora de lab -> +15 💧, +30 XP " + (mision4Completada ? "[Completada]" : (tieneMejora ? "[Lista]" : "[Pendiente]")) + "\n"
                + "5. Expandir jardín a 5x5 -> +25 🪙, +45 XP " + (mision5Completada ? "[Completada]" : "[" + tamanoActual + "x" + tamanoActual + "/5x5]") + "\n"
                + "6. Cosechar 10 cultivos -> +18 🪙, +40 XP " + (mision6Completada ? "[Completada]" : "[" + cosechasTotales + "/10]") + "\n"
                + "7. Alcanzar Nivel 3 -> +25 💧, +35 XP " + (mision7Completada ? "[Completada]" : "[Nv." + nivelActual + "/3]") + "\n"
                + "8. Desbloquear 5 especies -> +20 🪙, +45 XP " + (mision8Completada ? "[Completada]" : "[" + plantasDesbloqueadas.size() + "/5]") + "\n"
                + "9. Tener 150 monedas o más -> +30 💧, +50 XP " + (mision9Completada ? "[Completada]" : "[" + monedas + "/150 🪙]") + "\n"
                + "10. Cosechar 20 cultivos -> +40 🪙, +75 XP " + (mision10Completada ? "[Completada]" : "[" + cosechasTotales + "/20]") + "\n\n"
                + "Estadísticas actuales:\n"
                + "- Nivel actual: " + nivelActual + " (XP: " + experiencia + "/" + xpParaSiguienteNivel() + ")\n"
                + "- Cosechas totales: " + cosechasTotales + "\n"
                + "- Plagas curadas: " + plagasCuradas + "\n"
                + "- Misiones completadas: " + misionesCompletadas + "/10";
        JOptionPane.showMessageDialog(this, msg, "Misiones y Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }

    private void abrirMercado() {
        List<String> opciones = new ArrayList<>();
        List<String> claves = new ArrayList<>();

        for (String esp : TODAS_LAS_ESPECIES) {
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
            verificarMisiones();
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
            verificarMisiones();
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
        verificarMisiones();
        areaConsola.append("💰 Vendiste TODO (" + cantidadVendida + " cultivos) por +" + totalGanancia + " 🪙.\n");
    }

    private void interactuarConCasilla(int f, int c) {
        Planta planta = matrizPlantas[f][c];
        String claveCasilla = f + "," + c;

        if (planta != null && planta.getSalud() > 0 && turnosPlagaRestantes.containsKey(claveCasilla)) {
            int turnosRest = turnosPlagaRestantes.get(claveCasilla);
            int resp = JOptionPane.showConfirmDialog(
                    this,
                    "La planta en [" + f + "][" + c + "] tiene plaga (" + turnosRest + " turno(s) antes de morir). ¿Curarla por 10 🪙?",
                    "Control de Plagas",
                    JOptionPane.YES_NO_OPTION
            );
            if (resp == JOptionPane.YES_OPTION) {
                if (monedas >= 10) {
                    monedas -= 10;
                    planta.salud = Math.min(100, planta.salud + 15);
                    turnosPlagaRestantes.remove(claveCasilla);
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
            turnosPlagaRestantes.remove(claveCasilla);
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
                turnosPlagaRestantes.remove(claveCasilla);
                matrizPlantas[f][c] = null;
                areaConsola.append("🧹 Limpiaste planta muerta.\n");
            } else if (planta.isListaParaCosechar()) {
                String calidad = planta.getSalud() >= 80 ? "Óptima" : "Estándar";
                inventarioCosechas.add(planta.getNombre() + "|" + calidad);
                matrizPlantas[f][c] = null;
                cosechasTotales++;
                int xpGanada = 10 + (planta.getTurnosParaCosechar() * 2);
                ganarExperiencia(xpGanada);
                verificarMisiones();
                areaConsola.append("🌾 Cosechaste " + planta.getNombre() + " (Calidad: " + calidad + ", +" + xpGanada + " XP).\n");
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

    private void actualizarPlagasAlPasarTurno() {
        Iterator<Map.Entry<String, Integer>> it = turnosPlagaRestantes.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            String clave = entry.getKey();
            int restantes = entry.getValue() - 1;
            String[] coords = clave.split(",");
            int f = Integer.parseInt(coords[0]);
            int c = Integer.parseInt(coords[1]);
            Planta p = matrizPlantas[f][c];

            if (p == null || p.getSalud() <= 0) {
                it.remove();
                continue;
            }

            if (restantes <= 0) {
                p.salud = 0;
                it.remove();
                areaConsola.append("☠️ ¡La plaga en [" + f + "][" + c + "] (" + p.getNombre() + ") no fue curada a tiempo y mató la planta!\n");
            } else {
                entry.setValue(restantes);
                p.salud = Math.max(0, p.salud - 15);
                if (p.salud <= 0) {
                    it.remove();
                    areaConsola.append("☠️ " + p.getNombre() + " en [" + f + "][" + c + "] murió por daño de plaga (-15 Salud).\n");
                } else {
                    areaConsola.append("🐛 Plaga activa en [" + f + "][" + c + "] (" + p.getNombre() + "): queda " + restantes + " turno(s) para curarla (-15 Salud).\n");
                }
            }
        }

        if (Math.random() < 0.35) {
            List<int[]> candidatas = new ArrayList<>();
            for (int i = 0; i < tamanoActual; i++) {
                for (int j = 0; j < tamanoActual; j++) {
                    String clave = i + "," + j;
                    Planta p = matrizPlantas[i][j];
                    if (p != null && p.getSalud() > 0 && !turnosPlagaRestantes.containsKey(clave)) {
                        candidatas.add(new int[]{i, j});
                    }
                }
            }
            if (!candidatas.isEmpty()) {
                int[] elegida = candidatas.get((int) (Math.random() * candidatas.size()));
                int f = elegida[0];
                int c = elegida[1];
                String clave = f + "," + c;
                Planta p = matrizPlantas[f][c];
                p.salud = Math.max(0, p.salud - 15);
                if (p.salud <= 0) {
                    areaConsola.append("☠️ " + p.getNombre() + " en [" + f + "][" + c + "] murió tras sufrir una plaga.\n");
                } else {
                    turnosPlagaRestantes.put(clave, 2);
                    areaConsola.append("🐛 ¡Nueva plaga en [" + f + "][" + c + "] (" + p.getNombre() + ")! Tienes 2 turnos para curarla (-15 Salud).\n");
                }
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
                        if (p.getSalud() > 0 && tieneAbonoOrganico && p.regadaEnEsteTurno) {
                            p.avanzarCrecimientoExtra();
                        }
                    }
                }
            }
        }

        actualizarPlagasAlPasarTurno();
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
                    + "," + mision4Completada + "," + mision5Completada + "," + mision6Completada
                    + "," + mision7Completada + "," + mision8Completada + "," + mision9Completada
                    + "," + mision10Completada);
            out.println("NIVEL," + nivelActual + "," + experiencia);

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

            turnosPlagaRestantes.clear();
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
                        if (st.length >= 14) {
                            mision6Completada = Boolean.parseBoolean(st[9]);
                            mision7Completada = Boolean.parseBoolean(st[10]);
                            mision8Completada = Boolean.parseBoolean(st[11]);
                            mision9Completada = Boolean.parseBoolean(st[12]);
                            mision10Completada = Boolean.parseBoolean(st[13]);
                        }
                    }
                    continue;
                }
                if (fila.startsWith("NIVEL,")) {
                    String[] nv = fila.split(",");
                    if (nv.length >= 3) {
                        nivelActual = Integer.parseInt(nv[1]);
                        experiencia = Integer.parseInt(nv[2]);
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
            case "Rábano": return new Rabano();
            case "Camote": return new Camote();
            case "Pimiento": return new Pimiento();
            case "Calabaza": return new Calabaza();
            case "Melón": return new Melon();
            case "Carambola": return new Carambola();
            case "Pitahaya": return new Pitahaya();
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
                } else if (turnosPlagaRestantes.containsKey(clave)) {
                    int tRest = turnosPlagaRestantes.get(clave);
                    botonesMatriz[i][j].setText("🐛 Plaga (" + tRest + "t): " + p.getNombre() + " (" + p.getSalud() + "%)");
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
        lblEstado.setText("Nv." + nivelActual + " (" + experiencia + "/" + xpParaSiguienteNivel() + " XP) | Turno: " + turnoActual + " | Clima: " + climaActual + " | Jardín: " + tamanoActual + "x" + tamanoActual + " | 💧: " + aguaDisponible + " | 🪙: " + monedas + " | 🎒 Semillas: " + inventarioSemillas.size() + " | 📦 Cosechas: " + inventarioCosechas.size());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BotanicLab().setVisible(true));
    }
}
