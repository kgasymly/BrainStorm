// servlets/DebitAccountServlet.java
package ru.itis.servlets;

import ru.itis.dto.DepositForm;
import ru.itis.dto.JsonMapper;
import ru.itis.models.DebitAccount;
import ru.itis.service.DebitAccountService;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/deposit")
public class DebitAccountServlet extends HttpServlet {

    private DebitAccountService debitAccountService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        debitAccountService = (DebitAccountService) config.getServletContext().getAttribute("debitAccountService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doGet(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            DepositForm form = JsonMapper.read(req, DepositForm.class);
            DebitAccount account = debitAccountService.deposit(form.getAccountId(), form.getAmount());
            JsonMapper.write(resp, Map.of(
                    "status", "ok",
                    "accountId", account.getId(),
                    "balance", account.getBalance()));
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            JsonMapper.write(resp, Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            resp.setStatus(500);
            JsonMapper.write(resp, Map.of("error", "Ошибка пополнения счёта"));
        }
    }
}