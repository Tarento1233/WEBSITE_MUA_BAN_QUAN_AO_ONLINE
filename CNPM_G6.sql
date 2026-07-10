create database G6_QLBQA
go
---
use G6_QLBQA

--use master
--drop database G6_QLBQA

--============   CREATE TABLE   =============
create table dbo.Quyen
(
	maquyen int identity not null,
	tenquyen char(50) not null default 'users',
	constraint pk_q primary key (maquyen),
	constraint utq unique (tenquyen)
)
go

create table dbo.TaiKhoan
(
	matk int identity not null,
	tenkh char(50) not null unique,
	gioitinh nvarchar(10) check (gioitinh = N'Nam' or gioitinh = N'Nữ'),
	ngaysinh datetime,
	email char(50) not null,
	matkhau char(20) not null,
	anhdaidien char(200) default 'macdinh.png',
	sdt char(12),
	diachi nvarchar(100),
	maquyen int default 2,
	constraint pk_tk primary key (matk),
	constraint fk_tk_q foreign key (maquyen) references dbo.Quyen(maquyen)
)
go

create table dbo.LoaiSp
(
	maloai int identity not null,
	tenloai nvarchar(50) not null unique,
	constraint pk_lsp primary key (maloai)
)
go

create table dbo.DanhMuc
(
	madm int identity not null,
	tendm nvarchar(50) not null unique,
	constraint pk_dm primary key (madm)
)
go

create table dbo.NhaCungCap
(
	mancc int identity not null,
	tenncc nvarchar(50) not null,
	email char(50),
	diachi nvarchar(50),
	sdt char(12),
	constraint pk_ncc primary key (mancc)
)
go

create table dbo.ThuongHieu
(
	math int identity not null,
	tenth nvarchar(50) not null,
	constraint pk_th primary key (math)
)
go

create table dbo.SanPham
(
	masp int identity not null,
	tensp nvarchar(50) not null,
	giaban decimal(18, 2) not null check (giaban >= 0),
	mota nvarchar(500) default N'',
	soluong int not null check (soluong > 0),
	ngaynhap datetime default getdate(),
	anhchinh char(200) default 'bgmacdinh.png',
	math int,
	maloai int,
	madm int,
	mancc int,
	constraint pk_sp primary key (masp),
	constraint fk_sp_lsp foreign key (maloai) references dbo.LoaiSp(maloai),
	constraint fk_sp_dm foreign key (madm) references dbo.DanhMuc(madm),
	constraint fk_sp_th foreign key (math) references dbo.ThuongHieu(math),
	constraint fk_sp_ncc foreign key (mancc) references dbo.NhaCungCap(mancc)
)
go

create table dbo.size 
(
	mas int identity not null,
	tens char(20) unique,
	constraint pk_s primary key (mas)
)

create table dbo.mau
(
	mam int identity not null,
	tenm nvarchar(20) unique,
	constraint pk_m primary key (mam)
)

create table dbo.CTSanPham
(
	masp int not null,
	mam int,
	link char(100) not null default 'bgmacdinh.png',
	dongia decimal(18, 2) check (dongia >= 0),
	soluong int check (soluong >= 0),
	mas int,
	constraint pk_ctsp primary key (masp, mam, mas),
	constraint fk_ctsp_sp foreign key (masp) references dbo.SanPham(masp),
	constraint fk_ctsp_s foreign key (mas) references dbo.size(mas),
	constraint fk_ctsp_m foreign key (mam) references dbo.mau(mam)
)
go

create table dbo.BinhLuan
(
	matk int,
	masp int,
	sosao int check (sosao >= 1 and sosao <= 5),
	mota nvarchar(200),
	ngay datetime,
	constraint pk_bl primary key (matk, masp),
	constraint fk_bl_sp foreign key (masp) references dbo.SanPham(masp),
	constraint fk_bl_tk foreign key (matk) references dbo.TaiKhoan(matk)
)
go

create table dbo.GiamGia
(
	magg int identity not null,
	mucgiam int check (mucgiam >= 0),
	ngaybd datetime default getdate(),
	ngaykt datetime,
	constraint pk_gg primary key (magg)
)
go

create table dbo.HoaDon
(
	mahd int identity not null,
	matk int not null,
	magg int default 0,
	tongtien decimal(18, 2) check (tongtien >= 0),
	ngaylap datetime default getdate(),
	diachigiaohang nvarchar(100),
	tinhtrang nvarchar(50),
	dathanhtoan bit,
	constraint pk_hd primary key (mahd),
	constraint fk_hd_tk foreign key (matk) references dbo.TaiKhoan(matk),
	constraint fk_hd_gg foreign key (magg) references dbo.GiamGia(magg)
)
go

create table dbo.CTHoaDon
(
	mahd int not null,
	masp int not null,
	mam int,
	mas int,
	soluong int check(soluong >= 0),
	dongia decimal(18, 2) check(dongia >= 0),
	constraint pk_cthd primary key (mahd, masp),
	constraint fk_cthd_ctsp foreign key (masp, mam, mas) references dbo.CTSanPham(masp, mam, mas)
)
go
--================    trigger  ====================
create trigger t_tongtienhd on CTHoaDon --tính tổng tiền
for insert, delete, update
as
begin
	update HoaDon
	set tongtien = (tong*(100-mucgiam))/100
	from HoaDon h, (select mahd, sum(soluong*dongia) as tong from CTHoaDon group by mahd) as Temp, GiamGia g
	where h.mahd = Temp.mahd and h.mahd in (select mahd from inserted union select mahd from deleted) and h.magg = g.magg
end
go

CREATE OR ALTER TRIGGER t_soluongsp ON CTHoaDon
FOR INSERT
AS
BEGIN 
	-- B1: Trừ kho chi tiết (chỉ lấy số lượng từ bảng inserted)
	UPDATE cts
	SET cts.soluong = cts.soluong - i.soluong
	FROM CTSanPham cts
	INNER JOIN inserted i ON cts.masp = i.masp AND cts.mam = i.mam AND cts.mas = i.mas;

	-- B2: Cập nhật lại kho tổng
	UPDATE sp
	SET sp.soluong = Temp.TongMoi
	FROM SanPham sp
	INNER JOIN (
		SELECT masp, SUM(soluong) as TongMoi 
		FROM CTSanPham 
		GROUP BY masp
	) AS Temp ON sp.masp = Temp.masp
	WHERE sp.masp IN (SELECT masp FROM inserted);
END
GO


CREATE TRIGGER t_hoan_kho_khi_huy_don
ON dbo.HoaDon
AFTER UPDATE
AS
BEGIN
    -- Chỉ chạy khi trạng thái đơn hàng bị đổi thành 'Đã hủy'
    IF EXISTS (SELECT * FROM inserted i JOIN deleted d ON i.mahd = d.mahd 
               WHERE i.tinhtrang = N'Đã hủy' AND (d.tinhtrang IS NULL OR d.tinhtrang <> N'Đã hủy'))
    BEGIN
        -- 1. Cộng lại số lượng vào bảng CTSanPham (Kho chi tiết)
        UPDATE cts
        SET cts.soluong = cts.soluong + cthd.soluong
        FROM dbo.CTSanPham cts
        INNER JOIN dbo.CTHoaDon cthd ON cts.masp = cthd.masp AND cts.mam = cthd.mam AND cts.mas = cthd.mas
        INNER JOIN inserted i ON cthd.mahd = i.mahd
        INNER JOIN deleted d ON i.mahd = d.mahd
        WHERE i.tinhtrang = N'Đã hủy' AND (d.tinhtrang IS NULL OR d.tinhtrang <> N'Đã hủy');

        -- 2. Cập nhật lại tổng số lượng trong bảng SanPham (Kho tổng)
        -- Logic này lấy lại tổng từ các kho chi tiết để đảm bảo khớp 100%
        UPDATE sp
        SET sp.soluong = Temp.TongMoi
        FROM dbo.SanPham sp
        INNER JOIN (
            SELECT masp, SUM(soluong) as TongMoi 
            FROM dbo.CTSanPham 
            GROUP BY masp
        ) AS Temp ON sp.masp = Temp.masp
        WHERE sp.masp IN (
            SELECT masp FROM dbo.CTHoaDon WHERE mahd IN (SELECT mahd FROM inserted WHERE tinhtrang = N'Đã hủy')
        );
    END
END
GO

---insert table
insert into dbo.Quyen values ('Admin'), ('User')
go
insert into dbo.TaiKhoan values		('Admin', N'Nam', '2005-08-18', 'admin@gmail.com', 'Admin@123', 'macdinh.png', '0123456789', N'Hà Nội', '1'),
									('MinhThuc', N'Nam', '2005-09-21', 'jt@gmail.com', '123', 'macdinh.png', '0987654321', N'Hồ Chí Minh', '2'),
									('TuanHoi', N'Nam', '2005-11-11', 'meow@gmail.com', '321', 'macdinh.png', '0456723189', N'Hồ Chí Minh', '2'),
									('ThaiDuy', N'Nam', '2005-10-10', 'shind@gmail.com', '213', 'macdinh.png', '0897645321', N'Hồ Chí Minh', '2')
									

go
insert into dbo.LoaiSp values	(N'Thời trang nam'),--1
								(N'Thời trang nữ'),--2
								(N'Thời trẻ em'),--3
								(N'Đồ lót - Đồ ngủ'),--4
								(N'Đồ thể thao'),--5
								(N'Phụ kiện thời trang'),--6
								(N'Unisex')--7
								
go
insert into dbo.DanhMuc values	(N'Áo thun'), --1
								(N'Sơ mi'), --2
								(N'Áo polo'), --3
								(N'Áo khoác'),--4
								(N'Hoodie'),--5
								(N'Áo len'),--6
								(N'Sweater'),--7
								(N'Blazer'),--8
								(N'Vest'),--9
								(N'Quần jean'),--10
								(N'Quầy tây'),--11
								(N'Quần kaki'),--12
								(N'Quần sort'),--13
								(N'Quần jogger'),--14
								(N'Đầm liền'),--15
								(N'Chân váy'),--16
								(N'Đầm công sở'),--17
								(N'Đồ bộ ngủ'),--18
								(N'Tất'),--19
								(N'Áo thể thao'),--20
								(N'Quần thể thao'),--21
								(N'Giày'),--22
								(N'Cao gót'),--23
								(N'Túi xách'),--24
								(N'Balo'),--25
								(N'Thắt lưng'),--26
								(N'Khăn choàng'),--27
								(N'Mũ')--28
go
insert into dbo.ThuongHieu values (N'Yody'), --1
									(N'Canifa'),--2
									(N'Owen'),--3
									(N'Elise'),--4
									(N'Aristino'),--5
									(N'Vascara')--6
go
insert into dbo.NhaCungCap values (N'Thái Tuấn', 'thaituan@gmail.com', N'Tây Ninh', '0987612345'),--1
									(N'Hòa Thọ', 'hoatho@gmail.com', N'Hồ Chí Minh', '0123654875'),--2
									(N'Sài Gòn', 'sg@gmail.com', N'Hồ Chí Minh', '0789654123'),--3
									(N'Thành Công', 'tcgroup@gmail.com', N'Đà Nẵng', '0456321789'),--4
									(N'Hà Đông', 'hdhn@gmail.com', N'Hà Nội', '0908567123')--5
go
insert into dbo.SanPham values (N'Áo Sơ-mi Ngắn Tay Nam Kẻ Caro', 469000, N'Áo sơ-mi nam ngắn tay với họa tiết kẻ caro trẻ trung, mang phong cách năng động và lịch sự. Chất liệu vải mềm mại, thoáng mát, thấm hút mồ hôi tốt, tạo cảm giác thoải mái khi mặc cả ngày. Thiết kế form chuẩn giúp tôn dáng, dễ phối cùng quần jeans hoặc kaki. Phù hợp đi làm, đi chơi hay gặp gỡ bạn bè.', 250, '2025-10-15', 'somikecaro.png', 1, 1, 2, 1),--1 th, l, dm, ncc
								(N'Áo Polo Yoguu Hoạ Tiết Kẻ', 149000, N'Áo polo Yoguu nổi bật với họa tiết kẻ tinh tế, mang đến vẻ ngoài hiện đại và nam tính. Chất vải co giãn nhẹ, thoáng khí, giúp người mặc luôn dễ chịu trong mọi hoạt động. Thiết kế cổ bẻ lịch sự, đường may chắc chắn, bền đẹp theo thời gian. Phù hợp cho cả đi làm và dạo phố.', 250, '2025-10-15', 'polokesocden.png', 1, 1, 3, 1),--2
								(N'Áo Khoác Gió Nữ Gia Đinh 3C Promax', 449000, N'Áo khoác gió nữ Gia Đinh 3C Promax có khả năng cản gió tốt, trọng lượng nhẹ, dễ dàng mang theo. Thiết kế thời trang, trẻ trung, giúp tôn dáng và che chắn hiệu quả khi thời tiết thay đổi. Chất liệu bền đẹp, dễ vệ sinh và nhanh khô. Phù hợp mặc khi đi chơi, du lịch hoặc hoạt động ngoài trời.', 600, '2025-10-15', 'khoacnuhong.png', 1, 2, 4, 3),--3
								(N'Quần Jeans Nam Slim Fit Quốc Dân', 339000, N'Quần jeans nam dáng slim fit giúp tôn dáng, tạo vẻ ngoài gọn gàng và nam tính. Chất liệu denim dày dặn, bền màu, có độ co giãn nhẹ giúp vận động thoải mái. Thiết kế đơn giản, dễ phối đồ với áo thun, áo sơ-mi hoặc áo polo. Là lựa chọn phù hợp cho mọi độ tuổi.', 400, '2025-10-15', 'jeannamxanhduong.png', 1, 1, 10, 1),--4
								(N'Tất Kid Cotton Cơ Bản Combo 3', 50000, N'Combo 3 đôi tất trẻ em được làm từ cotton mềm mại, an toàn cho làn da nhạy cảm của bé. Khả năng thấm hút mồ hôi tốt, giúp chân bé luôn khô thoáng khi vận động. Thiết kế đơn giản, dễ phối với nhiều loại giày. Phù hợp cho bé đi học và sinh hoạt hằng ngày.', 250, '2025-10-15', 'tatbe.png', 6, 6, 19, 2),--5
								(N'Áo Phông Nam Dài Tay Thể Thao Chiết Ly', 469000, N'Áo phông nam dài tay phong cách thể thao, thiết kế chiết ly tạo điểm nhấn năng động. Chất liệu co giãn tốt, thấm hút mồ hôi, mang lại cảm giác thoải mái khi vận động. Form áo vừa vặn, giúp tôn dáng người mặc. Phù hợp cho tập luyện, chạy bộ hoặc mặc thường ngày.', 210, '2025-10-15', 'phongttxanhden.png', 2, 5, 20, 5),--6
								(N'Quần Jeans Gai Xanh Ống Suông Vặn', 799000, N'Quần jeans nữ ống suông với thiết kế thời trang, mang phong cách cá tính và hiện đại. Chất vải denim chắc chắn, đứng form, giúp che khuyết điểm hiệu quả. Màu xanh dễ phối với nhiều kiểu áo khác nhau. Phù hợp cho đi chơi, đi làm hoặc dạo phố.', 400, '2025-10-15', 'jeannuxanhduong.png', 3, 2, 10, 1),--7
								(N'Áo Khoác Gió Nam Gia Đinh 3C Promax', 499000, N'Áo khoác gió nam Gia Đinh 3C Promax có khả năng chống gió tốt, giữ ấm nhẹ khi trời se lạnh. Thiết kế khỏe khoắn, nam tính, phù hợp với nhiều độ tuổi. Chất liệu nhẹ, bền và dễ bảo quản. Thích hợp cho đi làm, đi chơi hoặc hoạt động ngoài trời.', 450, '2025-10-15', 'khoacnamxanhden.png', 4, 1, 4, 3),--8
								(N'Áo Khoác Nỉ Thể Thao Nam Moving Forward', 579000, N'Áo khoác nỉ nam phong cách thể thao, mang lại cảm giác ấm áp và thoải mái khi mặc. Chất liệu nỉ mềm mại, giữ nhiệt tốt nhưng không gây bí bách. Thiết kế trẻ trung, dễ phối với quần thể thao hoặc jeans. Phù hợp cho tập luyện và sinh hoạt hằng ngày.', 600, '2025-10-15', 'khoacnamxanhduong1.png', 1, 1, 4, 2),--9th, l, dm, ncc
								(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, N'Thắt lưng nam sử dụng khóa tự động tiện lợi, dễ điều chỉnh kích thước. Mặt khóa kim loại sáng bóng, thiết kế sang trọng, phù hợp với phong cách lịch sự. Chất liệu bền chắc, sử dụng lâu dài. Phù hợp kết hợp với quần âu, quần jeans khi đi làm hoặc dự tiệc.', 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--10
								(N'Áo Phao Nam Mũ Ẩn 4S Plus', 799000, N'Áo phao nam thiết kế mũ ẩn tiện lợi, giữ ấm hiệu quả trong thời tiết lạnh. Chất liệu nhẹ, không gây nặng nề khi mặc. Form dáng hiện đại, dễ phối đồ. Phù hợp cho mùa đông hoặc khi đi du lịch.', 300, '2025-11-15', 'aophaonamxanhden.png', 3, 1, 4, 2),--11
								(N'Áo Len Nữ Ngắn Tay Bo Gấu', 349000, N'Áo len nữ ngắn tay với thiết kế bo gấu nhẹ nhàng, mang phong cách nữ tính. Chất liệu len mềm, giữ ấm vừa phải, không gây ngứa. Dễ phối với quần hoặc chân váy. Phù hợp cho thời tiết mát mẻ.', 400, '2025-11-15', 'aolennungando.png', 5, 2, 6, 3),--12
								(N'Áo Len Nam Regular Cổ Tròn Thấp Bện Thừng', 499000, N'Áo len nam dáng regular cổ tròn đơn giản, họa tiết bện thừng tinh tế. Chất liệu len mềm mại, giữ ấm tốt và thoải mái khi mặc. Thiết kế lịch sự, phù hợp nhiều độ tuổi. Thích hợp cho đi làm hoặc đi chơi.', 300, '2025-11-15', 'aolennamnau.png', 2, 1, 6, 3),--13
								(N'Áo Khoác Gió Nam Basic', 399000, N'Áo khoác gió nam basic với thiết kế đơn giản, dễ mặc và dễ phối đồ. Chất liệu cản gió tốt, nhẹ và bền. Phù hợp cho thời tiết giao mùa. Thích hợp sử dụng hằng ngày.', 300, '2025-11-15', 'khoacnam2nau.png', 2, 1, 4, 3),--14
								(N'Áo Polo Nữ Ponte Roma Cool Dáng Suông', 349000, N'Áo polo nữ dáng suông giúp che khuyết điểm, mang lại cảm giác thoải mái khi mặc. Chất liệu Ponte Roma mát mẻ, co giãn tốt. Thiết kế trẻ trung, hiện đại. Phù hợp cho đi làm và đi chơi.', 400, '2025-11-15', 'polonuxanhduong.png', 5, 2, 3, 2),--15
								(N'Polo Nữ Yody Sport Ponte Roma Run For Health', 349000, N'Áo polo nữ phong cách thể thao, chất liệu Ponte Roma thoáng mát và co giãn. Thiết kế năng động, phù hợp cho vận động nhẹ. Form áo gọn gàng, dễ phối đồ. Phù hợp cho sinh hoạt hằng ngày.', 300, '2025-11-15', 'ttnuxanhden.png', 5, 2, 20, 2),--16
								(N'Túi Xách Nữ Đeo Vai Phối Dây Xích', 999000, N'Túi xách nữ đeo vai với thiết kế sang trọng, phối dây xích nổi bật. Chất liệu cao cấp, bền đẹp theo thời gian. Không gian túi rộng rãi, tiện lợi khi sử dụng. Phù hợp đi chơi, dự tiệc.', 50, '2025-11-15', 'tuixachdo.png', 6, 6, 24, 5),--17
								(N'Giày Cao Gót Nữ Mũi Vuông Đế Bản To Cơ Bản', 599000, N'Giày cao gót nữ mũi vuông thiết kế hiện đại, đế bản to giúp đi vững và êm chân. Chất liệu bền đẹp, dễ vệ sinh. Phù hợp cho đi làm và dự tiệc. Mang lại vẻ ngoài thanh lịch, nữ tính.', 90, '2025-11-15', 'caogotdo.png', 6, 6, 23, 5),--18
								(N'Găng Tay Chống Nắng Chống Tia Uv', 50000, N'Găng tay chống nắng giúp bảo vệ da tay khỏi tia UV hiệu quả. Chất liệu nhẹ, thoáng khí, dễ chịu khi sử dụng. Thiết kế đơn giản, tiện lợi. Phù hợp cho đi đường hoặc hoạt động ngoài trời.', 100, '2025-11-15', 'gangtayden.png', 6, 6, 19, 5),--19
								(N'Mũ Lưỡi Trai Yoguu Basic', 189000, N'Mũ lưỡi trai Yoguu basic với thiết kế đơn giản, dễ phối đồ. Chất liệu bền đẹp, thoáng khí, tạo cảm giác thoải mái khi đội. Phù hợp cho cả nam và nữ. Thích hợp khi đi chơi, du lịch hoặc hoạt động ngoài trời.', 150, '2025-11-15', 'muxanhla.png', 1, 6, 28, 5)--,--20
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, N'', 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--21
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, N'', 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--22
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--23
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--24
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--25
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--26
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--27
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--28
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--29
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--30
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--31
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--32
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--33
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--34
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--35
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--36
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--37
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--38
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5),--39
								--(N'Thắt Lưng Nam Khóa Tự Động Mặt Kim Loại TL 03', 499000, null, 80, '2025-10-15', 'thatlungnam.png', 6, 6, 25, 5)--40
go
insert into dbo.size values ('S'), ('SM'), ('M'), ('L'), ('XL'), ('XXL'), ('3XL'), ('Over size'), ('35'),('36'),('37'),('38'),('39'), ('40'),('41'),('42'),('43')
go
insert into dbo.mau values (N'Trắng'), (N'Đen'), (N'Xám'), (N'Nâu'), (N'Đỏ'), (N'Vàng'), (N'Xanh dương'), (N'Xanh lá'), (N'Be'), (N'Xanh than'), (N'Tím'), (N'Cam'), (N'Hồng')

--1.s 2.sm 3.m 4.l 5.xl 6.xxl 7.3xl 8.oversize 9.35 10.36 11.37 12.38 13.39 14.40 15.41 16.42 17.43
--1.trắng 2.đen 3.xám 4.nâu 5.đỏ 6.vàng 7.xanh dương 8.xanh lá 9.be 10.xanh than 11.tím 12.cam 13.hồng
							
insert into dbo.CTSanPham values	(1, 10, 'somikecaro.png', 469000, 20, 1), --masp, mam, link, gia, sl, mas
									(1, 10, 'somikecaro.png', 469000, 30, 3),
									(1, 10, 'somikecaro.png', 469000, 80, 4),
									(1, 10, 'somikecaro.png', 469000, 70, 5),
									(1, 10, 'somikecaro.png', 469000, 50, 6),
									(2, 2, 'polokesocden.png', 149000, 20, 3),
									(2, 2, 'polokesocden.png', 149000, 50, 4),
									(2, 2, 'polokesocden.png', 149000, 80, 5),
									(2, 7, 'polokesocxanhduong.png', 149000, 20, 3),
									(2, 7, 'polokesocxanhduong.png', 149000, 30, 4),
									(2, 7, 'polokesocxanhduong.png', 149000, 50, 5),
									(3, 13, 'khoacnuhong.png', 449000, 50, 1),
									(3, 13, 'khoacnuhong.png', 449000, 50, 3),
									(3, 13, 'khoacnuhong.png', 449000, 50, 4),
									(3, 9, 'khoacnube.png', 449000, 50, 1),
									(3, 9, 'khoacnube.png', 449000, 50, 3),
									(3, 9, 'khoacnube.png', 449000, 50, 4),
									(3, 2, 'khoacnuden.png', 449000, 50, 1),
									(3, 2, 'khoacnuden.png', 449000, 50, 3),
									(3, 2, 'khoacnuden.png', 449000, 50, 4),
									(3, 10, 'khoacnuxanhden.png', 449000, 50, 1),
									(3, 10, 'khoacnuxanhden.png', 449000, 50, 3),
									(3, 10, 'khoacnuxanhden.png', 449000, 50, 4),
									(4, 7, 'jeannamxanhduong.png', 339000, 50, 3),
									(4, 7, 'jeannamxanhduong.png', 339000, 50, 4),
									(4, 7, 'jeannamxanhduong.png', 339000, 50, 5),
									(4, 7, 'jeannamxanhduong.png', 339000, 50, 6),
									(4, 10, 'jeannamxanhden.png', 339000, 50, 3),
									(4, 10, 'jeannamxanhden.png', 339000, 50, 4),
									(4, 10, 'jeannamxanhden.png', 339000, 50, 5),
									(4, 10, 'jeannamxanhden.png', 339000, 50, 6),
									(5, 10, 'tatxanhden.png', 50000, 50, 2),
									(5, 7, 'tatxanhduong.png', 50000, 50, 2),
									(5, 9, 'tatbe.png', 50000, 50, 2),
									(5, 13, 'tathong.png', 50000, 50, 2),
									(5, 3, 'tatxam.png', 50000, 50, 2),
									(6, 10, 'phongttxanhden.png', 50000, 20, 3),
									(6, 10, 'phongttxanhden.png', 50000, 30, 4),
									(6, 10, 'phongttxanhden.png', 50000, 30, 5),
									(6, 3, 'phongttxam.png', 50000, 20, 3),
									(6, 3, 'phongttxam.png', 50000, 30, 4),
									(6, 3, 'phongttxam.png', 50000, 30, 5),
									(6, 2, 'phongttden.png', 50000, 30, 3),
									(6, 2, 'phongttden.png', 50000, 30, 4),
									(6, 2, 'phongttden.png', 50000, 20, 5),
									(7, 7, 'jeannuxanhduong.png', 799000, 50, 3),
									(7, 7, 'jeannuxanhduong.png', 799000, 50, 4),
									(7, 7, 'jeannuxanhduong.png', 799000, 50, 5),
									(7, 7, 'jeannuxanhduong.png', 799000, 50, 6),
									(7, 10, 'jeannuxanhden.png', 799000, 50, 3),
									(7, 10, 'jeannuxanhden.png', 799000, 50, 4),
									(7, 10, 'jeannuxanhden.png', 799000, 50, 5),
									(7, 10, 'jeannuxanhden.png', 799000, 50, 6),
									(8, 3, 'khoacxam.png', 499000, 50, 3),
									(8, 3, 'khoacxam.png', 499000, 50, 4),
									(8, 3, 'khoacxam.png', 499000, 50, 5),
									(8, 2, 'khoacden.png', 499000, 50, 3),
									(8, 2, 'khoacden.png', 499000, 50, 4),
									(8, 2, 'khoacnamden.png', 499000, 50, 5),
									(8, 10, 'khoacnamxanhden.png', 499000, 50, 3),
									(8, 10, 'khoacnamxanhden.png', 499000, 50, 4),
									(8, 10, 'khoacnamxanhden.png', 499000, 50, 5),
									(9, 2, 'khoacnamden1.png', 579000, 50, 3),
									(9, 2, 'khoacnanden1.png', 579000, 50, 4),
									(9, 2, 'khoacnamden1.png', 579000, 50, 5),
									(9, 2, 'khoacnamden1.png', 579000, 50, 6),
									(9, 3, 'khoacnamxam1.png', 579000, 50, 3),
									(9, 3, 'khoacnamxam1.png', 579000, 50, 4),
									(9, 3, 'khoacnamxam1.png', 579000, 50, 5),
									(9, 3, 'khoacnamxam1.png', 579000, 50, 6),
									(9, 7, 'khoacnamxanhduong1.png', 579000, 50, 3),
									(9, 7, 'khoacnamxanhduong1.png', 579000, 50, 4),
									(9, 7, 'khoacnamxanhduong1.png', 579000, 50, 5),
									(9, 7, 'khoacnamxanhduong1.png', 579000, 50, 6),
									(10, 2, 'thatlungnam.png', 499000, 80, 5), --masp, mam, link, gia, sl, mas
									(11, 10, 'aophaonamxanhden.png', 799000, 25, 3),
									(11, 10, 'aophaonamxanhden.png', 799000, 25, 4),
									(11, 10, 'aophaonamxanhden.png', 799000, 25, 5),
									(11, 10, 'aophaonamxanhden.png', 799000, 25, 6),
									(11, 2, 'aophaonamden.png', 799000, 25, 3),
									(11, 2, 'aophaonamden.png', 799000, 25, 4),
									(11, 2, 'aophaonamden.png', 799000, 25, 5),
									(11, 2, 'taophaonamden.png', 799000, 25, 6),
									(11, 9, 'aophaonambe.png', 799000, 25, 3),
									(11, 9, 'aophaonambe.png', 799000, 25, 4),
									(11, 9, 'aophaonambe.png', 799000, 25, 5),
									(11, 9, 'aophaonambe.png', 799000, 25, 6),
									(12, 5, 'aolennungando.png', 349000, 30, 3),
									(12, 5, 'aolennungando.png', 349000, 40, 4),
									(12, 5, 'aolennungando.png', 349000, 30, 5),
									(12, 4, 'aolennungannau.png', 349000, 30, 3),
									(12, 4, 'aolennungannau.png', 349000, 30, 4),
									(12, 4, 'aolennungannau.png', 349000, 30, 5),
									(12, 2, 'aolennunganden.png', 349000, 30, 3),
									(12, 2, 'aolennunganden.png', 349000, 40, 4),
									(12, 2, 'aolennunganden.png', 349000, 30, 5),
									(12, 3, 'aolennunganxam.png', 349000, 30, 3),
									(12, 3, 'aolennunganxam.png', 349000, 40, 4),
									(12, 3, 'aolennunganxam.png', 349000, 30, 5)

go

insert into dbo.CTSanPham values	(13, 4, 'aolennamnau.png', 499000, 25, 3),--masp, mam, link, gia, sl, mas
									(13, 4, 'aolennamnau.png', 499000, 25, 4),
									(13, 4, 'aolennamnau.png', 499000, 25, 5),
									(13, 4, 'aolennamnau.png', 499000, 25, 6),
									(13, 3, 'aolennamxam.png', 499000, 25, 3),
									(13, 3, 'aolennamxam.png', 499000, 25, 4),
									(13, 3, 'aolennamxam.png', 499000, 25, 5),
									(13, 3, 'aolennamxam.png', 499000, 25, 6),
									(13, 10, 'aolennamxanhden.png', 499000, 25, 3),
									(13, 10, 'aolennamxanhden.png', 499000, 25, 4),
									(13, 10, 'aolennamxanhden.png', 499000, 25, 5),
									(13, 10, 'aolennamxanhden.png', 499000, 25, 6),
									(14, 4, 'khoacnam2nau.png', 399000, 100, 8),
									(14, 2, 'khoacnam2den.png', 399000, 100, 8),
									(14, 1, 'khoacnam2trang.png', 399000, 100, 8),
									(15, 7, 'polonuxanhduong.png', 349000, 30, 3),
									(15, 7, 'polonuxanhduong.png', 349000, 40, 4),
									(15, 7, 'polonuxanhduong.png', 349000, 30, 5),
									(15, 13, 'polonuhong.png', 349000, 30, 3),
									(15, 13, 'polonuhong.png', 349000, 40, 4),
									(15, 13, 'polonuhong.png', 349000, 30, 5),
									(15, 1, 'polonutrang.png', 349000, 30, 3),
									(15, 1, 'polonutrang.png', 349000, 40, 4),
									(15, 1, 'polonutrang.png', 349000, 30, 5),
									(15, 2, 'polonuden.png', 349000, 30, 3),
									(15, 2, 'polonuden.png', 349000, 40, 4),
									(15, 2, 'polonuden.png', 349000, 30, 5),
									(16, 10, 'ttnuxanhden.png', 349000, 30, 3),
									(16, 10, 'ttnuxanhden.png', 349000, 40, 4),
									(16, 10, 'ttnuxanhden.png', 349000, 30, 5),
									(16, 1, 'ttnutrang.png', 349000, 30, 3),
									(16, 1, 'ttnutrang.png', 349000, 40, 4),
									(16, 1, 'ttnutrang.png', 349000, 30, 5),
									(16, 5, 'ttnudo.png', 349000, 30, 3),
									(16, 5, 'ttnudo.png', 349000, 40, 4),
									(16, 5, 'ttnudo.png', 349000, 30, 5),
									(17, 5, 'tuixachdo.png', 999000, 25, 8),
									(17, 2, 'tuixachden.png', 999000, 25, 8),
									(18, 5, 'caogotdo.png', 599000, 10, 9),
									(18, 5, 'caogotdo.png', 599000, 10, 10),
									(18, 5, 'caogotdo.png', 599000, 10, 11),
									(18, 5, 'caogotdo.png', 599000, 10, 12),
									(18, 5, 'caogotdo.png', 599000, 10, 13),
									(18, 5, 'caogotdo.png', 599000, 10, 14),
									(18, 2, 'caogotden.png', 599000, 10, 9),
									(18, 2, 'caogotden.png', 599000, 10, 10),
									(18, 2, 'caogotden.png', 599000, 10, 11),
									(18, 2, 'caogotden.png', 599000, 10, 12),
									(18, 2, 'caogotden.png', 599000, 10, 13),
									(18, 2, 'caogotden.png', 599000, 10, 14),
									(18, 9, 'caogotbe.png', 599000, 10, 9),
									(18, 9, 'caogotbe.png', 599000, 10, 10),
									(18, 9, 'caogotbe.png', 599000, 10, 11),
									(18, 9, 'caogotbe.png', 599000, 10, 12),
									(18, 9, 'caogotbe.png', 599000, 10, 13),
									(18, 9, 'caogotbe.png', 599000, 10, 14),
									(19, 1, 'gangtaytrang.png', 50000, 50, 8),
									(19, 2, 'gangtayden.png', 50000, 50, 8),
									(20, 9, 'mube.png', 189000, 50, 8),
									(20, 8, 'muxanhla.png', 189000, 50, 8),
									(20, 2, 'muden.png', 189000, 50, 8)


go

insert into dbo.GIAMGIA values	('5', '2025-12-1', '2025-12-25'),
								('10', '2025-12-1', '2025-12-25'),
								('15', '2025-12-1', '2025-12-25'),
								('20', '2025-12-1', '2025-12-25'),
								('25', '2025-12-1', '2025-12-25'),
								('30', '2025-12-1', '2025-12-25'),
								('50', '2025-12-1', '2025-12-25')
go
insert into dbo.HoaDon values (2, 2, null, '2025-12-4', N'140 Lê Trọng Tấn, Tân Phú, HCM', N'Đã hoàn thành', 1)
go
insert into dbo.CTHoaDon values (1, 1, 10, 4, 2, 469)
go


select *from SanPham

SELECT * FROM TaiKhoan

select * from HoaDon

select * from GiamGia;






