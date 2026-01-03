
package practica3;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 *
 * @author macario
 */
public class Escenario extends JFrame {

    private JLabel[][] tablero;
    private int[][] matrix;
    private final int dim = 15;
    private EstadoCelda[][] estadoCelda;

    private ImageIcon robot1;
    private ImageIcon robot2;
    private ImageIcon obstacleIcon;
    private ImageIcon sampleIcon;
    private ImageIcon sampleIcon3;
    private ImageIcon sampleIcon2;
    private ImageIcon sampleIcon1;
    private ImageIcon actualIcon;
    private ImageIcon motherIcon;
    private ImageIcon migajaIcon1;
    private ImageIcon migajaIcon2;

    private Agente knight;
    private Agente hornet;

    private final BackGroundPanel fondo = new BackGroundPanel(new ImageIcon("imagenes/fondo.png"));

    private final JMenu settings = new JMenu("Settigs");
    private final JRadioButtonMenuItem obstacle = new JRadioButtonMenuItem("Obstacle");
    private final JRadioButtonMenuItem sample = new JRadioButtonMenuItem("Sample");
    private final JRadioButtonMenuItem motherShip = new JRadioButtonMenuItem("MotherShip");

    public Escenario() {
        this.setContentPane(fondo);
        this.setTitle("Agentes");
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.setBounds(50, 50, dim * 50 + 35, dim * 50 + 85);
        initComponents();

        /*
        // Clip de audio
        try {
            AudioInputStream inputStream = AudioSystem.getAudioInputStream(new File("audio/GreenHillZone.wav"));
            Clip clip = AudioSystem.getClip();
            clip.open(inputStream);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception ex) {
            ex.printStackTrace(System.out);
        }
        */
    }

    public enum EstadoCelda{
        VACIO,
        MUESTRA4,
        MUESTRA3,
        MUESTRA2,
        MUESTRA1,
        OBSTACULO,
        MADRE_NODRIZA,
        MIGAJA1,
        MIGAJA2,
    }


    private void initComponents() {
        ButtonGroup settingsOptions = new ButtonGroup();
        settingsOptions.add(sample);
        settingsOptions.add(obstacle);
        settingsOptions.add(motherShip);

        JMenuBar barraMenus = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem run = new JMenuItem("Run");

        JMenuItem exit = new JMenuItem("Exit");

        this.setJMenuBar(barraMenus);
        barraMenus.add(file);
        barraMenus.add(settings);
        file.add(run);
        file.add(exit);
        settings.add(motherShip);
        settings.add(obstacle);
        settings.add(sample);

        robot1 = new ImageIcon("imagenes/Cruz_Azul.png");
        robot1 = new ImageIcon(robot1.getImage().getScaledInstance(70, 70, java.awt.Image.SCALE_SMOOTH));

        robot2 = new ImageIcon("imagenes/Chivas.png");
        robot2 = new ImageIcon(robot2.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        obstacleIcon = new ImageIcon("imagenes/tarjeta-roja.png");
        obstacleIcon = new ImageIcon(obstacleIcon.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        sampleIcon = new ImageIcon("imagenes/Liga_MX4.png");
        sampleIcon = new ImageIcon(sampleIcon.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        sampleIcon3 = new ImageIcon("imagenes/Liga_MX3.png");
        sampleIcon3 = new ImageIcon(sampleIcon3.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        sampleIcon2 = new ImageIcon("imagenes/Liga_MX2.png");
        sampleIcon2 = new ImageIcon(sampleIcon2.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        sampleIcon1 = new ImageIcon("imagenes/Liga_MX.png");
        sampleIcon1 = new ImageIcon(sampleIcon1.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        motherIcon = new ImageIcon("imagenes/Aficion.png");
        motherIcon = new ImageIcon(motherIcon.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        migajaIcon1 = new ImageIcon("imagenes/balon.png");
        migajaIcon1 = new ImageIcon(migajaIcon1.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        migajaIcon2 = new ImageIcon("imagenes/balon2.png");
        migajaIcon2 = new ImageIcon(migajaIcon2.getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));

        this.setLayout(null);
        formaPlano();

        exit.addActionListener(evt -> gestionaSalir(evt));
        run.addActionListener(evt -> gestionaRun(evt));
        obstacle.addItemListener(evt -> gestionaObstacle(evt));
        sample.addItemListener(evt -> gestionaSample(evt));
        motherShip.addItemListener(evt -> gestionaMotherShip(evt));


        class MyWindowAdapter extends WindowAdapter {
            @Override
            public void windowClosing(WindowEvent eventObject) {
                goodBye();
            }
        }
        addWindowListener(new MyWindowAdapter());

        // Crea 2 agentes
        knight = new Agente("sonic", robot1, matrix, tablero, this);
        hornet = new Agente("tails", robot2, matrix, tablero, this);

    }

    private void gestionaSalir(ActionEvent eventObject) {
        goodBye();
    }

    private void goodBye() {
        int respuesta = JOptionPane.showConfirmDialog(rootPane, "Desea salir?", "Aviso", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) System.exit(0);
    }

    private void formaPlano() {
        tablero = new JLabel[dim][dim];
        matrix = new int[dim][dim];
        estadoCelda = new EstadoCelda[dim][dim];

        for (int i = 0; i < dim; i++) {
            for (int j = 0; j < dim; j++) {
                estadoCelda[i][j] = EstadoCelda.VACIO;
            }
        }
        int i, j;

        for (i = 0; i < dim; i++)
            for (j = 0; j < dim; j++) {
                matrix[i][j] = 0;
                tablero[i][j] = new JLabel();
                tablero[i][j].setBounds(j * 50 + 10, i * 50 + 10, 50, 50);
                tablero[i][j].setBorder(BorderFactory.createDashedBorder(Color.white));
                tablero[i][j].setOpaque(false);
                this.add(tablero[i][j]);

                tablero[i][j].addMouseListener(new MouseAdapter() // Este listener nos ayuda a agregar poner objetos en la rejilla
                {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        insertaObjeto(e);
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        insertaObjeto(e);
                    }

                });

            }
    }

    private void gestionaObstacle(ItemEvent eventObject) {
        JRadioButtonMenuItem opt = (JRadioButtonMenuItem) eventObject.getSource();
        if (opt.isSelected())
            actualIcon = obstacleIcon;
        else actualIcon = null;
    }

    private void gestionaSample(ItemEvent eventObject) {
        JRadioButtonMenuItem opt = (JRadioButtonMenuItem) eventObject.getSource();
        if (opt.isSelected())
            actualIcon = sampleIcon;
        else actualIcon = null;
    }

    private void gestionaMotherShip(ItemEvent eventObject) {
        JRadioButtonMenuItem opt = (JRadioButtonMenuItem) eventObject.getSource();
        if (opt.isSelected())
            actualIcon = motherIcon;
        else actualIcon = null;
    }

    private void gestionaRun(ActionEvent eventObject) {
        if (!knight.isAlive()) knight.start();
        if (!hornet.isAlive()) hornet.start();
        settings.setEnabled(false);
    }

    public void insertaObjeto(MouseEvent e) {
        JLabel casilla = (JLabel) e.getSource();
        int x = (casilla.getBounds().x - 10) / 50;
        int y = (casilla.getBounds().y - 10) / 50;

        if (actualIcon != null) {
            //Funcion para que slo haya una mothership
            if (actualIcon == motherIcon) {
                for (int i = 0; i < dim; i++) {
                    for (int j = 0; j < dim; j++) {
                        if (estadoCelda[i][j] == EstadoCelda.MADRE_NODRIZA) {
                            tablero[i][j].setIcon(null);
                            estadoCelda[i][j] = EstadoCelda.VACIO;
                            break;
                        }
                    }
                }
            }
            casilla.setIcon(actualIcon);

            if (actualIcon == obstacleIcon) {
                estadoCelda[y][x] = EstadoCelda.OBSTACULO;
            } else if (actualIcon == sampleIcon) {
                estadoCelda[y][x] = EstadoCelda.MUESTRA4;
            } else if (actualIcon == motherIcon) {
                estadoCelda[y][x] = EstadoCelda.MADRE_NODRIZA;
            }
        } else {
            casilla.setIcon(null);
            estadoCelda[x][y]=EstadoCelda.VACIO;
        }

        }

    public EstadoCelda obtenerEstadoCelda(int fila, int columna) {
        return estadoCelda[fila][columna];
    }

    public void actualizarEstadoCelda(int fila, int columna, EstadoCelda nuevoEstado) {
        if (fila >= 0 && fila < estadoCelda.length && columna >= 0 && columna < estadoCelda[0].length) {
            estadoCelda[fila][columna] = nuevoEstado;

            switch (nuevoEstado) {
                case MIGAJA1:
                    tablero[fila][columna].setIcon(obtenerIconoMigaja1()); // Asigna el ícono para 1 migaja
                    break;
                case MIGAJA2:
                    tablero[fila][columna].setIcon(obtenerIconoMigaja2()); // Asigna el ícono para 2 migajas
                    break;
                case VACIO:
                    tablero[fila][columna].setIcon(null); // Limpiar el ícono
                    break;
                // Agregar otros casos si es necesario
                default:
                    // Manejar otros estados si es necesario
                    break;
            }
        }
    }

    public ImageIcon obtenerIconoMadreNodriza() {
        return motherIcon; // Retorna el ícono de la madre nodriza
    }
    public ImageIcon obtenerSample4() {
        return sampleIcon; // Retorna el ícono de la madre nodriza
    }
    public ImageIcon obtenerSample3() {
        return sampleIcon3; // Retorna el ícono de la madre nodriza
    }
    public ImageIcon obtenerSample2() {
        return sampleIcon2; // Retorna el ícono de la madre nodriza
    }
    public ImageIcon obtenerSample1() {
        return sampleIcon1; // Retorna el ícono de la madre nodriza
    }
    public Icon obtenerIconoMigaja1() {
        return migajaIcon1;
    }
    public Icon obtenerIconoMigaja2() {
        return migajaIcon2;
    }

}