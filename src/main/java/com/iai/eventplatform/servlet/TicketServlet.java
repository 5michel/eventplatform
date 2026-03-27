/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.servlet;

import com.iai.eventplatform.ejb.TicketService;
import com.iai.eventplatform.entity.Ticket;
import java.io.IOException;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author michel
 */
@WebServlet("/tickets/*")
public class TicketServlet extends HttpServlet {

    @EJB
    private TicketService ticketService;    // Injection EJB par le conteneur

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getPathInfo();  // /acheter, /annuler...

        if ("/acheter".equals(action)) {
            // 1. Vérification CSRF
            String token = req.getParameter("csrfToken");
            if (!token.equals(req.getSession().getAttribute("csrfToken"))) {
                resp.sendError(403, "CSRF détecté"); return;
            }

            // 2. Récupération des paramètres
            Long typeBilletId = Long.parseLong(req.getParameter("typeBilletId"));
            Long userId = (Long) req.getSession().getAttribute("userId");

            try {
                // 3. Appel EJB — transaction gérée par GlassFish
                Ticket ticket = ticketService.acheterBillet(userId, typeBilletId);

                // 4. Stocker le billet en session pour la page de confirmation
                req.getSession().setAttribute("dernierTicket", ticket);

                // 5. Redirect vers page de confirmation (POST-Redirect-GET)
                resp.sendRedirect(req.getContextPath()
                    + "/participant/ticket-confirmation.jsp");

            } catch (Exception e) {
                req.setAttribute("erreur", "Plus de places disponibles !");
                req.getRequestDispatcher("/events/detail.jsp").forward(req, resp);
            }
        }
    }
}

