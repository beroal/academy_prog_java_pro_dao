package ua.in.beroal.academy.prog.pro.dao;

import academy.prog.case2.AbstractDAO;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public class ApartmentDAO extends AbstractDAO<Apartment> {

    public ApartmentDAO(Connection conn) {
        super(conn, "apartment");
    }

    private List<Apartment> getWhereThis(Optional<String> cond) {
        return getWhere(Apartment.class, cond);
    }

    /**
     *
     * @param from inclusive
     * @param to inclusive
     * @return
     */
    public List<Apartment> getWherePrice(long from, long to) {
        return getWhereThis(Optional.of(from + " <= price AND price <= " + to));
    }

    /**
     *
     * @param from inclusive
     * @return
     */
    public List<Apartment> getWhereArea(double from) {
        return getWhereThis(Optional.of(from + " <= area"));
    }

}
