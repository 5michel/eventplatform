/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.security;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author michel
 */
@WebFilter(urlPatterns = {"/organizer/*", "/participant/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  httpReq  = (HttpServletRequest)  req;
        HttpServletResponse httpResp = (HttpServletResponse) resp;

        HttpSession session = httpReq.getSession(false);
        boolean connecte = (session != null
                           && session.getAttribute("userId") != null);

        if (connecte) {
            chain.doFilter(req, resp);   // Laisser passer
        } else {
            // Sauvegarder l'URL originale pour redirect post-login
            httpReq.getSession().setAttribute("redirectAfterLogin",
                                               httpReq.getRequestURI());
            httpResp.sendRedirect(httpReq.getContextPath() + "/login.jsp");
        }
    }
}

