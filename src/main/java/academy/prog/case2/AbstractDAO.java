package academy.prog.case2;

import academy.prog.shared.Id;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractDAO<T> {

    private final Connection conn;
    private final String table;

    public AbstractDAO(Connection conn, String table) {
        this.conn = conn;
        this.table = table;
    }

    public void createTable(Class<T> cls) {
        Field[] fields = cls.getDeclaredFields();
        Field id = getPrimaryKeyField(fields);

        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE ")
                .append(table)
                .append('(');

        sql.append(id.getName())
                .append(" INT AUTO_INCREMENT PRIMARY KEY");

        for (Field f : fields) {
            if (f != id) {
                sql.append(',');
                f.setAccessible(true);
                sql.append(f.getName()).append(' ');
                Class<?> javaType = f.getType();
                final String sqlType;
                if (javaType == int.class) {
                    sqlType = "INT";
                } else if (javaType == long.class) {
                    sqlType = "BIGINT";
                } else if (javaType == double.class) {
                    sqlType = "FLOAT(53)";
                } else if (javaType == String.class) {
                    sqlType = "VARCHAR(100)";
                } else {
                    throw new RuntimeException("Wrong field type");
                }
                sql.append(sqlType);
            }
        }

        sql.append(')');

        try {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS " + table);
                st.execute(sql.toString());
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public void add(T t) {
        try {
            Field[] fields = t.getClass().getDeclaredFields();
            Field id = getPrimaryKeyField(fields);

            StringBuilder names = new StringBuilder();
            StringBuilder values = new StringBuilder();

            // insert into t (name,age) values("..",..)
            boolean isFirst = true;
            for (Field f : fields) {
                if (f != id) {
                    if (isFirst) {
                        isFirst = false;
                    } else {
                        names.append(',');
                        values.append(',');
                    }

                    f.setAccessible(true);

                    names.append(f.getName());

                    Class<?> javaType = f.getType();
                    if (javaType == int.class || javaType == long.class || javaType == double.class) {
                        values.append(f.get(t).toString());
                    } else if (javaType == String.class) {
                        /* TODO: Escape strings. */
                        values.append('"').append(f.get(t)).append('"');
                    } else {
                        throw new RuntimeException("Wrong field type");
                    }
                }
            }

            String sql = "INSERT INTO " + table + "(" + names.toString()
                    + ") VALUES (" + values.toString() + ")";

            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public void update(T t) {
        try {
            Field[] fields = t.getClass().getDeclaredFields();
            Field id = getPrimaryKeyField(fields);

            StringBuilder sb = new StringBuilder();

            boolean isFirst = true;
            for (Field f : fields) {
                if (f != id) {
                    if (isFirst) {
                        isFirst = false;
                    } else {
                        sb.append(',');
                    }

                    f.setAccessible(true);

                    sb.append(f.getName()).append(" = ");
                    Class<?> javaType = f.getType();
                    if (javaType == int.class || javaType == long.class || javaType == double.class) {
                        sb.append(f.get(t).toString());
                    } else if (javaType == String.class) {
                        /* TODO: Escape strings. */
                        sb.append('"').append(f.get(t)).append('"');
                    } else {
                        throw new RuntimeException("Wrong field type");
                    }
                }
            }

            // update t set name = "aaaa", age = "22" where id = 5
            String sql = "UPDATE " + table + " SET " + sb.toString() + " WHERE "
                    + id.getName() + " = \"" + id.get(t) + "\"";

            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public void delete(T t) {
        try {
            Field[] fields = t.getClass().getDeclaredFields();
            Field id = getPrimaryKeyField(fields);

            // delete from t where id = x
            String sql = "DELETE FROM " + table + " WHERE " + id.getName()
                    + " = \"" + id.get(t) + "\"";

            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    protected List<T> getWhere(Class<T> cls, Optional<String> cond) throws RuntimeException {
        List<T> res = new ArrayList<>();

        try {
            try (Statement st = conn.createStatement()) {
                Field[] fields = cls.getDeclaredFields();
                Field id = getPrimaryKeyField(fields);
                String where = cond.isEmpty() ? "" : " WHERE " + cond.get();
                try (ResultSet rs = st.executeQuery("SELECT * FROM " + table + where + " ORDER BY " + id.getName())) {
                    ResultSetMetaData md = rs.getMetaData();

                    while (rs.next()) {
                        T t = cls.getDeclaredConstructor().newInstance(); //!!!

                        for (int i = 1; i <= md.getColumnCount(); i++) {
                            String columnName = md.getColumnName(i);
                            Field field = cls.getDeclaredField(columnName);
                            field.setAccessible(true);

                            field.set(t, rs.getObject(columnName));
                        }

                        res.add(t);
                    }
                }
            }

            return res;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public List<T> getAll(Class<T> cls) {
        return getWhere(cls, Optional.empty());
    }

    private Field getPrimaryKeyField(Field[] fields) {
        Field result = null;

        for (Field f : fields) {
            if (f.isAnnotationPresent(Id.class)) {
                result = f;
                result.setAccessible(true);
                break;
            }
        }

        if (result == null) {
            throw new RuntimeException("No Id field found");
        }

        return result;
    }

}
