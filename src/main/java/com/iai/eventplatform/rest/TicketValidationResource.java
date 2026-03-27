/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.rest;

import com.iai.eventplatform.ejb.TicketService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import javax.annotation.security.RolesAllowed;
import javax.ejb.EJB;

/**
 *
 * @author michel
 */
@Path("/tickets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TicketValidationResource {

    @EJB
    private TicketService ticketService;

    /**
     * POST /api/tickets/valider
     * Corps : { "qrContent": "UUID|HMAC", "eventId": 42 }
     * Réponse : { "statut": "OK", "message": "Billet valide", "nomTitulaire": "..." }
     */
    @POST
    @Path("/valider")
    @RolesAllowed({"ORGANISATEUR", "ADMIN"})
    public Response validerBillet(ValidationRequest req) {
        try {
            ValidationResultDTO result =
                ticketService.validerBillet(req.getQrContent(), req.getEventId());
            if (result.isValide()) {
                return Response.ok(result).build();           // HTTP 200
            } else {
                return Response.status(Response.Status.CONFLICT)
                               .entity(result).build();       // HTTP 409
            }
        } catch (Exception e) {
            return Response.status(400).entity("QR invalide").build(); // HTTP 400
        }
    }
}

