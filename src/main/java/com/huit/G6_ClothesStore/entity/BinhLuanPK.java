/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 *
 * @author Admin
 */
@Embeddable
public class BinhLuanPK implements Serializable {

    @Basic(optional = false)
    @NotNull
    @Column(name = "matk")
    private int matk;
    @Basic(optional = false)
    @NotNull
    @Column(name = "masp")
    private int masp;

    public BinhLuanPK() {
    }

    public BinhLuanPK(int matk, int masp) {
        this.matk = matk;
        this.masp = masp;
    }

    public int getMatk() {
        return matk;
    }

    public void setMatk(int matk) {
        this.matk = matk;
    }

    public int getMasp() {
        return masp;
    }

    public void setMasp(int masp) {
        this.masp = masp;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) matk;
        hash += (int) masp;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof BinhLuanPK)) {
            return false;
        }
        BinhLuanPK other = (BinhLuanPK) object;
        if (this.matk != other.matk) {
            return false;
        }
        if (this.masp != other.masp) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.BinhLuanPK[ matk=" + matk + ", masp=" + masp + " ]";
    }
    
}
