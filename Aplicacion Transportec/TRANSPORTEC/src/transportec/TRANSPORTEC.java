/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package transportec;

/**
 *
 * @author franc
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import java.sql.*;


public class TRANSPORTEC {
    public static void main(String[] args) {
        
        DatabaseManager.initDatabase();
        // Iniciar con la ventana de login
        LoginFrame login = new LoginFrame();
        login.setVisible(true);
    }
}


class Usuario {
    private String nombre;
    private String contrasena;

    public Usuario(String nombre, String contrasena) {
        this.nombre = nombre;
        this.contrasena = contrasena;
    }

    public String getNombre() {
        return nombre;
    }

    public String getContrasena() {
        return contrasena;
    }

    // Verifica si las credenciales coinciden
    public boolean validar(String nombre, String contrasena) {
        return this.nombre.equals(nombre) && this.contrasena.equals(contrasena);
    }

    // Métodos para base de datos
    public void guardarEnBD() {
        try {
            // Usar DatabaseManager.registrarUsuario()
            DatabaseManager.registrarUsuario(this.nombre, this.contrasena);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al guardar usuario: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void eliminarDeBD(String nombreUsuario) {
        try {
            String sql = "DELETE FROM usuarios WHERE nombre = ?";
            DatabaseManager.ejecutarUpdate(sql, nombreUsuario);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al eliminar usuario: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static ArrayList<Usuario> cargarTodosDeBD() {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        try {
            // Usar DatabaseManager.ejecutarQuery()
            ResultSet resultados = DatabaseManager.ejecutarQuery(
                "SELECT nombre, contrasena FROM usuarios");
            
            while (resultados.next()) {
                usuarios.add(new Usuario(
                    resultados.getString("nombre"),
                    resultados.getString("contrasena")
                ));
            }
            resultados.getStatement().close();
            resultados.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al cargar usuarios: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
        return usuarios;
    }
}

// Lista global de usuarios
class DatosUsuarios {
    static ArrayList<Usuario> usuarios = new ArrayList<Usuario>();

    // Método para cargar usuarios desde BD
    public static void cargarUsuariosDesdeBD() {
        usuarios = Usuario.cargarTodosDeBD();
    }
}

// Clase para las unidades de transporte
class UnidadTransporte {
    String nombre;
    String placa;
    String serie;
    String imagenPath1;  // Primera imagen
    String imagenPath2;  // Segunda imagen
    ImageIcon imagen1;   // Primera imagen como ImageIcon
    ImageIcon imagen2;   // Segunda imagen como ImageIcon
    
    // Datos de mantenimiento
    String afinacionMayor;
    String afinacionMenor;
    String vidaLlantas;
    String vidaLuces;
    String verificacion;
    String seguro;
    
    // Lista de viajes
    ArrayList<Viaje> viajes;
    
    // Estado de alertas
    boolean tieneAlertas;
    ArrayList<String> alertas;
    
    public UnidadTransporte(String nombre, String placa, String serie, String imagenPath1, String imagenPath2) {
        this.nombre = nombre;
        this.placa = placa;
        this.serie = serie;
        this.imagenPath1 = imagenPath1;
        this.imagenPath2 = imagenPath2;
        
        // Cargar imágenes si existen (tamaño más grande: 180x120)
        this.imagen1 = cargarImagen(imagenPath1);
        this.imagen2 = cargarImagen(imagenPath2);
        
        // Inicializar datos vacíos
        afinacionMayor = "";
        afinacionMenor = "";
        vidaLlantas = "";
        vidaLuces = "";
        verificacion = "";
        seguro = "";
        
        viajes = new ArrayList<Viaje>();
        alertas = new ArrayList<String>();
        tieneAlertas = false;
    }
    
    // Constructor con una sola imagen (para compatibilidad)
    public UnidadTransporte(String nombre, String placa, String serie, String imagenPath) {
        this(nombre, placa, serie, imagenPath, "");
    }

    // Métodos para base de datos
    public void guardarEnBD() {
        try {
            // Usar DatabaseManager.insertarUnidad()
            DatabaseManager.insertarUnidad(this);
            
            // Guardar viajes usando los métodos del DatabaseManager
            for (Viaje viaje : this.viajes) {
                viaje.guardarEnBD(this.placa);
            }
            
            // Actualizar estadísticas
            DatabaseManager.actualizarEstadisticasUnidad(this.placa);
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al guardar unidad: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void actualizarEnBD() {
        try {
            // Usar DatabaseManager.actualizarUnidad()
            DatabaseManager.actualizarUnidad(this);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al actualizar unidad: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void eliminarDeBD(String placa) {
        try {
            // Primero eliminar viajes relacionados usando DatabaseManager
            Viaje.eliminarTodosDeUnidad(placa);
            
            // Luego eliminar la unidad usando DatabaseManager.eliminarUnidad()
            DatabaseManager.eliminarUnidad(placa);
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al eliminar unidad: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static ArrayList<UnidadTransporte> cargarTodasDeBD() {
        ArrayList<UnidadTransporte> unidades = new ArrayList<>();
        try {
            // Usar DatabaseManager.obtenerTodasUnidades()
            ResultSet resultados = DatabaseManager.obtenerTodasUnidades();
            
            while (resultados.next()) {
                UnidadTransporte unidad = new UnidadTransporte(
                    resultados.getString("nombre"),
                    resultados.getString("placa"),
                    resultados.getString("serie"),
                    resultados.getString("imagen_path1"),
                    resultados.getString("imagen_path2")
                );
                
                // Cargar datos de mantenimiento
                unidad.afinacionMayor = resultados.getString("afinacion_mayor");
                unidad.afinacionMenor = resultados.getString("afinacion_menor");
                unidad.vidaLlantas = resultados.getString("vida_llantas");
                unidad.vidaLuces = resultados.getString("vida_luces");
                unidad.verificacion = resultados.getString("verificacion");
                unidad.seguro = resultados.getString("seguro");
                
                // Cargar viajes usando DatabaseManager
                unidad.viajes = Viaje.cargarDeUnidad(unidad.placa);
                
                // Verificar alertas
                unidad.verificarAlertas();
                
                unidades.add(unidad);
            }
            resultados.getStatement().close();
            resultados.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error al cargar unidades: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
        return unidades;
    }
    
    ImageIcon cargarImagen(String imagenPath) {
        if (imagenPath != null && !imagenPath.isEmpty()) {
            try {
                File file = new File(imagenPath);
                if (file.exists()) {
                    BufferedImage img = ImageIO.read(file);
                    // Tamaño más grande: 180x120 (antes era 120x80)
                    
                    
                    Image scaled = img.getScaledInstance(320, 220, Image.SCALE_SMOOTH); //300, 200
                    return new ImageIcon(scaled);
                } else {
                    return crearImagenPorDefecto();
                }
            } catch (Exception e) {
                return crearImagenPorDefecto();
            }
        } else {
            return crearImagenPorDefecto();
        }
    } 
    
    
    
    ImageIcon crearImagenPorDefecto() {
        // Imagen más grande: 180x120
        BufferedImage img = new BufferedImage(330, 230, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        
        g.setColor(new Color(200, 220, 240));
        g.fillRect(0, 0, 180, 120);
        
        g.setColor(new Color(100, 100, 100));
        g.drawRect(0, 0, 179, 119);
        
        g.setColor(new Color(80, 80, 80));
        g.setFont(new Font("Arial", Font.PLAIN, 14)); // Fuente un poco más grande
        g.drawString("Sin imagen", 55, 60); // Centrado para el nuevo tamaño
        
        g.dispose();
        return new ImageIcon(img);
    } 
    
    
    
    
    // Verificar alertas de mantenimiento
    void verificarAlertas() {
        alertas.clear();
        tieneAlertas = false;
        
        // Fecha actual
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String fechaActual = sdf.format(new Date());
        
        // Verificar cada campo de mantenimiento
        if (!afinacionMayor.isEmpty()) {
            alertas.add("⚠️ Afinación mayor pendiente: " + afinacionMayor);
            tieneAlertas = true;
        }
        
        if (!afinacionMenor.isEmpty()) {
            alertas.add("⚠️ Afinación menor pendiente: " + afinacionMenor);
            tieneAlertas = true;
        }
        
        if (!vidaLlantas.isEmpty()) {
            alertas.add("⚠️ Vida de llantas baja: " + vidaLlantas);
            tieneAlertas = true;
        }
        
        if (!vidaLuces.isEmpty()) {
            alertas.add("⚠️ Vida de luces baja: " + vidaLuces);
            tieneAlertas = true;
        }
        
        if (!verificacion.isEmpty()) {
            // Intentar verificar si es una fecha
            if (verificacion.matches("\\d{2}/\\d{2}/\\d{4}")) {
                try {
                    Date fechaVerif = sdf.parse(verificacion);
                    Date fechaHoy = sdf.parse(fechaActual);
                    
                    // Si la fecha de verificación ya pasó o está cerca (15 días)
                    long diff = fechaVerif.getTime() - fechaHoy.getTime();
                    long dias = diff / (1000 * 60 * 60 * 24);
                    
                    if (dias < 0) {
                        alertas.add("❌ Verificación VENCIDA desde: " + verificacion);
                        tieneAlertas = true;
                    } else if (dias <= 15) {
                        alertas.add("⚠️ Verificación próxima a vencer: " + verificacion + " (" + dias + " días)");
                        tieneAlertas = true;
                    }
                } catch (Exception e) {
                    alertas.add("⚠️ Verificación: " + verificacion);
                    tieneAlertas = true;
                }
            } else {
                alertas.add("⚠️ Verificación: " + verificacion);
                tieneAlertas = true;
            }
        }
        
        if (!seguro.isEmpty()) {
            // Intentar verificar si es una fecha
            if (seguro.matches("\\d{2}/\\d{2}/\\d{4}")) {
                try {
                    Date fechaSeguro = sdf.parse(seguro);
                    Date fechaHoy = sdf.parse(fechaActual);
                    
                    // Si la fecha del seguro ya pasó o está cerca (30 días)
                    long diff = fechaSeguro.getTime() - fechaHoy.getTime();
                    long dias = diff / (1000 * 60 * 60 * 24);
                    
                    if (dias < 0) {
                        alertas.add("❌ Seguro VENCIDO desde: " + seguro);
                        tieneAlertas = true;
                    } else if (dias <= 30) {
                        alertas.add("⚠️ Seguro próximo a vencer: " + seguro + " (" + dias + " días)");
                        tieneAlertas = true;
                    }
                } catch (Exception e) {
                    alertas.add("⚠️ Seguro: " + seguro);
                    tieneAlertas = true;
                }
            } else {
                alertas.add("⚠️ Seguro: " + seguro);
                tieneAlertas = true;
            }
        }
        
        // Verificar viajes (si hay más de 10,000 km sin afinación mayor)
        double totalKm = 0;
        for (Viaje viaje : viajes) {
            totalKm += viaje.kilometros;
        }
        
        if (totalKm > 10000 && afinacionMayor.isEmpty()) {
            alertas.add("⚠️ Superados " + totalKm + " km sin afinación mayor");
            tieneAlertas = true;
        }
        
        if (totalKm > 5000 && afinacionMenor.isEmpty()) {
            alertas.add("⚠️ Superados " + totalKm + " km sin afinación menor");
            tieneAlertas = true;
        }
    }
    
    public String toString() {
        String icono = tieneAlertas ? "🔴 " : "🟢 ";
        return icono + nombre + " (" + placa + ")";
    }
}



class Viaje {

    private int id; // 👈 ID interno (NO visible)
    String ciudad;
    double kilometros;
    double gasolina;
    String fecha;

    // Constructor normal (crear viaje nuevo)
    public Viaje(String ciudad, double kilometros, double gasolina) {
        this.ciudad = ciudad;
        this.kilometros = kilometros;
        this.gasolina = gasolina;

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        this.fecha = sdf.format(new Date());
    }

    // Constructor para cargar desde BD (CON ID)
    public Viaje(int id, String ciudad, double kilometros, double gasolina, String fecha) {
        this.id = id;
        this.ciudad = ciudad;
        this.kilometros = kilometros;
        this.gasolina = gasolina;
        this.fecha = fecha;
    }

    // Getter del ID (uso interno)
    public int getId() {
        return id;
    }

    // ===================== BASE DE DATOS =====================

    public void guardarEnBD(String placaUnidad) {
        try {
            DatabaseManager.insertarViaje(
                placaUnidad,
                this.ciudad,
                this.kilometros,
                this.gasolina
            );

            DatabaseManager.actualizarEstadisticasUnidad(placaUnidad);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al guardar viaje: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🔴 ELIMINAR POR ID (YA NO POR FECHA)
    public static void eliminarDeBD(int idViaje, String placaUnidad) {
        try {
            DatabaseManager.eliminarViajePorId(idViaje);
            DatabaseManager.actualizarEstadisticasUnidad(placaUnidad);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al eliminar viaje: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void eliminarTodosDeUnidad(String placaUnidad) {
        try {
            ResultSet rs = DatabaseManager.obtenerViajesPorUnidad(placaUnidad);

            while (rs.next()) {
                int idViaje = rs.getInt("id_viaje");
                DatabaseManager.eliminarViajePorId(idViaje);
            }

            rs.getStatement().close();
            rs.close();

            DatabaseManager.actualizarEstadisticasUnidad(placaUnidad);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al eliminar viajes: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static ArrayList<Viaje> cargarDeUnidad(String placaUnidad) {
        ArrayList<Viaje> viajes = new ArrayList<>();

        try {
            ResultSet rs = DatabaseManager.obtenerViajesPorUnidad(placaUnidad);

            while (rs.next()) {
                Viaje viaje = new Viaje(
                    rs.getInt("id"),       // 👈 ID interno
                    rs.getString("ciudad"),
                    rs.getDouble("kilometros"),
                    rs.getDouble("gasolina"),
                    rs.getString("fecha")
                );
                viajes.add(viaje);
            }

            rs.getStatement().close();
            rs.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al cargar viajes: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }

        return viajes;
    }
}

// Ventana de Login
class LoginFrame extends JFrame {
    JTextField txtUsuario;
    JPasswordField txtPassword;
    
    public LoginFrame() {
        setTitle("Transportec - Login");
        setSize(400, 350); // Aumenté la altura para acomodar la imagen ORIGINAL 400, 350
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        crearInterfaz();
    }
    
    void crearInterfaz() {
        // Colores
        Color colorFondo = new Color(240, 245, 250);
        Color colorPrincipal = new Color(0, 51, 102);
        Color colorSecundario = new Color(0, 102, 153);
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(colorFondo);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Título
        JLabel lblTitulo = new JLabel("TRANSPORTEC");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitulo.setForeground(colorPrincipal);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblTitulo, gbc);
        
        JLabel lblSubtitulo = new JLabel("Sistema de Gestión de Transporte");
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(80, 80, 80));
        gbc.gridy = 1;
        panel.add(lblSubtitulo, gbc);
        
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Usuario
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblUsuarioText = new JLabel("Usuario:");
        lblUsuarioText.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblUsuarioText, gbc);
        
        gbc.gridx = 1;
        txtUsuario = new JTextField(15);
        txtUsuario.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(txtUsuario, gbc);
        
        // Contraseña
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel lblPasswordText = new JLabel("Contraseña:");
        lblPasswordText.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblPasswordText, gbc);
        
        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(txtPassword, gbc);
        
        // Botones
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel panelBotones = new JPanel();
        panelBotones.setOpaque(false);
        
        JButton btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setBackground(colorPrincipal);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 12));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        JButton btnRegistrar = new JButton("Registrarse");
        btnRegistrar.setBackground(colorSecundario);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Arial", Font.BOLD, 12));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        panelBotones.add(btnLogin);
        panelBotones.add(btnRegistrar);
        panel.add(panelBotones, gbc);
        
        // Imagen (añadida debajo de los botones)
        gbc.gridy = 5;
        gbc.insets = new Insets(15, 5, 5, 5);
        
        
        //Imagen en la parte de arriba
        /*gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.FIRST_LINE_START; // o GridBagConstraints.NORTHWEST
        gbc.insets = new Insets(0, 0, 0, 0);  // Sin márgenes
        gbc.weightx = 0.0;  // Peso 0 para que no ocupe espacio extra
        gbc.weighty = 0.0;  // Peso 0 para que no ocupe espacio extra
        gbc.fill = GridBagConstraints.NONE;  // Sin estiramiento*/

        
        // Intenta cargar la imagen desde múltiples ubicaciones posibles
        boolean imagenCargada = false;
        
        // Lista de rutas posibles a probar
        String[] rutasPosibles = {
            //"C:\\Users\\franc\\Downloads\\Imagenes Transportec\\Logos Tec.PNG",  // Ruta que especificaste
              //"C:\\Users\\franc\\Downloads\\logo tecnm tehuacan.JPG"
              "C:\\Users\\franc\\Downloads\\logos del tecnm.PNG"
        };
        
        for (String ruta : rutasPosibles) {
            try {
                File archivo = new File(ruta);
                if (archivo.exists() && archivo.length() > 0) {
                    //System.out.println("✓ Intentando cargar imagen desde: " + ruta);
                    
                    // Usar ImageIO para mejor compatibilidad
                    BufferedImage bufferedImage = ImageIO.read(archivo);
                    if (bufferedImage != null) {
                        // Escalar la imagen a tamaño medio
                        Image imagenEscalada = bufferedImage.getScaledInstance(330, 110, Image.SCALE_SMOOTH); //250, 90
                        ImageIcon iconoEscalado = new ImageIcon(imagenEscalada);
                        
                        JLabel lblImagen = new JLabel(iconoEscalado);
                        lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
                        panel.add(lblImagen, gbc);
                        
                       // System.out.println("✓ Imagen cargada exitosamente: " + 
                       //                   bufferedImage.getWidth() + "x" + bufferedImage.getHeight());
                        imagenCargada = true;
                        break;
                    }
                }
            } catch (Exception e) {
                // Continuar con la siguiente ruta
                System.out.println("✗ Error con ruta " + ruta + ": " + e.getMessage());
            }
        }
        
        // Si no se pudo cargar ninguna imagen, mostrar texto alternativo
        if (!imagenCargada) {
            //System.out.println("✗ No se pudo cargar la imagen de ninguna ruta posible");
            JLabel lblErrorImagen = new JLabel("<html><center>SEP<br/>Tecnológico Nacional de México<br/><font size='2' color='gray'></font></center></html>");
            lblErrorImagen.setFont(new Font("Arial", Font.ITALIC, 12));
            lblErrorImagen.setForeground(new Color(100, 100, 100));
            lblErrorImagen.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(lblErrorImagen, gbc);
        }
        
        // Eventos
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verificarLogin();
            }
        });
        
        btnRegistrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                registrarUsuario();
            }
        });
        
        // Enter en password también hace login
        txtPassword.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verificarLogin();
            }
        });
        
        add(panel);
    }
    
    void verificarLogin() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos");
            return;
        }
        
        try {
            // Usar DatabaseManager.validarUsuario()
            if (DatabaseManager.validarUsuario(usuario, password)) {
                JOptionPane.showMessageDialog(this, "¡Bienvenido " + usuario + "!");
                
                // Abrir ventana principal
                new MainFrame().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error al verificar usuario: " + e.getMessage(),
                "Error de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    void registrarUsuario() {
        JDialog dialogo = new JDialog(this, "Registrar Nuevo Usuario", true);
        dialogo.setSize(350, 250);
        dialogo.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        panel.add(new JLabel("Usuario:"));
        JTextField txtNuevoUsuario = new JTextField();
        panel.add(txtNuevoUsuario);
        
        panel.add(new JLabel("Contraseña:"));
        JPasswordField txtNuevaPass = new JPasswordField();
        panel.add(txtNuevaPass);
        
        panel.add(new JLabel("Confirmar:"));
        JPasswordField txtConfirmar = new JPasswordField();
        panel.add(txtConfirmar);
        
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnAceptar = new JButton("Registrar");
        
        btnAceptar.setBackground(new Color(0, 51, 102));
        btnAceptar.setForeground(Color.WHITE);
        btnCancelar.setBackground(new Color(150, 150, 150));
        btnCancelar.setForeground(Color.WHITE);
        
        panel.add(btnCancelar);
        panel.add(btnAceptar);
        
        btnCancelar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialogo.dispose();
            }
        });
        
        btnAceptar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String usuario = txtNuevoUsuario.getText().trim();
                String pass1 = new String(txtNuevaPass.getPassword());
                String pass2 = new String(txtConfirmar.getPassword());
                
                if (usuario.isEmpty() || pass1.isEmpty()) {
                    JOptionPane.showMessageDialog(dialogo, "Complete todos los campos");
                    return;
                }
                
                if (!pass1.equals(pass2)) {
                    JOptionPane.showMessageDialog(dialogo, "Las contraseñas no coinciden");
                    return;
                }
                
                try {
                    // Verificar si usuario ya existe usando DatabaseManager.existeUsuario()
                    if (DatabaseManager.existeUsuario(usuario)) {
                        JOptionPane.showMessageDialog(dialogo, "El usuario ya existe");
                        return;
                    }
                    
                    // Crear nuevo usuario y guardar usando DatabaseManager
                    Usuario nuevoUsuario = new Usuario(usuario, pass1);
                    DatosUsuarios.usuarios.add(nuevoUsuario);
                    
                    // Guardar en base de datos
                    DatabaseManager.registrarUsuario(usuario, pass1);
                    
                    JOptionPane.showMessageDialog(dialogo, "Usuario registrado con éxito");
                    dialogo.dispose();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialogo, 
                        "Error al registrar usuario: " + ex.getMessage(),
                        "Error de Base de Datos",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        dialogo.add(panel);
        dialogo.setVisible(true);
    }
}


class MainFrame extends JFrame {
    ArrayList<UnidadTransporte> unidades;
    DefaultListModel<String> modeloLista;
    JList<String> listaUnidades;
    
    JLabel lblImagen1;  // Primera imagen
    JLabel lblImagen2;  // Segunda imagen
    JLabel lblNombre;
    JLabel lblPlaca;
    JLabel lblSerie;
    JLabel lblAlertas;
    
    public MainFrame() {
        setTitle("Transportec - Sistema de Gestión");
        setSize(1100, 700); // Ventana un poco más grande para acomodar dos imágenes
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        unidades = new ArrayList<UnidadTransporte>();
        crearInterfaz();
        cargarDatosDesdeBD();
    }
    
    void crearInterfaz() {
        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(10, 10, 10, 10));
        panelPrincipal.setBackground(new Color(240, 245, 250));
        
        // Título con icono de alerta
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(new Color(0, 51, 102));
        panelTitulo.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel titulo = new JLabel("TRANSPORTEC - GESTIÓN DE FLOTA");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        
        JButton btnVerAlertas = new JButton("Alertas Totales");
        btnVerAlertas.setBackground(new Color(255, 153, 0));
        btnVerAlertas.setForeground(Color.WHITE);
        btnVerAlertas.setFont(new Font("Arial", Font.BOLD, 12));
        btnVerAlertas.setFocusPainted(false);
        
        panelTitulo.add(titulo, BorderLayout.WEST);
        panelTitulo.add(btnVerAlertas, BorderLayout.EAST);
        panelPrincipal.add(panelTitulo, BorderLayout.NORTH);
        
        // Panel central dividido
        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPrincipal.setDividerLocation(350);
        
        // Panel izquierdo - Lista de unidades
        JPanel panelIzquierdo = new JPanel(new BorderLayout(5, 5));
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("📋 Unidades Registradas"));
        
        modeloLista = new DefaultListModel<String>();
        listaUnidades = new JList<String>(modeloLista);
        listaUnidades.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JScrollPane scrollLista = new JScrollPane(listaUnidades);
        panelIzquierdo.add(scrollLista, BorderLayout.CENTER);
        
        // Botones para unidades
        JPanel panelBotonesUnidad = new JPanel(new GridLayout(1, 3, 5, 5));
        
        JButton btnAgregar = new JButton("➕ Agregar");
        JButton btnEditar = new JButton("✏️ Editar");
        JButton btnEliminar = new JButton("🗑️ Eliminar");
        
        btnAgregar.setBackground(new Color(0, 102, 153));
        btnEditar.setBackground(new Color(0, 51, 102));
        btnEliminar.setBackground(new Color(153, 0, 0));
        
        btnAgregar.setForeground(Color.WHITE);
        btnEditar.setForeground(Color.WHITE);
        btnEliminar.setForeground(Color.WHITE);
        
        panelBotonesUnidad.add(btnAgregar);
        panelBotonesUnidad.add(btnEditar);
        panelBotonesUnidad.add(btnEliminar);
        
        panelIzquierdo.add(panelBotonesUnidad, BorderLayout.SOUTH);
        
        // Panel derecho - Detalles
        JPanel panelDerecho = new JPanel(new BorderLayout(10, 10));
        
        // Panel para imágenes (dos imágenes lado a lado)
        JPanel panelImagenes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelImagenes.setBorder(BorderFactory.createTitledBorder("Imágenes de la Unidad"));
        
        lblImagen1 = new JLabel();
        lblImagen1.setPreferredSize(new Dimension(330, 230)); // Tamaño más grande //320, 220 ideal
        lblImagen1.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblImagen1.setHorizontalAlignment(JLabel.CENTER);
        lblImagen1.setVerticalAlignment(JLabel.CENTER);
        
        lblImagen2 = new JLabel();
        lblImagen2.setPreferredSize(new Dimension(330, 230)); // Tamaño más grande
        lblImagen2.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblImagen2.setHorizontalAlignment(JLabel.CENTER);
        lblImagen2.setVerticalAlignment(JLabel.CENTER);
        
        panelImagenes.add(lblImagen1);
        panelImagenes.add(lblImagen2);
        
        // Panel de información
        JPanel panelInfo = new JPanel(new GridBagLayout());
        panelInfo.setBorder(BorderFactory.createTitledBorder("📊 Información de la Unidad"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        panelInfo.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        lblNombre = new JLabel("---");
        lblNombre.setFont(new Font("Arial", Font.BOLD, 12));
        panelInfo.add(lblNombre, gbc);
        
        // Placa
        gbc.gridx = 0; gbc.gridy = 1;
        panelInfo.add(new JLabel("Placa:"), gbc);
        gbc.gridx = 1;
        lblPlaca = new JLabel("---");
        panelInfo.add(lblPlaca, gbc);
        
        // Serie
        gbc.gridx = 0; gbc.gridy = 2;
        panelInfo.add(new JLabel("N° Serie:"), gbc);
        gbc.gridx = 1;
        lblSerie = new JLabel("---");
        panelInfo.add(lblSerie, gbc);
        
        // Alertas
        gbc.gridx = 0; gbc.gridy = 3;
        panelInfo.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1;
        lblAlertas = new JLabel("✅ Sin alertas");
        lblAlertas.setFont(new Font("Arial", Font.BOLD, 12));
        lblAlertas.setForeground(new Color(0, 102, 0));
        panelInfo.add(lblAlertas, gbc);
        
        // Panel superior que contiene imágenes e información
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelImagenes, BorderLayout.CENTER);
        panelSuperior.add(panelInfo, BorderLayout.SOUTH);
        
        panelDerecho.add(panelSuperior, BorderLayout.CENTER);
        
        // Panel de acciones
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnMantenimiento = new JButton("🔧 Mantenimiento");
        JButton btnViajes = new JButton("🚗 Viajes");
        JButton btnAlertasUnidad = new JButton("⚠️ Ver Alertas");
        JButton btnCerrarSesion = new JButton("🔒 Cerrar Sesión");
        
        btnMantenimiento.setBackground(new Color(0, 102, 51));
        btnViajes.setBackground(new Color(102, 0, 102));
        btnAlertasUnidad.setBackground(new Color(255, 153, 0));
        btnCerrarSesion.setBackground(new Color(153, 0, 0));
        
        btnMantenimiento.setForeground(Color.WHITE);
        btnViajes.setForeground(Color.WHITE);
        btnAlertasUnidad.setForeground(Color.WHITE);
        btnCerrarSesion.setForeground(Color.WHITE);
        
        panelAcciones.add(btnMantenimiento);
        panelAcciones.add(btnViajes);
        panelAcciones.add(btnAlertasUnidad);
        panelAcciones.add(btnCerrarSesion);
        
        panelDerecho.add(panelAcciones, BorderLayout.SOUTH);
        
        // Añadir paneles al split
        splitPrincipal.setLeftComponent(panelIzquierdo);
        splitPrincipal.setRightComponent(panelDerecho);
        
        panelPrincipal.add(splitPrincipal, BorderLayout.CENTER);
        
        // Panel inferior con estadísticas
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(new Color(220, 230, 240));
        panelInferior.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        JLabel lblFecha = new JLabel("Fecha: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        lblFecha.setFont(new Font("Arial", Font.PLAIN, 12));
        panelInferior.add(lblFecha, BorderLayout.EAST);
        
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        
        // Eventos
        listaUnidades.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                mostrarDetalleUnidad();
            }
        });
        
        btnAgregar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                agregarUnidad();
            }
        });
        
        btnEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editarUnidad();
            }
        });
        
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                eliminarUnidad();
            }
        });
        
        btnMantenimiento.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                abrirMantenimiento();
            }
        });
        
        btnViajes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                abrirViajes();
            }
        });
        
        btnAlertasUnidad.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verAlertasUnidad();
            }
        });
        
        btnCerrarSesion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });
        
        btnVerAlertas.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verTodasAlertas();
            }
        });
        
        add(panelPrincipal);
    }
    
    void cargarDatosDesdeBD() {
        // Cargar usuarios desde BD
        DatosUsuarios.cargarUsuariosDesdeBD();
        
        // Cargar unidades desde BD
        unidades = UnidadTransporte.cargarTodasDeBD();
        
        // Si no hay unidades, cargar datos de ejemplo
        if (unidades.isEmpty()) {
            cargarDatosEjemplo();
        }
        
        // Actualizar lista
        actualizarLista();
        
        // Seleccionar primera unidad si existe
        if (!unidades.isEmpty()) {
            listaUnidades.setSelectedIndex(0);
        }
        
        // Verificar todas las alertas al inicio
        verTodasAlertas();
    }
    
    void cargarDatosEjemplo() {
        // Agregar algunas unidades de ejemplo con alertas
        UnidadTransporte u1 = new UnidadTransporte("Camión Volvo", "ABC-123", "VOL-001", "", "");
        u1.afinacionMayor = "Pendiente desde 01/01/2024";
        u1.verificacion = "15/03/2024"; // Próxima a vencer
        u1.verificarAlertas();
        u1.guardarEnBD();
        
        UnidadTransporte u2 = new UnidadTransporte("Camioneta Toyota", "XYZ-789", "TOY-002", "", "");
        u2.seguro = "01/02/2024"; // Vencido
        u2.verificarAlertas();
        u2.guardarEnBD();
        
        UnidadTransporte u3 = new UnidadTransporte("Autobús Mercedes", "DEF-456", "MER-003", "", "");
        u3.vidaLlantas = "Ej. Ponchada/Desgastada";
        u3.verificarAlertas();
        u3.guardarEnBD();
        
        unidades.add(u1);
        unidades.add(u2);
        unidades.add(u3);
    }
    
    void actualizarLista() {
        modeloLista.clear();
        for (UnidadTransporte unidad : unidades) {
            // Verificar alertas antes de mostrar
            unidad.verificarAlertas();
            modeloLista.addElement(unidad.toString());
        }
        actualizarEstadisticas();
    }
    
    void actualizarEstadisticas() {
        int totalAlertas = 0;
        int totalViajes = 0;
        
        for (UnidadTransporte unidad : unidades) {
            if (unidad.tieneAlertas) {
                totalAlertas++;
            }
            totalViajes += unidad.viajes.size();
        }
        
        Component[] components = ((JPanel)getContentPane().getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                Component[] subComps = ((JPanel)comp).getComponents();
                for (Component subComp : subComps) {
                    if (subComp instanceof JPanel) {
                        Component[] bottomComps = ((JPanel)subComp).getComponents();
                        for (Component bottomComp : bottomComps) {
                            if (bottomComp instanceof JLabel && ((JLabel)bottomComp).getText().contains("Total unidades")) {
                                ((JLabel)bottomComp).setText("📊 Total unidades: " + unidades.size() + 
                                                           " | 🔴 Con alertas: " + totalAlertas + 
                                                           " | 🚗 Viajes totales: " + totalViajes);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
    
    void mostrarDetalleUnidad() {
        int index = listaUnidades.getSelectedIndex();
        if (index >= 0 && index < unidades.size()) {
            UnidadTransporte unidad = unidades.get(index);
            
            // Mostrar ambas imágenes
            lblImagen1.setIcon(unidad.imagen1);
            lblImagen2.setIcon(unidad.imagen2);
            
            lblNombre.setText(unidad.nombre);
            lblPlaca.setText(unidad.placa);
            lblSerie.setText(unidad.serie);
            
            if (unidad.tieneAlertas) {
                lblAlertas.setText("🔴 " + unidad.alertas.size() + " alertas");
                lblAlertas.setForeground(Color.RED);
            } else {
                lblAlertas.setText("✅ Sin alertas");
                lblAlertas.setForeground(new Color(0, 102, 0));
            }
        } else {
            UnidadTransporte unidadDefault = new UnidadTransporte("", "", "", "");
            lblImagen1.setIcon(unidadDefault.imagen1);
            lblImagen2.setIcon(unidadDefault.imagen2);
            lblNombre.setText("---");
            lblPlaca.setText("---");
            lblSerie.setText("---");
            lblAlertas.setText("✅ Sin alertas");
            lblAlertas.setForeground(new Color(0, 102, 0));
        }
    }
    
    void agregarUnidad() {
        JDialog dialogo = new JDialog(this, "Agregar Nueva Unidad", true);
        dialogo.setSize(500, 400); // Ventana un poco más grande
        dialogo.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Campos básicos (nombre, placa, serie)
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField txtNombre = new JTextField(20);
        panel.add(txtNombre, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Placa:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField txtPlaca = new JTextField(20);
        panel.add(txtPlaca, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Número de Serie:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField txtSerie = new JTextField(20);
        panel.add(txtSerie, gbc);
        
        // Primera imagen
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Imagen 1 (opcional):"), gbc);
        gbc.gridx = 1;
        JPanel panelImagen1 = new JPanel(new BorderLayout(5, 0));
        JTextField txtImagen1 = new JTextField(15);
        txtImagen1.setEditable(false);
        JButton btnBuscar1 = new JButton("Buscar...");
        panelImagen1.add(txtImagen1, BorderLayout.CENTER);
        panelImagen1.add(btnBuscar1, BorderLayout.EAST);
        panel.add(panelImagen1, gbc);
        
        // Segunda imagen
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Imagen 2 (opcional):"), gbc);
        gbc.gridx = 1;
        JPanel panelImagen2 = new JPanel(new BorderLayout(5, 0));
        JTextField txtImagen2 = new JTextField(15);
        txtImagen2.setEditable(false);
        JButton btnBuscar2 = new JButton("Buscar...");
        panelImagen2.add(txtImagen2, BorderLayout.CENTER);
        panelImagen2.add(btnBuscar2, BorderLayout.EAST);
        panel.add(panelImagen2, gbc);
        
        gbc.gridx = 1; gbc.gridy = 5; gbc.anchor = GridBagConstraints.CENTER;
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new Color(0, 102, 153));
        btnGuardar.setForeground(Color.WHITE);
        panel.add(btnGuardar, gbc);
        
        // Variables para las imágenes
        final String[] rutaImagen1 = {""};
        final String[] rutaImagen2 = {""};
        
        btnBuscar1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "jpeg", "png", "gif"));
                
                int resultado = chooser.showOpenDialog(dialogo);
                if (resultado == JFileChooser.APPROVE_OPTION) {
                    File archivo = chooser.getSelectedFile();
                    rutaImagen1[0] = archivo.getAbsolutePath();
                    txtImagen1.setText(archivo.getName());
                }
            }
        });
        
        btnBuscar2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "jpeg", "png", "gif"));
                
                int resultado = chooser.showOpenDialog(dialogo);
                if (resultado == JFileChooser.APPROVE_OPTION) {
                    File archivo = chooser.getSelectedFile();
                    rutaImagen2[0] = archivo.getAbsolutePath();
                    txtImagen2.setText(archivo.getName());
                }
            }
        });
        
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nombre = txtNombre.getText().trim();
                String placa = txtPlaca.getText().trim();
                String serie = txtSerie.getText().trim();
                
                if (nombre.isEmpty() || placa.isEmpty() || serie.isEmpty()) {
                    JOptionPane.showMessageDialog(dialogo, "Complete todos los campos obligatorios");
                    return;
                }
                
                try {
                    // Verificar si la placa ya existe usando DatabaseManager.existeUnidad()
                    if (DatabaseManager.existeUnidad(placa)) {
                        JOptionPane.showMessageDialog(dialogo, "Ya existe una unidad con esta placa");
                        return;
                    }
                    
                    UnidadTransporte nuevaUnidad = new UnidadTransporte(nombre, placa, serie, rutaImagen1[0], rutaImagen2[0]);
                    unidades.add(nuevaUnidad);
                    
                    // Guardar en base de datos usando DatabaseManager
                    nuevaUnidad.guardarEnBD();
                    
                    actualizarLista();
                    
                    JOptionPane.showMessageDialog(dialogo, "Unidad agregada con éxito");
                    dialogo.dispose();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialogo, 
                        "Error al guardar unidad: " + ex.getMessage(),
                        "Error de Base de Datos",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        dialogo.add(panel);
        dialogo.setVisible(true);
    }
    
    void editarUnidad() {
        int index = listaUnidades.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una unidad para editar");
            return;
        }
        
        final UnidadTransporte unidad = unidades.get(index);
        
        JDialog dialogo = new JDialog(this, "Editar Unidad", true);
        dialogo.setSize(500, 400);
        dialogo.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField txtNombre = new JTextField(unidad.nombre, 20);
        panel.add(txtNombre, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Placa:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField txtPlaca = new JTextField(unidad.placa, 20);
        txtPlaca.setEditable(false); // La placa no se puede modificar
        panel.add(txtPlaca, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Número de Serie:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField txtSerie = new JTextField(unidad.serie, 20);
        panel.add(txtSerie, gbc);
        
        // Imagen 1
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Imagen 1:"), gbc);
        gbc.gridx = 1;
        JPanel panelImagen1 = new JPanel(new BorderLayout(5, 0));
        JTextField txtImagen1 = new JTextField(15);
        txtImagen1.setText(unidad.imagenPath1);
        txtImagen1.setEditable(false);
        JButton btnBuscar1 = new JButton("Buscar...");
        panelImagen1.add(txtImagen1, BorderLayout.CENTER);
        panelImagen1.add(btnBuscar1, BorderLayout.EAST);
        panel.add(panelImagen1, gbc);
        
        // Imagen 2
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Imagen 2:"), gbc);
        gbc.gridx = 1;
        JPanel panelImagen2 = new JPanel(new BorderLayout(5, 0));
        JTextField txtImagen2 = new JTextField(15);
        txtImagen2.setText(unidad.imagenPath2);
        txtImagen2.setEditable(false);
        JButton btnBuscar2 = new JButton("Buscar...");
        panelImagen2.add(txtImagen2, BorderLayout.CENTER);
        panelImagen2.add(btnBuscar2, BorderLayout.EAST);
        panel.add(panelImagen2, gbc);
        
        gbc.gridx = 1; gbc.gridy = 5; gbc.anchor = GridBagConstraints.CENTER;
        JButton btnGuardar = new JButton("Actualizar");
        btnGuardar.setBackground(new Color(0, 51, 102));
        btnGuardar.setForeground(Color.WHITE);
        panel.add(btnGuardar, gbc);
        
        // Variables para las imágenes
        final String[] rutaImagen1 = {unidad.imagenPath1};
        final String[] rutaImagen2 = {unidad.imagenPath2};
        
        btnBuscar1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "jpeg", "png", "gif"));
                
                int resultado = chooser.showOpenDialog(dialogo);
                if (resultado == JFileChooser.APPROVE_OPTION) {
                    File archivo = chooser.getSelectedFile();
                    rutaImagen1[0] = archivo.getAbsolutePath();
                    txtImagen1.setText(archivo.getName());
                }
            }
        });
        
        btnBuscar2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "jpeg", "png", "gif"));
                
                int resultado = chooser.showOpenDialog(dialogo);
                if (resultado == JFileChooser.APPROVE_OPTION) {
                    File archivo = chooser.getSelectedFile();
                    rutaImagen2[0] = archivo.getAbsolutePath();
                    txtImagen2.setText(archivo.getName());
                }
            }
        });
        
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nombre = txtNombre.getText().trim();
                String placa = txtPlaca.getText().trim();
                String serie = txtSerie.getText().trim();
                
                if (nombre.isEmpty() || placa.isEmpty() || serie.isEmpty()) {
                    JOptionPane.showMessageDialog(dialogo, "Complete todos los campos");
                    return;
                }
                
                unidad.nombre = nombre;
                unidad.serie = serie;
                unidad.imagenPath1 = rutaImagen1[0];
                unidad.imagenPath2 = rutaImagen2[0];
                
                // Recargar imágenes
                unidad.imagen1 = unidad.cargarImagen(rutaImagen1[0]);
                unidad.imagen2 = unidad.cargarImagen(rutaImagen2[0]);
                
                try {
                    // Actualizar en base de datos usando DatabaseManager
                    unidad.actualizarEnBD();
                    
                    actualizarLista();
                    mostrarDetalleUnidad();
                    
                    JOptionPane.showMessageDialog(dialogo, "Unidad actualizada");
                    dialogo.dispose();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialogo, 
                        "Error al actualizar unidad: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        dialogo.add(panel);
        dialogo.setVisible(true);
    }
    
    void eliminarUnidad() {
        int index = listaUnidades.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una unidad para eliminar");
            return;
        }
        
        int confirmar = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de eliminar esta unidad?", 
            "Confirmar eliminación", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirmar == JOptionPane.YES_OPTION) {
            UnidadTransporte unidad = unidades.get(index);
            
            // Eliminar de base de datos usando DatabaseManager
            UnidadTransporte.eliminarDeBD(unidad.placa);
            
            unidades.remove(index);
            actualizarLista();
            mostrarDetalleUnidad();
            JOptionPane.showMessageDialog(this, "Unidad eliminada");
        }
    }
    
    void abrirMantenimiento() {
        int index = listaUnidades.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una unidad primero");
            return;
        }
        
        UnidadTransporte unidad = unidades.get(index);
        new MantenimientoFrame(this, unidad).setVisible(true);
        // Actualizar alertas después de cerrar mantenimiento
        unidad.verificarAlertas();
        actualizarLista();
        mostrarDetalleUnidad();
    }
    
    void abrirViajes() {
        int index = listaUnidades.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una unidad primero");
            return;
        }
        
        UnidadTransporte unidad = unidades.get(index);
        new ViajesFrame(this, unidad).setVisible(true);
        // Actualizar alertas después de agregar viajes
        unidad.verificarAlertas();
        actualizarLista();
        mostrarDetalleUnidad();
    }
    
    void verAlertasUnidad() {
        int index = listaUnidades.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una unidad primero");
            return;
        }
        
        UnidadTransporte unidad = unidades.get(index);
        unidad.verificarAlertas();
        
        if (unidad.alertas.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "✅ " + unidad.nombre + " no tiene alertas de mantenimiento",
                "Sin alertas",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder mensaje = new StringBuilder();
            mensaje.append("🔴 ALERTAS PARA: ").append(unidad.nombre).append("\n\n");
            
            for (String alerta : unidad.alertas) {
                mensaje.append("• ").append(alerta).append("\n");
            }
            
            mensaje.append("\n⚠️ Total: ").append(unidad.alertas.size()).append(" alerta(s)");
            
            JOptionPane.showMessageDialog(this, 
                mensaje.toString(),
                "Alertas de Mantenimiento",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    void verTodasAlertas() {
        // Verificar alertas en todas las unidades
        int totalAlertas = 0;
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("📋 REPORTE DE ALERTAS - ").append(new SimpleDateFormat("dd/MM/yyyy").format(new Date())).append("\n\n");
        
        for (UnidadTransporte unidad : unidades) {
            unidad.verificarAlertas();
            if (unidad.tieneAlertas) {
                totalAlertas++;
                mensaje.append("🚛 ").append(unidad.nombre).append(" (").append(unidad.placa).append(")\n");
                for (String alerta : unidad.alertas) {
                    mensaje.append("   • ").append(alerta).append("\n");
                }
                mensaje.append("\n");
            }
        }
        
        if (totalAlertas == 0) {
            JOptionPane.showMessageDialog(this, 
                "✅ Todas las unidades están en buen estado. No hay alertas.",
                "Sin alertas",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            mensaje.insert(0, "🔔 ALERTAS ACTIVAS: " + totalAlertas + " unidad(es) requieren atención\n\n");
            
            // Crear diálogo personalizado con scroll
            JTextArea textArea = new JTextArea(mensaje.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(this, 
                scrollPane,
                "Reporte de Alertas del Sistema",
                JOptionPane.WARNING_MESSAGE);
        }
        
        // Actualizar estadísticas
        actualizarEstadisticas();
    }
    
    void cerrarSesion() {
        int confirmar = JOptionPane.showConfirmDialog(this, 
            "¿Cerrar sesión?", 
            "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirmar == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
}

// Ventana de mantenimiento
class MantenimientoFrame extends JDialog {
    UnidadTransporte unidad;
    
    JTextField txtAfinacionMayor;
    JTextField txtAfinacionMenor;
    JTextField txtVidaLlantas;
    JTextField txtVidaLuces;
    JTextField txtVerificacion;
    JTextField txtSeguro;
    
    public MantenimientoFrame(JFrame padre, UnidadTransporte unidad) {
        super(padre, "Mantenimiento - " + unidad.nombre, true);
        this.unidad = unidad;
        
        setSize(550, 450);
        setLocationRelativeTo(padre);
        crearInterfaz();
        cargarDatos();
    }
    
    void crearInterfaz() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Título con icono
        JLabel titulo = new JLabel("🔧 MANTENIMIENTO - " + unidad.nombre.toUpperCase());
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(new Color(0, 51, 102));
        titulo.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(titulo, BorderLayout.NORTH);
        
        // Panel principal con GridBagLayout
        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Instrucción
        JLabel lblInstruccion = new JLabel("Ingrese fechas en formato dd/mm/aaaa o texto descriptivo:");
        lblInstruccion.setFont(new Font("Arial", Font.PLAIN, 10));
        lblInstruccion.setForeground(Color.GRAY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panelPrincipal.add(lblInstruccion, gbc);
        
        gbc.gridwidth = 1;
        
        // Campos de mantenimiento con iconos
        String[] etiquetas = {"Afinación mayor:", "Afinación menor:", "Llantas:", 
                             "Luces:", "Verificación:", "Seguro:"};
        String[] ejemplos = {"Ej: 15/03/2024", "Ej: 01/04/2024", "Ej: Ponchada/Desgastada", 
                            "Ej: Faro Fundido", "Ej: 30/06/2024", "Ej: 31/12/2024"};
        
        final JTextField[] campos = new JTextField[6];
        
        for (int i = 0; i < etiquetas.length; i++) {
            // Etiqueta
            gbc.gridx = 0;
            gbc.gridy = i + 1;
            JLabel label = new JLabel(etiquetas[i]);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            panelPrincipal.add(label, gbc);
            
            // Campo de texto
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            campos[i] = new JTextField(20);
            panelPrincipal.add(campos[i], gbc);
            
            // Ejemplo
            gbc.gridx = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            JLabel ejemplo = new JLabel(ejemplos[i]);
            ejemplo.setFont(new Font("Arial", Font.PLAIN, 9));
            ejemplo.setForeground(Color.GRAY);
            panelPrincipal.add(ejemplo, gbc);
            
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
        }
        
        // Guardar referencias
        txtAfinacionMayor = campos[0];
        txtAfinacionMenor = campos[1];
        txtVidaLlantas = campos[2];
        txtVidaLuces = campos[3];
        txtVerificacion = campos[4];
        txtSeguro = campos[5];
        
        panel.add(panelPrincipal, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panelBotones.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JButton btnGuardar = new JButton("💾 Guardar");
        JButton btnLimpiar = new JButton("🗑️ Limpiar");
        JButton btnCerrar = new JButton("❌ Cerrar");
        
        btnGuardar.setBackground(new Color(0, 102, 51));
        btnLimpiar.setBackground(new Color(255, 153, 0));
        btnCerrar.setBackground(new Color(153, 0, 0));
        
        btnGuardar.setForeground(Color.WHITE);
        btnLimpiar.setForeground(Color.WHITE);
        btnCerrar.setForeground(Color.WHITE);
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnCerrar);
        
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        // Eventos
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                guardarDatos();
            }
        });
        
        btnLimpiar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                limpiarCampos();
            }
        });
        
        btnCerrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        add(panel);
    }
    
    void cargarDatos() {
        txtAfinacionMayor.setText(unidad.afinacionMayor);
        txtAfinacionMenor.setText(unidad.afinacionMenor);
        txtVidaLlantas.setText(unidad.vidaLlantas);
        txtVidaLuces.setText(unidad.vidaLuces);
        txtVerificacion.setText(unidad.verificacion);
        txtSeguro.setText(unidad.seguro);
    }
    
    void limpiarCampos() {
        txtAfinacionMayor.setText("");
        txtAfinacionMenor.setText("");
        txtVidaLlantas.setText("");
        txtVidaLuces.setText("");
        txtVerificacion.setText("");
        txtSeguro.setText("");
    }
    
    void guardarDatos() {
        unidad.afinacionMayor = txtAfinacionMayor.getText().trim();
        unidad.afinacionMenor = txtAfinacionMenor.getText().trim();
        unidad.vidaLlantas = txtVidaLlantas.getText().trim();
        unidad.vidaLuces = txtVidaLuces.getText().trim();
        unidad.verificacion = txtVerificacion.getText().trim();
        unidad.seguro = txtSeguro.getText().trim();
        
        // Verificar alertas inmediatamente
        unidad.verificarAlertas();
        
        try {
            // Actualizar en base de datos usando DatabaseManager
            unidad.actualizarEnBD();
            
            JOptionPane.showMessageDialog(this, 
                "Datos de mantenimiento guardados\n\n" +
                (unidad.tieneAlertas ? 
                    "⚠️ Se detectaron " + unidad.alertas.size() + " alertas" : 
                    "✅ No hay alertas detectadas"),
                "Mantenimiento guardado",
                unidad.tieneAlertas ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
            
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error al guardar mantenimiento: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}

// Ventana de viajes
class ViajesFrame extends JDialog {
    UnidadTransporte unidad;
    JTable tablaViajes;
    javax.swing.table.DefaultTableModel modeloTabla;
    
    // Datos de distancias predefinidas
    String[][] datosCiudades = {
        {"Puebla", "270", "31.7"},
        {"Orizaba", "158", "18.5"},
        {"Teotitlán", "112", "13.1"},
        {"Ciudad de México", "510", "60.0"},
        {"Tecamachalco", "106", "12.4"},
        {"Veracruz", "406", "30.4"},
        {"Boca del Rio", "308", "25.1"}
        
            
       
         
        
            
            
    };
    
    public ViajesFrame(JFrame padre, UnidadTransporte unidad) {
        super(padre, "Viajes - " + unidad.nombre, true);
        this.unidad = unidad;
        
        setSize(750, 500);
        setLocationRelativeTo(padre);
        crearInterfaz();
    }
    
    void crearInterfaz() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Título
        JLabel titulo = new JLabel("🚗 VIAJES - " + unidad.nombre.toUpperCase());
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(new Color(0, 51, 102));
        titulo.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(titulo, BorderLayout.NORTH);
        
        // Tabla de viajes
        String[] columnas = {"Ciudad", "Kilómetros", "Gasolina (L)", "Fecha"};
        modeloTabla = new javax.swing.table.DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaViajes = new JTable(modeloTabla);
        tablaViajes.setRowHeight(25);
        
        JScrollPane scrollTabla = new JScrollPane(tablaViajes);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Registro de Viajes"));
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        
        JButton btnAgregar = new JButton("➕ Agregar Viaje");
        JButton btnEliminar = new JButton("🗑️ Eliminar Viaje");
        JButton btnCerrar = new JButton("❌ Cerrar");
        
        btnAgregar.setBackground(new Color(0, 102, 153));
        btnEliminar.setBackground(new Color(153, 0, 0));
        btnCerrar.setBackground(new Color(100, 100, 100));
        
        btnAgregar.setForeground(Color.WHITE);
        btnEliminar.setForeground(Color.WHITE);
        btnCerrar.setForeground(Color.WHITE);
        
        panelBotones.add(btnAgregar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnCerrar);
        
        // Panel de estadísticas
        JPanel panelEstadisticas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblEstadisticas = new JLabel("Total viajes: 0 | Kilómetros totales: 0 | Gasolina total: 0 L");
        lblEstadisticas.setFont(new Font("Arial", Font.BOLD, 12));
        panelEstadisticas.add(lblEstadisticas);
        
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(panelEstadisticas, BorderLayout.WEST);
        panelSur.add(panelBotones, BorderLayout.EAST);
        
        panel.add(scrollTabla, BorderLayout.CENTER);
        panel.add(panelSur, BorderLayout.SOUTH);
        
        // Eventos
        btnAgregar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                agregarViaje();
            }
        });
        
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                eliminarViaje();
            }
        });
        
        btnCerrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        add(panel);
        
        // Cargar viajes existentes
        cargarViajes();
        actualizarEstadisticas(lblEstadisticas);
    }
    
    void cargarViajes() {
        // Limpiar tabla
        modeloTabla.setRowCount(0);
        
        // PRIMERO: Cargar viajes desde la base de datos (para tener IDs actualizados)
        unidad.viajes = Viaje.cargarDeUnidad(unidad.placa);
        
        // Cargar viajes de la unidad
        for (Viaje viaje : unidad.viajes) {
            Object[] fila = {
                viaje.ciudad,
                String.format("%.1f", viaje.kilometros),
                String.format("%.1f", viaje.gasolina),
                viaje.fecha
            };
            modeloTabla.addRow(fila);
        }
    }
    
    void actualizarEstadisticas(JLabel lblEstadisticas) {
        double totalKm = 0;
        double totalGas = 0;
        
        for (Viaje viaje : unidad.viajes) {
            totalKm += viaje.kilometros;
            totalGas += viaje.gasolina;
        }
        
        try {
            // Obtener total de kilómetros desde la base de datos
            double totalKmBD = DatabaseManager.obtenerTotalKilometros(unidad.placa);
            if (totalKmBD > 0) {
                totalKm = totalKmBD;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        lblEstadisticas.setText(String.format(
            "Total viajes: %d | Kilómetros totales: %.1f | Gasolina total: %.1f L",
            unidad.viajes.size(), totalKm, totalGas
        ));
    }
    
    void agregarViaje() {
        JDialog dialogo = new JDialog(this, "Agregar Nuevo Viaje", true);
        dialogo.setSize(400, 300);
        dialogo.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Ciudad (con autocompletado)
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Ciudad:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        final JComboBox<String> comboCiudades = new JComboBox<String>();
        comboCiudades.addItem("-- Seleccionar --");
        for (String[] ciudad : datosCiudades) {
            comboCiudades.addItem(ciudad[0]);
        }
        comboCiudades.addItem("Otra...");
        panel.add(comboCiudades, gbc);
        
        // Kilómetros
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Kilómetros:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        final JTextField txtKilometros = new JTextField(10);
        panel.add(txtKilometros, gbc);
        
        // Gasolina
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Gasolina (L):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        final JTextField txtGasolina = new JTextField(10);
        panel.add(txtGasolina, gbc);
        
        // Botón guardar
        gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.CENTER;
        JButton btnGuardar = new JButton("➕ Agregar");
        btnGuardar.setBackground(new Color(0, 102, 153));
        btnGuardar.setForeground(Color.WHITE);
        panel.add(btnGuardar, gbc);
        
        // Autocompletar cuando se selecciona ciudad
        comboCiudades.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String ciudadSeleccionada = (String) comboCiudades.getSelectedItem();
                
                if ("Otra...".equals(ciudadSeleccionada)) {
                    // Permitir escribir ciudad personalizada
                    String ciudadPersonal = JOptionPane.showInputDialog(dialogo, "Ingrese nombre de ciudad:");
                    if (ciudadPersonal != null && !ciudadPersonal.trim().isEmpty()) {
                        comboCiudades.addItem(ciudadPersonal);
                        comboCiudades.setSelectedItem(ciudadPersonal);
                    } else {
                        comboCiudades.setSelectedIndex(0);
                    }
                    return;
                }
                
                // Buscar datos predefinidos
                for (String[] datos : datosCiudades) {
                    if (datos[0].equals(ciudadSeleccionada)) {
                        txtKilometros.setText(datos[1]);
                        txtGasolina.setText(datos[2]);
                        break;
                    }
                }
            }
        });
        
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String ciudad = (String) comboCiudades.getSelectedItem();
                
                if (ciudad == null || ciudad.equals("-- Seleccionar --")) {
                    JOptionPane.showMessageDialog(dialogo, "Seleccione una ciudad");
                    return;
                }
                
                try {
                    double kilometros = Double.parseDouble(txtKilometros.getText());
                    double gasolina = Double.parseDouble(txtGasolina.getText());
                    
                    if (kilometros <= 0 || gasolina <= 0) {
                        JOptionPane.showMessageDialog(dialogo, "Los valores deben ser mayores a 0");
                        return;
                    }
                    
                    // Crear nuevo viaje
                    Viaje nuevoViaje = new Viaje(ciudad, kilometros, gasolina);
                    unidad.viajes.add(nuevoViaje);
                    
                    // Guardar en base de datos usando DatabaseManager
                    nuevoViaje.guardarEnBD(unidad.placa);
                    
                    // Actualizar tabla y estadísticas
                    cargarViajes();
                    Component[] components = getContentPane().getComponents();
                    for (Component comp : components) {
                        if (comp instanceof JPanel) {
                            Component[] subComps = ((JPanel)comp).getComponents();
                            for (Component subComp : subComps) {
                                if (subComp instanceof JPanel) {
                                    Component[] bottomComps = ((JPanel)subComp).getComponents();
                                    for (Component bottomComp : bottomComps) {
                                        if (bottomComp instanceof JLabel && ((JLabel)bottomComp).getText().contains("Total viajes")) {
                                            actualizarEstadisticas((JLabel)bottomComp);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    JOptionPane.showMessageDialog(dialogo, "Viaje agregado exitosamente");
                    dialogo.dispose();
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialogo, "Ingrese números válidos");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialogo, 
                        "Error al guardar viaje: " + ex.getMessage(),
                        "Error de Base de Datos",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        dialogo.add(panel);
        dialogo.setVisible(true);
    }
    
    void eliminarViaje() {
        int filaSeleccionada = tablaViajes.getSelectedRow();
        if (filaSeleccionada < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un viaje para eliminar");
            return;
        }
        
        int confirmar = JOptionPane.showConfirmDialog(this, 
            "¿Eliminar este viaje?", 
            "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirmar == JOptionPane.YES_OPTION) {
            try {
                // OBTENER EL VIAJE SELECCIONADO DE LA LISTA
                Viaje viajeAEliminar = unidad.viajes.get(filaSeleccionada);
                
                // OBTENER EL ID DEL VIAJE PARA ELIMINAR DE LA BASE DE DATOS
                int idViaje = viajeAEliminar.getId();
                
                // ELIMINAR DE LA BASE DE DATOS USANDO EL ID
                Viaje.eliminarDeBD(idViaje, unidad.placa);
                
                // Recargar viajes desde BD para sincronizar
                unidad.viajes = Viaje.cargarDeUnidad(unidad.placa);
                cargarViajes();
                
                // Actualizar estadísticas
                Component[] components = getContentPane().getComponents();
                for (Component comp : components) {
                    if (comp instanceof JPanel) {
                        Component[] subComps = ((JPanel)comp).getComponents();
                        for (Component subComp : subComps) {
                            if (subComp instanceof JPanel) {
                                Component[] bottomComps = ((JPanel)subComp).getComponents();
                                for (Component bottomComp : bottomComps) {
                                    if (bottomComp instanceof JLabel && ((JLabel)bottomComp).getText().contains("Total viajes")) {
                                        actualizarEstadisticas((JLabel)bottomComp);
                                    }
                                }
                            }
                        }
                    }
                }
                
                JOptionPane.showMessageDialog(this, "Viaje eliminado correctamente");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error al eliminar viaje: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}