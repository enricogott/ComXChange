package it.unipd.dei.webapp.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstract class for servlets that need to access a database.
 * Provides methods for initializing and accessing a connection pool.
 */

public abstract class AbstractDatabaseServlet extends HttpServlet  {

    /**
     * A LOGGER available for all the subclasses.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractDatabaseServlet.class);

    /**
     * The connection pool to the database, that will be created by Tomcat
     */
    private DataSource ds_pool;

    /**
     * Gets the pool of connection
     *
     * @param config a {@code ServletConfig} object containing the servlet's configuration and initialization
     *               parameters.
     *
     * @throws ServletException if an exception has occurred that interferes with the servlet's normal operation
     */
    public void init(ServletConfig config) throws ServletException {

        // the JNDI lookup context
        InitialContext context;

        try {
            context = new InitialContext();
            ds_pool = (DataSource) context.lookup("java:/comp/env/jdbc/appdb");

            LOGGER.info("Connection pool to the database pool successfully acquired.");
        } catch (NamingException e) {
            ds_pool = null;

            LOGGER.error("Unable to get the connection pool to the database.", e);

            throw new ServletException("Unable to get the connection pool to the database", e);
        }
    }

    /**
     * Releases the Datasource acquired for managing the connection pool to the database.
     */
    public void destroy() {
        ds_pool = null;
        LOGGER.info("Connection pool to the database pool successfully released.");
    }

    /**
     * Returns a connection to access the database.
     *
     * @return a  connection to access the database
     *
     * @throws java.sql.SQLException if anything goes wrong in obtaining the connection.
     */
    protected final Connection getConnection() throws SQLException {
        try {
            return ds_pool.getConnection();
        } catch (final SQLException e) {
            LOGGER.error("Unable to acquire the connection from the pool.", e);
            throw e;
        }
    }

}


