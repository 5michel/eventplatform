/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.ejb;

import com.iai.eventplatform.entity.Ticket;
import com.iai.eventplatform.entity.TypeBillet;
import com.iai.eventplatform.entity.User;
import com.iai.eventplatform.util.EmailService;
import com.iai.eventplatform.util.QRCodeGenerator;
import jakarta.persistence.EntityManager;
import static jakarta.persistence.GenerationType.UUID;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.PersistenceContext;

/**
 *
 * @author michel
 */
@Stateless
public class TicketService {

    @PersistenceContext(unitName = "eventplatformPU")
    private EntityManager em;

    @Inject
    private EmailService emailService;

    /**
     * Achat atomique : vérifie stock, crée billet, génère QR, envoie email.
     * @TransactionAttribute par défaut = REQUIRED (hérité de @Stateless)
     */
    public Ticket acheterBillet(Long userId, Long typeBilletId) throws Exception {

        // Verrou pessimiste : empêche l'achat en double concurrent
        TypeBillet type = em.find(TypeBillet.class, typeBilletId,
                                  LockModeType.PESSIMISTIC_WRITE);

        if (type.getPlacesRestantes() <= 0)
            throw new Exception();

        // Décrémenter le stock
        type.setPlacesRestantes(type.getPlacesRestantes() - 1);

        // Créer le billet
        Ticket ticket = new Ticket();
        ticket.setCodeUnique(UUID.randomUUID().toString());
        ticket.setTypeBillet(type);
        ticket.setProprietaire(em.getReference(User.class, userId));
        ticket.setDateAchat(LocalDateTime.now());
        ticket.setStatut(StatutTicket.VALIDE);

        // Générer QR Code sécurisé
        byte[] qr = QRCodeGenerator.generer(ticket.getCodeUnique(), 300);
        ticket.setQrCodeData(qr);

        em.persist(ticket);           // INSERT tickets + UPDATE type_billets
        em.flush();                   // Force la synchronisation immédiate

        // Envoyer l'email (opération async conseillée)
        User user = em.find(User.class, userId);
        emailService.envoyerBillet(user.getEmail(),
                                   type.getEvenement().getTitre(), qr);
        return ticket;
    }
}

