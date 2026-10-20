-- Pas de cours en visio : chaque disponibilité a un lieu
ALTER TABLE availability ALTER COLUMN location_id SET NOT NULL;
