-- Données de test, chargées UNIQUEMENT avec le profil dev (voir spring.flyway.locations dans application-dev.yaml).
-- Migration repeatable : Flyway la rejoue quand son contenu change, d'où les ON CONFLICT DO NOTHING.
-- Les dates sont calculées par rapport au moment du lancement (UTC) : pour avoir de nouveau
-- des créneaux à venir, repartir d'une base vide avec docker compose down -v.
--
-- Motif des UUID : ...-0003-... lieux, ...-0004-... bénévoles, ...-0005-... créneaux.
-- Niveaux (...-0001-...) et matières (...-0002-...) : voir V2__reference_data.sql.

INSERT INTO location (id, name, address, postal_code, city)
VALUES ('00000000-0000-0000-0003-000000000001', 'Salle de l''association', '12 rue des Écoles', '45000', 'Orléans'),
       ('00000000-0000-0000-0003-000000000002', 'Médiathèque', '1 place Gambetta', '45000', 'Orléans')
ON CONFLICT DO NOTHING;

INSERT INTO volunteer (id, first_name, last_name, email)
VALUES ('00000000-0000-0000-0004-000000000001', 'Alice', 'Martin', 'alice.martin@example.com'),
       ('00000000-0000-0000-0004-000000000002', 'Bruno', 'Petit', 'bruno.petit@example.com'),
       ('00000000-0000-0000-0004-000000000003', 'Chloé', 'Durand', 'chloe.durand@example.com')
ON CONFLICT DO NOTHING;

-- Alice : maths de la 6e à la 3e
-- Bruno : français du CP au CM2, et anglais en CM1/CM2
-- Chloé : maths en 3e et en Seconde (deux bénévoles sur maths en 3e), physique-chimie en Seconde
INSERT INTO volunteer_skill (volunteer_id, level_id, subject_id)
VALUES ('00000000-0000-0000-0004-000000000001', '00000000-0000-0000-0001-000000000006', '00000000-0000-0000-0002-000000000001'),
       ('00000000-0000-0000-0004-000000000001', '00000000-0000-0000-0001-000000000007', '00000000-0000-0000-0002-000000000001'),
       ('00000000-0000-0000-0004-000000000001', '00000000-0000-0000-0001-000000000008', '00000000-0000-0000-0002-000000000001'),
       ('00000000-0000-0000-0004-000000000001', '00000000-0000-0000-0001-000000000009', '00000000-0000-0000-0002-000000000001'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000001', '00000000-0000-0000-0002-000000000002'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000002', '00000000-0000-0000-0002-000000000002'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000003', '00000000-0000-0000-0002-000000000002'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000004', '00000000-0000-0000-0002-000000000002'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000005', '00000000-0000-0000-0002-000000000002'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000004', '00000000-0000-0000-0002-000000000003'),
       ('00000000-0000-0000-0004-000000000002', '00000000-0000-0000-0001-000000000005', '00000000-0000-0000-0002-000000000003'),
       ('00000000-0000-0000-0004-000000000003', '00000000-0000-0000-0001-000000000009', '00000000-0000-0000-0002-000000000001'),
       ('00000000-0000-0000-0004-000000000003', '00000000-0000-0000-0001-000000000010', '00000000-0000-0000-0002-000000000001'),
       ('00000000-0000-0000-0004-000000000003', '00000000-0000-0000-0001-000000000010', '00000000-0000-0000-0002-000000000005')
ON CONFLICT DO NOTHING;

-- Créneaux sur les deux semaines à venir (heures en UTC).
-- Cas particuliers :
--   ...0005-000000000003 et ...0005-000000000004 : Alice et Chloé à la même heure ;
--     Alice a ajouté le sien en premier (created_at plus ancien), c'est elle qui doit être choisie.
--   ...0005-000000000010 : inactif, ne doit jamais être proposé.
INSERT INTO availability (id, volunteer_id, start_at, end_at, location_id, active, created_at)
VALUES ('00000000-0000-0000-0005-000000000001', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '1 day 14 hours', date_trunc('day', now()) + interval '1 day 15 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '10 days'),
       ('00000000-0000-0000-0005-000000000002', '00000000-0000-0000-0004-000000000002',
        date_trunc('day', now()) + interval '1 day 16 hours', date_trunc('day', now()) + interval '1 day 17 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '10 days'),
       ('00000000-0000-0000-0005-000000000003', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '2 days 15 hours', date_trunc('day', now()) + interval '2 days 16 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '9 days'),
       ('00000000-0000-0000-0005-000000000004', '00000000-0000-0000-0004-000000000003',
        date_trunc('day', now()) + interval '2 days 15 hours', date_trunc('day', now()) + interval '2 days 16 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '5 days'),
       ('00000000-0000-0000-0005-000000000005', '00000000-0000-0000-0004-000000000002',
        date_trunc('day', now()) + interval '3 days 9 hours', date_trunc('day', now()) + interval '3 days 10 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '8 days'),
       ('00000000-0000-0000-0005-000000000006', '00000000-0000-0000-0004-000000000003',
        date_trunc('day', now()) + interval '4 days 17 hours', date_trunc('day', now()) + interval '4 days 18 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '7 days'),
       ('00000000-0000-0000-0005-000000000007', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '6 days 13 hours', date_trunc('day', now()) + interval '6 days 14 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '6 days'),
       ('00000000-0000-0000-0005-000000000008', '00000000-0000-0000-0004-000000000002',
        date_trunc('day', now()) + interval '8 days 14 hours', date_trunc('day', now()) + interval '8 days 15 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '6 days'),
       ('00000000-0000-0000-0005-000000000009', '00000000-0000-0000-0004-000000000003',
        date_trunc('day', now()) + interval '10 days 15 hours', date_trunc('day', now()) + interval '10 days 16 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '4 days'),
       ('00000000-0000-0000-0005-000000000010', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '12 days 14 hours', date_trunc('day', now()) + interval '12 days 15 hours',
        '00000000-0000-0000-0003-000000000001', false, now() - interval '3 days')
ON CONFLICT DO NOTHING;

-- Lot de créneaux supplémentaires pour tester le parcours plusieurs fois.
-- Ajouter un nouveau lot (nouveaux UUID) change le contenu du fichier : Flyway le rejoue
-- au prochain lancement et seuls les nouveaux créneaux sont insérés, datés à partir de ce jour.
INSERT INTO availability (id, volunteer_id, start_at, end_at, location_id, active, created_at)
VALUES ('00000000-0000-0000-0005-000000000011', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '1 day 9 hours', date_trunc('day', now()) + interval '1 day 10 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000012', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '2 days 16 hours', date_trunc('day', now()) + interval '2 days 17 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000013', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '3 days 14 hours', date_trunc('day', now()) + interval '3 days 15 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000014', '00000000-0000-0000-0004-000000000001',
        date_trunc('day', now()) + interval '5 days 15 hours', date_trunc('day', now()) + interval '5 days 16 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000015', '00000000-0000-0000-0004-000000000002',
        date_trunc('day', now()) + interval '1 day 15 hours', date_trunc('day', now()) + interval '1 day 16 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000016', '00000000-0000-0000-0004-000000000002',
        date_trunc('day', now()) + interval '3 days 16 hours', date_trunc('day', now()) + interval '3 days 17 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000017', '00000000-0000-0000-0004-000000000002',
        date_trunc('day', now()) + interval '6 days 9 hours', date_trunc('day', now()) + interval '6 days 10 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000018', '00000000-0000-0000-0004-000000000003',
        date_trunc('day', now()) + interval '2 days 14 hours', date_trunc('day', now()) + interval '2 days 15 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000019', '00000000-0000-0000-0004-000000000003',
        date_trunc('day', now()) + interval '4 days 15 hours', date_trunc('day', now()) + interval '4 days 16 hours',
        '00000000-0000-0000-0003-000000000002', true, now() - interval '1 day'),
       ('00000000-0000-0000-0005-000000000020', '00000000-0000-0000-0004-000000000003',
        date_trunc('day', now()) + interval '7 days 13 hours', date_trunc('day', now()) + interval '7 days 14 hours',
        '00000000-0000-0000-0003-000000000001', true, now() - interval '1 day')
ON CONFLICT DO NOTHING;
