
package agentes;
import java.util.Random;
import javax.swing.*;


/**
 *
 * @author macario
 */
public class Agente extends Thread
{
    private final String nombre;
    private int i;
    private int j;
    private final ImageIcon icon;
    private final int[][] matrix;
    private final JLabel tablero[][];

    private JLabel casillaAnterior;
    Random aleatorio = new Random(System.currentTimeMillis());
    private static final int VACIO = 0;
    private static final int OBJETIVO = 1;
    private static final int OBSTACULO = 2;
    private static final int AFICION = 3 ;


    // Variables para almacenar las coordenadas de la Madre nodriza
    private int madreI = -1;
    private int madreJ = -1;

    public Agente(String nombre, ImageIcon icon, int[][] matrix, JLabel tablero[][])
    {
        this.nombre = nombre;
        this.icon = icon;
        this.matrix = matrix;
        this.tablero = tablero;


        this.i = aleatorio.nextInt(matrix.length);
        this.j = aleatorio.nextInt(matrix.length);
        tablero[i][j].setIcon(icon);
    }

    @Override
    public void run()
    {
        while (true) {
            casillaAnterior = tablero[i][j]; // Guardar la casilla actual
            sensores(); // Llamar a la función sensores para determinar el movimiento
            actualizarPosicion(); // Actualizar la posición del agente

            try {
                sleep(100 + aleatorio.nextInt(100)); // Pausa entre movimientos
            } catch (InterruptedException ex) {
                ex.printStackTrace(System.out);
            }
        }
    }

    private boolean tieneObjetivo = false; // Si el agente tiene un objetivo recolectado
    private int contadorObjetivos = 0; // Contador de objetivos recolectados

    public void sensores() {
        // Asegurarnos de que la nave nodriza mantenga su icono siempre

        boolean obstaculoArriba = (i > 0 && matrix[i-1][j] == 3); // Casilla arriba (Obstáculo)
        boolean obstaculoAbajo = (i < matrix.length - 1 && matrix[i+1][j] == 3); // Casilla abajo (Obstáculo)
        boolean obstaculoIzquierda = (j > 0 && matrix[i][j-1] == 3); // Casilla izquierda (Obstáculo)
        boolean obstaculoDerecha = (j < matrix[0].length - 1 && matrix[i][j+1] == 3); // Casilla derecha (Obstáculo)

        // Detectar si está completamente rodeado de obstáculos
        if (obstaculoArriba && obstaculoAbajo && obstaculoIzquierda && obstaculoDerecha) {
            System.out.println("El agente está rodeado de obstáculos y no puede moverse.");
            return; // No se mueve si está completamente rodeado
        }

        // Verificar si hay un objetivo cerca y moverse hacia él
        if (!tieneObjetivo) { // Solo buscar objetivo si no tiene uno
            if (i > 0 && matrix[i-1][j] == 2) { // Casilla arriba (Objetivo)
                System.out.println("Objetivo detectado arriba. Recolectando...");
                moverAgente(i-1, j); // Mover hacia arriba
                tieneObjetivo = true; // Ahora tiene un objetivo
                matrix[i][j] = 0; // Limpiar el objetivo recogido
                return;
            }
            if (i < matrix.length - 1 && matrix[i+1][j] == 2) { // Casilla abajo (Objetivo)
                System.out.println("Objetivo detectado abajo. Recolectando...");
                moverAgente(i+1, j); // Mover hacia abajo
                tieneObjetivo = true; // Ahora tiene un objetivo
                matrix[i][j] = 0; // Limpiar el objetivo recogido
                return;
            }
            if (j > 0 && matrix[i][j-1] == 2) { // Casilla izquierda (Objetivo)
                System.out.println("Objetivo detectado a la izquierda. Recolectando...");
                moverAgente(i, j-1); // Mover hacia la izquierda
                tieneObjetivo = true; // Ahora tiene un objetivo
                matrix[i][j] = 0; // Limpiar el objetivo recogido
                return;
            }
            if (j < matrix[0].length - 1 && matrix[i][j+1] == 2) { // Casilla derecha (Objetivo)
                System.out.println("Objetivo detectado a la derecha. Recolectando...");
                moverAgente(i, j+1); // Mover hacia la derecha
                tieneObjetivo = true; // Ahora tiene un objetivo
                matrix[i][j] = 0; // Limpiar el objetivo recogido
                return;
            }
        }

        // Verificar si hay una nave nodriza cerca
        if (tieneObjetivo) { // Solo ir a la nave nodriza si tiene un objetivo
            if (i > 0 && matrix[i-1][j] == 1) { // Casilla arriba (Nave Nodriza)
                System.out.println("Nave Nodriza detectada arriba. Entregando objetivo...");
                moverAgente(i-1, j, true); // Mover hacia la nave nodriza
                entregarObjetivo(); // Entregar el objetivo
                return;
            }
            if (i < matrix.length - 1 && matrix[i+1][j] == 1) { // Casilla abajo (Nave Nodriza)
                System.out.println("Nave Nodriza detectada abajo. Entregando objetivo...");
                moverAgente(i+1, j, true); // Mover hacia la nave nodriza
                entregarObjetivo(); // Entregar el objetivo
                return;
            }
            if (j > 0 && matrix[i][j-1] == 1) { // Casilla izquierda (Nave Nodriza)
                System.out.println("Nave Nodriza detectada a la izquierda. Entregando objetivo...");
                moverAgente(i, j-1, true); // Mover hacia la nave nodriza
                entregarObjetivo(); // Entregar el objetivo
                return;
            }
            if (j < matrix[0].length - 1 && matrix[i][j+1] == 1) { // Casilla derecha (Nave Nodriza)
                System.out.println("Nave Nodriza detectada a la derecha. Entregando objetivo...");
                moverAgente(i, j+1, true); // Mover hacia la nave nodriza
                entregarObjetivo(); // Entregar el objetivo
                return;
            }
        } else {
            // Evitar la nave nodriza si no tiene un objetivo, pero continuar moviéndose
            if ((i > 0 && matrix[i-1][j] == 1) || (i < matrix.length - 1 && matrix[i+1][j] == 1) ||
                    (j > 0 && matrix[i][j-1] == 1) || (j < matrix[0].length - 1 && matrix[i][j+1] == 1)) {
                System.out.println("Evitando nave nodriza...");
                // En lugar de detenerse, el agente intentará moverse en otra dirección
                moverAleatoriamente(obstaculoArriba, obstaculoAbajo, obstaculoIzquierda, obstaculoDerecha);
                return;
            }
        }

        // Si no hay nada adyacente relevante, moverse aleatoriamente evitando obstáculos
        moverAleatoriamente(obstaculoArriba, obstaculoAbajo, obstaculoIzquierda, obstaculoDerecha);
    }

    // Función para mover el agente
    public void moverAgente(int nuevoI, int nuevoJ) {
        moverAgente(nuevoI, nuevoJ, false);
    }

    // Función sobrecargada para mover el agente, con la opción de "preservarNave"
    public void moverAgente(int nuevoI, int nuevoJ, boolean preservarNave) {
        // Evitar eliminar el ícono de la nave nodriza si estamos en su posición
        if (matrix[nuevoI][nuevoJ] == 1 && !preservarNave) {
            return; // No moverse a la nave nodriza si no es para entregar un objetivo
        }

        // Si la nueva posición es válida, actualizar la posición del agente
        if (matrix[i][j] != 1) { // Mantener la nave nodriza intacta
            tablero[i][j].setIcon(null); // Quitar el ícono de la posición anterior del agente
        }

        // Actualizar la posición del agente
        i = nuevoI;
        j = nuevoJ;
        tablero[i][j].setIcon(icon); // Colocar el ícono del agente en la nueva posición
    }

    // Función para entregar el objetivo a la nave nodriza
    public void entregarObjetivo() {
        if (tieneObjetivo) {
            tieneObjetivo = false; // Ya no tiene un objetivo
            contadorObjetivos++; // Aumenta el contador de objetivos recolectados
            System.out.println("Objetivo entregado. Total de objetivos recolectados: " + contadorObjetivos);
        }
    }

    // Función para moverse aleatoriamente evitando obstáculos
    public void moverAleatoriamente(boolean obstaculoArriba, boolean obstaculoAbajo, boolean obstaculoIzquierda, boolean obstaculoDerecha) {
        Random random = new Random();
        boolean moved = false;

        // Intentar moverse aleatoriamente en una dirección válida
        while (!moved) {
            int direccion = random.nextInt(4); // 0: Arriba, 1: Abajo, 2: Izquierda, 3: Derecha

            switch (direccion) {
                case 0: // Arriba
                    if (!obstaculoArriba && i > 0) {
                        moverAgente(i-1, j);
                        moved = true;
                    }
                    break;
                case 1: // Abajo
                    if (!obstaculoAbajo && i < matrix.length - 1) {
                        moverAgente(i+1, j);
                        moved = true;
                    }
                    break;
                case 2: // Izquierda
                    if (!obstaculoIzquierda && j > 0) {
                        moverAgente(i, j-1);
                        moved = true;
                    }
                    break;
                case 3: // Derecha
                    if (!obstaculoDerecha && j < matrix[0].length - 1) {
                        moverAgente(i, j+1);
                        moved = true;
                    }
                    break;
            }
        }
    }





    // Metodo para actualizar la posición del agente en el tablero visual
    public synchronized void actualizarPosicion() {
        casillaAnterior.setIcon(null); // Eliminar el icono de la casilla anterior
        tablero[i][j].setIcon(icon); // Colocar el icono en la nueva casilla
        System.out.println(nombre + " in -> Row: " + i + " Col: " + j);
    }
}

