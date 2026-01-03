package practica3;


import javax.swing.*;
import java.util.Random;
import practica3.Escenario.EstadoCelda;
import java.util.*;

/**
 *
 * @author macario
 */
public class Agente extends Thread {
    private static final int MOVIMIENTO = 50;
    private Random random = new Random();

    private final String nombre;
    private int i;
    private int j;
    private final ImageIcon icon;
    private final int[][] matrix;
    private final JLabel tablero[][];
    private JLabel casillaAnterior;

    private Escenario escenario;
    private boolean tieneMuestra = false;
    private boolean modoAleatorio = false;  // flag para activar movimiento aleatorio si el agente está bloqueado
    private int intentosFallidos = 0;  // contador de intentos fallidos

    public Agente(String nombre, ImageIcon icon, int[][] matrix, JLabel tablero[][], Escenario escenario) {
        this.nombre = nombre;
        this.icon = icon;
        this.matrix = matrix;
        this.tablero = tablero;
        this.escenario = escenario;

        this.i = random.nextInt(matrix.length);
        this.j = random.nextInt(matrix.length);
        tablero[i][j].setIcon(icon);
    }

    @Override
    public void run() {
        while (true) {
            if (tieneMuestra) {
                moverConObjeto();
            } else {
                moverSinObjeto();
            }

            try {
                Thread.sleep(100 + random.nextInt(100)); // Espera entre 100 y 200 ms
            } catch (InterruptedException ex) {
                ex.printStackTrace(System.out);
            }
        }
    }

    private void moverSinObjeto() {
        String direccion = elegirDireccionAleatoria();
        EstadoCelda estadoActual = escenario.obtenerEstadoCelda(i, j);

        // Llama al método mover con la dirección aleatoria
        mover(direccion);

        // Verificar si hay un objeto en la nueva celda
        if (esMuestra4(i, j) || esMuestra3(i, j) || esMuestra2(i, j) || esMuestra1(i, j)) {
            recogerObjeto();
            tieneMuestra = true;
            modoAleatorio = false; // Cambiar a modo normal al recoger una muestra
        } else {
            // Verificar si hay migajas en la nueva celda
            EstadoCelda nuevoEstado = escenario.obtenerEstadoCelda(i, j);
            if (nuevoEstado == EstadoCelda.MIGAJA1 || nuevoEstado == EstadoCelda.MIGAJA2) {
                recogerMigaja(); // Recoge una migaja al pasar
                seguirRastroMigajas(); // Comienza a seguir el rastro de migajas
            }
        }
    }

        private void seguirRastroMigajas() {
            int maxIntentos = 20; // Límite de intentos para evitar bucles infinitos
            int intentos = 0;
            Set<String> celdasVisitadas = new HashSet<>(); // Para evitar revisitar las mismas celdas
            int[] posicionNave = encontrarNaveNodriza();

            while (intentos < maxIntentos) {
                String posicionActual = i + "," + j;
                if (celdasVisitadas.contains(posicionActual)) {
                    break; // Evita revisitar celdas
                }
                celdasVisitadas.add(posicionActual);

                // Verificar si hay una muestra en la celda actual o en celdas adyacentes
                if (hayMuestraEnCeldaOAdyacentes()) {
                    System.out.println("Muestra encontrada cerca de (" + i + ", " + j + "). Terminando seguimiento.");
                    return;
                }

                // Recoger migaja si la hay
                EstadoCelda estadoActual = escenario.obtenerEstadoCelda(i, j);
                if (estadoActual == EstadoCelda.MIGAJA1 || estadoActual == EstadoCelda.MIGAJA2) {
                    recogerMigaja();
                }

                // Buscar migajas en celdas adyacentes
                List<int[]> celdasConMigajas = buscarMigajasAdyacentes();

                if (!celdasConMigajas.isEmpty()) {
                    // Mover hacia la migaja que más aleja de la nave
                    int[] mejorMovimiento = elegirMejorMovimiento(celdasConMigajas, posicionNave);
                    moverHacia(mejorMovimiento[0], mejorMovimiento[1]);
                } else {
                    // Si no hay migajas adyacentes, terminar el seguimiento
                    System.out.println("No se encontraron más migajas. Terminando seguimiento.");
                    break;
                }

                intentos++;

                // Pequeña pausa para visualización
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ex) {
                    ex.printStackTrace(System.out);
                }
            }

            if (intentos >= maxIntentos) {
                System.out.println("Límite de intentos alcanzado. Terminando seguimiento.");
            }
        }

        /**
         * Elige el mejor movimiento basado en la distancia a la nave nodriza.
         * @param celdasConMigajas Lista de celdas con migajas adyacentes.
         * @param posicionNave Posición de la nave nodriza.
         * @return La celda que más aleja al agente de la nave nodriza.
         */
        private int[] elegirMejorMovimiento(List<int[]> celdasConMigajas, int[] posicionNave) {
            int[] mejorMovimiento = null;
            double maxDistancia = -1;

            for (int[] celda : celdasConMigajas) {
                double distanciaANave = calcularDistancia(celda, posicionNave);
                if (distanciaANave > maxDistancia) {
                    maxDistancia = distanciaANave;
                    mejorMovimiento = celda;
                }
            }

            return mejorMovimiento;
        }

        /**
         * Calcula la distancia euclidiana entre dos puntos.
         * @param punto1 Coordenadas del primer punto.
         * @param punto2 Coordenadas del segundo punto.
         * @return La distancia euclidiana entre los dos puntos.
         */
        private double calcularDistancia(int[] punto1, int[] punto2) {
            return Math.sqrt(Math.pow(punto1[0] - punto2[0], 2) + Math.pow(punto1[1] - punto2[1], 2));
        }

        /**
         * Verifica si hay una muestra en la celda actual o en las celdas adyacentes.
         * Si encuentra una muestra, la recoge.
         * @return true si se encontró y recogió una muestra, false en caso contrario.
         */
        private boolean hayMuestraEnCeldaOAdyacentes() {
            // Verificar celda actual
            if (hayMuestraEnCelda(i, j)) {
                recogerObjeto();
                tieneMuestra = true;
                modoAleatorio = false;
                return true;
            }

            // Verificar celdas adyacentes
            int[][] direcciones = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // Arriba, Abajo, Izquierda, Derecha
            for (int[] dir : direcciones) {
                int nuevaI = i + dir[0];
                int nuevaJ = j + dir[1];
                if (esCeldaValida(nuevaI, nuevaJ) && hayMuestraEnCelda(nuevaI, nuevaJ)) {
                    // Mover a la celda con la muestra y recogerla
                    moverHacia(nuevaI, nuevaJ);
                    recogerObjeto();
                    tieneMuestra = true;
                    modoAleatorio = false;
                    return true;
                }
            }
            return false;
        }

        /**
         * Verifica si hay una muestra en una celda específica.
         * @param fila Fila de la celda a verificar.
         * @param columna Columna de la celda a verificar.
         * @return true si hay una muestra en la celda, false en caso contrario.
         */
        private boolean hayMuestraEnCelda(int fila, int columna) {
            EstadoCelda estado = escenario.obtenerEstadoCelda(fila, columna);
            return estado == EstadoCelda.MUESTRA1 || estado == EstadoCelda.MUESTRA2 ||
                    estado == EstadoCelda.MUESTRA3 || estado == EstadoCelda.MUESTRA4;
        }

        /**
         * Busca migajas en las celdas adyacentes a la posición actual del agente.
         * @return Una lista de coordenadas de celdas con migajas.
         */
        private List<int[]> buscarMigajasAdyacentes() {
            List<int[]> celdasConMigajas = new ArrayList<>();
            int[][] direcciones = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // Arriba, Abajo, Izquierda, Derecha

            for (int[] dir : direcciones) {
                int nuevaI = i + dir[0];
                int nuevaJ = j + dir[1];
                if (esCeldaValida(nuevaI, nuevaJ)) {
                    EstadoCelda estado = escenario.obtenerEstadoCelda(nuevaI, nuevaJ);
                    if (estado == EstadoCelda.MIGAJA1 || estado == EstadoCelda.MIGAJA2) {
                        celdasConMigajas.add(new int[]{nuevaI, nuevaJ});
                    }
                }
            }
            return celdasConMigajas;
        }

        /**
         * Verifica si una celda está dentro de los límites del escenario.
         * @param fila Fila de la celda a verificar.
         * @param columna Columna de la celda a verificar.
         * @return true si la celda es válida, false en caso contrario.
         */
        private boolean esCeldaValida(int fila, int columna) {
            return fila >= 0 && fila < matrix.length && columna >= 0 && columna < matrix[0].length;
        }

        /**
         * Mueve el agente hacia una celda específica.
         * @param nuevaI Fila de la celda destino.
         * @param nuevaJ Columna de la celda destino.
         */
        private void moverHacia(int nuevaI, int nuevaJ) {
            if (nuevaI < i) mover("NORTE");
            else if (nuevaI > i) mover("SUR");
            else if (nuevaJ < j) mover("OESTE");
            else if (nuevaJ > j) mover("ESTE");
        }

    private void moverConObjeto() {
        if (modoAleatorio) {
            mover(elegirDireccionAleatoria());
            dejarMigajas(); // Dejar migajas al moverse aleatoriamente

            // Verificar si se ha encontrado una migaja
            EstadoCelda estadoActual = escenario.obtenerEstadoCelda(i, j);
            if (estadoActual == EstadoCelda.MIGAJA1 || estadoActual == EstadoCelda.MIGAJA2) {
                seguirRastroMigajas(); // Sigue el rastro de migajas al encontrarlas
                recogerMigaja(); // Lógica para recoger la migaja si es necesario
            }

            // Si se han realizado más de 2 intentos fallidos, regresar a la lógica normal
            if (intentosFallidos > 2) {
                modoAleatorio = false;
                intentosFallidos = 0;
            }
        } else {
            // Encuentra la posición de la nave nodriza
            int[] naveNodriza = encontrarNaveNodriza();
            if (naveNodriza == null) return;

            int madreI = naveNodriza[0];
            int madreJ = naveNodriza[1];

            // Obtener el camino hacia la nave nodriza usando A*
            List<int[]> camino = buscarCaminoAStar(i, j, madreI, madreJ);
            if (camino == null || camino.isEmpty()) return;

            // Obtener la siguiente celda en el camino
            int[] siguienteMovimiento = camino.get(1);
            int nuevaI = siguienteMovimiento[0];
            int nuevaJ = siguienteMovimiento[1];

            // Mover el agente a la siguiente celda en el camino
            if (nuevaI < i) mover("NORTE");
            else if (nuevaI > i) mover("SUR");
            else if (nuevaJ < j) mover("OESTE");
            else if (nuevaJ > j) mover("ESTE");

            dejarMigajas(); // Dejar migajas al moverse hacia la nave

            // Si hemos llegado a la madre nodriza, entregar el objeto
            if (i == madreI && j == madreJ) {
                entregarObjeto();
                tieneMuestra = false;
                modoAleatorio = true; // Cambiar a movimiento aleatorio
            }
        }

        actualizarPosicion();
    }

    private void dejarMigajas() {
        if (tieneMuestra) {
            EstadoCelda estadoActual = escenario.obtenerEstadoCelda(i, j);

            // Dejar dos migajas en la celda actual
            if (estadoActual == EstadoCelda.VACIO) {
                escenario.actualizarEstadoCelda(i, j, EstadoCelda.MIGAJA1);
                tablero[i][j].setIcon(escenario.obtenerIconoMigaja1());
                System.out.println("Dejando 1ª migaja en la posición (" + i + ", " + j + ")");
                escenario.actualizarEstadoCelda(i, j, EstadoCelda.MIGAJA2);
                tablero[i][j].setIcon(escenario.obtenerIconoMigaja2());
                System.out.println("Dejando 2ª migaja en la posición (" + i + ", " + j + ")");
            }else if (estadoActual == EstadoCelda.MIGAJA1) {
                escenario.actualizarEstadoCelda(i, j, EstadoCelda.MIGAJA2);
                tablero[i][j].setIcon(escenario.obtenerIconoMigaja2());
                System.out.println("Dejando 2ª migaja en la posición (" + i + ", " + j + ")");
            }else if (estadoActual == EstadoCelda.MIGAJA2) {
                System.out.println("Ya hay 2 migajas en la posición (" + i + ", " + j + ")");
            }
        }
    }

    // Nueva función para recoger una migaja
    private void recogerMigaja() {
        EstadoCelda estadoActual = escenario.obtenerEstadoCelda(i, j);
        if (estadoActual != EstadoCelda.VACIO) {
            switch (estadoActual) {
                case MIGAJA2:
                    escenario.actualizarEstadoCelda(i, j, EstadoCelda.MIGAJA1);
                    tablero[i][j].setIcon(escenario.obtenerIconoMigaja1());
                    System.out.println("Recogiendo una migaja, ahora queda 1 en la posición (" + i + ", " + j + ")");
                    break;
                case MIGAJA1:
                    escenario.actualizarEstadoCelda(i, j, EstadoCelda.VACIO);
                    tablero[i][j].setIcon(null); // No mostrar imagen al no quedar migajas
                    System.out.println("Recogiendo la última migaja, ahora no quedan migajas en la posición (" + i + ", " + j + ")");
                    break;
                default:
                    break;
            }
        }
    }

    // Agrega la búsqueda A* para encontrar el camino a la nave nodriz
    private List<int[]> buscarCaminoAStar(int startI, int startJ, int goalI, int goalJ) {
        // Nodo de la búsqueda A*
        class Nodo implements Comparable<Nodo> { //nueva clase nodo con su constructor y métodos
            int i, j;    // Coordenadas
            int g, h;    // Costo g y heurística h (distsncia Manhattan)
            Nodo padre;  // Nodo padre para reconstruir el camino

            public Nodo(int i, int j, int g, int h, Nodo padre) {
                this.i = i;
                this.j = j;
                this.g = g;
                this.h = h;
                this.padre = padre;
            }

            // Calcula f = g + h
            public int f() {
                return g + h;
            }

            @Override
            public int compareTo(Nodo otro) {  //para determinar el orden de los nodos en la fila de prioridad ()basandónos en el cosfo f
                return Integer.compare(this.f(), otro.f());  //compare regresa -1 si el nodo actual es menor al otro, y cero si son iguales
            }
        }

        // Definir movimientos posibles (NORTE, SUR, ESTE, OESTE)
        int[][] movimientos = { {-1, 0}, {1, 0}, {0, 1}, {0, -1} };

        PriorityQueue<Nodo> abiertos = new PriorityQueue<>();
        Set<String> cerrados = new HashSet<>();

        // Añadir nodo inicial a la lista de abiertos
        Nodo inicial = new Nodo(startI, startJ, 0, Math.abs(startI - goalI) + Math.abs(startJ - goalJ), null);
        //                       i        j     g       distancia Manhattan                            nodo padre
        abiertos.add(inicial);

        while (!abiertos.isEmpty()) {
            Nodo actual = abiertos.poll();

            // Si se alcanza el objetivo, reconstruir el camino
            if (actual.i == goalI && actual.j == goalJ) {
                List<int[]> camino = new ArrayList<>();
                while (actual != null) {
                    camino.add(0, new int[]{actual.i, actual.j});
                    actual = actual.padre;
                }
                return camino;
            }

            cerrados.add(actual.i + "," + actual.j);

            // Explorar vecinos
            for (int[] movimiento : movimientos) {
                int nuevoI = actual.i + movimiento[0];
                int nuevoJ = actual.j + movimiento[1];

                // Verificar si la nueva posición es válida y no es un obstáculo
                if (nuevoI >= 0 && nuevoI < matrix.length && nuevoJ >= 0 && nuevoJ < matrix[0].length && !esObstaculo(nuevoI, nuevoJ)) {
                    Nodo vecino = new Nodo(nuevoI, nuevoJ, actual.g + 1, Math.abs(nuevoI - goalI) + Math.abs(nuevoJ - goalJ), actual);

                    if (!cerrados.contains(nuevoI + "," + nuevoJ)) {
                        abiertos.add(vecino);
                    }
                }
            }
        }
        return null;  // No se encontró camino
    }

    private int[] encontrarNaveNodriza() {
        for (int x = 0; x < matrix.length; x++) {
            for (int y = 0; y < matrix[0].length; y++) {
                if (esMadreNodriza(x, y)) {
                    return new int[]{x, y};
                }
            }
        }
        return null;
    }

    private String elegirDireccionAleatoria() {
        String[] direcciones = {"NORTE", "SUR", "ESTE", "OESTE"};
        return direcciones[random.nextInt(direcciones.length)];
    }

    private void mover(String direccion) {
        boolean seMovio = false;  // Variable para verificar si el agente se movió
        String[] direcciones = {"NORTE", "SUR", "ESTE", "OESTE"};
        int intentos = 0;

        // Mientras no se haya movido y no se hayan agotado todos los intentos
        while (!seMovio && intentos < direcciones.length) {
            // Guarda las coordenadas actuales para poder verificarlas
            int nuevaI = i;
            int nuevaJ = j;

            // Calcula la nueva posición basada en la dirección
            switch (direccion) {
                case "NORTE":
                    if (i > 0) nuevaI--;
                    break;
                case "SUR":
                    if (i < matrix.length - 1) nuevaI++;
                    break;
                case "ESTE":
                    if (j < matrix[0].length - 1) nuevaJ++;
                    break;
                case "OESTE":
                    if (j > 0) nuevaJ--;
                    break;
            }

            // Verificar si la nueva posición tiene un obstáculo
            if (!esObstaculo(nuevaI, nuevaJ)) {
                // Si no hay obstáculo, actualizar la posición del agente
                casillaAnterior = tablero[i][j];  // Guarda la casilla actual
                i = nuevaI;
                j = nuevaJ;
                actualizarPosicion();  // Actualiza la posición en el tablero
                seMovio = true;  // El agente se ha movido
                intentosFallidos = 0;  // Reiniciar contador de intentos fallidos si logra moverse
            } else {
                intentosFallidos++;  // Incrementar contador si hay un obstáculo
                direccion = direcciones[random.nextInt(direcciones.length)];  // Cambiar a una nueva dirección aleatoria
            }
            intentos++;  // Incrementa el número de intentos
        }
    }

    private void actualizarPosicion() {
        // Actualiza la posición actual del agente
        tablero[i][j].setIcon(icon);

        if (casillaAnterior != null) {
            int filaAnterior = (casillaAnterior.getBounds().y - 10) / 50;
            int columnaAnterior = (casillaAnterior.getBounds().x - 10) / 50;

            EstadoCelda estadoAnterior = escenario.obtenerEstadoCelda(filaAnterior, columnaAnterior);

            switch (estadoAnterior) {
                case MADRE_NODRIZA:
                    casillaAnterior.setIcon(escenario.obtenerIconoMadreNodriza());
                    break;
                case MUESTRA4:
                    casillaAnterior.setIcon(escenario.obtenerSample4());
                    break;
                case MUESTRA3:
                    casillaAnterior.setIcon(escenario.obtenerSample3());
                    break;
                case MUESTRA2:
                    casillaAnterior.setIcon(escenario.obtenerSample2());
                    break;
                case MUESTRA1:
                    casillaAnterior.setIcon(escenario.obtenerSample1());
                    break;
                case MIGAJA1:
                    casillaAnterior.setIcon(escenario.obtenerIconoMigaja1());
                    break;
                case MIGAJA2:
                    casillaAnterior.setIcon(escenario.obtenerIconoMigaja2());
                    break;
                default:
                    casillaAnterior.setIcon(null);
                    break;
            }
        }
    }

    private void recogerObjeto() {
        if (esMuestra4(i, j)) {
            // Actualiza el estado en el escenario
            escenario.actualizarEstadoCelda(i, j, EstadoCelda.MUESTRA3);

            // Actualiza la interfaz gráfica
            tablero[i][j].setIcon(escenario.obtenerSample3());

            System.out.println("Objeto recolectado en la posición (" + i + ", " + j + ") quedan 3 objetos");
        }
        else if(esMuestra3(i, j)){
            // Actualiza el estado en el escenario
            escenario.actualizarEstadoCelda(i, j, EstadoCelda.MUESTRA2);

            // Actualiza la interfaz gráfica
            tablero[i][j].setIcon(escenario.obtenerSample2());

            System.out.println("Objeto recolectado en la posición (" + i + ", " + j + ") quedan 2 objetos");
        }
        else if(esMuestra2(i, j)){
            // Actualiza el estado en el escenario
            escenario.actualizarEstadoCelda(i, j, EstadoCelda.MUESTRA1);

            // Actualiza la interfaz gráfica
            tablero[i][j].setIcon(escenario.obtenerSample1());

            System.out.println("Objeto recolectado en la posición (" + i + ", " + j + ") queda 1 objeto");
        }
        else if(esMuestra1(i, j)){
            // Actualiza el estado en el escenario
            escenario.actualizarEstadoCelda(i, j, EstadoCelda.VACIO);  // Suponiendo que VACIO representa una celda sin objeto

            // Actualiza la matriz
            matrix[i][j] = 0;

            // Actualiza la interfaz gráfica
            tablero[i][j].setIcon(null);

            System.out.println("Objeto recolectado en la posición (" + i + ", " + j + ") quedan 0 objetos en esta celda");
        }

        // Llama a dejarMigajas después de recoger un objeto
        dejarMigajas();
    }

    private void entregarObjeto() {
        System.out.println("Objeto entregado en la posición (" + i + ", " + j + ")");
    }

    private boolean esObstaculo(int fila, int columna) {
        return escenario.obtenerEstadoCelda(fila, columna) == EstadoCelda.OBSTACULO;
    }

    private boolean esMuestra4(int fila, int columna) {
        return escenario.obtenerEstadoCelda(fila, columna) == EstadoCelda.MUESTRA4;
    }
    private boolean esMuestra3(int fila, int columna) {
        return escenario.obtenerEstadoCelda(fila, columna) == EstadoCelda.MUESTRA3;
    }
    private boolean esMuestra2(int fila, int columna) {
        return escenario.obtenerEstadoCelda(fila, columna) == EstadoCelda.MUESTRA2;
    }
    private boolean esMuestra1(int fila, int columna) {
        return escenario.obtenerEstadoCelda(fila, columna) == EstadoCelda.MUESTRA1;
    }

    private boolean esMadreNodriza(int fila, int columna) {
        return escenario.obtenerEstadoCelda(fila, columna) == EstadoCelda.MADRE_NODRIZA;
    }
}