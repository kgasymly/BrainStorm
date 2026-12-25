// servlets/ClientServlet.java
package ru.itis.servlets;

import ru.itis.dto.AddClientForm;
import ru.itis.dto.JsonMapper;
import ru.itis.models.Client;
import ru.itis.service.ClientService;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    private ClientService clientService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        clientService = (ClientService) config.getServletContext().getAttribute("clientService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doGet(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            AddClientForm form = JsonMapper.read(req, AddClientForm.class);
            Client client = clientService.addClient(
                    form.getFirstName(), form.getLastName(), form.getPhone(), form.getEmail());
            JsonMapper.write(resp, Map.of("status", "ok", "clientId", client.getId()));
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            JsonMapper.write(resp, Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            resp.setStatus(500);
            JsonMapper.write(resp, Map.of("error", "Ошибка добавления клиента"));
        }
    }
}