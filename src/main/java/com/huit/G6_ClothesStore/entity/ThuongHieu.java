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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Collection;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "ThuongHieu")
@NamedQueries({
    @NamedQuery(name = "ThuongHieu.findAll", query = "SELECT t FROM ThuongHieu t"),
    @NamedQuery(name = "ThuongHieu.findByMath", query = "SELECT t FROM ThuongHieu t WHERE t.math = :math"),
    @NamedQuery(name = "ThuongHieu.findByTenth", query = "SELECT t FROM ThuongHieu t WHERE t.tenth = :tenth")})
public class ThuongHieu implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "math")
    private Integer math;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "tenth")
    private String tenth;
    @OneToMany(mappedBy = "math")
    private Collection<SanPham> sanPhamCollection;

    public ThuongHieu() {
    }

    public ThuongHieu(Integer math) {
        this.math = math;
    }

    public ThuongHieu(Integer math, String tenth) {
        this.math = math;
        this.tenth = tenth;
    }

    public Integer getMath() {
        return math;
    }

    public void setMath(Integer math) {
        this.math = math;
    }

    public String getTenth() {
        return tenth;
    }

    public void setTenth(String tenth) {
        this.tenth = tenth;
    }

    public Collection<SanPham> getSanPhamCollection() {
        return sanPhamCollection;
    }

    public void setSanPhamCollection(Collection<SanPham> sanPhamCollection) {
        this.sanPhamCollection = sanPhamCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (math != null ? math.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ThuongHieu)) {
            return false;
        }
        ThuongHieu other = (ThuongHieu) object;
        if ((this.math == null && other.math != null) || (this.math != null && !this.math.equals(other.math))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.ThuongHieu[ math=" + math + " ]";
    }
    
}
