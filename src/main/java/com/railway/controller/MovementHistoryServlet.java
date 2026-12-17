package com.railway.controller;

import com.railway.dao.MovementDAO;
import com.railway.dao.StationDAO;
import com.railway.model.Movement;
import com.railway.model.Station;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Controller displaying the complete audit log of all railway freight movements.
 */
@WebServlet(name = "MovementHistoryServlet", urlPatterns = {"/movements"})
public class MovementHistoryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private MovementDAO movementDAO;
    private StationDAO stationDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.movementDAO = new MovementDAO();
        this.stationDAO = new StationDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<Movement> movements = movementDAO.findAll();
        List<Station> stations = stationDAO.findAll();

        request.setAttribute("movements", movements);
        request.setAttribute("stations", stations);
        request.setAttribute("activeMenu", "movements");

        request.getRequestDispatcher("/WEB-INF/views/wagon/movements.jsp").forward(request, response);
    }
}
