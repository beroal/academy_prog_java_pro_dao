package ua.in.beroal.academy.prog.pro.dao;

import academy.prog.shared.Id;

public class Apartment {

    @Id
    private int id;

    private String district;
    private String address;

    /**
     * In m^2.
     */
    private double area;
    private int roomN;

    /**
     * In UAH kopeck.
     */
    private long price;

    public Apartment() {
    }

    public Apartment(String district, String address, double area, int roomN, long price) {
        this.district = district;
        this.address = address;
        this.area = area;
        this.roomN = roomN;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public int getRoomN() {
        return roomN;
    }

    public void setRoomN(int roomN) {
        this.roomN = roomN;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Apartment{"
                + "id=" + id
                + ", district=" + district
                + ", address=" + address
                + ", area=" + area
                + ", roomN=" + roomN
                + ", price=" + price
                + '}';
    }

}
