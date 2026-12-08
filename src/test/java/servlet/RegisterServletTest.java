package servlet;

import dao.KhachHangDAO;
import dao.TaiKhoanDAO;
import entity.KhachHang;
import entity.TaiKhoan;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import utils.AuthStore;
import utils.PasswordUtils;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RegisterServletTest {

    @ParameterizedTest
    @CsvSource(value = {
            "''|0900000000|secret1|secret1|Họ tên, số điện thoại và mật khẩu không được để trống!",
            "An|''|secret1|secret1|Họ tên, số điện thoại và mật khẩu không được để trống!",
            "An|0900000000|secret1|different|Xác nhận mật khẩu không khớp!",
            "An|0900000000|123|123|Mật khẩu phải có ít nhất 6 ký tự!"
    }, delimiter = '|')
    void rejectsInvalidRegistrationBeforeCallingDaos(String name, String phone,
                                                      String password, String confirmation,
                                                      String expectedMessage) throws Exception {
        KhachHangDAO customerDAO = mock(KhachHangDAO.class);
        TaiKhoanDAO accountDAO = mock(TaiKhoanDAO.class);
        AuthStore authStore = mock(AuthStore.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);

        when(request.getParameter("hoTen")).thenReturn(name);
        when(request.getParameter("sdt")).thenReturn(phone);
        when(request.getParameter("matKhau")).thenReturn(password);
        when(request.getParameter("xacNhanMatKhau")).thenReturn(confirmation);
        when(request.getRequestDispatcher("/views/auth/register.jsp")).thenReturn(dispatcher);

        new RegisterServlet(customerDAO, accountDAO, authStore).doPost(request, response);

        verify(request).setAttribute("error", expectedMessage);
        verify(dispatcher).forward(request, response);
        verifyNoInteractions(customerDAO, accountDAO, authStore);
    }

    @Test
    void validRegistrationSavesTheCustomerAndStartsASession() throws Exception {
        KhachHangDAO customerDAO = mock(KhachHangDAO.class);
        TaiKhoanDAO accountDAO = mock(TaiKhoanDAO.class);
        AuthStore authStore = mock(AuthStore.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);

        when(request.getParameter("hoTen")).thenReturn("Khách kiểm thử");
        when(request.getParameter("sdt")).thenReturn("0900000000");
        when(request.getParameter("email")).thenReturn("test@example.com");
        when(request.getParameter("diaChi")).thenReturn("Địa chỉ kiểm thử");
        when(request.getParameter("matKhau")).thenReturn("secret1");
        when(request.getParameter("xacNhanMatKhau")).thenReturn("secret1");
        when(customerDAO.findByPhone("0900000000")).thenReturn(null);
        when(customerDAO.generateNextMaKH()).thenReturn("KH99");
        when(accountDAO.existsById("KH99")).thenReturn(false);
        when(request.getSession(true)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/QuanLyCafe");

        new RegisterServlet(customerDAO, accountDAO, authStore).doPost(request, response);

        ArgumentCaptor<TaiKhoan> accountCaptor = ArgumentCaptor.forClass(TaiKhoan.class);
        verify(accountDAO).saveCustomerRegistration(any(KhachHang.class), accountCaptor.capture());
        assertTrue(PasswordUtils.isHashed(accountCaptor.getValue().getMatKhau()));
        verify(session).setAttribute("role", "KHACHHANG");
        verify(response).sendRedirect("/QuanLyCafe/customer-shop");
    }
}
