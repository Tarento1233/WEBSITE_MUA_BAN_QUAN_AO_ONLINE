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
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "SanPham")
@NamedQueries({
    @NamedQuery(name = "SanPham.findAll", query = "SELECT s FROM SanPham s"),
    @NamedQuery(name = "SanPham.findByMasp", query = "SELECT s FROM SanPham s WHERE s.masp = :masp"),
    @NamedQuery(name = "SanPham.findByTensp", query = "SELECT s FROM SanPham s WHERE s.tensp = :tensp"),
    @NamedQuery(name = "SanPham.findByGiaban", query = "SELECT s FROM SanPham s WHERE s.giaban = :giaban"),
    @NamedQuery(name = "SanPham.findByMota", query = "SELECT s FROM SanPham s WHERE s.mota = :mota"),
    @NamedQuery(name = "SanPham.findBySoluong", query = "SELECT s FROM SanPham s WHERE s.soluong = :soluong"),
    @NamedQuery(name = "SanPham.findByNgaynhap", query = "SELECT s FROM SanPham s WHERE s.ngaynhap = :ngaynhap"),
    @NamedQuery(name = "SanPham.findByAnhchinh", query = "SELECT s FROM SanPham s WHERE s.anhchinh = :anhchinh")})
public class SanPham implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "masp")
    private Integer masp;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "tensp")
    private String tensp;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "giaban")
    private BigDecimal giaban;
    @Size(max = 500)
    @Column(name = "mota")
    private String mota;
    @Basic(optional = false)
    @NotNull
    @Column(name = "soluong")
    private int soluong;
    @Column(name = "ngaynhap")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngaynhap;
    @Size(max = 200)
    @Column(name = "anhchinh")
    private String anhchinh;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "sanPham")
    private Collection<CTSanPham> cTSanPhamCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "sanPham")
    private Collection<BinhLuan> binhLuanCollection;
    @JoinColumn(name = "madm", referencedColumnName = "madm")
    @ManyToOne
    private DanhMuc madm;
    @JoinColumn(name = "maloai", referencedColumnName = "maloai")
    @ManyToOne
    private LoaiSp maloai;
    @JoinColumn(name = "mancc", referencedColumnName = "mancc")
    @ManyToOne
    private NhaCungCap mancc;
    @JoinColumn(name = "math", referencedColumnName = "math")
    @ManyToOne
    private ThuongHieu math;

    public SanPham() {
    }

    public SanPham(Integer masp) {
        this.masp = masp;
    }

    public SanPham(Integer masp, String tensp, BigDecimal giaban, int soluong) {
        this.masp = masp;
        this.tensp = tensp;
        this.giaban = giaban;
        this.soluong = soluong;
    }

    public Integer getMasp() {
        return masp;
    }

    public void setMasp(Integer masp) {
        this.masp = masp;
    }

    public String getTensp() {
        return tensp;
    }

    public void setTensp(String tensp) {
        this.tensp = tensp;
    }

    public BigDecimal getGiaban() {
        return giaban;
    }

    public void setGiaban(BigDecimal giaban) {
        this.giaban = giaban;
    }

    public String getMota() {
        return mota;
    }

    public void setMota(String mota) {
        this.mota = mota;
    }

    public int getSoluong() {
        return soluong;
    }

    public void setSoluong(int soluong) {
        this.soluong = soluong;
    }

    public Date getNgaynhap() {
        return ngaynhap;
    }

    public void setNgaynhap(Date ngaynhap) {
        this.ngaynhap = ngaynhap;
    }

    public String getAnhchinh() {
        return anhchinh;
    }

    public void setAnhchinh(String anhchinh) {
        this.anhchinh = anhchinh;
    }

    public Collection<CTSanPham> getCTSanPhamCollection() {
        return cTSanPhamCollection;
    }

    public void setCTSanPhamCollection(Collection<CTSanPham> cTSanPhamCollection) {
        this.cTSanPhamCollection = cTSanPhamCollection;
    }

    public Collection<BinhLuan> getBinhLuanCollection() {
        return binhLuanCollection;
    }

    public void setBinhLuanCollection(Collection<BinhLuan> binhLuanCollection) {
        this.binhLuanCollection = binhLuanCollection;
    }

    public DanhMuc getMadm() {
        return madm;
    }

    public void setMadm(DanhMuc madm) {
        this.madm = madm;
    }

    public LoaiSp getMaloai() {
        return maloai;
    }

    public void setMaloai(LoaiSp maloai) {
        this.maloai = maloai;
    }

    public NhaCungCap getMancc() {
        return mancc;
    }

    public void setMancc(NhaCungCap mancc) {
        this.mancc = mancc;
    }

    public ThuongHieu getMath() {
        return math;
    }

    public void setMath(ThuongHieu math) {
        this.math = math;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (masp != null ? masp.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SanPham)) {
            return false;
        }
        SanPham other = (SanPham) object;
        if ((this.masp == null && other.masp != null) || (this.masp != null && !this.masp.equals(other.masp))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.SanPham[ masp=" + masp + " ]";
    }
    
}
