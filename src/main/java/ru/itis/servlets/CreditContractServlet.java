// servlets/CreditContractServlet.java
package ru.itis.servlets;

import ru.itis.dto.CreditForm;
import ru.itis.dto.JsonMapper;
import ru.itis.models.CreditContract;
import ru.itis.service.CreditContractService;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/credits")
public class CreditContractServlet extends HttpServlet {

    private CreditContractService creditContractService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        creditContractService = (CreditContractService) config.getServletContext().getAttribute("creditContractService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doGet(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            CreditForm form = JsonMapper.read(req, CreditForm.class);
            CreditContract contract = creditContractService.issueCredit(
                    form.getClientId(), form.getAmount(), form.getInterestRate(), form.getTermMonths());
            JsonMapper.write(resp, Map.of("status", "ok", "contractId", contract.getId()));
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            JsonMapper.write(resp, Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            resp.setStatus(500);
            JsonMapper.write(resp, Map.of("error", "Ошибка выдачи кредита"));
        }
    }
}