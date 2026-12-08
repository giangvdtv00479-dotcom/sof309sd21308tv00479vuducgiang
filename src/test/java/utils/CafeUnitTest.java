package utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tập trung các unit test cho những quy tắc độc lập của ứng dụng quán cà phê.
 * Chạy toàn bộ bằng Maven: mvn test.
 */
class CafeUnitTest {

    // Trạng thái và luồng chuyển trạng thái đơn hàng
    @Test
    void normalizesVietnameseStatusText() {
        assertEquals("DANGGIAO", OrderStatusUtils.normalize(" Đang giao "));
        assertEquals("DANGLAM", OrderStatusUtils.normalize("dang_lam"));
        assertEquals("", OrderStatusUtils.normalize(null));
    }

    @Test
    void recognizesWaitingPreparingDeliveryAndTerminalStatuses() {
        assertTrue(OrderStatusUtils.isWaitingForEmployee("Chờ nhận"));
        assertTrue(OrderStatusUtils.isBeingPrepared("Đang làm"));
        assertTrue(OrderStatusUtils.isDelivering("Đang giao"));
        assertTrue(OrderStatusUtils.isCompleted("Hoàn thành"));
        assertTrue(OrderStatusUtils.isCancelled("Đã hủy"));
    }

    @Test
    void reportsActiveOnlyForOrdersNotCompletedOrCancelled() {
        assertTrue(OrderStatusUtils.isActive("Đang làm"));
        assertFalse(OrderStatusUtils.isActive("Hoàn thành"));
        assertFalse(OrderStatusUtils.isActive("Đã hủy"));
    }

    @Test
    void permitsExpectedOrderWorkflowTransitions() {
        assertTrue(OrderStatusUtils.canTransition("Chờ nhận", "Đang làm"));
        assertTrue(OrderStatusUtils.canTransition("Đang làm", "Đang giao"));
        assertTrue(OrderStatusUtils.canTransition("Đang giao", "Hoàn thành"));
        assertTrue(OrderStatusUtils.canTransition("Chờ nhận", "Đã hủy"));
    }

    @Test
    void preventsChangesAfterTerminalStatusAndRejectsEmptyNextStatus() {
        assertFalse(OrderStatusUtils.canTransition("Hoàn thành", "Đang giao"));
        assertFalse(OrderStatusUtils.canTransition("Đã hủy", "Đang làm"));
        assertFalse(OrderStatusUtils.canTransition("Đang làm", " "));
    }

    // Vai trò, đường dẫn trang chính và tên hiển thị
    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "Quản lý", "MANAGER"})
    void recognizesManagerRoleNames(String role) {
        assertTrue(RoleUtils.isManagerRole(role));
    }

    @Test
    void recognizesOtherKnownRoles() {
        assertTrue(RoleUtils.isEmployeeRole("Nhân viên"));
        assertTrue(RoleUtils.isDeliveryRole("Giao hàng"));
        assertTrue(RoleUtils.isCustomerRole("Khách hàng"));
        assertFalse(RoleUtils.isManagerRole("KHACHHANG"));
        assertFalse(RoleUtils.isEmployeeRole(null));
    }

    @ParameterizedTest
    @CsvSource({
            "'Quản lý', '/dashboard', 'Quản lý'",
            "'Nhân viên', '/nhanvien-home', 'Nhân viên'",
            "'Giao hàng', '/giaohang-home', 'Giao hàng'",
            "'Khách hàng', '/customer-shop', 'Khách hàng'",
            "'unknown', '/login', 'unknown'"
    })
    void mapsRoleToHomeAndDisplayText(String role, String homePath, String displayText) {
        assertEquals(homePath, RoleUtils.homePath(role));
        assertEquals(displayText, RoleUtils.displayRole(role));
    }

    @Test
    void safelyHandlesNullRole() {
        assertEquals("", RoleUtils.displayRole(null));
        assertEquals("/login", RoleUtils.homePath(null));
    }

    // Băm và so khớp mật khẩu
    @Test
    void hashesPasswordWithDifferentSaltEachTime() {
        String password = "Cafe-Test-2026!";
        String firstHash = PasswordUtils.hash(password);
        String secondHash = PasswordUtils.hash(password);

        assertTrue(PasswordUtils.isHashed(firstHash));
        assertTrue(firstHash.startsWith("PBKDF2$"));
        assertFalse(firstHash.contains(password));
        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void matchesCorrectPasswordAndRejectsWrongPassword() {
        String storedHash = PasswordUtils.hash("Cafe-Test-2026!");

        assertTrue(PasswordUtils.matches("Cafe-Test-2026!", storedHash));
        assertFalse(PasswordUtils.matches("wrong-password", storedHash));
    }

    @Test
    void supportsLegacyPlainTextWhileRejectingMismatch() {
        assertTrue(PasswordUtils.matches("legacy-pass", "legacy-pass"));
        assertFalse(PasswordUtils.matches("different-pass", "legacy-pass"));
    }

    @Test
    void handlesNullAndMalformedHashHeader() {
        assertFalse(PasswordUtils.isHashed(null));
        assertFalse(PasswordUtils.matches(null, "stored"));
        assertFalse(PasswordUtils.matches("password", null));
        assertFalse(PasswordUtils.matches("password", "PBKDF2$not-a-number$salt$hash"));
    }

    // Mã OTP
    @Test
    void generatesExactlySixDigitsIncludingPossibleLeadingZero() {
        String code = OtpUtils.generateSixDigitCode();

        assertTrue(code.matches("\\d{6}"), "OTP phải gồm đúng 6 chữ số");
    }

    // Ảnh banner và carousel
    @Test
    void acceptsSupportedImageExtensionsWithoutCaseSensitivity() {
        assertTrue(BannerImageUtil.isSupportedImageName("banner.PNG"));
        assertTrue(BannerImageUtil.isSupportedImageName("photo.jpeg"));
        assertTrue(BannerImageUtil.isSupportedImageName("promo.webp"));
        assertTrue(BannerImageUtil.isSupportedImageName("animation.gif"));
    }

    @Test
    void rejectsUnsupportedOrMissingFileNames() {
        assertFalse(BannerImageUtil.isSupportedImageName("notes.txt"));
        assertFalse(BannerImageUtil.isSupportedImageName(null));
    }

    @Test
    void repeatsTwoImagesInReverseOrderForCarousel() {
        List<String> input = List.of("first.png", "second.png");

        assertEquals(
                List.of("first.png", "second.png", "second.png", "first.png"),
                BannerImageUtil.buildPromoBannerCarouselImages(input)
        );
        assertEquals(2, input.size(), "Không được sửa danh sách đầu vào");
    }

    @Test
    void leavesOtherImageCountsAloneAndHandlesNull() {
        List<String> threeImages = List.of("one.png", "two.png", "three.png");

        assertEquals(threeImages, BannerImageUtil.buildPromoBannerCarouselImages(threeImages));
        assertEquals(List.of(), BannerImageUtil.buildPromoBannerCarouselImages(null));
    }

    @Test
    void rejectsAnEmptyProductCodeWithAnException() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductAvailabilityStore.setActive(" ", false));
    }

    @Test
    void roleHomePathRuleFinishesWithinTheTimeout() {
        assertTimeoutPreemptively(Duration.ofSeconds(1),
                () -> assertEquals("/dashboard", RoleUtils.homePath("ADMIN")));
    }
}
