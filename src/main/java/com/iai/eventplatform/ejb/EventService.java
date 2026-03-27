/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.ejb;

import com.iai.eventplatform.entity.Event;
import jakarta.persistence.EntityManager;
import java.util.List;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.PersistenceContext;

/**
 *
 * @author michel
 */
@Stateless                                    // EJB sans état, poolé par GlassFish
public class EventService {

    @PersistenceContext(unitName = "eventplatformPU")
    private EntityManager em;                 // Injection automatique par le conteneur

    @Inject
    private TicketService ticketService;      // CDI : injection d'un autre EJB

    // JTA : transaction automatique (BEGIN/COMMIT géré par GlassFish)
    public Event creerEvenement(Event event) {
        em.persist(event);                    // INSERT en base via JPA
        return event;
    }

    // JPQL — requête orientée objet sur l'entité Event
    public List<Event> rechercherEvenements(String titre) {
        return em.createQuery(
            "SELECT e FROM Event e WHERE e.titre LIKE :t AND e.statut = 'PUBLIE'",
            Event.class)
            .setParameter("t", "%" + titre + "%")
            .getResultList();
    }
}

