package com.example.data.local

import com.example.R
import com.example.model.AspectRatioPreset
import com.example.model.CompositionGridType
import com.example.model.CompositionSketchStyle
import com.example.model.InspirationCategory
import com.example.model.InspirationSample
import com.example.model.PhotoQuest
import com.example.model.ScenePreset

object CuratedContentRepository {

    val dailyQuests: List<PhotoQuest> = emptyList()

    val inspirationSamples: List<InspirationSample> = listOf(
        InspirationSample(
            id = "insp_thirds",
            titleVi = "Ánh mắt giờ vàng trên phố cổ",
            photographerVi = "Minh Khôi",
            ruleLabelVi = "Quy tắc 1/3 & Khoảng thở",
            gridType = CompositionGridType.RULE_OF_THIRDS,
            preset = ScenePreset.PORTRAIT,
            drawableRes = R.drawable.img_sample_thirds,
            lensInfo = "2x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Chủ thể đứng đúng trục dọc 1/3 bên phải, mắt nằm gần giao điểm vàng phía trên.",
                "2/3 khung hình bên trái được chừa trống hướng theo ánh nhìn (Lead Room), tạo cảm giác kể chuyện.",
                "Ánh sáng xiên giờ vàng tách viền tóc khỏi hậu cảnh mờ tự nhiên."
            ),
            focalPointX = 0.69f,
            focalPointY = 0.34f,
            category = InspirationCategory.PORTRAIT,
            recommendedZoom = 2.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4
        ),
        InspirationSample(
            id = "insp_leading",
            titleVi = "Đường dẫn đá cuội hướng vòm cổng",
            photographerVi = "Hải Yến",
            ruleLabelVi = "Đường dẫn chữ S",
            gridType = CompositionGridType.LEADING_LINES,
            preset = ScenePreset.STREET,
            drawableRes = R.drawable.img_sample_leading_lines,
            lensInfo = "1x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Hai mép vỉa hè uốn cong hình chữ S dẫn mắt người xem đi từ tiền cảnh tới mái vòm.",
                "Ánh đèn ấm tương phản tự nhiên với bầu trời xanh chạng vạng (Blue Hour).",
                "Giữ hai mép khung sạch, không để cột điện hay vật thừa lọt vào."
            ),
            focalPointX = 0.50f,
            focalPointY = 0.55f,
            category = InspirationCategory.STREET,
            recommendedZoom = 1.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4
        ),
        InspirationSample(
            id = "insp_golden",
            titleVi = "Xoắn ốc cầu thang đón nắng chiều",
            photographerVi = "Tuấn Anh",
            ruleLabelVi = "Xoắn ốc Fibonacci",
            gridType = CompositionGridType.GOLDEN_RATIO,
            preset = ScenePreset.LANDSCAPE,
            drawableRes = R.drawable.img_sample_golden_ratio,
            lensInfo = "0.6x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Dùng ống siêu rộng 0.5x/0.6x để gom trọn vòng cong cầu thang vào khung.",
                "Tay vịn ôm khít theo đường xoắn ốc Tỷ lệ vàng hướng về lõi giếng trời.",
                "Bóng nắng tạo nhịp điệu hình học rõ nét giữa vùng sáng và vùng tối."
            ),
            focalPointX = 0.53f,
            focalPointY = 0.62f,
            category = InspirationCategory.ARCHITECTURE,
            recommendedZoom = 0.6f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4
        ),
        InspirationSample(
            id = "insp_frame",
            titleVi = "Góc cà phê sáng qua ô cửa gỗ",
            photographerVi = "Lan Phương",
            ruleLabelVi = "Khung trong khung",
            gridType = CompositionGridType.FRAME_IN_FRAME,
            preset = ScenePreset.FOOD,
            drawableRes = R.drawable.img_sample_frame_in_frame,
            lensInfo = "1x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Khung cửa gỗ tối đóng vai trò khung tự nhiên tách biệt góc bàn tĩnh vật và khu vườn.",
                "Tách bạch 3 lớp chiều sâu: bàn gỗ (tiền cảnh) — khung cửa (trung cảnh) — sân nắng (hậu cảnh).",
                "Đặt tách cà phê và bánh dọc theo đường 1/3 đáy ảnh để khung hình cân bằng."
            ),
            focalPointX = 0.54f,
            focalPointY = 0.72f,
            category = InspirationCategory.STILL_LIFE,
            recommendedZoom = 1.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4
        ),
        InspirationSample(
            id = "insp_symmetry_mirror",
            titleVi = "Phản chiếu đối xứng mặt hồ lúc chạng vạng",
            photographerVi = "Đức Bảo",
            ruleLabelVi = "Đối xứng gương",
            gridType = CompositionGridType.SYMMETRY,
            preset = ScenePreset.LANDSCAPE,
            lensInfo = "1x · RAW · 16:9",
            breakdownPointsVi = listOf(
                "Đặt đường chân trời đúng chính giữa khung hình để hai nửa trên–dưới cân bằng tuyệt đối.",
                "Hạ thấp máy sát mặt nước giúp ảnh phản chiếu sắc nét như tấm gương.",
                "Dùng thước cân bằng điện tử về 0° trước khi bấm chụp."
            ),
            focalPointX = 0.50f,
            focalPointY = 0.50f,
            category = InspirationCategory.LANDSCAPE,
            recommendedZoom = 1.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_16_9,
            sketchStyle = CompositionSketchStyle.SYMMETRY_REFLECTION
        ),
        InspirationSample(
            id = "insp_golden_tri_stairs",
            titleVi = "Người bước trên cầu thang tam giác vàng",
            photographerVi = "Quốc Huy",
            ruleLabelVi = "Tam giác vàng",
            gridType = CompositionGridType.GOLDEN_TRIANGLES,
            preset = ScenePreset.STREET,
            lensInfo = "2x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Canh tay vịn cầu thang chạy đúng đường chéo từ góc dưới trái lên góc trên phải.",
                "Chờ người đi bộ bước đúng vào điểm giao nhau vuông góc của tam giác vàng.",
                "Zoom 2x để loại bỏ chi tiết rối hai bên và tăng tính đồ họa."
            ),
            focalPointX = 0.34f,
            focalPointY = 0.58f,
            category = InspirationCategory.STREET,
            recommendedZoom = 2.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4,
            sketchStyle = CompositionSketchStyle.GOLDEN_TRIANGLE_STAIRS
        ),
        InspirationSample(
            id = "insp_diagonal_shadow",
            titleVi = "Nhịp điệu bóng nắng chéo buổi chiều",
            photographerVi = "Thanh Tâm",
            ruleLabelVi = "Đường chéo động",
            gridType = CompositionGridType.DIAGONAL_DYNAMIC,
            preset = ScenePreset.STREET,
            lensInfo = "3x · RAW · 1:1",
            breakdownPointsVi = listOf(
                "Các mảng sáng tối cắt chéo tạo năng lượng chuyển động mạnh cho khung hình.",
                "Giảm EV xuống -1 để bóng đổ sâu hơn và làm nổi bật chủ thể bước qua vệt sáng.",
                "Cắt tỉ lệ vuông 1:1 giúp bức ảnh đậm chất nhiếp ảnh tối giản."
            ),
            focalPointX = 0.56f,
            focalPointY = 0.56f,
            category = InspirationCategory.STREET,
            recommendedZoom = 3.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_1_1,
            sketchStyle = CompositionSketchStyle.DIAGONAL_SHADOWS
        ),
        InspirationSample(
            id = "insp_center_window",
            titleVi = "Chân dung ngược sáng khung cửa sổ",
            photographerVi = "Ngọc Anh",
            ruleLabelVi = "Chân dung tâm",
            gridType = CompositionGridType.CENTER_PORTRAIT,
            preset = ScenePreset.PORTRAIT,
            lensInfo = "2x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Đặt chủ thể chính giữa khung cửa sáng để mắt người xem khóa thẳng vào trung tâm.",
                "Đo sáng vào nền sáng ngoài cửa sổ (EV -1 hoặc -2) để tạo bóng đổ nghệ thuật.",
                "Zoom 2x hạn chế méo khuôn mặt và làm đường khung cửa thẳng tắp."
            ),
            focalPointX = 0.50f,
            focalPointY = 0.42f,
            category = InspirationCategory.PORTRAIT,
            recommendedZoom = 2.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4,
            sketchStyle = CompositionSketchStyle.CENTER_PORTRAIT_WINDOW
        ),
        InspirationSample(
            id = "insp_minimal_horizon",
            titleVi = "Biển lặng & Không gian âm tối giản",
            photographerVi = "Phương Thảo",
            ruleLabelVi = "Khoảng trống tối giản",
            gridType = CompositionGridType.RULE_OF_THIRDS,
            preset = ScenePreset.LANDSCAPE,
            lensInfo = "3x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Chừa 70% bầu trời trống (Negative Space) để tạo cảm giác tĩnh lặng, phóng khoáng.",
                "Hạ đường chân trời xuống đúng đường ngang 1/3 phía dưới.",
                "Một chi tiết nhỏ (mặt trời hoặc con thuyền) làm điểm neo thị giác hoàn hảo."
            ),
            focalPointX = 0.67f,
            focalPointY = 0.34f,
            category = InspirationCategory.LANDSCAPE,
            recommendedZoom = 3.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4,
            sketchStyle = CompositionSketchStyle.MINIMAL_HORIZON
        ),
        InspirationSample(
            id = "insp_ultrawide_arch",
            titleVi = "Ngước nhìn cao ốc góc siêu rộng",
            photographerVi = "Hoàng Nam",
            ruleLabelVi = "Phối cảnh hội tụ",
            gridType = CompositionGridType.SYMMETRY,
            preset = ScenePreset.LANDSCAPE,
            lensInfo = "0.5x/0.6x · RAW · Full",
            breakdownPointsVi = listOf(
                "Chuyển sang góc siêu rộng (0.5x hoặc 0.6x tùy máy) để lấy toàn bộ đường nét vươn lên trời.",
                "Đứng chính giữa khe giữa các tòa nhà để các đường cạnh hội tụ vào tâm khung.",
                "Dùng tỉ lệ Full để tối đa hóa chiều cao ấn tượng của công trình."
            ),
            focalPointX = 0.50f,
            focalPointY = 0.45f,
            category = InspirationCategory.ARCHITECTURE,
            recommendedZoom = 0.5f,
            targetAspectRatio = AspectRatioPreset.RATIO_FULL,
            sketchStyle = CompositionSketchStyle.ULTRAWIDE_ARCHITECTURE
        ),
        InspirationSample(
            id = "insp_flatlay_coffee",
            titleVi = "Góc bàn cà phê chụp thẳng từ trên xuống",
            photographerVi = "Khánh Linh",
            ruleLabelVi = "Tỷ lệ vàng Flatlay",
            gridType = CompositionGridType.GOLDEN_RATIO,
            preset = ScenePreset.FOOD,
            lensInfo = "1x · RAW · 1:1",
            breakdownPointsVi = listOf(
                "Giữ điện thoại song song tuyệt đối với mặt bàn để không bị méo phối cảnh.",
                "Đặt ly cà phê làm điểm nhấn chính ở 1/3 trái, sổ tay và phụ kiện ở đối diện.",
                "Chụp bằng RAW giữ nguyên sắc gỗ và ánh sáng tự nhiên bên cửa sổ."
            ),
            focalPointX = 0.38f,
            focalPointY = 0.46f,
            category = InspirationCategory.STILL_LIFE,
            recommendedZoom = 1.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_1_1,
            sketchStyle = CompositionSketchStyle.FLATLAY_COFFEE
        ),
        InspirationSample(
            id = "insp_night_lines",
            titleVi = "Đường ray phố đêm & Đèn vàng hội tụ",
            photographerVi = "Minh Quân",
            ruleLabelVi = "Đường dẫn phố đêm",
            gridType = CompositionGridType.LEADING_LINES,
            preset = ScenePreset.STREET,
            lensInfo = "1x · RAW · 16:9",
            breakdownPointsVi = listOf(
                "Xoay ngang điện thoại, chọn tỉ lệ 16:9 mang cảm giác khung hình phim điện ảnh.",
                "Dùng vạch kẻ đường hoặc ray tàu làm trục hút mắt về cụm đèn phía xa.",
                "Chạm màn hình khóa sáng vào vùng đèn để giữ chi tiết không bị cháy lóa."
            ),
            focalPointX = 0.50f,
            focalPointY = 0.42f,
            category = InspirationCategory.STREET,
            recommendedZoom = 1.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_16_9,
            sketchStyle = CompositionSketchStyle.NIGHT_STREET_LINES
        ),
        InspirationSample(
            id = "insp_layered_mountains",
            titleVi = "Lớp núi xa gần lúc hoàng hôn",
            photographerVi = "Trung Kiên",
            ruleLabelVi = "Chiều sâu nhiều lớp",
            gridType = CompositionGridType.RULE_OF_THIRDS,
            preset = ScenePreset.LANDSCAPE,
            lensInfo = "5x · RAW · 16:9",
            breakdownPointsVi = listOf(
                "Zoom xa 3x–5x để nén không gian, kéo các dãy núi xa gần xếp chồng rõ nét.",
                "Mỗi lớp núi chuyển sắc từ đậm (gần) sang nhạt (xa) tạo hiệu ứng không khí (Atmospheric Depth).",
                "Đặt vầng mặt trời gần điểm giao 1/3 phía trên phải."
            ),
            focalPointX = 0.68f,
            focalPointY = 0.28f,
            category = InspirationCategory.LANDSCAPE,
            recommendedZoom = 5.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_16_9,
            sketchStyle = CompositionSketchStyle.LAYERED_MOUNTAINS
        ),
        InspirationSample(
            id = "insp_silhouette_arch",
            titleVi = "Bóng người qua vòm cổng nắng sớm",
            photographerVi = "Mỹ Duyên",
            ruleLabelVi = "Khung vòm ngược sáng",
            gridType = CompositionGridType.FRAME_IN_FRAME,
            preset = ScenePreset.PORTRAIT,
            lensInfo = "2x · RAW · 3:4",
            breakdownPointsVi = listOf(
                "Tận dụng mái vòm tối để đóng khung tự nhiên xung quanh bóng người ngược sáng.",
                "Giữ phần tường tiền cảnh thật tối nhằm dẫn 100% ánh nhìn vào vầng sáng trung tâm.",
                "Chờ chủ thể bước ra đúng giữa đáy vòm rồi mới bấm máy."
            ),
            focalPointX = 0.50f,
            focalPointY = 0.66f,
            category = InspirationCategory.ARCHITECTURE,
            recommendedZoom = 2.0f,
            targetAspectRatio = AspectRatioPreset.RATIO_3_4,
            sketchStyle = CompositionSketchStyle.SILHOUETTE_ARCH
        )
    )
}
