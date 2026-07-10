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
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Collection;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "size")
@NamedQueries({
    @NamedQuery(name = "Size1.findAll", query = "SELECT s FROM Size1 s"),
    @NamedQuery(name = "Size1.findByMas", query = "SELECT s FROM Size1 s WHERE s.mas = :mas"),
    @NamedQuery(name = "Size1.findByTens", query = "SELECT s FROM Size1 s WHERE s.tens = :tens")})
public class Size1 implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "mas")
    private Integer mas;
    @Size(max = 20)
    @Column(name = "tens")
    private String tens;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "size1")
    private Collection<CTSanPham> cTSanPhamCollection;

    public Size1() {
    }

    public Size1(Integer mas) {
        this.mas = mas;
    }

    public Integer getMas() {
        return mas;
    }

    public void setMas(Integer mas) {
        this.mas = mas;
    }

    public String getTens() {
        return tens;
    }

    public void setTens(String tens) {
        this.tens = tens;
    }

    public Collection<CTSanPham> getCTSanPhamCollection() {
        return cTSanPhamCollection;
    }

    public void setCTSanPhamCollection(Collection<CTSanPham> cTSanPhamCollection) {
        this.cTSanPhamCollection = cTSanPhamCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (mas != null ? mas.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Size1)) {
            return false;
        }
        Size1 other = (Size1) object;
        if ((this.mas == null && other.mas != null) || (this.mas != null && !this.mas.equals(other.mas))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.Size1[ mas=" + mas + " ]";
    }
    
}
