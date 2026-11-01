-- Cycle scolaire de chaque niveau, pour regrouper les classes dans l'écran de choix du niveau.
-- La colonne est ajoutée vide, remplie, puis rendue obligatoire : les niveaux de V2 existent déjà.

ALTER TABLE level
    ADD COLUMN cycle varchar(20);

UPDATE level SET cycle = 'PRIMAIRE' WHERE display_order BETWEEN 1 AND 5;
UPDATE level SET cycle = 'COLLEGE' WHERE display_order BETWEEN 6 AND 9;
UPDATE level SET cycle = 'LYCEE' WHERE display_order BETWEEN 10 AND 12;

ALTER TABLE level
    ALTER COLUMN cycle SET NOT NULL,
    ADD CONSTRAINT chk_level_cycle CHECK (cycle IN ('PRIMAIRE', 'COLLEGE', 'LYCEE'));
