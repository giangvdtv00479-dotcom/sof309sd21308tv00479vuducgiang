package servlet;

import dao.LoginDAO;
import entity.TaiKhoan;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginServletTest {

    @ParameterizedTest(name = "[{index}] {0} -> {2}")
    @CsvSource(value = {
            "test-manager|test-password|ADMIN|/QuanLyCafe/dashboard",
            "test-staff|test-password|NHANVIEN|/QuanLyCafe/nhanvien-home",
            "test-delivery|test-password|GIAOHANG|/QuanLyCafe/giaohang-home",
            "test-customer|test-password|KHACHHANG|/QuanLyCafe/customer-shop"
    }, delimiter = '|')
    void validLoginRoutesByAccountRole(String loginId, String password, String role,
                                       String expectedRedirect) throws Exception {
        LoginDAO loginDAO = mock(LoginDAO.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        TaiKhoan account = new TaiKhoan();
        account.setTenDangNhap(loginId);
        account.setVaiTro(role);

        when(request.getParameter("loginId")).thenReturn(loginId);
        when(request.getParameter("password")).thenReturn(password);
        when(request.getParameter("returnUrl")).thenReturn(null);
        when(request.getContextPath()).thenReturn("/QuanLyCafe");
        when(request.getSession()).thenReturn(session);
        when(loginDAO.login(loginId, password)).thenReturn(account);

        new LoginServlet(loginDAO).doPost(request, response);

        verify(loginDAO).login(loginId, password);
        verify(session).setAttribute("user", account);
        verify(session).setAttribute("role", role);
        verify(session).removeAttribute("loginPhone");
        verify(response).sendRedirect(expectedRedirect);
    }

    @ParameterizedTest(name = "[{index}] Từ chối {0}")
    @CsvSource(value = {
            "unknown-user|wrong-password",
            "test-manager|wrong-password",
            "''|test-password",
            "test-manager|''"
    }, delimiter = '|')
    void invalidLoginForwardsToTheFormWithAnError(String loginId, String password) throws Exception {
        LoginDAO loginDAO = mock(LoginDAO.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);

        when(request.getParameter("loginId")).thenReturn(loginId);
        when(request.getParameter("password")).thenReturn(password);
        when(request.getParameter("returnUrl")).thenReturn(null);
        when(request.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);
        String normalizedLoginId = loginId == null || loginId.isBlank() ? null : loginId.trim();
        String normalizedPassword = password == null || password.isBlank() ? null : password.trim();
        when(loginDAO.login(normalizedLoginId, normalizedPassword)).thenReturn(null);

        new LoginServlet(loginDAO).doPost(request, response);

        verify(loginDAO).login(normalizedLoginId, normalizedPassword);
        verify(request).setAttribute("error", "Sai số điện thoại hoặc mật khẩu!");
        verify(dispatcher).forward(request, response);
    }
}
