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
@Table(name = "NhaCungCap")
@NamedQueries({
    @NamedQuery(name = "NhaCungCap.findAll", query = "SELECT n FROM NhaCungCap n"),
    @NamedQuery(name = "NhaCungCap.findByMancc", query = "SELECT n FROM NhaCungCap n WHERE n.mancc = :mancc"),
    @NamedQuery(name = "NhaCungCap.findByTenncc", query = "SELECT n FROM NhaCungCap n WHERE n.tenncc = :tenncc"),
    @NamedQuery(name = "NhaCungCap.findByEmail", query = "SELECT n FROM NhaCungCap n WHERE n.email = :email"),
    @NamedQuery(name = "NhaCungCap.findByDiachi", query = "SELECT n FROM NhaCungCap n WHERE n.diachi = :diachi"),
    @NamedQuery(name = "NhaCungCap.findBySdt", query = "SELECT n FROM NhaCungCap n WHERE n.sdt = :sdt")})
public class NhaCungCap implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "mancc")
    private Integer mancc;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "tenncc")
    private String tenncc;
    // @Pattern(regexp="[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?", message="Invalid email")//if the field contains email address consider using this annotation to enforce field validation
    @Size(max = 50)
    @Column(name = "email")
    private String email;
    @Size(max = 50)
    @Column(name = "diachi")
    private String diachi;
    @Size(max = 12)
    @Column(name = "sdt")
    private String sdt;
    @OneToMany(mappedBy = "mancc")
    private Collection<SanPham> sanPhamCollection;

    public NhaCungCap() {
    }

    public NhaCungCap(Integer mancc) {
        this.mancc = mancc;
    }

    public NhaCungCap(Integer mancc, String tenncc) {
        this.mancc = mancc;
        this.tenncc = tenncc;
    }

    public Integer getMancc() {
        return mancc;
    }

    public void setMancc(Integer mancc) {
        this.mancc = mancc;
    }

    public String getTenncc() {
        return tenncc;
    }

    public void setTenncc(String tenncc) {
        this.tenncc = tenncc;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiachi() {
        return diachi;
    }

    public void setDiachi(String diachi) {
        this.diachi = diachi;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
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
        hash += (mancc != null ? mancc.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof NhaCungCap)) {
            return false;
        }
        NhaCungCap other = (NhaCungCap) object;
        if ((this.mancc == null && other.mancc != null) || (this.mancc != null && !this.mancc.equals(other.mancc))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.NhaCungCap[ mancc=" + mancc + " ]";
    }
    
}
