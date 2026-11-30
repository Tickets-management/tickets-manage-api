-- PostgreSQL n'indexe pas automatiquement les clés étrangères : index sur les colonnes
-- utilisées par les jointures et les filtres les plus fréquents.
CREATE INDEX IF NOT EXISTS idx_events_organizer ON events (id_organizer);
CREATE INDEX IF NOT EXISTS idx_events_date ON events (date);
CREATE INDEX IF NOT EXISTS idx_tickets_event ON tickets (event_id);
CREATE INDEX IF NOT EXISTS idx_reservations_user ON reservations (user_id);
CREATE INDEX IF NOT EXISTS idx_reservations_event ON reservations (event_id);
CREATE INDEX IF NOT EXISTS idx_reservations_ticket ON reservations (ticket_id);
CREATE INDEX IF NOT EXISTS idx_ticket_sales_ticket ON ticket_sales (tickets_id);
CREATE INDEX IF NOT EXISTS idx_event_image_event ON event_image (event_id);
