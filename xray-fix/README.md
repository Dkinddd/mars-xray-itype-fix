# Bản vá lỗi hiển thị MIPS X-Ray

Công cụ MIPS X-Ray vẽ sai đường dữ liệu của lệnh I-type. Thư mục này chứa bản vá và phần kiểm chứng đi kèm.

Mã nguồn gốc lấy từ https://github.com/dpetersanderson/MARS tại commit `1cacc52`. File bị sửa là `MipsXRayOpcode.xml` ở thư mục gốc repo, nơi lưu màu của từng đoạn dây theo loại lệnh.

## Ba lỗi

Nhập `addiu $s4, $zero, 6`, mở Tools rồi MIPS X-Ray, bấm Connect to MIPS, assemble và chạy từng bước thì thấy ba chỗ sai.

Đầu ra của MUX chọn thanh ghi đích (vertex 56, tên `*REG3`) có màu cam `255#127#36`. Đó là màu dây bit 15 đến 11. Lệnh I-type không có trường rd, bit 15 đến 11 nằm trong hằng số 16 bit, nên thanh ghi đích phải lấy từ rt. Màu đúng là `0#0#255`, trùng màu dây rt ở vertex 26, 27 và 29.

Dây điều khiển RegDst (vertex 44, 53, 54, 55) màu đỏ, tức Active. Với `addiu` thì RegDst bằng 0 nên bốn đoạn dây này phải xám.

Dây điều khiển ALUSrc (vertex 51, 59) màu xám, tức Inactive. ALU phải nhận hằng số mở rộng dấu, ALUSrc bằng 1, nên hai đoạn dây này phải đỏ.

## Các dòng đã đổi

| Vertex | Tên | Dòng | Trường | Trước | Sau |
|---|---|---|---|---|---|
| 44 | `*SIG_CTRL_MUXA1` | 1102 | `color_Itype` | `255#000#000` | `100#100#100` |
| 51 | `*SIG_CTRL_MUXD` | 1207 | `color_Itype` | `100#100#100` | `255#0#0` |
| 51 | `*SIG_CTRL_MUXD` | 1210 | `color_LOADtype` | `100#100#100` | `255#0#0` |
| 51 | `*SIG_CTRL_MUXD` | 1211 | `color_STOREtype` | `100#100#100` | `255#0#0` |
| 53 | `*SIG_CTRL_MUXA2` | 1237 | `color_Itype` | `255#000#000` | `100#100#100` |
| 54 | `*SIG_CTRL_MUXA3` | 1252 | `color_Itype` | `255#000#000` | `100#100#100` |
| 55 | `*SIG_CTRL_MUXA4` | 1267 | `color_Itype` | `255#000#000` | `100#100#100` |
| 56 | `*REG3` | 1282 | `color_Itype` | `255#127#36` | `0#0#255` |
| 59 | `*SIG_CTRL_MUXD2` | 1327 | `color_Itype` | `100#100#100` | `255#0#0` |
| 59 | `*SIG_CTRL_MUXD2` | 1330 | `color_LOADtype` | `100#100#100` | `255#0#0` |
| 59 | `*SIG_CTRL_MUXD2` | 1331 | `color_STOREtype` | `100#100#100` | `255#0#0` |

Bốn dòng `color_LOADtype` và `color_STOREtype` nằm ngoài ba lỗi ban đầu. Lệnh `lw` và `sw` tính địa chỉ bằng base cộng offset nên ALUSrc bằng 1, trong khi chính file này đã vẽ nhánh dữ liệu tương ứng: vertex 73 và 74 mang màu `139#115#85` của đường sign-extend cho cả LOAD lẫn STORE. Dây điều khiển xám trong khi hằng số vẫn chảy qua MUX là mâu thuẫn ngay trong một file.

## Cách kiểm chứng

Hai chương trình trong `tools/` chạy qua chính lớp `MipsXray$DatapathAnimation` của MARS thay vì đọc XML suông.

`XrayColorCheck.java` dựng đối tượng animation bằng reflection, để constructor tự gọi `loadHashMapValues()` và `importXmlDatapathMap()`, rồi đọc `vertexList` ra và in màu từng vertex. Kết quả với `addiu $s4, $zero, 6` sau khi vá: vertex 44, 53, 54, 55 xám, vertex 51 và 59 đỏ, vertex 56 bằng `0,0,255`. Lệnh `add` giữ nguyên RegDst đỏ, ALUSrc xám, MUX đích ra `0,191,255` của nhánh rd.

`XrayRender.java` vẽ lại trạng thái cuối của đường dữ liệu lên `images/datapath.png`, dùng đúng các đối tượng `Vertex` đó và đúng vòng `fillRect` trong `paintComponent()`. Bốn ảnh trong `images/` sinh ra từ chương trình này.

Chạy chương trình thử trong chế độ dòng lệnh cho kết quả đúng:

```
java -jar Mars.jar nc xray_test.asm $s1 $s4 $t0 $t1
$s1  0x00000002      $s4  0x00000006
$t0  0x00000008      $t1  0x00000007
```

## Nội dung thư mục

| File | Mô tả |
|---|---|
| `MipsXRayOpcode.patch` | diff của riêng phần sửa XML |
| `images/0_so_sanh_addiu.png` | ảnh cắt cận cảnh, trái trước phải sau |
| `images/1_addiu_TRUOC_khi_sua.png` | toàn cảnh đường dữ liệu khi chưa vá |
| `images/2_addiu_SAU_khi_sua.png` | toàn cảnh sau khi vá |
| `images/3_add_SAU_khi_sua.png` | lệnh R-type sau khi vá, để đối chiếu |
| `tools/XrayColorCheck.java` | in màu từng vertex theo opcode |
| `tools/XrayRender.java` | render đường dữ liệu ra PNG |

Chương trình thử nằm ở `xray_test.asm` tại thư mục gốc repo.

## Dựng lại

```
javac -nowarn -encoding UTF-8 -d build $(find . -name "*.java")
jar cfm Mars.jar mainclass.txt -C build . PseudoOps.txt Config.properties \
    Syscall.properties Settings.properties MARSlicense.txt MipsXRayOpcode.xml \
    registerDatapath.xml controlDatapath.xml ALUcontrolDatapath.xml docs help images
java -jar Mars.jar
```

Biên dịch sạch với JDK 27, chỉ còn note về deprecated và unchecked. Chạy `java -jar Mars.jar` không kèm tham số thì ra giao diện, có kèm tên file thì MARS chuyển sang chế độ dòng lệnh rồi thoát.

Chạy `XrayColorCheck` và `XrayRender`:

```
javac -cp Mars.jar -d out xray-fix/tools/XrayColorCheck.java xray-fix/tools/XrayRender.java
java -cp "Mars.jar;out" mars.tools.XrayColorCheck
java -cp "Mars.jar;out" mars.tools.XrayRender 00100100000101000000000000000110 datapath.png "addiu"
```

Hai file này khai báo `package mars.tools` để chạm được vào lớp package-private của MARS, nên khi biên dịch phải đặt đúng đường dẫn thư mục hoặc để `javac` tự xếp qua `-d`.

## Một lỗi khác chưa sửa

Với `color_BRANCHtype`, vertex 73 và 74 vẫn mang màu `139#115#85` của nhánh sign-extend, tức `beq` được vẽ như đang đưa hằng số vào ALU thay cho giá trị thanh ghi thứ hai. Dây điều khiển ALUSrc của branch thì đúng, vẫn xám. Đây là lỗi riêng của đường dữ liệu branch, nằm ngoài phạm vi bản vá này.
