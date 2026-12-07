abstract class Planta {
    protected String nombre;
    protected int salud;
    protected boolean regadaEnEsteTurno;
    protected boolean listaParaCosechar;
    protected int turnosCrecimiento;
    protected int turnosParaCosechar;
    protected int costoAguaRequerida;
    protected int costoDesbloqueo;
    protected int nivelRequerido;
    protected int precioSemilla;
    protected int precioVentaBase;

    public Planta(
            String nombre,
            int costoAguaRequerida,
            int costoDesbloqueo,
            int nivelRequerido,
            int turnosParaCosechar,
            int precioSemilla,
            int precioVentaBase
    ) {
        this.nombre = nombre;
        this.salud = 100;
        this.regadaEnEsteTurno = true;
        this.listaParaCosechar = false;
        this.turnosCrecimiento = 0;
        this.costoAguaRequerida = costoAguaRequerida;
        this.costoDesbloqueo = costoDesbloqueo;
        this.nivelRequerido = nivelRequerido;
        this.turnosParaCosechar = turnosParaCosechar;
        this.precioSemilla = precioSemilla;
        this.precioVentaBase = precioVentaBase;
    }

    public void regar() {
        this.regadaEnEsteTurno = true;
        this.salud = Math.min(100, this.salud + 10);
    }

    public int calcularPrecioVenta(String calidad, double multiplicadorMercado) {
        int total = precioVentaBase;
        if ("Óptima".equals(calidad)) {
            total += 10;
        }
        return (int) Math.round(total * multiplicadorMercado);
    }

    public void avanzarCrecimientoExtra() {
        if (salud > 0 && regadaEnEsteTurno) {
            turnosCrecimiento++;
            if (turnosCrecimiento >= turnosParaCosechar) {
                listaParaCosechar = true;
            }
        }
    }

    public abstract String procesarTurno();

    public String getNombre() { return nombre; }
    public int getSalud() { return salud; }
    public boolean isListaParaCosechar() { return listaParaCosechar; }
    public boolean isRegadaEnEsteTurno() { return regadaEnEsteTurno; }
    public int getTurnosCrecimiento() { return turnosCrecimiento; }
    public int getTurnosParaCosechar() { return turnosParaCosechar; }
    public int getCostoDesbloqueo() { return costoDesbloqueo; }
    public int getNivelRequerido() { return nivelRequerido; }
    public int getPrecioSemilla() { return precioSemilla; }
    public int getPrecioVentaBase() { return precioVentaBase; }
}

class Papa extends Planta {
    public Papa() { super("Papa", 10, 0, 1, 4, 8, 18); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 20;
            reporte.append("⚠️ Papa sin riego: no crece y pierde salud (-20 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Papa regada y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Maiz extends Planta {
    public Maiz() { super("Maíz", 10, 0, 1, 4, 10, 24); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 25;
            reporte.append("⚠️ Maíz sin riego: no crece y pierde vigor (-25 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Maíz regado y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Rabano extends Planta {
    public Rabano() { super("Rábano", 10, 20, 2, 4, 11, 28); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 22;
            reporte.append("⚠️ Rábano sin riego: no crece y se reseca (-22 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Rábano regado y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Tomate extends Planta {
    public Tomate() { super("Tomate", 15, 25, 2, 5, 14, 38); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 28;
            reporte.append("⚠️ Tomate sin riego: no crece y sufre estrés (-28 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Tomate regado y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Zanahoria extends Planta {
    public Zanahoria() { super("Zanahoria", 12, 35, 3, 5, 15, 42); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 25;
            reporte.append("⚠️ Zanahoria sin riego: no crece y se debilita (-25 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Zanahoria regada y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Camote extends Planta {
    public Camote() { super("Camote", 14, 45, 4, 6, 17, 48); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 25;
            reporte.append("⚠️ Camote sin riego: no crece y pierde vigor (-25 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Camote regado y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Pimiento extends Planta {
    public Pimiento() { super("Pimiento", 16, 60, 5, 6, 20, 56); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 30;
            reporte.append("⚠️ Pimiento sin riego: no crece y se marchita (-30 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Pimiento regado y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Orquidea extends Planta {
    public Orquidea() { super("Orquídea", 20, 68, 6, 7, 22, 64); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 35;
            reporte.append("⚠️ Orquídea sin riego: no crece y se deshidrata (-35 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Orquídea regada y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Calabaza extends Planta {
    public Calabaza() { super("Calabaza", 18, 75, 6, 7, 24, 68); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 30;
            reporte.append("⚠️ Calabaza sin riego: no crece y pierde salud (-30 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Calabaza regada y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Melon extends Planta {
    public Melon() { super("Melón", 18, 90, 7, 7, 28, 78); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 32;
            reporte.append("⚠️ Melón sin riego: no crece y sufre estrés (-32 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Melón regado y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Carambola extends Planta {
    public Carambola() { super("Carambola", 20, 110, 7, 8, 32, 92); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 35;
            reporte.append("⚠️ Carambola sin riego: no crece y pierde follaje (-35 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Carambola regada y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}

class Pitahaya extends Planta {
    public Pitahaya() { super("Pitahaya", 22, 140, 8, 8, 40, 115); }

    @Override
    public String procesarTurno() {
        StringBuilder reporte = new StringBuilder();
        if (!regadaEnEsteTurno) {
            salud -= 35;
            reporte.append("⚠️ Pitahaya sin riego: no crece y se debilita (-35 Salud).\n");
        } else {
            turnosCrecimiento++;
            reporte.append("💧 Pitahaya regada y en crecimiento (" + turnosCrecimiento + "/" + turnosParaCosechar + ").\n");
        }
        regadaEnEsteTurno = false;
        if (salud > 0 && turnosCrecimiento >= turnosParaCosechar) listaParaCosechar = true;
        return reporte.toString();
    }
}
