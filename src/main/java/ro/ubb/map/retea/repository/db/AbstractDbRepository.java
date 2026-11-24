package ro.ubb.map.retea.repository.db;

import ro.ubb.map.retea.domain.Entity;
import ro.ubb.map.retea.exceptions.RepositoryException;
import ro.ubb.map.retea.repository.Repository;
import ro.ubb.map.retea.validators.Validator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Common part of the JDBC repositories: the connection settings, opening a connection and converting
 * {@link SQLException} to {@link RepositoryException}. No connection is kept in a field: every operation
 * opens its own connection in a try-with-resources block.
 *
 * @param <ID> the type of the id
 * @param <E>  the type of the entity
 */
abstract class AbstractDbRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {
    protected final Validator<E> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Stores the settings; it does not open any connection.
     *
     * @param validator the validator applied on save and update
     * @param url       the JDBC url (db.url)
     * @param user      the database user (db.user)
     * @param password  the database password (db.password)
     */
    protected AbstractDbRepository(Validator<E> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Opens a new connection; the caller closes it.
     *
     * @return a new connection
     * @throws SQLException if the connection cannot be opened
     */
    protected Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Wraps a database error; the message depends on the SQLState (see {@link SqlStateMessages}).
     *
     * @param e the database error
     * @return the exception to throw, having {@code e} as cause
     */
    protected static RepositoryException wrap(SQLException e) {
        return new RepositoryException(SqlStateMessages.toMessage(e.getSQLState(), e.getMessage()), e);
    }

    /**
     * Checks that an argument is not null.
     *
     * @param value   the argument
     * @param message the message of the exception
     * @throws IllegalArgumentException if the argument is null
     */
    protected static void requireNonNull(Object value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /** Converts the current row of a {@link ResultSet} to an object. */
    @FunctionalInterface
    protected interface RowMapper<T> {
        /**
         * Converts the current row; it must not call {@code rs.next()}.
         *
         * @param rs the result set, positioned on a row
         * @return the object built from the row
         * @throws SQLException if a column cannot be read
         */
        T map(ResultSet rs) throws SQLException;
    }

    /**
     * Reads the whole result set into a new list. A page must be fully read before its connection is
     * closed, so it never holds a cursor. A {@link ResultSet} can only be traversed with {@code next()},
     * so this is the one loop shared by the paged queries.
     *
     * @param rs     the result set, before its first row
     * @param mapper converts a row to an object
     * @param <T>    the type of the objects
     * @return the objects, in the order of the rows
     * @throws SQLException if a row cannot be read
     */
    protected static <T> List<T> readAll(ResultSet rs, RowMapper<T> mapper) throws SQLException {
        List<T> rows = new ArrayList<>();
        while (rs.next()) {
            rows.add(mapper.map(rs));
        }
        return rows;
    }

    /**
     * Runs a {@code SELECT count(*)} statement that is already prepared and has all its parameters set.
     *
     * @param ps the prepared statement; the caller closes it
     * @return the counted number, as an int
     * @throws SQLException if the statement fails
     */
    protected static int readCount(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            rs.next();
            return Math.toIntExact(rs.getLong(1));
        }
    }
}
