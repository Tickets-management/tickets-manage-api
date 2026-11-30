-- Données de démonstration (optionnelles) : chargées seulement si FLYWAY_LOCATIONS contient classpath:db/demo.
-- Script rejouable (R__) : il n'insère que ce qui manque et ne modifie jamais des données existantes.
-- Les identifiants viennent des séquences Hibernate (nextval) pour ne pas entrer en conflit avec l'application.

-- Organisateur des événements de démo. Son mot de passe est le hash d'une valeur aléatoire non conservée :
-- ce compte ne peut pas servir à se connecter.
INSERT INTO users (name, email, password, role, created_at)
SELECT 'Organisateur démo', 'organisateur@demo.local',
       '$2a$10$/s.wXFw9gljL8wCYSJxlJ.I3XHBdTuKtcbpXYKpi9YXRf8bclzfXy', 'USER', now()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'organisateur@demo.local');

-- Événements
INSERT INTO events (event_id, title, description, date, "time", location, status, id_organizer, created_at)
SELECT nextval('events_seq'), e.title, e.description, e.date, e.time, e.location, e.status,
       (SELECT user_id FROM users WHERE email = 'organisateur@demo.local'), now()
FROM (VALUES
    ('Festival Jazz de Tana',
     'Trois scènes, des formations locales et internationales, et une jam session ouverte en clôture.',
     DATE '2027-02-13', TIME '18:00', 'Palais des Sports, Mahamasina, Antananarivo', 'Published'),
    ('Nuit du Hira Gasy',
     'Spectacle de hira gasy : chants, danses et kabary par des troupes des Hautes Terres.',
     DATE '2027-03-06', TIME '15:00', 'Théâtre de verdure, Antsahamanitra, Antananarivo', 'Published'),
    ('Conférence Tech & IA Madagascar',
     'Une journée de talks et d''ateliers sur le développement logiciel, le cloud et l''intelligence artificielle.',
     DATE '2027-04-17', TIME '09:00', 'Centre de conférences, Ivato', 'Published'),
    ('Concert acoustique au bord du lac',
     'Soirée guitare-voix en plein air, au coucher du soleil.',
     DATE '2027-05-22', TIME '17:30', 'Lac Andraikiba, Antsirabe', 'Published'),
    ('Soirée stand-up',
     'Plateau d''humoristes : programmation en cours.',
     DATE '2027-06-12', TIME '20:00', 'Salle de spectacle, Analakely, Antananarivo', 'Draft'),
    ('Salon du livre 2026',
     'Rencontres avec des auteurs, dédicaces et ateliers d''écriture.',
     DATE '2026-10-10', TIME '10:00', 'Bibliothèque nationale, Anosy, Antananarivo', 'Published')
) AS e(title, description, date, time, location, status)
WHERE NOT EXISTS (SELECT 1 FROM events WHERE events.title = e.title);

-- Billets (prix en ariary)
INSERT INTO tickets (ticket_id, type, price, available_quantity, max_per_user, event_id)
SELECT nextval('tickets_seq'), t.type, t.price, t.available_quantity, t.max_per_user, ev.event_id
FROM (VALUES
    ('Festival Jazz de Tana', 'Early_Bird', 25000, 150, 4),
    ('Festival Jazz de Tana', 'Standard', 40000, 800, 6),
    ('Festival Jazz de Tana', 'VIP', 120000, 80, 2),
    ('Nuit du Hira Gasy', 'Standard', 10000, 500, 8),
    ('Nuit du Hira Gasy', 'VIP', 30000, 50, 4),
    ('Conférence Tech & IA Madagascar', 'Early_Bird', 15000, 100, 1),
    ('Conférence Tech & IA Madagascar', 'Standard', 30000, 300, 1),
    ('Concert acoustique au bord du lac', 'Standard', 20000, 200, 4),
    ('Concert acoustique au bord du lac', 'VIP', 60000, 30, 2),
    ('Soirée stand-up', 'Standard', 15000, 250, 4),
    ('Salon du livre 2026', 'Standard', 5000, 1000, 10)
) AS t(event_title, type, price, available_quantity, max_per_user)
JOIN events ev ON ev.title = t.event_title
WHERE NOT EXISTS (SELECT 1 FROM tickets WHERE tickets.event_id = ev.event_id AND tickets.type = t.type);

-- Clients de démonstration (comptes inutilisables pour se connecter, comme l'organisateur)
INSERT INTO users (name, email, password, role, created_at)
SELECT c.name, c.email, '$2a$10$/s.wXFw9gljL8wCYSJxlJ.I3XHBdTuKtcbpXYKpi9YXRf8bclzfXy', 'USER', now() - make_interval(days => c.days_ago)
FROM (VALUES
    ('Hery Rakotomalala', 'hery.demo@demo.local', 40),
    ('Fanja Randrianarisoa', 'fanja.demo@demo.local', 35),
    ('Toky Andriamanana', 'toky.demo@demo.local', 28),
    ('Mialy Rasoanaivo', 'mialy.demo@demo.local', 21),
    ('Njaka Razafindrabe', 'njaka.demo@demo.local', 14),
    ('Voahirana Rabe', 'voahirana.demo@demo.local', 7)
) AS c(name, email, days_ago)
WHERE NOT EXISTS (SELECT 1 FROM users WHERE users.email = c.email);

-- Réservations de démonstration. Une réservation n'est insérée qu'une fois (même client, même billet) ;
-- les réservations en attente, validées ou archivées (événement passé) retirent leurs places du stock, une seule fois.
WITH demo(email, event_title, ticket_type, quantity, status, days_ago) AS (
    VALUES
        ('hery.demo@demo.local',      'Festival Jazz de Tana', 'VIP',        2, 'Validated', 20),
        ('fanja.demo@demo.local',     'Festival Jazz de Tana', 'Standard',   4, 'Validated', 18),
        ('toky.demo@demo.local',      'Festival Jazz de Tana', 'Early_Bird', 3, 'Validated', 25),
        ('mialy.demo@demo.local',     'Festival Jazz de Tana', 'Standard',   2, 'Pending',    2),
        ('njaka.demo@demo.local',     'Festival Jazz de Tana', 'Early_Bird', 2, 'Rejected',  12),
        ('hery.demo@demo.local',      'Nuit du Hira Gasy',     'Standard',   6, 'Validated', 15),
        ('voahirana.demo@demo.local', 'Nuit du Hira Gasy',     'VIP',        2, 'Pending',    1),
        ('fanja.demo@demo.local',     'Nuit du Hira Gasy',     'VIP',        3, 'Validated',  9),
        ('toky.demo@demo.local',      'Conférence Tech & IA Madagascar', 'Early_Bird', 1, 'Validated', 16),
        ('mialy.demo@demo.local',     'Conférence Tech & IA Madagascar', 'Early_Bird', 1, 'Validated', 13),
        ('njaka.demo@demo.local',     'Conférence Tech & IA Madagascar', 'Standard',   1, 'Pending',    3),
        ('voahirana.demo@demo.local', 'Conférence Tech & IA Madagascar', 'Standard',   1, 'Rejected',   6),
        ('hery.demo@demo.local',      'Concert acoustique au bord du lac', 'VIP',      2, 'Pending',    4),
        ('fanja.demo@demo.local',     'Concert acoustique au bord du lac', 'Standard', 3, 'Validated',  8),
        ('toky.demo@demo.local',      'Salon du livre 2026', 'Standard', 4, 'Archived', 60),
        ('mialy.demo@demo.local',     'Salon du livre 2026', 'Standard', 2, 'Archived', 55),
        ('voahirana.demo@demo.local', 'Salon du livre 2026', 'Standard', 5, 'Archived', 52)
),
to_insert AS (
    SELECT u.user_id, e.event_id, t.ticket_id, d.quantity, d.status, d.days_ago
    FROM demo d
    JOIN users u ON u.email = d.email
    JOIN events e ON e.title = d.event_title
    JOIN tickets t ON t.event_id = e.event_id AND t.type = d.ticket_type
    WHERE NOT EXISTS (
        SELECT 1 FROM reservations r WHERE r.user_id = u.user_id AND r.ticket_id = t.ticket_id
    )
),
inserted AS (
    INSERT INTO reservations (reservation_id, reservation_date, ticket_quantity, status, user_id, event_id, ticket_id)
    SELECT nextval('reservations_seq'), localtimestamp - make_interval(days => days_ago), quantity, status,
           user_id, event_id, ticket_id
    FROM to_insert
    RETURNING ticket_id, ticket_quantity, status
)
UPDATE tickets t
SET available_quantity = GREATEST(t.available_quantity - booked.total, 0)
FROM (
    SELECT ticket_id, sum(ticket_quantity) AS total
    FROM inserted
    WHERE status IN ('Pending', 'Validated', 'Archived')
    GROUP BY ticket_id
) booked
WHERE t.ticket_id = booked.ticket_id;
