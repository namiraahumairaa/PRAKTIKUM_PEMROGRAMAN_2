package Modul_7.model;

public class Pelanggan {
    private int pelangganId;
    private String nama;
    private String email;
    private String telepon;

    public Pelanggan(int pelangganId, String nama, String email, String telepon) {
        this.pelangganId = pelangganId;
        this.nama = nama;
        this.email = email;
        this.telepon = telepon;
    }

    public Pelanggan(String nama, String email, String telepon) {
        this(0, nama, email, telepon);
    }

    public int getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(int pelangganId) {
        this.pelangganId = pelangganId;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pelanggan)) {
            return false;
        }
        return pelangganId == ((Pelanggan) o).pelangganId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(pelangganId);
    }

    @Override
    public String toString() {
        return nama;
    }
}