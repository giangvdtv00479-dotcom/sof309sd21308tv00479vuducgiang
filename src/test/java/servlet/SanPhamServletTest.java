package servlet;

import dao.SanPhamDAO;
import entity.LichSuGiaSanPham;
import entity.SanPham;
import entity.TaiKhoan;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import utils.ProductAvailabilityStore;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SanPhamServletTest {

    @Test
    void listsProductsUsingTheKeywordFilter() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("NHANVIEN");
        SanPham product = product("SP01", "Latte");
        when(context.request.getParameter("keyword")).thenReturn(" latte ");
        when(dao.findByKeyword(" latte ")).thenReturn(List.of(product));

        new SanPhamServlet(dao).doGet(context.request, context.response);

        verify(dao).findByKeyword(" latte ");
        verify(context.request).setAttribute("keyword", "latte");
        verify(context.request).setAttribute("dsSanPham", List.of(product));
        verify(context.dispatcher).forward(context.request, context.response);
    }

    @Test
    void usesLowStockQueryWhenTheFilterIsEnabled() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        when(context.request.getParameter("keyword")).thenReturn("tra");
        when(context.request.getParameter("lowStock")).thenReturn("1");
        when(dao.findLowStockByKeyword("tra")).thenReturn(List.of());

        new SanPhamServlet(dao).doGet(context.request, context.response);

        verify(dao).findLowStockByKeyword("tra");
        verify(context.request).setAttribute("lowStockOnly", true);
        verify(dao, never()).findByKeyword(any());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "''|10000|5|Tên sản phẩm không được để trống!",
            "Latte|-1|5|Đơn giá không được nhỏ hơn 0!",
            "Latte|abc|5|Đơn giá phải là số hợp lệ!",
            "Latte|10000|-1|Số lượng tồn không được nhỏ hơn 0!",
            "Latte|10000|1.5|Số lượng tồn phải là số nguyên!"
    }, delimiter = '|')
    void rejectsInvalidProductValues(String name, String price, String stock, String expectedError)
            throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        prepareProductForm(context.request, "create", "SP_TEST", name, price, stock);
        when(dao.existsById("SP_TEST")).thenReturn(false);

        new SanPhamServlet(dao).doPost(context.request, context.response);

        verify(context.request).setAttribute("error", expectedError);
        verify(context.dispatcher).forward(context.request, context.response);
        verify(dao, never()).create(any(SanPham.class));
    }

    @Test
    void createsValidProductAndRedirectsToTheProductList() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        prepareProductForm(context.request, "create", "SP_TEST", "Latte test", "12500", "7");
        when(dao.existsById("SP_TEST")).thenReturn(false);

        try (MockedStatic<ProductAvailabilityStore> availability = mockStatic(ProductAvailabilityStore.class)) {
            new SanPhamServlet(dao).doPost(context.request, context.response);

            ArgumentCaptor<SanPham> productCaptor = ArgumentCaptor.forClass(SanPham.class);
            verify(dao).create(productCaptor.capture());
            assertEquals("SP_TEST", productCaptor.getValue().getMaSP());
            assertEquals("Latte test", productCaptor.getValue().getTenSP());
            assertEquals(new BigDecimal("12500"), productCaptor.getValue().getDonGia());
            assertEquals(7, productCaptor.getValue().getSoLuongTon());
            availability.verify(() -> ProductAvailabilityStore.setActive("SP_TEST", true));
        }

        verify(context.response).sendRedirect("/QuanLyCafe/sanpham");
    }

    @Test
    void updatesProductWithoutWritingPriceHistoryWhenPriceIsUnchanged() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        SanPham existing = product("SP01", "Latte cu");
        existing.setDonGia(new BigDecimal("10000"));
        when(dao.findById("SP01")).thenReturn(existing);
        prepareProductForm(context.request, "update", "SP01", "Latte moi", "10000", "8");

        new SanPhamServlet(dao).doPost(context.request, context.response);

        verify(dao).update(existing);
        verify(dao, never()).updateWithHistory(any(SanPham.class), any(LichSuGiaSanPham.class));
        verify(context.response).sendRedirect("/QuanLyCafe/sanpham");
    }

    @Test
    void writesPriceHistoryWhenProductPriceChanges() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        SanPham existing = product("SP01", "Latte");
        existing.setDonGia(new BigDecimal("10000"));
        when(dao.findById("SP01")).thenReturn(existing);
        prepareProductForm(context.request, "update", "SP01", "Latte", "12000", "8");

        new SanPhamServlet(dao).doPost(context.request, context.response);

        ArgumentCaptor<LichSuGiaSanPham> historyCaptor = ArgumentCaptor.forClass(LichSuGiaSanPham.class);
        verify(dao).updateWithHistory(any(SanPham.class), historyCaptor.capture());
        assertEquals("SP01", historyCaptor.getValue().getMaSP());
        assertEquals(new BigDecimal("10000"), historyCaptor.getValue().getGiaCu());
        assertEquals(new BigDecimal("12000"), historyCaptor.getValue().getGiaMoi());
        assertNotNull(historyCaptor.getValue().getNgayApDung());
    }

    @Test
    void refusesToDeleteProductWithUsageHistory() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        when(context.request.getParameter("action")).thenReturn("delete");
        when(context.request.getParameter("id")).thenReturn("SP01");
        when(dao.hasUsageHistory("SP01")).thenReturn(true);
        when(dao.findByKeyword(null)).thenReturn(List.of());

        new SanPhamServlet(dao).doGet(context.request, context.response);

        verify(context.request).setAttribute("error",
                "Không thể xóa sản phẩm đã có lịch sử bán, chi tiết đơn hàng hoặc lịch sử giá.");
        verify(dao, never()).delete("SP01");
        verify(context.dispatcher).forward(context.request, context.response);
    }

    @Test
    void deletesUnusedProductAndRedirects() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("ADMIN");
        when(context.request.getParameter("action")).thenReturn("delete");
        when(context.request.getParameter("id")).thenReturn("SP01");
        when(context.request.getContextPath()).thenReturn("/QuanLyCafe");
        when(dao.hasUsageHistory("SP01")).thenReturn(false);

        new SanPhamServlet(dao).doGet(context.request, context.response);

        verify(dao).delete("SP01");
        verify(context.response).sendRedirect("/QuanLyCafe/sanpham");
    }

    @Test
    void preventsEmployeeFromChangingSaleAvailability() throws Exception {
        SanPhamDAO dao = mock(SanPhamDAO.class);
        TestContext context = context("NHANVIEN");
        when(context.request.getParameter("action")).thenReturn("toggle-sale");
        when(dao.findByKeyword(null)).thenReturn(List.of());

        new SanPhamServlet(dao).doPost(context.request, context.response);

        verify(context.request).setAttribute("error",
                "Chỉ tài khoản Admin mới được thay đổi trạng thái bán sản phẩm.");
        verify(dao, never()).findById(any());
        verify(context.dispatcher).forward(context.request, context.response);
    }

    private static void prepareProductForm(HttpServletRequest request, String action, String code,
                                           String name, String price, String stock) {
        when(request.getParameter("action")).thenReturn(action);
        when(request.getParameter("maSP")).thenReturn(code);
        when(request.getParameter("tenSP")).thenReturn(name);
        when(request.getParameter("loaiSP")).thenReturn("Ca phe");
        when(request.getParameter("sizeSP")).thenReturn("M");
        when(request.getParameter("donGia")).thenReturn(price);
        when(request.getParameter("soLuongTon")).thenReturn(stock);
        when(request.getParameter("moTa")).thenReturn("Du lieu kiem thu");
        when(request.getParameter("thanhPhan")).thenReturn("Ca phe");
    }

    private static SanPham product(String code, String name) {
        SanPham product = new SanPham();
        product.setMaSP(code);
        product.setTenSP(name);
        return product;
    }

    private static TestContext context(String role) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        TaiKhoan user = new TaiKhoan();
        user.setVaiTro(role);

        when(request.getSession(false)).thenReturn(session);
        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("/QuanLyCafe");
        when(request.getRequestDispatcher(org.mockito.ArgumentMatchers.anyString())).thenReturn(dispatcher);
        when(session.getAttribute("user")).thenReturn(user);
        return new TestContext(request, response, session, dispatcher);
    }

    private static final class TestContext {
        private final HttpServletRequest request;
        private final HttpServletResponse response;
        private final HttpSession session;
        private final RequestDispatcher dispatcher;

        private TestContext(HttpServletRequest request, HttpServletResponse response,
                            HttpSession session, RequestDispatcher dispatcher) {
            this.request = request;
            this.response = response;
            this.session = session;
            this.dispatcher = dispatcher;
        }
    }
}
