/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "GiamGia")
@NamedQueries({
    @NamedQuery(name = "GiamGia.findAll", query = "SELECT g FROM GiamGia g"),
    @NamedQuery(name = "GiamGia.findByMagg", query = "SELECT g FROM GiamGia g WHERE g.magg = :magg"),
    @NamedQuery(name = "GiamGia.findByMucgiam", query = "SELECT g FROM GiamGia g WHERE g.mucgiam = :mucgiam"),
    @NamedQuery(name = "GiamGia.findByNgaybd", query = "SELECT g FROM GiamGia g WHERE g.ngaybd = :ngaybd"),
    @NamedQuery(name = "GiamGia.findByNgaykt", query = "SELECT g FROM GiamGia g WHERE g.ngaykt = :ngaykt")})
public class GiamGia implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "magg")
    private Integer magg;
    @Column(name = "mucgiam")
    private Integer mucgiam;
    @Column(name = "ngaybd")
    @Temporal(TemporalType.TIMESTAMP)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date ngaybd;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "ngaykt")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngaykt;
    @OneToMany(mappedBy = "magg")
    private Collection<HoaDon> hoaDonCollection;

    public GiamGia() {
    }

    public GiamGia(Integer magg) {
        this.magg = magg;
    }

    public Integer getMagg() {
        return magg;
    }

    public void setMagg(Integer magg) {
        this.magg = magg;
    }

    public Integer getMucgiam() {
        return mucgiam;
    }

    public void setMucgiam(Integer mucgiam) {
        this.mucgiam = mucgiam;
    }

    public Date getNgaybd() {
        return ngaybd;
    }

    public void setNgaybd(Date ngaybd) {
        this.ngaybd = ngaybd;
    }

    public Date getNgaykt() {
        return ngaykt;
    }

    public void setNgaykt(Date ngaykt) {
        this.ngaykt = ngaykt;
    }

    public Collection<HoaDon> getHoaDonCollection() {
        return hoaDonCollection;
    }

    public void setHoaDonCollection(Collection<HoaDon> hoaDonCollection) {
        this.hoaDonCollection = hoaDonCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (magg != null ? magg.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof GiamGia)) {
            return false;
        }
        GiamGia other = (GiamGia) object;
        if ((this.magg == null && other.magg != null) || (this.magg != null && !this.magg.equals(other.magg))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.GiamGia[ magg=" + magg + " ]";
    }
    
}
