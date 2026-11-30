-- events.created_at est un Instant côté Java : la colonne doit porter le fuseau horaire,
-- comme users.created_at. Les valeurs existantes sont interprétées comme de l'UTC.
ALTER TABLE events
    ALTER COLUMN created_at TYPE timestamp with time zone USING created_at AT TIME ZONE 'UTC',
    ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
