BÁO CÁO DỰ ÁN: GAME CỜ CARO 15x15 - ANDROID

1. Giới thiệu đề tài

Bài toán: Xây dựng trò chơi Cờ Caro (Gomoku) trên nền tảng Android với ngôn ngữ Java, tập trung vào việc xử lý đồ họa Custom View, xây dựng AI đối thủ và lưu trữ dữ liệu người dùng.

Mục tiêu:

Xây dựng bàn cờ 15x15 bằng Custom View và Canvas thay vì GridLayout.
Hỗ trợ 2 chế độ chơi: Người với Người (PvP) và Người với Máy (PvAI).
Xây dựng AI đối thủ dựa trên thuật toán Heuristic (chấm điểm nước đi).
Lưu trữ lịch sử ván đấu bằng SQLite.
Tích hợp âm thanh tổng hợp bằng AudioTrack.

2. Dữ liệu (Game State)

Vì đây là ứng dụng Game, dữ liệu không phải file tĩnh mà là các trạng thái được quản lý liên tục:

board[15][15] (int[][]): Mảng 2 chiều lưu trạng thái từng ô trên bàn cờ. Giá trị 0 = ô trống, 1 = quân X, 2 = quân O.
currentPlayer (int): Biến lưu lượt chơi hiện tại, luân phiên giữa PLAYER_X (1) và PLAYER_O (2).
gameOver (boolean): Cờ đánh dấu ván đấu đã kết thúc, ngăn người chơi tiếp tục đặt quân.
totalMoves (int): Đếm tổng số nước đã đi trong ván, dùng để lưu vào lịch sử.
winningCells (List<int[]>): Danh sách tọa độ các ô tạo thành hàng thắng, dùng để highlight màu vàng.
Lịch sử SQLite: Bảng match_history lưu chế độ chơi, kết quả, số nước đi và thời gian mỗi ván.

3. Quy trình thực hiện (Pipeline)

Tiền xử lý (Input):
onTouchEvent trong GameBoardView tiếp nhận tọa độ pixel khi người chơi chạm màn hình → Chia cho cellSize để quy đổi ra hàng/cột → Gọi OnCellClickListener thông báo về MainActivity.

Xử lý Logic (Game Loop):
MainActivity nhận hàng/cột → Kiểm tra ô có trống không → Ghi vào board[][] → Gọi checkWin() quét 4 hướng từ ô vừa đánh → Nếu chưa thắng thì đổi lượt, nếu là chế độ PvAI thì kích hoạt AI sau 450ms.

AI (Heuristic Engine):
GomokuAI ưu tiên theo 3 bước: (1) Tìm nước thắng ngay → (2) Tìm nước chặn đối thủ sắp thắng → (3) Chấm điểm tất cả ô trống gần quân đã đánh theo tiêu chí tấn công và phòng thủ, chọn ô điểm cao nhất.

Kiểm tra (Evaluation):

5 quân liên tiếp cùng người chơi theo bất kỳ hướng nào → Thắng.
Tất cả 225 ô đã được đánh → Hòa.

Kết quả hiển thị (Rendering):
onDraw trong GameBoardView vẽ lưới, quân X/O và highlight ô thắng lên Canvas mỗi khi invalidate() được gọi.

4. Mô hình / Thuật toán sử dụng

Dự án sử dụng thuật toán Heuristic chấm điểm kết hợp với kiến trúc Custom View Drawing:

Lý do không dùng Minimax: Bàn 15x15 có tới 225 ô, không gian trạng thái quá lớn để duyệt cây trạng thái đầy đủ. Minimax chỉ phù hợp với bàn 3x3 (tối đa 9 nước). Heuristic phản hồi gần như tức thì và đủ mạnh để thách thức người chơi bình thường.

Bảng điểm Heuristic:

Số quân liên tiếpHở 2 đầuHở 1 đầuBít 2 đầu5 (thắng)100.000100.000100.000410.00010.000031.00010002501001510

AI tính điểm cho cả tấn công lẫn phòng thủ, nhân điểm phòng thủ thêm 1.1 lần để ưu tiên chặn khi thế cờ ngang nhau.

Cơ chế kiểm tra thắng: Từ ô vừa đánh, quét theo 4 hướng (ngang, dọc, chéo chính, chéo phụ), đếm quân liên tiếp về cả 2 phía. Nếu tổng ≥ 5 thì thắng. Cách này hiệu quả hơn duyệt toàn bộ bàn cờ vì chỉ cần kiểm tra xung quanh ô vừa đặt.

5. Kết quả đạt được

Giao diện: Theme tối hiện đại với nền #0F0E17, quân X màu san hô #FF6B6B, quân O màu teal #4ECDC4. Các thành phần dùng CardView bo góc, không dùng Button mặc định của Android.

Chế độ chơi:

PvP: 2 người chơi trên cùng 1 thiết bị, hỗ trợ đặt tên riêng, tên được lưu SharedPreferences cho lần sau.
PvAI: Người luôn đi trước (quân X), AI phản hồi sau 450ms giả lập "suy nghĩ".

Lưu trữ: Lịch sử toàn bộ ván đấu được lưu vào SQLite, hiển thị bằng RecyclerView với thông tin chế độ chơi, kết quả, số nước đi và thời gian. Hỗ trợ xóa toàn bộ lịch sử.

Âm thanh: Tổng hợp âm thanh trực tiếp bằng AudioTrack (sóng sin), không cần file .mp3/.wav. Gồm 3 loại: tiếng đặt quân (80ms), giai điệu thắng (3 nốt C-E-G), âm hòa (2 nốt đi xuống). Có nút 🔊/🔇 tắt/bật ngay trong màn hình chơi.

Hiệu năng: Bàn cờ 225 ô được vẽ bằng Canvas duy nhất thay vì 225 Button, tiết kiệm bộ nhớ đáng kể.

6. Hướng dẫn chạy

Cài đặt môi trường:

Cài đặt Android Studio (phiên bản Ladybug hoặc mới hơn).
Sử dụng Android SDK 30 trở lên.
Thiết bị giả lập hoặc máy thật chạy Android 7.0+.

Cách chạy:

Mở dự án trong Android Studio.
Chờ Gradle đồng bộ hóa (Sync).
Nhấn nút Run (Shift + F10).
Màn hình đầu tiên hiện ra cho phép chọn chế độ chơi hoặc xem lịch sử.

Thao tác: Chạm vào ô trên bàn cờ để đặt quân. Nút "Ván mới" để chơi lại mà không cần quay về màn hình chính.

7. Cấu trúc thư mục dự án

app/src/main/java/com/example/tictactoe5x5/
├── ModeSelectActivity.java # Màn hình chọn chế độ chơi (mở đầu app)
├── MainActivity.java # Màn hình chơi chính, quản lý logic ván đấu
├── GameBoardView.java # [Core] Custom View vẽ bàn cờ bằng Canvas
├── GomokuAI.java # Thuật toán AI Heuristic chấm điểm nước đi
├── HistoryActivity.java # Màn hình xem lịch sử ván đấu
├── HistoryAdapter.java # RecyclerView Adapter cho danh sách lịch sử
├── DatabaseHelper.java # Quản lý SQLite lưu lịch sử ván đấu
└── SoundManager.java # Tổng hợp và phát âm thanh bằng AudioTrack

app/src/main/res/
├── layout/
│ ├── activity_mode_select.xml # Giao diện màn hình chọn chế độ
│ ├── activity_main.xml # Giao diện màn hình chơi
│ ├── activity_history.xml # Giao diện màn hình lịch sử
│ ├── item_history.xml # Giao diện 1 dòng trong danh sách lịch sử
│ └── dialog_player_names.xml # Giao diện dialog nhập tên người chơi
└── values/
├── colors.xml # Bảng màu toàn app (theme tối)
└── strings.xml # Toàn bộ chuỗi văn bản

8. Tác giả

Họ và tên:Bùi Đăng Huy mã sv:10123154,mã lớp:12523W.2
