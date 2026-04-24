/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package transportec;

/**
 *
 * @author franc
 */
import java.sql.*;
import javax.swing.*;

public class DatabaseManager {
   
    private static final String DB_URL =
    "jdbc:sqlite:" + System.getProperty("user.home") + "/transportec.db";

    private static Connection connection = null;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Para JDK 25, el driver se carga automáticamente
                System.out.println("Intentando conectar a: " + DB_URL);
                connection = DriverManager.getConnection(DB_URL);
                
                
                try (Statement stmt = connection.createStatement()) {
                    
                    stmt.execute("PRAGMA foreign_keys = ON");
                    
                    stmt.execute("PRAGMA journal_mode = WAL");
                }
                
                connection.setAutoCommit(false);
                System.out.println(" Conexión SQLite establecida ");
                
            } catch (SQLException e) {
                System.err.println(" Error de conexión SQLite: " + e.getMessage());
                System.err.println("Detalles del error:");
                e.printStackTrace();
                
                
                mostrarDiagnostico();
                
                throw new SQLException("No se pudo conectar a la base de datos. " +
                    "Verifica que el driver SQLite esté correctamente instalado.", e);
            }
        }
        return connection;
    }
    
    private static void mostrarDiagnostico() {
        try {
            System.out.println("\n=== DIAGNÓSTICO DE DRIVERS ===");
            
            // Listar todos los drivers disponibles
            System.out.println("Drivers JDBC registrados:");
            java.util.Enumeration<Driver> drivers = DriverManager.getDrivers();
            int count = 0;
            while (drivers.hasMoreElements()) {
                Driver driver = drivers.nextElement();
                System.out.println("  " + (++count) + ". " + driver.getClass().getName());
            }
            
            if (count == 0) {
                System.out.println("  ⚠️ No hay drivers JDBC registrados");
                System.out.println("  Verifica que el JAR esté en el classpath");
            }
            
            System.out.println("\nVersión Java: " + System.getProperty("java.version"));
            System.out.println("Classpath: " + System.getProperty("java.class.path"));
            
        } catch (Exception e) {
            System.err.println("Error en diagnóstico: " + e.getMessage());
        }
    }
    
    public static void initDatabase() {
        System.out.println("Inicializando base de datos...");
        System.out.println("⚠️ initDatabase() EJECUTADO");

        
        try {
            // Primero intentar cargar el driver explícitamente
            try {
                Class.forName("org.sqlite.JDBC");
                System.out.println("Driver SQLite cargado exitosamente");
            } catch (ClassNotFoundException e) {
                System.err.println("⚠️ No se pudo cargar el driver Class.forName");
                System.err.println("Intentando conexión directa...");
            }
            
            // Crear conexión
            Connection conn = getConnection();
            
            try (Statement stmt = conn.createStatement()) {
                System.out.println("Creando tablas...");
                
               
                // TABLA USUARIOS 
                
                
                stmt.execute("CREATE TABLE IF NOT EXISTS usuarios (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre TEXT UNIQUE NOT NULL, " +  // CAMBIADO: nombre_usuario → nombre
                    "contrasena TEXT NOT NULL, " +
                    "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                System.out.println("✅ Tabla 'usuarios' creada/actualizada");
                
               
                // TABLA UNIDADES
                
                
                stmt.execute("CREATE TABLE IF NOT EXISTS unidades_transporte (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre TEXT NOT NULL, " +
                    "placa TEXT UNIQUE NOT NULL, " +
                    "serie TEXT NOT NULL, " +
                    "imagen_path1 TEXT, " +
                    "imagen_path2 TEXT, " +
                    "afinacion_mayor TEXT, " +
                    "afinacion_menor TEXT, " +
                    "vida_llantas TEXT, " +
                    "vida_luces TEXT, " +
                    "verificacion TEXT, " +
                    "seguro TEXT, " +
                    "fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                System.out.println("✅ Tabla 'unidades_transporte' creada/actualizada");
                
                
                // TABLA VIAJES 
                
               
                stmt.execute("CREATE TABLE IF NOT EXISTS viajes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "placa_unidad TEXT NOT NULL, " +  // CAMBIADO: unidad_id → placa_unidad
                    "ciudad TEXT NOT NULL, " +
                    "kilometros REAL NOT NULL, " +
                    "gasolina REAL NOT NULL, " +
                    "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (placa_unidad) REFERENCES unidades_transporte(placa) ON DELETE CASCADE)");
                System.out.println("✅ Tabla 'viajes' creada/actualizada");
                
                
                // TABLA ALERTAS 
                
                stmt.execute("CREATE TABLE IF NOT EXISTS alertas (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "placa_unidad TEXT NOT NULL, " +
                    "tipo_alerta TEXT NOT NULL, " +  // mantenimiento, viaje, general
                    "descripcion TEXT NOT NULL, " +
                    "fecha_deteccion TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "fecha_resolucion TIMESTAMP, " +
                    "resuelta INTEGER DEFAULT 0, " +  // 0 = no, 1 = sí
                    "FOREIGN KEY (placa_unidad) REFERENCES unidades_transporte(placa) ON DELETE CASCADE)");
                System.out.println("✅ Tabla 'alertas' creada/actualizada");
                
               
                // TABLA MANTENIMIENTO
                
                stmt.execute("CREATE TABLE IF NOT EXISTS mantenimiento_historial (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "placa_unidad TEXT NOT NULL, " +
                    "tipo_mantenimiento TEXT NOT NULL, " +  // afinacion_mayor, afinacion_menor, etc.
                    "descripcion TEXT NOT NULL, " +
                    "fecha_realizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "costo REAL, " +
                    "realizado_por TEXT, " +
                    "FOREIGN KEY (placa_unidad) REFERENCES unidades_transporte(placa) ON DELETE CASCADE)");
                System.out.println("✅ Tabla 'mantenimiento_historial' creada/actualizada");
                
                
                // TABLA ESTADISTICAS 
                
                stmt.execute("CREATE TABLE IF NOT EXISTS estadisticas (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "placa_unidad TEXT NOT NULL, " +
                    "total_kilometros REAL DEFAULT 0, " +
                    "total_gasolina REAL DEFAULT 0, " +
                    "total_viajes INTEGER DEFAULT 0, " +
                    "ultimo_viaje TIMESTAMP, " +
                    "fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (placa_unidad) REFERENCES unidades_transporte(placa) ON DELETE CASCADE)");
                System.out.println("✅ Tabla 'estadisticas' creada/actualizada");
                
                conn.commit();
                System.out.println("✅ Base de datos inicializada exitosamente");
                
                // Verificar que las tablas se crearon
                verificarTablas(conn);
                
                // Insertar usuario admin por defecto si no existe
                insertarUsuarioAdmin(conn);
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error crítico al inicializar BD: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(null,
                "<html><b>Error de Base de Datos</b><br><br>" +
                "Mensaje: " + e.getMessage() + "<br><br>" +
                "La aplicación continuará en modo local.</html>",
                "Error de Sistema", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private static void verificarTablas(Connection conn) throws SQLException {
        System.out.println("\n=== VERIFICACIÓN DE TABLAS ===");
        String[] tablas = {"usuarios", "unidades_transporte", "viajes", "alertas", "mantenimiento_historial", "estadisticas"};
        
        for (String tabla : tablas) {
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) as count FROM sqlite_master WHERE type='table' AND name='" + tabla + "'")) {
                
                if (rs.next() && rs.getInt("count") > 0) {
                    System.out.println("✅ Tabla '" + tabla + "' existe");
                } else {
                    System.out.println("❌ Tabla '" + tabla + "' NO existe");
                }
            }
        }
    }
    
    private static void insertarUsuarioAdmin(Connection conn) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "SELECT COUNT(*) as count FROM usuarios WHERE nombre = ?")) {
            pstmt.setString(1, "admin");
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next() && rs.getInt("count") == 0) {
                // Insertar usuario admin por defecto
                try (PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO usuarios (nombre, contrasena) VALUES (?, ?)")) {
                    insertStmt.setString(1, "admin");
                    insertStmt.setString(2, "admin123");
                    insertStmt.executeUpdate();
                    System.out.println("✅ Usuario 'admin' creado (contraseña: admin123)");
                }
            }
        }
    }
    
    // ===========================================
    // MÉTODOS PARA USUARIOS
    // ===========================================
    public static boolean existeUsuario(String nombre) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM usuarios WHERE nombre = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, nombre);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt("count") > 0;
        }
    }
    
    public static boolean validarUsuario(String nombre, String contrasena) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM usuarios WHERE nombre = ? AND contrasena = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, nombre);
            pstmt.setString(2, contrasena);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt("count") > 0;
        }
    }
    
    public static void registrarUsuario(String nombre, String contrasena) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, contrasena) VALUES (?, ?)";
        ejecutarUpdate(sql, nombre, contrasena);
    }
    
    
    // MÉTODOS PARA UNIDADES
    
    public static boolean existeUnidad(String placa) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM unidades_transporte WHERE placa = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, placa);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt("count") > 0;
        }
    }
    
    public static ResultSet obtenerUnidadPorPlaca(String placa) throws SQLException {
        String sql = "SELECT * FROM unidades_transporte WHERE placa = ?";
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, placa);
        return pstmt.executeQuery();
    }
    
    public static ResultSet obtenerTodasUnidades() throws SQLException {
        String sql = "SELECT * FROM unidades_transporte ORDER BY nombre";
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        return pstmt.executeQuery();
    }
    
    public static int insertarUnidad(UnidadTransporte unidad) throws SQLException {
        String sql = "INSERT INTO unidades_transporte (nombre, placa, serie, imagen_path1, imagen_path2, " +
                    "afinacion_mayor, afinacion_menor, vida_llantas, vida_luces, verificacion, seguro) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return ejecutarUpdate(sql, 
            unidad.nombre, unidad.placa, unidad.serie, 
            unidad.imagenPath1, unidad.imagenPath2,
            unidad.afinacionMayor, unidad.afinacionMenor, 
            unidad.vidaLlantas, unidad.vidaLuces,
            unidad.verificacion, unidad.seguro);
    }
    
    public static int actualizarUnidad(UnidadTransporte unidad) throws SQLException {
        String sql = "UPDATE unidades_transporte SET nombre = ?, serie = ?, imagen_path1 = ?, " +
                    "imagen_path2 = ?, afinacion_mayor = ?, afinacion_menor = ?, " +
                    "vida_llantas = ?, vida_luces = ?, verificacion = ?, seguro = ? " +
                    "WHERE placa = ?";
        return ejecutarUpdate(sql,
            unidad.nombre, unidad.serie, unidad.imagenPath1, unidad.imagenPath2,
            unidad.afinacionMayor, unidad.afinacionMenor, unidad.vidaLlantas,
            unidad.vidaLuces, unidad.verificacion, unidad.seguro, unidad.placa);
    }
    
    public static int eliminarUnidad(String placa) throws SQLException {
        String sql = "DELETE FROM unidades_transporte WHERE placa = ?";
        return ejecutarUpdate(sql, placa);
    }
    
    // ===========================================
    // MÉTODOS PARA VIAJES (MODIFICADOS)
    // ===========================================
    public static int insertarViaje(String placaUnidad, String ciudad, double kilometros, double gasolina) throws SQLException {
        String sql = "INSERT INTO viajes (placa_unidad, ciudad, kilometros, gasolina) VALUES (?, ?, ?, ?)";
        return ejecutarUpdate(sql, placaUnidad, ciudad, kilometros, gasolina);
    }
    
    public static ResultSet obtenerViajesPorUnidad(String placaUnidad) throws SQLException {
        String sql = "SELECT id, ciudad, kilometros, gasolina, fecha FROM viajes WHERE placa_unidad = ? ORDER BY fecha DESC";
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, placaUnidad);
        return pstmt.executeQuery();
    }
    
    public static void eliminarViajePorId(int idViaje) throws SQLException {
        String sql = "DELETE FROM viajes WHERE id = ?"; // 👈 CAMBIADO: id_viaje → id
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idViaje);
            ps.executeUpdate();
            getConnection().commit();
        }
    }
    
    public static double obtenerTotalKilometros(String placaUnidad) throws SQLException {
        String sql = "SELECT SUM(kilometros) as total FROM viajes WHERE placa_unidad = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, placaUnidad);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getDouble("total") : 0.0;
        }
    }
    
    // ===========================================
    // MÉTODOS PARA ALERTAS
    // ===========================================
    public static int registrarAlerta(String placaUnidad, String tipo, String descripcion) throws SQLException {
        String sql = "INSERT INTO alertas (placa_unidad, tipo_alerta, descripcion) VALUES (?, ?, ?)";
        return ejecutarUpdate(sql, placaUnidad, tipo, descripcion);
    }
    
    public static ResultSet obtenerAlertasActivas(String placaUnidad) throws SQLException {
        String sql = "SELECT * FROM alertas WHERE placa_unidad = ? AND resuelta = 0 ORDER BY fecha_deteccion DESC";
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, placaUnidad);
        return pstmt.executeQuery();
    }
    
    // ===========================================
    // MÉTODOS GENERALES
    // ===========================================
    public static int ejecutarUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            int result = pstmt.executeUpdate();
            getConnection().commit();
            return result;
        } catch (SQLException e) {
            try {
                getConnection().rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error en rollback: " + rollbackEx.getMessage());
            }
            throw e;
        }
    }
    
    public static ResultSet ejecutarQuery(String sql, Object... params) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        return pstmt.executeQuery();
    }
    
    // ===========================================
    // MÉTODOS DE ESTADÍSTICAS
    // ===========================================
    public static void actualizarEstadisticasUnidad(String placaUnidad) throws SQLException {
        String sql = "INSERT OR REPLACE INTO estadisticas (placa_unidad, total_kilometros, total_gasolina, total_viajes, ultimo_viaje) " +
                    "VALUES (?, " +
                    "(SELECT COALESCE(SUM(kilometros), 0) FROM viajes WHERE placa_unidad = ?), " +
                    "(SELECT COALESCE(SUM(gasolina), 0) FROM viajes WHERE placa_unidad = ?), " +
                    "(SELECT COUNT(*) FROM viajes WHERE placa_unidad = ?), " +
                    "(SELECT MAX(fecha) FROM viajes WHERE placa_unidad = ?))";
        ejecutarUpdate(sql, placaUnidad, placaUnidad, placaUnidad, placaUnidad, placaUnidad);
    }
    
    public static ResultSet obtenerEstadisticasGenerales() throws SQLException {
        String sql = "SELECT " +
                    "COUNT(DISTINCT placa_unidad) as total_unidades, " +
                    "SUM(total_kilometros) as kilometros_totales, " +
                    "SUM(total_gasolina) as gasolina_total, " +
                    "SUM(total_viajes) as viajes_totales " +
                    "FROM estadisticas";
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        return pstmt.executeQuery();
    }
    
    // Cerrar conexión
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexión cerrada correctamente");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }
}