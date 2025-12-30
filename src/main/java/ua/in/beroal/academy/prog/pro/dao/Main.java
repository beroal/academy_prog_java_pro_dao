package ua.in.beroal.academy.prog.pro.dao;

import academy.prog.shared.ConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 0. На основе JDBC + AbstractDAO: Спроектировать базу "Квартиры". Каждая запись в базе содержит данные о квартире
 * (район, адрес, площадь, кол. комнат, цена). Сделать возможность выборки квартир из базы по параметрам:
 * <ol>
 * <li>Цена от Х до У</li>
 * <li>Площадь более Х</li>
 * </ol>
 */
public class Main {

    public static void main(String[] args) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            ApartmentDAO dao = new ApartmentDAO(conn);
            dao.createTable(Apartment.class);
            dao.add(new Apartment("North", "1st street, 67", 45.3, 1, 600_000_00));
            dao.add(new Apartment("North", "1st street, 2", 58.2, 2, 800_000_00));
            dao.add(new Apartment("South", "2nd street, 38", 78.7, 3, 1100_000_00));
            dao.add(new Apartment("South", "3rd street, 7", 103.67, 4, 1600_000_00));

            System.out.println("all:");
            for (Apartment apartment : dao.getAll(Apartment.class)) {
                System.out.println(apartment);
            }
            System.out.println();

            List<Apartment> apartments = dao.getWhereArea(58);

            System.out.println("area:");
            for (Apartment apartment : apartments) {
                System.out.println(apartment);
            }
            System.out.println();

            apartments.get(1).setPrice(1190_000_00);
            dao.update(apartments.get(1));
            dao.delete(apartments.get(2));

            System.out.println("price:");
            for (Apartment apartment : dao.getWherePrice(700_000_00, 1100_000_00)) {
                System.out.println(apartment);
            }
            System.out.println();
        }
    }

}
