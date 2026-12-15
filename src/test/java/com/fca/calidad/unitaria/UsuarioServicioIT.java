package com.fca.calidad.unitaria;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.DefaultDatabaseTester;
import org.dbunit.IDatabaseTester;
import org.dbunit.PropertiesBasedJdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.DatabaseConnection;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.filter.DefaultColumnFilter;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.operation.DatabaseOperation;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

public class UsuarioServicioIT extends DBTestCase {

    private static final String JDBC_URL =
            "jdbc:mysql://localhost:3307/calidadSoftware2024?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "123456";

    private Connection servicioConnection;
    private UsuarioServicio servicio;

    public UsuarioServicioIT() {
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS, "com.mysql.cj.jdbc.Driver");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL, JDBC_URL);
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, DB_USER);
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, DB_PASS);
    }

    @Override
    protected IDatabaseTester newDatabaseTester() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection dbUnitConn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
        DatabaseConnection dbConn = new DatabaseConnection(dbUnitConn);
        dbConn.getConfig().setProperty(
                DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        return new DefaultDatabaseTester(dbConn);
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        InputStream is = getClass().getClassLoader().getResourceAsStream("dbunit/datasetInicial.xml");
        return new FlatXmlDataSetBuilder().build(is);
    }

    @Override
    protected DatabaseOperation getSetUpOperation() {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() {
        return DatabaseOperation.NONE;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        Class.forName("com.mysql.cj.jdbc.Driver");
        servicioConnection = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
        try (Statement st = servicioConnection.createStatement()) {
            st.execute("ALTER TABLE Usuario AUTO_INCREMENT = 3");
        }
        servicio = new UsuarioServicio(new DAOUsuarioMySQL(servicioConnection));
    }

    @Override
    protected void tearDown() throws Exception {
        try {
            super.tearDown();
        } finally {
            if (servicioConnection != null && !servicioConnection.isClosed()) {
                servicioConnection.close();
            }
        }
    }

    private IDataSet cargarXml(String rutaClasspath) throws Exception {
        InputStream is = getClass().getClassLoader().getResourceAsStream(rutaClasspath);
        return new FlatXmlDataSetBuilder().build(is);
    }

    private void compararTablaConXml(String rutaXmlEsperado) throws Exception {
        IDatabaseConnection dbConn = getConnection();
        IDataSet actualDataSet = dbConn.createDataSet(new String[]{"Usuario"});
        ITable actualTable = DefaultColumnFilter.excludedColumnsTable(
                actualDataSet.getTable("Usuario"), new String[]{"id"});

        IDataSet expectedDataSet = cargarXml(rutaXmlEsperado);
        ITable expectedTable = DefaultColumnFilter.excludedColumnsTable(
                expectedDataSet.getTable("Usuario"), new String[]{"id"});

        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 1. Crear un usuario : comparando xml
    public void testCrearUsuarioXml() throws Exception {
        servicio.createUser("Luis Garcia", "luis@example.com", "claveNueva1");

        compararTablaConXml("dbunit/crearUsuarioEsperado.xml");
    }

    // 2. Borrar usuario
    public void testBorrarUsuarioXml() throws Exception {
        Usuario existente = servicio.findUserByEmail("ana@example.com");
        assertNotNull(existente);

        servicio.deleteUser(existente.getId());

        compararTablaConXml("dbunit/borrarUsuarioEsperado.xml");
    }

    // 3. Actualizar password
    public void testActualizarPasswordXml() throws Exception {
        Usuario existente = servicio.findUserByEmail("ana@example.com");
        assertNotNull(existente);

        Usuario cambios = new Usuario(
                existente.getNombre(), existente.getEmail(), "nuevaClave99", existente.getId());
        servicio.updateUser(cambios);

        compararTablaConXml("dbunit/actualizarPasswordEsperado.xml");
    }

    // 4. Buscar por email
    public void testBuscarPorEmailXml() throws Exception {
        Usuario encontrado = servicio.findUserByEmail("ana@example.com");
        assertNotNull(encontrado);

        IDataSet esperado = cargarXml("dbunit/buscarPorEmailEsperado.xml");
        ITable tablaEsperada = DefaultColumnFilter.excludedColumnsTable(
                esperado.getTable("Usuario"), new String[]{"id"});
        assertEquals(tablaEsperada.getValue(0, "nombre"), encontrado.getNombre());
        assertEquals(tablaEsperada.getValue(0, "email"), encontrado.getEmail());
        assertEquals(tablaEsperada.getValue(0, "password"), encontrado.getPassword());
    }

    // 5. Buscar todos
    public void testBuscarTodosXml() throws Exception {
        List<Usuario> usuarios = servicio.findAllUsers();
        assertEquals(2, usuarios.size());

        IDataSet esperado = cargarXml("dbunit/buscarTodosEsperado.xml");
        ITable tablaEsperada = DefaultColumnFilter.excludedColumnsTable(
                esperado.getTable("Usuario"), new String[]{"id"});
        assertEquals(tablaEsperada.getRowCount(), usuarios.size());
        for (int i = 0; i < tablaEsperada.getRowCount(); i++) {
            assertEquals(tablaEsperada.getValue(i, "nombre"), usuarios.get(i).getNombre());
            assertEquals(tablaEsperada.getValue(i, "email"), usuarios.get(i).getEmail());
            assertEquals(tablaEsperada.getValue(i, "password"), usuarios.get(i).getPassword());
        }
    }
}