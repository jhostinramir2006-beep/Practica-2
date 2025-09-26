package practica.pkg2;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Practica2 {
    // ==================== CLASES INTERNAS ====================
    static class Personaje {
        int id;
        String nombre, arma;
        int hp, ataque, velocidad, agilidad, defensa;
        public Personaje(int id, String nombre, String arma, int hp, int ataque, int velocidad, int agilidad, int defensa) {
            this.id = id; this.nombre = nombre; this.arma = arma; this.hp = hp; this.ataque = ataque;
            this.velocidad = velocidad; this.agilidad = agilidad; this.defensa = defensa;
        }
        public String toString() {
            return String.format("ID:%d Nombre:%s Arma:%s HP:%d Atk:%d Def:%d Agi:%d Vel:%d",
                    id, nombre, arma, hp, ataque, defensa, agilidad, velocidad);
        }
    }

    static class HistorialBatalla {
        int numero;
        String fecha, participanteA, participanteB, ganador;
        String[] bitacora;
        int bitacoraLen;
        public HistorialBatalla(int numero, String fecha, String A, String B, String ganador, String[] bitacora, int bitacoraLen) {
            this.numero = numero; this.fecha = fecha; this.participanteA = A; this.participanteB = B;
            this.ganador = ganador; this.bitacora = bitacora; this.bitacoraLen = bitacoraLen;
        }
        public String resumen() {
            return String.format("Batalla %d - %s - %s vs %s - Ganador: %s", numero, fecha, participanteA, participanteB, ganador);
        }
    }

    // ==================== VARIABLES DE SISTEMA ====================
    static Scanner sc = new Scanner(System.in);
    static final int MAX_PERSONAJES = 50;
    static final int MAX_HISTORIAL = 50;
    static final int MAX_BITACORA = 100;
    static Personaje[] personajes = new Personaje[MAX_PERSONAJES];
    static int numPersonajes = 0;
    static HistorialBatalla[] historial = new HistorialBatalla[MAX_HISTORIAL];
    static int numHistorial = 0;
    static int siguienteId = 1, siguienteBatalla = 1;

    // ==================== MÉTODO MAIN Y MENÚ ====================
    public static void main(String[] args) {
        while (true) {
            System.out.println("\n==== Sistema de Gestión de Personajes ====");
            System.out.println("1. Agregar personaje");
            System.out.println("2. Modificar personaje");
            System.out.println("3. Eliminar personaje");
            System.out.println("4. Visualizar personajes");
            System.out.println("5. Simular batalla");
            System.out.println("6. Ver historial de batallas");
            System.out.println("7. Buscar personaje por nombre");
            System.out.println("8. Guardar estado en .txt");
            System.out.println("9. Cargar estado desde .txt");
            System.out.println("10. Ver datos del estudiante");
            System.out.println("11. Salir");
            System.out.print("Opción: ");
            int op = leerInt();
            switch (op) {
                case 1: agregarPersonaje(); break;
                case 2: modificarPersonaje(); break;
                case 3: eliminarPersonaje(); break;
                case 4: visualizarPersonajes(); break;
                case 5: simularBatalla(); break;
                case 6: verHistorial(); break;
                case 7: buscarPorNombre(); break;
                case 8: guardarEstado(); break;
                case 9: cargarEstado(); break;
                case 10: datosEstudiante(); break;
                case 11: System.out.println("Saliendo......"); return;
                default: System.out.println("Opción inválida");
            }
        }
    }

    // ========== GESTIÓN DE PERSONAJES ==========

    static void agregarPersonaje() {
        if (numPersonajes >= MAX_PERSONAJES) {
            System.out.println("Límite de personajes alcanzado.");
            return;
        }
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        if (existeNombre(nombre)) { System.out.println("Ya existe ese nombre."); return; }
        System.out.print("Arma: ");
        String arma = sc.nextLine().trim();
        int hp = leerIntRango("HP (100-500): ", 100, 500);
        int ataque = leerIntRango("Ataque (10-100): ", 10, 100);
        int velocidad = leerIntRango("Velocidad (1-10): ", 1, 10);
        int agilidad = leerIntRango("Agilidad (1-10): ", 1, 10);
        int defensa = leerIntRango("Defensa (1-50): ", 1, 50);
        personajes[numPersonajes++] = new Personaje(siguienteId++, nombre, arma, hp, ataque, velocidad, agilidad, defensa);
        System.out.println("Personaje agregado correctamente.");
    }

    static void modificarPersonaje() {
        int idx = seleccionarPersonaje();
        if (idx == -1) return;
        Personaje p = personajes[idx];
        System.out.println("Actual: " + p);
        System.out.print("Nuevo arma: "); String arma = sc.nextLine().trim();
        int hp = leerIntRango("Nuevo HP (100-500): ", 100, 500);
        int ataque = leerIntRango("Nuevo Ataque (10-100): ", 10, 100);
        int velocidad = leerIntRango("Nueva Velocidad (1-10): ", 1, 10);
        int agilidad = leerIntRango("Nueva Agilidad (1-10): ", 1, 10);
        int defensa = leerIntRango("Nueva Defensa (1-50): ", 1, 50);
        p.arma = arma; p.hp = hp; p.ataque = ataque; p.velocidad = velocidad; p.agilidad = agilidad; p.defensa = defensa;
        System.out.println("Personaje modificado.");
    }

    static void eliminarPersonaje() {
        int idx = seleccionarPersonaje();
        if (idx == -1) return;
        System.out.print("¿Eliminar personaje " + personajes[idx].nombre + "? (S/N): ");
        if (sc.nextLine().trim().equalsIgnoreCase("S")) {
            for (int i = idx; i < numPersonajes - 1; i++) personajes[i] = personajes[i + 1];
            personajes[numPersonajes - 1] = null;
            numPersonajes--;
            System.out.println("Personaje eliminado.");
        }
    }

    static void visualizarPersonajes() {
        System.out.println("Personajes registrados:");
        for (int i = 0; i < numPersonajes; i++) System.out.println(personajes[i]);
    }

    static int seleccionarPersonaje() {
        System.out.print("Buscar por (1) ID o (2) Nombre: ");
        int op = leerInt();
        if (op == 1) {
            System.out.print("ID: "); int id = leerInt();
            for (int i = 0; i < numPersonajes; i++) if (personajes[i].id == id) return i;
        } else if (op == 2) {
            System.out.print("Nombre: "); String nombre = sc.nextLine().trim();
            for (int i = 0; i < numPersonajes; i++) if (personajes[i].nombre.equalsIgnoreCase(nombre)) return i;
        }
        System.out.println("No encontrado.");
        return -1;
    }

    static boolean existeNombre(String nombre) {
        for (int i = 0; i < numPersonajes; i++) if (personajes[i].nombre.equalsIgnoreCase(nombre)) return true;
        return false;
    }

    // ========== SIMULACIÓN DE BATALLAS ==========

    static void simularBatalla() {
    System.out.println("Simulación automática de batalla:");
    if (numPersonajes < 2) { System.out.println("Necesitas al menos 2 personajes."); return; }
    System.out.print("ID participante A: "); int idA = leerInt();
    System.out.print("ID participante B: "); int idB = leerInt();
    if (idA == idB) { System.out.println("Deben ser distintos."); return; }
    Personaje a = null, b = null;
    for (int i = 0; i < numPersonajes; i++) { 
        if (personajes[i].id == idA) a = personajes[i]; 
        if (personajes[i].id == idB) b = personajes[i]; 
    }
    if (a == null || b == null) { System.out.println("ID no encontrado."); return; }
    if (a.hp <= 0 || b.hp <= 0) { System.out.println("Ambos deben estar vivos."); return; }

    String[] bitacora = new String[MAX_BITACORA];
    final int[] pos = {0};
    System.out.println("Inicia batalla: " + a.nombre + " vs " + b.nombre);
    String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
    // COPIAS LOCALES para manipular HP/agilidad/velocidad en hilos
    final int[] hpA = {a.hp}, hpB = {b.hp};
    final int a_agilidad = a.agilidad, b_agilidad = b.agilidad;
    final int a_ataque = a.ataque, b_ataque = b.ataque;
    final int a_defensa = a.defensa, b_defensa = b.defensa;
    final int a_velocidad = a.velocidad, b_velocidad = b.velocidad;
    final String a_nombre = a.nombre, b_nombre = b.nombre;

    Thread hiloA = new Thread(() -> {
        while (hpA[0] > 0 && hpB[0] > 0) {
            int dado = (int)(Math.random() * 10) + 1;
            if (dado <= b_agilidad) {
                synchronized (pos) {
                    if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = a_nombre + " ataca a " + b_nombre + " - Falló (esquiva)";
                }
            } else {
                int dano = Math.max(0, a_ataque - b_defensa / 2);
                hpB[0] = Math.max(0, hpB[0] - dano);
                synchronized (pos) {
                    if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = a_nombre + " ataca a " + b_nombre + " - Daño:" + dano + " HP->" + hpB[0];
                }
            }
            try { Thread.sleep(Math.max(1, 1000 / a_velocidad)); } catch (Exception e) { break; }
        }
        if (hpB[0] == 0) {
            synchronized (pos) {
                if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = b_nombre + " ha sido derrotado.";
            }
        }
    });

    Thread hiloB = new Thread(() -> {
        while (hpA[0] > 0 && hpB[0] > 0) {
            int dado = (int)(Math.random() * 10) + 1;
            if (dado <= a_agilidad) {
                synchronized (pos) {
                    if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = b_nombre + " ataca a " + a_nombre + " - Falló (esquiva)";
                }
            } else {
                int dano = Math.max(0, b_ataque - a_defensa / 2);
                hpA[0] = Math.max(0, hpA[0] - dano);
                synchronized (pos) {
                    if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = b_nombre + " ataca a " + a_nombre + " - Daño:" + dano + " HP->" + hpA[0];
                }
            }
            try { Thread.sleep(Math.max(1, 1000 / b_velocidad)); } catch (Exception e) { break; }
        }
        if (hpA[0] == 0) {
            synchronized (pos) {
                if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = a_nombre + " ha sido derrotado.";
            }
        }
    });

    hiloA.start(); hiloB.start();
    // Espera a que alguno muera
    while (hpA[0] > 0 && hpB[0] > 0) {
        try { Thread.sleep(50); } catch (Exception e) {}
    }
    hiloA.interrupt(); hiloB.interrupt();

    String ganador = hpA[0] > 0 ? a_nombre : b_nombre;
    synchronized (pos) {
        if (pos[0] < MAX_BITACORA) bitacora[pos[0]++] = "Ganador: " + ganador;
    }
    System.out.println("Ganador: " + ganador);

    // Actualiza HP real
    a.hp = hpA[0]; b.hp = hpB[0];

    int bitacoraLen = pos[0];

    // Guarda en historial
    if (numHistorial < MAX_HISTORIAL)
        historial[numHistorial++] = new HistorialBatalla(siguienteBatalla++, fecha, a_nombre, b_nombre, ganador, bitacora, bitacoraLen);
}

    // ========== HISTORIAL Y BÚSQUEDA ==========

    static void verHistorial() {
        for (int i = 0; i < numHistorial; i++) {
            HistorialBatalla h = historial[i];
            System.out.println(h.resumen());
            for (int j = 0; j < h.bitacoraLen; j++) System.out.println("- " + h.bitacora[j]);
        }
    }

    static void buscarPorNombre() {
        System.out.print("Nombre a buscar: ");
        String nombre = sc.nextLine().trim();
        int idx = -1;
        for (int i = 0; i < numPersonajes; i++) if (personajes[i].nombre.equalsIgnoreCase(nombre)) idx = i;
        if (idx == -1) { System.out.println("No existe personaje con ese nombre."); return; }
        Personaje p = personajes[idx];
        System.out.println("Datos: " + p);
        int batallas = 0, ganadas = 0, perdidas = 0;
        for (int i = 0; i < numHistorial; i++) {
            HistorialBatalla h = historial[i];
            if (h.participanteA.equalsIgnoreCase(nombre) || h.participanteB.equalsIgnoreCase(nombre)) {
                batallas++;
                if (h.ganador.equalsIgnoreCase(nombre)) ganadas++; else perdidas++;
            }
        }
        System.out.println("Batallas: " + batallas + " Ganadas: " + ganadas + " Perdidas: " + perdidas);
    }

    // ========== GUARDAR/CARGAR .TXT ==========

    static void guardarEstado() {
        String nombreArchivo = "ArenaUsac-" + new SimpleDateFormat("dd_MM_yyyy_HH_mm_ss").format(new Date()) + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            pw.println("Personajes:");
            for (int i = 0; i < numPersonajes; i++) {
                Personaje p = personajes[i];
                pw.println(p.id + "|" + p.nombre + "|" + p.arma + "|" + p.hp + "|" + p.ataque + "|" + p.velocidad + "|" + p.agilidad + "|" + p.defensa);
            }
            pw.println("$");
            pw.println("Historial:");
            for (int i = 0; i < numHistorial; i++) {
                HistorialBatalla h = historial[i];
                pw.println(h.numero + "|" + h.fecha + "|" + h.participanteA + "|" + h.participanteB + "|" + h.ganador);
                for (int j = 0; j < h.bitacoraLen; j++) pw.println("- " + h.bitacora[j]);
            }
            System.out.println("Guardado exitoso: " + nombreArchivo);
        } catch (Exception e) { System.out.println("Error al guardar."); }
    }

    static void cargarEstado() {
        System.out.print("Nombre de archivo a cargar: ");
        String nombreArchivo = sc.nextLine().trim();
        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            numPersonajes = 0; numHistorial = 0;
            String linea;
            while ((linea = br.readLine()) != null && !linea.equals("$")) {
                if (linea.startsWith("Personajes:") || linea.isEmpty()) continue;
                String[] p = linea.split("\\|");
                if (p.length == 8) personajes[numPersonajes++] = new Personaje(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]), Integer.parseInt(p[7]));
                siguienteId = Math.max(siguienteId, Integer.parseInt(p[0]) + 1);
            }
            while ((linea = br.readLine()) != null) {
                if (linea.startsWith("Historial:") || linea.isEmpty()) continue;
                String[] h = linea.split("\\|");
                if (h.length >= 5) {
                    String[] bitacora = new String[MAX_BITACORA];
                    int bitacoraLen = 0;
                    while ((linea = br.readLine()) != null && linea.startsWith("- ")) bitacora[bitacoraLen++] = linea.substring(2);
                    historial[numHistorial++] = new HistorialBatalla(Integer.parseInt(h[0]), h[1], h[2], h[3], h[4], bitacora, bitacoraLen);
                    siguienteBatalla = Math.max(siguienteBatalla, Integer.parseInt(h[0]) + 1);
                }
            }
            System.out.println("Carga exitosa.");
        } catch (Exception e) { System.out.println("Error al cargar."); }
    }

    // ========== DATOS DEL ESTUDIANTE ==========

    static void datosEstudiante() {
        System.out.println("Nombre: Jhostin Javier Ramírez Enríquez");
        System.out.println("Carnet: 202404407");
        System.out.println("Clase: Laboratorio Introducción a la Programación y Computación 1");
        System.out.println("Sección: A");
        System.out.println("GitHub: jhostinramir2006-beep");
    }

    // ========== UTILS ==========

    static int leerInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); } catch (Exception e) { return -1; }
    }
    static int leerIntRango(String mensaje, int min, int max) {
        int v;
        do {
            System.out.print(mensaje);
            v = leerInt();
            if (v < min || v > max) System.out.println("Valor fuera de rango (" + min + "-" + max + ").");
        } while (v < min || v > max);
        return v;
    }
}