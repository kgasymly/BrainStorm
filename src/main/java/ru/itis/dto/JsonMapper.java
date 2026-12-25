// dto/JsonMapper.java
package ru.itis.dto;

import tools.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class JsonMapper {

    private static final ObjectMapper Mapper = new ObjectMapper();

    public static void write(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Mapper.writeValue(resp.getWriter(), data);
    }

    public static <T> T read(HttpServletRequest req, Class<T> clazz) throws IOException {
        return Mapper.readValue(req.getReader(), clazz);
    }
}