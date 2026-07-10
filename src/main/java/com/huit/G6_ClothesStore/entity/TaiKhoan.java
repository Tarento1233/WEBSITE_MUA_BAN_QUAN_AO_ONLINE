/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "TaiKhoan")
@NamedQueries({
    @NamedQuery(name = "TaiKhoan.findAll", query = "SELECT t FROM TaiKhoan t"),
    @NamedQuery(name = "TaiKhoan.findByMatk", query = "SELECT t FROM TaiKhoan t WHERE t.matk = :matk"),
    @NamedQuery(name = "TaiKhoan.findByTenkh", query = "SELECT t FROM TaiKhoan t WHERE t.tenkh = :tenkh"),
    @NamedQuery(name = "TaiKhoan.findByGioitinh", query = "SELECT t FROM TaiKhoan t WHERE t.gioitinh = :gioitinh"),
    @NamedQuery(name = "TaiKhoan.findByNgaysinh", query = "SELECT t FROM TaiKhoan t WHERE t.ngaysinh = :ngaysinh"),
    @NamedQuery(name = "TaiKhoan.findByEmail", query = "SELECT t FROM TaiKhoan t WHERE t.email = :email"),
    @NamedQuery(name = "TaiKhoan.findByMatkhau", query = "SELECT t FROM TaiKhoan t WHERE t.matkhau = :matkhau"),
    @NamedQuery(name = "TaiKhoan.findByAnhdaidien", query = "SELECT t FROM TaiKhoan t WHERE t.anhdaidien = :anhdaidien"),
    @NamedQuery(name = "TaiKhoan.findBySdt", query = "SELECT t FROM TaiKhoan t WHERE t.sdt = :sdt"),
    @NamedQuery(name = "TaiKhoan.findByDiachi", query = "SELECT t FROM TaiKhoan t WHERE t.diachi = :diachi")})
public class TaiKhoan implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "matk")
    private Integer matk;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "tenkh")
    private String tenkh;
    @Size(max = 10)
    @Column(name = "gioitinh")
    private String gioitinh;
    @Column(name = "ngaysinh")
    @Temporal(TemporalType.TIMESTAMP)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date ngaysinh;
    // @Pattern(regexp="[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?", message="Invalid email")//if the field contains email address consider using this annotation to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "email")
    private String email;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "matkhau")
    private String matkhau;
    @Size(max = 200)
    @Column(name = "anhdaidien")
    private String anhdaidien;
    @Size(max = 12)
    @Column(name = "sdt")
    private String sdt;
    @Size(max = 100)
    @Column(name = "diachi")
    private String diachi;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "matk")
    private Collection<HoaDon> hoaDonCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "taiKhoan")
    private Collection<BinhLuan> binhLuanCollection;
    @JoinColumn(name = "maquyen", referencedColumnName = "maquyen")
    @ManyToOne
    private Quyen maquyen;

    public TaiKhoan() {
    }

    public TaiKhoan(Integer matk) {
        this.matk = matk;
    }

    public TaiKhoan(Integer matk, String tenkh, String email, String matkhau) {
        this.matk = matk;
        this.tenkh = tenkh;
        this.email = email;
        this.matkhau = matkhau;
    }

    public Integer getMatk() {
        return matk;
    }

    public void setMatk(Integer matk) {
        this.matk = matk;
    }

    public String getTenkh() {
        return tenkh;
    }

    public void setTenkh(String tenkh) {
        this.tenkh = tenkh;
    }

    public String getGioitinh() {
        return gioitinh;
    }

    public void setGioitinh(String gioitinh) {
        this.gioitinh = gioitinh;
    }

    public Date getNgaysinh() {
        return ngaysinh;
    }

    public void setNgaysinh(Date ngaysinh) {
        this.ngaysinh = ngaysinh;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMatkhau() {
        return matkhau;
    }

    public void setMatkhau(String matkhau) {
        this.matkhau = matkhau;
    }

    public String getAnhdaidien() {
        return anhdaidien;
    }

    public void setAnhdaidien(String anhdaidien) {
        this.anhdaidien = anhdaidien;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getDiachi() {
        return diachi;
    }

    public void setDiachi(String diachi) {
        this.diachi = diachi;
    }

    public Collection<HoaDon> getHoaDonCollection() {
        return hoaDonCollection;
    }

    public void setHoaDonCollection(Collection<HoaDon> hoaDonCollection) {
        this.hoaDonCollection = hoaDonCollection;
    }

    public Collection<BinhLuan> getBinhLuanCollection() {
        return binhLuanCollection;
    }

    public void setBinhLuanCollection(Collection<BinhLuan> binhLuanCollection) {
        this.binhLuanCollection = binhLuanCollection;
    }

    public Quyen getMaquyen() {
        return maquyen;
    }

    public void setMaquyen(Quyen maquyen) {
        this.maquyen = maquyen;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (matk != null ? matk.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TaiKhoan)) {
            return false;
        }
        TaiKhoan other = (TaiKhoan) object;
        if ((this.matk == null && other.matk != null) || (this.matk != null && !this.matk.equals(other.matk))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.TaiKhoan[ matk=" + matk + " ]";
    }
    
}
